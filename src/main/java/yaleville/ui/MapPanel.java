package yaleville.ui;

import javafx.scene.canvas.GraphicsContext;
import yaleville.assets.Pal;
import yaleville.assets.Px;
import yaleville.assets.Season;
import yaleville.story.Story;

// Peta desa bergaya pixel: klik lokasi yang sudah dikunjungi untuk berpindah cepat. Menampilkan penanda quest & status kunci tiap lokasi
public final class MapPanel {
    private boolean visible;
    private final UiActions act;
    private Px art;
    private int artSeason = -1;
    private static final int MW = 220, MH = 132;
    private static final String TELEPORT_INFO = "Map dapat digunakan untuk teleport ke lokasi yang sudah pernah dikunjungi.";
    private static final String LOCKED_TOAST = "Kunjungi lokasi ini terlebih dahulu untuk membuka teleport!";

    // id, x, y (koordinat peta)
    private static final Object[][] PINS = {
            {"square", 110, 52}, {"home", 34, 64}, {"gym", 42, 24}, {"library", 178, 24},
            {"hall", 110, 20}, {"shop", 186, 64}, {"park", 110, 112}, {"rahma", 42, 100}};

    public MapPanel(UiActions act) { this.act = act; }

    public boolean isVisible() { return visible; }
    public void open() { visible = true; }
    public void close() { visible = false; }

    private Px build(int season) {
        Px p = new Px(MW, MH);
        int[] gr = Season.grass(season);
        p.rect(0, 0, MW, MH, gr[2]);
        for (int y = 0; y < MH; y++) for (int x = 0; x < MW; x++) {
            double n = Px.smooth(x, y, 9, 4);
            if (n > 0.62) p.set(x, y, gr[3]);
            else if (n < 0.3) p.set(x, y, gr[1]);
        }
        int dirt = 0xFFD9B27A, dirtD = 0xFFB88A55;
        // jalan
        p.rect(14, 32, 192, 6, dirt);
        p.rect(18, 70, 184, 6, dirt);
        p.rect(106, 32, 8, 80, dirt);
        p.rect(36, 70, 6, 30, dirt);
        p.ellipse(110, 52, 26, 16, 0xFFC8C0B0);
        p.ellipse(110, 52, 24, 14, 0xFFDCD4C4);
        p.ellipse(110, 52, 7, 4, 0xFF6FB8E0);
        // taman: jalur & kolam
        p.ellipse(110, 112, 40, 16, dirt);
        p.ellipse(110, 112, 36, 13, gr[2]);
        p.ellipse(110, 112, 24, 9, 0xFF4F9CD0);
        p.ellipse(108, 110, 18, 5, 0xFF6FB8E0);
        p.hline(0, MW - 1, 0, dirtD);
        // bangunan mini
        house(p, 30, 12, 0xFFB0463F, 0xFFE8D5B5);    // gym
        house(p, 166, 12, 0xFF4F6FA0, 0xFFE8D5B5);   // perpustakaan
        house(p, 96, 4, 0xFF7A4A8E, 0xFFF0E0C8);     // balai
        house(p, 22, 52, 0xFFC86A3A, 0xFFF2D7B6);    // rumah
        house(p, 174, 52, 0xFF5F9C4A, 0xFFF0E0C0);   // swalayan
        house(p, 30, 88, 0xFF9A5AAE, 0xFFF0E0E8);    // bu rahma
        // kincir & pohon
        p.rect(176, 92, 6, 14, 0xFFE8D5B5);
        p.line(172, 88, 186, 102, 0xFF7A4B32);
        p.line(186, 88, 172, 102, 0xFF7A4B32);
        int[] lv = Season.leaves(season);
        int[][] trees = {{8, 8}, {70, 8}, {150, 8}, {212, 10}, {8, 46}, {212, 46}, {8, 84}, {70, 92}, {150, 92}, {212, 84},
                {60, 122}, {160, 122}, {14, 124}, {206, 124}, {84, 86}, {138, 86}};
        for (int[] t : trees) {
            p.ellipse(t[0], t[1] + 4, 3, 1.5, 0x33000000);
            p.ellipse(t[0], t[1], 5, 4.5, lv[1]);
            p.ellipse(t[0] - 1, t[1] - 1, 3.5, 3, lv[2]);
            p.set(t[0] - 2, t[1] - 2, lv[3]);
        }
        // bingkai perkamen
        for (int x = 0; x < MW; x++) { p.set(x, 0, Pal.UI_WOOD); p.set(x, MH - 1, Pal.UI_WOOD); }
        for (int y = 0; y < MH; y++) { p.set(0, y, Pal.UI_WOOD); p.set(MW - 1, y, Pal.UI_WOOD); }
        return p;
    }

    private static void house(Px p, int x, int y, int roof, int wall) {
        p.rect(x + 2, y + 8, 24, 12, wall);
        p.rect(x + 2, y + 19, 24, 1, Px.darker(wall, 0.3));
        for (int i = 0; i < 8; i++) p.hline(x + 8 - i, x + 20 + i, y + i + 1, roof);
        p.hline(x + 1, x + 27, y + 8, Px.darker(roof, 0.3));
        p.rect(x + 12, y + 13, 4, 7, 0xFF7A4B32);
        p.rect(x + 5, y + 11, 4, 4, 0xFF8FD0F0);
        p.rect(x + 19, y + 11, 4, 4, 0xFF8FD0F0);
        p.selout(0.4);
    }

    // Ikon gembok pixel (7x8 px) untuk penanda lokasi yang belum pernah dikunjungi
    private static void drawLock(GraphicsContext g, double x, double y) {
        // lengkungan atas gembok
        Gfx.fill(g, x + 2, y, 3, 1, 0xFF5A5E66);
        Gfx.fill(g, x + 1, y + 1, 1, 2, 0xFF5A5E66);
        Gfx.fill(g, x + 5, y + 1, 1, 2, 0xFF5A5E66);
        // badan gembok
        Gfx.fill(g, x, y + 3, 7, 5, Pal.INK);
        Gfx.fill(g, x + 1, y + 4, 5, 3, 0xFF9EA4AE);
        // lubang kunci
        Gfx.fill(g, x + 3, y + 5, 1, 2, Pal.INK);
    }

    public void draw(GraphicsContext g, UiManager ui, double uiW, double uiH, double time) {
        if (!visible) return;
        int season = act.game().getSeason();
        if (art == null || artSeason != season) {
            art = build(season);
            artSeason = season;
        }
        Gfx.fill(g, 0, 0, uiW, uiH, 0x88140C10);
        ui.block(0, 0, uiW, uiH);

        int k = uiH >= 340 && uiW >= 480 ? 2 : 1;
        int w = MW * k + 24;
        boolean twoLineInfo = Gfx.width(TELEPORT_INFO) > w - 24;
        int topExtra = twoLineInfo ? 22 : 12;
        int h = MH * k + 46 + topExtra;

        double x = Math.round((uiW - w) / 2), y = Math.round((uiH - h) / 2);
        Gfx.panel(g, x, y, w, h, Gfx.Style.PAPER);
        ui.iconButton(g, x + w - 24, y + 4, "close", "Tutup  [Esc]", false, act::closePanels);

        Gfx.icon(g, "map", x + 10, y + 9);
        Gfx.textScaled(g, "Peta Yaleville", x + 26, y + 10, 1, Pal.UI_WOOD);

        // Keterangan teleport
        if (twoLineInfo) {
            Gfx.text(g, "Map dapat digunakan untuk teleport ke lokasi", x + 12, y + 23, Pal.UI_MUTED);
            Gfx.text(g, "yang sudah pernah dikunjungi.", x + 12, y + 33, Pal.UI_MUTED);
        } else {
            Gfx.text(g, TELEPORT_INFO, x + 12, y + 23, Pal.UI_MUTED);
        }

        double mx = x + 12, my = y + 26 + topExtra;
        Gfx.image(g, art, mx, my, k);
        String cur = act.currentLocation();

        for (Object[] pin : PINS) {
            String id = (String) pin[0];
            double px = mx + (int) pin[1] * k, py = my + (int) pin[2] * k;
            Story.Loc loc = Story.loc(id);
            String label = loc.name();

            boolean here = id.equals(cur);
            boolean visited = here || act.game().hasVisited(id);
            int lw = Gfx.width(label) + (visited ? 8 : 17);
            boolean hov = ui.hovering(px - lw / 2.0, py - 6, lw, 22);
            double bob = (hov && visited) ? -1 : 0;

            // pin lokasi
            Gfx.fill(g, px - 3, py - 4 + bob, 7, 7, Pal.INK);
            int pinColor = !visited ? 0xFF8A8E96 : (here ? 0xFF4F9CD0 : 0xFFE0573F);
            Gfx.fill(g, px - 2, py - 3 + bob, 5, 5, pinColor);
            Gfx.fill(g, px - 1, py - 2 + bob, 1, 1, visited ? Pal.WHITE : 0xFFC8CCD4);

            // label lokasi (terbuka vs terkunci)
            if (visited) {
                Gfx.panel(g, px - lw / 2.0, py + 5 + bob, lw, 13, hov ? Gfx.Style.SLOT_SEL : Gfx.Style.TOOLTIP);
                Gfx.text(g, label, px - lw / 2.0 + 4, py + 7 + bob, Pal.UI_TEXT);
            } else {
                double bx = px - lw / 2.0, by = py + 5;
                Gfx.fill(g, bx, by, lw, 13, 0xFF5A5E66);
                Gfx.fill(g, bx + 1, by + 1, lw - 2, 11, hov ? 0xFFC4C8D0 : 0xFFD2D6DE);
                drawLock(g, bx + 3, by + 2);
                Gfx.text(g, label, bx + 12, by + 2, 0xFF666A72);
            }

            String mark = act.mapMark(id);
            if (!mark.isEmpty()) Hud.indicator(g, mark, px + lw / 2.0, py + 4, time);
            if (here && ((int) (time * 3)) % 2 == 0) Gfx.text(g, "▼", px - 2, py - 14, 0xFF4F9CD0);

            String tooltip = here ? "Kamu di sini"
                    : !visited ? "Terkunci — Kunjungi lokasi ini terlebih dahulu"
                    : loc.subtitle();

            ui.region(px - lw / 2.0, py - 6, lw, 22, () -> {
                if (visited) {
                    act.travel(id);
                } else {
                    act.toast(LOCKED_TOAST);
                }
            }, tooltip);
        }

        String legend = "! quest baru   ? siap lapor   ♥ cerita hati";
        Gfx.text(g, legend, x + 12, y + h - 15, Pal.UI_MUTED);
        double lx = x + 12 + Gfx.width(legend) + 10;
        if (lx + 48 < x + w - 8) {
            drawLock(g, lx, y + h - 16);
            Gfx.text(g, "terkunci", lx + 10, y + h - 15, Pal.UI_MUTED);
        }
    }
}