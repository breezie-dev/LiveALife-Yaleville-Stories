package yaleville.world;

import yaleville.assets.CharacterArt;
import yaleville.assets.InteriorArt;
import yaleville.assets.NatureArt;
import yaleville.assets.Pal;
import yaleville.assets.Px;
import yaleville.assets.Season;
import yaleville.assets.TerrainArt;
import yaleville.assets.TownArt;
import yaleville.model.Collection;
import yaleville.model.Catalog;
import yaleville.model.Game;

/*
 * Menyusun delapan lokasi Yaleville: Alun-alun, Taman, dan enam interior.
 * Peta dibangun ulang saat musim berganti atau dekorasi rumah bertambah.
 */ 
public final class MapFactory {
    private MapFactory() {}

    public static final int D = CharacterArt.DOWN, U = CharacterArt.UP;
    public static final int TILE = 16;
    public static final int HALL_DOOR_X = 320;
    public static final int HALL_DOOR_Y = 92;

    // alat bantu grid
    private static final class Grid {
        final char[][] c;

        Grid(int w, int h, char fill) {
            c = new char[h][w];
            for (char[] r : c) java.util.Arrays.fill(r, fill);
        }

        void rect(int x, int y, int w, int h, char t) {
            for (int j = y; j < y + h; j++) for (int i = x; i < x + w; i++) if (j >= 0 && i >= 0 && j < c.length && i < c[0].length) c[j][i] = t;
        }

        void ellipse(double cx, double cy, double rx, double ry, char t) {
            for (int j = 0; j < c.length; j++) for (int i = 0; i < c[0].length; i++) {
                double dx = (i + 0.5 - cx) / rx, dy = (j + 0.5 - cy) / ry;
                if (dx * dx + dy * dy <= 1) c[j][i] = t;
            }
        }

        void ring(double cx, double cy, double rx, double ry, double width, char t) {
            for (int j = 0; j < c.length; j++) for (int i = 0; i < c[0].length; i++) {
                double dx = (i + 0.5 - cx) / rx, dy = (j + 0.5 - cy) / ry;
                double d = Math.sqrt(dx * dx + dy * dy);
                if (Math.abs(d - 1) * Math.min(rx, ry) <= width / 2) c[j][i] = t;
            }
        }

        String[] rows() {
            String[] r = new String[c.length];
            for (int j = 0; j < c.length; j++) r[j] = new String(c[j]);
            return r;
        }
    }

    public static WorldMap build(String id, Game game) {
        int season = game.getSeason();
        switch (id) {
            case "park": return park(season);
            case "hall": return hall();
            case "home": return home(game);
            case "gym": return gym();
            case "library": return library();
            case "shop": return shop();
            case "rahma": return rahma();
            default: return square(season);
        }
    }

    // TOWN SQUARE (40x24)
    private static WorldMap square(int season) {
        final int CX = 320, CY = 200;

        Grid g = new Grid(40, 24, 'g');
        g.rect(2, 6, 36, 2, 'd');           // jalan utara (pintu gym & perpustakaan)
        g.rect(3, 15, 34, 2, 'd');          // jalan tengah (rumah, swalayan)
        g.rect(18, 6, 4, 18, 'd');          // jalan selatan ke taman
        g.rect(5, 15, 2, 9, 'd');           // ke rumah Bu Rahma
        g.rect(17, 16, 7, 1, 'd');
        Px ground = TerrainArt.render(g.rows(), season, 11);
        plaza(ground, season, CX, CY, 96, 74);
        WorldMap m = new WorldMap("square", ground, false);

        // bangunan
        building(m, season, "gym", 40, 6, "gym", "Gym Yaleville");
        Prop hall = m.add(new Prop("hall", TownArt.townHall(season), 240, -4));
        int hallDoorX = HALL_DOOR_X, hallDoorY = HALL_DOOR_Y;
        buildingCollision(m, 240, -4, 160, 104, hallDoorX, 54, 104, 14);
        hall.interact("door:hall", "Balai Desa");
        hall.reach = new int[]{hallDoorX - 14, hallDoorY - 10, 28, 16};
        m.exits.add(new Exit(hallDoorX - 14, hallDoorY, 28, 8, "hall", 160, 158, U, "Balai Desa"));
        building(m, season, "library", 472, 6, "library", "Perpustakaan");
        building(m, season, "home", 24, 150, "home", "Rumah Kamu");
        building(m, season, "shop", 504, 150, "shop", "Swalayan");
        building(m, season, "rahma", 40, 270, "rahma", "Rumah Bu Rahma");
        for (int[] wl : new int[][]{{63, 40}, {143, 40}, {495, 40}, {575, 40}, {45, 186}, {109, 186}, {521, 186}, {591, 186},
                {61, 306}, {125, 306}, {280, 70}, {372, 70}}) m.lights.add(Light.window(wl[0], wl[1], 16));

        // air mancur di tengah alun-alun
        Prop f = m.add(new Prop("fountain", TownArt.fountainBase(season), CX - 28, CY - 25));
        f.solidRel(2, 4, 52, 37).interact("fountain", "Lempar koin");
        m.water.add(new int[]{CX - 20, CY - 10, 40, 18});
        // lampu jalan
        for (int[] l : new int[][]{{232, 118}, {396, 118}, {232, 250}, {396, 250}, {150, 92}, {470, 92}, {150, 228}, {470, 228}}) {
            m.add(new Prop("lamp", TownArt.lampPost(), l[0], l[1])).solidRel(3, 34, 6, 5);
            m.lights.add(Light.lamp(l[0] + 6, l[1] + 9, 46));
        }
        // bangku
        m.add(new Prop("bench", TownArt.bench(false), 252, 250)).solidRel(0, 6, 32, 10).interact("bench", "Duduk santai");
        m.add(new Prop("bench", TownArt.bench(false), 356, 250)).solidRel(0, 6, 32, 10).interact("bench", "Duduk santai");
        // papan quest
        m.add(new Prop("board", TownArt.noticeBoard(), 404, 100)).solidRel(1, 22, 30, 10).interact("board", "Papan Quest");
        // pohon & semak (musiman)
        int[][] trees = {{168, -14}, {200, 2}, {404, -16}, {436, 0}, {-12, 40}, {-14, 100}, {606, 40}, {610, 96}, {610, 250},
                {604, 300}, {-14, 220}, {160, 300}, {200, 330}, {440, 330}, {400, 300}, {470, 340}, {-12, 330}, {140, 350}};
        for (int i = 0; i < trees.length; i++) tree(m, trees[i][0], trees[i][1], season, i);
        m.add(new Prop("pine", NatureArt.pine(season), 590, 330)).solidRel(9, 32, 6, 6);
        int[][] bushes = {{8, 128}, {140, 132}, {448, 132}, {604, 140}, {176, 236}, {430, 236}, {266, 290}, {356, 290}};
        for (int[] b : bushes) m.add(new Prop("bush", NatureArt.bush(season, b[0] % 3 == 0), b[0], b[1])).solidRel(3, 8, 14, 6);
        m.add(new Prop("flowers", NatureArt.flowerBed(season), 262, 106)).solidRel(0, 6, 32, 8);
        m.add(new Prop("flowers", NatureArt.flowerBed(season), 346, 106)).solidRel(0, 6, 32, 8);
        // dekorasi desa
        m.add(new Prop("well", TownArt.well(season), 200, 284)).solidRel(2, 20, 24, 12).interact("well", "Sumur desa");
        m.add(new Prop("mailbox", TownArt.mailbox(), 138, 214)).solidRel(3, 16, 6, 6).interact("mailbox", "Kotak surat");
        // Sisakan bukaan selebar satu segmen tepat di depan pintu Rumah Kamu.
        for (int i = 0; i < 4; i++) m.add(new Prop("fence", TownArt.fence(season), 4 + i * 16, 238)).solidRel(0, 8, 16, 5);
        m.add(new Prop("barrel", TownArt.barrel(), 484, 208)).solidRel(1, 10, 12, 7);
        m.add(new Prop("crate", TownArt.crate(1), 488, 222)).solidRel(0, 8, 16, 8);
        m.add(new Prop("crate", TownArt.crate(2), 620, 222)).solidRel(0, 8, 16, 8);
        m.add(new Prop("banner", TownArt.banner(false), 284, 286)).solidRel(4, 26, 4, 4);
        m.add(new Prop("banner", TownArt.banner(true), 344, 286)).solidRel(4, 26, 4, 4);
        m.add(new Prop("sign", TownArt.signpost("down"), 340, 334)).solidRel(9, 20, 6, 6).interact("sign_park", "Ke Taman");
        Prop mill = m.add(new Prop("windmill", TownArt.windmillTower(season), 528, 290));
        mill.solidRel(8, 44, 24, 18);
        m.add(new Prop("blades", new Px[]{TownArt.windmillBlades(0), TownArt.windmillBlades(1)}, 524, 280)).anim(2.2).baseline(356);
        m.add(new Prop("stump", NatureArt.stump(), 460, 300)).solidRel(3, 5, 10, 6);
        m.add(new Prop("rock", NatureArt.rock(1), 230, 340)).solidRel(1, 4, 12, 5);
        // tepi peta
        m.block(0, 0, 640, 6);

        // pintu keluar ke taman
        m.exits.add(new Exit(296, 378, 48, 6, "park", 256, 30, D, "Ke Taman"));
        m.spawnX = 320;
        m.spawnY = 150;
        m.spawnDir = D;
        // warga
        m.npcs.add(new NpcSpot("lurah", 320, 150, D, 0, null));
        m.npcs.add(new NpcSpot("tono", 430, 176, CharacterArt.LEFT, 28, "SWEEP"));
        m.npcs.add(new NpcSpot("lala", 262, 222, D, 36, null));
        m.npcs.add(new NpcSpot("cat", 164, 238, D, 0, null));
        return m;
    }

    // Alun-alun batu berbentuk elips halus dengan bingkai batu dan bayangan lembut. 
    private static void plaza(Px ground, int season, double cx, double cy, double rx, double ry) {
        Grid all = new Grid(40, 24, 's');
        Px stone = TerrainArt.render(all.rows(), season, 11);
        for (int y = 0; y < ground.h; y++) {
            for (int x = 0; x < ground.w; x++) {
                double dx = (x + 0.5 - cx) / rx, dy = (y + 0.5 - cy) / ry;
                double d = Math.sqrt(dx * dx + dy * dy);
                double edge = (1 - d) * Math.min(rx, ry);
                if (d <= 1) {
                    if (edge < 2) ground.set(x, y, Pal.STN1);
                    else if (edge < 3) ground.set(x, y, Pal.STN2);
                    else ground.set(x, y, stone.get(x, y));
                } else if (edge > -2 && y > cy) {
                    ground.set(x, y, Px.darker(ground.get(x, y), 0.18));
                }
            }
        }
    }

    private static void building(WorldMap m, int season, String kind, int x, int y, String target, String label) {
        Prop b = m.add(new Prop("bld_" + kind, TownArt.building(kind, season), x, y));
        // Collision dibagi menjadi sisi kiri, sisi kanan, dan dinding di atas pintu.
        // Area pintu sengaja dibiarkan terbuka agar pemain benar-benar masuk lewat ambang.
        TownArt.Spec s = TownArt.spec(kind);
        int doorCx = x + s.doorX() + 9;
        int doorY = y + s.h() - 4;
        buildingCollision(m, x, y, s.w(), s.h() + 8,
                doorCx, y + s.h() - 26, y + s.h() + 4, 10);
        b.interact("door:" + target, label);
        b.reach = new int[]{doorCx - 10, doorY - 7, 20, 15};
        m.exits.add(new Exit(doorCx - 8, doorY, 16, 8, target, 160, 158, U, label));
    }

    // Membuat collision bangunan dengan celah pintu yang benar-benar bisa dilalui. 
    private static void buildingCollision(WorldMap m, int x, int y, int w, int h,
                                           int doorCx, int doorTop, int bottom, int halfDoor) {
        int left = x + 4;
        int right = x + w - 4;
        int top = y + 4;
        int doorLeft = Math.max(left, doorCx - halfDoor);
        int doorRight = Math.min(right, doorCx + halfDoor);
        int floorBottom = Math.max(bottom, y + h);
        if (doorLeft > left) m.block(left, top, doorLeft - left, floorBottom - top);
        if (doorRight < right) m.block(doorRight, top, right - doorRight, floorBottom - top);
        if (doorTop > top) m.block(doorLeft, top, doorRight - doorLeft, doorTop - top);
    }

    private static void tree(WorldMap m, int x, int y, int season, int v) {
        Px t = NatureArt.tree(season, v % 2);
        m.add(new Prop("tree", t, x, y)).solidRel(12, 34, 8, 7);
    }

    // TAMAN (32x20)
    private static WorldMap park(int season) {
        Grid g = new Grid(32, 20, 'g');
        g.ring(11.5, 11.0, 8.5, 6.2, 1.6, 'd');  // jalur jalan sehat
        g.rect(15, 0, 3, 6, 'd');                // jalan masuk dari alun-alun
        g.rect(17, 4, 8, 2, 'd');
        g.rect(23, 4, 2, 10, 'd');
        g.ellipse(11.5, 11.0, 5.6, 3.6, 'w');    // kolam
        g.ellipse(25.0, 9.2, 4.6, 3.2, 'p');     // halaman gazebo
        WorldMap m = new WorldMap("park", TerrainArt.render(g.rows(), season, 23), false);
        m.water.add(new int[]{104, 128, 160, 96});
        m.block(156, 111, 56, 130);
        m.block(109, 126, 150, 100);
        m.block(93, 142, 182, 68);
        // Dekorasi kolam: teratai dan bebek hanya muncul saat air tidak membeku.
        if (season != Season.WINTER) {
            m.add(new Prop("lily", NatureArt.lilyPad(), 132, 168)).flat();
            m.add(new Prop("lily", NatureArt.lilyPad(), 214, 186)).flat();
        }
        m.add(new Prop("reeds", NatureArt.reeds(season), 96, 150)).solidRel(0, 10, 12, 6);
        m.add(new Prop("reeds", NatureArt.reeds(season), 262, 176)).solidRel(0, 10, 12, 6);
        m.add(new Prop("rock", NatureArt.rock(1), 250, 140)).solidRel(1, 4, 12, 5);
        m.add(new Prop("pond", new Px[]{new Px(1, 1)}, 150, 150)).interact("pond",
                season == Season.WINTER ? "Lihat danau beku" : "Lihat kolam").reachRel(-60, -40, 188, 132);
        // gazebo & area santai
        Prop gz = m.add(new Prop("gazebo", TownArt.gazebo(season), 368, 104));
        gz.solidRel(4, 12, 56, 46);
        m.add(new Prop("gazebo_c", new Px[]{new Px(1, 1)}, 400, 130)).interact("gazebo", "Istirahat di gazebo").reachRel(-30, -16, 60, 50);
        m.add(new Prop("bench", TownArt.bench(false), 40, 64)).solidRel(0, 6, 32, 10).interact("bench", "Duduk santai");
        m.add(new Prop("bench", TownArt.bench(false), 300, 268)).solidRel(0, 6, 32, 10).interact("bench", "Duduk santai");
        // jalur jalan sehat
        m.add(new Prop("sign_walk", TownArt.signpost("up"), 216, 66)).solidRel(9, 20, 6, 6).interact("walk", "Jalan santai di jalur");
        // festival musiman
        m.add(new Prop("festival", TownArt.festivalStall(season), 420, 228)).solidRel(2, 22, 44, 18).interact("festival", "Stan Festival");
        // gerobak bunga Mbak Wulan
        m.add(new Prop("cart", TownArt.flowerCart(season), 296, 40)).solidRel(2, 12, 30, 12).interact("cart", "Gerobak bunga");
        // lampu
        for (int[] l : new int[][]{{196, 40}, {290, 110}, {60, 250}, {330, 210}}) {
            m.add(new Prop("lamp", TownArt.lampPost(), l[0], l[1])).solidRel(3, 34, 6, 5);
            m.lights.add(Light.lamp(l[0] + 6, l[1] + 9, 44));
        }
        int[][] trees = {{-10, -10}, {30, -14}, {80, -6}, {130, -16}, {330, -12}, {380, -8}, {440, -14}, {480, 30}, {484, 120},
                {-14, 120}, {-10, 200}, {20, 270}, {120, 286}, {200, 280}, {380, 290}, {470, 300}, {480, 210}};
        for (int i = 0; i < trees.length; i++) tree(m, trees[i][0], trees[i][1], season, i + 3);
        int[][] bushes = {{60, 30}, {170, 40}, {330, 80}, {20, 170}, {440, 180}, {250, 300}};
        for (int[] b : bushes) m.add(new Prop("bush", NatureArt.bush(season, true), b[0], b[1])).solidRel(3, 8, 14, 6);
        m.add(new Prop("flowers", NatureArt.flowerBed(season), 140, 56)).solidRel(0, 6, 32, 8);
        m.add(new Prop("flowers", NatureArt.flowerBed(season), 330, 160)).solidRel(0, 6, 32, 8);
        m.add(new Prop("stump", NatureArt.stump(), 50, 140)).solidRel(3, 5, 10, 6);
        m.exits.add(new Exit(232, 0, 48, 6, "square", 320, 358, U, "Ke Alun-alun"));
        m.spawnX = 256;
        m.spawnY = 30;
        m.spawnDir = D;
        m.npcs.add(new NpcSpot("anto", 236, 92, D, 22, null));
        m.npcs.add(new NpcSpot("wulan", 318, 78, D, 14, null));
        if (season != Season.WINTER) {
            m.npcs.add(new NpcSpot("duck1", 150, 160, D, 0, null));
            m.npcs.add(new NpcSpot("duck2", 200, 176, D, 0, null));
        }
        return m;
    }

    // INTERIOR (20x11)
    private static WorldMap room(String id, char floor, int paper, String pattern, int seed) {
        Grid g = new Grid(20, 11, floor);
        Px ground = TerrainArt.render(g.rows(), 0, seed);
        InteriorArt.wall(ground, 0, 320, 48, paper, pattern);
        // tepi samping & bawah ruangan
        ground.rect(0, 48, 3, 128, Pal.WOOD0);
        ground.rect(317, 48, 3, 128, Pal.WOOD0);
        ground.rect(0, 172, 320, 4, Pal.WOOD0);
        ground.rect(144, 172, 32, 4, Px.rgb("#8a5a36"));
        WorldMap m = new WorldMap(id, ground, true);
        m.block(0, 0, 320, 54);
        m.block(0, 0, 6, 176);
        m.block(314, 0, 6, 176);
        m.block(0, 172, 144, 4);
        m.block(176, 172, 144, 4);
        m.add(new Prop("mat", InteriorArt.doormat(), 144, 164)).flat();
        m.exits.add(new Exit(144, 170, 32, 6, "square", 0, 0, D, "Keluar"));
        m.spawnX = 160;
        m.spawnY = 158;
        m.spawnDir = U;
        return m;
    }

    private static void wallItem(WorldMap m, String id, Px img, int x, int y) {
        m.add(new Prop(id, img, x, y)).baseline(40);
    }

    private static void sunWindows(WorldMap m, int... xs) {
        for (int x : xs) {
            wallItem(m, "window", InteriorArt.wallWindow(false), x, 10);
            m.lights.add(Light.sun(x + 14, 70, 34));
            m.lights.add(Light.window(x + 14, 22, 18));
        }
    }

    private static WorldMap home(Game game) {
        Collection c = game.getCollection();
        WorldMap m = room("home", 'f', Px.rgb("#f2d7b6"), "stripe", 31);
        sunWindows(m, 124);
        int blanket = Pal.BLU2;
        boolean comfy = game.getPlayer().getLevel() >= 5;
        m.add(new Prop("bed", InteriorArt.bed(blanket, c.isHomeDecorationVisible("f_selimut"), comfy), 12, 46)).solidRel(0, 4, 26, 32).interact("bed", "Tidur");
        m.add(new Prop("wardrobe", InteriorArt.wardrobe(), 46, 18)).solidRel(0, 30, 26, 12).interact("wardrobe", "Lemari pakaian");
        m.add(new Prop("shelf", InteriorArt.bookshelf(false, 3), 76, 26)).solidRel(0, 26, 26, 8).interact("shelf_home", "Rak buku");
        m.add(new Prop("desk", InteriorArt.desk(true, true), 270, 40)).solidRel(0, 6, 34, 16).interact("desk", "Meja kerja (jurnal)");
        m.add(new Prop("chair", InteriorArt.chair(), 280, 62)).solidRel(1, 10, 12, 6);
        m.lights.add(Light.lamp(298, 44, 26));
        m.add(new Prop("rug", InteriorArt.rug(52, 26, Px.rgb("#c86a50"), Px.rgb("#8a4436"), false), 134, 100)).flat();
        // perabot dasar: meja makan kecil, kursi, rak dinding, jam, keranjang cucian
        m.add(new Prop("table", InteriorArt.teaTable(), 196, 112)).solidRel(2, 6, 22, 14);
        m.add(new Prop("chair", InteriorArt.chair(), 180, 116)).solidRel(1, 10, 12, 6);
        m.add(new Prop("chair", InteriorArt.chair(), 222, 116)).solidRel(1, 10, 12, 6);
        wallItem(m, "clock", InteriorArt.wallClock(0), 256, 14);
        wallItem(m, "poster", InteriorArt.poster("heart"), 106, 6);
        m.add(new Prop("crate", yaleville.assets.TownArt.crate(1), 296, 156)).solidRel(0, 8, 16, 8);
        m.add(new Prop("armchair", InteriorArt.armchair(Pal.BLU2), 66, 116)).solidRel(0, 8, 20, 12);
        m.add(new Prop("plantd", InteriorArt.plant(1), 92, 150)).solidRel(3, 16, 10, 6);
        m.add(new Prop("rugbed", InteriorArt.rug(30, 16, Px.rgb("#e8d5b5"), Px.rgb("#b89a70"), false), 12, 86)).flat();
        // Dekorasi dapat dipindah dari panel Koleksi, tetapi setiap item dibatasi pada
        // jenis permukaan yang benar: lantai, dinding, meja, langit-langit, atau kasur.
        Catalog.HomeSpot plant = Catalog.homeDecorationSpot("f_tanaman", c.homeDecorationPosition("f_tanaman"));
        if (c.isHomeDecorationVisible("f_tanaman")) m.add(new Prop("plant", InteriorArt.plant(0), plant.x(), plant.y())).solidRel(3, 16, 10, 6);

        Catalog.HomeSpot rug = Catalog.homeDecorationSpot("f_karpet", c.homeDecorationPosition("f_karpet"));
        if (c.isHomeDecorationVisible("f_karpet")) m.add(new Prop("rug2", InteriorArt.rug(70, 36, Px.rgb("#e8b860"), Px.rgb("#c0463f"), true), rug.x(), rug.y())).flat();

        Catalog.HomeSpot lamp = Catalog.homeDecorationSpot("f_lampu", c.homeDecorationPosition("f_lampu"));
        if (c.isHomeDecorationVisible("f_lampu")) {
            m.add(new Prop("lamp", InteriorArt.standingLamp(), lamp.x(), lamp.y())).solidRel(2, 26, 8, 4);
            m.lights.add(Light.lamp(lamp.x() + 6, lamp.y() + 6, 34));
        }

        Catalog.HomeSpot painting = Catalog.homeDecorationSpot("f_lukisan", c.homeDecorationPosition("f_lukisan"));
        if (c.isHomeDecorationVisible("f_lukisan")) wallItem(m, "painting", InteriorArt.painting(0), painting.x(), painting.y());

        Catalog.HomeSpot aquarium = Catalog.homeDecorationSpot("f_akuarium", c.homeDecorationPosition("f_akuarium"));
        if (c.isHomeDecorationVisible("f_akuarium")) {
            m.add(new Prop("aquarium", new Px[]{InteriorArt.aquarium(0), InteriorArt.aquarium(1)}, aquarium.x(), aquarium.y())
                    .anim(1.2).solidRel(0, 18, 28, 12).interact("aquarium", "Akuarium"));
            m.lights.add(Light.always(aquarium.x() + 14, aquarium.y() + 10, 20, 0xFF80D0FF));
        }

        Catalog.HomeSpot gramophone = Catalog.homeDecorationSpot("f_gramofon", c.homeDecorationPosition("f_gramofon"));
        if (c.isHomeDecorationVisible("f_gramofon")) m.add(new Prop("gramophone", InteriorArt.gramophone(), gramophone.x(), gramophone.y())
                .solidRel(2, 16, 16, 10).interact("gramophone", "Gramofon"));

        Catalog.HomeSpot trophy = Catalog.homeDecorationSpot("f_rak_trofi", c.homeDecorationPosition("f_rak_trofi"));
        if (c.isHomeDecorationVisible("f_rak_trofi")) m.add(new Prop("trophy", InteriorArt.trophyShelf(), trophy.x(), trophy.y())
                .baseline(trophy.baseline()).solidRel(0, 22, 36, 8).interact("trophy", "Rak trofi"));

        Catalog.HomeSpot jar = Catalog.homeDecorationSpot("f_toples", c.homeDecorationPosition("f_toples"));
        if (c.isHomeDecorationVisible("f_toples")) m.add(new Prop("jar", InteriorArt.jar(), jar.x(), jar.y()).baseline(jar.baseline()));

        Catalog.HomeSpot rare = Catalog.homeDecorationSpot("f_rak_langka", c.homeDecorationPosition("f_rak_langka"));
        if (c.isHomeDecorationVisible("f_rak_langka")) m.add(new Prop("rare", InteriorArt.bookshelf(false, 9), rare.x(), rare.y())
                .solidRel(0, 26, 26, 8).interact("rare_books", "Rak buku langka"));

        Catalog.HomeSpot photo = Catalog.homeDecorationSpot("f_foto_lama", c.homeDecorationPosition("f_foto_lama"));
        if (c.isHomeDecorationVisible("f_foto_lama")) wallItem(m, "oldphoto", InteriorArt.oldPhoto(), photo.x(), photo.y());

        Catalog.HomeSpot vase = Catalog.homeDecorationSpot("f_vas_sakura", c.homeDecorationPosition("f_vas_sakura"));
        if (c.isHomeDecorationVisible("f_vas_sakura")) m.add(new Prop("vase", InteriorArt.vase(0), vase.x(), vase.y()).solidRel(2, 14, 10, 6));

        Catalog.HomeSpot lantern = Catalog.homeDecorationSpot("f_lentera", c.homeDecorationPosition("f_lentera"));
        if (c.isHomeDecorationVisible("f_lentera")) {
            m.add(new Prop("lantern", InteriorArt.paperLantern(), lantern.x(), lantern.y()).overhead());
            m.lights.add(Light.lamp(lantern.x() + 6, lantern.y() + 12, 24));
        }

        Catalog.HomeSpot basket = Catalog.homeDecorationSpot("f_keranjang_panen", c.homeDecorationPosition("f_keranjang_panen"));
        if (c.isHomeDecorationVisible("f_keranjang_panen")) m.add(new Prop("basket", InteriorArt.harvestBasket(), basket.x(), basket.y()).solidRel(1, 8, 18, 8));

        Catalog.HomeSpot pine = Catalog.homeDecorationSpot("f_cemara_mini", c.homeDecorationPosition("f_cemara_mini"));
        if (c.isHomeDecorationVisible("f_cemara_mini")) {
            m.add(new Prop("pine", InteriorArt.miniPine(), pine.x(), pine.y()).solidRel(4, 18, 8, 6));
            m.lights.add(Light.always(pine.x() + 8, pine.y() + 10, 16, 0xFFFFE080));
        }
        return m;
    }

    // Balai desa: ruang pertemuan dengan panggung kecil dan hiburan warga. 
    private static WorldMap hall() {
        WorldMap m = room("hall", 's', Px.rgb("#ead8bd"), "panel", 36);
        sunWindows(m, 72, 226);
        wallItem(m, "clock", InteriorArt.wallClock(0), 148, 12);
        wallItem(m, "banner", TownArt.banner(false), 24, 18);
        wallItem(m, "banner", TownArt.banner(true), 278, 18);
        m.add(new Prop("hall_rug", InteriorArt.rug(128, 54, Px.rgb("#b85b4d"), Px.rgb("#793a3b"), false), 96, 94)).flat();

        Prop stage = m.add(new Prop("hall_stage", hallStageArt(), 96, 30));
        // Seluruh siluet panggung (tirai, lantai, dan pagar depan) adalah penghalang solid.
        // Area interaksi ditempatkan di sisi penonton agar pemain tidak perlu naik ke panggung.
        stage.solidRel(2, 10, 124, 43)
                .interact("hall_show", "Menikmati hiburan warga (+5 energi)")
                .reachRel(16, 58, 96, 10);

        // Kursi penonton diletakkan di sisi kiri/kanan agar jalur pintu tetap lapang.
        for (int y : new int[]{112, 142}) {
            m.add(new Prop("hall_seat", InteriorArt.armchair(Pal.BLU2), 38, y)).solidRel(0, 8, 20, 12);
            m.add(new Prop("hall_seat", InteriorArt.armchair(Pal.PUR2), 262, y)).solidRel(0, 8, 20, 12);
        }
        m.add(new Prop("hall_plant", InteriorArt.plant(1), 12, 142)).solidRel(3, 16, 10, 6);
        m.add(new Prop("hall_plant", InteriorArt.plant(0), 298, 142)).solidRel(3, 16, 10, 6);
        m.lights.add(Light.lamp(58, 104, 34));
        m.lights.add(Light.lamp(262, 104, 34));
        m.lights.add(Light.always(160, 48, 48, 0xFFFFE2A0));

        // Balai Desa memakai warga baru dengan sprite orisinal; NPC lama tidak ditempatkan di sini.
        m.npcs.add(new NpcSpot("naya", 124, 116, D, 12, null));
        m.npcs.add(new NpcSpot("seno", 184, 116, D, 12, null));
        m.npcs.add(new NpcSpot("maya", 222, 132, D, 12, null));
        return m;
    }

    // Panggung pixel-art kecil untuk pertunjukan musik dan cerita warga. 
    private static Px hallStageArt() {
        Px p = new Px(128, 52);
        p.ellipse(64, 47, 60, 4, 0x55301E18);
        p.rect(2, 12, 124, 31, Pal.RED0);
        p.rect(8, 15, 112, 26, Pal.RED2);
        for (int x = 12; x < 120; x += 12) {
            p.rect(x, 16, 4, 24, (x / 12) % 2 == 0 ? Pal.RED3 : Pal.RED1);
            p.set(x + 1, 18, Pal.RED4);
        }
        p.rect(4, 38, 120, 9, Pal.WOOD0);
        p.rect(8, 40, 112, 5, Pal.WOOD3);
        p.hline(8, 119, 40, Pal.WOOD5);
        // Pagar pembatas rendah di tepi panggung: dua tiang ujung dan palang horizontal.
        p.rect(3, 31, 5, 13, Pal.WOOD0);
        p.rect(120, 31, 5, 13, Pal.WOOD0);
        p.rect(5, 33, 118, 3, Pal.WOOD2);
        p.hline(5, 122, 33, Pal.WOOD5);
        p.hline(5, 122, 36, Pal.WOOD0);
        for (int x = 12; x < 120; x += 18) {
            p.rect(x, 32, 3, 10, Pal.WOOD0);
            p.vline(x + 1, 33, 40, Pal.WOOD5);
        }
        // mikrofon di tengah panggung
        p.vline(63, 20, 38, Pal.INK2);
        p.hline(59, 67, 38, Pal.INK2);
        p.ellipse(63, 18, 4, 5, Pal.GOLD3);
        p.vline(63, 15, 20, Pal.CREAM);
        p.selout(0.45);
        return p;
    }

    private static WorldMap gym() {
        WorldMap m = room("gym", 'r', Px.rgb("#b9c6cf"), "panel", 41);
        wallItem(m, "mirror", InteriorArt.mirror(), 140, 10);
        wallItem(m, "poster", InteriorArt.poster("gym"), 40, 14);
        wallItem(m, "poster", InteriorArt.poster("heart"), 262, 14);
        wallItem(m, "clock", InteriorArt.wallClock(0), 196, 14);
        Px[] tm = {InteriorArt.treadmill(0), InteriorArt.treadmill(1)};
        m.add(new Prop("treadmill", tm, 16, 40)).solidRel(2, 4, 20, 30).interact("treadmill", "Treadmill (-25 energi)").reachRel(0, 4, 24, 34);
        m.add(new Prop("treadmill2", tm, 46, 40)).solidRel(2, 4, 20, 30).interact("treadmill", "Treadmill (-25 energi)").reachRel(0, 4, 24, 34);
        m.add(new Prop("dumbbell", InteriorArt.dumbbellRack(), 92, 44)).solidRel(1, 2, 32, 22).interact("dumbbell", "Angkat dumbel (-20 energi)");
        m.add(new Prop("bench", InteriorArt.benchPress(), 92, 112)).solidRel(1, 3, 34, 27).interact("dumbbell", "Bench press (-20 energi)");
        m.add(new Prop("bag", new Px[]{InteriorArt.punchingBag(0), InteriorArt.punchingBag(1)}, 220, 42)).anim(1.5).solidRel(3, 6, 11, 29).interact("punch", "Samsak tinju (-20 energi)");
        m.add(new Prop("mat", InteriorArt.yogaMat(Pal.PINK), 252, 92)).flat().interact("yoga", "Yoga (-15 energi)").reachRel(0, 0, 16, 34);
        m.add(new Prop("mat2", InteriorArt.yogaMat(Pal.WAT3), 274, 92)).flat().interact("yoga", "Yoga (-15 energi)").reachRel(0, 0, 16, 34);
        m.add(new Prop("cooler", InteriorArt.waterCooler(), 296, 28)).solidRel(1, 2, 12, 27).interact("cooler", "Minum air");
        m.add(new Prop("plant", InteriorArt.plant(0), 12, 150)).solidRel(3, 16, 10, 6);
        for (int x : new int[]{60, 160, 260}) m.lights.add(Light.always(x, 20, 40, 0xFFF0F4FF));
        m.add(new Prop("bench2", InteriorArt.benchPress(), 184, 128)).solidRel(1, 3, 34, 27).interact("dumbbell", "Bench press (-20 energi)");
        m.add(new Prop("rack2", InteriorArt.dumbbellRack(), 176, 44)).solidRel(1, 2, 32, 22).interact("dumbbell", "Angkat dumbel (-20 energi)");
        m.add(new Prop("rugmat", InteriorArt.rug(60, 40, Px.rgb("#4a5a6a"), Px.rgb("#36424e"), false), 236, 128)).flat();
        m.add(new Prop("cooler2", InteriorArt.plant(1), 296, 150)).solidRel(3, 16, 10, 6);
        m.add(new Prop("barrel", yaleville.assets.TownArt.barrel(), 70, 150)).solidRel(1, 10, 12, 7);
        wallItem(m, "poster", InteriorArt.poster("read"), 96, 14);
        m.npcs.add(new NpcSpot("bayu", 176, 112, D, 18, null));
        return m;
    }

    private static WorldMap library() {
        WorldMap m = room("library", 'q', Px.rgb("#bcc9a8"), "diamond", 51);
        for (int i = 0; i < 3; i++) m.add(new Prop("bigshelf", InteriorArt.bookshelf(true, 10 + i), 8 + i * 34, 6)).solidRel(0, 36, 32, 10).interact("bigshelf", "Baca pengetahuan (-5 energi)");
        for (int i = 0; i < 2; i++) m.add(new Prop("bigshelf", InteriorArt.bookshelf(true, 20 + i), 244 + i * 34, 6)).solidRel(0, 36, 32, 10).interact("bigshelf", "Baca pengetahuan (-5 energi)");
        sunWindows(m, 146);
        wallItem(m, "poster", InteriorArt.poster("read"), 120, 16);
        wallItem(m, "clock", InteriorArt.wallClock(0), 208, 14);
        m.add(new Prop("table1", InteriorArt.readingTable(true), 20, 96)).solidRel(0, 6, 44, 20).interact("study", "Belajar 1 jam (-15 energi)");
        m.add(new Prop("chair", InteriorArt.chair(), 36, 116)).solidRel(1, 2, 12, 16);
        m.add(new Prop("table2", InteriorArt.readingTable(false), 20, 140)).solidRel(0, 6, 44, 19).interact("study", "Belajar 1 jam (-15 energi)");
        m.add(new Prop("desk", InteriorArt.desk(true, true), 226, 96)).solidRel(0, 6, 34, 20).interact("study", "Belajar 1 jam (-15 energi)");
        m.lights.add(Light.lamp(42, 98, 28));
        m.lights.add(Light.lamp(254, 98, 28));
        m.add(new Prop("globe", InteriorArt.globe(), 280, 128)).solidRel(1, 3, 14, 22).interact("research", "Sudut riset");
        m.add(new Prop("telescope", InteriorArt.telescope(), 298, 132)).solidRel(2, 4, 14, 24).interact("research", "Sudut riset");
        m.add(new Prop("armchair", InteriorArt.armchair(Pal.GRN2), 132, 94)).solidRel(0, 2, 20, 20);
        m.add(new Prop("rug", InteriorArt.rug(60, 30, Px.rgb("#6a8a5a"), Px.rgb("#3e5a3a"), false), 136, 116)).flat();
        m.add(new Prop("plant", InteriorArt.plant(0), 200, 40)).solidRel(2, 4, 12, 19);
        // rak tengah (lorong buku) & sudut baca
        m.add(new Prop("shelfmid", InteriorArt.bookshelf(false, 31), 96, 92)).solidRel(0, 4, 26, 30).interact("bigshelf", "Baca pengetahuan (-5 energi)");
        m.add(new Prop("shelfmid2", InteriorArt.bookshelf(false, 32), 196, 132)).solidRel(0, 4, 26, 30).interact("bigshelf", "Baca pengetahuan (-5 energi)");
        m.add(new Prop("lamp", InteriorArt.standingLamp(), 84, 136)).solidRel(2, 4, 8, 28);
        m.lights.add(Light.lamp(90, 142, 30));
        m.add(new Prop("armchair2", InteriorArt.armchair(Pal.RED2), 180, 94)).solidRel(0, 2, 20, 20);
        m.add(new Prop("chair2", InteriorArt.chair(), 236, 120)).solidRel(1, 2, 12, 16);
        m.add(new Prop("plant2", InteriorArt.plant(1), 300, 150)).solidRel(2, 4, 12, 19);
        m.npcs.add(new NpcSpot("dina", 164, 82, D, 10, null));
        return m;
    }

    private static WorldMap shop() {
        WorldMap m = room("shop", 't', Px.rgb("#e2b08a"), "brick", 61);
        m.add(new Prop("shelf1", InteriorArt.potionShelf(false), 12, 8)).solidRel(0, 36, 32, 8).interact("shop", "Belanja");
        m.add(new Prop("shelf2", InteriorArt.potionShelf(true), 46, 8)).solidRel(0, 36, 32, 8).interact("shop", "Belanja");
        m.add(new Prop("fridge", InteriorArt.fridge(), 82, 14)).solidRel(0, 30, 22, 10).interact("shop", "Belanja");
        wallItem(m, "menu", InteriorArt.menuBoard(), 146, 12);
        wallItem(m, "catalog", InteriorArt.catalogBoard(), 284, 14);
        m.add(new Prop("catalog_hit", new Px[]{new Px(1, 1)}, 296, 52)).interact("catalog", "Katalog dekorasi").reachRel(-14, -4, 30, 14);
        m.add(new Prop("counter", InteriorArt.counter(96), 112, 62)).solidRel(0, 4, 96, 20).interact("shop", "Belanja").reachRel(0, 4, 96, 30);
        m.add(new Prop("rack", InteriorArt.clothesRack(), 240, 58)).solidRel(0, 24, 34, 10).interact("boutique", "Butik pakaian");
        m.add(new Prop("crate", yaleville.assets.TownArt.crate(3), 20, 130)).solidRel(0, 8, 16, 8);
        m.add(new Prop("crate", yaleville.assets.TownArt.crate(2), 38, 136)).solidRel(0, 8, 16, 8);
        m.add(new Prop("barrel", yaleville.assets.TownArt.barrel(), 286, 140)).solidRel(1, 10, 12, 7);
        m.add(new Prop("plant", InteriorArt.plant(0), 220, 40)).solidRel(3, 16, 10, 6);
        // rak tengah, meja makan pelanggan, karung & keranjang
        m.add(new Prop("shelf3", InteriorArt.potionShelf(true), 190, 112)).solidRel(0, 36, 32, 8).interact("shop", "Belanja");
        m.add(new Prop("table", InteriorArt.teaTable(), 70, 110)).solidRel(2, 6, 22, 14);
        m.add(new Prop("chair", InteriorArt.chair(), 54, 114)).solidRel(1, 10, 12, 6);
        m.add(new Prop("chair", InteriorArt.chair(), 96, 114)).solidRel(1, 10, 12, 6);
        m.add(new Prop("basket", InteriorArt.harvestBasket(), 240, 150)).solidRel(1, 8, 18, 8);
        m.add(new Prop("crate", yaleville.assets.TownArt.crate(1), 262, 150)).solidRel(0, 8, 16, 8);
        m.add(new Prop("rugshop", InteriorArt.rug(40, 20, Px.rgb("#c0463f"), Px.rgb("#8a2e2a"), false), 140, 150)).flat();
        m.lights.add(Light.lamp(160, 30, 50));
        m.lights.add(Light.lamp(60, 90, 30));
        m.npcs.add(new NpcSpot("sari", 160, 60, D, 0, null));
        return m;
    }

    private static WorldMap rahma() {
        WorldMap m = room("rahma", 'f', Px.rgb("#d8c2dc"), "dots", 71);
        sunWindows(m, 60);
        wallItem(m, "photo", InteriorArt.familyPhoto(), 150, 12);
        m.add(new Prop("photo_hit", new Px[]{new Px(1, 1)}, 160, 52)).interact("photo", "Foto keluarga").reachRel(-12, -4, 24, 12);
        wallItem(m, "clock", InteriorArt.wallClock(0), 120, 16);
        m.add(new Prop("sewing", InteriorArt.sewingTable(), 14, 52)).solidRel(0, 8, 32, 18).interact("sewing", "Mesin jahit");
        m.add(new Prop("fabric", InteriorArt.fabricRolls(), 96, 28)).solidRel(0, 18, 22, 8);
        m.add(new Prop("cupboard", InteriorArt.cupboard(), 280, 20)).solidRel(0, 26, 28, 10).interact("cupboard", "Lemari piring");
        m.add(new Prop("fire", new Px[]{InteriorArt.fireplace(0), InteriorArt.fireplace(1)}, 200, 18)).anim(4).solidRel(0, 24, 36, 10).interact("fireplace", "Perapian");
        m.lights.add(Light.fire(218, 46, 52));
        m.add(new Prop("rocking", InteriorArt.rockingChair(), 240, 70)).solidRel(2, 12, 16, 10).interact("rocking", "Kursi goyang");
        m.add(new Prop("tea", InteriorArt.teaTable(), 200, 108)).solidRel(2, 6, 22, 14).interact("tea", "Minum teh");
        m.add(new Prop("rug", InteriorArt.rug(70, 34, Px.rgb("#b48ac8"), Px.rgb("#7a5a8e"), true), 120, 100)).flat();
        m.add(new Prop("catbed", InteriorArt.catBed(), 40, 136)).solidRel(0, 4, 20, 8);
        m.add(new Prop("plant", InteriorArt.plant(0), 290, 140)).solidRel(3, 16, 10, 6);
        // ruang jahit & kenangan: rak kain, lemari buku, lampu, lukisan, keranjang benang
        m.add(new Prop("fabric2", InteriorArt.fabricRolls(), 60, 128)).solidRel(0, 18, 22, 8);
        m.add(new Prop("shelf", InteriorArt.bookshelf(false, 41), 250, 22)).solidRel(0, 26, 26, 8).interact("cupboard", "Lemari kenangan");
        m.add(new Prop("lamp", InteriorArt.standingLamp(), 266, 96)).solidRel(2, 26, 8, 4);
        m.lights.add(Light.lamp(272, 102, 32));
        wallItem(m, "painting", InteriorArt.painting(1), 30, 14);
        m.add(new Prop("vase", InteriorArt.vase(2), 102, 150)).solidRel(2, 14, 10, 6);
        m.add(new Prop("chairr", InteriorArt.chair(), 182, 112)).solidRel(1, 10, 12, 6);
        m.add(new Prop("basketr", InteriorArt.harvestBasket(), 14, 150)).solidRel(1, 8, 18, 8);
        m.npcs.add(new NpcSpot("rahma", 150, 92, D, 12, null));
        m.npcs.add(new NpcSpot("cat", 50, 140, D, 0, null));
        return m;
    }

    // Titik muncul di alun-alun saat keluar dari sebuah interior (1 tile di depan pintu, menghadap selatan). 
    public static double[] outsideOf(String interior) {
        switch (interior) {
            case "gym": return new double[]{105, 100};
            case "library": return new double[]{537, 100};
            case "home": return new double[]{81, 246};
            case "shop": return new double[]{561, 246};
            case "rahma": return new double[]{97, 366};
            case "hall": return new double[]{HALL_DOOR_X, HALL_DOOR_Y + TILE};
            default: return new double[]{320, 150};
        }
    }
}