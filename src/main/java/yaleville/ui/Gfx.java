package yaleville.ui;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.paint.Color;
import yaleville.assets.Assets;
import yaleville.assets.Pal;
import yaleville.assets.PixelFont;
import yaleville.assets.Px;

/*
 * Primitif gambar UI pixel: teks bitmap, bingkai kayu & kertas, tombol, slot, bar, dan chip.
 * Semua koordinat dalam satuan UI (1 satuan = setengah piksel dunia) dan dibulatkan supaya tajam.
 */
public final class Gfx {
    private Gfx() {}

    public enum Style { PAPER, WOOD, DARK, SLOT, SLOT_SEL, BUTTON, BUTTON_HOVER, BUTTON_OFF, CHIP, TOOLTIP }

    private static final Map<Integer, Color> COLORS = new HashMap<>();

    public static Color col(int argb) {
        return COLORS.computeIfAbsent(argb, c -> Color.rgb((c >> 16) & 255, (c >> 8) & 255, c & 255, ((c >>> 24) & 255) / 255.0));
    }

    public static int alpha(int rgb, double a) { 
        return ((int) Math.round(Math.max(0, Math.min(1, a)) * 255) << 24) | (rgb & 0xFFFFFF); 
    }

    public static void fill(GraphicsContext g, double x, double y, double w, double h, int argb) {
        g.setFill(col(argb));
        g.fillRect(Math.round(x), Math.round(y), Math.round(w), Math.round(h));
    }

    // teks
    public static int width(String s) { return PixelFont.width(s); }

    public static void text(GraphicsContext g, String s, double x, double y, int color) {
        textScaled(g, s, x, y, 1, color);
    }

    public static void textScaled(GraphicsContext g, String s, double x, double y, double k, int color) {
        Image atlas = Assets.font(color);
        double cx = Math.round(x), cy = Math.round(y);
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (c == ' ') { cx += 4 * k; continue; }
            if (c == '…') {
                for (int d = 0; d < 3; d++) cx = glyph(g, atlas, '.', cx, cy, k);
                continue;
            }
            cx = glyph(g, atlas, c, cx, cy, k);
        }
    }

    private static double glyph(GraphicsContext g, Image atlas, char c, double x, double y, double k) {
        int gx = Assets.glyphX(c);
        if (gx < 0) return x + 4 * k;
        int gw = PixelFont.glyph(c)[0].length;
        g.drawImage(atlas, gx, 0, gw, PixelFont.HEIGHT, x, y, gw * k, PixelFont.HEIGHT * k);
        return x + (gw + PixelFont.SPACING) * k;
    }

    public static void textShadow(GraphicsContext g, String s, double x, double y, int color, int shadow) {
        text(g, s, x + 1, y + 1, shadow);
        text(g, s, x, y, color);
    }

    public static void textOutline(GraphicsContext g, String s, double x, double y, int color, int outline) {
        textOutlineScaled(g, s, x, y, 1, color, outline);
    }

    public static void textOutlineScaled(GraphicsContext g, String s, double x, double y, double k, int color, int outline) {
        for (int[] d : new int[][]{{-1, 0}, {1, 0}, {0, -1}, {0, 1}, {1, 1}, {-1, 1}}) textScaled(g, s, x + d[0] * k, y + d[1] * k, k, outline);
        textScaled(g, s, x, y, k, color);
    }

    public static void textCenter(GraphicsContext g, String s, double cx, double y, int color) {
        text(g, s, cx - width(s) / 2.0, y, color);
    }

    // Memecah teks menjadi baris sesuai lebar maksimum (mendukung \n)
    public static List<String> wrap(String s, int maxW) {
        List<String> out = new ArrayList<>();
        for (String para : s.split("\n", -1)) {
            StringBuilder line = new StringBuilder();
            for (String word : para.split(" ")) {
                String cand = line.length() == 0 ? word : line + " " + word;
                if (width(cand) > maxW && line.length() > 0) {
                    out.add(line.toString());
                    line = new StringBuilder(word);
                } else {
                    line = new StringBuilder(cand);
                }
            }
            out.add(line.toString());
        }
        return out;
    }

    // Teks rata kiri yang dibungkus; mengembalikan tinggi yang dipakai
    public static int paragraph(GraphicsContext g, String s, double x, double y, int maxW, int color) {
        List<String> lines = wrap(s, maxW);
        for (int i = 0; i < lines.size(); i++) text(g, lines.get(i), x, y + i * PixelFont.LINE, color);
        return lines.size() * PixelFont.LINE;
    }

    // gambar
    public static void image(GraphicsContext g, Px p, double x, double y) { image(g, p, x, y, 1); }

    public static void image(GraphicsContext g, Px p, double x, double y, double k) {
        g.drawImage(Assets.img(p), Math.round(x), Math.round(y), p.w * k, p.h * k);
    }

    public static void icon(GraphicsContext g, String id, double x, double y) {
        Image i = Assets.icon(id);
        g.drawImage(i, Math.round(x), Math.round(y));
    }

    public static void icon(GraphicsContext g, String id, double x, double y, double k) {
        Image i = Assets.icon(id);
        g.drawImage(i, Math.round(x), Math.round(y), i.getWidth() * k, i.getHeight() * k);
    }

    // bingkai
    // Kotak bersudut pixel (sudut dipotong 1 px)
    private static void rounded(GraphicsContext g, double x, double y, double w, double h, int c) {
        fill(g, x + 1, y, w - 2, h, c);
        fill(g, x, y + 1, w, h - 2, c);
    }

    public static void panel(GraphicsContext g, double x, double y, double w, double h, Style s) {
        x = Math.round(x);
        y = Math.round(y);
        w = Math.round(w);
        h = Math.round(h);
        switch (s) {
            case PAPER -> {
                fill(g, x + 2, y + h, w - 2, 2, 0x55000000);
                rounded(g, x, y, w, h, Pal.INK);
                rounded(g, x + 1, y + 1, w - 2, h - 2, Pal.UI_WOOD2);
                fill(g, x + 2, y + 1, w - 4, 1, Pal.UI_WOOD3);
                fill(g, x + 2, y + h - 2, w - 4, 1, Pal.UI_WOOD);
                rounded(g, x + 4, y + 4, w - 8, h - 8, Pal.UI_WOOD);
                fill(g, x + 5, y + 5, w - 10, h - 10, Pal.UI_PAPER);
                fill(g, x + 5, y + 5, w - 10, 1, Pal.UI_PAPER2);
                fill(g, x + 5, y + h - 6, w - 10, 1, Pal.CREAM);
                for (double[] n : new double[][]{{x + 2, y + 2}, {x + w - 4, y + 2}, {x + 2, y + h - 4}, {x + w - 4, y + h - 4}}) {
                    fill(g, n[0], n[1], 2, 2, Pal.GOLD2);
                    fill(g, n[0], n[1], 1, 1, Pal.GOLD4);
                }
            }
            case WOOD -> {
                fill(g, x + 1, y + h, w - 1, 1, 0x55000000);
                rounded(g, x, y, w, h, Pal.INK);
                rounded(g, x + 1, y + 1, w - 2, h - 2, Pal.UI_WOOD);
                fill(g, x + 2, y + 1, w - 4, 1, Pal.UI_WOOD2);
                fill(g, x + 2, y + 2, w - 4, h - 4, 0xFF5E3826);
                fill(g, x + 2, y + 2, w - 4, 1, 0xFF6E4430);
            }
            case DARK -> rounded(g, x, y, w, h, 0xC0201418);
            case TOOLTIP -> {
                rounded(g, x, y, w, h, Pal.INK);
                rounded(g, x + 1, y + 1, w - 2, h - 2, 0xFFFFF6E4);
            }
            case SLOT, SLOT_SEL -> {
                rounded(g, x, y, w, h, s == Style.SLOT_SEL ? Pal.GOLD2 : Pal.UI_WOOD3);
                fill(g, x + 1, y + 1, w - 2, h - 2, s == Style.SLOT_SEL ? 0xFFFFF0C8 : Pal.UI_PAPER2);
                fill(g, x + 1, y + 1, w - 2, 1, 0xFFC9A878);
                fill(g, x + 1, y + 1, 1, h - 2, 0xFFC9A878);
            }
            case BUTTON, BUTTON_HOVER, BUTTON_OFF -> {
                int face = s == Style.BUTTON_HOVER ? 0xFFF2B860 : s == Style.BUTTON_OFF ? 0xFFB8A48C : Pal.UI_ORANGE;
                int top = s == Style.BUTTON_OFF ? 0xFFCDBBA2 : 0xFFFFD890;
                int bottom = s == Style.BUTTON_OFF ? 0xFF8E7A66 : 0xFFB0642A;
                rounded(g, x, y, w, h, Pal.INK);
                fill(g, x + 1, y + 1, w - 2, h - 2, face);
                fill(g, x + 1, y + 1, w - 2, 1, top);
                fill(g, x + 1, y + h - 3, w - 2, 2, bottom);
            }
            case CHIP -> rounded(g, x, y, w, h, 0xFF5E3826);
        }
    }

    // Tombol dengan teks di tengah
    public static void button(GraphicsContext g, double x, double y, double w, double h, String label, boolean hover, boolean enabled) {
        panel(g, x, y, w, h, !enabled ? Style.BUTTON_OFF : hover ? Style.BUTTON_HOVER : Style.BUTTON);
        int c = enabled ? Pal.UI_DARK : 0xFF6A5A4A;
        text(g, label, Math.round(x + (w - width(label)) / 2.0), Math.round(y + (h - 9) / 2.0 - 1), c);
    }

    // Bar progres bergaya pixel
    public static void bar(GraphicsContext g, double x, double y, double w, double h, double ratio, int color) {
        ratio = Math.max(0, Math.min(1, ratio));
        rounded(g, x, y, w, h, Pal.INK);
        fill(g, x + 1, y + 1, w - 2, h - 2, 0xFF3A2A26);
        double fw = Math.round((w - 2) * ratio);
        if (fw > 0) {
            fill(g, x + 1, y + 1, fw, h - 2, color);
            fill(g, x + 1, y + 1, fw, 1, yaleville.assets.Px.lighter(color, 0.45));
            if (h > 4) fill(g, x + 1, y + h - 2, fw, 1, yaleville.assets.Px.darker(color, 0.25));
        }
    }

    public static void chip(GraphicsContext g, String label, double x, double y, int bg, int fg) {
        int w = width(label) + 6;
        rounded(g, x, y, w, 11, bg);
        text(g, label, x + 3, y + 1, fg);
    }

    public static int chipWidth(String label) { return width(label) + 6; }
}
