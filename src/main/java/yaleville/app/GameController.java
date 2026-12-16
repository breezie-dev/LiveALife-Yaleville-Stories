package yaleville.app;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.input.KeyCode;
import yaleville.assets.CastLooks;
import yaleville.assets.CharacterArt;
import yaleville.assets.CharacterArt.Face;
import yaleville.assets.IconArt;
import yaleville.assets.Look;
import yaleville.assets.Pal;
import yaleville.assets.Px;
import yaleville.assets.WardrobeArt;
import yaleville.audio.Sfx;
import yaleville.model.Catalog;
import yaleville.model.Game;
import yaleville.model.GameConstants;
import yaleville.model.Inventory;
import yaleville.model.Item;
import yaleville.model.Player;
import yaleville.quest.Quest;
import yaleville.quest.Tier;
import yaleville.render.Lighting;
import yaleville.render.Particles;
import yaleville.render.WorldRenderer;
import yaleville.save.SaveCodec;
import yaleville.save.SaveManager;
import yaleville.save.Settings;
import yaleville.story.Cast;
import yaleville.story.Story;
import yaleville.ui.ConfirmDialog;
import yaleville.ui.DialogBox;
import yaleville.ui.DialogBox.Choice;
import yaleville.ui.Fx;
import yaleville.ui.Gfx;
import yaleville.ui.Hud;
import yaleville.ui.JournalPanel;
import yaleville.ui.MapPanel;
import yaleville.ui.ShopPanel;
import yaleville.ui.TitleScreen;
import yaleville.ui.UiActions;
import yaleville.ui.UiManager;
import yaleville.world.Exit;
import yaleville.world.MapFactory;
import yaleville.world.Npc;
import yaleville.world.NpcSpot;
import yaleville.world.Prop;
import yaleville.world.World;
import yaleville.world.WorldMap;

/*
 * Kode di bawah ini berfungsi menghubungkan logika (model & quest) dengan dunia RPG yang bisa dijelajahi,
 * UI pixel, efek, suara, dan simpan/muat. Semua alur asli dipertahankan (bicara, terima quest,
 * lapor, belanja, aktivitas, tidur, papan) dan kini dipicu dengan berjalan lalu berinteraksi
 */
public final class GameController implements UiActions, TitleScreen.Actions {
    public enum Screen { TITLE, SELECT, LOADING, PLAY }

    private static final double AUTOSAVE_SECONDS = 45;
    private static final int D = CharacterArt.DOWN, U = CharacterArt.UP;

    // komponen
    private final UiManager ui = new UiManager();
    private final Fx fx = new Fx();
    private final WorldRenderer renderer = new WorldRenderer();
    private final DialogBox dialog = new DialogBox(this::lookOf);
    private final Hud hud;
    private final JournalPanel journal = new JournalPanel(this);
    private final ShopPanel shop = new ShopPanel(this);
    private final MapPanel mapPanel = new MapPanel(this);
    private final TitleScreen title;
    private final ConfirmDialog confirm = new ConfirmDialog();
    private final Runnable onExit;
    private final Runnable onWindowToggle;

    // state
    private Game game = new Game();
    private Screen screen = Screen.TITLE;
    private World world;
    private World titleWorld;
    private final Map<String, WorldMap> maps = new ConcurrentHashMap<>();
    private int mapsSeason = -1;
    private boolean introSeen;
    private double t, autosaveTimer, savedFlash;
    private int phaseFrom, phaseTo;
    private double phaseBlend = 1;
    private double fade;
    private int fadeDir;
    private Runnable fadeMid;
    private final ArrayDeque<Story.Line> queue = new ArrayDeque<>();
    private Runnable afterLines;
    private boolean busy;
    private final List<double[]> timerT = new ArrayList<>();
    private final List<Runnable> timerR = new ArrayList<>();
    private final Set<KeyCode> held = EnumSet.noneOf(KeyCode.class);
    private String talkingTo;
    private int talkCounter;
    private double loadT, loadProgress;
    private volatile boolean loadReady;
    private Runnable loadDone;
    private String loadTip = "";
    private World.Target focus;
    private double effectTimer;

    // ukuran layar
    private int scale = 4;
    private double uiScale = 2, uiW = 640, uiH = 360, canvasW = 1280, canvasH = 720;

    public GameController(String version, Runnable onExit, Runnable onWindowToggle) {
        this.onExit = onExit;
        this.onWindowToggle = onWindowToggle;
        this.title = new TitleScreen(this, version);
        this.hud = new Hud(new Hud.Buttons() {
            public void bag() { togglePanel(JournalPanel.BAG); }
            public void quests() { togglePanel(JournalPanel.QUEST); }
            public void achievements() { togglePanel(JournalPanel.ACHIEVEMENT); }
            public void collection() { togglePanel(JournalPanel.COLLECTION); }
            public void profile() { togglePanel(JournalPanel.PROFILE); }
            public void map() { toggleMap(); }
            public void sound() { toggleSound(); }
            public void menu() { requestBackToTitle(); }
        });
        dialog.setOnAdvance(this::nextLine);
        Sfx.setMuted(Settings.loadMuted());
    }

    // akses terkait UI & uji
    @Override
    public void toast(String message) {
        fx.toast(message, "star");
    }
    @Override public Game game() { return game; }
    public World world() { return world; }
    public Screen screen() { return screen; }
    public DialogBox dialog() { return dialog; }
    public JournalPanel journal() { return journal; }
    public ShopPanel shop() { return shop; }
    public MapPanel mapPanel() { return mapPanel; }
    public ConfirmDialog confirmDialog() { return confirm; }
    public UiManager ui() { return ui; }
    public boolean isBusy() { return busy || fadeDir != 0 || screen == Screen.LOADING; }
    public boolean isPlaying() { return screen == Screen.PLAY; }
    public World.Target focus() { return focus; }

    @Override public String currentLocation() { return world == null ? "square" : world.map.id; }

    @Override public Look playerLook() { return CastLooks.player(game.getPlayer().getAvatar(), game.getCollection()); }

    private Look lookOf(String id) {
        if (Cast.HERO.equals(id)) return playerLook();
        return CastLooks.of(id);
    }

    // peta
    private WorldMap map(String id) {
        int season = game.getSeason();
        if (season != mapsSeason) {
            maps.clear();
            Lighting.clear();
            mapsSeason = season;
        }
        if (id.equals("home")) {
            WorldMap old = maps.remove("home");
            if (old != null) Lighting.forget(old);
        }
        return maps.computeIfAbsent(id, k -> MapFactory.build(k, game));
    }

    // layar judul
    public void showTitle() {
        screen = Screen.TITLE;
        closePanels();
        dialog.hide();
        fx.clear();
        if (titleWorld == null) {
            titleWorld = new World(CastLooks.of("nara"));
            titleWorld.enter(MapFactory.build("square", new Game()), -40, 200, D);
            titleWorld.cameraLocked = true;
        }
        fade = 1;
        fadeDir = -1;
    }

    @Override
    public void newGame() {
        if (SaveManager.exists()) {
            SaveManager.Summary s = SaveManager.summary();
            String info = s == null ? "" : " (Hari " + s.day() + ", Level " + s.level() + ")";
            confirm.ask("Mulai petualangan baru?", "Progres yang tersimpan" + info
                    + " akan diganti dengan permainan baru. Lanjutkan?", "Mulai baru", () -> screen = Screen.SELECT);
        } else {
            screen = Screen.SELECT;
        }
    }

    @Override public void back() { screen = Screen.TITLE; }

    @Override
    public void chooseAvatar(String avatar) {
        Sfx.confirm();
        SaveManager.delete();
        game = new Game();
        game.getPlayer().setAvatar(avatar);
        introSeen = false;
        maps.clear();
        mapsSeason = -1;
        startLoading(() -> enterWorld("square", -1, -1, D, true));
    }

    @Override
    public void continueGame() {
        SaveCodec.Saved s = SaveManager.load();
        if (s == null) {
            fx.toast("Tidak ada data simpanan yang bisa dimuat.", "save");
            return;
        }
        Sfx.confirm();
        game = s.game();
        introSeen = s.session().introSeen();
        maps.clear();
        mapsSeason = -1;
        SaveCodec.Session ss = s.session();
        String loc = Story.loc(ss.location()).id();
        startLoading(() -> enterWorld(loc, ss.x(), ss.y(), D, false));
    }

    @Override public void exit() { exitGame(); }

    private void startLoading(Runnable done) {
        screen = Screen.LOADING;
        loadT = 0;
        loadProgress = 0;
        loadReady = false;
        loadDone = done;
        loadTip = Story.hint((int) (System.nanoTime() / 1000) % 7);
        Game g = game;
        Thread th = new Thread(() -> {
            try {
                int season = g.getSeason();
                String[] ids = {"square", "park", "hall", "gym", "library", "shop", "rahma"};
                for (int i = 0; i < ids.length; i++) {
                    WorldMap m = MapFactory.build(ids[i], g);
                    Lighting.overlay(m, g.getSlot());
                    maps.put(ids[i], m);
                    loadProgress = (i + 1) / (ids.length + 2.0);
                }
                mapsSeason = season;
                for (Cast.Npc n : Cast.all()) CharacterArt.frames(CastLooks.of(n.id()));
                CharacterArt.frames(CastLooks.player(g.getPlayer().getAvatar(), g.getCollection()));
                loadProgress = 1;
            } catch (RuntimeException e) {
                e.printStackTrace();
            }
            loadReady = true;
        }, "memuat-dunia");
        th.setDaemon(true);
        th.start();
    }

    private void enterWorld(String loc, double x, double y, int dir, boolean intro) {
        screen = Screen.PLAY;
        world = new World(playerLook());
        WorldMap m = map(loc);
        if (x >= 0 && m.blockedAt(x, y)) x = y = -1;
        world.enter(m, x, y, dir);
        phaseFrom = phaseTo = game.getSlot();
        phaseBlend = 1;
        Sfx.setNight(game.getSlot() >= 3);
        renderer.particles.clear();
        fx.clear();
        fade = 1;
        fadeDir = -1;
        autosaveTimer = 0;
        arrive(loc);
        if (intro && !introSeen) {
            introSeen = true;
            saveNow();
            later(0.6, () -> play(Story.prologue("arka".equals(game.getPlayer().getAvatar()) ? "Arka" : "Nara"), this::endTalk));
        }
    }

    // siklus permainan
    public void requestBackToTitle() {
        if (screen != Screen.PLAY || isBusy()) return;
        closePanels();
        confirm.ask("Kembali ke menu utama?", "Progres sudah tersimpan otomatis. Kamu bisa melanjutkan kapan saja.",
                "Ke menu utama", this::backToTitle);
    }

    public void backToTitle() {
        saveNow();
        queue.clear();
        afterLines = null;
        busy = false;
        timerT.clear();
        timerR.clear();
        showTitle();
    }

    public void saveNow() {
        if (screen != Screen.PLAY || world == null) return;
        SaveCodec.Session s = new SaveCodec.Session(world.map.id, (int) Math.round(world.player.x), (int) Math.round(world.player.y), introSeen);
        if (SaveManager.save(game, s)) savedFlash = 1.6;
    }

    public void exitGame() {
        saveNow();
        onExit.run();
    }

    // perpindahan
    private void startFade(Runnable mid) {
        if (fadeDir != 0) return;
        fadeMid = mid;
        fadeDir = 1;
    }

    // Berpindah ke lokasi lain dengan transisi fade pixel; x/y negatif = titik muncul bawaan
    private void goTo(String loc, double x, double y, int dir) {
        closePanels();
        dialog.hide();
        world.frozen = true;
        Sfx.door();
        startFade(() -> {
            world.enter(map(loc), x, y, dir);
            world.frozen = false;
            renderer.particles.clear();
            arrive(loc);
            saveNow();
        });
    }

    private void arrive(String loc) {
        Story.Loc l = Story.loc(loc);
        fx.card(l.name(), Game.PHASES[game.getSlot()] + "  •  Hari " + game.getDay() + "  •  Musim " + game.getSeasonName());
        for (String m : game.visit(loc)) questToast(m);
    }

    @Override
    public void travel(String loc) {
        if (world == null || isBusy()) return;
        closePanels();
        if (loc.equals(world.map.id)) return;
        goTo(loc, -1, -1, D);
    }

    private void onExit(Exit e) {
        if (e.target().equals("square") && world.map.interior) {
            double[] o = MapFactory.outsideOf(world.map.id);
            goTo("square", o[0], o[1], D);
        } else {
            goTo(e.target(), e.spawnX(), e.spawnY(), e.facing());
        }
    }

    // dialog
    private void play(List<Story.Line> lines, Runnable after) {
        queue.clear();
        queue.addAll(lines);
        afterLines = after;
        nextLine();
    }

    private void say(String who, String text, Runnable after) { play(List.of(new Story.Line(who, text)), after); }

    private void ask(String who, String text, Face face, String tag, List<Choice> choices) {
        queue.clear();
        afterLines = null;
        dialog.show(who, text, face, tag);
        dialog.setChoices(choices);
    }

    private void nextLine() {
        Story.Line l = queue.poll();
        if (l == null) {
            Runnable r = afterLines;
            afterLines = null;
            if (r != null) r.run();
            else endTalk();
            return;
        }
        dialog.show(l.speaker(), l.text(), l.face(), null);
        if (l.speaker().equals(Cast.HERO)) hud.mood(l.face(), 3);
    }

    // Mengakhiri percakapan: dialog ditutup, warga kembali beraktivitas
    private void endTalk() {
        dialog.hide();
        queue.clear();
        afterLines = null;
        if (world != null) {
            for (Npc n : world.npcs) n.talking = false;
            world.frozen = false;
        }
        talkingTo = null;
    }

    // interaksi
    public void interact() {
        if (world == null || isBusy() || dialog.isVisible() || anyPanel()) return;
        World.Target tg = world.findTarget();
        if (tg != null) interact(tg);
    }

    public void interact(World.Target tg) {
        world.pending = null;
        world.player.path.clear();
        world.player.face(tg.x(), tg.y());
        world.player.interactT = 0.25;
        String a = tg.action();
        if (a.startsWith("npc:")) { 
            talkTo(a.substring(4)); return; 
        }
        if (a.startsWith("door:")) {
            String target = a.substring(5);
            goTo(target, -1, -1, U);
            return;
        }
        Prop p = tg.prop();
        switch (a) {
            case "board" -> board();
            case "bench" -> rest("bench", p, 10, "Kamu duduk santai di bangku. Angin sepoi-sepoi membuatmu segar kembali.");
            case "gazebo" -> rest("gazebo", p, 10, "Kamu beristirahat di gazebo sambil mendengar bebek bercengkerama.");
            case "hall_show" -> rest("hall_show", p, 5, "Kamu menikmati musik, tarian, dan cerita dari warga Yaleville. Suasananya hangat dan membuatmu kembali bersemangat.");
            case "fountain" -> fountain();
            case "walk" -> activityWalk();
            case "festival" -> festival();
            case "cart" -> say(Cast.NARRATOR, Story.inspect("cart", game.getSeason(), game.getSlot()), null);
            case "bed" -> confirmSleep();
            case "wardrobe" -> togglePanel(JournalPanel.PROFILE);
            case "desk" -> {
                saveNow();
                fx.toast("Kamu menulis jurnal harian. Progres tersimpan.", "save");
                togglePanel(JournalPanel.QUEST);
            }
            case "treadmill" -> activity("GYM", "GYM", 25, 5, "RUN", p, p.x + 12, p.y + 37, -7, U, 2.6);
            case "dumbbell" -> activity("GYM", "LIFT", 20, 5, "LIFT", p, p.cx(), p.solid[1] + p.solid[3] + 6, 0, U, 2.4);
            case "punch" -> activity("GYM", "PUNCH", 20, 5, "PUNCH", p, p.x + 8, p.y + 46, 0, U, 2.4);
            case "yoga" -> activity("GYM", "YOGA", 15, 5, "YOGA", p, p.x + 8, p.y + 26, 0, D, 2.8);
            case "study" -> activity("STUDY", "STUDY", 15, 0, "SIT", p, p.cx(), p.solid[1] + p.solid[3] + 6, 0, U, 2.6);
            case "bigshelf" -> readShelf(p);
            case "research" -> research();
            case "shop" -> openShop(ShopPanel.Mode.FOOD);
            case "boutique" -> openShop(ShopPanel.Mode.BOUTIQUE);
            case "catalog" -> openShop(ShopPanel.Mode.CATALOG);
            case "cooler" -> drink("cooler", 5, Story.inspect("cooler", 0, 0));
            case "tea" -> tea();
            case "photo" -> photo();
            case "aquarium", "gramophone" -> {
                if (a.equals("gramophone")) for (int i = 0; i < 4; i++) renderer.particles.add(Particles.Kind.NOTE, p.x + 8 + i * 3, p.y + 4, (i - 1.5) * 4, -10, 2.2, 0xFF5A3A8A);
                say(Cast.NARRATOR, Story.inspect(a, game.getSeason(), game.getSlot()), null);
            }
            default -> say(Cast.NARRATOR, Story.inspect(a, game.getSeason(), game.getSlot()), null);
        }
    }

    private void questToast(String m) {
        fx.toast(m, m.startsWith("Quest") ? "quest" : m.startsWith("Achievement") 
        ? "trophy" : "star");
        if (m.startsWith("Quest")) {
            Sfx.achieve();
            renderer.particles.burst(world.player.x, world.player.y - 20, 18, 
                new int[]{0xFFF2C14E, 0xFFFFFFFF, 0xFF8BD06F}, 50);
        }
    }

    private void floatAtPlayer(String text, String icon, int color, double dx) {
        double[] s = worldToUi(world.player.x, world.player.y - 26);
        fx.floater(text, icon, s[0] + dx, s[1], color);
    }

    private double[] worldToUi(double wx, double wy) {
        double k = scale / uiScale;
        return new double[]{(wx - Math.round(world.camX)) * k, (wy - Math.round(world.camY)) * k};
    }

    // warga
    private void talkTo(String id) {
        Npc n = world.npc(id);
        if (n == null) return;
        if (World.isAnimal(id)) {
            boolean grey = world.map.interior;
            for (int i = 0; i < 3; i++) renderer.particles.add(Particles.Kind.HEART, 
                n.x - 3 + i * 3, n.y - 12, (i - 1) * 4, -12, 1.4, 0xFFE86F9A);
            Sfx.blip();
            say(Cast.NARRATOR, grey ? "Mochi, kucing abu-abu Bu Rahma, menggeliat manja di pangkuanmu."
                    : "Kamu mengelus Jeruk, si kucing oranye. Dia mendengkur senang.", null);
            return;
        }
        talkingTo = id;
        n.talking = true;
        n.path.clear();
        n.face(world.player.x, world.player.y);
        world.player.face(n.x, n.y);
        world.frozen = true;
        boolean first = !game.todaySet().contains("talk:" + id);
        for (String m : game.talk(id)) questToast(m);
        if (first) {
            renderer.particles.add(Particles.Kind.HEART, n.x, n.y - 28, 0, -10, 1.2, 0xFFE86F9A);
        }
        Cast.Npc c = Cast.get(id);
        if (c != null && !c.main() && game.quests().ofNpc(id) == null) {
            ambientMenu(id, Story.greeting(id, game.getSlot()));
            return;
        }
        if (heartReady(id)) {
            play(Story.heartEvent(id), () -> {
                game.setFlag("heart:" + id);
                String gift = Story.HEART_GIFT.get(id);
                boolean fresh = game.unlock(gift);
                for (String a : game.refreshAchievements()) achievementToast(a);
                fx.banner("CERITA HATI", Cast.shortName(id) + " • " + Catalog.get(gift).name(), Fx.Banner.ACHIEVE, 3.0);
                Sfx.achieve();
                n.bounce = 1;
                for (int i = 0; i < 8; i++) 
                    renderer.particles.add(Particles.Kind.HEART, n.x - 8 + i * 2, n.y - 26, (i - 4) * 5, -14 - i, 1.8, 0xFFE86F9A);
                if (fresh) 
                    fx.toast("Hadiah cerita: " + Catalog.get(gift).name() + " (" + Catalog.get(gift).category().label() + ")", "gift");
                saveNow();
                npcMenu(id, "Terima kasih sudah mendengarkan ceritaku.");
            });
            return;
        }
        npcMenu(id, Story.greeting(id, game.getSlot()));
    }

    private boolean heartReady(String id) {
        return Story.HEART_GIFT.containsKey(id) && game.hearts(id) >= 3 && !game.flag("heart:" + id);
    }

    private void npcMenu(String id, String text) {
        Quest q = game.quests().ofNpc(id);
        Inventory inv = game.getPlayer().getInventory();
        List<Choice> cs = new ArrayList<>();
        Face face = Face.SMILE;
        if (q != null) {
            switch (q.getState()) {
                case AVAILABLE -> cs.add(new Choice("Ada yang bisa kubantu?", "quest", 
                () -> offerQuest(q, id)));
                case READY -> { cs.add(new Choice("Laporkan: " + q.getTitle(), "gift", 
                () -> turnInNpc(q, id))); face = Face.HAPPY; }
                case ACTIVE -> {
                    if (q.canTurnIn(inv)) { 
                        cs.add(new Choice("Serahkan: " + q.getTitle(), "gift", 
                        () -> turnInNpc(q, id))); 
                        face = Face.HAPPY; 
                    }
                    else cs.add(new Choice("Tentang quest \"" + q.getTitle() + "\"", "quest", 
                    () -> progressLine(q, id)));
                }
                default -> { }
            }
        }
        switch (id) {
            case "sari" -> cs.add(new Choice("Belanja di swalayan", "coin", 
            () -> openShop(ShopPanel.Mode.FOOD)));
            case "dina" -> {
                cs.add(new Choice("Cara mendapatkan KP", "knowledge", () -> say(id,
                        "Setiap kali kamu membaca satu pengetahuan dari rak buku besar di perpustakaan, kamu mendapatkan +1 KP. "
                                + "Beberapa hadiah quest juga bisa memberikan KP tambahan. Kumpulkan KP, lalu datang ke Sudut Riset untuk menukarnya dengan keahlian permanen. "
                                + "KP-mu sekarang: " + game.getPlayer().getKnowledge() + ".",
                        () -> npcMenu(id, "Semoga membantu! Mau membahas hal lain?"))));
                cs.add(new Choice("Sudut riset", "knowledge", this::research));
            }
            case "rahma" -> cs.add(new Choice("Minum teh bersama", "heart", this::tea));
            case "lurah" -> cs.add(new Choice("Tentang Papan Quest", "quest", 
            () -> say(id, "Papan kayu di dekat air mancur berisi tantangan harian, mingguan, dan epik. Ambil yang kamu suka!", 
            () -> npcMenu(id, "Ada lagi?"))));
            default -> { }
        }
        cs.add(new Choice("Ngobrol", "talk", () -> {
            String line = q != null && q.getState() == Quest.State.DONE 
            && talkCounter % 2 == 0 ? Story.doneLine(id) : Story.smallTalk(id, talkCounter);
            talkCounter++;
            play(List.of(new Story.Line(id, line, Face.HAPPY)), 
            () -> npcMenu(id, "Ada lagi yang mau kamu bicarakan?"));
        }));
        cs.add(new Choice("Sampai jumpa", "door", this::endTalk));
        ask(id, text, face, game.hearts(id) > 0 ? "♥ " + game.hearts(id) : null, cs);
    }

    private void ambientMenu(String id, String text) {
        List<Choice> cs = new ArrayList<>();
        int cost = Story.favorCost(id);
        if (!game.helpedToday(id)) {
            String label = switch (id) {
                case "tono" -> "Bantu menyapu (-" + cost + " energi)";
                case "lala" -> "Cari bola Lala (-" + cost + " energi)";
                case "seno" -> "Bantu merapikan kabel (-" + cost + " energi)";
                case "maya" -> "Bantu menata properti (-" + cost + " energi)";
                default -> "Bantu menyiram bunga (-" + cost + " energi)";
            };
            cs.add(new Choice(label, "heart", () -> favor(id)));
        }
        cs.add(new Choice("Ngobrol", "talk", () -> {
            talkCounter++;
            say(id, Story.chatter(id, talkCounter), () -> ambientMenu(id, "Ada lagi?"));
        }));
        cs.add(new Choice("Sampai jumpa", "door", this::endTalk));
        ask(id, game.helpedToday(id) ? text : Story.favorPrompt(id), Face.SMILE, null, cs);
    }

    private void favor(String id) {
        Player p = game.getPlayer();
        int e0 = p.getEnergy();
        int previousSlot = game.getSlot();
        List<String> m = game.help(id, Story.favorCost(id));
        if (p.getEnergy() >= e0) {
            Sfx.error();
            hud.mood(Face.WORRIED, 3);
            say(Cast.NARRATOR, m.get(0), null);
            return;
        }
        syncTimePhase(previousSlot);
        dialog.hide();
        Npc n = world.npc(id);
        String pose = id.equals("tono") ? "SWEEP" : id.equals("wulan") ? "WATER" : "LIFT";
        cutscene(pose, null, Double.NaN, 0, 0, world.player.dir, 2.0, () -> {
            Sfx.confirm();
            floatAtPlayer("-" + Story.favorCost(id) + " energi", "energy", 0xFFFFB454, -30);
            floatAtPlayer("+10 XP  +5", "coin", Pal.GOLD4, 30);
            if (n != null) n.bounce = 1;
            for (String x : m.subList(1, m.size())) {
                if (x.startsWith("Achievement: ")) achievementToast(x.substring(13));
                else questToast(x);
            }
            say(id, Story.favorThanks(id), () -> {
                if (p.getEnergy() <= 0) finishEnergyAction(new ArrayList<>());
                else { saveNow(); endTalk(); }
            });
        });
    }

    private void offerQuest(Quest q, String npc) {
        String summary = "Quest: " + q.getTitle() + "  [" 
        + q.getTier().getLabel() + "]\nTujuan: " + q.objective()
                + "\nHadiah: " + q.xpReward() + " XP + bonus streak" 
                + (q.getBonus().hasExtras() ? " + " + String.join(", ", game.describeReward(q.getBonus())) : "");
        play(List.of(new Story.Line(npc, q.getDescription(), Face.NEUTRAL)), () ->
                ask(npc, summary, Face.SMILE, "QUEST BARU", List.of(
                        new Choice("Terima quest", "check", () -> acceptQuest(q, npc)),
                        new Choice("Nanti saja", "close", 
                        () -> npcMenu(npc, "Baiklah, kabari aku kalau kamu siap.")))));
    }

    private void acceptQuest(Quest q, String npc) {
        q.accept();
        Sfx.confirm();
        floatAtPlayer("Quest diterima!", "quest", Pal.GOLD4, 0);
        hud.mood(Face.HAPPY, 2);
        saveNow();
        play(List.of(new Story.Line(Cast.HERO, Story.heroAccept(), Face.HAPPY),
                new Story.Line(npc, Story.acceptLine(npc) + "\n(" + q.getHint() + ")", Face.HAPPY)), this::endTalk);
    }

    private void progressLine(Quest q, String npc) {
        String extra = "";
        List<String> missing = game.hallPerformersMissing();
        if (q.getId().equals(yaleville.quest.QuestCatalog.HALL_QUEST) && !missing.isEmpty()) {
            List<String> names = new ArrayList<>();
            for (String m : missing) names.add(Cast.shortName(m));
            extra = "\nBelum disapa: " + String.join(" dan ", names) + ".";
        }
        play(List.of(new Story.Line(npc, "Belum selesai ya, semangat!\nTujuan: " 
        + q.objective() + extra + "\nPetunjuk: " + q.getHint(), Face.SMILE)),
                () -> npcMenu(npc, "Ada lagi?"));
    }

    private void turnInNpc(Quest q, String npc) {
        Npc n = world.npc(npc);
        if (n != null) n.bounce = 1;
        rewardSequence(q, npc);
    }

    // Melaporkan quest: hadiah, animasi, banner, level up, prestasi, dan ending jika ada
    private void rewardSequence(Quest q, String speaker) {
        int lv0 = game.getPlayer().getLevel();
        int previousSlot = game.getSlot();
        java.util.Set<String> owned = new java.util.HashSet<>(game.getCollection().unlocked());
        List<String> msgs = game.turnIn(q);
        syncTimePhase(previousSlot);
        List<String> newWear = new ArrayList<>();
        for (String u : game.getCollection().unlocked()) {
            Catalog.Def d = Catalog.get(u);
            if (!owned.contains(u) && d != null && d.category().wearable()) newWear.add(u);
        }
        Game.RewardResult r = game.getLastResult();
        Sfx.questComplete();
        hud.mood(Face.HAPPY, 4);
        world.player.bounce = 1;
        fx.banner("QUEST SELESAI!", q.getTitle(), Fx.Banner.QUEST, 2.6);
        floatAtPlayer("+" + r.xp() + " XP", "xp", Pal.GOLD4, -26);
        double[] s = worldToUi(world.player.x, world.player.y - 16);
        fx.coinsFly(s[0], s[1], r.coins());
        renderer.particles.burst(world.player.x, world.player.y - 14, 40, 
            new int[]{0xFFF2C14E, 0xFFFFFFFF, 0xFF8BD06F, 0xFFE86F9A}, 70);
        List<Story.Line> lines = new ArrayList<>();
        if (speaker != null && !Cast.BOARD.equals(speaker)) 
            lines.add(new Story.Line(speaker, Story.thanks(speaker), Face.HAPPY));
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < Math.min(2, msgs.size()); i++) 
            sb.append(msgs.get(i)).append('\n');
        lines.add(new Story.Line(Cast.NARRATOR, sb.toString().trim()));
        List<String> ach = new ArrayList<>();
        StringBuilder extra = new StringBuilder();
        for (int i = 2; i < msgs.size(); i++) {
            String m = msgs.get(i);
            if (m.startsWith("Achievement: ")) 
                ach.add(m.substring(13));
            else if (!m.startsWith("Level")) 
                extra.append(m).append('\n');
        }
        if (extra.length() > 0) 
            lines.add(new Story.Line(Cast.NARRATOR, extra.toString().trim()));
        boolean levelUp = game.getPlayer().getLevel() > lv0;
        if (levelUp) {
            int lv = game.getPlayer().getLevel();
            lines.add(new Story.Line(Cast.NARRATOR, "Level naik! Sekarang Level " 
            + lv + " (" + game.getPlayer().getTitle() + ")."));
            later(2.0, () -> {
                Sfx.levelUp();
                world.player.bounce = 1;
                fx.confetti(140, uiW);
                fx.banner("LEVEL UP!", "Level " + lv + "  •  " 
                + game.getPlayer().getTitle(), Fx.Banner.LEVEL, 3.2);
                for (int i = 0; i < 20; i++) 
                    renderer.particles.add(Particles.Kind.SPARKLE, world.player.x + (i % 5 - 2) * 4, 
                    world.player.y - 10 - i, (i % 5 - 2) * 6, -20, 1.6, 0xFFF2C14E);
            });
        }
        if (!ach.isEmpty()) 
            later(levelUp ? 5.4 : 2.7, () -> { for (String a : ach) achievementToast(a); });
        saveNow();
        String id = q.getId();
        Runnable after = this::endTalk;
        if (id.equals("lurah") && !game.flag("ending:lurah")) 
            after = () -> ending("lurah", Story.ending(), "WARGA TELADAN", "Terima kasih telah bermain! Kisahmu berlanjut setiap hari.");
        else if (id.equals("heart") && !game.flag("ending:heart")) 
            after = () -> ending("heart", Story.heartEnding(), "HATI YALEVILLE", "Legendary Community Trophy • 1000 XP");
        else if (id.equals("legacy") && !game.flag("ending:legacy")) 
            after = () -> ending("legacy", Story.legacyEnding(), "LEGENDA YALEVILLE", "Busana Legenda • Kompas Warisan • Ending Spesial");
        if (!newWear.isEmpty()) {
            Runnable end = after;
            after = () -> offerWardrobe(newWear, 0, end);
        }
        play(lines, after);
    }

    // Menampilkan pakaian hadiah satu per satu dan menawarkan untuk langsung dipakai
    private void offerWardrobe(List<String> ids, int i, Runnable done) {
        if (i >= ids.size()) {
            fx.clearShowcase();
            if (done != null) done.run();
            return;
        }
        if (fx.bannerActive()) {
            // tunggu banner LEVEL UP/QUEST selesai agar etalase tidak tertimpa
            dialog.hide();
            later(0.4, () -> offerWardrobe(ids, i, done));
            return;
        }
        Catalog.Def d = Catalog.get(ids.get(i));
        Px art = WardrobeArt.hasGarment(d.id()) ? WardrobeArt.garment(d.id()) : IconArt.get(d.id());
        fx.showcase(art, d.name(), "Baru di lemari • " + d.category().label());
        Sfx.achieve();
        ask(Cast.NARRATOR, d.name() + " masuk ke lemarimu!\n" + d.description(), Face.HAPPY, "PAKAIAN BARU", List.of(
                new Choice("Pakai sekarang", "check", () -> {
                    equip(d.category(), d.id());
                    floatAtPlayer("Ganti gaya!", "heart", Pal.GOLD4, 0);
                    offerWardrobe(ids, i + 1, done);
                }),
                new Choice("Simpan di lemari", "bag", () -> offerWardrobe(ids, i + 1, done))));
    }

    private void achievementToast(String name) {
        Sfx.achieve();
        fx.toast("Prestasi terbuka: " + name + "!", "trophy");
    }

    // Adegan ending: warga utama berkumpul di air mancur alun-alun, lalu kembang api
    private void ending(String key, List<Story.Line> lines, String banner, String sub) {
        game.setFlag("ending:" + key);
        dialog.hide();
        world.frozen = true;
        busy = true;
        startFade(() -> {
            world.enter(map("square"), 320, 238, U);
            world.frozen = true;
            String[] ids = {"bayu", "sari", "dina", "rahma", "anto", "lurah"};
            double[][] pos = {{284, 226}, {300, 236}, {340, 236}, {356, 226}, {268, 240}, {320, 214}};
            // Ganti warga utama dengan versi adegan, tanpa menggandakan NPC yang sudah ada di alun-alun.
            Set<String> ceremonyIds = Set.of(ids);
            world.npcs.removeIf(n -> ceremonyIds.contains(n.id));
            NpcSpot lurahHome = world.map.npcs.stream()
                    .filter(spot -> "lurah".equals(spot.id())).findFirst()
                    .orElse(new NpcSpot("lurah", 320, 150, D, 0, null));
            for (int i = 0; i < ids.length; i++) {
                NpcSpot sceneSpot = "lurah".equals(ids[i])
                        ? lurahHome : new NpcSpot(ids[i], pos[i][0], pos[i][1], D, 0, null);
                Npc n = new Npc(sceneSpot, CastLooks.of(ids[i]));
                n.x = pos[i][0];
                n.y = pos[i][1];
                n.face(320, 238);
                n.talking = true;
                world.npcs.add(n);
            }
            world.player.dir = U;
            world.snapCamera();
            busy = false;
            later(0.8, () -> play(lines, () -> {
                Sfx.levelUp();
                fx.fireworks(9);
                fx.confetti(200, uiW);
                fx.banner(banner, sub, Fx.Banner.FINALE, 6.0);
                for (Npc n : world.npcs) n.bounce = 1;
                world.player.bounce = 1;
                saveNow();
                later(6.5, () -> {
                    endTalk();
                    // Semua ending memakai adegan kumpul warga yang sama. Setelah perayaan,
                    // seluruh NPC kembali ke rutinitas dengan berjalan, bukan di-reset/di-teleport.
                    sendGatheredResidentsHome();
                });
            }));
        });
    }

    // Setelah semua adegan kumpul warga, NPC berpamitan dan berjalan kembali ke tempat masing-masing.
    // Warga yang bekerja di lokasi lain berjalan sampai pintu bangunannya; Pak Lurah kembali ke alun-alun.
    private void sendGatheredResidentsHome() {
        if (world == null || world.map == null) return;
        WorldMap square = world.map;
        Set<String> pending = new java.util.LinkedHashSet<>();

        for (String id : new String[]{"bayu", "sari", "dina", "rahma", "anto", "lurah"}) {
            Npc npc = world.npc(id);
            if (npc == null) continue;

            double targetX;
            double targetY;
            if ("lurah".equals(id)) {
                NpcSpot home = square.npcs.stream()
                        .filter(spot -> "lurah".equals(spot.id())).findFirst()
                        .orElse(new NpcSpot("lurah", 320, 150, D, 0, null));
                targetX = home.x();
                targetY = home.y();
            } else {
                Cast.Npc resident = Cast.get(id);
                Exit door = resident == null ? null : square.exits.stream()
                        .filter(exit -> resident.location().equals(exit.target())).findFirst().orElse(null);
                if (door == null) continue;
                targetX = door.x() + door.w() / 2.0;
                targetY = door.y() + door.h() / 2.0;
            }

            if (world.walkNpcTo(id, targetX, targetY)) pending.add(id);
        }

        // NPC bergerak, tetapi pemain tetap terkunci agar adegan pamit tidak terganggu input.
        world.player.path.clear();
        world.inX = world.inY = 0;
        world.frozen = false;
        busy = true;
        if (pending.isEmpty()) {
            busy = false;
            saveNow();
        } else {
            checkGatheredResidentsHome(pending, 0);
        }
    }

    private void checkGatheredResidentsHome(Set<String> pending, int elapsedTicks) {
        if (world == null) {
            busy = false;
            return;
        }
        List<String> arrived = new ArrayList<>();
        for (String id : new ArrayList<>(pending)) {
            Npc npc = world.npc(id);
            if (npc == null) {
                arrived.add(id);
                continue;
            }
            if (npc.path.isEmpty() && !npc.moving) {
                if ("lurah".equals(id)) {
                    NpcSpot home = world.map.npcs.stream()
                            .filter(spot -> "lurah".equals(spot.id())).findFirst()
                            .orElse(new NpcSpot("lurah", 320, 150, D, 0, null));
                    npc.x = home.x();
                    npc.y = home.y();
                    npc.dir = home.facing();
                    npc.pose = home.activity();
                    npc.talking = false;
                } else {
                    // Warga menghilang hanya setelah mencapai ambang pintu tujuan.
                    world.npcs.remove(npc);
                }
                arrived.add(id);
            }
        }
        pending.removeAll(arrived);

        if (pending.isEmpty() || elapsedTicks >= 180) {
            // Jangan teleport NPC yang belum sampai jika ada jalur yang terhambat; biarkan mereka tampak di dunia.
            for (String id : pending) {
                Npc npc = world.npc(id);
                if (npc != null) {
                    npc.talking = false;
                    npc.path.clear();
                    npc.moving = false;
                }
            }
            busy = false;
            world.frozen = false;
            saveNow();
            return;
        }
        later(0.1, () -> checkGatheredResidentsHome(pending, elapsedTicks + 1));
    }

    // papan quest
    private void board() {
        world.frozen = true;
        List<Choice> cs = new ArrayList<>();
        for (Quest q : game.quests().board()) {
            String st = switch (q.getState()) {
                case AVAILABLE -> "ambil";
                case ACTIVE -> q.progressText();
                case READY -> "klaim!";
                case DONE -> "selesai";
            };
            String tier = q.getTier() == Tier.HARIAN ? "Harian" : q.getTier() == Tier.MINGGUAN ? "Mingguan" : "EPIC";
            String icon = q.getState() == Quest.State.READY ? "gift" : q.getState() == Quest.State.DONE ? "check" : "quest";
            cs.add(new Choice("[" + tier + "] " + q.getTitle() + "  —  " + st, icon, () -> boardDetail(q)));
        }
        cs.add(new Choice("Tutup papan", "close", this::endTalk));
        ask(Cast.BOARD, "PAPAN QUEST YALEVILLE\nPilih tantangan. Quest harian kembali setiap pagi, mingguan setiap 7 hari.", 
        Face.SMILE, null, cs);
    }

    private void boardDetail(Quest q) {
        String text = q.getTitle() + "  [" + q.getTier().getLabel() + "]\n" + q.getDescription() + "\nTujuan: " + q.objective()
                + "\nHadiah: " + q.xpReward() + " XP" + (q.getBonus().coins() > 0 ? ", " + q.getBonus().coins() + " koin" : "")
                + (q.getBonus().hasExtras() ? ", " + String.join(", ", game.describeReward(q.getBonus())) : "");
        List<Choice> cs = new ArrayList<>();
        switch (q.getState()) {
            case AVAILABLE -> cs.add(new Choice("Ambil quest", "check", () -> {
                q.accept();
                Sfx.confirm();
                floatAtPlayer("Quest diambil!", "quest", Pal.GOLD4, 0);
                for (String m : game.fire(yaleville.quest.GameEvent.check())) questToast(m);
                saveNow();
                board();
            }));
            case READY -> cs.add(new Choice("Klaim hadiah", "gift", () -> rewardSequence(q, Cast.BOARD)));
            default -> { }
        }
        cs.add(new Choice("Kembali", "arrow_r", this::board));
        ask(Cast.BOARD, text, Face.SMILE, q.getState() == Quest.State.DONE ? "SELESAI" : null, cs);
    }

    @Override
    public void claimQuest(Quest q) {
        if (q.getState() != Quest.State.READY || isBusy()) return;
        closePanels();
        world.frozen = true;
        rewardSequence(q, Cast.BOARD);
    }

    /*
     * Aktivitas dengan animasi energi & koin dikurangi, pose karakter dimainkan beberapa detik,
     * adegan naratif, pesan quest, dan waktu maju satu fase
     */
    private void activity(String key, String scene, int energy, int coins, String pose, 
        Prop p, double px, double py, double dy, int dir, double secs) {
        Player pl = game.getPlayer();
        int previousSlot = game.getSlot();
        int e0 = pl.getEnergy(), c0 = pl.getCoins();
        String done = switch (scene) {
            case "GYM" -> "Kamu latihan treadmill 20 menit. Keringat bercucuran!";
            case "LIFT" -> "Kamu angkat beban dengan teknik yang benar.";
            case "PUNCH" -> "Kamu berlatih tinju di samsak sampai napas terengah.";
            case "YOGA" -> "Kamu menyelesaikan sesi yoga. Badan terasa ringan.";
            case "STUDY" -> "Kamu belajar dengan fokus selama 1 jam.";
            default -> "Kamu berjalan santai mengelilingi taman.";
        };
        List<String> m = game.doActivity(key, energy, coins, done);
        if (pl.getEnergy() >= e0) {
            Sfx.error();
            hud.mood(Face.WORRIED, 4);
            say(Cast.NARRATOR, m.get(0), null);
            return;
        }
        syncTimePhase(previousSlot);
        int spentE = e0 - pl.getEnergy(), spentC = c0 - pl.getCoins();
        Sfx.confirm();
        floatAtPlayer("-" + spentE, "energy", 0xFFFFB454, spentC > 0 ? -20 : 0);
        if (spentC > 0) floatAtPlayer("-" + spentC, "coin", Pal.GOLD4, 20);
        cutscene(pose, p, px, py, dy, dir, secs, () -> {
            hud.mood(Face.HAPPY, 3);
            List<Story.Line> lines = new ArrayList<>();
            lines.add(new Story.Line(Cast.NARRATOR, Story.activityScene(scene)));
            lines.add(new Story.Line(Cast.NARRATOR, m.get(0)));
            for (int i = 1; i < m.size(); i++) questToast(m.get(i));
            for (String a : game.refreshAchievements()) achievementToast(a);
            finishEnergyAction(lines);
        });
    }

    // Memainkan pose aktivitas selama beberapa detik
    private void cutscene(String pose, Prop p, double px, double py, 
        double dy, int dir, double secs, Runnable done) {
        dialog.hide();
        busy = true;
        world.frozen = true;
        double ox = world.player.x, oy = world.player.y;
        boolean move = !Double.isNaN(px);
        if (move) {
            world.player.x = px;
            world.player.y = py;
            world.player.drawDy = dy;
        }
        world.player.dir = dir;
        world.player.pose = pose;
        world.player.animT = 0;
        effectTimer = 0;
        later(secs, () -> {
            world.player.pose = null;
            world.player.drawDy = 0;
            if (move) {
                world.player.x = ox;
                world.player.y = oy;
            }
            busy = false;
            done.run();
        });
        activityFx = pose;
        activityProp = p;
    }

    private String activityFx;
    private Prop activityProp;

    // Menyelaraskan transisi pencahayaan setelah model memajukan waktu.
    private void syncTimePhase(int previousSlot) {
        int nextSlot = game.getSlot();
        if (nextSlot != previousSlot) {
            phaseFrom = previousSlot;
            phaseTo = nextSlot;
            phaseBlend = 0;
            Sfx.setNight(nextSlot >= 3);
        }
    }

    // Istirahat, minum air, dan minum teh masing-masing menghabiskan 30 menit.
    private List<String> passThirtyMinutes() {
        int previousSlot = game.getSlot();
        List<String> messages = game.advanceMinutes(GameConstants.MINUTES_PER_HALF_HOUR);
        syncTimePhase(previousSlot);
        return messages;
    }

    private void appendTimeMessages(List<String> messages, List<Story.Line> lines) {
        for (String message : messages) {
            if (message.startsWith("Achievement: ")) achievementToast(message.substring(13));
            else lines.add(new Story.Line(Cast.NARRATOR, message));
        }
    }

    // Simpan aksi dan tangani energi nol sebagai pingsan, lalu bangunkan pemain di rumah.
    private void finishEnergyAction(List<Story.Line> lines) {
        if (game.getPlayer().getEnergy() <= 0) {
            for (String message : game.faint()) {
                if (message.startsWith("Achievement: ")) achievementToast(message.substring(13));
                else lines.add(new Story.Line(Cast.NARRATOR, message));
            }
            if (world != null) world.frozen = true;
            saveNow();
            play(lines, () -> goTo("home", 160, 120, D));
        } else {
            saveNow();
            play(lines, null);
        }
    }

    private void activityWalk() {
        Player pl = game.getPlayer();
        int previousSlot = game.getSlot();
        int e0 = pl.getEnergy();
        List<String> m = game.doActivity("WALK", 10, 0, "Kamu berjalan santai mengelilingi taman.");
        if (pl.getEnergy() >= e0) {
            Sfx.error();
            hud.mood(Face.WORRIED, 4);
            say(Cast.NARRATOR, m.get(0), null);
            return;
        }
        syncTimePhase(previousSlot);
        Sfx.confirm();
        floatAtPlayer("-10", "energy", 0xFFFFB454, 0);
        busy = true;
        world.frozen = true;
        double ox = world.player.x, oy = world.player.y;
        world.player.path.clear();
        double cx = 184, cy = 176, rx = 136, ry = 99;
        double start = Math.atan2((oy - cy) / ry, (ox - cx) / rx);
        for (int i = 0; i <= 24; i++) {
            double a = start + i * Math.PI * 2 / 24;
            world.player.path.add(new double[]{cx + Math.cos(a) * rx, cy + Math.sin(a) * ry});
        }
        world.player.path.add(new double[]{ox, oy});
        Npc anto = world.npc("anto");
        if (anto != null) anto.bounce = 1;
        waitPath(() -> {
            busy = false;
            hud.mood(Face.HAPPY, 3);
            List<Story.Line> lines = new ArrayList<>();
            lines.add(new Story.Line(Cast.NARRATOR, Story.activityScene("WALK")));
            lines.add(new Story.Line(Cast.NARRATOR, m.get(0)));
            for (int i = 1; i < m.size(); i++) questToast(m.get(i));
            for (String a : game.refreshAchievements()) achievementToast(a);
            finishEnergyAction(lines);
        });
    }

    private Runnable pathDone;

    private void waitPath(Runnable r) { pathDone = r; }

    private void readShelf(Prop p) {
        Player pl = game.getPlayer();
        int previousSlot = game.getSlot();
        int e0 = pl.getEnergy();
        List<String> m = game.read(5);
        if (pl.getEnergy() >= e0) {
            Sfx.error();
            say(Cast.NARRATOR, m.get(0), null);
            return;
        }
        syncTimePhase(previousSlot);
        Sfx.pickup();
        floatAtPlayer("-5", "energy", 0xFFFFB454, 0);
        cutscene("SIT", p, Double.NaN, 0, 0, U, 1.6, () -> {
            int n = game.stat("act.READ");
            for (int i = 1; i < m.size(); i++) {
                if (m.get(i).startsWith("Achievement")) achievementToast(m.get(i).substring(13));
                else questToast(m.get(i));
            }
            finishEnergyAction(new ArrayList<>(List.of(
                    new Story.Line(Cast.NARRATOR, "Kamu membuka sebuah buku…\n" + Story.fact(n)))));
        });
    }

    private void research() {
        world.frozen = true;
        List<Choice> cs = new ArrayList<>();
        for (Catalog.Def d : Catalog.byCategory(Catalog.Category.RESEARCH)) {
            boolean has = game.getCollection().has(d.id());
            cs.add(new Choice(d.name() + (has ? "  ✓" : "  (" + d.price() + " KP)"), "knowledge", () -> {
                String r = game.research(d.id());
                boolean ok = r.startsWith("Riset selesai");
                if (ok) {
                    Sfx.achieve();
                    fx.banner("RISET SELESAI", d.name(), Fx.Banner.ACHIEVE, 2.4);
                    saveNow();
                } else Sfx.error();
                say("dina", r, this::research);
            }, !has));
        }
        cs.add(new Choice("Selesai", "close", this::endTalk));
        ask("dina", "Sudut riset Yaleville. Tukar Poin Pengetahuan (punyamu: " + game.getPlayer().getKnowledge()
                + " KP) dengan keahlian permanen.", Face.SMILE, "RISET", cs);
    }

    private void rest(String key, Prop p, int energy, String text) {
        if (!game.todaySet().add(key)) {
            say(Cast.NARRATOR, "Kamu sudah beristirahat di sini hari ini. Ayo lanjutkan petualangan!", null);
            return;
        }
        double bx = p.solid != null ? p.solid[0] + p.solid[2] / 2.0 : p.cx();
        double by = p.solid != null ? p.solid[1] + p.solid[3] - 1 : p.cy();
        cutscene("SIT", p, bx, by + 2, -4, D, 2.2, () -> {
            game.getPlayer().restoreEnergy(energy);
            Sfx.pickup();
            floatAtPlayer("+" + energy, "energy", 0xFF8FE3A8, 0);
            List<Story.Line> lines = new ArrayList<>();
            lines.add(new Story.Line(Cast.NARRATOR, text + " (+" + energy + " energi)"));
            appendTimeMessages(passThirtyMinutes(), lines);
            saveNow();
            play(lines, null);
        });
    }

    private void drink(String key, int energy, String text) {
        if (!game.todaySet().add(key)) {
            say(Cast.NARRATOR, "Kamu sudah minum tadi. Jangan sampai kembung!", null);
            return;
        }
        game.getPlayer().restoreEnergy(energy);
        Sfx.pickup();
        floatAtPlayer("+" + energy, "energy", 0xFF8FE3A8, 0);
        List<Story.Line> lines = new ArrayList<>();
        lines.add(new Story.Line(Cast.NARRATOR, text + " (+" + energy + " energi)"));
        appendTimeMessages(passThirtyMinutes(), lines);
        saveNow();
        play(lines, null);
    }

    private void tea() {
        if (!game.todaySet().add("tea")) {
            say("rahma", "Tehnya sudah habis, Nak. Besok mampir lagi, ya.", null);
            return;
        }
        game.getPlayer().restoreEnergy(15);
        game.addFriendship("rahma", 5);
        Sfx.pickup();
        floatAtPlayer("+15", "energy", 0xFF8FE3A8, 0);
        Npc r = world.npc("rahma");
        if (r != null) renderer.particles.add(Particles.Kind.HEART, r.x, r.y - 28, 0, -10, 1.4, 0xFFE86F9A);
        List<Story.Line> lines = new ArrayList<>();
        lines.add(new Story.Line("rahma", "Teh melati hangat, resep almarhum suamiku. Minumlah pelan-pelan, Nak.", Face.HAPPY));
        lines.add(new Story.Line(Cast.NARRATOR, "Tehnya harum dan manis. Badanmu terasa hangat (+15 energi, persahabatan Bu Rahma naik)."));
        appendTimeMessages(passThirtyMinutes(), lines);
        saveNow();
        play(lines, null);
    }

    private void photo() {
        String base = Story.inspect("photo", 0, 0);
        if (game.hearts("rahma") >= 3) base += "\nSekarang kamu tahu: pria berjas itu Pak Harjo, penjahit terbaik Yaleville.";
        say(Cast.NARRATOR, base, null);
    }

    private void fountain() {
        Player p = game.getPlayer();
        if (game.todaySet().contains("fountain")) {
            say(Cast.NARRATOR, Story.inspect("fountain", 0, 0) + "\nKamu sudah melempar koin hari ini.", null);
            return;
        }
        if (p.getCoins() < 1) {
            say(Cast.NARRATOR, "Kamu tidak punya koin untuk dilempar.", null);
            return;
        }
        ask(Cast.NARRATOR, Story.inspect("fountain", 0, 0), Face.SMILE, null, List.of(
                new Choice("Lempar 1 koin & buat permohonan", "coin", () -> {
                    game.todaySet().add("fountain");
                    p.spendCoins(1);
                    p.addLuck(1);
                    Sfx.coin();
                    renderer.particles.burst(320, 196, 16, new int[]{0xFFBFEAFF, 0xFFFFFFFF, 0xFFF2C14E}, 40);
                    saveNow();
                    say(Cast.NARRATOR, "Plung! Koin berkilau tenggelam. Keberuntungan kecil menyertaimu: quest berikutnya memberi +50% koin.", null);
                }),
                new Choice("Tidak jadi", "close", this::endTalk)));
    }

    private void festival() {
        String[] names = {"Festival Bunga Semi", "Festival Lentera Musim Panas", "Festival Panen Gugur", "Festival Cahaya Musim Dingin"};
        String gift = game.festivalGift();
        if (gift == null) {
            say(Cast.NARRATOR, names[game.getSeason()] + " sedang berlangsung. Kamu sudah menerima hadiah festival musim ini.", null);
            return;
        }
        Sfx.achieve();
        fx.banner(names[game.getSeason()].toUpperCase(), "Hadiah: " + gift, Fx.Banner.ACHIEVE, 2.8);
        fx.confetti(80, uiW);
        for (String a : game.refreshAchievements()) achievementToast(a);
        saveNow();
        say(Cast.NARRATOR, "Selamat datang di " + names[game.getSeason()] + "! Panitia memberimu " + gift + ". Dekorasi ini sudah dipasang di rumahmu.", null);
    }

    // tidur
    private void confirmSleep() {
        world.frozen = true;
        ask(Cast.NARRATOR, "Tidur sampai besok? Energi pulih penuh dan quest harian tersedia lagi.\n"
                        + "Ingat: streak putus kalau satu hari berlalu tanpa menyelesaikan quest.", Face.SMILE, "ISTIRAHAT",
                List.of(new Choice("Tidur", "moon", this::doSleep), new Choice("Belum ngantuk", "close", this::endTalk)));
    }

    private void doSleep() {
        dialog.hide();
        busy = true;
        Prop bed = null;
        for (Prop p : world.map.props) if ("bed".equals(p.interact)) bed = p;
        final Prop b = bed;
        if (b != null) {
            world.player.x = b.x + 13;
            world.player.y = b.y + 30;
            world.player.dir = D;
        }
        world.player.pose = "SIT";
        for (int i = 0; i < 3; i++) {
            final int k = i;
            later(0.3 + i * 0.4, () 
            -> renderer.particles.add(Particles.Kind.ZZZ, world.player.x + 4 + k * 3, world.player.y - 26, 4, -8, 1.6, 0xFFFFFFFF));
        }
        later(1.4, () -> startFade(() -> {
            int season = game.getSeason();
            List<String> msgs = game.sleep();
            phaseFrom = phaseTo = 0;
            phaseBlend = 1;
            Sfx.setNight(false);
            world.player.pose = null;
            if (game.getSeason() != season) {
                world.enter(map("home"), 160, 120, D);
            } else {
                world.enter(map("home"), 160, 120, D);
            }
            busy = false;
            fx.card("Hari " + game.getDay(), "Pagi yang cerah di Yaleville  •  Musim " + game.getSeasonName());
            Sfx.confirm();
            saveNow();
            hud.mood(Face.HAPPY, 3);
            List<Story.Line> lines = new ArrayList<>();
            lines.add(new Story.Line(Cast.NARRATOR, "Cahaya pagi menyelinap lewat jendela. Burung-burung mulai berkicau."));
            for (String s : msgs) lines.add(new Story.Line(Cast.NARRATOR, s));
            if (game.getSeason() != season) 
                later(0.5, () -> fx.banner("MUSIM " + game.getSeasonName().toUpperCase(), 
                        "Yaleville berganti wajah!", Fx.Banner.DAY, 3));
            world.frozen = true;
            later(0.7, () -> play(lines, null));
        }));
    }

    // aksi UI
    @Override
    public void useItem(Item it) {
        List<String> m = game.useItem(it);
        boolean ok = !m.get(0).startsWith("Barang tidak ada") && 
        !m.get(0).contains("tidak bisa dipakai");
        if (ok) {
            Sfx.pickup();
            if (it.getEnergy() > 0) floatAtPlayer("+" + (int) Math.round(it.getEnergy() 
                * (game.getCollection().has("r_gizi") ? 1.25 : 1)), "energy", 0xFF8FE3A8, 0);
            else floatAtPlayer(it.getName(), it.getId(), 0xFFC8A8FF, 0);
            hud.mood(Face.HAPPY, 2);
            renderer.particles.burst(world.player.x, world.player.y - 14, 14, 
                new int[]{0xFF8FE3A8, 0xFFFFFFFF}, 30);
            saveNow();
        } else {
            Sfx.error();
        }
        for (String s : m) {
            if (s.startsWith("Achievement: ")) 
                achievementToast(s.substring(13));
            else if (s.startsWith("Quest")) questToast(s);
        }
        fx.toast(m.get(0), ok ? "heart" : "close");
    }

    private void refreshLook() {
        if (world != null) world.player.look = playerLook();
        for (String a : game.refreshAchievements()) achievementToast(a);
        saveNow();
    }

    @Override
    public void equip(Catalog.Category c, String id) {
        if (game.getCollection().equip(c, id)) {
            Sfx.pickup();
            refreshLook();
        }
    }

    @Override public void setTitle(String id) { 
        if (game.getCollection().setTitle(id)) refreshLook(); 
    }
    @Override public void setFrame(String id) { 
        if (game.getCollection().setFrame(id)) refreshLook(); 
    }
    @Override public void setEffect(String id) { 
        if (game.getCollection().setEffect(id)) refreshLook(); 
    }

    @Override
    public void moveHomeDecoration(String id, int direction) {
        if (!game.getCollection().moveHomeDecorationPosition(id, direction)) {
            fx.toast("Dekorasi ini tidak punya posisi lain pada permukaan tersebut.", "close");
            return;
        }
        Catalog.DecorLayout layout = Catalog.homeDecorationLayout(id);
        int position = game.getCollection().homeDecorationPosition(id) + 1;
        int total = layout == null ? 1 : layout.spots().size();
        if (world != null && world.map != null && "home".equals(world.map.id)) {
            double px = world.player.x;
            double py = world.player.y;
            int facing = world.player.dir;
            world.enter(map("home"), px, py, facing);
        }
        Catalog.Def def = Catalog.get(id);
        String name = def == null ? "Dekorasi" : def.name();
        String surface = layout == null ? "posisi" : layout.surface().label().toLowerCase();
        fx.toast(name + " dipindah ke " + surface + " " + position + "/" + total + ".", "star");
        saveNow();
    }

    @Override
    public void toggleHomeDecoration(String id) {
        if (!game.getCollection().toggleHomeDecoration(id)) {
            fx.toast("Dekorasi itu belum kamu miliki.", "close");
            return;
        }
        boolean shown = game.getCollection().isHomeDecorationVisible(id);
        if (world != null && world.map != null && "home".equals(world.map.id)) {
            double px = world.player.x;
            double py = world.player.y;
            int facing = world.player.dir;
            world.enter(map("home"), px, py, facing);
        }
        Catalog.Def def = Catalog.get(id);
        String name = def == null ? "Dekorasi" : def.name();
        fx.toast(name + (shown ? " ditampilkan di rumah." : " disimpan dari tampilan rumah."), "star");
        saveNow();
    }

    @Override
    public void buyItem(Item it) {
        String r = game.buy(it);
        if (r.startsWith("Membeli")) {
            Sfx.coin();
            shop.say(r + " Terima kasih!", true);
            for (String m : game.fire(yaleville.quest.GameEvent.check())) 
                questToast(m);
            saveNow();
        } else {
            Sfx.error();
            shop.say(r, false);
        }
    }

    @Override
    public void buyUnlock(Catalog.Def d) {
        String r = game.buyUnlock(d);
        if (r.startsWith("Membeli")) {
            Sfx.coin();
            shop.say(r + (d.category() == Catalog.Category.FURNITURE
            ? " Buka Tas [I] > Koleksi > Dekorasi untuk menampilkan atau menyimpannya dari rumah."
            : " Pakai lewat Profil (P)."), true);
            for (String a : game.refreshAchievements()) achievementToast(a);
            refreshLook();
        } else {
            Sfx.error();
            shop.say(r, false);
        }
    }

    private void openShop(ShopPanel.Mode m) {
        dialog.hide();
        Sfx.open();
        shop.open(m);
        world.frozen = true;
    }

    @Override
    public String mapMark(String loc) {
        String npc = Story.loc(loc).npc();
        String mark = npc == null ? "" : npcMark(npc);
        if (loc.equals("square") && mark.isEmpty()) mark = boardMark();
        if (loc.equals("square") && mark.isEmpty()) 
            for (String a : new String[]{"tono", "lala"}) 
        if (!game.helpedToday(a)) return "";
        return mark;
    }

    private String npcMark(String id) {
        if (heartReady(id)) return "♥";
        Quest q = game.quests().ofNpc(id);
        if (q == null) return "";
        if (q.getState() == Quest.State.READY || (q.getState() 
            == Quest.State.ACTIVE && q.canTurnIn(game.getPlayer().getInventory()))) return "?";
        if (q.getState() == Quest.State.AVAILABLE) return "!";
        return "";
    }

    private String boardMark() {
        boolean avail = false;
        for (Quest q : game.quests().board()) {
            if (q.getState() == Quest.State.READY) return "?";
            if (q.getState() == Quest.State.AVAILABLE) avail = true;
        }
        return avail ? "!" : "";
    }

    // panel
    public boolean anyPanel() { return journal.isVisible() || shop.isVisible() 
        || mapPanel.isVisible() || confirm.isVisible(); }

    @Override
    public void closePanels() {
        boolean wasShop = shop.isVisible();
        journal.close();
        shop.close();
        mapPanel.close();
        confirm.hide();
        if (wasShop && world != null && !dialog.isVisible()) endTalk();
    }

    public void togglePanel(int tab) {
        if (screen != Screen.PLAY || isBusy()) return;
        if (journal.isVisible() && journal.tab() == tab) {
            journal.close();
            return;
        }
        shop.close();
        mapPanel.close();
        Sfx.open();
        journal.open(tab);
    }

    public void toggleMap() {
        if (screen != Screen.PLAY || isBusy()) return;
        if (mapPanel.isVisible()) {
            mapPanel.close();
            return;
        }
        journal.close();
        shop.close();
        Sfx.open();
        mapPanel.open();
    }

    public void toggleSound() {
        Sfx.setMuted(!Sfx.isMuted());
        Settings.saveMuted(Sfx.isMuted());
        fx.toast(Sfx.isMuted() ? "Suara dimatikan" : "Suara dinyalakan", Sfx.isMuted() 
        ? "mute" : "sound");
    }

    // input
    public void keyPressed(KeyCode c) {
        if (c == KeyCode.F11) {
            onWindowToggle.run(); return;
        }
        if (c == KeyCode.N) { 
            toggleSound(); return; 
        }
        if (confirm.isVisible()) {
            if (c == KeyCode.ESCAPE) 
                confirm.hide();
            else if (c == KeyCode.ENTER || c == KeyCode.Y) 
                confirm.confirm();
            return;
        }
        if (screen == Screen.SELECT && c == KeyCode.ESCAPE) { 
            back(); return; 
        }
        if (screen == Screen.TITLE) {
            if (c == KeyCode.ENTER || c == KeyCode.SPACE) {
                if (SaveManager.exists()) continueGame();
                else newGame();
            }
            return;
        }
        if (screen != Screen.PLAY) return;
        held.add(c);
        if (c == KeyCode.ESCAPE) {
            if (anyPanel()) closePanels();
            else if (!dialog.isVisible() && !isBusy()) requestBackToTitle();
            return;
        }
        if (dialog.isVisible() && !anyPanel()) {
            switch (c) {
                case SPACE, ENTER, E, Z -> dialog.confirm();
                case UP, W -> dialog.move(-1);
                case DOWN, S -> dialog.move(1);
                case DIGIT1, NUMPAD1 -> dialog.choose(0);
                case DIGIT2, NUMPAD2 -> dialog.choose(1);
                case DIGIT3, NUMPAD3 -> dialog.choose(2);
                case DIGIT4, NUMPAD4 -> dialog.choose(3);
                case DIGIT5, NUMPAD5 -> dialog.choose(4);
                case DIGIT6, NUMPAD6 -> dialog.choose(5);
                case DIGIT7, NUMPAD7 -> dialog.choose(6);
                case DIGIT8, NUMPAD8 -> dialog.choose(7);
                case DIGIT9, NUMPAD9 -> {
                    if (Cast.BOARD.equals(dialog.speaker())) endTalk();
                    else dialog.choose(8);
                }
                default -> { }
            }
            return;
        }
        switch (c) {
            case SPACE, ENTER, E, Z -> { if (!anyPanel()) interact(); }
            case I -> togglePanel(JournalPanel.BAG);
            case Q -> togglePanel(JournalPanel.QUEST);
            case T -> togglePanel(JournalPanel.ACHIEVEMENT);
            case C -> togglePanel(JournalPanel.COLLECTION);
            case H, R -> togglePanel(JournalPanel.NEGATIVE_ACHIEVEMENT);
            case P -> togglePanel(JournalPanel.PROFILE);
            case M -> toggleMap();
            default -> { }
        }
    }

    public void keyReleased(KeyCode c) { 
        held.remove(c); 
    }

    public void releaseKeys() { 
        held.clear(); 
    }

    public void mouseMoved(double sx, double sy) {
        ui.mx = sx / uiScale;
        ui.my = sy / uiScale;
    }

    public void mouseClicked(double sx, double sy, boolean primary) {
        double x = sx / uiScale, y = sy / uiScale;
        ui.mx = x;
        ui.my = y;
        if (ui.click(x, y)) return;
        if (screen != Screen.PLAY || world == null) return;
        if (anyPanel()) return;
        if (dialog.isVisible()) {
            if (!dialog.hasChoices()) dialog.advance();
            return;
        }
        if (isBusy() || world.frozen) return;
        double wx = sx / scale + Math.round(world.camX), wy = sy / scale + Math.round(world.camY);
        World.Target tg = world.targetAt(wx, wy);
        if (tg != null) {
            boolean near = tg.npc() != null ? Math.hypot(tg.npc().x - world.player.x, tg.npc().y - world.player.y) < 26
                    : tg.prop().distanceTo(world.player.x, world.player.y - 3) < 12;
            if (near) interact(tg);
            else world.approach(tg);
        } else {
            world.walkTo(wx, wy);
            renderer.particles.add(Particles.Kind.SPARKLE, wx, wy, 0, 0, 0.5, 0xFFFFFFFF);
        }
    }

    public void scroll(double dy) { 
        ui.wheel += dy < 0 ? 1 : -1; 
    }

    // waktu tertunda
    private void later(double s, Runnable r) {
        timerT.add(new double[]{s});
        timerR.add(r);
    }

    // update
    public void update(double dt) {
        t += dt;
        // pengatur waktu
        for (int i = 0; i < timerT.size(); i++) {
            double[] tt = timerT.get(i);
            tt[0] -= dt;
            if (tt[0] <= 0) {
                Runnable r = timerR.get(i);
                timerT.remove(i);
                timerR.remove(i);
                i--;
                r.run();
            }
        }
        fx.update(dt, uiW, uiH);
        dialog.update(dt);
        if (savedFlash > 0) savedFlash -= dt;
        // fade
        if (fadeDir > 0) {
            fade = Math.min(1, fade + dt / 0.35);
            if (fade >= 1) {
                fadeDir = -1;
                Runnable m = fadeMid;
                fadeMid = null;
                if (m != null) m.run();
            }
        } else if (fadeDir < 0) {
            fade = Math.max(0, fade - dt / 0.45);
            if (fade <= 0) fadeDir = 0;
        }
        switch (screen) {
            case TITLE, SELECT -> updateTitle(dt);
            case LOADING -> {
                loadT += dt;
                if (loadReady && loadT > 0.9) {
                    Runnable r = loadDone;
                    loadDone = null;
                    if (r != null) r.run();
                }
            }
            case PLAY -> updatePlay(dt);
        }
    }

    private int titleSlot;
    private double titleSlotT;

    private void updateTitle(double dt) {
        if (titleWorld == null) return;
        titleWorld.update(dt);
        double span = titleWorld.map.w - titleWorld.viewW;
        titleWorld.camX = Math.max(0, span) * (0.5 + 0.5 * Math.sin(t * 0.045 - 1.2));
        titleWorld.camY = Math.max(0, titleWorld.map.h - titleWorld.viewH) * 0.45;
        titleSlotT += dt;
        if (titleSlotT > 7) {
            titleSlotT = 0;
            phaseFrom = titleSlot;
            titleSlot = (titleSlot + 1) % 4;
            phaseTo = titleSlot;
            phaseBlend = 0;
        }
        phaseBlend = Math.min(1, phaseBlend + dt / 2.5);
        renderer.update(titleWorld, dt, 0, titleSlot);
    }

    private void updatePlay(double dt) {
        if (world == null) return;
        hud.update(dt, game);
        phaseBlend = Math.min(1, phaseBlend + dt / 2.5);
        boolean input = !isBusy() && !dialog.isVisible() && !anyPanel() && !world.frozen;
        double ix = 0, iy = 0;
        if (input) {
            if (held.contains(KeyCode.A) || held.contains(KeyCode.LEFT)) ix -= 1;
            if (held.contains(KeyCode.D) || held.contains(KeyCode.RIGHT)) ix += 1;
            if (held.contains(KeyCode.W) || held.contains(KeyCode.UP)) iy -= 1;
            if (held.contains(KeyCode.S) || held.contains(KeyCode.DOWN)) iy += 1;
        }
        int prevSlot = game.getSlot();
        for (String msg : game.tickTime(dt)) {
            if (msg.startsWith("Achievement: ")) achievementToast(msg.substring(13));
            else fx.toast(msg, "star");
        }
        if (game.getSlot() != prevSlot) {
            phaseFrom = prevSlot;
            phaseTo = game.getSlot();
            phaseBlend = 0;
            Sfx.setNight(game.getSlot() >= 3);
        }
        // Peta dibangun ulang saat musim berganti, termasuk kolam yang membeku dan bebek yang pergi.
        if (game.getSeason() != mapsSeason) {
            String currentMap = world.map.id;
            double px = world.player.x, py = world.player.y;
            int facing = world.player.dir;
            world.enter(map(currentMap), px, py, facing);
            renderer.particles.clear();
        }
        if (game.getPlayer().getEnergy() <= 0 && !isBusy() && !dialog.isVisible()
                && !anyPanel() && !world.frozen) {
            finishEnergyAction(new ArrayList<>());
            return;
        }
        world.inX = ix;
        world.inY = iy;
        world.running = held.contains(KeyCode.SHIFT);
        Exit e = world.update(dt);
        if (world.stepped && !world.map.interior) Sfx.step();
        if (e != null && fadeDir == 0) onExit(e);
        if (pathDone != null && world.player.path.isEmpty()) {
            Runnable r = pathDone;
            pathDone = null;
            r.run();
        }
        if (input && world.pendingReached()) {
            World.Target tg = world.pending;
            world.pending = null;
            interact(tg);
        }
        focus = input ? world.findTarget() : null;
        renderer.update(world, dt, game.getSeason(), game.getSlot());
        effects(dt);
        autosaveTimer += dt;
        if (autosaveTimer >= AUTOSAVE_SECONDS) {
            autosaveTimer = 0;
            saveNow();
        }
    }

    // Efek kosmetik saat berjalan & partikel aktivitas
    private void effects(double dt) {
        effectTimer += dt;
        var pl = world.player;
        String eff = game.getCollection().effect();
        if (pl.moving && effectTimer > 0.16 && eff != null && !eff.equals("fx_none")) {
            effectTimer = 0;
            var ps = renderer.particles;
            switch (eff) {
                case "fx_bintang" -> ps.add(Particles.Kind.SPARKLE, pl.x + 
                    (ps.rnd() - 0.5) * 10, pl.y - 4 - ps.rnd() * 14, 0, -6, 0.7, 0xFFFFE070);
                case "fx_daun" -> ps.add(Particles.Kind.LEAF, pl.x + 
                    (ps.rnd() - 0.5) * 8, pl.y - 6, (ps.rnd() - 0.5) * 10, 6, 1.0, ps.rnd() < 0.5 ? 0xFF6FB84A : 0xFFE0A030);
                case "fx_hati" -> ps.add(Particles.Kind.HEART, pl.x + 
                    (ps.rnd() - 0.5) * 12, pl.y - 18, 0, -10, 1.0, 0xFFE86F9A);
                case "fx_emas" -> {
                    Particles.P p = ps.add(Particles.Kind.SPARKLE, pl.x + 
                        (ps.rnd() - 0.5) * 14, pl.y - ps.rnd() * 22, 0, -12, 0.8, 0xFFF2C14E);
                    p.glow = true;
                }
                default -> { }
            }
        }
        if (activityFx != null && busy && effectTimer > 0.3) {
            effectTimer = 0;
            var ps = renderer.particles;
            switch (activityFx) {
                case "RUN", "LIFT", "PUNCH" -> ps.add(Particles.Kind.DROP, 
                    pl.x + (ps.rnd() < 0.5 ? -5 : 5), pl.y - 20 + pl.drawDy, (ps.rnd() - 0.5) * 12, -14, 0.7, 0xFF9FD8F8).gravity = 60;
                case "YOGA" -> ps.add(Particles.Kind.SPARKLE, 
                    pl.x + (ps.rnd() - 0.5) * 16, pl.y - 12 - ps.rnd() * 10, 0, -4, 0.9, 0xFFC8FFD8);
                case "SIT" -> ps.add(Particles.Kind.NOTE, 
                    pl.x + 6, pl.y - 26, 4, -8, 1.2, 0xFF5A6A9A);
                case "SWEEP" -> ps.add(Particles.Kind.LEAF, 
                    pl.x + (ps.rnd() - 0.5) * 12, pl.y - 2, (ps.rnd() - 0.5) * 30, -10, 0.8, 0xFFD0A050).gravity = 40;
                case "WATER" -> ps.add(Particles.Kind.DROP, 
                    pl.x + 8, pl.y - 12, 10, -6, 0.6, 0xFF9FD8F8).gravity = 80;
                default -> { }
            }
        }
        if (!busy) activityFx = null;
    }

    // render
    public void resize(double w, double h) {
        canvasW = w;
        canvasH = h;
        scale = (int) Math.max(1, Math.floor(Math.min(w / 320.0, h / 180.0)));
        uiScale = Math.max(1, scale / 2.0);
        uiW = w / uiScale;
        uiH = h / uiScale;
        ui.uiW = uiW;
        ui.uiH = uiH;
        fx.coinTargetX = uiW - 132;
        fx.coinTargetY = 50;
    }

    public void render(GraphicsContext g) {
        g.setImageSmoothing(false);
        ui.begin();
        int slotA = phaseFrom, slotB = phaseTo;
        if (screen == Screen.PLAY && world != null) {
            renderer.draw(g, world, canvasW, canvasH, scale, game.getSeason(), slotA, slotB, phaseBlend, t);
        } else if (titleWorld != null && screen != Screen.LOADING) {
            renderer.draw(g, titleWorld, canvasW, canvasH, scale, 0, slotA, slotB, phaseBlend, t);
        }
        g.save();
        g.scale(uiScale, uiScale);
        switch (screen) {
            case TITLE -> title.drawTitle(g, ui, uiW, uiH, t);
            case SELECT -> title.drawSelect(g, ui, uiW, uiH, t);
            case LOADING -> title.drawLoading(g, uiW, uiH, t, loadProgress * Math.min(1, loadT / 0.9), loadTip);
            case PLAY -> drawPlayUi(g);
        }
        fx.draw(g, uiW, uiH, t);
        confirm.draw(g, ui, uiW, uiH);
        ui.drawTooltip(g);
        Fx.pixelFade(g, uiW, uiH, fade, 4);
        g.restore();
    }

    private void drawPlayUi(GraphicsContext g) {
        // penanda warga & papan
        if (!dialog.isVisible() || talkingTo != null) {
            for (Npc n : world.npcs) {
                if (World.isAnimal(n.id)) continue;
                String mark = n.talking ? "" : npcMark(n.id);
                if (Cast.get(n.id) != null && !Cast.get(n.id).main() && !game.helpedToday(n.id) 
                    && mark.isEmpty() && !n.talking) mark = "…";
                if (!mark.isEmpty()) {
                    double[] s = worldToUi(n.x, n.y - 25);
                    Hud.indicator(g, mark, s[0], s[1], t);
                }
            }
            for (Prop p : world.map.props) {
                if ("board".equals(p.interact)) {
                    String mark = boardMark();
                    if (!mark.isEmpty()) {
                        double[] s = worldToUi(p.x + p.w() / 2.0, p.y - 2);
                        Hud.indicator(g, mark, s[0], s[1], t);
                    }
                }
            }
        }
        if (focus != null && !dialog.isVisible() && !anyPanel()) {
            double[] s = worldToUi(focus.x(), focus.topY());
            Hud.prompt(g, focus.label(), s[0], s[1]);
        }
        hud.draw(g, ui, game, world.player.look, uiW, uiH, t, fx.coinPulse, !dialog.isVisible());
        if (savedFlash > 0) {
            g.setGlobalAlpha(Math.min(1, savedFlash));
            Gfx.panel(g, 6, uiH - 22, 64, 16, Gfx.Style.DARK);
            Gfx.icon(g, "save", 9, uiH - 20);
            Gfx.text(g, "Tersimpan", 23, uiH - 18, Pal.CREAM);
            g.setGlobalAlpha(1);
        }
        dialog.draw(g, ui, uiW, uiH);
        journal.draw(g, ui, uiW, uiH, t);
        shop.draw(g, ui, uiW, uiH, t, 1 / 60.0);
        mapPanel.draw(g, ui, uiW, uiH, t);
    }

    // Memindahkan pemain langsung 
    public void debugGo(String loc, double x, double y, int dir) {
        world.enter(map(loc), x, y, dir);
        arrive(loc);
    }

    // Menjalankan interaksi berdasarkan id aksi objek terdekat yang cocok 
    public boolean debugInteract(String action) {
        for (Prop p : world.map.props) {
            if (action.equals(p.interact)) {
                world.player.x = p.cx();
                world.player.y = (p.reach != null ? p.reach[1] + p.reach[3] 
                    : p.solid != null ? p.solid[1] + p.solid[3] : p.y + p.h()) + 4;
                world.player.dir = U;
                interact(new World.Target(p.interact, p.label, p, null));
                return true;
            }
        }
        for (Npc n : world.npcs) {
            if (("npc:" + n.id).equals(action)) {
                world.player.x = n.x;
                world.player.y = n.y + 12;
                interact(new World.Target(action, "Bicara", null, n));
                return true;
            }
        }
        return false;
    }

    public void debugChoose(String labelPrefix) {
        List<Choice> cs = dialog.choices();
        for (int i = 0; i < cs.size(); i++) if (cs.get(i).label().startsWith(labelPrefix)) { 
            dialog.finish(); dialog.choose(i); return; 
        }
        throw new IllegalStateException("Pilihan tidak ada: " + labelPrefix + " di " 
        + cs.stream().map(Choice::label).toList());
    }

    public void debugSkipDialog() {
        int guard = 0;
        while (dialog.isVisible() && !dialog.hasChoices() && guard++ < 60) {
            dialog.finish();
            dialog.advance();
        }
    }

    public String debugState() {
        StringBuilder sb = new StringBuilder();
        Player p = game.getPlayer();
        sb.append("Hari ").append(game.getDay()).append(", waktu=").append(game.getPhaseName())
                .append(", lokasi=").append(currentLocation()).append(", Lv ").append(p.getLevel()).append(", XP ").append(p.getXp())
                .append(", energi ").append(p.getEnergy()).append('/').append(p.getMaxEnergy()).append(", koin ").append(p.getCoins())
                .append(", streak ").append(game.getStreak()).append(", KP ").append(p.getKnowledge()).append('\n');
        for (Quest q : game.getQuests()) sb.append("  quest ").append(q.getId()).append(": ").append(q.getState()).append(' ').append(q.progressText()).append('\n');
        game.getAchievements().stream().filter(a -> a.isUnlocked()).forEach(a -> sb.append("  prestasi: ").append(a.getName()).append('\n'));
        for (Inventory.ItemStack s : p.getInventory().getStacks()) sb.append("  tas: ").append(s.getItem().getName()).append(" x").append(s.getCount()).append('\n');
        sb.append("  koleksi: ").append(game.getCollection().unlocked()).append('\n');
        return sb.toString();
    }

    public Map<String, Integer> debugFriendship() { return new HashMap<>(game.friendship()); }

    public void debugTick(double seconds) {
        double step = 1 / 60.0;
        for (double s = 0; s < seconds; s += step) update(step);
    }

    public int scale() { return scale; }

    @SuppressWarnings("unused")
    private static void unused(Iterator<?> it) { }
}
