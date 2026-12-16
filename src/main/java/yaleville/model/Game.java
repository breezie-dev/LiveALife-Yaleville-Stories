package yaleville.model;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import yaleville.quest.GameEvent;
import yaleville.quest.Quest;
import yaleville.quest.QuestCatalog;
import yaleville.quest.QuestManager;
import yaleville.quest.Tier;
import yaleville.story.Cast;

/*
 * Inti logika game: pemain, quest, kejadian, prestasi, waktu (hari, fase, musim),
 * streak, persahabatan warga, lokasi terkunjungi, dan koleksi
 */
public class Game {
    public static final String[] PHASES = {"Pagi", "Siang", "Sore", "Malam"};
    public static final String[] SEASONS = {"Semi", "Panas", "Gugur", "Dingin"};
    public static final int DAYS_PER_SEASON = 7;
    public static final int MAX_FRIENDSHIP = 100;
    public static final int MINUTES_PER_DAY = GameConstants.MINUTES_PER_DAY;
    public static final double REAL_SECONDS_PER_GAME_MIN = GameConstants.REAL_SECONDS_PER_GAME_MINUTE;

    private final Player player = new Player("Hero");
    private final QuestManager quests = new QuestManager();
    private final List<Achievement> achievements = AchievementCatalog.create();
    private final Collection collection = new Collection();
    private final Map<String, Integer> friendship = new LinkedHashMap<>();
    private final Map<String, Integer> stats = new HashMap<>();
    private final Set<String> flags = new LinkedHashSet<>();
    private final Set<String> today = new LinkedHashSet<>();
    private final Set<String> visitedLocations = new LinkedHashSet<>();
    private final GameClock clock = new GameClock();

    private int streak = 0;
    private int lastActiveDay = 0;
    private int completedCount = 0;
    private int lastXp = 0;
    private int lastCoins = 0;
    private RewardResult lastResult = RewardResult.EMPTY;

    // Hasil pemberian hadiah (untuk animasi dan pesan)
    public record RewardResult(int xp, int coins, List<String> items, List<String> unlocks,
                               List<String> levelUps, List<String> achievements, List<String> messages) {
        public static final RewardResult EMPTY = new RewardResult(0, 0, List.of(), List.of(), List.of(), List.of(), List.of());
        public boolean leveledUp() { return !levelUps.isEmpty(); }
    }

    public Game() {
        for (Cast.Npc n : Cast.all()) friendship.put(n.id(), 0);
        visitedLocations.add("square");
        visitedLocations.add("home");
    }

    // quest
    public Quest quest(String id) { return quests.get(id); }

    public boolean hasActiveActivity(String key) { return quests.hasActiveActivity(key); }

    // Menyebarkan kejadian ke semua quest aktif
    public List<String> fire(GameEvent e) { return quests.fire(e, this); }

    // aksi pemain
    public List<String> doActivity(String key, int energyCost, int coinCost, String text) {
        List<String> msgs = new ArrayList<>();
        if (key.equals("GYM") && collection.has("r_latihan")) energyCost = Math.max(5, energyCost - 5);
        if (player.getEnergy() < energyCost) {
            msgs.add("Energi tidak cukup (butuh " + energyCost + "). Makan atau tidur dulu.");
            return msgs;
        }
        if (player.getCoins() < coinCost) {
            msgs.add("Koin tidak cukup (butuh " + coinCost + " koin).");
            return msgs;
        }
        player.spendEnergy(energyCost);
        player.spendCoins(coinCost);
        checkBrokeFlags(coinCost);
        bump("act." + key, 1);
        msgs.add(text + " (-" + energyCost + " energi" + (coinCost > 0 ? ", -" + coinCost + " koin" : "") + ")");
        msgs.addAll(fire(new GameEvent(GameEvent.Type.ACTIVITY, key)));
        if (getSlot() == 0) msgs.addAll(fire(new GameEvent(GameEvent.Type.EARLY, key)));
        msgs.addAll(fire(GameEvent.check()));
        for (String a : refreshAchievements()) msgs.add("Achievement: " + a);
        // Aktivitas yang berhasil selalu menghabiskan satu jam, meskipun tidak terkait quest aktif.
        msgs.addAll(advanceMinutes(GameConstants.MINUTES_PER_HOUR));
        return msgs;
    }

    // Harga barang hari ini (Community Pass = diskon 50%)
    public int priceOf(Item item) {
        return player.hasPass(getDay()) ? (item.getPrice() + 1) / 2 : item.getPrice();
    }

    public String buy(Item item) {
        int price = priceOf(item);
        if (player.getCoins() < price) return "Koin tidak cukup untuk " + item.getName() + ".";
        if (!player.getInventory().canAdd(item, 1)) return "Tas penuh! Gunakan atau habiskan isi tas dulu.";
        player.spendCoins(price);
        checkBrokeFlags(price);
        player.getInventory().add(item, 1);
        List<String> ach = refreshAchievements();
        String msg = "Membeli " + item.getName() + " (-" + price + " koin).";
        if (!ach.isEmpty()) msg += " Achievement: " + String.join(", ", ach);
        return msg;
    }

    // Membeli kosmetik/dekorasi dari katalog
    public String buyUnlock(Catalog.Def d) {
        if (collection.has(d.id())) return d.name() + " sudah kamu miliki.";
        int price = player.hasPass(getDay()) ? (d.price() + 1) / 2 : d.price();
        if (player.getCoins() < price) return "Koin tidak cukup untuk " + d.name() + ".";
        player.spendCoins(price);
        checkBrokeFlags(price);
        unlock(d.id());
        List<String> ach = refreshAchievements();
        String msg = "Membeli " + d.name() + " (-" + price + " koin).";
        if (!ach.isEmpty()) msg += " Achievement: " + String.join(", ", ach);
        return msg;
    }

    public List<String> useItem(Item item) {
    List<String> msgs = new ArrayList<>();
        if (!item.isUsable()) {
            msgs.add(item.getName() + " adalah benda kenangan dan tidak bisa dipakai.");
            return msgs;
        }
        if (!player.getInventory().remove(item, 1)) {
            msgs.add("Barang tidak ada di tas.");
            return msgs;
        }
        switch (item.getEffect()) {
            case ENERGY -> {
                msgs.add(item.consume(
                        player,
                        collection.has("r_gizi") ? 1.25 : 1.0
                ));
                msgs.addAll(fire(
                        new GameEvent(GameEvent.Type.CONSUMED, item.getKind().name())
                ));
            }
            case LUCK -> {
                player.addLuck(3);
                msgs.add(
                        "Keberuntungan aktif! 3 quest berikutnya mendapat "
                        + "+50% koin saat hadiah quest diklaim."
                );
            }
            case WISDOM -> {
                player.addKnowledge(1);
                bump("kp.total", 1);
                msgs.add("Kamu membaca Wisdom Book (+1 Poin Pengetahuan, +30 XP).");
                msgs.addAll(player.addXp(30));
            }
            case PASS -> {
                player.setPassDay(getDay());
                msgs.add(
                        "Community Pass aktif: diskon 50% di Swalayan sepanjang hari ini!"
                );
            }
            default -> msgs.add("Tidak terjadi apa-apa.");
        }
        msgs.addAll(fire(GameEvent.check()));
    
        for (String a : refreshAchievements()) {
            msgs.add("Achievement: " + a);
        }
        return msgs;
    }

    public List<String> turnIn(Quest q) {
    List<String> msgs = new ArrayList<>();
        int currentDay = getDay();
        q.onTurnIn(player.getInventory());
        q.complete(currentDay);
        completedCount++;
        bump("done." + q.getId(), 1);
        if (lastActiveDay != currentDay) {
            streak = (lastActiveDay == 0 || lastActiveDay == currentDay - 1)
                    ? streak + 1
                    : 1;
            lastActiveDay = currentDay;
        }
        int bonus = Math.min(streak, 10) * 2;
        int xp = q.xpReward() + bonus;
        int coins = q.getBonus().coins() > 0
                ? q.getBonus().coins()
                : xp / 2;
        if (collection.has("r_ekonomi")) {
            coins += coins / 10;
        }
        // Gunakan satu muatan keberuntungan untuk quest ini.
        boolean lucky = player.useLuck();
        // Lucky Charm memberikan bonus 50% koin.
        if (lucky) {
            coins += coins / 2;
        }
        player.addCoins(coins);
    
        lastXp = xp;
        lastCoins = coins;
    
        msgs.add("Quest selesai: " + q.getTitle());
    
        msgs.add(
                "+" + xp
                + " XP (bonus streak " + bonus + "), +"
                + coins + " koin"
                + (lucky ? " (Lucky Charm! bonus +50% koin)" : "")
        );
        RewardResult extra = grantExtras(q.getBonus());
        msgs.addAll(extra.messages());
    
        List<String> levelUps = player.addXp(xp);
        msgs.addAll(levelUps);
        if (!q.isFromBoard()) {
            addFriendship(q.getGiverId(), 15);
        }
        msgs.addAll(fire(
                new GameEvent(GameEvent.Type.QUEST_DONE, q.getId())
        ));
        if (!q.isFromBoard()) {
            msgs.addAll(fire(
                    new GameEvent(GameEvent.Type.HELP, q.getGiverId())
            ));
        }
        msgs.addAll(fire(GameEvent.check()));
        // Penyelesaian quest juga menghabiskan satu jam.
        msgs.addAll(
                advanceMinutes(GameConstants.QUEST_TIME_BONUS_MINUTES)
        );
        if (coins > 0) {
            today.add("quest_reward");
        }
        List<String> ach = refreshAchievements();
        for (String a : ach) {
            msgs.add("Achievement: " + a);
        }
        List<String> unlockNames = new ArrayList<>(extra.unlocks());
        lastResult = new RewardResult(
                xp,
                coins,
                extra.items(),
                unlockNames,
                levelUps,
                ach,
                msgs
        );
        return msgs;
    }

    // Memberikan hadiah tambahan (barang, unlock, poin pengetahuan, stamina). XP/koin tetap diatur pemanggil
    public RewardResult grantExtras(RewardBundle b) {
        List<String> msgs = new ArrayList<>();
        List<String> items = new ArrayList<>();
        List<String> unlocks = new ArrayList<>();
        for (Map.Entry<Item, Integer> e : b.items().entrySet()) {
            Item it = e.getKey();
            int n = e.getValue();
            if (player.getInventory().add(it, n)) {
                items.add(it.getName());
                msgs.add("Hadiah: " + it.getName() + (n > 1 ? " x" + n : ""));
            } else {
                int refund = Math.max(10, it.getPrice()) * n;
                player.addCoins(refund);
                msgs.add("Tas penuh: " + it.getName() + " ditukar " + refund + " koin.");
            }
        }
        for (String originalId : b.unlocks()) {
            String id = resolveRewardUnlock(originalId);
            if (unlock(id)) {
                Catalog.Def d = Catalog.get(id);
                unlocks.add(d.name());
                msgs.add("Terbuka: " + d.name() + " (" + d.category().label() + ")");
            }
        }
        if (b.knowledge() > 0) {
            player.addKnowledge(b.knowledge());
            bump("kp.total", b.knowledge());
            msgs.add("+" + b.knowledge() + " Poin Pengetahuan");
        }
        if (b.stamina() > 0) {
            if (player.addStamina(b.stamina())) msgs.add("Stamina Boost! Energi maksimum sekarang " + player.getMaxEnergy() + ".");
            else {
                player.restoreEnergy(b.stamina() * 3);
                msgs.add("Stamina sudah maksimal: energi dipulihkan.");
            }
        }
        return new RewardResult(0, 0, items, unlocks, List.of(), List.of(), msgs);
    }

    // Hadiah jahitan Bu Rahma menyesuaikan avatar: Nara mendapat gaun, Arka mendapat kemeja.
    public String resolveRewardUnlock(String id) {
        if ("outfit_gaun".equals(id) && "arka".equals(player.getAvatar())) return "outfit_kemeja_hati";
        return id;
    }

    // Deskripsi hadiah yang sudah disesuaikan dengan avatar pemain.
    public List<String> describeReward(RewardBundle bundle) {
        List<String> out = new ArrayList<>();
        for (Map.Entry<Item, Integer> e : bundle.items().entrySet()) {
            out.add(e.getKey().getName() + (e.getValue() > 1 ? " x" + e.getValue() : ""));
        }
        for (String originalId : bundle.unlocks()) {
            Catalog.Def d = Catalog.get(resolveRewardUnlock(originalId));
            if (d != null) out.add(d.name() + " (" + d.category().label() + ")");
        }
        if (bundle.knowledge() > 0) out.add(bundle.knowledge() + " Poin Pengetahuan");
        if (bundle.stamina() > 0) out.add("Stamina Boost (+" + bundle.stamina() + " energi maks)");
        return out;
    }

    // Membuka item katalog (dan rak trofi otomatis untuk lencana pertama)
    public boolean unlock(String id) {
        boolean fresh = collection.unlock(id);
        if (fresh) {
            Catalog.Def d = Catalog.get(id);
            if (d.category() == Catalog.Category.BADGE) collection.unlock("f_rak_trofi");
            player.getInventory().setBonusSlots(collection.bonusBagSlots());
        }
        return fresh;
    }

    // Memeriksa prestasi; memberikan hadiahnya dan mengembalikan nama prestasi yang baru terbuka
    public List<String> refreshAchievements() {
        // Sinkronkan flag dari penghitung waktu sebelum mengevaluasi katalog prestasi.
        // Dengan begitu achievement tetap terbuka walau batas terlewati pada jalur waktu lain.
        if (clock.getAwakeMinutes() >= GameConstants.KALONG_AWAKE_MINUTES && !flag("ach:kalong")) {
            setFlag("ach:kalong");
            bump("neg.kalong_count", 1);
        }
        if (clock.getAwakeMinutes() >= GameConstants.EXTREME_AWAKE_MINUTES && !flag("ach:zombie")) {
            setFlag("ach:zombie");
        }
        List<String> fresh = new ArrayList<>();
        for (int round = 0; round < 3; round++) {
            boolean any = false;
            for (Achievement a : achievements) {
                boolean before = a.isUnlocked();
                a.refresh(this);
                if (!before && a.isUnlocked()) {
                    fresh.add(a.getName());
                    grantExtras(a.getReward());
                    any = true;
                }
            }
            if (!any) break;
        }
        return fresh;
    }

    // Memeriksa flag achievement negatif terkait uang habis (Jatuh Miskin & Besar Pasak dari Tiang)
    private void checkBrokeFlags(int spentCoins) {
        if (spentCoins > 0 && player.getCoins() <= 0) {
            setFlag("ach:broke");
            if (today.contains("quest_reward")) {
                setFlag("ach:broke_same_day");
            }
        }
    }

    // warga & dunia
    // Interaksi dengan warga: dihitung sekali per warga per hari. Mengembalikan pesan quest
    public List<String> talk(String npc) {
        List<String> msgs = new ArrayList<>();
        if (today.add("talk:" + npc)) {
            bump("talks", 1);
            addFriendship(npc, 5);
            msgs.addAll(fire(new GameEvent(GameEvent.Type.TALK, npc)));
        }
        msgs.addAll(fire(new GameEvent(GameEvent.Type.MEET, npc)));
        if (QuestCatalog.HALL_QUEST.equals(quests.ofNpcId(npc))) msgs.addAll(syncHallQuest());
        return msgs;
    }

    /*
     * Memperbaiki progres quest "Kenalan di Balai Desa" dari simpanan lama: penampil yang sudah pernah
     * diajak bicara (punya poin persahabatan atau sudah disapa hari ini) langsung dihitung.
     */
    public List<String> syncHallQuest() {
        List<String> msgs = new ArrayList<>();
        Quest q = quests.find(QuestCatalog.HALL_QUEST);
        if (q == null || q.getState() != Quest.State.ACTIVE) return msgs;
        for (String p : QuestCatalog.HALL_PERFORMERS) {
            if (friendship.getOrDefault(p, 0) > 0 || today.contains("talk:" + p))
                msgs.addAll(fire(new GameEvent(GameEvent.Type.MEET, p)));
        }
        return msgs;
    }

    /*
     * Pakaian hadiah quest yang ditambahkan di versi baru diberikan juga kepada pemain yang sudah pernah
     * menyelesaikan quest tersebut, supaya simpanan lama tidak perlu mengulang quest. Mengembalikan nama barang baru.
     */
    public List<String> grantRetroactiveWardrobe() {
        List<String> fresh = new ArrayList<>();
        // Migrasikan hadiah gaun dari save lama Arka menjadi kemeja, termasuk bila sedang dipakai.
        if ("arka".equals(player.getAvatar())) collection.replaceUnlock("outfit_gaun", "outfit_kemeja_hati");
        for (Quest q : quests.all()) {
            if (stat("done." + q.getId()) <= 0) continue;
            for (String originalId : q.getBonus().unlocks()) {
                String u = resolveRewardUnlock(originalId);
                Catalog.Def d = Catalog.get(u);
                if (d != null && d.category().wearable() && collection.unlock(u)) fresh.add(d.name());
            }
        }
        return fresh;
    }

    // Penampil Balai Desa yang belum terhitung untuk quest kenalan (kosong bila quest tidak aktif)
    public List<String> hallPerformersMissing() {
        List<String> out = new ArrayList<>();
        Quest q = quests.find(QuestCatalog.HALL_QUEST);
        if (!(q instanceof yaleville.quest.CounterQuest c) || q.getState() != Quest.State.ACTIVE) return out;
        for (String p : QuestCatalog.HALL_PERFORMERS) if (!c.hasSeen(p)) out.add(p);
        return out;
    }

    public boolean helpedToday(String npc) { return today.contains("help:" + npc); }

    // Bantuan kecil untuk warga (sekali per hari per warga)
    public List<String> help(String npc, int energyCost) {
        List<String> msgs = new ArrayList<>();
        if (helpedToday(npc)) {
            msgs.add("Hari ini kamu sudah membantu " + Cast.shortName(npc) + ".");
            return msgs;
        }
        if (player.getEnergy() < energyCost) {
            msgs.add("Energi tidak cukup (butuh " + energyCost + "). Makan atau tidur dulu.");
            return msgs;
        }
        today.add("help:" + npc);
        player.spendEnergy(energyCost);
        player.addCoins(5);
        bump("helps", 1);
        addFriendship(npc, 10);
        msgs.add("Kamu membantu " + Cast.shortName(npc) + " (-" + energyCost + " energi, +10 XP, +5 koin).");
        msgs.addAll(player.addXp(10));
        msgs.addAll(fire(new GameEvent(GameEvent.Type.HELP, npc)));
        msgs.addAll(fire(GameEvent.check()));
        for (String a : refreshAchievements()) msgs.add("Achievement: " + a);
        // Membantu warga adalah kegiatan tersendiri: selalu +1 jam, bukan hanya jika quest aktif.
        msgs.addAll(advanceMinutes(GameConstants.MINUTES_PER_HOUR));
        return msgs;
    }

    // Membaca pengetahuan di perpustakaan
    public List<String> read(int energyCost) {
        List<String> msgs = new ArrayList<>();
        if (player.getEnergy() < energyCost) {
            msgs.add("Energi tidak cukup (butuh " + energyCost + "). Makan atau tidur dulu.");
            return msgs;
        }
        player.spendEnergy(energyCost);
        bump("act.READ", 1);
        player.addKnowledge(1);
        bump("kp.total", 1);
        msgs.add("Kamu membaca dengan saksama (-" + energyCost + " energi).");
        msgs.add("Pengetahuan bertambah: +1 KP.");
        msgs.addAll(fire(new GameEvent(GameEvent.Type.READ, "library")));
        if (getSlot() == 0) msgs.addAll(fire(new GameEvent(GameEvent.Type.EARLY, "READ")));
        msgs.addAll(fire(GameEvent.check()));
        for (String a : refreshAchievements()) msgs.add("Achievement: " + a);
        // Membaca pengetahuan juga kegiatan satu jam, terlepas dari quest Bookworm.
        msgs.addAll(advanceMinutes(GameConstants.MINUTES_PER_HOUR));
        return msgs;
    }

    public List<String> visit(String loc) {
        markVisited(loc);
        List<String> msgs = new ArrayList<>();
        if (today.add("visit:" + loc)) bump("visits", 1);
        msgs.addAll(fire(new GameEvent(GameEvent.Type.VISIT, loc)));
        return msgs;
    }

    // Lokasi-lokasi yang pernah dikunjungi pemain
    public Set<String> visitedLocations() { return visitedLocations; }

    public boolean hasVisited(String locId) {
        return locId != null && visitedLocations.contains(locId.trim());
    }

    public void markVisited(String locId) {
        if (locId != null && !locId.isBlank()) {
            visitedLocations.add(locId.trim());
        }
    }

    // Memulihkan daftar lokasi yang pernah dikunjungi dari file simpanan
    public void restoreVisitedLocations(Iterable<String> locs) {
        visitedLocations.clear();
        visitedLocations.add("square");
        visitedLocations.add("home");
        if (locs != null) {
            for (String loc : locs) markVisited(loc);
        }
    }

    // Riset di perpustakaan: membuka perk dengan Poin Pengetahuan
    public String research(String id) {
        Catalog.Def d = Catalog.get(id);
        if (d == null || d.category() != Catalog.Category.RESEARCH) return "Riset tidak dikenal.";
        if (collection.has(id)) return d.name() + " sudah kamu kuasai.";
        if (!player.spendKnowledge(d.price())) return "Poin Pengetahuan tidak cukup (butuh " + d.price() + ").";
        collection.unlock(id);
        return "Riset selesai: " + d.name() + ". " + d.description();
    }

    // Hadiah festival musiman (sekali untuk setiap musim)
    public String festivalGift() {
        String[] ids = {"f_vas_sakura", "f_lentera", "f_keranjang_panen", "f_cemara_mini"};
        String id = ids[getSeason()];
        if (collection.has(id)) return null;
        unlock(id);
        return Catalog.get(id).name();
    }

    public void addFriendship(String npc, int n) {
        if (npc == null || Cast.get(npc) == null) return;
        friendship.merge(npc, n, (a, b) -> Math.min(MAX_FRIENDSHIP, a + b));
    }

    public int hearts(String npc) { return friendship.getOrDefault(npc, 0) / 10; }
    public int maxHearts() {
        int m = 0;
        for (int v : friendship.values()) m = Math.max(m, v / 10);
        return m;
    }

    // waktu (delegasi ke GameClock)
    /*
     * Memajukan waktu game secara dinamis berdasarkan delta time (detik real-life).
     * Mengembalikan pesan jika terjadi pergantian hari atau achievement baru (mis. "Kalong" / "Zombie Yaleville").
     */
    public List<String> tickTime(double dtSeconds) {
        List<String> msgs = new ArrayList<>();
        if (dtSeconds <= 0) return msgs;

        GameClock.TickResult res = clock.tick(dtSeconds);
        applyClockResult(res, msgs);

        for (String a : refreshAchievements()) {
            msgs.add("Achievement: " + a);
        }
        return msgs;
    }

    // Memproses efek pergantian hari dan flag begadang dari hasil perubahan jam
    private void applyClockResult(GameClock.TickResult res, List<String> msgs) {
        if (res.daysAdvanced() > 0) {
            int currentDay = clock.getDay();
            today.clear();
            if (lastActiveDay < currentDay - 1) streak = 0;
            int reset = quests.newDay(currentDay);
            msgs.add("Hari berganti ke Hari ke-" + currentDay + " (" + clock.formatted() + ").");
            if (reset > 0) msgs.add(reset + " quest harian kembali tersedia.");
            if ((currentDay - 1) % DAYS_PER_SEASON == 0) {
                msgs.add("Musim " + SEASONS[getSeason()] + " tiba di Yaleville!");
            }
        }

        if (res.reachedKalong() || clock.getAwakeMinutes() >= GameConstants.KALONG_AWAKE_MINUTES) {
            if (!flag("ach:kalong")) {
                setFlag("ach:kalong");
                bump("neg.kalong_count", 1);
            }
        }

        if (res.reachedExtremeAwake() || clock.getAwakeMinutes() >= GameConstants.EXTREME_AWAKE_MINUTES) {
            if (!flag("ach:zombie")) {
                setFlag("ach:zombie");
            }
        }
    }

    public GameClock getClock() { return clock; }
    public String getFormattedClock() { return clock.formatted(); }
    public int getMinuteOfDay() { return clock.getMinutesOfDay(); }

    public void setMinuteOfDay(int m) {
        clock.restore(clock.getDay(), m, clock.getAccumulatorSeconds(), clock.getAwakeMinutes());
    }

    public int getAwakeMinutes() { return clock.getAwakeMinutes(); }

    public void setAwakeMinutes(int m) {
        clock.restore(clock.getDay(), clock.getMinutesOfDay(), clock.getAccumulatorSeconds(), m);
    }

    // Memajukan waktu dalam jumlah menit yang tepat dan memproses pergantian hari/achievement.
    public List<String> advanceMinutes(int minutes) {
        List<String> msgs = new ArrayList<>();
        if (minutes <= 0) return msgs;
        applyClockResult(clock.addMinutes(minutes), msgs);
        for (String a : refreshAchievements()) msgs.add("Achievement: " + a);
        return msgs;
    }

    // Satu langkah waktu aktivitas = tepat satu jam, tidak meloncat ke batas fase visual.
    // Tetap dapat dipanggil pada fase malam; jika melewati tengah malam, hari diproses normal.
    public boolean advanceTime() {
        advanceMinutes(GameConstants.MINUTES_PER_HOUR);
        return true;
    }

    // Tidur normal: bangun esok hari pukul 07:00, energi pulih penuh, durasi terjaga reset
    public List<String> sleep() {
        clock.sleepToMorning();
        int currentDay = getDay();
        today.clear();
        if (lastActiveDay < currentDay - 1) streak = 0;
        player.restoreEnergy(player.getMaxEnergy());
        int reset = quests.newDay(currentDay);
        List<String> msgs = new ArrayList<>();
        msgs.add("Kamu tidur nyenyak. Hari ke-" + currentDay + " dimulai (" + clock.formatted() + "), energi pulih penuh.");
        if (reset > 0) msgs.add(reset + " quest kembali tersedia.");
        if ((currentDay - 1) % DAYS_PER_SEASON == 0) msgs.add("Musim " + SEASONS[getSeason()] + " tiba di Yaleville!");
        fire(GameEvent.check());
        for (String a : refreshAchievements()) msgs.add("Achievement: " + a);
        return msgs;
    }

    // Pingsan karena kelelahan: bangun esok hari pukul 12:00, mencatat statistik pingsan
    public List<String> faint() {
        GameClock.TickResult timeResult = clock.faintToNoon();
        List<String> msgs = new ArrayList<>();
        applyClockResult(timeResult, msgs);
        int currentDay = getDay();
        int recover = Math.max(1, (player.getMaxEnergy() * GameConstants.FAINT_RECOVERY_PERCENT) / 100);
        player.restoreEnergy(recover);
        bump("faint.count", 1);
        msgs.add("Kamu pingsan karena kelelahan! Bangun di Hari ke-" + currentDay + " pukul " + clock.formatted() + ". Waktu sejak tidur tetap dihitung.");
        fire(GameEvent.check());
        for (String a : refreshAchievements()) msgs.add("Achievement: " + a);
        return msgs;
    }

    public int getSeason() { return ((getDay() - 1) / DAYS_PER_SEASON) % 4; }
    public String getSeasonName() { return SEASONS[getSeason()]; }
    public String getPhaseName() { return PHASES[getSlot()]; }

    // statistik & bendera
    public int stat(String key) { return stats.getOrDefault(key, 0); }
    public void bump(String key, int n) { stats.merge(key, n, Integer::sum); }
    public Map<String, Integer> stats() { return stats; }
    public boolean flag(String f) { return flags.contains(f); }
    public void setFlag(String f) { flags.add(f); }
    public Set<String> flags() { return flags; }
    public Set<String> todaySet() { return today; }
    public Map<String, Integer> friendship() { return friendship; }

    // Memulihkan status permainan dari file simpanan
    public void restore(int day, int streak, int lastActiveDay, int completedCount) {
        clock.restore(Math.max(1, day), clock.getMinutesOfDay(), clock.getAccumulatorSeconds(), clock.getAwakeMinutes());
        this.streak = Math.max(0, streak);
        this.lastActiveDay = Math.max(0, lastActiveDay);
        this.completedCount = Math.max(0, completedCount);
    }

    // Memulihkan state jam lengkap dari file simpanan
    public void restoreClock(int day, int minutesOfDay, double accumulatorSeconds, int awakeMinutes) {
        clock.restore(day, minutesOfDay, accumulatorSeconds, awakeMinutes);
    }

    public void setSlot(int s) {
        clock.restore(clock.getDay(), GameClock.slotToMinutes(s), 0.0, clock.getAwakeMinutes());
    }

    // Hanya untuk uji: mengatur streak
    public void setStreakForTest(int s) { streak = s; lastActiveDay = getDay(); }

    public int getLastActiveDay() { return lastActiveDay; }
    public int getLastXp() { return lastXp; }
    public int getLastCoins() { return lastCoins; }
    public RewardResult getLastResult() { return lastResult; }

    public Player getPlayer() { return player; }
    public QuestManager quests() { return quests; }
    public List<Quest> getQuests() { return quests.all(); }
    public List<Achievement> getAchievements() { return achievements; }
    public Collection getCollection() { return collection; }
    public int getDay() { return clock.getDay(); }
    public int getSlot() { return clock.getPhaseSlot(); }
    public int getStreak() { return streak; }
    public int getCompletedCount() { return completedCount; }

    // Apakah quest EPIC tertentu sudah tuntas (untuk ending)
    public boolean epicDone(String id) {
        Quest q = quests.find(id);
        return q != null && q.getTier() == Tier.EPIC && q.getState() == Quest.State.DONE;
    }
}
