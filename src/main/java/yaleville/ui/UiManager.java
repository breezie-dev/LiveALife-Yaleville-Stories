package yaleville.ui;

import java.util.ArrayList;
import java.util.List;

import javafx.scene.canvas.GraphicsContext;
import yaleville.assets.Pal;
import yaleville.audio.Sfx;

/*
 * UI immediate-mode: setiap frame komponen mendaftarkan area klik (hit rect). Klik mouse dicocokkan
 * dengan area paling atas; hover dan tooltip memakai daftar dari frame sebelumnya.
 */
public final class UiManager {
    private record Hit(double x, double y, double w, double h, Runnable action, String tooltip) {
        boolean contains(double px, double py) { return px >= x && py >= y && px < x + w && py < y + h; }
    }

    private List<Hit> hits = new ArrayList<>();
    private List<Hit> last = new ArrayList<>();
    private Hit hovered;
    public double mx = -100, my = -100;
    // Putaran roda mouse yang belum dipakai (positif = ke bawah)
    public double wheel;
    public double uiW = 640, uiH = 360;

    public void begin() {
        List<Hit> tmp = last;
        last = hits;
        hits = tmp;
        hits.clear();
        hovered = null;
        for (int i = last.size() - 1; i >= 0; i--) {
            if (last.get(i).contains(mx, my)) { hovered = last.get(i); break; }
        }
    }

    public void region(double x, double y, double w, double h, Runnable action, String tooltip) {
        hits.add(new Hit(x, y, w, h, action, tooltip));
    }

    public void region(double x, double y, double w, double h, Runnable action) { region(x, y, w, h, action, null); }

    // Area yang menelan klik (latar panel)
    public void block(double x, double y, double w, double h) { hits.add(new Hit(x, y, w, h, null, null)); }

    public boolean hovering(double x, double y, double w, double h) {
        return hovered != null && Math.abs(hovered.x - x) < 0.5 && Math.abs(hovered.y - y) < 0.5
                && Math.abs(hovered.w - w) < 0.5 && Math.abs(hovered.h - h) < 0.5;
    }

    public boolean overAnything() { return hovered != null; }

    // Klik di koordinat UI; true bila ditangani UI
    public boolean click(double x, double y) {
        for (int i = hits.size() - 1; i >= 0; i--) {
            Hit h = hits.get(i);
            if (h.contains(x, y)) {
                if (h.action != null) {
                    Sfx.click();
                    h.action.run();
                }
                return true;
            }
        }
        return false;
    }

    // komponen siap pakai
    public void button(GraphicsContext g, double x, double y, double w, double h, String label, boolean enabled, Runnable action) {
        boolean hov = enabled && hovering(x, y, w, h);
        Gfx.button(g, x, y + (hov ? -1 : 0), w, h, label, hov, enabled);
        region(x, y, w, h, enabled ? action : () -> Sfx.error());
    }

    // Tombol ikon kecil dengan tooltip
    public void iconButton(GraphicsContext g, double x, double y, String icon, String tooltip, boolean active, Runnable action) {
        int s = 20;
        boolean hov = hovering(x, y, s, s);
        Gfx.panel(g, x, y, s, s, Gfx.Style.WOOD);
        if (active || hov) Gfx.fill(g, x + 2, y + 2, s - 4, s - 4, active ? 0xFF8A5A3A : 0xFF7A4E34);
        Gfx.icon(g, icon, x + 4, y + 4 - (hov ? 1 : 0));
        region(x, y, s, s, action, tooltip);
    }

    // Tooltip untuk area yang sedang di-hover (dipanggil paling akhir)
    public void drawTooltip(GraphicsContext g) {
        if (hovered == null || hovered.tooltip == null) return;
        String t = hovered.tooltip;
        int w = Gfx.width(t) + 8;
        double x = Math.min(uiW - w - 2, mx + 8), y = my + 12;
        if (y + 14 > uiH) y = my - 16;
        Gfx.panel(g, x, y, w, 14, Gfx.Style.TOOLTIP);
        Gfx.text(g, t, x + 4, y + 3, Pal.UI_TEXT);
    }

    public int takeWheel() {
        int w = (int) Math.signum(wheel);
        wheel = 0;
        return w;
    }
}
