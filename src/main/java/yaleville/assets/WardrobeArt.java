package yaleville.assets;

import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;

/*
 * Seni lemari pakaian.
 *
 * <ul>
 *   <li>{@link #garment(String)}: sprite pakaian resolusi penuh yang dipotong dari aset pemain
 *       ({@code pakaian.jpeg}: gaun, kaos, jersey basket, tank top). Gambar JPEG dibaca ulang pada grid
 *       piksel aslinya (sekitar 4,64 px per piksel), warnanya dikunci ke palet kecil, lalu disimpan sebagai
 *       templat ASCII agar tetap tajam dan tidak bergantung pada file gambar saat runtime.</li>
 *   <li>Ikon 16x16 untuk semua pakaian baru, termasuk topi, celana, dan sepatu buatan sendiri yang memakai
 *       garis tepi gelap dan 2-3 tingkat warna seperti ikon lain di Yaleville.</li>
 * </ul>
 * Huruf palet: o garis, L hijau limau, l limau gelap, c merah muda, C merah muda gelap, g hijau, G hijau gelap,
 * e oranye, E oranye gelap, r oranye bata, y kuning, t teal, w putih, b/B denim, n/N krem, s/S abu, m/M cokelat,
 * u/U biru, p/P ungu.
 */
public final class WardrobeArt {
    private WardrobeArt() {}

    private static final Map<Character, Integer> PAL = new HashMap<>();
    private static final Map<String, String[]> GARMENTS = new LinkedHashMap<>();
    private static final Map<String, String[]> ICONS = new LinkedHashMap<>();
    private static final Map<String, Px> CACHE = new HashMap<>();

    // Warna utama pakaian dari aset pemain (dipakai juga oleh sprite karakter)
    public static final int LIME = Px.rgb("#cdde74"), PINK = Px.rgb("#ec6976"), GREEN = Px.rgb("#98cb54"),
            ORANGE = Px.rgb("#f79d2c"), BRICK = Px.rgb("#dd6b31"), YELLOW = Px.rgb("#eec354"), TEAL = Px.rgb("#5eaa90");

    static {
        PAL.put('o', Pal.INK); PAL.put('w', Px.rgb("#fffaf0"));
        PAL.put('L', LIME); PAL.put('l', Px.rgb("#aabe5a"));
        PAL.put('c', PINK); PAL.put('C', Px.rgb("#be4b5f"));
        PAL.put('g', GREEN); PAL.put('G', Px.rgb("#6ea03c"));
        PAL.put('e', ORANGE); PAL.put('E', Px.rgb("#cd731e"));
        PAL.put('r', BRICK); PAL.put('y', YELLOW); PAL.put('t', TEAL);
        PAL.put('b', Px.rgb("#5078af")); PAL.put('B', Px.rgb("#375587"));
        PAL.put('n', Px.rgb("#c4a878")); PAL.put('N', Px.rgb("#967a55"));
        PAL.put('s', Px.rgb("#787882")); PAL.put('S', Px.rgb("#50505c")); PAL.put('k', Px.rgb("#3c3c46"));
        PAL.put('m', Px.rgb("#96553c")); PAL.put('M', Px.rgb("#6e3c28"));
        PAL.put('u', Px.rgb("#4682c8")); PAL.put('U', Px.rgb("#2d5f9b"));
        PAL.put('p', Px.rgb("#a06ebe")); PAL.put('P', Px.rgb("#785096"));

        // dipotong dari aset pakaian pemain
        GARMENTS.put("outfit_gaun", new String[]{
                "........oooo.....ooooo.......", ".....oooLLLoo...ooLLLooo.....", "....occoLLLocooocoLLLocco....",
                "...occcoLLLLocccoLLLLoccco...", "...occcoLLLLocccoLLLLoccco...", "..occccoLLLLLocoLLLLLocccco..",
                "..occccoLLLLLLoLLLLLLocccco..", "..occccoLLLLLLLLLLLLLocccco..", "...ooccoLLLLLLoLLLLLLoccoo...",
                "....ooooLLLLLLLLLLLLLoooo....", ".......oLLLLLLoLLLLLLo.......", "......oLLLLLLLLLLLLLLLo......",
                "......oLLLLLLLLLLLLLLLo......", "......oLLLLLLLLLLLLLLLo......", "......oLLLLLLLLLLLLLLLo......",
                ".....oLLLLLLLLLLLLLLLLLo.....", ".....oLLooLooLLLLLLLLLLo.....", ".....oLocooccoLLLLLLLLLo.....",
                "....oLLocccccoLLLLLLLLLLo....", "....oLLocccccoLLLLLLLLLLo....", "....oLLLocccoLLLLLLLLLLLoo...",
                "...oLLLLLocoLLLLLLLLLLLLLo...", "...oLLLLLLoLLLLLLLLLLLLLLo...", "..oLLLLLLLLLLLLLLLLLLLLLLLo..",
                "..oLLLLLLLLLLLLLLLLLLLLLLLo..", ".ooLLLLoooooLLLLLoooooLLLLoo.", "oocoooocccccooooocccccoooocco",
                ".occccccooocccccccooocccccco.", "..oooooo...ooooooo...oooooo.."});
        GARMENTS.put("outfit_kaos", new String[]{
                "........ooooooooooo........", ".....oooorotttttoroooo.....", "...ooggggorotttoroggggoo...",
                "..oggggggorrooorroggggggo..", ".oggggggggorrrrroggggggggo.", ".ogggggggggooooogggggggggo.",
                "oggggogggggggggggggggoggggo", "oggggogggggggggggggggoggggo", "oggggogggggggggggggggoggggo",
                "oggggogggggggogggggggoggggo", "oggggogggggggggggggggoggggo", "oooooogggggggogggggggoooooo",
                "orrrroggggogooogoggggorrrro", "ooooooggggogooogoggggoooooo", ".....ogggggggogggggggo.....",
                ".....ogggggggggggggggo.....", ".....ogggggggogggggggo.....", ".....ogggggggggggggggo.....",
                ".....ogggggggggggggggo.....", ".....ogggggggggggggggo.....", ".....ogggggggggggggggo.....",
                ".....ogggggggggggggggo.....", ".....ogggggggggggggggo.....", ".....ogggggggggggggggo.....",
                ".....ooooooooooooooooo.....", ".....orrrrrrrrrrrrrrro.....", ".....ooooooooooooooooo.....",
                ".....ogggggggggggggggo.....", ".....ooooooooooooooooo....."});
        GARMENTS.put("outfit_kemeja_hati", new String[]{
                "........ooooooooooo..........",
                ".....ooooLLLcccLooooo........",
                "...ooLLLLLcccLLLLLoo.........",
                "..oLLLLLLLcccLLLLLLLLo.......",
                ".oLLLLLLLLLoooLLLLLLLLLo.....",
                "oLLLLLLLLLLLcoLLLLLLLLLLo....",
                "oLLLLLLLLLLLcoLLLLLLLLLLo....",
                "oLLLLLLLLLLLcoLLLLLLLLLLo....",
                "oLLLLLLLLLLLcoLLLLLLLLLLo....",
                "oLLLLLLLLLLLcoLLLLLLLLLLo....",
                "oLLLLLLLLLLLcoLLLLLLLLLLo....",
                "oooooLLLLLLLcoLLLLLoooooo....",
                "occccLLLLLLLcoLLLLLccccco....",
                "oooooLLLLLLLcoLLLLLoooooo....",
                ".....oLLLLLLcoLLLLLo.........",
                ".....oLLLLLLcoLLLLLo.........",
                ".....oLLLLLLcoLLLLLo.........",
                ".....oLLLLLLcoLLLLLo.........",
                ".....oLLLLLLcoLLLLLo.........",
                ".....oLLLLLLcoLLLLLo.........",
                ".....oLLLLLLcoLLLLLo.........",
                ".....oLLLLLLcoLLLLLo.........",
                ".....oLLLLLLcoLLLLLo.........",
                ".....oLLLLLLcoLLLLLo.........",
                ".....oLLLLLLcoLLLLLo.........",
                ".....oooooooooooooooo........",
                ".....oLLLLLLLLLLLLLLo........",
                ".....oooooooooooooooo........",
                "............................."});
        GARMENTS.put("outfit_jersey", new String[]{
                ".....ooooooooooooo.....", "...oooeoyyyyyyyoeooo...", ".ooeeoooyeeyeyyoooeeoo.",
                "oeeoeeoyoyyeyyoyoeeoeeo", ".oeoeeoooooyoooooeeoeo.", ".ooeoeeoeoyoyoeoeeoeeo.",
                "..oeoeeeoooooooeeeoeo..", "..oeoeeeeeeeeeeeeeoeo..", "..oeoeeeeeeeeeeeeeoeo..",
                "..oeoeeeeeeeeeeeeeoeo..", "..oeoeeeeeoooeeeeeoeo..", "..ooeeeeoococooeeeeoo..",
                ".oeoeeoocccocccooeeoyo.", ".ooeeeoocccocccooeeeoo.", "ooeeeoccoooooooccoeeeoo",
                "oeeeeocccccocccccoeeeeo", "oeeeeocccccocccccoeeeeo", "oeeeeoooooooooooooeeeeo",
                "oeeeeocccccocccccoeeeeo", "oeeeeocccooooocccoeeeeo", "oeeeeocooccoccoocoeeeeo",
                "oeeeeeoocccocccooeeeeeo", "oeeeeeeocccocccoeeeeeeo", "oeeeeeeeoooooooeeeeeeeo",
                "oeeeeeeeeeeeeeeeeeeeeeo", "oeeeeeeeeeeeeeeeeeeeeeo", "ooooooooooooooooooooooo"});
        GARMENTS.put("outfit_tanktop", new String[]{
                "...ooooo.....ooooo...", "..occoyo.....oyocco..", "..occoyo.....oyocco..", "..occoyo.....oyocco..",
                "..occoyo.....oyocco..", "..occoyo.....oyocco..", "..occoyo.....oyocco..", "..occoyo.....oyocco..",
                ".occccoyo...oyocccco.", ".occccoyyoooyyocccco.", ".occcccooyyyooccccco.", ".occcccccoooccccccco.",
                ".occccccccccccccccco.", ".occccccccccccccccco.", ".occccccccccccccccco.", ".occccccccccccccccco.",
                ".occccccccccccccccco.", ".occccccccccccccccco.", ".occccccccccccccccco.", ".occccccccccccccccco.",
                ".occccccccccccccccco.", ".occccccccccccccccco.", ".occccccccccccccccco.", "occccccccccccccccccco",
                "occccccccccccccccccco", "ooocccccccccccccccooo", "oyyoooooocccooooooyyo", ".oooyyyyyoooyyyyyooo.",
                "....oooooo.oooooo...."});

        // ikon 16x16
        ICONS.put("outfit_gaun", new String[]{
                "................", "...oooo..oooo...", "..occcooooccco..", ".occcccooccccco.", ".occccoLLocccco.",
                "..oooLLLLLLooo..", "....oLLoLLLo....", "....oLLLLLLo....", "...oLLLLLLLLo...", "...oLcLcLLLLo...",
                "..oLLcccLLLLLo..", "..oLLLcLLLLLLo..", ".oLLLLLLLLLLLLo.", ".occcccccccccco.", "..oooooooooooo..",
                "................"});
        ICONS.put("outfit_kemeja_hati", new String[]{
                "................",
                "....oooooooo....",
                ".ooLLLcccLLLoo..",
                "oLLLLLcccLLLLLo.",
                "oLLLLLLoooLLLLLL",
                "oLLLLLLLLcLLLLLL",
                "oLLLLLLLcoLLLLLL",
                "oLLLLLLLcoLLLLLL",
                "oLLLLLLLcoLLLLLL",
                "oLLLLLLLcoLLLLLL",
                "oLLLLLLLcoLLLLLL",
                "oLLLLLLLcoLLLLLL",
                "oLLLLLLcoLLLLLo.",
                "..oooooooooooo..",
                "................",
                "................"});
        ICONS.put("outfit_kaos", new String[]{
                "................", "....oooooooo....", "..ooorttttrooo..", ".ogggorrrrogggo.", "oggggggooggggggo",
                "oggggggggggggggo", "oooogggoogggoooo", "orrrogoooogorrro", "oooogggoogggoooo", "...oggggggggo...",
                "...oggggggggo...", "...oggggggggo...", "...oooooooooo...", "...orrrrrrrro...", "...oooooooooo...",
                "................"});
        ICONS.put("outfit_jersey", new String[]{
                "................", "...oooooooooo...", "..oeoyyyyyyoeo..", ".oeeooyyyyooeeo.", ".oeeeooooooeeeo.",
                "..oeeeeeeeeeeo..", "..oeeeooooeeeo..", "..oeeocoocoeeo..", "..oeoccooccoeo..", "..oeooooooooeo..",
                "..oeoccooccoeo..", "..oeeocoocoeeo..", "..oeeeooooeeeo..", "..oeeeeeeeeeeo..", "..oooooooooooo..",
                "................"});
        ICONS.put("outfit_tanktop", new String[]{
                "................", "...ooo....ooo...", "...oco....oco...", "...oco....oco...", "..occoyooyocco..",
                "..occcoyyoccco..", "..occccoocccco..", "..occcccccccco..", "..occcccccccco..", "..occcccccccco..",
                "..occcccccccco..", "..occcccccccco..", ".occcccccccccco.", ".oyyooooooooyyo.", "..oooyyyyyyooo..",
                "................"});
        ICONS.put("hat_pet", new String[]{
                "................", "................", "................", ".....oooooo.....", "....ouuuuuuo....",
                "...ouuwuuuuuo...", "...ouuuuuuuuo...", "...oUUUUUUUUoooo", "...oooooooooUUUo", "...........oooo.",
                "................", "................", "................", "................", "................",
                "................"});
        ICONS.put("hat_kupluk", new String[]{
                "................", "................", ".......oo.......", "......occo......", ".....oooooo.....",
                "....occccccco...", "...occcccccccco.", "...occcccccccco.", "...oCCCCCCCCCCo.", "...owwwwwwwwwwo.",
                "...oCCCCCCCCCCo.", "...oooooooooooo.", "................", "................", "................",
                "................"});
        ICONS.put("hat_bucket", new String[]{
                "................", "................", "................", ".....oooooo.....", "....onnnnnno....",
                "....onnnnnno....", "....oNNNNNNo....", "..oonnnnnnnnoo..", ".onnnnnnnnnnnno.", ".oNNNNNNNNNNNNo.",
                "..oooooooooooo..", "................", "................", "................", "................",
                "................"});
        ICONS.put("pants_jeans", new String[]{
                "................", "...oooooooooo...", "...oBBBBBBBBo...", "...obbbbybbbo...", "...obbbbobbbo...",
                "...obbbo.obbbo..", "...obbbo.obbbo..", "...obbbo.obbbo..", "...obbbo.obbbo..", "...obbbo.obbbo..",
                "...obbbo.obbbo..", "...oBBBo.oBBBo..", "...ooooo.ooooo..", "................", "................",
                "................"});
        ICONS.put("pants_pendek", new String[]{
                "................", "................", "...oooooooooo...", "...oyyyyyyyyo...", "...oeeeeoeeeeo..",
                "...oeeeeoeeeeo..", "...oeeeooeeeeo..", "...oeeeooeeeeo..", "...oyeeoooeeyo..", "...ooooo.ooooo..",
                "................", "................", "................", "................", "................",
                "................"});
        ICONS.put("pants_jogger", new String[]{
                "................", "...oooooooooo...", "...owwwwwwwwo...", "...osssssssso...", "...osssosssso...",
                "...ossso.osssso.", "...ossso.ossso..", "...osSso.osSso..", "...ossso.ossso..", "...ossso.ossso..",
                "...ossso.ossso..", "...owwwo.owwwo..", "...ooooo.ooooo..", "................", "................",
                "................"});
        ICONS.put("pants_rok", new String[]{
                "................", "................", "....oooooooo....", "....oPPPPPPo....", "...oppppppppo...",
                "...opPppPppPo...", "..oppPppPppPpo..", "..oppPppPppPpo..", ".opppPppPppPppo.", ".opPPPPPPPPPPpo.",
                ".oooooooooooooo.", "................", "................", "................", "................",
                "................"});
        ICONS.put("pants_kain", new String[]{
                "................", "...oooooooooo...", "...oNNNNNNNNo...", "...onnnnonnno...", "...onnnnonnno...",
                "...onnno.onnno..", "...onnno.onnno..", "...onnno.onnno..", "...onnno.onnno..", "...onnno.onnno..",
                "...onnno.onnno..", "...oNNNo.oNNNo..", "...ooooo.ooooo..", "................", "................",
                "................"});
        ICONS.put("shoes_kets", new String[]{
                "................", "................", "................", "................", "................",
                "................", "..oooo....oooo..", "..owwuo...owwuo.", "..owuuoo..owuuoo", ".owuuuuuoowuuuuu",
                ".owwwwwwoowwwwww", ".ooooooooooooooo", "................", "................", "................",
                "................"});
        ICONS.put("shoes_bot", new String[]{
                "................", "................", "................", "...oooo...oooo..", "...ommo...ommo..",
                "...ommo...ommo..", "...ommo...ommo..", "...ommoo..ommoo.", "...ommmmo.ommmmo", "..oMmmmmooMmmmmo",
                "..oMMMMMMoMMMMMM", "..oooooooooooooo", "................", "................", "................",
                "................"});
    }

    // Sprite pakaian resolusi penuh dari aset pemain, atau null bila pakaian ini tidak punya
    public static synchronized Px garment(String id) {
        String[] rows = GARMENTS.get(id);
        if (rows == null) return null;
        return CACHE.computeIfAbsent("g:" + id, k -> build(rows));
    }

    public static boolean hasGarment(String id) { return GARMENTS.containsKey(id); }

    public static boolean hasIcon(String id) { return ICONS.containsKey(id); }

    // Ikon 16x16 lemari, atau null
    public static synchronized Px icon(String id) {
        String[] rows = ICONS.get(id);
        if (rows == null) return null;
        return CACHE.computeIfAbsent("i:" + id, k -> build(rows));
    }

    private static Px build(String[] rows) {
        int w = 0;
        for (String r : rows) w = Math.max(w, r.length());
        Px p = new Px(w, rows.length);
        p.stamp(rows, PAL, 0, 0);
        return p;
    }
}
