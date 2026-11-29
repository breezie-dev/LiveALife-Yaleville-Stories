package yaleville.assets;

// Bangunan desa dan properti luar ruang Yaleville
public final class TownArt {
    private TownArt() {}

    // Spesifikasi bangunan sederhana
    public record Spec(int w, int h, int roofH, int wall, int roof, int trim, int[] windows, int doorX, String sign,
                       boolean stoneBase, boolean chimney, boolean awning) {}

    public static Spec spec(String kind) {
        switch (kind) {
            case "gym": return new Spec(128, 80, 34, Px.rgb("#e9d9bd"), Px.rgb("#b84a3c"), Pal.WOOD1,
                    new int[]{12, 92}, 56, "gym", true, false, false);
            case "library": return new Spec(128, 80, 34, Px.rgb("#d8cbb2"), Px.rgb("#4f6f9a"), Pal.WOOD1,
                    new int[]{10, 30, 82, 102}, 56, "book", true, false, false);
            case "home": return new Spec(112, 80, 36, Px.rgb("#f2e1c0"), Px.rgb("#c77a3c"), Pal.WOOD1,
                    new int[]{14, 78}, 48, "heart", false, true, false);
            case "shop": return new Spec(112, 80, 30, Px.rgb("#f4e6c8"), Px.rgb("#5f8f4a"), Pal.WOOD1,
                    new int[]{10, 80}, 48, "bowl", false, false, true);
            case "rahma": return new Spec(112, 80, 36, Px.rgb("#e3d4e8"), Px.rgb("#7a5a8e"), Pal.WOOD1,
                    new int[]{14, 78}, 48, "needle", true, true, false);
            default: return new Spec(112, 80, 34, Px.rgb("#efe0c4"), Px.rgb("#a8573c"), Pal.WOOD1,
                    new int[]{14, 78}, 48, null, false, false, false);
        }
    }

    public static Px building(String kind, int season) {
        Spec s = spec(kind);
        Px p = new Px(s.w(), s.h() + 8);
        int wallTop = s.roofH() - 4, wallBot = s.h() - 1;
        // dinding
        int wall = s.wall(), wallSh = Px.darker(wall, 0.12), wallHi = Px.lighter(wall, 0.25);
        p.rect(4, wallTop, s.w() - 8, wallBot - wallTop + 1, wall);
        for (int x = 4; x < s.w() - 4; x++) {
            p.set(x, wallTop + 4 + (int) (Px.noise(x, 1, kind.length()) * 3), Px.noise(x, 2, 3) > 0.7 ? wallSh : wall);
            if (Px.noise(x, 5, kind.length()) > 0.93) p.set(x, wallTop + 14, wallSh);
        }
        // rangka kayu
        int beam = s.trim(), beamHi = Pal.WOOD2;
        p.hline(4, s.w() - 5, wallTop + 2, beam);
        p.hline(4, s.w() - 5, wallTop + 3, beamHi);
        for (int x = 4; x < s.w() - 4; x += 28) { p.vline(x, wallTop + 2, wallBot, beam); p.vline(x + 1, wallTop + 2, wallBot, beamHi); }
        p.vline(s.w() - 5, wallTop + 2, wallBot, beam);
        // fondasi batu
        if (s.stoneBase()) {
            for (int y = wallBot - 9; y <= wallBot; y++) for (int x = 4; x < s.w() - 4; x++) {
                int row = (y - (wallBot - 9)) / 5, off = (row % 2) * 5;
                boolean mortar = (x + off) % 10 == 0 || (y - (wallBot - 9)) % 5 == 0;
                p.set(x, y, mortar ? Pal.STN1 : Px.noise((x + off) / 10, row, 3) > 0.5 ? Pal.STN3 : Pal.STN2);
            }
        } else {
            p.rect(4, wallBot - 3, s.w() - 8, 4, Pal.WOOD2);
            p.hline(4, s.w() - 5, wallBot - 3, Pal.WOOD3);
        }
        // jendela
        for (int wx : s.windows()) window(p, wx + 4, wallTop + 12, kind.equals("library"));
        // pintu
        door(p, s.doorX() + 2, wallBot - 21, kind);
        // atap
        int roof = s.roof(), roofSh = Px.darker(roof, 0.25), roofHi = Px.lighter(roof, 0.22), roofDk = Px.darker(roof, 0.45);
        for (int y = 0; y < s.roofH(); y++) {
            int inset = Math.max(0, 10 - y);
            for (int x = inset; x < s.w() - inset; x++) {
                int row = y / 5, off = (row % 2) * 4;
                int c = roof;
                if (y % 5 == 4) c = roofSh;
                else if ((x + off) % 8 == 0) c = roofSh;
                else if (y % 5 == 0) c = roofHi;
                if (season == Season.WINTER && y < s.roofH() - 6 && Px.noise(x / 3, y / 2, 8) > 0.25) 
                    c = y % 5 == 4 ? Px.rgb("#c9d6e2") : Pal.WHITE;
                p.set(x, y, c);
            }
        }
        p.hline(0, s.w() - 1, s.roofH() - 1, roofDk);
        p.hline(0, s.w() - 1, s.roofH(), Px.darker(wall, 0.45));
        p.hline(1, s.w() - 2, s.roofH() + 1, Px.darker(wall, 0.25));
        p.hline(10, s.w() - 11, 0, Px.lighter(roof, 0.4));
        if (s.chimney()) {
            int cx = s.w() - 30;
            p.rect(cx, 2, 10, 12, Pal.STN2);
            p.rect(cx - 1, 1, 12, 3, Pal.STN3);
            p.vline(cx + 9, 4, 13, Pal.STN1);
        }
        // papan nama
        if (s.sign() != null) sign(p, s.doorX() - 18 + 2, wallTop + 6, s.sign());
        if (s.awning()) awning(p, 6, wallTop + 4, s.w() - 12);
        // undakan
        p.rect(s.doorX() - 1, wallBot + 1, 18, 3, Pal.STN3);
        p.hline(s.doorX() - 1, s.doorX() + 16, wallBot + 3, Pal.STN1);
        p.selout(0.55);
        return p;
    }

    private static void window(Px p, int x, int y, boolean tall) {
        int h = tall ? 18 : 14, w = 14;
        p.box(x, y, w, h, Pal.WAT3, Pal.WOOD0);
        p.rect(x + 1, y + 1, w - 2, h - 2, Px.rgb("#8fc3df"));
        p.line(x + 2, y + h - 4, x + 6, y + 2, Px.rgb("#d6eef6"));
        p.line(x + 3, y + h - 3, x + 8, y + 2, Px.rgb("#b5dcec"));
        p.vline(x + w / 2, y + 1, y + h - 2, Pal.WOOD1);
        p.hline(x + 1, x + w - 2, y + h / 2, Pal.WOOD1);
        if (tall) { p.set(x + 1, y + 1, Pal.WOOD0); p.set(x + w - 2, y + 1, Pal.WOOD0); }
        // kotak bunga
        p.rect(x - 1, y + h, w + 2, 3, Pal.WOOD2);
        p.hline(x - 1, x + w, y + h, Pal.WOOD3);
        for (int i = 0; i < 5; i++) { 
            p.set(x + 1 + i * 3, y + h - 1, i % 2 == 0 ? Pal.RED3 : Pal.GOLD3); 
            p.set(x + 2 + i * 3, y + h - 1, Pal.GRN3); 
        }
    }

    private static void door(Px p, int x, int y, String kind) {
        int d = kind.equals("library") ? Pal.WOOD1 : Pal.WOOD2, dh = Pal.WOOD3;
        p.rect(x - 1, y - 2, 16, 24, Pal.WOOD0);
        p.rect(x, y, 14, 22, d);
        p.ellipse(x + 7, y + 1, 7, 3, d);
        for (int i = 2; i < 14; i += 4) 
            p.vline(x + i, y + 1, y + 21, Px.darker(d, 0.15));
        p.vline(x + 1, y + 1, y + 21, dh);
        p.set(x + 11, y + 12, Pal.GOLD2);
        p.set(x + 11, y + 13, Pal.GOLD1);
        // lampu kecil di atas pintu
        p.rect(x + 6, y - 6, 3, 3, Pal.GOLD3);
        p.set(x + 7, y - 7, Pal.INK2);
    }

    private static void sign(Px p, int x, int y, String icon) {
        p.box(x, y, 14, 12, Pal.WOOD4, Pal.WOOD0);
        p.hline(x + 1, x + 12, y + 1, Pal.WOOD5);
        int ic = Pal.INK2;
        switch (icon) {
            case "gym" -> { p.hline(x + 3, x + 10, y + 6, ic); p.rect(x + 2, y + 4, 2, 5, ic); p.rect(x + 10, y + 4, 2, 5, ic); }
            case "book" -> { p.rect(x + 3, y + 3, 4, 6, Pal.RED2); p.rect(x + 7, y + 3, 4, 6, Pal.BLU2); p.vline(x + 7, y + 3, y + 8, ic); }
            case "bowl" -> { p.ellipse(x + 7, y + 6, 4.5, 3, Pal.CREAM); p.hline(x + 3, x + 11, y + 6, Pal.RED3); p.set(x + 6, y + 3, Pal.STN3); p.set(x + 8, y + 2, Pal.STN3); }
            case "heart" -> { p.set(x + 5, y + 4, Pal.RED2); p.set(x + 8, y + 4, Pal.RED2); p.hline(x + 4, x + 9, y + 5, Pal.RED2); p.hline(x + 5, x + 8, y + 6, Pal.RED2); p.hline(x + 6, x + 7, y + 7, Pal.RED2); }
            case "needle" -> { p.ellipse(x + 7, y + 6, 3.5, 3.5, Pal.PUR2); p.line(x + 4, y + 9, x + 10, y + 3, Pal.STN4); }
            default -> { }
        }
    }

    private static void awning(Px p, int x, int y, int w) {
        for (int i = 0; i < w; i++) {
            int c = ((i / 8) % 2 == 0) ? Pal.RED2 : Pal.CREAM;
            for (int j = 0; j < 8; j++) 
                p.set(x + i, y + j, j < 1 ? Px.darker(c, 0.2) : c);
            if (i % 8 == 3 || i % 8 == 4) 
                p.set(x + i, y + 8, c);
        }
        p.hline(x, x + w - 1, y, Pal.WOOD0);
    }

    // Balai desa dengan menara jam dan pintu ganda di sisi depan
    public static Px townHall(int season) {
        Px p = new Px(160, 104);
        Px base = new Px(160, 104);
        int wall = Px.rgb("#ecdcc0"), roof = Px.rgb("#9a4a3a");
        int wallTop = 54;
        base.rect(4, wallTop, 152, 46, wall);
        for (int y = wallTop + 34; y < 100; y++) for (int x = 4; x < 156; x++) {
            int row = (y - wallTop - 34) / 4, off = (row % 2) * 6;
            boolean m = (x + off) % 12 == 0 || (y - wallTop - 34) % 4 == 0;
            base.set(x, y, m ? Pal.STN1 : Pal.STN3);
        }
        // pilar
        for (int x = 14; x < 150; x += 30) { 
            base.rect(x, wallTop + 4, 6, 30, Pal.CREAM); 
            base.vline(x + 5, wallTop + 4, wallTop + 33, Pal.CREAM3); 
        }
        for (int x : new int[]{24, 116}) 
            window(base, x, wallTop + 10, true);
        // pintu ganda
        base.rect(66, wallTop + 12, 28, 34, Pal.WOOD0);
        base.rect(68, wallTop + 14, 11, 32, Pal.WOOD2);
        base.rect(81, wallTop + 14, 11, 32, Pal.WOOD2);
        base.ellipse(80, wallTop + 14, 13, 4, Pal.WOOD2);
        base.set(77, wallTop + 30, Pal.GOLD2); base.set(83, wallTop + 30, Pal.GOLD2);
        // atap utama
        for (int y = 30; y < wallTop; y++) {
            int inset = Math.max(0, (wallTop - y) / 3 - 2);
            for (int x = inset; x < 160 - inset; x++) {
                int c = (y % 4 == 3) ? Px.darker(roof, 0.25) : ((x + (y / 4 % 2) * 3) % 6 == 0 ? Px.darker(roof, 0.2) : roof);
                if (season == Season.WINTER && y < wallTop - 6 && Px.noise(x / 3, y / 2, 4) > 0.3) 
                    c = Pal.WHITE;
                base.set(x, y, c);
            }
        }
        base.hline(0, 159, wallTop - 1, Px.darker(roof, 0.45));
        base.hline(2, 157, wallTop, Px.darker(wall, 0.4));
        // menara jam
        int tx = 62, tw = 36;
        base.rect(tx, 8, tw, 40, Px.rgb("#e3d1b0"));
        base.vline(tx, 8, 47, Px.darker(wall, 0.2));
        base.vline(tx + tw - 1, 8, 47, Px.darker(wall, 0.2));
        base.ellipse(80, 26, 11, 11, Pal.WOOD0);
        base.ellipse(80, 26, 10, 10, Pal.CREAM);
        for (int i = 0; i < 12; i++) {
            double a = i * Math.PI / 6;
            base.set((int) Math.round(80 + Math.cos(a) * 8), (int) Math.round(26 + Math.sin(a) * 8), Pal.INK2);
        }
        base.line(80, 26, 80, 19, Pal.INK);
        base.line(80, 26, 85, 26, Pal.INK);
        for (int y = 0; y < 10; y++) {
            int hw = 2 + y * 2;
            for (int x = -hw; x <= hw; x++) 
                base.set(80 + x, y, (x + y) % 5 == 0 ? Px.darker(roof, 0.2) : roof);
        }
        base.hline(60, 99, 9, Px.darker(roof, 0.4));
        base.vline(80, 0, 2, Pal.GOLD2);
        // spanduk YALEVILLE: pita dengan pola
        base.rect(30, wallTop + 2, 100, 7, Pal.RED2);
        base.hline(30, 129, wallTop + 2, Pal.RED3);
        base.hline(30, 129, wallTop + 8, Pal.RED1);
        for (int x = 34; x < 128; x += 6) 
            base.set(x, wallTop + 5, Pal.GOLD3);
        p.draw(base, 0, 0);
        p.selout(0.55);
        return p;
    }

    public static Px lampPost() {
        Px p = new Px(12, 40);
        int iron = Px.rgb("#3a3540"), iron2 = Px.rgb("#5a5462");
        p.rect(4, 36, 5, 3, iron);
        p.rect(5, 12, 2, 25, iron);
        p.vline(6, 12, 35, iron2);
        p.rect(2, 4, 8, 9, iron);
        p.rect(3, 5, 6, 7, Pal.GOLD3);
        p.rect(4, 6, 2, 5, Pal.GOLD4);
        p.hline(1, 10, 3, iron);
        p.hline(3, 8, 2, iron);
        p.set(5, 1, iron2); p.set(6, 1, iron2);
        p.selout(0.4);
        return p;
    }

    public static Px bench(boolean side) {
        Px p = new Px(32, 18);
        int w = Pal.WOOD3, w2 = Pal.WOOD2, w3 = Pal.WOOD4, iron = Px.rgb("#3a3540");
        p.rect(1, 2, 30, 3, w); p.hline(1, 30, 2, w3);
        p.rect(1, 6, 30, 3, w); p.hline(1, 30, 6, w3);
        p.rect(1, 10, 30, 3, w2); p.hline(1, 30, 10, w);
        p.rect(2, 13, 2, 5, iron); p.rect(28, 13, 2, 5, iron);
        p.rect(2, 1, 2, 12, iron); p.rect(28, 1, 2, 12, iron);
        p.selout(0.45);
        return p;
    }

    public static Px fountainBase(int season) {
        Px p = new Px(56, 44);
        int s1 = Pal.STN2, s2 = Pal.STN3, s3 = Pal.STN4, s0 = Pal.STN1;
        p.ellipse(28, 26, 27, 15, s0);
        p.ellipse(28, 25, 26, 14, s2);
        p.ellipse(28, 24, 22, 11, s1);
        p.ellipse(28, 25, 21, 10, season == Season.WINTER ? Px.rgb("#bfe0ee") : Pal.WAT2);
        p.ellipse(28, 26, 18, 8, season == Season.WINTER ? Px.rgb("#d7eef6") : Pal.WAT1);
        for (int x = 4; x < 52; x++) {
            int y = (int) Math.round(25 - Math.sqrt(Math.max(0, 1 - Math.pow((x + 0.5 - 28) / 26.0, 2))) * 14);
            p.set(x, y, s3);
        }
        // tiang tengah dan mangkuk
        p.rect(25, 8, 6, 20, s2);
        p.vline(25, 8, 27, s3);
        p.vline(30, 8, 27, s0);
        p.ellipse(28, 9, 9, 3.5, s1);
        p.ellipse(28, 8, 8, 2.5, Pal.WAT2);
        p.hline(21, 35, 11, s0);
        p.rect(26, 2, 4, 6, s2);
        p.ellipse(28, 2, 3, 2, s3);
        p.selout(0.5);
        return p;
    }

    public static Px noticeBoard() {
        Px p = new Px(32, 34);
        p.rect(3, 8, 3, 26, Pal.WOOD1); p.rect(26, 8, 3, 26, Pal.WOOD1);
        p.box(1, 8, 30, 18, Pal.WOOD3, Pal.WOOD0);
        p.rect(2, 9, 28, 16, Px.rgb("#b88a58"));
        // atap kecil
        for (int y = 2; y < 8; y++) 
            p.hline(1 - (y - 7) / 2 - 2, 30 + (y - 7) / 2 + 2, y, y % 2 == 0 ? Pal.RED2 : Pal.RED1);
        p.hline(0, 31, 7, Pal.RED0);
        // kertas quest
        p.rect(4, 11, 7, 8, Pal.CREAM); p.hline(5, 9, 13, Pal.STN2); p.hline(5, 8, 15, Pal.STN2); p.set(7, 11, Pal.RED2);
        p.rect(13, 12, 7, 9, Px.rgb("#fff0b0")); p.hline(14, 18, 14, Pal.STN2); p.hline(14, 17, 16, Pal.STN2); p.set(16, 12, Pal.BLU2);
        p.rect(22, 10, 6, 7, Pal.CREAM); p.hline(23, 26, 12, Pal.STN2); p.set(24, 10, Pal.GRN3);
        p.rect(21, 18, 7, 5, Px.rgb("#ffd6d6")); p.hline(22, 26, 20, Pal.STN2);
        p.selout(0.5);
        return p;
    }

    public static Px well(int season) {
        Px p = new Px(28, 34);
        p.ellipse(14, 26, 12, 7, Pal.STN1);
        p.ellipse(14, 25, 11, 6, Pal.STN3);
        p.ellipse(14, 24, 8, 4, Pal.WAT0);
        for (int x = 3; x < 26; x += 4) 
            p.vline(x, 26, 31, Pal.STN2);
        p.rect(3, 27, 23, 5, Pal.STN2);
        for (int i = 0; i < 23; i += 5) 
            p.rect(3 + i, 27, 4, 2, Pal.STN3);
        p.rect(3, 6, 2, 20, Pal.WOOD1); p.rect(23, 6, 2, 20, Pal.WOOD1);
        for (int y = 0; y < 7; y++) 
            p.hline(2 + (6 - y) / 2 - 2, 25 - (6 - y) / 2 + 2, y, y % 2 == 0 ? Pal.WOOD3 : Pal.WOOD2);
        if (season == Season.WINTER) 
            p.hline(1, 26, 0, Pal.WHITE);
        p.hline(5, 22, 10, Pal.WOOD2);
        p.vline(14, 10, 17, Pal.WOOD0);
        p.rect(12, 17, 5, 4, Pal.WOOD2);
        p.hline(12, 16, 17, Pal.STN3);
        p.selout(0.5);
        return p;
    }

    public static Px barrel() {
        Px p = new Px(14, 18);
        p.rect(1, 2, 12, 15, Pal.WOOD2);
        p.vline(1, 3, 15, Pal.WOOD1); p.vline(12, 3, 15, Pal.WOOD1);
        p.vline(4, 2, 16, Pal.WOOD3); p.vline(8, 2, 16, Pal.WOOD3);
        p.hline(1, 12, 5, Px.rgb("#4a4450")); p.hline(1, 12, 13, Px.rgb("#4a4450"));
        p.ellipse(7, 2, 6, 2, Pal.WOOD4);
        p.ellipse(7, 2, 4, 1, Pal.WOOD3);
        p.selout(0.5);
        return p;
    }

    public static Px crate(int content) {
        Px p = new Px(16, 16);
        p.box(0, 4, 16, 12, Pal.WOOD3, Pal.WOOD1);
        p.hline(1, 14, 9, Pal.WOOD2);
        p.line(1, 5, 14, 14, Pal.WOOD2);
        if (content > 0) {
            int c = content == 1 ? Pal.RED2 : content == 2 ? Px.rgb("#f08a2a") : Pal.GRN3;
            for (int i = 0; i < 4; i++) {
                 p.ellipse(3 + i * 3.4, 4, 2, 2, c); 
                 p.set(2 + i * 3, 3, Px.lighter(c, 0.4)); 
                }
        }
        p.selout(0.5);
        return p;
    }

    public static Px mailbox() {
        Px p = new Px(12, 22);
        p.rect(5, 10, 2, 12, Pal.WOOD1);
        p.rect(1, 3, 10, 8, Pal.BLU2);
        p.ellipse(6, 3, 5, 2, Pal.BLU2);
        p.hline(1, 10, 6, Pal.BLU1);
        p.rect(10, 1, 1, 5, Pal.RED2);
        p.rect(10, 1, 2, 2, Pal.RED2);
        p.selout(0.5);
        return p;
    }

    public static Px fence(int season) {
        Px p = new Px(16, 14);
        p.rect(0, 4, 16, 2, Pal.WOOD3); p.rect(0, 9, 16, 2, Pal.WOOD3);
        p.hline(0, 15, 4, Pal.WOOD4);
        for (int x : new int[]{1, 8}) { 
            p.rect(x, 1, 3, 13, Pal.WOOD2); 
            p.vline(x, 1, 13, Pal.WOOD3); 
            p.set(x + 1, 0, Pal.WOOD2); 
        }
        if (season == Season.WINTER) { 
            p.set(2, 0, Pal.WHITE); 
            p.set(9, 0, Pal.WHITE); 
        }
        p.selout(0.5);
        return p;
    }

    public static Px signpost(String dir) {
        Px p = new Px(24, 26);
        p.rect(10, 6, 3, 20, Pal.WOOD1);
        p.box(1, 4, 22, 9, Pal.WOOD4, Pal.WOOD0);
        p.hline(2, 21, 5, Pal.WOOD5);
        int c = Pal.INK2;
        if (dir.equals("down")) { 
            p.vline(12, 6, 10, c); 
            p.hline(10, 14, 9, c); 
            p.set(11, 10, c); p.set(13, 10, c); 
        }
        else { 
            p.vline(12, 6, 10, c); 
            p.hline(10, 14, 7, c); 
            p.set(11, 6, c); p.set(13, 6, c); 
        }
        p.hline(4, 8, 8, c); p.hline(16, 20, 8, c);
        p.selout(0.5);
        return p;
    }

    public static Px banner(boolean blue) {
        Px p = new Px(12, 30);
        p.rect(5, 2, 2, 28, Px.rgb("#3a3540"));
        p.set(5, 1, Pal.GOLD2); p.set(6, 1, Pal.GOLD2);
        p.hline(1, 10, 3, Pal.WOOD1);
        int c = blue ? Pal.BLU2 : Pal.RED2, c2 = blue ? Pal.BLU1 : Pal.RED1;
        p.rect(2, 4, 8, 13, c);
        p.vline(9, 4, 16, c2);
        p.set(2, 17, c); p.set(3, 17, c); p.set(8, 17, c); p.set(9, 17, c2); p.set(3, 18, c); p.set(8, 18, c);
        // lambang daun
        p.set(5, 8, Pal.GOLD3); p.set(6, 8, Pal.GOLD3); p.set(4, 9, Pal.GOLD3); p.set(7, 9, Pal.GOLD3);
        p.set(5, 10, Pal.GOLD3); p.set(6, 10, Pal.GOLD3); p.set(5, 11, Pal.GOLD2); p.set(6, 12, Pal.GOLD2);
        p.selout(0.5);
        return p;
    }

    public static Px windmillTower(int season) {
        Px p = new Px(40, 64);
        // badan menara meruncing
        for (int y = 14; y < 62; y++) {
            int hw = 8 + (y - 14) / 5;
            for (int x = -hw; x <= hw; x++) {
                int c = x < -hw + 3 ? Pal.WOOD3 : x > hw - 3 ? Pal.WOOD1 : Pal.WOOD2;
                if ((y - 14) % 6 == 0) c = Pal.WOOD1;
                p.set(20 + x, y, c);
            }
        }
        for (int y = 48; y < 62; y++) for (int x = 8; x < 32; x++) if (p.solid(x, y)) p.set(x, y, ((x / 4 + y / 3) % 2 == 0) ? Pal.STN3 : Pal.STN2);
        p.rect(17, 51, 6, 11, Pal.WOOD0);
        p.ellipse(20, 51, 3, 2, Pal.WOOD0);
        p.rect(18, 30, 4, 5, Pal.WAT3);
        // atap
        for (int y = 4; y < 15; y++) 
            p.hline(20 - (y - 2), 20 + (y - 2), y, y % 3 == 0 ? Pal.RED1 : Pal.RED2);
        if (season == Season.WINTER) 
            for (int y = 4; y < 9; y++) 
                p.hline(20 - (y - 2), 20 + (y - 2), y, Pal.WHITE);
        p.vline(20, 0, 3, Px.rgb("#3a3540"));
        p.set(21, 1, Pal.RED2); p.set(22, 1, Pal.RED2);
        p.selout(0.5);
        return p;
    }

    // Baling-baling kincir (2 frame: posisi + dan x)
    public static Px windmillBlades(int frame) {
        Px p = new Px(48, 48);
        int c = Pal.WOOD3, c2 = Pal.WOOD1, sail = Px.rgb("#efe2c4");
        for (int k = 0; k < 4; k++) {
            double a = k * Math.PI / 2 + (frame == 1 ? Math.PI / 4 : 0);
            double ca = Math.cos(a), sa = Math.sin(a);
            for (int r = 2; r < 22; r++) {
                int x = (int) Math.round(24 + ca * r), y = (int) Math.round(24 + sa * r);
                p.set(x, y, c2);
                for (int wdt = 1; wdt <= 4 && r > 6; wdt++) {
                    int xx = (int) Math.round(24 + ca * r - sa * wdt), yy = (int) Math.round(24 + sa * r + ca * wdt);
                    p.set(xx, yy, (r % 4 == 0 || wdt == 4) ? c : sail);
                }
            }
        }
        p.ellipse(24, 24, 3, 3, Pal.WOOD1);
        p.set(24, 24, Pal.GOLD2);
        p.selout(0.5);
        return p;
    }

    public static Px bridge() {
        Px p = new Px(40, 34);
        for (int y = 6; y < 30; y++) 
            for (int x = 6; x < 34; x++) {
                p.set(x, y, (y % 4 == 0) ? Pal.WOOD1 : (y % 4 == 1) ? Pal.WOOD4 : Pal.WOOD3);
        }
        for (int side : new int[]{3, 34}) {
            p.rect(side, 2, 3, 30, Pal.WOOD2);
            p.vline(side, 2, 31, Pal.WOOD3);
            for (int y = 4; y < 30; y += 8) 
                p.rect(side - 1, y, 5, 2, Pal.WOOD1);
        }
        p.selout(0.5);
        return p;
    }

    public static Px gazebo(int season) {
        Px p = new Px(64, 60);
        int roof = Px.rgb("#5f8f4a");
        p.ellipse(32, 50, 28, 9, Pal.STN2);
        p.ellipse(32, 49, 27, 8, Pal.STN3);
        for (int x : new int[]{8, 22, 41, 55}) { 
            p.rect(x - 1, 22, 3, 28, Pal.CREAM); 
            p.vline(x + 1, 22, 49, Pal.CREAM3); 
        }
        p.hline(6, 57, 36, Pal.WOOD3); p.hline(6, 57, 37, Pal.WOOD2);
        for (int y = 0; y < 24; y++) {
            int hw = 4 + y * 13 / 10;
            for (int x = -hw; x <= hw; x++) {
                int c = (y % 4 == 3) ? Px.darker(roof, 0.25) : x < -hw / 2 ? Px.lighter(roof, 0.18) : roof;
                if (season == Season.WINTER && y < 18 && Px.noise(x, y, 2) > 0.25) 
                    c = Pal.WHITE;
                p.set(32 + x, y, c);
            }
        }
        p.hline(1, 62, 23, Px.darker(roof, 0.45));
        p.set(32, 0, Pal.GOLD2); p.set(32, 1, Pal.GOLD2);
        p.selout(0.5);
        return p;
    }

    // Stan festival musiman
    public static Px festivalStall(int season) {
        Px p = new Px(48, 44);
        int[] cs = {Pal.PINK, Pal.GOLD2, Px.rgb("#e8833a"), Pal.BLU3};
        int a = cs[season], b = Pal.CREAM;
        p.rect(4, 22, 40, 18, Pal.WOOD2);
        p.hline(4, 43, 22, Pal.WOOD4);
        p.rect(2, 20, 44, 3, Pal.WOOD3);
        p.rect(5, 6, 2, 16, Pal.WOOD1); p.rect(41, 6, 2, 16, Pal.WOOD1);
        for (int x = 0; x < 48; x++) 
            for (int y = 2; y < 12; y++) 
                p.set(x, y, ((x / 6) % 2 == 0) ? a : b);
        for (int x = 0; x < 48; x += 6) { 
            p.set(x + 2, 12, a); p.set(x + 3, 12, a); p.set(x + 2, 13, a); 
        }
        p.hline(0, 47, 2, Px.darker(a, 0.3));
        // barang musiman
        switch (season) {
            case 0 -> { for (int i = 0; i < 4; i++) { p.rect(8 + i * 9, 15, 5, 5, Pal.WOOD3); p.set(10 + i * 9, 14, Pal.PINK); p.set(9 + i * 9, 14, Pal.PINK2); p.set(11 + i * 9, 13, Pal.PINK); } }
            case 1 -> { for (int i = 0; i < 4; i++) { p.rect(9 + i * 9, 14, 5, 6, i % 2 == 0 ? Pal.RED3 : Pal.GOLD3); p.set(11 + i * 9, 13, Pal.INK2); } }
            case 2 -> { for (int i = 0; i < 4; i++) { p.ellipse(11 + i * 9, 17, 3.5, 3, Px.rgb("#e8833a")); p.set(11 + i * 9, 13, Pal.GRN2); } }
            default -> { for (int i = 0; i < 4; i++) { p.set(11 + i * 9, 13, Pal.GRN2); p.hline(10 + i * 9, 12 + i * 9, 15, Pal.GRN2); p.hline(9 + i * 9, 13 + i * 9, 17, Pal.GRN2); p.set(11 + i * 9, 12, Pal.GOLD3); } }
        }
        for (int x = 8; x < 40; x += 8) 
            p.set(x, 30, Pal.WOOD1);
        p.selout(0.5);
        return p;
    }

    public static Px flowerCart(int season) {
        Px p = new Px(36, 28);
        p.rect(2, 12, 30, 9, Pal.WOOD3);
        p.hline(2, 31, 12, Pal.WOOD4);
        p.hline(2, 31, 20, Pal.WOOD1);
        p.ellipse(9, 23, 4, 4, Pal.WOOD1); p.ellipse(9, 23, 2, 2, Pal.WOOD3);
        p.ellipse(25, 23, 4, 4, Pal.WOOD1); p.ellipse(25, 23, 2, 2, Pal.WOOD3);
        p.line(31, 14, 35, 10, Pal.WOOD1);
        int[] fl = season == Season.WINTER ? new int[]{Pal.WHITE, Pal.BLU3, Pal.RED2} : new int[]{Pal.PINK, Pal.GOLD3, Pal.RED3, Pal.WHITE, Pal.PUR3};
        for (int i = 0; i < 14; i++) {
            int x = 4 + (i * 2) % 27, y = 6 + (i * 7) % 6;
            p.set(x, y + 3, Pal.GRN2);
            p.set(x, y, fl[i % fl.length]); p.set(x + 1, y, fl[i % fl.length]); p.set(x, y + 1, fl[(i + 1) % fl.length]);
        }
        p.selout(0.5);
        return p;
    }

    public static Px cat(int frame, int color) {
        Px p = new Px(16, 12);
        int c = color, c2 = Px.darker(color, 0.25);
        p.ellipse(8, 8, 5, 3.2, c);
        p.ellipse(4, 5, 3, 2.8, c);
        p.set(2, 2, c); p.set(5, 2, c);
        p.set(3, 5, Pal.INK); p.set(5, 5, Pal.INK);
        p.set(4, 6, Pal.PINK);
        if (frame == 0) { 
            p.line(13, 8, 15, 4, c2); p.set(15, 3, c2); 
        }
        else { 
            p.line(13, 8, 15, 7, c2); p.set(15, 6, c2); 
        }
        p.hline(6, 11, 11, c2);
        p.selout(0.5);
        return p;
    }

    public static Px duck(int frame) {
        Px p = new Px(12, 10);
        p.ellipse(6, 6, 5, 2.8, Pal.WHITE);
        p.ellipse(3, 3, 2.2, 2.2, Pal.WHITE);
        p.set(0, 3, Pal.GOLD2); p.set(1, 3, Pal.GOLD2);
        p.set(3, 2, Pal.INK);
        p.hline(5, 9, 6, Px.rgb("#e2e2da"));
        if (frame == 1) 
            p.set(10, 4, Pal.WHITE);
        p.hline(2, 10, 8, Pal.WAT3);
        p.selout(0.5);
        return p;
    }

    public static Px ball() {
        Px p = new Px(6, 6);
        p.ellipse(3, 3, 2.8, 2.8, Pal.RED2);
        p.set(2, 1, Pal.WHITE); p.hline(1, 4, 3, Pal.CREAM);
        p.outline(Pal.INK);
        return p;
    }

    public static Px broom() {
        Px p = new Px(8, 20);
        p.line(6, 0, 3, 13, Pal.WOOD2);
        for (int i = 0; i < 5; i++) 
            p.line(3, 13, 1 + i, 19, Px.rgb("#d9b46a"));
        p.selout(0.4);
        return p;
    }
}
