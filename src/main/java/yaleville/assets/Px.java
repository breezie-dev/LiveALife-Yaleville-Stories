package yaleville.assets;

import java.util.Map;

/*
 * Kanvas piksel sederhana (ARGB int[]) untuk membuat seluruh aset pixel art lewat kode.
 * Tidak bergantung pada JavaFX sehingga bisa dipakai di thread latar dan di alat pratinjau
 */
public final class Px {
    public final int w, h;
    public final int[] p;

    public Px(int w, int h) {
        this.w = w;
        this.h = h;
        this.p = new int[w * h];
    }

    public static int rgb(String hex) {
        String s = hex.startsWith("#") ? hex.substring(1) : hex;
        if (s.length() == 6) 
            return 0xFF000000 | Integer.parseInt(s, 16);
        return (int) Long.parseLong(s, 16);
    }

    public static int argb(int a, int rgb) { 
        return (a << 24) | (rgb & 0xFFFFFF); 
    }

    // Mencampur dua warna (t = 0 -> a, t = 1 -> b), alfa diambil dari a
    public static int mix(int a, int b, double t) {
        int ar = (a >> 16) & 255, ag = (a >> 8) & 255, ab = a & 255;
        int br = (b >> 16) & 255, bg = (b >> 8) & 255, bb = b & 255;
        int r = (int) Math.round(ar + (br - ar) * t), g = (int) Math.round(ag + (bg - ag) * t),
                bl = (int) Math.round(ab + (bb - ab) * t);
        return (a & 0xFF000000) | (r << 16) | (g << 8) | bl;
    }

    public static int darker(int c, double k) { 
        return mix(c, 0xFF1A1020, k); 
    }
    public static int lighter(int c, double k) { 
        return mix(c, 0xFFFFF8E8, k); 
    }

    public boolean in(int x, int y) { 
        return x >= 0 && y >= 0 && x < w && y < h; 
    }

    public int get(int x, int y) { 
        return in(x, y) ? p[y * w + x] : 0; 
    }

    public boolean solid(int x, int y) { 
        return in(x, y) && (p[y * w + x] >>> 24) > 0; 
    }

    public Px set(int x, int y, int c) {
        if (in(x, y)) p[y * w + x] = c;
        return this;
    }

    // Menimpa hanya piksel yang sudah berisi
    public void setIfSolid(int x, int y, int c) { 
        if (solid(x, y)) 
            p[y * w + x] = c; 
    }

    public Px rect(int x, int y, int rw, int rh, int c) {
        for (int j = y; j < y + rh; j++) 
            for (int i = x; i < x + rw; i++) 
                set(i, j, c);
        return this;
    }

    // Persegi berisi dengan garis tepi
    public Px box(int x, int y, int rw, int rh, int fill, int edge) {
        rect(x, y, rw, rh, edge);
        rect(x + 1, y + 1, rw - 2, rh - 2, fill);
        return this;
    }

    public Px hline(int x0, int x1, int y, int c) {
        for (int i = Math.min(x0, x1); 
        i <= Math.max(x0, x1); i++) set(i, y, c);
        return this;
    }

    public Px vline(int x, int y0, int y1, int c) {
        for (int j = Math.min(y0, y1); 
        j <= Math.max(y0, y1); j++) set(x, j, c);
        return this;
    }

    public Px line(int x0, int y0, int x1, int y1, int c) {
        int dx = Math.abs(x1 - x0), dy = -Math.abs(y1 - y0);
        int sx = x0 < x1 ? 1 : -1, sy = y0 < y1 ? 1 : -1, err = dx + dy;
        while (true) {
            set(x0, y0, c);
            if (x0 == x1 && y0 == y1) break;
            int e2 = 2 * err;
            if (e2 >= dy) { err += dy; x0 += sx; }
            if (e2 <= dx) { err += dx; y0 += sy; }
        }
        return this;
    }

    // Elips terisi dengan tepi piksel bersih
    public Px ellipse(double cx, double cy, double rx, double ry, int c) {
        for (int y = (int) Math.floor(cy - ry); y <= (int) Math.ceil(cy + ry); y++) {
            for (int x = (int) Math.floor(cx - rx); x <= (int) Math.ceil(cx + rx); x++) {
                double dx = (x + 0.5 - cx) / rx, dy = (y + 0.5 - cy) / ry;
                if (dx * dx + dy * dy <= 1.0) set(x, y, c);
            }
        }
        return this;
    }

    // Pola dither 50% (papan catur)
    public Px dither(int x, int y, int rw, int rh, int c, int phase) {
        for (int j = y; j < y + rh; j++) 
            for (int i = x; i < x + rw; i++) 
                if (((i + j + phase) & 1) == 0) 
                    set(i, j, c);
        return this;
    }

    // Menempel gambar ASCII; karakter yang tidak ada di palet dianggap transparan
    public Px stamp(String[] rows, Map<Character, Integer> pal, int x, int y, boolean flip) {
        for (int j = 0; j < rows.length; j++) {
            String r = rows[j];
            for (int i = 0; i < r.length(); i++) {
                Integer c = pal.get(r.charAt(i));
                if (c == null) continue;
                int xx = flip ? x + r.length() - 1 - i : x + i;
                if (c == 0) set(xx, y + j, 0);
                else set(xx, y + j, c);
            }
        }
        return this;
    }

    public Px stamp(String[] rows, Map<Character, Integer> pal, int x, int y) { 
        return stamp(rows, pal, x, y, false); 
    }

    // Menempel kanvas lain (alfa 0 dilewati)
    public Px draw(Px o, int x, int y) {
        for (int j = 0; j < o.h; j++) 
            for (int i = 0; i < o.w; i++) {
                int c = o.p[j * o.w + i];
            if ((c >>> 24) == 0) continue;
            if ((c >>> 24) < 255) 
                set(x + i, y + j, blend(get(x + i, y + j), c));
            else set(x + i, y + j, c);
        }
        return this;
    }

    public static int blend(int dst, int src) {
        int a = src >>> 24;
        if (a == 255 || (dst >>> 24) == 0) return src;
        int out = mix(dst | 0xFF000000, src | 0xFF000000, a / 255.0);
        return (dst & 0xFF000000) | (out & 0xFFFFFF);
    }

    // Garis tepi otomatis: piksel kosong yang bersebelahan dengan piksel berisi diberi warna tepi
    public Px outline(int c) {
        int[] src = p.clone();
        for (int y = 0; y < h; y++) for (int x = 0; x < w; x++) {
            if ((src[y * w + x] >>> 24) != 0) continue;
            boolean edge = (x > 0 && (src[y * w + x - 1] >>> 24) > 200) || (x < w - 1 && (src[y * w + x + 1] >>> 24) > 200)
                    || (y > 0 && (src[(y - 1) * w + x] >>> 24) > 200) || (y < h - 1 && (src[(y + 1) * w + x] >>> 24) > 200);
            if (edge) p[y * w + x] = c;
        }
        return this;
    }

    // Garis tepi berwarna: tiap piksel tepi diberi versi gelap dari warna tetangganya (gaya "selout")
    public Px selout(double k) {
        int[] src = p.clone();
        for (int y = 0; y < h; y++) 
            for (int x = 0; x < w; x++) {
                if ((src[y * w + x] >>> 24) != 0) continue;
            int n = 0;
            int[][] d = {{0, -1}, {-1, 0}, {1, 0}, {0, 1}};
            for (int[] o : d) {
                int xx = x + o[0], yy = y + o[1];
                if (xx < 0 || yy < 0 || xx >= w || yy >= h) continue;
                int c = src[yy * w + xx];
                if ((c >>> 24) > 200) { n = c; break; }
            }
            if (n != 0) p[y * w + x] = darker(n | 0xFF000000, k);
        }
        return this;
    }

    // Mengganti satu warna dengan warna lain
    public Px recolor(int from, int to) {
        for (int i = 0; i < p.length; i++) if (p[i] == from) p[i] = to;
        return this;
    }

    public Px copy() {
        Px o = new Px(w, h);
        System.arraycopy(p, 0, o.p, 0, p.length);
        return o;
    }

    public Px flipX() {
        Px o = new Px(w, h);
        for (int y = 0; y < h; y++) for (int x = 0; x < w; x++) o.p[y * w + (w - 1 - x)] = p[y * w + x];
        return o;
    }

    public Px crop(int x, int y, int cw, int ch) {
        Px o = new Px(cw, ch);
        for (int j = 0; j < ch; j++) for (int i = 0; i < cw; i++) o.p[j * cw + i] = get(x + i, y + j);
        return o;
    }

    // Menggeser isi kanvas
    public Px shift(int dx, int dy) {
        Px o = new Px(w, h);
        for (int y = 0; y < h; y++) 
            for (int x = 0; x < w; x++) {
                int c = p[y * w + x];
                if ((c >>> 24) != 0) o.set(x + dx, y + dy, c);
        }
        return o;
    }

    // Memperbesar 2x dengan algoritma Scale2x (EPX) agar tepi tetap rapi bergaya pixel art
    public Px scale2x() {
        Px o = new Px(w * 2, h * 2);
        for (int y = 0; y < h; y++) 
            for (int x = 0; x < w; x++) {
                int pp = get(x, y);
                int a = y > 0 ? get(x, y - 1) : pp, b = x < w - 1 ? get(x + 1, y) : pp;
                int c = x > 0 ? get(x - 1, y) : pp, d = y < h - 1 ? get(x, y + 1) : pp;
                int e0 = pp, e1 = pp, e2 = pp, e3 = pp;
                if (c == a && c != d && a != b) e0 = a;
                if (a == b && a != c && b != d) e1 = b;
                if (d == c && d != b && c != a) e2 = c;
                if (b == d && b != a && d != c) e3 = d;
                o.set(2 * x, 2 * y, e0);
                o.set(2 * x + 1, 2 * y, e1);
                o.set(2 * x, 2 * y + 1, e2);
                o.set(2 * x + 1, 2 * y + 1, e3);
        }
        return o;
    }

    // Memperbesar dengan tetangga terdekat
    public Px scale(int k) {
        Px o = new Px(w * k, h * k);
        for (int y = 0; y < o.h; y++) 
            for (int x = 0; x < o.w; x++) o.p[y * o.w + x] = p[(y / k) * w + x / k];
        return o;
    }

    // Derau deterministik 0..1 untuk tekstur
    public static double noise(int x, int y, int seed) {
        long n = x * 374761393L + y * 668265263L + seed * 2147483647L;
        n = (n ^ (n >>> 13)) * 1274126177L;
        n = n ^ (n >>> 16);
        return (n & 0xFFFF) / 65535.0;
    }

    // Derau halus (interpolasi bilinear) dengan skala sel {@code cell} piksel
    public static double smooth(int x, int y, int cell, int seed) {
        int x0 = Math.floorDiv(x, cell), y0 = Math.floorDiv(y, cell);
        double fx = (x - x0 * cell) / (double) cell, fy = (y - y0 * cell) / (double) cell;
        fx = fx * fx * (3 - 2 * fx);
        fy = fy * fy * (3 - 2 * fy);
        double a = noise(x0, y0, seed), b = noise(x0 + 1, y0, seed), c = noise(x0, y0 + 1, seed), d = noise(x0 + 1, y0 + 1, seed);
        return (a + (b - a) * fx) * (1 - fy) + (c + (d - c) * fx) * fy;
    }
}
