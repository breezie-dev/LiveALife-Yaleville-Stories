package yaleville.assets;

// Dinding, jendela, dan furnitur interior (rumah, gym, perpustakaan, swalayan, rumah Bu Rahma)
public final class InteriorArt {
    private InteriorArt() {}

    // Menggambar dinding belakang setinggi {@code h} piksel di atas lantai
    public static void wall(Px p, int x0, int x1, int h, int paper, String pattern) {
        int dark = Px.darker(paper, 0.15), light = Px.lighter(paper, 0.18);
        for (int y = 0; y < h; y++) for (int x = x0; x < x1; x++) {
            int c = paper;
            switch (pattern) {
                case "stripe" -> c = (x / 4) % 2 == 0 ? paper : light;
                case "dots" -> c = ((x % 8 == 3 && y % 8 == 3) || (x % 8 == 7 && y % 8 == 7)) ? dark : paper;
                case "diamond" -> c = ((x + y) % 10 == 0 || (x - y + 1000) % 10 == 0) ? light : paper;
                case "brick" -> {
                    int row = y / 6, off = (row % 2) * 6;
                    c = ((x + off) % 12 == 0 || y % 6 == 0) ? dark : paper;
                }
                case "panel" -> c = (x % 32 == 0) ? dark : (x % 32 == 1 ? light : paper);
                default -> { }
            }
            p.set(x, y, c);
        }
        // lis atas, panel kayu bawah, plint
        p.rect(x0, 0, x1 - x0, 3, Pal.WOOD0);
        p.hline(x0, x1 - 1, 3, Pal.WOOD2);
        int wy = h - 15;
        p.rect(x0, wy, x1 - x0, 15, Pal.WOOD2);
        p.hline(x0, x1 - 1, wy, Pal.WOOD4);
        p.hline(x0, x1 - 1, wy + 1, Pal.WOOD3);
        for (int x = x0; x < x1; x += 16) { 
            p.vline(x, wy + 3, h - 4, Pal.WOOD1); 
            p.vline(x + 1, wy + 3, h - 4, Pal.WOOD3); 
        }
        p.rect(x0, h - 3, x1 - x0, 3, Pal.WOOD0);
        p.hline(x0, x1 - 1, h - 3, Pal.WOOD1);
    }

    public static Px wallWindow(boolean night) {
        Px p = new Px(28, 26);
        p.box(0, 0, 28, 24, Pal.WOOD3, Pal.WOOD0);
        p.rect(2, 2, 24, 20, night ? Px.rgb("#2b3a6a") : Px.rgb("#9fd3ee"));
        if (!night) {
            p.rect(2, 15, 24, 7, Px.rgb("#7cbf6a"));
            p.ellipse(8, 15, 6, 4, Pal.GRN3);
            p.ellipse(20, 16, 7, 4, Pal.GRN2);
            p.line(4, 12, 10, 3, Px.rgb("#e2f4fa"));
        } else {
            p.set(6, 5, Pal.WHITE); p.set(18, 8, Pal.WHITE); 
            p.set(22, 4, Pal.GOLD4);
            p.ellipse(20, 7, 2.5, 2.5, Pal.GOLD4);
        }
        p.vline(13, 2, 21, Pal.WOOD1); 
        p.vline(14, 2, 21, Pal.WOOD3);
        p.hline(2, 25, 11, Pal.WOOD1);
        // tirai
        p.rect(0, 0, 4, 22, Pal.RED3); 
        p.vline(1, 0, 21, Pal.RED2);
        p.rect(24, 0, 4, 22, Pal.RED3); 
        p.vline(26, 0, 21, Pal.RED2);
        p.rect(-1, 23, 30, 3, Pal.WOOD2);
        p.hline(0, 27, 23, Pal.WOOD4);
        return p;
    }


    /** Ikon selimut perca yang dikenali sebagai kain/karpet lipat, bukan ikon furnitur generik. */
    public static Px blanketIcon() {
        Px p = new Px(18, 16);
        p.box(1, 2, 16, 12, Px.rgb("#5f8db0"), Pal.INK2);
        int[] colors = {Pal.RED3, Pal.GOLD3, Pal.GRN4, Pal.PUR3, Pal.BLU3, Pal.PINK};
        for (int y = 4; y < 13; y += 4) for (int x = 3; x < 16; x += 4) {
            p.rect(x, y, 3, 3, colors[((x - 3) / 4 + (y - 4) / 4) % colors.length]);
        }
        p.hline(2, 15, 3, Pal.CREAM);
        p.hline(2, 15, 13, Pal.CREAM);
        p.vline(3, 4, 12, Pal.CREAM2);
        p.vline(15, 4, 12, Pal.CREAM2);
        return p;
    }

    public static Px bed(int blanket, boolean quilt, boolean comfy) {
        Px p = new Px(26, 38);
        p.rect(0, 0, 26, 8, Pal.WOOD1);
        p.rect(1, 1, 24, 6, Pal.WOOD3);
        p.hline(1, 24, 1, Pal.WOOD4);
        if (comfy) { p.set(3, 3, Pal.GOLD2); 
            p.set(22, 3, Pal.GOLD2); }
        p.rect(1, 7, 24, 29, Pal.WOOD2);
        p.rect(2, 8, 22, 27, Pal.CREAM);
        p.ellipse(13, 12, 8, 3.5, Pal.WHITE);
        p.hline(6, 20, 14, Pal.CREAM3);
        int b = blanket, b2 = Px.darker(blanket, 0.2), b3 = Px.lighter(blanket, 0.2);
        p.rect(2, 17, 22, 18, b);
        p.hline(2, 23, 17, b3);
        p.hline(2, 23, 18, Pal.WHITE);
        if (quilt) {
            int[] qc = {Pal.RED3, Pal.GOLD3, Pal.GRN4, Pal.PUR3, Pal.BLU3, Pal.PINK};
            for (int y = 19; y < 35; y++) 
                for (int x = 2; x < 24; x++) 
                    p.set(x, y, qc[((x - 2) / 5 + (y - 19) / 5) % qc.length]);
            for (int x = 2; x < 24; x += 5) 
                p.vline(x, 19, 34, Pal.CREAM);
        } else {
            for (int y = 21; y < 35; y += 4) 
                p.hline(3, 22, y, b2);
        }
        p.vline(23, 17, 34, Px.darker(blanket, 0.3));
        p.rect(0, 35, 26, 3, Pal.WOOD1);
        p.selout(0.5);
        return p;
    }

    public static Px wardrobe() {
        Px p = new Px(26, 42);
        p.box(0, 0, 26, 40, Pal.WOOD2, Pal.WOOD0);
        p.hline(1, 24, 1, Pal.WOOD4);
        p.rect(2, 4, 10, 30, Pal.WOOD3); 
        p.rect(14, 4, 10, 30, Pal.WOOD3);
        p.box(3, 6, 8, 12, Pal.WOOD3, Pal.WOOD2); 
        p.box(15, 6, 8, 12, Pal.WOOD3, Pal.WOOD2);
        p.box(3, 20, 8, 12, Pal.WOOD3, Pal.WOOD2); 
        p.box(15, 20, 8, 12, Pal.WOOD3, Pal.WOOD2);
        p.set(11, 19, Pal.GOLD2); 
        p.set(14, 19, Pal.GOLD2);
        p.rect(1, 35, 24, 5, Pal.WOOD1);
        p.rect(1, 40, 3, 2, Pal.WOOD0); 
        p.rect(22, 40, 3, 2, Pal.WOOD0);
        p.selout(0.5);
        return p;
    }

    // Rak buku; tall = rak besar perpustakaan
    public static Px bookshelf(boolean tall, int seed) {
        int w = tall ? 32 : 26, h = tall ? 46 : 34;
        Px p = new Px(w, h);
        p.box(0, 0, w, h, Pal.WOOD2, Pal.WOOD0);
        p.hline(1, w - 2, 1, Pal.WOOD4);
        int[] cols = {Pal.RED2, Pal.BLU2, Pal.GRN3, Pal.GOLD2, Pal.PUR2, Pal.CREAM2, Px.rgb("#d9734a"), Pal.WAT3};
        int shelfH = 10;
        for (int sy = 3; sy + shelfH < h - 2; sy += shelfH + 1) {
            p.rect(2, sy, w - 4, shelfH, Pal.WOOD0);
            int x = 3;
            int i = 0;
            while (x < w - 3) {
                int bw = 2 + (int) (Px.noise(x, sy, seed) * 2);
                int bh = 6 + (int) (Px.noise(x, sy + 1, seed) * 4);
                int c = cols[(int) (Px.noise(x, sy + 2, seed) * cols.length) % cols.length];
                if (Px.noise(x, sy, seed + 3) > 0.88 && x + 6 < w - 3) {
                    // buku miring
                    p.line(x, sy + shelfH - 1, x + 4, sy + shelfH - 7, c);
                    p.line(x + 1, sy + shelfH - 1, x + 5, sy + shelfH - 7, c);
                    x += 6;
                    continue;
                }
                p.rect(x, sy + shelfH - bh, bw, bh, c);
                p.set(x, sy + shelfH - bh, Px.lighter(c, 0.3));
                if (bh > 7) 
                    p.hline(x, x + bw - 1, sy + shelfH - bh + 2, Px.lighter(c, 0.35));
                x += bw + (i++ % 4 == 3 ? 1 : 0);
            }
            p.hline(1, w - 2, sy + shelfH, Pal.WOOD3);
        }
        p.selout(0.5);
        return p;
    }

    public static Px desk(boolean lamp, boolean papers) {
        Px p = new Px(34, 26);
        p.rect(0, 6, 34, 8, Pal.WOOD3);
        p.hline(0, 33, 6, Pal.WOOD4);
        p.rect(0, 14, 34, 3, Pal.WOOD1);
        p.rect(1, 17, 3, 9, Pal.WOOD1); 
        p.rect(30, 17, 3, 9, Pal.WOOD1);
        p.box(20, 15, 11, 9, Pal.WOOD2, Pal.WOOD0);
        p.set(25, 19, Pal.GOLD2);
        if (papers) {
            p.rect(5, 7, 9, 6, Pal.CREAM); 
            p.hline(6, 12, 9, Pal.STN2); 
            p.hline(6, 11, 11, Pal.STN2);
            p.rect(15, 8, 6, 4, Pal.RED2); 
            p.hline(15, 20, 8, Pal.RED3);
            p.line(13, 6, 17, 4, Pal.INK2);
        }
        if (lamp) {
            p.rect(26, 9, 4, 2, Px.rgb("#3a3540"));
            p.vline(28, 2, 9, Px.rgb("#3a3540"));
            p.rect(25, 0, 7, 3, Pal.GRN2);
            p.hline(25, 31, 3, Pal.GOLD3);
        }
        p.selout(0.5);
        return p;
    }

    public static Px chair() {
        Px p = new Px(14, 18);
        p.rect(2, 0, 10, 8, Pal.WOOD2);
        p.hline(2, 11, 0, Pal.WOOD4);
        p.vline(4, 1, 7, Pal.WOOD1); 
        p.vline(9, 1, 7, Pal.WOOD1);
        p.rect(1, 8, 12, 4, Pal.WOOD3);
        p.hline(1, 12, 8, Pal.WOOD4);
        p.rect(2, 12, 2, 6, Pal.WOOD1); 
        p.rect(10, 12, 2, 6, Pal.WOOD1);
        p.selout(0.5);
        return p;
    }

    public static Px rug(int w, int h, int c1, int c2, boolean round) {
        Px p = new Px(w, h);
        if (round) {
            p.ellipse(w / 2.0, h / 2.0, w / 2.0, h / 2.0, c2);
            p.ellipse(w / 2.0, h / 2.0, w / 2.0 - 2, h / 2.0 - 2, c1);
            p.ellipse(w / 2.0, h / 2.0, w / 2.0 - 6, h / 2.0 - 4, c2);
            p.ellipse(w / 2.0, h / 2.0, w / 2.0 - 8, h / 2.0 - 6, c1);
        } else {
            p.rect(0, 0, w, h, c2);
            p.rect(2, 2, w - 4, h - 4, c1);
            for (int x = 4; x < w - 4; x += 4) { 
                p.set(x, 4, c2); p.set(x, h - 5, c2); 
            }
            p.ellipse(w / 2.0, h / 2.0, Math.min(8, w / 4.0), Math.min(5, h / 4.0), c2);
            for (int x = 0; x < w; x += 2) { 
                p.set(x, -1 + 0, c2); 
            }
        }
        return p;
    }

    public static Px painting(int variant) {
        Px p = new Px(22, 18);
        p.box(0, 0, 22, 18, Pal.GOLD2, Pal.GOLD0);
        p.rect(2, 2, 18, 14, variant == 0 ? Px.rgb("#f6b26b") : Px.rgb("#9fd3ee"));
        if (variant == 0) {
            p.rect(2, 9, 18, 7, Px.rgb("#e98a5a"));
            p.ellipse(15, 8, 3, 3, Pal.GOLD4);
            p.rect(4, 10, 6, 6, Px.rgb("#7a4a52")); 
            p.rect(5, 8, 4, 2, Px.rgb("#5a3a42"));
            p.hline(2, 19, 13, Px.rgb("#5a3a42"));
        } else {
            p.rect(2, 11, 18, 5, Pal.GRN3);
            p.ellipse(7, 11, 5, 3, Pal.GRN2);
            p.rect(13, 7, 5, 6, Pal.CREAM); 
            p.rect(12, 5, 7, 2, Pal.RED2);
        }
        p.hline(1, 20, 1, Pal.GOLD3);
        return p;
    }

    public static Px plant(int season) {
        Px p = new Px(16, 24);
        p.rect(4, 15, 8, 8, Px.rgb("#c8714f"));
        p.hline(3, 12, 15, Px.rgb("#e08a62"));
        p.hline(4, 11, 22, Px.rgb("#8a4a33"));
        int g = Pal.GRN3, g2 = Pal.GRN2, g3 = Pal.GRN4;
        p.ellipse(8, 9, 6, 6, g);
        p.ellipse(5, 7, 3.5, 3, g3);
        p.ellipse(11, 11, 3.5, 3, g2);
        p.vline(8, 4, 15, g2);
        p.set(3, 12, g2); p.set(13, 6, g3);
        p.selout(0.5);
        return p;
    }

    public static Px standingLamp() {
        Px p = new Px(12, 32);
        p.rect(3, 29, 6, 3, Px.rgb("#3a3540"));
        p.vline(6, 9, 29, Px.rgb("#3a3540"));
        for (int y = 0; y < 10; y++) 
            p.hline(5 - y / 3, 6 + y / 3, y, y < 9 ? Pal.GOLD3 : Pal.GOLD1);
        p.hline(2, 9, 9, Pal.GOLD1);
        p.selout(0.4);
        return p;
    }

    public static Px aquarium(int frame) {
        Px p = new Px(28, 30);
        p.rect(2, 18, 24, 12, Pal.WOOD2);
        p.hline(2, 25, 18, Pal.WOOD4);
        p.box(0, 2, 28, 17, Pal.WAT3, Pal.STN1);
        p.rect(1, 3, 26, 3, Px.rgb("#cfeaf5"));
        p.rect(1, 14, 26, 4, Pal.DIRT3);
        p.vline(6, 9, 14, Pal.GRN3); 
        p.vline(7, 7, 14, Pal.GRN2); 
        p.vline(21, 10, 14, Pal.GRN3);
        int fx = frame == 0 ? 10 : 15;
        p.rect(fx, 9, 4, 2, Px.rgb("#f08a2a")); 
        p.set(fx + 4, 9, Px.rgb("#f0b04a")); 
        p.set(fx - 1, 10, Px.rgb("#f08a2a"));
        p.rect(30 - fx, 12, 3, 2, Pal.RED3);
        p.set(4, 6 + frame, Pal.WHITE);
        p.selout(0.5);
        return p;
    }

    public static Px gramophone() {
        Px p = new Px(20, 26);
        p.box(2, 14, 16, 12, Pal.WOOD2, Pal.WOOD0);
        p.hline(3, 16, 15, Pal.WOOD4);
        p.ellipse(10, 14, 6, 1.5, Pal.INK2);
        for (int i = 0; i < 10; i++) 
            p.hline(8 - i / 2, 10 + i, i + 1, Pal.GOLD2);
        p.line(8, 12, 9, 6, Pal.GOLD1);
        p.ellipse(15, 5, 4, 5, Pal.GOLD3);
        p.ellipse(15, 5, 2, 3, Pal.GOLD1);
        p.selout(0.5);
        return p;
    }

    public static Px trophyShelf() {
        Px p = new Px(36, 30);
        p.box(0, 0, 36, 30, Pal.WOOD2, Pal.WOOD0);
        p.rect(2, 2, 32, 12, Pal.WOOD1);
        p.rect(2, 16, 32, 12, Pal.WOOD1);
        p.hline(1, 34, 14, Pal.WOOD4);
        p.hline(1, 34, 28, Pal.WOOD4);
        p.selout(0.5);
        return p;
    }

    public static Px vase(int season) {
        Px p = new Px(14, 20);
        int[] fc = {Pal.PINK, Px.rgb("#f2c84b"), Px.rgb("#e8833a"), Pal.WHITE};
        p.ellipse(7, 15, 4, 4.5, Pal.BLU2);
        p.rect(5, 9, 4, 3, Pal.BLU2);
        p.set(5, 14, Pal.BLU3);
        for (int i = 0; i < 5; i++) {
            int x = 3 + i * 2, y = 2 + (i % 2) * 2;
            p.vline(x, y + 1, 9, Pal.GRN2);
            p.ellipse(x + 0.5, y, 1.6, 1.6, fc[season]);
        }
        p.selout(0.5);
        return p;
    }

    public static Px paperLantern() {
        Px p = new Px(12, 20);
        p.vline(6, 0, 3, Pal.INK2);
        p.ellipse(6, 10, 5, 6.5, Pal.RED3);
        for (int y = 5; y < 16; y += 3) 
            p.hline(2, 10, y, Pal.RED2);
        p.rect(4, 3, 4, 2, Pal.GOLD1); 
        p.rect(4, 16, 4, 2, Pal.GOLD1);
        p.set(6, 18, Pal.GOLD2); 
        p.set(6, 19, Pal.GOLD2);
        p.selout(0.4);
        return p;
    }

    public static Px harvestBasket() {
        Px p = new Px(20, 16);
        p.rect(2, 7, 16, 8, Pal.WOOD3);
        for (int x = 2; x < 18; x += 2) 
            p.vline(x, 7, 14, Pal.WOOD2);
        p.hline(2, 17, 7, Pal.WOOD4);
        p.ellipse(7, 6, 4, 3, Px.rgb("#e8833a")); 
        p.vline(7, 2, 3, Pal.GRN2);
        p.ellipse(13, 5, 2.5, 4, Pal.GOLD3); 
        p.vline(13, 0, 1, Pal.GRN3);
        p.ellipse(16, 7, 2, 2, Pal.RED2);
        p.selout(0.5);
        return p;
    }

    public static Px miniPine() {
        Px p = new Px(16, 24);
        p.rect(5, 18, 6, 5, Px.rgb("#c8714f"));
        for (int y = 2; y < 18; y++) { 
            int hw = 1 + (y - 2) * 5 / 15; 
            p.hline(8 - hw, 7 + hw, y, y % 4 == 0 ? Pal.GRN2 : Pal.GRN1); 
        }
        p.set(7, 1, Pal.GOLD3); 
        p.set(8, 1, Pal.GOLD3); 
        p.set(7, 0, Pal.GOLD4);
        int[][] lights = {{6, 6}, {9, 9}, {5, 12}, {10, 14}, {7, 15}};
        int[] lc = {Pal.RED3, Pal.GOLD3, Pal.BLU3};
        for (int i = 0; i < lights.length; i++) 
            p.set(lights[i][0], lights[i][1], lc[i % 3]);
        p.selout(0.5);
        return p;
    }

    public static Px jar() {
        Px p = new Px(10, 12);
        p.rect(1, 3, 8, 9, Px.rgb("#d6eef6"));
        p.rect(2, 1, 6, 2, Pal.RED2);
        p.rect(2, 5, 6, 6, Px.rgb("#e0a050"));
        p.set(3, 6, Px.rgb("#f6d08a")); 
        p.set(6, 8, Px.rgb("#f6d08a"));
        p.vline(2, 4, 10, Pal.WHITE);
        p.selout(0.5);
        return p;
    }

    public static Px oldPhoto() {
        Px p = new Px(18, 16);
        p.box(0, 0, 18, 16, Pal.WOOD3, Pal.WOOD0);
        p.rect(2, 2, 14, 12, Px.rgb("#c9b28a"));
        p.rect(2, 9, 14, 5, Px.rgb("#a08a64"));
        p.rect(4, 5, 4, 5, Px.rgb("#7a6448")); 
        p.rect(10, 4, 4, 6, Px.rgb("#7a6448"));
        p.set(5, 4, Px.rgb("#7a6448")); 
        p.set(11, 3, Px.rgb("#7a6448"));
        return p;
    }

    public static Px treadmill(int frame) {
        Px p = new Px(24, 36);
        int frame1 = Px.rgb("#3a3f4c"), frame2 = Px.rgb("#5a6070");
        p.rect(4, 0, 16, 10, frame1);
        p.rect(6, 2, 12, 5, Px.rgb("#2a8a6a"));
        p.set(8, 3, Pal.GRN6); 
        p.set(10, 4, Pal.GRN6); 
        p.set(13, 3, Pal.GRN6);
        p.rect(3, 6, 2, 14, frame2); 
        p.rect(19, 6, 2, 14, frame2);
        p.rect(2, 12, 20, 22, frame1);
        p.rect(4, 13, 16, 20, Px.rgb("#23262e"));
        for (int y = 13 + frame * 2; y < 33; y += 4) 
            p.hline(4, 19, y, Px.rgb("#363a46"));
        p.hline(2, 21, 33, frame2);
        p.selout(0.5);
        return p;
    }

    public static Px dumbbellRack() {
        Px p = new Px(34, 24);
        int f = Px.rgb("#3a3f4c");
        p.rect(1, 6, 32, 3, f); 
        p.rect(1, 14, 32, 3, f);
        p.rect(1, 6, 3, 18, f); 
        p.rect(30, 6, 3, 18, f);
        int[] c = {Pal.RED2, Pal.BLU2, Pal.GOLD2, Pal.STN2};
        for (int i = 0; i < 4; i++) {
            int x = 5 + i * 7;
            p.rect(x, 2, 2, 4, c[i]); 
            p.rect(x + 4, 2, 2, 4, c[i]); 
            p.hline(x + 2, x + 3, 3, Pal.STN3);
            p.rect(x, 10, 2, 4, c[3 - i]); 
            p.rect(x + 4, 10, 2, 4, c[3 - i]); 
            p.hline(x + 2, x + 3, 11, Pal.STN3);
        }
        p.selout(0.5);
        return p;
    }

    public static Px benchPress() {
        Px p = new Px(36, 30);
        int f = Px.rgb("#3a3f4c");
        p.rect(3, 4, 3, 16, f); 
        p.rect(30, 4, 3, 16, f);
        p.hline(0, 35, 6, Pal.STN3);
        p.rect(0, 3, 3, 7, Pal.INK2); 
        p.rect(33, 3, 3, 7, Pal.INK2);
        p.rect(12, 8, 12, 20, Px.rgb("#b8443c"));
        p.hline(12, 23, 8, Px.rgb("#d8645a"));
        p.rect(14, 26, 2, 4, f); 
        p.rect(20, 26, 2, 4, f);
        p.selout(0.5);
        return p;
    }

    public static Px punchingBag(int frame) {
        Px p = new Px(16, 38);
        p.vline(8, 0, 6, Px.rgb("#5a6070"));
        int dx = frame == 1 ? 1 : 0;
        p.rect(3 + dx, 6, 10, 28, Pal.RED2);
        p.ellipse(8 + dx, 6, 5, 2, Pal.RED3);
        p.ellipse(8 + dx, 34, 5, 2, Pal.RED1);
        p.vline(4 + dx, 7, 33, Pal.RED3);
        p.hline(3 + dx, 12 + dx, 12, Pal.INK2); 
        p.hline(3 + dx, 12 + dx, 28, Pal.INK2);
        p.selout(0.5);
        return p;
    }

    public static Px yogaMat(int color) {
        Px p = new Px(16, 34);
        p.rect(1, 0, 14, 34, color);
        p.vline(1, 0, 33, Px.lighter(color, 0.25));
        for (int y = 3; y < 34; y += 6) 
            p.hline(2, 13, y, Px.darker(color, 0.12));
        p.rect(1, 0, 14, 4, Px.darker(color, 0.2));
        return p;
    }

    public static Px mirror() {
        Px p = new Px(40, 30);
        p.box(0, 0, 40, 30, Px.rgb("#cfe6f0"), Pal.STN1);
        p.rect(2, 2, 36, 26, Px.rgb("#b4d4e2"));
        p.line(4, 26, 16, 4, Px.rgb("#e6f4fa"));
        p.line(8, 26, 20, 4, Px.rgb("#d6ecf4"));
        p.line(26, 26, 36, 8, Px.rgb("#d6ecf4"));
        return p;
    }

    public static Px waterCooler() {
        Px p = new Px(14, 30);
        p.ellipse(7, 6, 5, 6, Pal.WAT3);
        p.rect(3, 2, 8, 8, Pal.WAT3);
        p.rect(4, 3, 3, 6, Pal.WAT4);
        p.rect(2, 12, 10, 17, Pal.STN4);
        p.vline(11, 12, 28, Pal.STN2);
        p.set(5, 16, Pal.RED2); p.set(8, 16, Pal.BLU2);
        p.rect(4, 19, 6, 2, Pal.STN2);
        p.selout(0.5);
        return p;
    }

    public static Px poster(String kind) {
        Px p = new Px(16, 20);
        int bg = kind.equals("gym") ? Pal.GOLD3 : kind.equals("read") 
        ? Px.rgb("#cfe6c0") : Pal.PINK2;
        p.box(0, 0, 16, 20, bg, Pal.INK2);
        switch (kind) {
            case "gym" -> { p.hline(4, 11, 9, Pal.INK2); 
                p.rect(3, 7, 2, 5, Pal.INK2); 
                p.rect(11, 7, 2, 5, Pal.INK2); 
                p.hline(3, 12, 15, Pal.RED2); 
                p.hline(3, 9, 17, Pal.RED2); }
            case "read" -> { p.rect(3, 5, 5, 7, Pal.RED2); 
                p.rect(8, 5, 5, 7, Pal.BLU2); 
                p.vline(8, 5, 11, Pal.INK2); 
                p.hline(3, 12, 15, Pal.GRN2); }
            default -> { p.ellipse(8, 8, 4, 4, Pal.RED3); 
                p.hline(3, 12, 15, Pal.PUR2); }
        }
        return p;
    }

    public static Px readingTable(boolean lamp) {
        Px p = new Px(44, 26);
        p.rect(0, 6, 44, 10, Pal.WOOD2);
        p.hline(0, 43, 6, Pal.WOOD4);
        p.hline(0, 43, 7, Pal.WOOD3);
        p.rect(2, 16, 3, 10, Pal.WOOD1); 
        p.rect(39, 16, 3, 10, Pal.WOOD1);
        p.rect(6, 8, 10, 6, Pal.CREAM); 
        p.vline(11, 8, 13, Pal.CREAM3); 
        p.hline(7, 10, 10, Pal.STN2); 
        p.hline(12, 15, 10, Pal.STN2);
        p.rect(28, 9, 7, 5, Pal.GRN2); 
        p.rect(29, 8, 7, 5, Pal.RED2);
        if (lamp) {
            p.rect(20, 5, 4, 2, Pal.GOLD1);
            p.vline(22, 0, 5, Pal.GOLD1);
            p.ellipse(22, 1, 4, 2, Pal.GRN2);
        }
        p.selout(0.5);
        return p;
    }

    public static Px globe() {
        Px p = new Px(16, 26);
        p.rect(4, 22, 8, 3, Pal.WOOD1);
        p.vline(8, 16, 22, Pal.WOOD2);
        p.ellipse(8, 9, 6.5, 6.5, Pal.WAT2);
        p.ellipse(6, 7, 2.5, 2, Pal.GRN3); 
        p.ellipse(10, 11, 2.5, 2, Pal.GRN3); p.set(11, 6, Pal.GRN3);
        p.set(5, 5, Pal.WAT4);
        for (int a = 0; a < 18; a++) {
            double t = Math.PI * (0.15 + a / 20.0);
            p.set((int) Math.round(8 + Math.cos(t) * 8), 
            (int) Math.round(9 + Math.sin(t) * 8 - 1), Pal.GOLD1);
        }
        p.selout(0.5);
        return p;
    }

    public static Px telescope() {
        Px p = new Px(18, 28);
        p.line(9, 14, 3, 27, Pal.WOOD1); 
        p.line(9, 14, 15, 27, Pal.WOOD1); 
        p.line(9, 14, 9, 27, Pal.WOOD1);
        p.line(2, 12, 15, 3, Pal.GOLD1);
        p.line(2, 13, 15, 4, Pal.GOLD2);
        p.line(3, 13, 15, 5, Pal.GOLD1);
        p.rect(14, 2, 3, 4, Pal.GOLD3);
        p.selout(0.5);
        return p;
    }

    public static Px armchair(int c) {
        Px p = new Px(20, 22);
        p.rect(2, 0, 16, 10, Px.darker(c, 0.15));
        p.hline(2, 17, 0, Px.lighter(c, 0.2));
        p.rect(0, 8, 20, 10, c);
        p.rect(0, 6, 4, 12, Px.darker(c, 0.1)); 
        p.rect(16, 6, 4, 12, Px.darker(c, 0.1));
        p.rect(4, 9, 12, 6, Px.lighter(c, 0.12));
        p.rect(1, 18, 2, 4, Pal.WOOD1); 
        p.rect(17, 18, 2, 4, Pal.WOOD1);
        p.selout(0.5);
        return p;
    }

    public static Px counter(int w) {
        Px p = new Px(w, 26);
        p.rect(0, 4, w, 22, Pal.WOOD2);
        p.rect(0, 4, w, 4, Pal.WOOD4);
        p.hline(0, w - 1, 4, Pal.WOOD5);
        for (int x = 6; x < w - 4; x += 12) 
            p.box(x, 11, 9, 12, Pal.WOOD2, Pal.WOOD1);
        // mesin kasir
        p.rect(w - 16, 0, 12, 6, Pal.STN2);
        p.rect(w - 15, 1, 10, 3, Pal.GRN4);
        p.rect(w - 17, 5, 14, 2, Pal.STN1);
        p.selout(0.5);
        return p;
    }

    // Rak ramuan/toples
    public static Px potionShelf(boolean jars) {
        Px p = new Px(32, 44);
        p.box(0, 0, 32, 44, Pal.WOOD1, Pal.WOOD0);
        int[] pc = {Pal.BLU2, Pal.GOLD2, Pal.RED2, Pal.GRN3, Px.rgb("#e8833a"), Pal.PUR2, Pal.STN1, Pal.WHITE};
        for (int s = 0; s < 4; s++) {
            int y = 3 + s * 10;
            p.rect(2, y, 28, 8, Pal.WOOD0);
            p.hline(1, 30, y + 8, Pal.WOOD3);
            for (int i = 0; i < (jars ? 3 : 2); i++) {
                int x = jars ? 4 + i * 9 : 6 + i * 13;
                int c = pc[(s * 2 + i) % pc.length];
                if (jars) {
                    p.rect(x, y + 2, 6, 6, Px.rgb("#d6eef6")); 
                    p.rect(x + 1, y + 4, 4, 4, c); 
                    p.rect(x + 1, y + 1, 4, 1, Pal.WOOD3);
                } else {
                    p.ellipse(x + 3, y + 5, 3.2, 3, c); 
                    p.rect(x + 2, y + 1, 2, 2, Pal.CREAM3);
                    p.set(x + 2, y + 4, Px.lighter(c, 0.5));
                }
            }
        }
        p.selout(0.5);
        return p;
    }

    public static Px fridge() {
        Px p = new Px(22, 40);
        p.box(0, 0, 22, 40, Pal.STN4, Pal.STN1);
        p.rect(2, 3, 18, 30, Px.rgb("#bfe3ef"));
        int[] c = {Pal.RED2, Pal.GRN3, Pal.GOLD2, Pal.BLU2, Px.rgb("#e8833a")};
        for (int s = 0; s < 3; s++) {
            p.hline(2, 19, 12 + s * 10, Pal.STN2);
            for (int i = 0; i < 4; i++) { 
                p.rect(3 + i * 4, 5 + s * 10, 3, 7, c[(i + s) % c.length]); 
                p.set(4 + i * 4, 4 + s * 10, Pal.STN2); }
        }
        p.rect(2, 34, 18, 4, Pal.RED2);
        p.vline(19, 10, 20, Pal.STN2);
        p.selout(0.5);
        return p;
    }

    public static Px menuBoard() {
        Px p = new Px(28, 20);
        p.box(0, 0, 28, 20, Px.rgb("#2f3a34"), Pal.WOOD1);
        for (int y = 4; y < 17; y += 4) { 
            p.hline(3, 15, y, Pal.WHITE); 
            p.hline(19, 24, y, Pal.GOLD3); 
        }
        return p;
    }

    public static Px clothesRack() {
        Px p = new Px(34, 34);
        int iron = Px.rgb("#5a5462");
        p.hline(1, 32, 2, iron);
        p.vline(2, 2, 31, iron); p.vline(31, 2, 31, iron);
        p.hline(0, 4, 32, iron); p.hline(29, 33, 32, iron);
        int[] c = {Px.rgb("#4f78a8"), Px.rgb("#e6c272"), Px.rgb("#7a4a8e"), Px.rgb("#4f8f4a"), Pal.RED3};
        for (int i = 0; i < 5; i++) {
            int x = 4 + i * 5;
            p.set(x + 2, 3, iron);
            p.rect(x, 5, 5, 14, c[i]);
            p.vline(x, 5, 18, Px.lighter(c[i], 0.2));
            p.vline(x + 4, 5, 18, Px.darker(c[i], 0.2));
        }
        p.selout(0.5);
        return p;
    }

    public static Px catalogBoard() {
        Px p = new Px(26, 22);
        p.box(0, 0, 26, 22, Pal.CREAM2, Pal.WOOD1);
        p.rect(3, 3, 8, 7, Pal.RED3); p.rect(15, 3, 8, 7, Pal.GRN3);
        p.rect(3, 12, 8, 7, Pal.GOLD3); p.rect(15, 12, 8, 7, Pal.BLU3);
        p.set(7, 6, Pal.WHITE); p.set(19, 6, Pal.WHITE); p.set(7, 15, Pal.WHITE); 
        p.set(19, 15, Pal.WHITE);
        return p;
    }

    public static Px sewingTable() {
        Px p = new Px(32, 26);
        p.rect(0, 10, 32, 6, Pal.WOOD3);
        p.hline(0, 31, 10, Pal.WOOD4);
        p.rect(1, 16, 3, 10, Pal.WOOD1); p.rect(28, 16, 3, 10, Pal.WOOD1);
        p.line(4, 24, 27, 24, Px.rgb("#3a3540"));
        // mesin jahit
        p.rect(8, 6, 16, 5, Px.rgb("#2e2b33"));
        p.rect(8, 0, 4, 7, Px.rgb("#2e2b33"));
        p.rect(8, 0, 14, 3, Px.rgb("#2e2b33"));
        p.vline(21, 3, 7, Pal.STN3);
        p.hline(10, 20, 1, Pal.GOLD2);
        p.rect(24, 8, 6, 3, Pal.PINK);
        p.selout(0.5);
        return p;
    }

    public static Px familyPhoto() {
        Px p = new Px(22, 18);
        p.box(0, 0, 22, 18, Pal.GOLD2, Pal.GOLD0);
        p.rect(2, 2, 18, 14, Px.rgb("#e9dcc0"));
        p.rect(4, 8, 4, 8, Px.rgb("#6a5a8e")); p.ellipse(6, 6, 2, 2, Px.rgb("#d8b090"));
        p.rect(9, 9, 4, 7, Px.rgb("#5fb09c")); p.ellipse(11, 7, 2, 2, Px.rgb("#d8b090"));
        p.rect(14, 11, 3, 5, Px.rgb("#c8714f")); p.ellipse(15.5, 9.5, 1.5, 1.5, Px.rgb("#d8b090"));
        p.hline(1, 20, 1, Pal.GOLD3);
        return p;
    }

    public static Px rockingChair() {
        Px p = new Px(20, 24);
        p.rect(4, 0, 12, 12, Pal.WOOD2);
        for (int x = 5; x < 16; x += 3) 
            p.vline(x, 1, 11, Pal.WOOD1);
        p.hline(4, 15, 0, Pal.WOOD4);
        p.rect(2, 11, 16, 5, Pal.WOOD3);
        p.rect(4, 11, 12, 3, Pal.PINK);
        p.rect(3, 16, 2, 5, Pal.WOOD1); p.rect(15, 16, 2, 5, Pal.WOOD1);
        for (int x = 0; x < 20; x++) 
            p.set(x, 21 + (int) Math.round(Math.pow((x - 9.5) / 9.5, 2) * -2 + 2), Pal.WOOD1);
        p.selout(0.5);
        return p;
    }

    public static Px teaTable() {
        Px p = new Px(26, 22);
        p.ellipse(13, 10, 12, 5, Pal.WOOD3);
        p.ellipse(13, 9, 11, 4, Pal.WOOD4);
        p.rect(11, 14, 4, 8, Pal.WOOD1);
        p.hline(7, 18, 21, Pal.WOOD1);
        p.ellipse(10, 6, 4, 3, Pal.CREAM);
        p.rect(9, 2, 3, 2, Pal.CREAM2);
        p.line(14, 6, 16, 4, Pal.CREAM);
        p.rect(16, 6, 3, 3, Pal.CREAM); p.set(17, 7, Px.rgb("#a0603a"));
        p.selout(0.5);
        return p;
    }

    public static Px catBed() {
        Px p = new Px(20, 12);
        p.ellipse(10, 7, 9.5, 4.5, Pal.PUR2);
        p.ellipse(10, 6, 7, 3, Pal.PUR3);
        p.selout(0.5);
        return p;
    }

    public static Px cupboard() {
        Px p = new Px(28, 36);
        p.box(0, 0, 28, 36, Pal.WOOD3, Pal.WOOD0);
        p.rect(2, 2, 24, 14, Px.rgb("#cfe6f0"));
        p.vline(13, 2, 15, Pal.WOOD1);
        for (int i = 0; i < 4; i++) { 
            p.ellipse(5 + i * 6, 8, 2, 2, i % 2 == 0 ? Pal.CREAM : Pal.BLU3); 
            p.ellipse(5 + i * 6, 13, 2.5, 1.5, Pal.CREAM); 
        }
        p.hline(1, 26, 17, Pal.WOOD4);
        p.box(2, 19, 11, 15, Pal.WOOD3, Pal.WOOD1); 
        p.box(15, 19, 11, 15, Pal.WOOD3, Pal.WOOD1);
        p.set(11, 26, Pal.GOLD2); p.set(16, 26, Pal.GOLD2);
        p.selout(0.5);
        return p;
    }

    public static Px wallClock(int frame) {
        Px p = new Px(14, 14);
        p.ellipse(7, 7, 6.5, 6.5, Pal.WOOD1);
        p.ellipse(7, 7, 5.5, 5.5, Pal.CREAM);
        p.vline(7, 3, 7, Pal.INK);
        if (frame == 0) 
            p.hline(7, 10, 7, Pal.INK); 
        else p.line(7, 7, 9, 10, Pal.INK);
        return p;
    }

    public static Px fabricRolls() {
        Px p = new Px(22, 26);
        int[] c = {Pal.RED3, Pal.BLU2, Pal.GOLD3, Pal.GRN3, Pal.PUR3};
        for (int i = 0; i < 5; i++) {
            int x = 1 + i * 4;
            p.rect(x, 4 + (i % 2) * 3, 4, 20 - (i % 2) * 3, c[i]);
            p.vline(x, 4 + (i % 2) * 3, 23, Px.lighter(c[i], 0.25));
        }
        p.rect(0, 23, 22, 3, Pal.WOOD2);
        p.selout(0.5);
        return p;
    }

    public static Px doormat() {
        Px p = new Px(32, 10);
        p.rect(0, 0, 32, 10, Px.rgb("#8a5a36"));
        p.rect(2, 2, 28, 6, Px.rgb("#b07a4c"));
        for (int x = 3; x < 29; x += 3) 
            p.vline(x, 2, 7, Px.rgb("#a06a40"));
        return p;
    }

    public static Px fireplace(int frame) {
        Px p = new Px(36, 34);
        p.rect(0, 0, 36, 34, Pal.STN2);
        for (int y = 0; y < 34; y += 5) 
            for (int x = (y / 5 % 2) * 4; x < 36; x += 8) 
                p.hline(x, x + 6, y, Pal.STN3);
        p.rect(0, 0, 36, 4, Pal.WOOD1);
        p.hline(0, 35, 0, Pal.WOOD3);
        p.rect(8, 14, 20, 20, Pal.INK);
        p.ellipse(18, 14, 10, 4, Pal.INK);
        p.rect(10, 30, 16, 3, Pal.WOOD1);
        int f = frame % 2;
        p.ellipse(18, 27 - f, 6, 5 + f, Px.rgb("#e8833a"));
        p.ellipse(18, 28, 4, 3 + f, Pal.GOLD3);
        p.set(15 + f, 20, Px.rgb("#e8833a"));
        return p;
    }
}
