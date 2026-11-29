package yaleville.ui;

import java.util.List;

import javafx.scene.canvas.GraphicsContext;
import yaleville.assets.CharacterArt;
import yaleville.assets.CharacterArt.Face;
import yaleville.assets.Pal;
import yaleville.assets.Px;
import yaleville.audio.Sfx;
import yaleville.model.Catalog;
import yaleville.model.Game;
import yaleville.model.Player;
import yaleville.quest.Quest;

// HUD: potret & bingkai profil, level, bar XP & energi, koin, streak, jam-hari-musim, pelacak quest, tombol menu, & petunjuk kontrol
public final class Hud {
    public interface Buttons {
        void bag();
        void quests();
        void achievements();
        void collection();
        void profile();
        void map();
        void sound();
        void menu();
    }

    private static final String CONTROLS_HINT = "SHIFT: Berlari  •  M: Peta  •  E: Interaksi  •  ESC: Menu";

    private final Buttons buttons;
    private double xpShown = -1, energyShown = -1;
    public Face face = Face.SMILE;
    public double faceTimer;
    private boolean showControlsHint = true;

    public Hud(Buttons b) { this.buttons = b; }

    public boolean isShowControlsHint() { return showControlsHint; }
    public void setShowControlsHint(boolean show) { this.showControlsHint = show; }
    public void toggleControlsHint() { this.showControlsHint = !this.showControlsHint; }

    public void update(double dt, Game g) {
        Player p = g.getPlayer();
        double xpT = p.getXp() / (double) p.xpToNextLevel();
        double enT = p.getEnergy() / (double) p.getMaxEnergy();
        xpShown = xpShown < 0 ? xpT : xpShown + (xpT - xpShown) * Math.min(1, dt * 5);
        energyShown = energyShown < 0 ? enT : energyShown + (enT - energyShown) * Math.min(1, dt * 6);
        if (faceTimer > 0 && (faceTimer -= dt) <= 0) face = Face.SMILE;
    }

    public void mood(Face f, double seconds) {
        face = f;
        faceTimer = seconds;
    }

    public static int frameColor(String frame) {
        if (frame == null) return Pal.UI_WOOD3;
        return switch (frame) {
            case "fr_daun" -> 0xFF5F9C4A;
            case "fr_perak" -> 0xFFC8D0DC;
            case "fr_bunga" -> 0xFFF08AA8;
            case "fr_emas" -> 0xFFF2C14E;
            case "fr_legenda" -> 0xFF8F72C9;
            default -> Pal.UI_WOOD3;
        };
    }

    public void draw(GraphicsContext g, UiManager ui, Game game, yaleville.assets.Look look, double uiW, double uiH,
                     double time, double coinPulse, boolean showButtons) {
        Player p = game.getPlayer();
        // profil kiri atas
        Gfx.panel(g, 6, 6, 176, 46, Gfx.Style.WOOD);
        String frame = game.getCollection().frame();
        int fc = frameColor(frame);
        if ("fr_legenda".equals(frame)) fc = Px.mix(0xFFF2C14E, 0xFF8F72C9, 0.5 + 0.5 * Math.sin(time * 2));
        Gfx.fill(g, 10, 10, 38, 38, Pal.INK);
        Gfx.fill(g, 11, 11, 36, 36, fc);
        Gfx.fill(g, 11, 11, 36, 1, Px.lighter(fc, 0.4));
        Gfx.fill(g, 13, 13, 32, 32, 0xFFBFE0F0);
        Gfx.fill(g, 13, 37, 32, 8, 0xFF9CCB7A);
        boolean blink = ((int) (time * 10)) % 37 == 0;
        Gfx.image(g, CharacterArt.portrait(look, face, blink, false), 13, 13);
        if ("fr_bunga".equals(frame) || "fr_daun".equals(frame)) {
            int leaf = "fr_bunga".equals(frame) ? 0xFFFFFFFF : 0xFF8BD06F;
            Gfx.fill(g, 10, 10, 3, 3, leaf);
            Gfx.fill(g, 45, 45, 3, 3, leaf);
        }
        String name = "arka".equals(p.getAvatar()) ? "Arka" : "Nara";
        Gfx.textShadow(g, name, 54, 10, Pal.CREAM, Pal.INK);
        String lv = "Lv " + p.getLevel();
        Gfx.chip(g, lv, 54 + Gfx.width(name) + 5, 9, 0xFFD9822B, Pal.WHITE);
        String title = game.getCollection().title();
        String tname = title != null && Catalog.get(title) != null ? Catalog.get(title).name() : p.getTitle();
        Gfx.text(g, tname, 178 - Gfx.width(tname) - 2, 10, 0xFFE3C99E);
        // XP
        Gfx.icon(g, "xp", 52, 21);
        Gfx.bar(g, 66, 23, 110, 7, xpShown, 0xFFF2C14E);
        ui.region(52, 21, 126, 10, null, "XP " + p.getXp() + "/" + p.xpToNextLevel() + " menuju Level " + (p.getLevel() + 1));
        // energi
        Gfx.icon(g, "energy", 52, 34);
        double er = energyShown;
        int ec = er > 0.5 ? 0xFF6FC35A : er > 0.25 ? 0xFFE8B23A : 0xFFE0573F;
        if (er <= 0.25 && ((int) (time * 3)) % 2 == 0) ec = 0xFFFF8060;
        Gfx.bar(g, 66, 35, 110, 11, er, ec);
        String et = p.getEnergy() + "/" + p.getMaxEnergy();
        Gfx.textOutline(g, et, 66 + (110 - Gfx.width(et)) / 2.0, 36, Pal.WHITE, Pal.INK);
        ui.region(52, 34, 126, 12, null, "Energi: makan, minum, duduk, atau tidur untuk memulihkan");

        // jam & musim kanan atas
        double rx = uiW - 140;
        Gfx.panel(g, rx, 6, 134, 32, Gfx.Style.WOOD);
        String[] icons = {"sunrise", "sun", "sunset", "moon"};
        int slot = game.getSlot();
        Gfx.fill(g, rx + 4, 10, 24, 24, slot == 3 ? 0xFF2A3060 : slot == 2 ? 0xFFE08A4A : 0xFF8FD0F0);
        Gfx.icon(g, icons[slot], rx + 10, 16);
        Gfx.textShadow(g, "Hari " + game.getDay() + "  •  " + game.getSeasonName(), rx + 32, 10, Pal.CREAM, Pal.INK);
        Gfx.textShadow(g, Game.PHASES[slot] + "  " + game.getFormattedClock(), rx + 32, 22, 0xFFE3C99E, Pal.INK);
        Gfx.icon(g, "leaf", rx + 118, 22);
        ui.region(rx, 6, 134, 32, null, "Waktu berjalan otomatis & maju +1 jam setiap selesai quest. Musim berganti tiap 7 hari.");
        // koin & streak
        double cy = 41;
        Gfx.panel(g, rx, cy, 70, 17, Gfx.Style.WOOD);
        double pulse = coinPulse > 0 ? Math.sin(coinPulse * Math.PI) * 2 : 0;
        Gfx.icon(g, "coin", rx + 4, cy + 3 - pulse);
        Gfx.textShadow(g, String.valueOf(p.getCoins()), rx + 19, cy + 4, coinPulse > 0 ? Pal.GOLD4 : Pal.CREAM, Pal.INK);
        ui.region(rx, cy, 70, 17, null, "Koin");
        Gfx.panel(g, rx + 72, cy, 62, 17, Gfx.Style.WOOD);
        Gfx.icon(g, "streak", rx + 75, cy + 3);
        Gfx.textShadow(g, game.getStreak() + " hari", rx + 89, cy + 4, Pal.CREAM, Pal.INK);
        ui.region(rx + 72, cy, 62, 17, null, "Streak: selesaikan quest setiap hari (bonus XP +2/hari)");

        // pelacak quest
        List<Quest> act = game.quests().active();
        if (!act.isEmpty()) {
            int shown = Math.min(4, act.size());
            int h = 16 + shown * 22;
            double qx = uiW - 152, qy = 62;
            Gfx.panel(g, qx, qy, 146, h, Gfx.Style.DARK);
            Gfx.icon(g, "quest", qx + 4, qy + 3);
            Gfx.textShadow(g, "QUEST AKTIF", qx + 19, qy + 4, Pal.GOLD4, Pal.INK);
            if (act.size() > shown) Gfx.text(g, "+" + (act.size() - shown), qx + 128, qy + 4, Pal.CREAM2);
            for (int i = 0; i < shown; i++) {
                Quest q = act.get(i);
                double y = qy + 16 + i * 22;
                boolean ready = q.getState() == Quest.State.READY || q.canTurnIn(game.getPlayer().getInventory());
                String t = q.getTitle();
                while (Gfx.width(t) > 120 && t.length() > 4) t = t.substring(0, t.length() - 2);
                if (!t.equals(q.getTitle())) t = t + "…";
                Gfx.text(g, ready ? "✓" : "•", qx + 5, y, ready ? 0xFF8BE08B : Pal.CREAM2);
                Gfx.text(g, t, qx + 13, y, ready ? 0xFF8BE08B : Pal.CREAM);
                Gfx.bar(g, qx + 13, y + 11, 104, 5, ready ? 1 : q.progressRatio(), ready ? 0xFF6FC35A : 0xFF6FA8E0);
                Gfx.text(g, ready ? "lapor" : q.progressText(), qx + 120, y + 9, 0xFFE3C99E);
                ui.region(qx, y - 2, 146, 22, buttons::quests, ready ? "Siap dilaporkan ke " + (q.isFromBoard() ? "Papan Quest / Jurnal" : q.getGiver()) : q.objective());
            }
        }

        // tombol bawah kanan & petunjuk kontrol bawah kiri
        if (showButtons) {
            String[][] b = {{"bag", "Tas  [I]"}, {"quest", "Quest  [Q]"}, {"trophy", "Prestasi  [T]"}, {"gift", "Koleksi & Hadiah  [C]"},
                    {"profile", "Profil & Lemari  [P]"}, {"map", "Peta  [M]"}, {Sfx.isMuted() ? "mute" : "sound", "Suara  [N]"}, {"menu", "Menu  [Esc]"}};
            Runnable[] act2 = {buttons::bag, buttons::quests, buttons::achievements, buttons::collection, buttons::profile, buttons::map, buttons::sound, buttons::menu};
            double bx = uiW - b.length * 22 - 4, by = uiH - 26;
            for (int i = 0; i < b.length; i++) ui.iconButton(g, bx + i * 22, by, b[i][0], b[i][1], false, act2[i]);

            drawControlsHint(g, ui, uiH, bx);
        }
    }

    /** Bar petunjuk kontrol ringkas semi-transparan (alpha 0.65) di sudut bawah-kiri layar. */
    private void drawControlsHint(GraphicsContext g, UiManager ui, double uiH, double rightButtonsX) {
        int bg = 0xA6140C10;     // gelap semi-transparan (~alpha 0.65)
        int border = 0xA64A3E44;
        double hx = 6;
        double hh = 16;

        if (showControlsHint) {
            int hintW = Gfx.width(CONTROLS_HINT) + 22;
            // Jika layar sempit dan mendekati tombol kanan-bawah, naikkan sedikit agar tidak bertumpuk
            double hy = (hx + hintW > rightButtonsX - 4) ? uiH - 44 : uiH - 22;

            Gfx.fill(g, hx, hy, hintW, hh, bg);
            Gfx.fill(g, hx, hy, hintW, 1, border);
            Gfx.fill(g, hx, hy + hh - 1, hintW, 1, border);
            Gfx.fill(g, hx, hy, 1, hh, border);
            Gfx.fill(g, hx + hintW - 1, hy, 1, hh, border);

            Gfx.textShadow(g, CONTROLS_HINT, hx + 6, hy + 4, Pal.CREAM, Pal.INK);

            double tx = hx + hintW - 12;
            boolean hov = ui.hovering(tx, hy, 12, hh);
            Gfx.text(g, "×", tx + 3, hy + 4, hov ? Pal.GOLD4 : Pal.CREAM2);
            ui.region(tx, hy, 12, hh, this::toggleControlsHint, "Sembunyikan petunjuk kontrol");
        } else {
            String showLbl = "? Kontrol";
            int btnW = Gfx.width(showLbl) + 10;
            double hy = uiH - 22;
            boolean hov = ui.hovering(hx, hy, btnW, hh);

            Gfx.fill(g, hx, hy, btnW, hh, hov ? 0xBF261B20 : bg);
            Gfx.fill(g, hx, hy, btnW, 1, border);
            Gfx.fill(g, hx, hy + hh - 1, btnW, 1, border);
            Gfx.fill(g, hx, hy, 1, hh, border);
            Gfx.fill(g, hx + btnW - 1, hy, 1, hh, border);

            Gfx.textShadow(g, showLbl, hx + 5, hy + 4, hov ? Pal.GOLD4 : Pal.CREAM2, Pal.INK);
            ui.region(hx, hy, btnW, hh, this::toggleControlsHint, "Tampilkan petunjuk kontrol");
        }
    }

    // Penanda di atas kepala warga: "!" quest baru, "?" siap lapor, "♥" cerita hati
    public static void indicator(GraphicsContext g, String mark, double x, double y, double time) {
        double bob = Math.round(Math.sin(time * 4) * 1.5);
        int bg = switch (mark) {
            case "?" -> 0xFF5F9C4A;
            case "♥" -> 0xFFE86F9A;
            case "…" -> 0xFF7A6A5A;
            default -> 0xFFE39A3B;
        };
        double bx = Math.round(x - 6), by = Math.round(y - 14 + bob);
        Gfx.fill(g, bx, by, 12, 12, Pal.INK);
        Gfx.fill(g, bx + 1, by + 1, 10, 10, bg);
        Gfx.fill(g, bx + 1, by + 1, 10, 1, Px.lighter(bg, 0.4));
        Gfx.fill(g, bx + 5, by + 12, 2, 2, Pal.INK);
        Gfx.text(g, mark, Math.round(x - Gfx.width(mark) / 2.0), by + 2, Pal.WHITE);
    }

    // Gelembung petunjuk interaksi "[E] Bicara"
    public static void prompt(GraphicsContext g, String label, double x, double y) {
        String key = "E";
        int w = Gfx.width(label) + 22;
        double bx = Math.round(x - w / 2.0), by = Math.round(y - 16);
        Gfx.panel(g, bx, by, w, 14, Gfx.Style.TOOLTIP);
        Gfx.fill(g, bx + 3, by + 2, 11, 10, Pal.UI_WOOD);
        Gfx.text(g, key, bx + 6, by + 3, Pal.CREAM);
        Gfx.text(g, label, bx + 18, by + 3, Pal.UI_TEXT);
        Gfx.fill(g, Math.round(x) - 1, by + 14, 3, 2, Pal.INK);
    }
}