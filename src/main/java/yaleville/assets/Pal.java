package yaleville.assets;

// Palet warna hangat yang dipakai seluruh aset agar gaya pixel art konsisten
public final class Pal {
    private Pal() {}

    private static int c(String h) { return Px.rgb(h); }

    // garis tepi & gelap
    public static final int INK = c("#2a1c1f"), INK2 = c("#3d2a2b"), SHADOW = 0x55201418;
    // kayu & cokelat
    public static final int WOOD0 = c("#4a2f25"), WOOD1 = c("#6b4430"), WOOD2 = c("#8c5c3c"), WOOD3 = c("#b07a4c"),
            WOOD4 = c("#d1a06a"), WOOD5 = c("#ecc993");
    // hijau
    public static final int GRN0 = c("#1e3b2f"), GRN1 = c("#2d5a36"), GRN2 = c("#3f7a3c"), GRN3 = c("#5c9c46"),
            GRN4 = c("#86c05a"), GRN5 = c("#b5dc7a"), GRN6 = c("#dcef9e");
    // tanah/jalan
    public static final int DIRT0 = c("#7a5236"), DIRT1 = c("#a0714a"), DIRT2 = c("#c49564"), DIRT3 = c("#ddb57f"),
            DIRT4 = c("#efd29c");
    // batu
    public static final int STN0 = c("#3b3a48"), STN1 = c("#5a5a68"), STN2 = c("#7d7e8b"), STN3 = c("#a4a5ad"),
            STN4 = c("#c8c9cc"), STN5 = c("#e6e5e0");
    // air
    public static final int WAT0 = c("#1d2f55"), WAT1 = c("#2a4f86"), WAT2 = c("#3d7bb8"), WAT3 = c("#5ea9d8"),
            WAT4 = c("#9bd5ec"), WAT5 = c("#dff4f7");
    // merah/pink
    public static final int RED0 = c("#5c1d2b"), RED1 = c("#8c2c38"), RED2 = c("#c0463f"), RED3 = c("#e26b55"),
            RED4 = c("#f39b7c"), PINK = c("#f2a6b4"), PINK2 = c("#f7cad0");
    // kuning/emas
    public static final int GOLD0 = c("#77501b"), GOLD1 = c("#b5832b"), GOLD2 = c("#e0b445"), GOLD3 = c("#f5d86c"),
            GOLD4 = c("#fff2b3");
    // ungu/biru
    public static final int PUR0 = c("#36284a"), PUR1 = c("#55406f"), PUR2 = c("#8665a3"), PUR3 = c("#b597cc"),
            BLU0 = c("#22304f"), BLU1 = c("#34507a"), BLU2 = c("#4f78a8"), BLU3 = c("#7ea6cf");
    // krem/putih
    public static final int CREAM = c("#fff6e4"), CREAM2 = c("#f4e3c4"), CREAM3 = c("#e3c99e"), WHITE = c("#fffdf6");
    // UI
    public static final int UI_DARK = c("#2b1d22"), UI_PAPER = c("#f6e7c8"), UI_PAPER2 = c("#ead2a6"),
            UI_WOOD = c("#7a4b32"), UI_WOOD2 = c("#9c6440"), UI_WOOD3 = c("#c18752"), UI_TEXT = c("#3a2622"),
            UI_MUTED = c("#8a6b56"), UI_GREEN = c("#5f9c4a"), UI_ORANGE = c("#e39a3b");
}
