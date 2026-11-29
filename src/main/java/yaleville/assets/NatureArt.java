package yaleville.assets;

// Pohon, semak, bunga, batu, dan hiasan alam lain
public final class NatureArt {
    private NatureArt() {}

    // Bola daun berbayang: cahaya dari kiri atas, pita warna dengan dither di perbatasan
    static void blob(Px p, double cx, double cy, double r, int[] cols, int seed) {
        for (int y = (int) (cy - r - 1); y <= cy + r + 1; y++) {
            for (int x = (int) (cx - r - 1); x <= cx + r + 1; x++) {
                double dx = x + 0.5 - cx, dy = y + 0.5 - cy;
                double rr = r + (Px.noise(x / 2, y / 2, seed) - 0.5) * 1.6;
                if (dx * dx + dy * dy > rr * rr) continue;
                double l = (-dx * 0.6 - dy * 0.8) / r; // -1..1
                double n = Px.noise(x, y, seed + 1) * 0.35;
                double v = l + n - 0.15;
                int c;
                if (v > 0.55) c = cols[3];
                else if (v > 0.15) c = cols[2];
                else if (v > -0.35) c = cols[1];
                else c = cols[0];
                p.set(x, y, c);
            }
        }
    }

    public static Px tree(int season, int variant) {
        Px p = new Px(32, 42);
        int[] lv = Season.leaves(season);
        int bark = Pal.WOOD1, bark2 = Pal.WOOD0, bark3 = Pal.WOOD2;
        // batang
        p.rect(13, 26, 6, 14, bark);
        p.vline(13, 26, 39, bark2);
        p.vline(17, 27, 39, bark3);
        p.set(12, 39, bark2); p.set(19, 39, bark2); p.set(11, 40, bark2); p.set(20, 40, bark2);
        p.rect(12, 38, 8, 2, bark);
        p.set(15, 31, bark2); p.set(16, 34, bark2);
        if (season == Season.WINTER) {
            // ranting gundul bersalju
            int br = Pal.WOOD1;
            p.line(15, 27, 8, 14, br); p.line(16, 27, 24, 12, br); p.line(15, 22, 15, 6, br);
            p.line(11, 19, 5, 15, br); p.line(20, 18, 27, 16, br); p.line(15, 12, 11, 6, br); 
            p.line(16, 10, 21, 5, br);
            p.line(9, 15, 7, 9, br); p.line(23, 13, 25, 7, br);
            int sn = Pal.WHITE;
            p.set(8, 13, sn); p.set(24, 11, sn); p.set(15, 5, sn); p.set(11, 5, sn); p.set(21, 4, sn);
            p.set(7, 8, sn); p.set(25, 6, sn); p.set(5, 14, sn); p.set(27, 15, sn);
            p.selout(0.55);
            return p;
        }
        int[] cols = {lv[0], lv[1], lv[2], lv[3]};
        if (season == Season.SPRING) 
            cols = new int[]{lv[0], lv[1], lv[2], Px.rgb("#a6db7c")};
        int s = variant * 13;
        blob(p, 10, 19, 8.5, cols, s + 1);
        blob(p, 22, 19, 8.5, cols, s + 2);
        blob(p, 16, 12, 11, cols, s + 3);
        blob(p, 16, 22, 8, cols, s + 4);
        // daun bawah gelap (bayangan kanopi)
        for (int x = 4; x < 28; x++) for (int y = 24; y < 30; y++) if (p.get(x, y) != 0 && p.get(x, y + 1) == 0 && y > 22) p.set(x, y, lv[0]);
        if (season == Season.SPRING) {
            for (int i = 0; i < 26; i++) {
                int x = 5 + (int) (Px.noise(i, 3, s) * 22), y = 4 + (int) (Px.noise(i, 7, s) * 22);
                if (p.get(x, y) != 0 && p.get(x, y) != Pal.WOOD1) { p.set(x, y, lv[3]); 
                    if (i % 3 == 0) 
                        p.set(x + 1, y, Px.rgb("#fde0e8")); }
            }
        } else if (season == Season.SUMMER && variant % 2 == 1) {
            // buah merah
            int[][] fr = {{9, 16}, {21, 13}, {16, 21}, {24, 20}, {12, 9}};
            for (int[] f : fr) { p.set(f[0], f[1], Pal.RED2); 
                p.set(f[0], f[1] - 1, Pal.RED4); }
        } else if (season == Season.AUTUMN) {
            for (int i = 0; i < 10; i++) {
                int x = 5 + (int) (Px.noise(i, 9, s) * 22), y = 4 + (int) (Px.noise(i, 2, s) * 20);
                if (p.get(x, y) != 0) 
                    p.set(x, y, Px.rgb("#a8452a"));
            }
        }
        p.selout(0.5);
        return p;
    }

    public static Px pine(int season) {
        Px p = new Px(24, 40);
        int[] lv = season == Season.AUTUMN ? new int[]{Px.rgb("#1f4a34"), Px.rgb("#2e6640"), 
                Px.rgb("#3f8350"), Px.rgb("#5aa067")}
                : new int[]{Px.rgb("#1d4433"), Px.rgb("#2b5f42"), Px.rgb("#3b7c51"), 
                Px.rgb("#57a066")};
        p.rect(10, 31, 4, 8, Pal.WOOD1);
        p.vline(10, 31, 38, Pal.WOOD0);
        for (int tier = 0; tier < 4; tier++) {
            int top = 2 + tier * 7, half = 4 + tier * 2 + 1;
            for (int y = 0; y < 10; y++) {
                int hw = Math.min(half, 1 + y * half / 8);
                for (int x = -hw; x <= hw; x++) {
                    int c = x < -hw / 3 ? lv[2] : x > hw / 2 ? lv[0] : lv[1];
                    if (y == 0 && x == 0) c = lv[3];
                    if (x < 0 && (y + x) % 4 == 0) c = lv[3];
                    p.set(12 + x, top + y, c);
                }
            }
        }
        if (season == Season.WINTER) {
            for (int tier = 0; tier < 4; tier++) {
                int top = 2 + tier * 7;
                for (int x = -3 - tier * 2; x <= 3 + tier * 2; x++) 
                    if (p.solid(12 + x, top + 2)) 
                        p.set(12 + x, top + 2 + Math.abs(x) / 2, Pal.WHITE);
            }
            p.set(12, 2, Pal.WHITE);
        }
        p.selout(0.5);
        return p;
    }

    public static Px bush(int season, boolean flowers) {
        Px p = new Px(20, 15);
        int[] lv = Season.leaves(season);
        if (season == Season.WINTER) 
            lv = new int[]{Px.rgb("#4f6a5a"), Px.rgb("#6a8a74"), Pal.WHITE, Pal.WHITE};
        blob(p, 6, 9, 5.5, lv, 5);
        blob(p, 13, 9, 5.5, lv, 6);
        blob(p, 10, 6, 5.5, lv, 7);
        for (int x = 1; x < 19; x++) 
            if (p.solid(x, 13)) p.set(x, 13, lv[0]);
        if (flowers && season != Season.WINTER) {
            int f = season == Season.AUTUMN ? Px.rgb("#f0a040") : season == Season.SPRING ? Pal.PINK : Pal.RED3;
            int[][] pts = {{5, 6}, {10, 3}, {14, 6}, {8, 9}, {15, 10}, {4, 10}};
            for (int[] q : pts) { 
                p.set(q[0], q[1], f); p.set(q[0] + 1, q[1], Pal.WHITE); 
            }
        }
        p.selout(0.5);
        return p;
    }

    public static Px flowerBed(int season) {
        Px p = new Px(32, 14);
        p.rect(0, 6, 32, 8, Pal.WOOD1);
        p.rect(1, 7, 30, 6, Pal.DIRT0);
        p.hline(0, 31, 6, Pal.WOOD3);
        p.hline(0, 31, 13, Pal.WOOD0);
        int[] cs = season == Season.WINTER ? new int[]{Pal.WHITE, Px.rgb("#cfe0ff")}
                : season == Season.AUTUMN ? new int[]{Px.rgb("#e8833a"), Px.rgb("#c0463f")}
                : season == Season.SPRING ? new int[]{Pal.PINK, Px.rgb("#fff0a8")}
                : new int[]{Pal.GOLD3, Pal.RED3};
        for (int i = 0; i < 7; i++) {
            int x = 3 + i * 4, y = 4 + (i % 2) * 2;
            p.vline(x, y + 1, 8, Pal.GRN2);
            p.set(x - 1, 7, Pal.GRN3);
            int c = cs[i % 2];
            p.set(x, y - 1, c); p.set(x - 1, y, c); p.set(x + 1, y, c); p.set(x, y + 1, c); p.set(x, y, Pal.GOLD2);
        }
        p.selout(0.5);
        return p;
    }

    public static Px rock(int variant) {
        Px p = new Px(14, 10);
        int[] c = {Pal.STN1, Pal.STN2, Pal.STN3, Pal.STN4};
        p.ellipse(7, 6, 6, 4, c[1]);
        p.ellipse(6, 5, 4.5, 3, c[2]);
        p.set(4, 3, c[3]); p.set(5, 3, c[3]); p.set(4, 4, c[3]);
        p.hline(3, 11, 9, c[0]);
        if (variant == 1) { 
            p.set(9, 4, Pal.GRN3); p.set(10, 4, Pal.GRN4); p.set(10, 5, Pal.GRN3); 
        }
        p.selout(0.5);
        return p;
    }

    public static Px stump() {
        Px p = new Px(16, 12);
        p.rect(3, 4, 10, 7, Pal.WOOD2);
        p.ellipse(8, 4, 5, 2.2, Pal.WOOD4);
        p.ellipse(8, 4, 3, 1.2, Pal.WOOD3);
        p.set(8, 4, Pal.WOOD2);
        p.vline(4, 5, 10, Pal.WOOD1);
        p.set(2, 10, Pal.WOOD1); p.set(13, 10, Pal.WOOD1);
        p.selout(0.5);
        return p;
    }

    public static Px reeds(int season) {
        Px p = new Px(12, 16);
        int g = season == Season.AUTUMN ? Px.rgb("#b9a857") : season == Season.WINTER ? Px.rgb("#9aa6a0") : Pal.GRN2;
        for (int i = 0; i < 5; i++) {
            int x = 2 + i * 2, top = 3 + (i % 3) * 2;
            p.vline(x, top, 15, g);
            if (i % 2 == 0) { 
                p.vline(x, top - 2, top + 1, Pal.WOOD1); 
            }
        }
        p.selout(0.4);
        return p;
    }

    public static Px lilyPad() {
        Px p = new Px(10, 6);
        p.ellipse(5, 3, 4.5, 2.5, Pal.GRN3);
        p.set(5, 1, Pal.WAT2); p.set(5, 2, Pal.WAT2);
        p.set(3, 2, Pal.GRN4);
        p.set(7, 3, Pal.PINK); p.set(8, 3, Pal.PINK2);
        return p;
    }

    public static Px fallenLeaves() {
        Px p = new Px(16, 8);
        int[] c = {Px.rgb("#d0602c"), Px.rgb("#e89a3e"), Px.rgb("#a8452a")};
        for (int i = 0; i < 9; i++) 
            p.set((int) (Px.noise(i, 1, 4) * 15), (int) (Px.noise(i, 2, 4) * 7), c[i % 3]);
        return p;
    }
}
