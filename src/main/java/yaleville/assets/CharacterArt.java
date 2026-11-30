package yaleville.assets;

import java.util.HashMap;
import java.util.Map;

/*
 * Pembuat sprite karakter pixel 16x24: 4 arah hadap (bawah, atas, kiri, kanan) x 5 frame
 * (diam, langkah A, diam-napas, langkah B, interaksi). Tubuh dari templat ASCII, rambut depan dari
 * templat per gaya, rambut samping/belakang dibentuk prosedural, lalu diberi bayangan dan garis tepi
 */
public final class CharacterArt {
    private CharacterArt() {}

    public static final int W = 16, H = 24;
    public static final int DOWN = 0, UP = 1, LEFT = 2, RIGHT = 3;
    public static final int STAND = 0, STEP_A = 1, BREATH = 2, STEP_B = 3, INTERACT = 4;
    public static final int FRAMES = 5;

    // k kulit, K kulit gelap, e mata, b pipi, t atasan, T atasan gelap, a aksen, p bawahan, P bawahan gelap, f sepatu
    private static final String[] FRONT_HALF = {
            "........", "........", "........",
            ".....kkk", "....kkkk", "...kkkkk", "..kkkkkk", "..kkkkkk", "..kkkkkk",
            "..kkkekk", "..kkkekk", "..kbkkkk", "...kkkkk", "....Kkkk", "......KK",
            "....ttta", "...Tttta", "...Tttta", "...kTttt", "....pppp"};
    private static final String[] SIDE_UPPER = {
            "................", "................", "................",
            "......kkkkk.....", ".....kkkkkkk....", "....kkkkkkkkk...", "...kkkkkkkkkkk..",
            "...kkkkkkkkkkk..", "...kkkkkkkkkkk..", "...kkkkkkkkekk..", "...kkkkkkkkekk..",
            "...kkkkkkkkkkbk.", "....kkkkkkkkkk..", ".....Kkkkkkkk...", ".......KK.......",
            ".....tttttt.....", ".....ttTTtt.....", ".....ttTTtt.....", ".....tttkTt.....", ".....pppppp....."};

    private static final Map<String, String[]> LOWER = new HashMap<>();

    static {
        // celana, hadap depan/belakang
        LOWER.put("PANTS_F_0", new String[]{".....pp..pp.....", ".....pp..pp.....", "....fff..fff...."});
        LOWER.put("PANTS_F_1", new String[]{".....pp..pp.....", ".....pp..ff.....", "....fff........."});
        LOWER.put("PANTS_F_3", new String[]{".....pp..pp.....", ".....ff..pp.....", ".........fff...."});
        // rok
        LOWER.put("SKIRT_F_0", new String[]{"...pppppppppp...", ".....kk..kk.....", "....fff..fff...."});
        LOWER.put("SKIRT_F_1", new String[]{"...pppppppppp...", ".....kk..ff.....", "....fff........."});
        LOWER.put("SKIRT_F_3", new String[]{"...pppppppppp...", ".....ff..kk.....", ".........fff...."});
        // rok/sarung panjang
        LOWER.put("LONG_F_0", new String[]{"....pppppppp....", "....pPpppppp....", "....ff....ff...."});
        LOWER.put("LONG_F_1", new String[]{"....pppppppp....", "....pPppppff....", "....ff.........."});
        LOWER.put("LONG_F_3", new String[]{"....pppppppp....", "....ffpppppp....", "..........ff...."});
        // celana pendek (lutut terlihat)
        LOWER.put("SHORTS_F_0", new String[]{".....pp..pp.....", ".....kk..kk.....", "....fff..fff...."});
        LOWER.put("SHORTS_F_1", new String[]{".....pp..pp.....", ".....kk..ff.....", "....fff........."});
        LOWER.put("SHORTS_F_3", new String[]{".....pp..pp.....", ".....ff..kk.....", ".........fff...."});
        // jogger (manset gelap di pergelangan)
        LOWER.put("JOGGER_F_0", new String[]{".....pp..pp.....", ".....PP..PP.....", "....fff..fff...."});
        LOWER.put("JOGGER_F_1", new String[]{".....pp..pp.....", ".....PP..ff.....", "....fff........."});
        LOWER.put("JOGGER_F_3", new String[]{".....pp..pp.....", ".....ff..PP.....", ".........fff...."});
        // gaun dengan lis bawah warna aksen
        LOWER.put("DRESS_F_0", new String[]{"...pppppppppp...", "..aaaaaaaaaaaa..", "....fff..fff...."});
        LOWER.put("DRESS_F_1", new String[]{"...pppppppppp...", "..aaaaaaaaaaaa..", "....fff........."});
        LOWER.put("DRESS_F_3", new String[]{"...pppppppppp...", "..aaaaaaaaaaaa..", ".........fff...."});
        // samping (hadap kanan)
        LOWER.put("PANTS_S_0", new String[]{"......pppp......", "......pppp......", "......ffffff...."});
        LOWER.put("PANTS_S_1", new String[]{".....PP..pp.....", "....PP....pp....", "...ff......ff..."});
        LOWER.put("PANTS_S_3", new String[]{".....pp..PP.....", "....pp....PP....", "...ff......ff..."});
        LOWER.put("SKIRT_S_0", new String[]{"....pppppppp....", "......kkkk......", "......ffffff...."});
        LOWER.put("SKIRT_S_1", new String[]{"....pppppppp....", ".....k....k.....", "....ff.....ff..."});
        LOWER.put("SKIRT_S_3", new String[]{"....pppppppp....", ".....k....k.....", "....ff.....ff..."});
        LOWER.put("SHORTS_S_0", new String[]{"......pppp......", "......kkkk......", "......ffffff...."});
        LOWER.put("SHORTS_S_1", new String[]{".....PP..pp.....", "....kk....kk....", "...ff......ff..."});
        LOWER.put("SHORTS_S_3", new String[]{".....pp..PP.....", "....kk....kk....", "...ff......ff..."});
        LOWER.put("JOGGER_S_0", new String[]{"......pppp......", "......PPPP......", "......ffffff...."});
        LOWER.put("JOGGER_S_1", new String[]{".....PP..pp.....", "....PP....PP....", "...ff......ff..."});
        LOWER.put("JOGGER_S_3", new String[]{".....pp..PP.....", "....PP....PP....", "...ff......ff..."});
        LOWER.put("DRESS_S_0", new String[]{"....pppppppp....", "...aaaaaaaaaa...", "......ffffff...."});
        LOWER.put("DRESS_S_1", new String[]{"....pppppppp....", "...aaaaaaaaaa...", "....ff.....ff..."});
        LOWER.put("DRESS_S_3", new String[]{"....pppppppp....", "...aaaaaaaaaa...", "....ff.....ff..."});
        LOWER.put("LONG_S_0", new String[]{".....pppppp.....", ".....pppppp.....", ".....fffffff...."});
        LOWER.put("LONG_S_1", new String[]{".....pppppp.....", "....pPpppppp....", "....ff....ff...."});
        LOWER.put("LONG_S_3", new String[]{".....pppppp.....", "....pppppPpp....", "....ff....ff...."});
    }

    // h rambut, H rambut gelap, l kilau, s = paksa kulit (dahi botak)
    private static final Map<String, String[]> HAIR_FRONT = new HashMap<>();

    static {
        HAIR_FRONT.put("BOB", new String[]{
                "................",
                ".....hhhhhh.....",
                "...hhhhhhhhhh...",
                "..hhhhllhhhhhh..",
                ".hhhhllhhhhhhhh.",
                ".hhhhhhhhhhhhhh.",
                ".hhhhhhhhhhhhhh.",
                ".hhhHhhhhhhHhhh.",
                ".hhH.Hh..hH.Hhh.",
                ".hh..........hh.",
                ".hh..........hh.",
                ".hh..........hh.",
                ".hhH........Hhh.",
                "..HH........HH.."});
        HAIR_FRONT.put("MESSY", new String[]{
                "....h..h..h.....",
                "...hhh.hh.hhh...",
                "..hhhhhhhhhhhh..",
                ".hhhhlllhhhhhhh.",
                ".hhhllhhhhhhhhh.",
                ".hhhhhhhhhhhhhh.",
                ".hhhhhhhhhhhhhh.",
                ".hhHhhHhhhHhhHh.",
                ".hh.hH.hH..Hh.h.",
                ".hh..h.....h.hh.",
                "..h...........h."});
        HAIR_FRONT.put("SHORT", new String[]{
                "................",
                "................",
                ".....hhhhhh.....",
                "...hhhhhhhhhh...",
                "..hhhhhhhlllhh..",
                "..hhhhhhhhhhhh..",
                "..hhhhhhhhhhhh..",
                "..hhHhhhhhhhhh..",
                "..hh.HHhhhhhhh..",
                "..h.......Hhhh..",
                "..h..........h.."});
        HAIR_FRONT.put("SPIKY", new String[]{
                "..h..h...h..h...",
                "..hh.hh.hhh.hh..",
                ".hhhhhhhhhhhhhh.",
                ".hhhhlllhhhhhhh.",
                "..hhhhhhhhhhhh..",
                "..hhhhhhhhhhhh..",
                "..hhhhhhhhhhhh..",
                "..hhHhHhhHhHhh..",
                "..hh.h..h..h.h..",
                "..h..........h.."});
        HAIR_FRONT.put("BUN", new String[]{
                "......hhhh......",
                ".....hhllhh.....",
                ".....hhhhhh.....",
                "...hhhhhhhhhh...",
                "..hhhhlhhhhhhh..",
                "..hhhhhhhhhhhh..",
                "..hhhhhhhhhhhh..",
                "..hhhHHhhhhhHh..",
                "..hhH....HHhhh..",
                "..hh.........h..",
                "..h..........h.."});
        HAIR_FRONT.put("LONG", new String[]{
                "................",
                ".....hhhhhh.....",
                "...hhhhhhhhhh...",
                "..hhhhhhhhhhhh..",
                ".hhhhhlllhhhhhh.",
                ".hhhhhhhhhhhhhh.",
                ".hhhhhhhhhhhhhh.",
                ".hhhhhhhhhhhhhh.",
                ".hhHHHHHHHHHHhh.",
                ".hh..........hh.",
                ".hh..........hh.",
                ".hh..........hh.",
                ".hh..........hh.",
                ".hhh........hhh.",
                ".hhh........hhh.",
                ".hhh........hhh.",
                ".hh..........hh.",
                ".HH..........HH."});
        HAIR_FRONT.put("LOWBUN", new String[]{
                "................",
                "................",
                ".....hhhhhh.....",
                "...hhhhhhhhhh...",
                "..hhhhlhH.hhhh..",
                "..hhhhhhH.hhhh..",
                "..hhhhhhH.hhhh..",
                "..hhhhhH...Hhh..",
                "..hhHH......Hh..",
                "..hh.........h..",
                "..h..........h.."});
        HAIR_FRONT.put("ELDER", new String[]{
                "................",
                "................",
                "................",
                "................",
                "................",
                "................",
                "..h..........h..",
                ".hh..........hh.",
                ".hh..........hh.",
                ".hh..........hh.",
                "..h..........h.."});
        HAIR_FRONT.put("PIGTAILS", new String[]{
                "................",
                ".....hhhhhh.....",
                "...hhhhhhhhhh...",
                "..hhhhllhhhhhh..",
                "..hhhhhhhhhhhh..",
                "..hhhhhhhhhhhh..",
                ".rhhhhhhhhhhhhr.",
                "hhhHhHhhhhHhHhhh",
                "hh.h.H....H.h.hh",
                "hh............hh",
                "hh............hh",
                "hH............Hh",
                ".H............H."});
        HAIR_FRONT.put("PONYTAIL", new String[]{
                "................",
                "................",
                ".....hhhhhh.....",
                "...hhhhhhhhhh...",
                "..hhhhllhhhhhh..",
                "..hhhhhhhhhhhh..",
                "..hhhhhhhhhhhh..",
                "..hhhHhhhhhhhh..",
                "..hhH.HH..hhhh..",
                "..hh.......Hhh..",
                "..h..........h.."});
        // Gaya rambut baru khusus warga Balai Desa.
        HAIR_FRONT.put("CURLY", new String[]{
                "..h..h..h..h....",
                ".hh.hhh.hhh.hh..",
                ".hhhhhhhhhhhhhh.",
                "hhhhhhhhhhhhhhhh",
                ".hhhhllhhhhhhh..",
                ".hhhhhhhhhhhhhh.",
                ".hhhhhhhhhhhhhh.",
                "..hhHhhhhhhHhhh.",
                "..hh.Hh..hH.hh..",
                ".hh..........hh.",
                ".hh..........hh.",
                "...h.........h.."});
        HAIR_FRONT.put("BRAID", new String[]{
                "................",
                ".....hhhhhh.....",
                "...hhhhhhhhhh...",
                "..hhhhllhhhhhh..",
                ".hhhhhhhhhhhhhh.",
                ".hhhhhhhhhhhhhh.",
                ".hhhHhhhhhhhhhh.",
                ".hhh.HH..hhhhhh.",
                "..hh..........hh",
                "..hh..........hh",
                "...h.........h.."});
    }

    // Panjang rambut belakang (baris terakhir) per gaya
    private static int backLength(String hair) {
        switch (hair) {
            case "BOB": return 14;
            case "LONG": return 18;
            case "MESSY": case "CURLY": return 13;
            case "BRAID": return 20;
            case "PIGTAILS": case "PONYTAIL": case "BUN": case "LOWBUN": case "SPIKY": case "SHORT": 
            return 12;
            case "ELDER": return 11;
            default: return 12;
        }
    }

    private static int topRow(String hair) {
        switch (hair) {
            case "MESSY": case "SPIKY": case "BUN": case "CURLY": return 0;
            case "BOB": case "LONG": case "PIGTAILS": return 1;
            default: return 2;
        }
    }

    // pembuatan sprite

    private static final Map<String, Px[][]> CACHE = new HashMap<>();

    // seluruh frame: [arah][frame]
    public static synchronized Px[][] frames(Look look) {
        return CACHE.computeIfAbsent(look.key(), k -> build(look, true));
    }

    // Frame tanpa garis tepi (nanti dipakai untuk potret)
    public static Px frontNoOutline(Look look) { return compose(look, DOWN, STAND, false); }

    private static Px[][] build(Look look, boolean outline) {
        Px[][] out = new Px[4][FRAMES];
        for (int d = 0; d < 4; d++) {
            for (int f = 0; f < FRAMES; f++) {
                if (d == LEFT) 
                    out[d][f] = compose(look, RIGHT, f, outline).flipX();
                else out[d][f] = compose(look, d, f, outline);
            }
        }
        return out;
    }

    private static Map<Character, Integer> palette(Look l) {
        Map<Character, Integer> m = new HashMap<>();
        m.put('k', l.skin());
        m.put('K', Px.darker(l.skin(), 0.18));
        m.put('e', l.eye());
        m.put('b', Px.mix(l.skin(), 0xFFE8707A, 0.45));
        m.put('t', l.top());
        m.put('T', Px.darker(l.top(), 0.2));
        m.put('a', l.accent());
        m.put('p', l.bottom());
        m.put('P', Px.darker(l.bottom(), 0.22));
        m.put('f', l.shoes());
        m.put('h', l.hairColor());
        m.put('H', Px.darker(l.hairColor(), 0.25));
        m.put('l', Px.lighter(l.hairColor(), 0.35));
        m.put('r', Pal.RED2);
        m.put('s', l.skin());
        return m;
    }

    private static String mirror(String half) {
        return half + new StringBuilder(half).reverse();
    }

    static Px compose(Look l, int dir, int frame, boolean outline) {
        Map<Character, Integer> pal = palette(l);
        Px body = new Px(W, H);
        boolean side = dir == RIGHT;
        boolean back = dir == UP;
        int legFrame = (frame == STEP_A) ? 1 : (frame == STEP_B) ? 3 : 0;
        int bob = (frame == STEP_A || frame == STEP_B) ? 1 : (frame == BREATH ? 1 : 0);

        // tubuh atas
        String[] upper = new String[20];
        for (int r = 0; r < 20; r++) {
            String row = side ? SIDE_UPPER[r] : mirror(FRONT_HALF[r]);
            if (back) 
                row = row.replace('e', 'k').replace('b', 'k').replace('a', 't');
            upper[r] = row;
        }
        Px up = new Px(W, H);
        up.stamp(upper, pal, 0, 0);
        clothing(up, l, dir, pal);
        if (frame == INTERACT) 
            interactArm(up, l, dir, pal);

        // kaki
        String key = l.lower() + (side ? "_S_" : "_F_") + legFrame;
        String[] lower = LOWER.get(key);
        if (lower == null) 
            lower = LOWER.get("PANTS" + (side ? "_S_" : "_F_") + legFrame);
        body.stamp(lower, pal, 0, 20);
        if (back && !side) {
            // tampak belakang membuat sepatu tampak lebih pendek
            for (int x = 0; x < W; x++) 
                if (body.get(x, 22) == pal.get('f')) 
                    body.set(x, 22, Px.darker(l.shoes(), 0.15));
        }

        // rambut dan aksesori kepala
        Px hair = new Px(W, H);
        if (side) 
            hairSide(hair, l, pal);
        else if (back) 
            hairBack(hair, l, pal);
        else hairFront(hair, l, pal);
        up.draw(hair, 0, 0);
        headExtras(up, l, dir, pal);
        autoShade(up, l, pal);

        // tubuh atas digeser saat melangkah/bernapas (bob)
        body.draw(up.shift(0, bob == 1 && frame != BREATH ? 1 : 0), 0, 0);
        if (frame == BREATH) {
            // napas: bahu naik 1 px tanpa menggeser kepala
            for (int x = 0; x < W; x++) {
                int c = body.get(x, 19);
                if (c != 0 && body.get(x, 20) == 0) 
                    body.set(x, 20, c);
            }
        }
        bagLayer(body, l, dir, bob == 1 && frame != BREATH ? 1 : 0);
        if (outline) 
            body.outline(Pal.INK);
        return body;
    }

    private static void clothing(Px up, Look l, int dir, Map<Character, Integer> pal) {
        int top = l.top(), acc = l.accent();
        boolean side = dir == RIGHT, back = dir == UP;
        int sh = Px.darker(top, 0.2);
        switch (l.outfit()) {
            case "BLOUSE" -> {
                if (!back && !side) { 
                    up.set(6, 15, Pal.WHITE); up.set(9, 15, Pal.WHITE); 
                }
            }
            case "COAT" -> {
                // jas terbuka di atas kemeja putih
                int j = l.jacket() != 0 ? l.jacket() : Px.rgb("#7f766e");
                recolorTop(up, top, sh, j, Px.darker(j, 0.22));
                if (!side && !back) 
                    for (int y = 15; y <= 18; y++) { 
                        up.set(7, y, acc); up.set(8, y, acc); 
                    }
                if (!side && !back) { 
                    up.set(7, 16, Pal.INK2); 
                }
                if (side) { 
                    up.set(10, 15, acc); 
                    up.set(10, 16, acc); 
                }
                return;
            }
            case "TRACKSUIT" -> {
                if (!side) { 
                    for (int y = 15; y <= 18; y++) { 
                        up.set(3, y, acc); up.set(12, y, acc); 
                    } 
                }
                else { 
                    for (int y = 15; y <= 18; y++) 
                        up.set(6, y, acc); 
                    }
                if (!back && !side) { 
                    up.set(7, 15, acc); 
                    up.set(8, 15, acc); 
                }
            }
            case "APRON" -> {
                if (!back) {
                    int x0 = side ? 8 : 5, x1 = side ? 10 : 10;
                    for (int y = 16; y <= 19; y++) 
                        for (int x = x0; x <= x1; x++) 
                            if (up.solid(x, y)) up.set(x, y, acc);
                    if (!side) { 
                        up.set(6, 15, acc); 
                        up.set(9, 15, acc); 
                    }
                } else {
                    up.set(7, 18, acc); up.set(8, 18, acc);
                }
            }
            case "CARDIGAN" -> {
                if (!back && !side) 
                    for (int y = 15; y <= 18; y++) { 
                        up.set(7, y, acc); up.set(8, y, acc); 
                    }
                if (side) 
                    for (int y = 15; y <= 18; y++) 
                        up.set(10, y, acc);
            }
            case "KEBAYA" -> {
                if (!back && !side) {
                    for (int y = 15; y <= 18; y++) { 
                        up.set(7, y, acc); up.set(8, y, acc); 
                    }
                    up.set(7, 17, Pal.GOLD2);
                }
                for (int x = 0; x < W; x++) 
                    if (up.get(x, 18) == top) 
                        up.set(x, 18, Px.lighter(top, 0.25));
            }
            case "BATIK", "LEGEND" -> {
                int dot = acc;
                for (int y = 15; y <= 18; y++) 
                    for (int x = 0; x < W; x++) {
                        int c = up.get(x, y);
                        if ((c == top || c == sh) && ((x + y * 2) % 4 == 0)) 
                            up.set(x, y, dot);
                }
                if ("LEGEND".equals(l.outfit()) && !back && !side) {
                    for (int y = 15; y <= 18; y++) { 
                        up.set(7, y, Pal.GOLD3); up.set(8, y, Pal.GOLD3); 
                    }
                }
            }
            case "VEST" -> {
                // kemeja krem + rompi biru keabuan
                int v = acc, vs = Px.darker(acc, 0.2);
                if (!side) {
                    for (int y = 15; y <= 18; y++) 
                        for (int x = 4; x <= 11; x++) {
                            if (back || x <= 6 || x >= 9) 
                                if (up.get(x, y) == top || up.get(x, y) == sh) 
                                    up.set(x, y, x < 8 ? v : vs);
                    }
                } else {
                    for (int y = 15; y <= 18; y++) 
                        for (int x = 5; x <= 9; x++) 
                            if (up.get(x, y) == top) up.set(x, y, v);
                }
            }
            case "DRESS" -> {
                if (!back && !side) { 
                    up.set(6, 15, acc); 
                    up.set(7, 15, acc); 
                    up.set(8, 15, acc); 
                    up.set(9, 15, acc); 
                }
            }
            case "HEART_SHIRT" -> {
                // Kemeja hijau limau dengan kerah, deret kancing merah muda, dan emblem hati kecil.
                if (!side && !back) {
                    up.set(7, 15, acc); up.set(8, 15, acc);
                    up.vline(8, 16, 19, acc);
                    up.set(10, 17, Px.darker(top, 0.18));
                    up.set(11, 17, acc);
                    up.set(10, 18, acc);
                } else if (side) {
                    up.vline(9, 15, 19, acc);
                    up.set(10, 17, Px.darker(top, 0.18));
                } else {
                    up.set(7, 15, acc); up.set(8, 15, acc);
                    up.set(7, 18, acc);
                }
            }
            case "FESTIVAL" -> {
                // Kemeja kasual panitia: lis kancing sederhana dan emblem kecil
                if (!side && !back) {
                    up.vline(8, 15, 18, acc);
                    up.set(10, 17, Px.darker(top, 0.18));
                    up.set(11, 17, acc);
                    up.set(10, 18, acc);
                } else if (side) {
                    up.vline(9, 15, 18, acc);
                    up.set(10, 17, Px.darker(top, 0.18));
                } else {
                    up.vline(7, 15, 18, acc);
                    up.set(10, 17, acc);
                }
            }
            case "GAUN" -> {
                // gaun limau: lengan balon merah muda, leher V, bordir hati kecil
                int skin = l.skin();
                if (side) {
                    up.set(7, 16, acc); 
                    up.set(8, 16, acc); 
                    up.set(7, 17, skin); 
                    up.set(8, 17, skin);
                } else {
                    for (int x : new int[]{3, 12}) { 
                        up.set(x, 16, acc); up.set(x, 17, skin); 
                    }
                    up.set(4, 15, acc); 
                    up.set(11, 15, acc);
                    if (!back) {
                        up.set(7, 15, skin); 
                        up.set(8, 15, skin);
                        up.set(5, 17, acc);
                    }
                }
            }
            case "KAOS" -> {
                // kaos hijau: kerah oranye berisi teal, lis lengan, emblem kecil, lis bawah
                if (side) {
                    up.set(9, 15, acc); 
                    up.set(7, 17, acc); 
                    up.set(8, 17, acc);
                    for (int x = 5; x <= 10; x++) 
                        if (up.get(x, 18) == top || up.get(x, 18) == sh) 
                            up.set(x, 18, acc);
                } else {
                    if (!back) {
                        up.set(6, 15, acc); 
                        up.set(9, 15, acc); 
                        up.set(7, 15, WardrobeArt.TEAL); 
                        up.set(8, 15, WardrobeArt.TEAL);
                        up.set(7, 17, Px.darker(top, 0.45));
                    } else {
                        up.set(7, 15, acc); 
                        up.set(8, 15, acc);
                    }
                    up.set(3, 17, acc); 
                    up.set(12, 17, acc);
                    for (int x = 5; x <= 10; x++) 
                        up.set(x, 18, acc);
                }
            }
            case "JERSEY", "TANKTOP" -> {
                // tanpa lengan: lengan kembali ke warna kulit, lis kuning di kerah & ketiak
                int skin = l.skin();
                boolean jersey = "JERSEY".equals(l.outfit());
                if (side) {
                    for (int y = 16; y <= 17; y++) { 
                        up.set(7, y, skin); 
                        up.set(8, y, skin); 
                    }
                    up.set(9, 15, acc);
                    if (!jersey) 
                        for (int x = 5; x <= 10; x++) 
                            if (up.get(x, 18) == top || up.get(x, 18) == sh) 
                                up.set(x, 18, acc);
                } else {
                    for (int x : new int[]{3, 12}) 
                        for (int y = 16; y <= 17; y++) 
                            up.set(x, y, skin);
                    up.set(4, 15, acc); 
                    up.set(11, 15, acc);
                    if (!back) {
                        if (jersey) {
                            up.set(6, 15, acc); 
                            up.set(7, 15, acc); 
                            up.set(8, 15, acc); 
                            up.set(9, 15, acc);
                            up.set(7, 17, WardrobeArt.PINK); 
                            up.set(8, 17, Px.darker(WardrobeArt.PINK, 0.3));
                            up.set(7, 18, Px.darker(WardrobeArt.PINK, 0.3)); 
                            up.set(8, 18, WardrobeArt.PINK);
                        } else {
                            for (int x = 5; x <= 10; x++) 
                                up.set(x, 15, x == 5 || x == 10 ? acc : skin);
                            up.set(7, 16, acc); 
                            up.set(8, 16, acc);
                            for (int x = 5; x <= 10; x++) 
                                up.set(x, 18, acc);
                        }
                    } else if (jersey) {
                        up.set(7, 16, acc); 
                        up.set(8, 16, acc); 
                        up.set(7, 17, acc); 
                        up.set(8, 17, acc);
                    }
                }
            }
            default -> { }
        }
        if (l.jacket() != 0 && !"COAT".equals(l.outfit())) {
            recolorTop(up, top, sh, l.jacket(), Px.darker(l.jacket(), 0.22));
            if (!side && !back) 
                for (int y = 15; y <= 18; y++) { 
                    up.set(7, y, top); up.set(8, y, top); 
                }
        }
    }

    private static void recolorTop(Px up, int top, int sh, int j, int js) {
        for (int y = 14; y <= 19; y++) 
            for (int x = 0; x < W; x++) {
                int c = up.get(x, y);
                if (c == top) 
                    up.set(x, y, j);
                else if (c == sh) 
                    up.set(x, y, js);
        }
    }

    private static void interactArm(Px up, Look l, int dir, Map<Character, Integer> pal) {
        int sleeve = l.jacket() != 0 ? l.jacket() : l.top();
        if (dir == RIGHT) {
            up.set(10, 16, sleeve); 
            up.set(11, 16, sleeve); 
            up.set(12, 16, l.skin());
            up.set(8, 18, sleeve);
        } else if (dir == DOWN) {
            up.set(12, 18, 0); 
            up.set(12, 17, 0);
            up.set(13, 15, sleeve); 
            up.set(13, 14, sleeve); 
            up.set(13, 13, l.skin());
        } else {
            up.set(3, 18, 0);
            up.set(2, 15, sleeve); 
            up.set(2, 14, sleeve); 
            up.set(2, 13, l.skin());
        }
    }

    // rambut
    private static void hairFront(Px hp, Look l, Map<Character, Integer> pal) {
        String[] t = HAIR_FRONT.getOrDefault(l.hair(), HAIR_FRONT.get("SHORT"));
        hp.stamp(t, pal, 0, 0);
        if (l.hair().equals("ELDER")) {
            // dahi botak berkilau
            hp.set(6, 4, Px.lighter(l.skin(), 0.5));
            hp.set(7, 4, Px.lighter(l.skin(), 0.4));
        }
    }

    // Bentuk kepala (baris 3...13)
    private static boolean headFront(int x, int y) {
        if (x < 0 || x >= W) return false;
        String row = y < 3 || y > 14 ? null : mirror(FRONT_HALF[y]);
        return row != null && row.charAt(x) != '.' && y <= 13;
    }

    private static void hairBack(Px hp, Look l, Map<Character, Integer> pal) {
        int h = pal.get('h'), hs = pal.get('H'), hl = pal.get('l');
        int top = topRow(l.hair()), len = backLength(l.hair());
        boolean bald = l.hair().equals("ELDER");
        for (int y = top; y <= len; y++) {
            for (int x = 0; x < W; x++) {
                boolean in = headFront(x, Math.min(13, Math.max(3, y)))
                        || (y >= 2 && y <= 12 && (headFront(x - 1, Math.max(3, y)) 
                        || headFront(x + 1, Math.max(3, y))) && x > 0 && x < 15);
                if (y < 3) 
                    in = Math.abs(x - 7.5) < (y == top ? 3 : 5);
                if (y > 13) 
                    in = x >= 2 && x <= 13 && (l.hair().equals("LONG") 
                    ? (x <= 4 || x >= 11 || y <= 15) : true);
                if (!in) 
                    continue;
                if (bald && (y < 7 || y > 11)) 
                    continue;
                hp.set(x, y, y == len ? hs : h);
            }
        }
        // tekstur helai & kilau
        if (!bald) for (int x : new int[]{5, 10}) 
            for (int y = len - 2; y < len; y++) 
                if (hp.solid(x, y)) 
                    hp.set(x, y, hs);
        if (!bald) { 
            hp.set(6, top + 2, hl); 
            hp.set(7, top + 2, hl); 
            hp.set(5, top + 3, hl); 
        }
        switch (l.hair()) {
            case "BUN" -> { 
                hp.ellipse(7.9, 2.0, 2.6, 2.2, h); 
                hp.set(7, 1, hl); 
            }
            case "LOWBUN" -> { 
                hp.ellipse(7.9, 12.5, 2.5, 2.0, h); 
                hp.hline(6, 9, 14, hs); 
            }
            case "PONYTAIL" -> { 
                for (int y = 11; y <= 18; y++) { 
                    hp.set(7, y, h); 
                    hp.set(8, y, y > 15 ? hs : h); 
                } 
                hp.set(7, 11, Pal.RED2); 
                hp.set(8, 11, Pal.RED2); }
            case "PIGTAILS" -> { 
                for (int y = 7; y <= 12; y++) { 
                    hp.set(0, y, h); 
                    hp.set(1, y, h); 
                    hp.set(14, y, h); 
                    hp.set(15, y, h); 
                } 
                hp.set(1, 6, Pal.RED2); 
                hp.set(14, 6, Pal.RED2); 
            }
            case "BRAID" -> {
                for (int y = 9; y <= 19; y++) {
                    int x = (y % 2 == 0) ? 3 : 4;
                    hp.set(x, y, h); 
                    hp.set(x + 1, y, (y % 3 == 0) ? hs : h);
                }
                hp.set(3, 9, Pal.GOLD2);
            }
            case "CURLY" -> {
                for (int y = 3; y <= 12; y += 3) { 
                    hp.set(2, y, h); 
                    hp.set(13, y + 1, h); 
                }
                hp.set(3, 2, hl); 
                hp.set(12, 3, hl);
            }
            case "SPIKY", "MESSY" -> { 
                for (int x = 3; x <= 12; x += 3) 
                    hp.set(x, top, h); 
                }
            default -> { }
        }
        if (bald) 
            for (int y = 3; y <= 5; y++) 
                for (int x = 0; x < W; x++) 
                    if (headFront(x, y)) hp.set(x, y, 0);
    }

    private static void hairSide(Px hp, Look l, Map<Character, Integer> pal) {
        int h = pal.get('h'), hs = pal.get('H'), hl = pal.get('l');
        String style = l.hair();
        int top = topRow(style), len = backLength(style);
        boolean bald = style.equals("ELDER");
        int bangs = switch (style) { 
            case "LONG", "BOB" -> 8; 
            case "ELDER" -> 0; 
            default -> 7; 
        };
        for (int y = top; y <= Math.max(len, 8); y++) {
            for (int x = 0; x < W; x++) {
                boolean head = isSideHead(x, y);
                boolean grown = y >= 3 && (isSideHead(x - 1, y) 
                    || isSideHead(x + 1, y) || isSideHead(x, y - 1));
                boolean cap = y < 3 ? Math.abs(x - 8) <= (y == top ? 2 : 4) 
                    : (head || grown) && y <= 7;
                boolean front = x >= 9 && y <= bangs && (head || grown);
                boolean backPart = x <= 8 && y <= len && (head || grown || (y > 13 && x >= 3));
                if (bald) { cap = false; front = false; 
                    backPart = x >= 3 && x <= 6 && y >= 7 && y <= 10 && (head || grown); }
                if (!(cap || front || backPart)) 
                    continue;
                if (front && y == bangs) { 
                    hp.set(x, y, hs); 
                    continue; 
                }
                hp.set(x, y, h);
            }
        }
        // telinga
        hp.set(8, 10, 0);
        hp.set(8, 9, bald ? 0 : hs);
        if (!bald) { hp.set(7, top + 2, hl); 
            hp.set(8, top + 2, hl); 
            hp.set(6, top + 3, hl); 
        }
        if (style.equals("SPIKY") || style.equals("MESSY")) { 
            hp.set(5, top, h); 
            hp.set(8, top, h); 
            hp.set(11, top + 1, h); 
            hp.set(13, 5, h); 
        }
        if (style.equals("LONG")) 
            for (int y = 13; y <= 18; y++) 
                for (int x = 3; x <= 6; x++) 
                    hp.set(x, y, y == 18 ? hs : h);
        if (style.equals("BOB")) 
            for (int x = 3; x <= 7; x++) 
                hp.set(x, 14, hs);
        switch (style) {
            case "BUN" -> { 
                hp.ellipse(6.5, 1.5, 2.4, 2.0, h); 
                hp.set(6, 0, hl); 
            }
            case "LOWBUN" -> { 
                hp.ellipse(3.5, 12.0, 2.2, 2.0, h); 
                hp.set(3, 13, hs); 
            }
            case "PONYTAIL" -> { 
                for (int y = 8; y <= 16; y++) { 
                    hp.set(2, y, h); 
                    hp.set(3, y, y > 13 ? hs : h); 
                } 
                hp.set(3, 8, Pal.RED2); }
            case "PIGTAILS" -> { 
                for (int y = 8; y <= 13; y++) { 
                    hp.set(2, y, h); 
                    hp.set(3, y, h); 
                } 
                hp.set(3, 7, Pal.RED2); 
            }
            default -> { }
        }
    }

    private static boolean isSideHead(int x, int y) {
        if (y < 3 || y > 13 || x < 0 || x >= W) 
            return false;
        return SIDE_UPPER[y].charAt(x) != '.';
    }

    private static void headExtras(Px up, Look l, int dir, Map<Character, Integer> pal) {
        boolean side = dir == RIGHT, back = dir == UP;
        int white = Pal.WHITE;
        if (l.has("glasses") && !back) {
            int g = Px.rgb("#4a3a5a");
            if (side) { 
                up.hline(10, 12, 8, g); 
                up.set(12, 9, g); 
                up.set(10, 9, g); 
                up.hline(8, 9, 9, g); 
            }
            else {
                up.hline(4, 6, 8, g); 
                up.hline(9, 11, 8, g); 
                up.set(4, 9, g); 
                up.set(6, 9, g);
                up.set(9, 9, g); 
                up.set(11, 9, g); 
                up.hline(7, 8, 9, g);
            }
        }
        if (l.has("mustache") && !back) {
            int m = l.hair().equals("ELDER") 
            ? Px.rgb("#e8e6e0") : Px.darker(l.hairColor(), 0.1);
            if (side) { 
                up.hline(11, 12, 12, m); 
            }
            else { 
                up.hline(6, 9, 12, m); 
            }
        }
        if (l.has("beard") && !back) {
            int b = Px.rgb("#e8e6e0");
            if (side) { 
                up.hline(9, 12, 13, b); 
                up.set(10, 12, b); 
            }
            else { 
                up.hline(5, 10, 13, b); 
                up.set(4, 12, b); 
                up.set(11, 12, b); 
                up.hline(6, 9, 14, b); 
            }
        }
        if (l.has("headband")) {
            int hb = Pal.WHITE;
            for (int x = 0; x < W; x++) 
                if (up.solid(x, 6) && (x >= 2 && x <= 13)) 
                    up.set(x, 6, hb);
            if (back) { 
                up.set(7, 7, hb); 
                up.set(8, 7, hb); 
                up.set(6, 8, hb); }
            if (side) { 
                up.set(3, 7, hb); 
                up.set(2, 8, hb); 
            }
        }
        if (l.has("hairclip") && !back) {
            if (side) { 
                up.set(9, 4, Pal.GOLD3); 
                up.set(10, 4, Pal.RED2); 
            }
            else { 
                up.set(11, 4, Pal.RED2); 
                up.set(12, 4, Pal.GOLD3); 
                up.set(11, 5, Pal.GOLD3); 
            }
        }
        if (l.has("flower")) {
            int f = Pal.PINK, fc = Pal.GOLD3;
            int fx = side ? 5 : back ? 4 : 12, fy = 3;
            up.set(fx, fy, fc); 
            up.set(fx - 1, fy, f); 
            up.set(fx + 1, fy, f); 
            up.set(fx, fy - 1, f); 
            up.set(fx, fy + 1, f);
        }
        if (l.has("peci")) {
            int k = Px.rgb("#1f1d24"), k2 = Px.rgb("#3a3742");
            if (side) { 
                up.rect(5, 0, 7, 4, k); 
                up.hline(5, 11, 1, k2); 
            }
            else { 
                up.rect(4, 0, 8, 4, k); 
                up.hline(4, 11, 1, k2); 
            }
        }
        if (l.has("caping")) {
            int s = Px.rgb("#d9b46a"), s2 = Px.rgb("#b38a48"), 
            s3 = Px.rgb("#efd28f");
            up.hline(0, 15, 4, s2);
            up.hline(1, 14, 3, s);
            up.hline(3, 12, 2, s);
            up.hline(5, 10, 1, s3);
            up.hline(7, 8, 0, s3);
            for (int x = 2; x < 14; x += 3) 
                up.set(x, 3, s2);
        }
        if (l.hat() != null) 
            hat(up, l.hat(), dir);
    }

    private static void hat(Px up, String hat, int dir) {
        boolean side = dir == RIGHT;
        switch (hat) {
            case "hat_jerami" -> {
                int s = Px.rgb("#e6c272"), s2 = Px.rgb("#b8913f"), band = Pal.RED2;
                up.hline(0, 15, 4, s2);
                up.hline(1, 14, 3, s);
                up.rect(4, 0, 8, 3, s);
                up.hline(4, 11, 2, band);
                up.hline(5, 10, 0, Px.lighter(s, 0.3));
            }
            case "hat_baret" -> {
                int b = Px.rgb("#7a4a8e"), b2 = Px.rgb("#5a3570");
                up.ellipse(side ? 7 : 7.5, 2.5, 6.5, 2.6, b);
                up.hline(2, 13, 4, b2);
                up.set(side ? 7 : 8, 0, b2);
            }
            case "hat_bintang" -> {
                int y1 = Px.rgb("#f2c84b"), y2 = Px.rgb("#d39a2e");
                up.ellipse(7.5, 3.0, 6.0, 3.2, y1);
                up.hline(2, 13, 5, y2);
                up.hline(2, 13, 4, y2);
                up.set(7, 0, Pal.WHITE); 
                up.set(8, 0, Pal.WHITE); 
                up.set(7, 1, Pal.WHITE);
                up.set(side ? 10 : 5, 2, Pal.WHITE);
            }
            case "hat_pet" -> {
                // topi pet kubah biru, dengan lidah topi menghadap depan / samping
                int b = Px.rgb("#4682c8"), b2 = Px.rgb("#2d5f9b");
                up.ellipse(7.5, 3.2, 5.6, 2.8, b);
                up.set(6, 1, Pal.WHITE);
                if (side) { 
                    up.hline(9, 15, 5, b2); 
                    up.hline(3, 9, 5, b); 
                }
                else up.hline(3, 12, 5, b2);
            }
            case "hat_kupluk" -> {
                int k = WardrobeArt.PINK, k2 = Px.darker(WardrobeArt.PINK, 0.25);
                up.ellipse(7.5, 3.4, 6.0, 3.2, k);
                up.hline(2, 13, 5, k2);
                up.hline(3, 12, 4, Pal.WHITE);
                up.set(7, 0, k2); up.set(8, 0, k2);
            }
            case "hat_bucket" -> {
                int n = Px.rgb("#c4a878"), n2 = Px.rgb("#967a55");
                up.rect(4, 1, 8, 4, n);
                up.hline(4, 11, 3, n2);
                up.hline(1, 14, 5, n);
                up.hline(2, 13, 6, n2);
            }
            default -> { }
        }
    }

    private static void bagLayer(Px body, Look l, int dir, int dy) {
        if (l.bag() == null && !"LEGEND".equals(l.outfit())) return;
        boolean side = dir == RIGHT || dir == LEFT, back = dir == UP;
        if ("LEGEND".equals(l.outfit())) {
            int cape = Pal.RED2, cape2 = Pal.RED1;
            if (back) { 
                body.rect(4, 15 + dy, 8, 6, cape); 
                body.hline(4, 11, 20 + dy, cape2); 
                body.hline(4, 11, 15 + dy, Pal.GOLD2); 
            }
            else if (side) { 
                body.rect(4, 15 + dy, 2, 6, cape); 
                body.set(4, 20 + dy, cape2); 
            }
            else { 
                body.vline(3, 16 + dy, 20 + dy, cape2); 
                body.vline(12, 16 + dy, 20 + dy, cape2); 
            }
        }
        if (l.bag() == null) return;
        int b = Px.rgb("#8c5a36"), b2 = Px.rgb("#6a4026"), strap = Px.rgb("#5a3420");
        if (l.bag().equals("bag_penjelajah")) {
            b = Px.rgb("#5f7f4a");
            b2 = Px.rgb("#45603a");
            if (back) { 
                body.rect(4, 15 + dy, 8, 6, b); 
                body.hline(4, 11, 15 + dy, b2); 
                body.rect(6, 17 + dy, 4, 2, b2); 
            }
            else if (side) { 
                body.rect(3, 15 + dy, 3, 6, b); 
                body.vline(3, 15 + dy, 20 + dy, b2); 
            }
            else { 
                body.set(4, 15 + dy, strap); 
                body.set(4, 16 + dy, strap); 
                body.set(11, 15 + dy, strap); 
                body.set(11, 16 + dy, strap); 
            }
        } else {
            if (back) { 
                body.line(4, 15 + dy, 11, 19 + dy, strap); 
                body.rect(2, 18 + dy, 3, 3, b); 
            }
            else if (side) { 
                body.line(6, 15 + dy, 9, 18 + dy, strap); 
                body.rect(9, 18 + dy, 3, 3, b); 
                body.set(9, 18 + dy, b2); 
            }
            else { 
                body.line(4, 15 + dy, 11, 19 + dy, strap); 
                body.rect(11, 18 + dy, 3, 3, b); 
                body.set(11, 18 + dy, b2); 
            }
        }
    }

    /** Bayangan otomatis: kulit di bawah rambut digelapkan, tepi kanan pakaian digelapkan. */
    private static void autoShade(Px up, Look l, Map<Character, Integer> pal) {
        int skin = l.skin(), ks = pal.get('K');
        int[] src = up.p.clone();
        for (int y = 1; y < H; y++) 
            for (int x = 0; x < W; x++) {
                int c = src[y * W + x], above = src[(y - 1) * W + x];
                if (c == skin && (above == pal.get('h') || above == pal.get('H'))) 
                    up.set(x, y, ks);
        }
    }

    // potret dialog
    public enum Face { NEUTRAL, SMILE, HAPPY, SURPRISED, WORRIED }

    private static final Map<String, Px> PORTRAIT_BASE = new HashMap<>();

    // Potret 32x32 dengan ekspresi; blink = mata terpejam, talk = mulut terbuka
    public static synchronized Px portrait(Look l, Face face, boolean blink, boolean talk) {
        Px base = PORTRAIT_BASE.computeIfAbsent(l.key(), k -> portraitBase(l));
        Px p = base.copy();
        int eye = l.eye(), dark = Pal.INK, lash = Px.darker(l.eye(), 0.5);
        int brow = Px.darker(l.hairColor(), 0.35);
        if (l.hair().equals("ELDER")) 
            brow = Px.rgb("#d8d4cc");
        int mouth = Px.rgb("#7a3a3a"), tongue = Px.rgb("#d9605a");
        int[] ex = {10, 20};
        for (int i = 0; i < 2; i++) {
            int x = ex[i];
            boolean left = i == 0;
            if (blink || face == Face.HAPPY) {
                if (face == Face.HAPPY) {
                    p.hline(x, x + 1, 17, lash);
                    p.set(x - 1, 18, lash);
                    p.set(x + 2, 18, lash);
                } else {
                    p.hline(x - 1, x + 2, 18, lash);
                }
            } else {
                int top = face == Face.SURPRISED ? 15 : 16;
                p.hline(x - (left ? 1 : 0), x + 1 + (left ? 0 : 1), top, lash);
                for (int y = top + 1; y <= 19; y++) { 
                    p.set(x, y, eye); 
                    p.set(x + 1, y, eye); 
                }
                p.set(x, top + 1, Pal.WHITE);
                p.set(x + 1, 19, Px.lighter(eye, 0.35));
                if (face == Face.SURPRISED) { 
                    p.set(x, 18, eye); 
                }
            }
            // alis
            int by = face == Face.SURPRISED ? 12 : 13;
            if (face == Face.WORRIED) {
                if (left) { 
                    p.set(x - 1, 14, brow); 
                    p.set(x, 14, brow); 
                    p.set(x + 1, 13, brow); 
                    p.set(x + 2, 13, brow); 
                }
                else { 
                    p.set(x - 1, 13, brow); 
                    p.set(x, 13, brow); 
                    p.set(x + 1, 14, brow); 
                    p.set(x + 2, 14, brow); 
                }
            } else if (face == Face.HAPPY) {
                p.hline(x, x + 1, by, brow);
                p.set(left ? x - 1 : x + 2, by + 1, brow);
            } else {
                p.hline(x - (left ? 1 : 0), x + 1 + (left ? 0 : 1), by, brow);
            }
        }
        // pipi
        int blush = Px.mix(l.skin(), 0xFFE8707A, face == Face.HAPPY ? 0.6 : 0.4);
        p.hline(7, 9, 21, blush);
        p.hline(22, 24, 21, blush);
        // mulut
        int mx = 15, my = 24;
        if (talk) {
            p.hline(mx - 1, mx + 2, my, mouth);
            p.hline(mx, mx + 1, my + 1, tongue);
            p.set(mx - 1, my + 1, mouth);
            p.set(mx + 2, my + 1, mouth);
            p.hline(mx, mx + 1, my + 2, mouth);
        } else {
            switch (face) {
                case NEUTRAL -> p.hline(mx, mx + 1, my, mouth);
                case SMILE -> { 
                    p.set(mx - 1, my, mouth); 
                    p.set(mx + 2, my, mouth); 
                    p.hline(mx, mx + 1, my + 1, mouth); 
                }
                case HAPPY -> { 
                    p.hline(mx - 1, mx + 2, my, mouth); 
                    p.hline(mx, mx + 1, my + 1, tongue); 
                    p.set(mx - 1, my + 1, mouth); 
                    p.set(mx + 2, my + 1, mouth); 
                    p.hline(mx, mx + 1, my + 2, mouth); 
                }
                case SURPRISED -> { 
                    p.hline(mx, mx + 1, my, mouth); 
                    p.set(mx - 1, my + 1, mouth); 
                    p.set(mx + 2, my + 1, mouth); 
                    p.hline(mx, mx + 1, my + 1, tongue); 
                    p.hline(mx, mx + 1, my + 2, mouth); 
                }
                case WORRIED -> { 
                    p.set(mx - 1, my + 1, mouth); 
                    p.set(mx, my, mouth); 
                    p.set(mx + 1, my + 1, mouth); 
                    p.set(mx + 2, my, mouth); 
                }
            }
        }
        return p;
    }

    private static Px portraitBase(Look l) {
        Px f = compose(l, DOWN, STAND, false);
        // hapus fitur wajah sprite; mata, alis, dan mulut digambar ulang pada resolusi potret
        int[][] face = {{5, 9}, {5, 10}, {10, 9}, {10, 10}, {3, 11}, {12, 11}};
        for (int[] q : face) 
            if (f.get(q[0], q[1]) != 0 && !isHairLike(f.get(q[0], q[1]), l)) 
                f.set(q[0], q[1], l.skin());
        // jaga kumis/jenggot/kacamata tetap ada
        Px head = f.crop(0, 1, 16, 17);
        Px big = head.scale2x();
        Px out = new Px(32, 32);
        out.draw(big.crop(0, 0, 32, 32), 0, 0);
        // garis tepi tipis pada resolusi potret
        out.outline(Pal.INK);
        return out;
    }

    private static boolean isHairLike(int c, Look l) {
        return c != l.skin() && c != Px.mix(l.skin(), 0xFFE8707A, 0.45) && c != l.eye();
    }
}
