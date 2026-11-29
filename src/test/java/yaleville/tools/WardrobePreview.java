package yaleville.tools;

import java.io.File;
import java.util.List;

import yaleville.assets.CastLooks;
import yaleville.assets.CharacterArt;
import yaleville.assets.IconArt;
import yaleville.assets.Px;
import yaleville.assets.WardrobeArt;
import yaleville.model.Catalog;
import yaleville.model.Collection;

public final class WardrobePreview {
    public static void main(String[] args) throws Exception {
        String out = args.length > 0 ? args[0] : "preview";
        new File(out).mkdirs();
        String[][] sets = {
                {},
                {"outfit_gaun"},
                {"outfit_kaos", "pants_jeans", "shoes_kets", "hat_pet"},
                {"outfit_jersey", "pants_pendek", "shoes_kets"},
                {"outfit_tanktop", "pants_rok", "hat_kupluk"},
                {"outfit_kaos", "pants_kain", "shoes_bot", "hat_bucket"},
                {"outfit_tanktop", "pants_jogger", "shoes_kets"},
                {"outfit_festival"},
        };
        String[] avatars = {"nara", "arka"};
        Px sheet = new Px(sets.length * 4 * 18 + 8, avatars.length * 28 + 4);
        sheet.rect(0, 0, sheet.w, sheet.h, Px.rgb("#9cc87a"));
        for (int a = 0; a < avatars.length; a++) {
            for (int s = 0; s < sets.length; s++) {
                Collection c = new Collection();
                for (String id : sets[s]) {
                    c.unlock(id);
                    c.equip(Catalog.get(id).category(), id);
                }
                Px[][] f = CharacterArt.frames(CastLooks.player(avatars[a], c));
                for (int d = 0; d < 4; d++) sheet.draw(f[d][d == 0 ? 0 : 1], s * 74 + d * 18 + 2, a * 28 + 2);
            }
        }
        ArtPreview.save(sheet.scale(5), out + "/wardrobe-sprites.png");

        List<Catalog.Def> defs = new java.util.ArrayList<>();
        for (Catalog.Category k : Catalog.Category.WARDROBE) 
            defs.addAll(Catalog.byCategory(k));
        Px icons = new Px(defs.size() * 18 + 2, 20);
        icons.rect(0, 0, icons.w, icons.h, Px.rgb("#f6e7c8"));
        for (int i = 0; i < defs.size(); i++) 
            icons.draw(IconArt.get(defs.get(i).id()), i * 18 + 2, 2);
        ArtPreview.save(icons.scale(4), out + "/wardrobe-icons.png");

        String[] g = {"outfit_gaun", "outfit_kaos", "outfit_jersey", "outfit_tanktop"};
        Px gs = new Px(4 * 34, 34);
        gs.rect(0, 0, gs.w, gs.h, Px.rgb("#fdf0bb"));
        for (int i = 0; i < g.length; i++) 
            gs.draw(WardrobeArt.garment(g[i]), i * 34 + 2, 2);
        ArtPreview.save(gs.scale(4), out + "/garments.png");
    }
}
