package yaleville.tools;

import java.util.ArrayList;
import java.util.List;

import yaleville.assets.IconArt;
import yaleville.assets.InteriorArt;
import yaleville.assets.NatureArt;
import yaleville.assets.Pal;
import yaleville.assets.Px;
import yaleville.assets.TerrainArt;
import yaleville.assets.TownArt;

// Pratinjau properti, bangunan, ikon, dan medan
public final class PropPreview {
    public static void main(String[] a) throws Exception {
        String out = a[0];
        List<Px> ps = new ArrayList<>();
        for (int s = 0; s < 4; s++) { ps.add(NatureArt.tree(s, 0)); ps.add(NatureArt.tree(s, 1)); ps.add(NatureArt.pine(s)); ps.add(NatureArt.bush(s, true)); ps.add(NatureArt.flowerBed(s)); }
        ps.add(NatureArt.rock(0)); ps.add(NatureArt.rock(1)); ps.add(NatureArt.stump()); ps.add(NatureArt.reeds(1)); ps.add(NatureArt.lilyPad());
        for (String k : new String[]{"gym", "library", "home", "shop", "rahma"}) ps.add(TownArt.building(k, 1));
        ps.add(TownArt.building("home", 3));
        ps.add(TownArt.townHall(1)); ps.add(TownArt.lampPost()); ps.add(TownArt.bench(false)); ps.add(TownArt.fountainBase(1));
        ps.add(TownArt.noticeBoard()); ps.add(TownArt.well(1)); ps.add(TownArt.barrel()); ps.add(TownArt.crate(1)); ps.add(TownArt.mailbox());
        ps.add(TownArt.fence(1)); ps.add(TownArt.signpost("down")); ps.add(TownArt.banner(false)); ps.add(TownArt.banner(true));
        ps.add(TownArt.windmillTower(1)); ps.add(TownArt.windmillBlades(0)); ps.add(TownArt.bridge()); ps.add(TownArt.gazebo(1));
        for (int s = 0; s < 4; s++) ps.add(TownArt.festivalStall(s));
        ps.add(TownArt.flowerCart(1)); ps.add(TownArt.cat(0, Px.rgb("#e8a050"))); ps.add(TownArt.duck(0)); ps.add(TownArt.broom());
        ps.add(InteriorArt.wallWindow(false)); ps.add(InteriorArt.bed(Pal.BLU2, false, false)); ps.add(InteriorArt.bed(Pal.BLU2, true, true));
        ps.add(InteriorArt.wardrobe()); ps.add(InteriorArt.bookshelf(false, 1)); ps.add(InteriorArt.bookshelf(true, 2)); ps.add(InteriorArt.desk(true, true));
        ps.add(InteriorArt.chair()); ps.add(InteriorArt.rug(48, 28, Pal.RED3, Pal.GOLD2, true)); ps.add(InteriorArt.painting(0)); ps.add(InteriorArt.plant(0));
        ps.add(InteriorArt.standingLamp()); ps.add(InteriorArt.aquarium(0)); ps.add(InteriorArt.gramophone()); ps.add(InteriorArt.trophyShelf());
        ps.add(InteriorArt.vase(0)); ps.add(InteriorArt.paperLantern()); ps.add(InteriorArt.harvestBasket()); ps.add(InteriorArt.miniPine());
        ps.add(InteriorArt.jar()); ps.add(InteriorArt.oldPhoto()); ps.add(InteriorArt.treadmill(0)); ps.add(InteriorArt.dumbbellRack());
        ps.add(InteriorArt.benchPress()); ps.add(InteriorArt.punchingBag(0)); ps.add(InteriorArt.yogaMat(Pal.PINK)); ps.add(InteriorArt.mirror());
        ps.add(InteriorArt.waterCooler()); ps.add(InteriorArt.poster("gym")); ps.add(InteriorArt.readingTable(true)); ps.add(InteriorArt.globe());
        ps.add(InteriorArt.telescope()); ps.add(InteriorArt.armchair(Pal.RED2)); ps.add(InteriorArt.counter(64)); ps.add(InteriorArt.potionShelf(false));
        ps.add(InteriorArt.potionShelf(true)); ps.add(InteriorArt.fridge()); ps.add(InteriorArt.menuBoard()); ps.add(InteriorArt.clothesRack());
        ps.add(InteriorArt.catalogBoard()); ps.add(InteriorArt.sewingTable()); ps.add(InteriorArt.familyPhoto()); ps.add(InteriorArt.rockingChair());
        ps.add(InteriorArt.teaTable()); ps.add(InteriorArt.catBed()); ps.add(InteriorArt.cupboard()); ps.add(InteriorArt.wallClock(0));
        ps.add(InteriorArt.fabricRolls()); ps.add(InteriorArt.fireplace(0));
        int W = 640, x = 2, y = 2, rowH = 0;
        Px sheet = new Px(W, 900);
        sheet.rect(0, 0, W, 900, Px.rgb("#8fbf6a"));
        for (Px p : ps) {
            if (x + p.w > W) { x = 2; y += rowH + 3; rowH = 0; }
            sheet.draw(p, x, y);
            x += p.w + 3;
            rowH = Math.max(rowH, p.h);
        }
        ArtPreview.save(sheet.crop(0, 0, W, y + rowH + 4).scale(2), out + "/props.png");
        String[] ids = {"coin", "energy", "xp", "heart", "heart_empty", "streak", "quest", "bag", "trophy", "map", "profile", "menu", "sound", "mute",
                "sun", "sunrise", "sunset", "moon", "knowledge", "lock", "check", "close", "gift", "talk", "door", "leaf", "star", "save", "clock", "arrow_r",
                "nasi_goreng", "roti", "apel", "air", "energy_snack", "energy_potion", "lucky_charm", "wisdom_book", "community_pass", "kompas_warisan",
                "b_teladan", "b_komunitas", "b_explorer", "b_trofi", "hat_jerami", "hat_baret", "hat_bintang", "jacket_denim", "jacket_komunitas",
                "bag_selempang", "bag_penjelajah", "outfit_olahraga", "outfit_batik", "outfit_legenda", "outfit_festival", "title", "frame", "effect", "research", "furniture"};
        Px ic = new Px(ids.length * 18, 18);
        ic.rect(0, 0, ic.w, 18, Pal.UI_PAPER);
        for (int i = 0; i < ids.length; i++) ic.draw(IconArt.get(ids[i]), i * 18 + 1, 1);
        ArtPreview.save(ic.scale(3), out + "/icons.png");
        String[] grid = {
                "gggggggggggggggggggg",
                "gggggddddddggggggggg",
                "ggggddddddddggwwwggg",
                "gggggddsssssgwwwwwgg",
                "ggggggdsssssgwwwwwgg",
                "ggggggdsssssggwwwggg",
                "ggggggddddddgggggggg",
                "gggggggggggggggggggg"};
        Px t = new Px(320 * 2 + 4, 128 * 2 + 4);
        for (int s = 0; s < 4; s++) t.draw(TerrainArt.render(grid, s, 3), (s % 2) * 324, (s / 2) * 132);
        ArtPreview.save(t.scale(2), out + "/terrain.png");
    }
}
