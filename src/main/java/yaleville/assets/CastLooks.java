package yaleville.assets;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;

import yaleville.model.Catalog;
import yaleville.model.Collection;

// Penampilan tiap tokoh Yaleville dan pemain
public final class CastLooks {
    private CastLooks() {}

    private static int c(String h) { return Px.rgb(h); }

    private static final Map<String, Look> LOOKS = new HashMap<>();

    private static void put(Look l) { LOOKS.put(l.id(), l); }

    static {
        // pemain: dua pilihan yang mengikuti referensi sprite (gadis rambut pink & pemuda pirang)
        put(new Look("nara", "BOB", c("#e7aaa6"), c("#fbe3d6"), c("#7a4a5a"),
                c("#f6f2ec"), c("#cf4b4b"), c("#3e4163"), c("#7a4a32"), "SKIRT", "BLOUSE", Set.of("hairclip"), null, null, 0));
        put(new Look("arka", "MESSY", c("#ecd6a2"), c("#f7dfcc"), c("#4f5f7a"),
                c("#f3efe8"), c("#f3efe8"), c("#4b3d36"), c("#5a3a2a"), "PANTS", "COAT", Set.of(), null, null, c("#7f766e")));
        // warga utama
        put(new Look("lurah", "SHORT", c("#2e2b33"), c("#dcae88"), c("#3a2a22"),
                c("#9c6b3c"), c("#f2cf6b"), c("#30303a"), c("#3a2a22"), "PANTS", "BATIK", Set.of("peci", "mustache"), null, null, 0));
        put(new Look("bayu", "SPIKY", c("#27262e"), c("#d9a47c"), c("#3a2a22"),
                c("#e05a50"), c("#ffffff"), c("#323d5a"), c("#f2f2f2"), "PANTS", "TRACKSUIT", Set.of("headband"), null, null, 0));
        put(new Look("sari", "BUN", c("#4a2f25"), c("#f2c9a5"), c("#5a3420"),
                c("#f2a65a"), c("#fff4e0"), c("#9a6a48"), c("#6b4430"), "LONG", "APRON", Set.of(), null, null, 0));
        put(new Look("dina", "LONG", c("#3e2d42"), c("#f6dcc2"), c("#5a3f7a"),
                c("#a98ad3"), c("#fff6e4"), c("#4b4568"), c("#4a3a4a"), "SKIRT", "CARDIGAN", Set.of("glasses"), null, null, 0));
        put(new Look("rahma", "LOWBUN", c("#cdc7cc"), c("#e8bf9c"), c("#4a3428"),
                c("#5fb09c"), c("#fff6e4"), c("#7b5a8e"), c("#6b4430"), "LONG", "KEBAYA", Set.of(), null, null, 0));
        put(new Look("anto", "ELDER", c("#f2f0ea"), c("#e2b894"), c("#3a2a22"),
                c("#fff2dc"), c("#7f93a8"), c("#7a5a44"), c("#4a3428"), "PANTS", "VEST", Set.of("mustache", "beard"), null, null, 0));
        // warga sekitar
        put(new Look("tono", "SHORT", c("#4a4650"), c("#c9946c"), c("#2a1c1f"),
                c("#8b9a5b"), c("#c9b27a"), c("#5a4a3a"), c("#3a2a22"), "PANTS", "PLAIN", Set.of("caping"), null, null, 0));
        put(new Look("lala", "PIGTAILS", c("#7a4a30"), c("#f7d6be"), c("#4a2a20"),
                c("#f08aa8"), c("#ffffff"), c("#f08aa8"), c("#c0463f"), "SKIRT", "DRESS", Set.of(), null, null, 0));
        put(new Look("wulan", "PONYTAIL", c("#2a2228"), c("#edc3a0"), c("#3a2622"),
                c("#f6e0c4"), c("#e86f9a"), c("#5f9a5a"), c("#6b4430"), "LONG", "BLOUSE", Set.of("flower"), null, null, 0));

        // Tiga warga Balai Desa memiliki desain sprite baru
        for (Look resident : HallResidentArt.residents()) put(resident);
    }

    public static Look of(String id) {
        Look l = LOOKS.get(id);
        return l != null ? l : LOOKS.get("tono");
    }

    // Gaya atasan: jenis gambar, warna atasan/aksen, dan bawahan bawaan
    private record OutfitStyle(String type, int top, int accent, int bottom, String lower) {}

    // Gaya bawahan dari slot Celana
    private record LowerStyle(String type, int color) {}

    private static final Map<String, OutfitStyle> OUTFITS = Map.of(
            "outfit_olahraga", new OutfitStyle("TRACKSUIT", c("#3f7cc8"), c("#ffffff"), c("#2d3550"), "PANTS"),
            "outfit_batik", new OutfitStyle("BATIK", c("#7a4a8e"), c("#f2cf6b"), c("#3a2a3a"), null),
            "outfit_legenda", new OutfitStyle("LEGEND", c("#2f4f9a"), c("#f2cf6b"), c("#25305a"), "PANTS"),
            "outfit_festival", new OutfitStyle("FESTIVAL", c("#438d87"), c("#e7c36a"), c("#344353"), "PANTS"),
            // pakaian dari aset pemain, warna diambil langsung dari gambar referensi
            "outfit_gaun", new OutfitStyle("GAUN", WardrobeArt.LIME, WardrobeArt.PINK, WardrobeArt.LIME, "DRESS"),
            "outfit_kemeja_hati", new OutfitStyle("HEART_SHIRT", WardrobeArt.LIME, WardrobeArt.PINK, c("#4b3d36"), "PANTS"),
            "outfit_kaos", new OutfitStyle("KAOS", WardrobeArt.GREEN, WardrobeArt.BRICK, c("#3e4163"), "PANTS"),
            "outfit_jersey", new OutfitStyle("JERSEY", WardrobeArt.ORANGE, WardrobeArt.YELLOW, WardrobeArt.ORANGE, "SHORTS"),
            "outfit_tanktop", new OutfitStyle("TANKTOP", WardrobeArt.PINK, WardrobeArt.YELLOW, c("#4b5a7a"), "PANTS"));

    private static final Map<String, LowerStyle> LOWERS = Map.of(
            "pants_jeans", new LowerStyle("PANTS", c("#5078af")),
            "pants_kain", new LowerStyle("PANTS", c("#c4a878")),
            "pants_jogger", new LowerStyle("JOGGER", c("#787882")),
            "pants_rok", new LowerStyle("SKIRT", c("#a06ebe")),
            "pants_pendek", new LowerStyle("SHORTS", WardrobeArt.ORANGE));

    private static final Map<String, Integer> SHOES = Map.of(
            "shoes_kets", c("#4682c8"),
            "shoes_bot", c("#96553c"));

    // Map.of menolak kunci null, sehingga slot kosong ditangani di sini
    private static <T> T lookup(Map<String, T> m, String id) { 
        return id == null ? null : m.get(id); 
        }

    // Penampilan pemain sesuai avatar dan kosmetik yang dipakai
    public static Look player(String avatar, Collection c) {
        Look l = of("arka".equals(avatar) ? "arka" : "nara");
        if (c == null) return l;
        OutfitStyle o = lookup(OUTFITS, c.equipped(Catalog.Category.OUTFIT));
        if (o != null) l = l.withOutfit(o.type(), o.top(), o.accent(), o.bottom(), o.lower() == null ? l.lower() : o.lower());
        LowerStyle low = lookup(LOWERS, c.equipped(Catalog.Category.PANTS));
        if (low != null) l = l.withLower(low.type(), low.color());
        Integer shoe = lookup(SHOES, c.equipped(Catalog.Category.SHOES));
        if (shoe != null) l = l.withShoes(shoe);
        String jacket = c.equipped(Catalog.Category.JACKET);
        if ("jacket_denim".equals(jacket)) l = l.withJacket(c("#4f78a8"));
        else if ("jacket_komunitas".equals(jacket)) l = l.withJacket(c("#4f8f4a"));
        else if (!"arka".equals(l.id()) || o != null) l = l.withJacket(0);
        l = l.withHat(c.equipped(Catalog.Category.HAT));
        l = l.withBag(c.equipped(Catalog.Category.BAG));
        return l;
    }
}
