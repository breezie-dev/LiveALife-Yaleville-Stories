package yaleville.ui;

import javafx.scene.canvas.GraphicsContext;
import yaleville.assets.CastLooks;
import yaleville.assets.CharacterArt;
import yaleville.assets.Pal;
import yaleville.assets.Px;
import yaleville.save.SaveManager;

// Layar judul, pemilihan karakter, dan layar memuat. Latar dunia digambar oleh pengendali
public final class TitleScreen {
    public interface Actions {
        void newGame();
        void continueGame();
        void exit();
        void chooseAvatar(String avatar);
        void back();
    }

    private final Actions act;
    private final String version;

    public TitleScreen(Actions act, String version) {
        this.act = act;
        this.version = version;
    }

    private static void logo(GraphicsContext g, double cx, double y, double time) {
        String a = "Live a Life", b = "Yaleville Stories";
        int k = 4;
        double aw = Gfx.width(a) * k;
        double bob = Math.round(Math.sin(time * 1.5) * 2);
        // papan kayu
        int bw = (int) aw + 60, bh = 84;
        double bx = Math.round(cx - bw / 2.0), by = y - 10 + bob;
        Gfx.fill(g, bx + 18, by - 16, 4, 18, Pal.UI_WOOD);
        Gfx.fill(g, bx + bw - 22, by - 16, 4, 18, Pal.UI_WOOD);
        Gfx.panel(g, bx, by, bw, bh, Gfx.Style.WOOD);
        for (int i = 0; i < 4; i++) Gfx.fill(g, bx + 3, by + 14 + i * 18, bw - 6, 1, 0xFF4E2E20);
        // daun
        for (int i = 0; i < 5; i++) {
            double lx = bx - 6 + i * 4, ly = by + bh - 10 - (i % 2) * 4;
            Gfx.fill(g, lx, ly, 6, 4, i % 2 == 0 ? 0xFF6FB84A : 0xFF4F9A3A);
            Gfx.fill(g, bx + bw - lx + bx - 2, ly, 6, 4, i % 2 == 0 ? 0xFF6FB84A : 0xFF4F9A3A);
        }
        Gfx.fill(g, bx - 2, by + bh - 16, 6, 6, 0xFFF08AA8);
        Gfx.fill(g, bx + bw - 4, by + bh - 16, 6, 6, 0xFFF2C14E);
        double tx = Math.round(cx - aw / 2);
        Gfx.textScaled(g, a, tx + 2, by + 10 + 2, k, 0xFF3A1E14);
        Gfx.textOutlineScaled(g, a, tx, by + 10, k, Pal.GOLD4, 0xFF5A2E1A);
        double bw2 = Gfx.width(b) * 2;
        Gfx.textOutlineScaled(g, b, Math.round(cx - bw2 / 2), by + 54, 2, Pal.CREAM, 0xFF3A1E14);
        // kilau
        double sx = tx + ((time * 60) % (aw + 80)) - 40;
        if (sx > tx && sx < tx + aw) Gfx.fill(g, sx, by + 12, 2, 26, 0x55FFFFFF);
    }

    public void drawTitle(GraphicsContext g, UiManager ui, double uiW, double uiH, double time) {
        Gfx.fill(g, 0, 0, uiW, uiH, 0x30140C10);
        logo(g, uiW / 2, 34, time);
        boolean has = SaveManager.exists();
        SaveManager.Summary s = has ? SaveManager.summary() : null;
        double bw = 150, bx = Math.round(uiW / 2 - bw / 2), by = 150;
        Gfx.panel(g, bx - 14, by - 10, bw + 28, 112, Gfx.Style.PAPER);
        ui.button(g, bx, by, bw, 22, "Mulai Baru", true, act::newGame);
        ui.button(g, bx, by + 30, bw, 22, "Lanjutkan", has, act::continueGame);
        String info = s != null ? "Hari " + s.day() + " • Level " + s.level() + " • " + s.coins() + " koin" : "Belum ada data simpanan";
        Gfx.textCenter(g, info, uiW / 2, by + 56, Pal.UI_MUTED);
        ui.button(g, bx, by + 70, bw, 22, "Keluar", true, act::exit);
        String help = "WASD/Panah: jalan  •  Shift: lari  •  E/Spasi: interaksi  •  Klik: jalan & pilih  •  F11: perbesar/pulihkan jendela";
        Gfx.panel(g, uiW / 2 - Gfx.width(help) / 2.0 - 8, uiH - 34, Gfx.width(help) + 16, 15, Gfx.Style.DARK);
        Gfx.textCenter(g, help, uiW / 2, uiH - 31, Pal.CREAM2);
        Gfx.text(g, "v" + version, 6, uiH - 13, 0xCCFFF6E4);
        String cr = "Pixel art & kode: buatan sendiri";
        Gfx.text(g, cr, uiW - Gfx.width(cr) - 6, uiH - 13, 0xCCFFF6E4);
    }

    public void drawSelect(GraphicsContext g, UiManager ui, double uiW, double uiH, double time) {
        Gfx.fill(g, 0, 0, uiW, uiH, 0x66140C10);
        String t = "Siapa namamu, pendatang?";
        Gfx.textOutlineScaled(g, t, Math.round(uiW / 2 - Gfx.width(t)), 26, 2, Pal.CREAM, Pal.INK);
        String[][] who = {{"nara", "Nara", "Ceria dan pantang menyerah. Suka jalan pagi dan buku cerita."},
                {"arka", "Arka", "Tenang dan penasaran. Suka olahraga dan memperbaiki barang."}};
        double cw = 170, gap = 24, x0 = Math.round(uiW / 2 - cw - gap / 2);
        for (int i = 0; i < 2; i++) {
            double x = x0 + i * (cw + gap), y = 62;
            boolean hov = ui.hovering(x, y, cw, 230);
            Gfx.panel(g, x, y - (hov ? 2 : 0), cw, 230, Gfx.Style.PAPER);
            double sy = y + 10 - (hov ? 2 : 0);
            Gfx.fill(g, x + 10, sy, cw - 20, 120, 0xFFCFE6F2);
            Gfx.fill(g, x + 10, sy + 86, cw - 20, 34, 0xFF9CCB7A);
            Gfx.fill(g, x + 10, sy + 86, cw - 20, 2, 0xFF7FB060);
            Gfx.fill(g, x + cw / 2 - 26, sy + 104, 52, 6, 0x33000000);
            int f = hov ? new int[]{CharacterArt.STEP_A, CharacterArt.STAND, CharacterArt.STEP_B, CharacterArt.STAND}[(int) (time * 7) % 4]
                    : ((int) (time * 1.6)) % 2 == 0 ? CharacterArt.STAND : CharacterArt.BREATH;
            Px fr = CharacterArt.frames(CastLooks.of(who[i][0]))[CharacterArt.DOWN][f];
            Gfx.image(g, fr, x + cw / 2 - 32, sy + 14, 4);
            Gfx.textOutlineScaled(g, who[i][1], Math.round(x + cw / 2 - Gfx.width(who[i][1])), sy + 128, 2, Pal.GOLD4, Pal.INK);
            Gfx.paragraph(g, who[i][2], x + 12, sy + 152, (int) cw - 24, Pal.UI_TEXT);
            final String id = who[i][0];
            ui.button(g, x + 20, y + 200, cw - 40, 20, "Pilih " + who[i][1], true, () -> act.chooseAvatar(id));
            ui.region(x, y, cw, 196, () -> act.chooseAvatar(id));
        }
        ui.button(g, 10, uiH - 30, 80, 20, "Kembali", true, act::back);
    }

    public void drawLoading(GraphicsContext g, double uiW, double uiH, double time, double progress, String tip) {
        Gfx.fill(g, 0, 0, uiW, uiH, 0xFF1E1418);
        // bintang
        for (int i = 0; i < 60; i++) {
            double sx = (i * 97.3) % uiW, sy = (i * 53.7) % (uiH * 0.6);
            if (Math.sin(time * 2 + i) > 0.2) Gfx.fill(g, sx, sy, 1, 1, 0x99FFF6E4);
        }
        String t = "Memuat Yaleville";
        int dots = (int) (time * 3) % 4;
        Gfx.textOutlineScaled(g, t + ".".repeat(dots), Math.round(uiW / 2 - Gfx.width(t)), uiH / 2 - 40, 2, Pal.CREAM, Pal.INK);
        double bw = 220;
        Gfx.bar(g, uiW / 2 - bw / 2, uiH / 2 - 12, bw, 10, progress, 0xFFF2C14E);
        // karakter berjalan di atas bar
        Px fr = CharacterArt.frames(CastLooks.of("nara"))[CharacterArt.RIGHT][new int[]{1, 0, 3, 0}[(int) (time * 8) % 4]];
        Gfx.image(g, fr, uiW / 2 - bw / 2 + bw * progress - 16, uiH / 2 - 60, 2);
        Gfx.paragraph(g, tip, uiW / 2 - 160, uiH / 2 + 10, 320, 0xFFE3C99E);
    }
}
