package yaleville.assets;

import java.util.HashMap;
import java.util.Map;

/*
 * Ikon pixel 12x12 (UI) dan 16x16 (barang, kosmetik, lencana) yang digambar dari templat ASCII.
 * Huruf palet: o=garis tepi, w=putih, k=krem, y/Y=kuning/emas tua, r/R=merah, g/G=hijau, b/B=biru,
 * p=ungu, n/N=cokelat, s/S=abu, c=pink, e=oranye, l=biru muda, d=cokelat gelap
 */
public final class IconArt {
    private IconArt() {}

    private static final Map<Character, Integer> PAL = new HashMap<>();
    private static final Map<String, String[]> SRC = new HashMap<>();
    private static final Map<String, Px> CACHE = new HashMap<>();

    static {
        PAL.put('o', Pal.INK); PAL.put('w', Pal.WHITE); PAL.put('k', Pal.CREAM2); PAL.put('K', Pal.CREAM3);
        PAL.put('y', Pal.GOLD3); PAL.put('Y', Pal.GOLD1); PAL.put('z', Pal.GOLD4);
        PAL.put('r', Pal.RED3); PAL.put('R', Pal.RED1); PAL.put('g', Pal.GRN4); PAL.put('G', Pal.GRN2);
        PAL.put('b', Pal.BLU3); PAL.put('B', Pal.BLU1); PAL.put('p', Pal.PUR3); PAL.put('P', Pal.PUR1);
        PAL.put('n', Pal.WOOD3); PAL.put('N', Pal.WOOD1); PAL.put('d', Pal.WOOD0);
        PAL.put('s', Pal.STN3); PAL.put('S', Pal.STN1); PAL.put('c', Pal.PINK); PAL.put('e', Px.rgb("#f08a2a"));
        PAL.put('l', Pal.WAT4); PAL.put('L', Pal.WAT2); PAL.put('m', Pal.GRN5); PAL.put('x', Px.rgb("#e8d0a0"));

        // ikon UI 12x12
        i("coin", "...oooooo...", "..oyyyyyyo..", ".oyzzyyyyYo.", "oyzyyoyyyyYo", "oyzyyoyyyyYo", "oyyyyoyyyyYo",
                "oyyyyoyyyyYo", "oyyyyoyyyyYo", "oyyyyyyyyYYo", ".oyyyyyyYYo.", "..oYYYYYYo..", "...oooooo...");
        i("energy", "......ooo...", ".....oyyo...", "....oyyo....", "...oyyo.....", "..oyyyyyoo..", ".oyyyyyyyo..",
                "..ooozyyo...", "....oyyo....", "...oyyo.....", "..oyyo......", "..oyo.......", "..oo........");
        i("xp", ".....oo.....", ".....oyo....", "....oyyo....", "oooooyyooooo", "oyyyyzyyyyyo", ".oyyyzyyyyo.",
                "..oyyyyyyo..", "..oyyyyyyo..", ".oyyyooyyyo.", ".oyyo..oyyo.", "oyyo....oyyo", "ooo......ooo");
        i("heart", "............", ".ooo...ooo..", "orrro.orrro.", "orwrrorrrrro", "orrrrrrrrrro", "orrrrrrrrrRo",
                ".orrrrrrrRo.", "..orrrrrRo..", "...orrrRo...", "....orRo....", ".....oo.....", "............");
        i("heart_empty", "............", ".ooo...ooo..", "o...o.o...o.", "o.........o.", "o..........o", "o..........o",
                ".o........o.", "..o......o..", "...o....o...", "....o..o....", ".....oo.....", "............");
        i("streak", ".....o......", "....oeo.....", "....oeeo....", "...oeeeo.o..", "..oeeyeeoeo.", "..oeeyyeeeo.",
                ".oeeyyyyeeo.", ".oeyyzzyyeo.", ".oeyzzzzyeo.", "..oeyzzyeo..", "...oeeeeo...", "....oooo....");
        i("quest", "..oooooooo..", ".okkkkkkkkoo", ".okooookkkoK", ".okkkkkkkko.", ".okoooookko.", ".okkkkkkkko.",
                ".okooookkko.", ".okkkkkkkko.", ".okkkkkrrko.", "ookkkkrRRko.", "oKkkkkkrrko.", ".oooooooooo.");
        i("bag", "....oooo....", "...oNNNNo...", "...oN..No...", ".oooooooooo.", "onnnnnnnnnNo", "onnnnyynnnNo",
                "onnnnyynnnNo", "onnnnnnnnnNo", "onnnnnnnnnNo", "onnnnnnnnnNo", ".oNNNNNNNNo.", "..oooooooo..");
        i("trophy", "oooooooooooo", "oYyyyyyyyyYo", "oyozyyyyyoYo", "oyozyyyyyoYo", ".oyzyyyyyYo.", "..oyyyyyYo..",
                "...oyyyYo...", "....oyYo....", "....oyYo....", "...oyyyYo...", "..oNNNNNNo..", "..oooooooo..");
        i("map", "o.ooo.ooo...", "okokkokkoo..", "okokkokkkoo.", "okkkkoggkko.", "okkgggggkko.", "okkgggrgkko.",
                "okkkgggkkko.", "okkkkkkbbko.", "okkkkkbbbko.", "oKkkkkkkkko.", "ooKKoKKoKKo.", "..oo.oo.oo..");
        i("profile", "....oooo....", "...ocwwco...", "..ocwwwwco..", "..owwwwwwo..", "..owwwwwwo..", "...owwwwo...",
                "....oooo....", "..oobbbboo..", ".obbbbbbbbo.", "obbbbbbbbbbo", "obbbbbbbbbbo", "oooooooooooo");
        i("menu", "............", ".oooooooooo.", ".okkkkkkkko.", ".oooooooooo.", "............", ".oooooooooo.",
                ".okkkkkkkko.", ".oooooooooo.", "............", ".oooooooooo.", ".okkkkkkkko.", ".oooooooooo.");
        i("sound", "......o.....", ".....oo...o.", "....oko..o..", "ooooKko.o...", "okkkKko....o", "okkkKko.oo.o",
                "okkkKko....o", "ooooKko.o...", "....oko..o..", ".....oo...o.", "......o.....", "............");
        i("mute", "......o.....", ".....oo.....", "....oko.....", "ooooKko.....", "okkkKko.r..r", "okkkKko..rr.",
                "okkkKko..rr.", "ooooKko.r..r", "....oko.....", ".....oo.....", "......o.....", "............");
        i("sun", ".....yy.....", "..y..yy..y..", "...y....y...", "....oooo....", "y..oyyyyo..y", "yy.oyzyyo.yy",
                "...oyyyyo...", "....oooo....", "...y....y...", "..y..yy..y..", ".....yy.....", "............");
        i("sunrise", "............", "............", ".....yy.....", "..y......y..", "....oooo....", "...oyzyyo...",
                "y.oyyyyyyo.y", "..oyyyyyyo..", "oooooooooooo", "eeeeeeeeeeee", ".eeeeeeeeee.", "............");
        i("sunset", "............", "............", "............", "....oooo....", "...oeyyeo...", "..oeeyyeeo..",
                "e.oeeeeeeo.e", "oooooooooooo", "rrrrrrrrrrrr", ".pppppppppp.", "..pppppppp..", "............");
        i("moon", "....ooooo...", "...ozzzzzo..", "..ozzzoo.o..", ".ozzzo......", ".ozzo.....y.", ".ozzo......",
                ".ozzo....y..", ".ozzzo......", "..ozzzoo.o..", "...ozzzzzo..", "....ooooo...", "............");
        i("knowledge", "...oooooo...", "..oyyyyyyo..", ".oyzzyyyyyo.", ".oyzyyyyyyo.", ".oyyyyyyyyo.", ".oyyyyyyyyo.",
                "..oyyyyyyo..", "...oyyyyo...", "...oooooo...", "...osssso...", "...oooooo...", "....oSSo....");
        i("lock", "...oooooo...", "..oSSSSSSo..", "..oSo..oSo..", "..oSo..oSo..", ".oooooooooo.", ".oyyyyyyyyo.",
                ".oyyyooyyyo.", ".oyyyooyyyo.", ".oyyyyoyyyo.", ".oyyyyyyyyo.", ".oYYYYYYYYo.", ".oooooooooo.");
        i("check", "............", "..........oo", ".........ogo", "........ogo.", ".oo....ogo..", "ogo...ogo...",
                ".ogo.ogo....", "..ogogo.....", "...ogo......", "....o.......", "............", "............");
        i("close", "............", ".oo......oo.", "orro....orro", ".orro..orro.", "..orroorro..", "...orrrro...",
                "...orrrro...", "..orroorro..", ".orro..orro.", "orro....orro", ".oo......oo.", "............");
        i("gift", "..oo...oo...", ".orro.orro..", "..orrorro...", "oooooooooooo", "orrrrooorrro", "oooooooooooo",
                ".orrrrorrro.", ".orrrrorrro.", ".orrrrorrro.", ".orrrrorrro.", ".oRRRRoRRRo.", ".oooooooooo.");
        i("talk", "..oooooooo..", ".owwwwwwwwo.", "owwwwwwwwwwo", "owwoowwoowwo", "owwoowwoowwo", "owwwwwwwwwwo",
                ".owwwwwwwwo.", "..oowwwooo..", "....owo.....", "....oo......", "............", "............");
        i("door", "..oooooooo..", ".onnnnnnnno.", ".onNnnnnNno.", ".onNnnnnNno.", ".onnnnnnnno.", ".onNnnnnNno.",
                ".onNnnnyNno.", ".onnnnnnnno.", ".onNnnnnNno.", ".onNnnnnNno.", ".onnnnnnnno.", "oooooooooooo");
        i("leaf", "........ooo.", "......oogGo.", ".....ogggGo.", "....ogggggo.", "...ogggggGo.", "..ogggggGo..",
                "..ogggGGo...", ".oggGGoo....", ".oGGoo......", "oGoo........", "oo..........", "............");
        i("star", ".....oo.....", ".....oyo....", "....oyyo....", "oooooyyooooo", "oyyyyzyyyyyo", ".oyyyzyyyyo.",
                "..oyyyyyyo..", "..oyyyyyyo..", ".oyyyooyyyo.", ".oyyo..oyyo.", "oyyo....oyyo", "ooo......ooo");
        i("save", "oooooooooo..", "ossssssssoo.", "osowwwwosoSo", "osowwwwosoSo", "osowwwwosoSo", "osoooooososo",
                "ossssssssssO", "osooooooooso", "osokkkkkkoso", "osokkkkkkoso", "osokkkkkkoso", "oooooooooooo");
        i("clock", "...oooooo...", "..okkkkkko..", ".okkkokkkko.", "okkkkokkkkko", "okkkkokkkkko", "okkkkoooookko",
                "okkkkkkkkkko", "okkkkkkkkkko", ".okkkkkkkko.", "..okkkkkko..", "...oooooo...", "............");
        i("arrow_r", "............", ".....o......", ".....oo.....", ".....oyo....", "oooooo yo...".replace(' ', 'y'), "oyyyyyyyyo..",
                "oyyyyyyyyo..", "ooooooyyo...", ".....oyo....", ".....oo.....", ".....o......", "............");

        // barang 16x16
        i("nasi_goreng", "................", "......o.o.......", ".....o.o........", "................", "...oooooooooo...",
                "..oeeyeeyeeeeo..", ".oeyegeeeyreeeo.", ".oeeeyeeyeeyeeo.", "oooooooooooooooo", "okkkkkkkkkkkkkko",
                ".okkkkkkkkkkkko.", "..oKkkkkkkkkKo..", "...oKKKKKKKKo...", "....oooooooo....", "................", "................");
        i("roti", "................", "................", "................", "....oooooooo....", "...oyyyyyyyyo...",
                "..oyzyyzyyzyyo..", ".oyyyyyyyyyyyyo.", ".oyeyyeyyeyyeyo.", ".oeeeeeeeeeeeeo.", ".oeeeeeeeeeeeeo.",
                ".oYeeeeeeeeeeYo.", "..oYYYYYYYYYYo..", "...oooooooooo...", "................", "................", "................");
        i("apel", "................", ".......oo.......", "......oNo.oo....", "......oNoogGo...", "...oooooooGo....",
                "..orrrrrrrro....", ".orwrrrrrrrro...", ".orwrrrrrrrRo...", ".orrrrrrrrrRo...", ".orrrrrrrrrRo...",
                ".orrrrrrrrRRo...", "..orrrrrrRRo....", "...orRRRRRo.....", "....oooooo......", "................", "................");
        i("air", "................", "......oooo......", "......obbo......", ".....oooooo.....", "....olllllo.....",
                "....owlllLo.....", "....owlllLo.....", "....oBBBBBo.....", "....owlllLo.....", "....owlllLo.....",
                "....owlllLo.....", "....olllLLo.....", "....oooooo......", "................", "................", "................");
        i("energy_snack", "................", "................", "..oooooooooooo..", ".oyyYYYYYYYYyyo.", ".oyznnNnnNnnzyo.",
                ".oyynNnnNnnnyyo.", ".oyznnnNnnNnzyo.", ".oyyYYYYYYYYyyo.", "..oooooooooooo..", "................",
                "................", "................", "................", "................", "................", "................");
        i("energy_potion", "................", "......oooo......", "......onno......", "......oooo......", ".....oyyyyo.....",
                "....oyyyyyyo....", "...oyzyyyyyyo...", "...oyzyyeyyyo...", "...oyyyeeyyyo...", "...oyyeeyyyYo...",
                "...oyyyeyyyYo...", "....oyyyyyYo....", ".....oooooo.....", "................", "................", "................");
        i("lucky_charm", "................", "......oo........", ".....oggo.......", "..oo.oggo.oo....", ".oggoogGoogGo...",
                ".ogggoggogGGo...", "..ogggGGgGGo....", "...oggoGoggo....", "..oggoGGGoggo...", ".oggGo.o.oGGo...",
                ".oGGo.oNo.oGo...", "..oo..oNo..o....", "......oNo.......", "......oo........", "................", "................");
        i("wisdom_book", "................", "................", "..oooooooooooo..", ".oPpppppppppPPo.", ".oPpyyyyyyyppPo.",
                ".oPpyzzzzzyppPo.", ".oPpyyyyyyyppPo.", ".oPpppppppppPPo.", ".oPppppypppppPo.", ".oPppppppppppPo.",
                ".oPPPPPPPPPPPPo.", ".okkkkkkkkkkkko.", "..oooooooooooo..", "................", "................", "................");
        i("community_pass", "................", "................", ".oooooooooooooo.", ".oggggggggggggo.", ".ogwwwgggggggGo.",
                ".ogwcwgkkkkkgGo.", ".ogwwwgggggggGo.", ".ogggggkkkkggGo.", ".ogyyyyyyyyyyGo.", ".oGGGGGGGGGGGGo.",
                ".oooooooooooooo.", "................", "................", "................", "................", "................");
        i("kompas_warisan", "................", ".....oooooo.....", "....oyyyyyyo....", "...oyokkkkoyo...", "..oyokkrkkkoyo..",
                "..oykkkrRkkkyo..", "..oykkkrRkkkyo..", "..oykkkoskkkyo..", "..oykkksSkkkyo..", "..oyokkkskkoyo..",
                "...oyokkkkoyo...", "....oyyyyyyo....", ".....oooooo.....", "................", "................", "................");

        // lencana & koleksi
        i("b_teladan", "...oo....oo.....", "...orrooorro....", "....orrrrro.....", ".....orrro......", "....oooooooo....",
                "...oyyyyyyyyo...", "..oyzyyyyyyyyo..", "..oyyyyGyyyyyo..", "..oyyyGGGyyyyo..", "..oyyyyGyyyyYo..",
                "..oyyyyyyyyyYo..", "...oyyyyyyyYo...", "....oYYYYYYo....", ".....oooooo.....", "................", "................");
        i("b_komunitas", "................", "....oooooooo....", "...oggggggggo...", "..oggwwggwwggo..", "..oggwwggwwggo..",
                "..ogggggggggGo..", "..oggwwwwwwgGo..", "..ogggwwwwggGo..", "...oggggggGGo...", "....oggggGGo....",
                ".....ogggGo.....", "......oGGo......", ".......oo.......", "................", "................", "................");
        i("b_explorer", "...oo....oo.....", "...obbooobbo....", "....obbbbbo.....", ".....obbbo......", "....oooooooo....",
                "...osssssssso...", "..osswssssSsso..", "..ossssoSssSso..", "..ossssoSSsSso..", "..osssooosssSo..",
                "..osssssssssSo..", "...ossssssSSo...", "....oSSSSSSo....", ".....oooooo.....", "................", "................");
        i("b_trofi", "................", "oooooooooooooooo", "oYyyyyyyyyyyyyYo", "oyozzyyyyyyyyoyo", "oyozyyyycyyyyoyo",
                ".oyzyyyccyyyyYo.", "..oyyyyycyyyYo..", "...oyyyyyyyYo...", "....oyyyyyYo....", ".....oyyyYo.....",
                "......oyYo......", ".....oyyyYo.....", "...oNNNNNNNNo...", "...onnnyynnno...", "...oooooooooo...", "................");
        // kosmetik
        i("hat_jerami", "................", "................", "................", "......oooo......", ".....oyyyyo.....",
                "....oyzyyyyo....", "....oyyyyyyo....", "....orrrrrro....", "..oooyyyyyyooo..", ".oyyyyyyyyyyyyo.",
                "oyYyyyyyyyyyyYYo", ".ooYYYYYYYYYYoo.", "...oooooooooo...", "................", "................", "................");
        i("hat_baret", "................", "................", "........oo......", ".....ooooooo....", "...ooppppppPoo..",
                "..oppppppppppPo.", ".opppppppppppPo.", ".oPppppppppppPo.", "..oPPPPPPPPPPo..", "...oooooooooo...",
                "................", "................", "................", "................", "................", "................");
        i("hat_bintang", "................", ".......oo.......", "......owwo......", ".......oo.......", ".....oooooo.....",
                "....oyyyyyyo....", "...oyzyywyyyo...", "...oyyywwwyyo...", "...oyyyywyyyo...", "..oYYYYYYYYYYo..",
                "..oyYyYyYyYyYo..", "..oooooooooooo..", "................", "................", "................", "................");
        i("jacket_denim", "................", "....oo....oo....", "...oboooooobo...", "..obbokwwkobbo..", ".obbbokwwkobbbo.",
                ".obbBokwwkoBbbo.", ".obbBobkkboBbbo.", ".obbBobbbboBbbo.", ".oBboobbbbooBBo.", ".oBo.obbbbo.oBo.",
                ".oo..obbBbo..oo.", ".....oBBBBo.....", ".....oooooo.....", "................", "................", "................");
        i("jacket_komunitas", "................", "....oo....oo....", "...ogoooooogo...", "..oggokwwkoggo..", ".ogggokwwkogggo.",
                ".oggGokwwkoGggo.", ".oggGoggggoGggo.", ".oggGogyygoGggo.", ".oGgoogggg ooGGo.".replace(" ", ""), ".oGo.oggggo.oGo.",
                ".oo..oggGgo..oo.", ".....oGGGGo.....", ".....oooooo.....", "................", "................", "................");
        i("bag_selempang", "................", "..oo............", "..oNo...........", "...oNo..........", "....oNo.........",
                ".....oNo........", "......oooooooo..", ".....onnnnnnnNo.", ".....onnyynnnNo.", ".....onnnnnnnNo.",
                ".....onnnnnnnNo.", ".....oNNNNNNNNo.", "......oooooooo..", "................", "................", "................");
        i("bag_penjelajah", "................", ".....oooooo.....", "....oGGGGGGo....", "...ooooooooooo..", "..ogggggggggGo..",
                "..oggGGGGGggGo..", "..oggGyyyGggGo..", "..oggGGGGGggGo..", "..ogggggggggGo..", "..oggggggggggo..",
                "..oGoggggggoGo..", "..oGGGGGGGGGGo..", "...oooooooooo...", "................", "................", "................");
        i("outfit_olahraga", "................", "....oo....oo....", "...obooooooob...".replace("ob...", "obo.."), "..obbbwwwwbbbo..", ".obbbbwbbwbbbbo.",
                ".obwbbbbbbbbwbo.", ".obwbbbbbbbbwbo.", ".ooobbbbbbbbooo.", "...obbbbbbbbo...", "...obbbbbbbbo...",
                "...owwwwwwwwo...", "...oooooooooo...", "................", "................", "................", "................");
        i("outfit_batik", "................", "....oo....oo....", "...opoooooopo...", "..oppyppppyppo..", ".opypppypppypo..",
                ".oppppyppyppppo.", ".opyppppppppypo.", ".ooopypppypooo..", "...opppyppppo...", "...oyppppppyo...",
                "...opppyppppo...", "...oooooooooo...", "................", "................", "................", "................");
        i("outfit_legenda", "................", "....oo....oo....", "...obooooooobo..".substring(0, 16), "..obbbyyyybbbo..", ".obbbbyzybbbbbo.",
                ".obybbyyybbbybo.", ".obybbbbbbbbybo.", ".ooobbbyybbbooo.", "...obbbyybbbo...", "..orobbyybbobro.".substring(0, 16),
                "..orryyyyyyrro..", "..oooooooooooo..", "................", "................", "................", "................");
        i("outfit_festival", "................", "....oo....oo....", "...obbbbbbbo....", "..obbkkkkbbbo...", ".obbkkbbkkbbbo..", ".obbbbbbbbbbbbo.",
                ".obbbggggggbbbo.", ".obbbgyggggbbbo.", ".ooobggggggbooo.", "...obggggggbo...", "...obggggggbo...", "...ooGGGGGGoo...",
                "....oooooooo....", "................", "................", "................");
        // gelar, bingkai, efek, riset, furnitur (ikon generik)
        i("title", "................", "..oooooooooooo..", ".okkkkkkkkkkkko.", "oKokkkkkkkkkkoKo", "oKokooooookkkoKo",
                ".okkkkkkkkkkkko.", ".okooooooookkko.", ".okkkkkkkkkkkko.", ".okkkkkkkkkkkko.", "oKokkkkkkkrrkoKo",
                "oKokkkkkkrRRkoKo", ".okkkkkkkkrrkko.", "..oooooooooooo..", "................", "................", "................");
        i("frame", "................", "oooooooooooooooo", "oyYyYyYyYyYyYyYo", "oYoooooooooooo yo".replace(" ", ""), "oyollllllllllo Yo".replace(" ", ""),
                "oYollllllllllyo".replace("yo", "oyo").substring(0, 16), "oyolwllllgllloYo", "oYolllllgggllo yo".replace(" ", ""),
                "oyollllgggggloYo", "oYollggggggggo yo".replace(" ", ""), "oyoooooooooooo Yo".replace(" ", ""), "oYyYyYyYyYyYyYyo",
                "oooooooooooooooo", "................", "................", "................");
        i("effect", "................", ".......o........", "......oyo.......", "......oyo.......", "..oooozyzoooo...",
                "...oyyzzzyyo....", "....oyyzyyo.....", "....oyyoyyo..o..", "...oyo..oyo.oyo.", "...oo....oo..o..",
                "..o...........o.", ".oyo....o.....o.", "..o....oyo......", ".......oyo......", "........o.......", "................");
        i("research", "................", ".....oooooo.....", "....oKkkkkKo....", "....okyyyyko....", "....oKkkkkKo....",
                ".....okkkko.....", "....ooKkkKoo....", "...oglllllllo...", "..ogllwllllllo..", "..ollllllgllLo..",
                "..olllglllllLo..", "...oLLLLLLLLo...", "....oooooooo....", "................", "................", "................");
        i("furniture", "................", "................", "...oooooooooo...", "...onnnnnnnno...", "...onNNNNNNno...",
                "...onNnnnnNno...", "...onNNNNNNno...", "..oooooooooooo..", "..onnnnnnnnnno..", "..oNNNNNNNNNNo..",
                "..oNo......oNo..", "..oNo......oNo..", "..ooo......ooo..", "................", "................", "................");
    }

    private static void i(String id, String... rows) { 
        SRC.put(id, rows); 
        }

    public static boolean exists(String id) {
        return SRC.containsKey(id) || WardrobeArt.hasIcon(id) || furnitureIcon(id) != null;
    }

    // Skalakan sprite asli secara nearest-neighbour ke kanvas ikon 16x16 agar bentuk tetap pixel-art.
    private static Px fitDecorationIcon(Px source) {
        if (source == null) return null;
        Px out = new Px(16, 16);
        double scale = Math.min(16.0 / source.w, 16.0 / source.h);
        int dw = Math.max(1, Math.min(16, (int) Math.round(source.w * scale)));
        int dh = Math.max(1, Math.min(16, (int) Math.round(source.h * scale)));
        int ox = (16 - dw) / 2, oy = (16 - dh) / 2;
        for (int y = 0; y < dh; y++) for (int x = 0; x < dw; x++) {
            int sx = Math.min(source.w - 1, (int) (x * source.w / (double) dw));
            int sy = Math.min(source.h - 1, (int) (y * source.h / (double) dh));
            out.set(ox + x, oy + y, source.get(sx, sy));
        }
        return out;
    }

    /** Mengembalikan miniatur gambar dekorasi yang sama dengan sprite yang diletakkan di rumah. */
    private static Px furnitureIcon(String id) {
        if (id == null || !id.startsWith("f_")) return null;
        Px source = switch (id) {
            case "f_tanaman" -> InteriorArt.plant(0);
            case "f_karpet" -> InteriorArt.rug(54, 30, Px.rgb("#e8b860"), Px.rgb("#c0463f"), true);
            case "f_lampu" -> InteriorArt.standingLamp();
            case "f_lukisan" -> InteriorArt.painting(0);
            case "f_akuarium" -> InteriorArt.aquarium(0);
            case "f_gramofon" -> InteriorArt.gramophone();
            case "f_rak_trofi" -> InteriorArt.trophyShelf();
            case "f_selimut" -> InteriorArt.blanketIcon();
            case "f_toples" -> InteriorArt.jar();
            case "f_rak_langka" -> InteriorArt.bookshelf(false, 9);
            case "f_foto_lama" -> InteriorArt.oldPhoto();
            case "f_vas_sakura" -> InteriorArt.vase(0);
            case "f_lentera" -> InteriorArt.paperLantern();
            case "f_keranjang_panen" -> InteriorArt.harvestBasket();
            case "f_cemara_mini" -> InteriorArt.miniPine();
            default -> null;
        };
        return fitDecorationIcon(source);
    }

    // Ikon berdasarkan id
    public static synchronized Px get(String id) {
        return CACHE.computeIfAbsent(id, k -> {
            Px wardrobe = WardrobeArt.icon(k);
            if (wardrobe != null) return wardrobe;
            Px furniture = furnitureIcon(k);
            if (furniture != null) return furniture;
            String[] r = SRC.get(k);
            if (r == null) {
                if (k.startsWith("f_")) r = SRC.get("furniture");
                else if (k.startsWith("t_")) r = SRC.get("title");
                else if (k.startsWith("fr_")) r = SRC.get("frame");
                else if (k.startsWith("fx_")) r = SRC.get("effect");
                else if (k.startsWith("r_")) r = SRC.get("research");
                else r = SRC.get("star");
            }
            int w = 0;
            for (String s : r) w = Math.max(w, s.length());
            Px p = new Px(w, r.length);
            p.stamp(r, PAL, 0, 0);
            return p;
        });
    }
}
