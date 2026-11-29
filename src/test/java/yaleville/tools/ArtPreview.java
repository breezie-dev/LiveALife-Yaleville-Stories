package yaleville.tools;

import java.awt.image.BufferedImage;
import java.io.File;

import javax.imageio.ImageIO;

import yaleville.assets.CastLooks;
import yaleville.assets.CharacterArt;
import yaleville.assets.Look;
import yaleville.assets.Px;

// Alat pratinjau: menyimpan lembar sprite karakter & potret ke PNG
public final class ArtPreview {
    public static void main(String[] args) throws Exception {
        String out = args.length > 0 ? args[0] : "preview";
        new File(out).mkdirs();
        String[] ids = {"nara", "arka", "lurah", "bayu", "sari", "dina", "rahma", "anto", "tono", "lala", "wulan", "naya", "seno", "maya"};
        // lembar sprite: baris = karakter, kolom = arah x frame
        Px sheet = new Px(4 * 5 * 18, ids.length * 26);
        sheet.rect(0, 0, sheet.w, sheet.h, Px.rgb("#7fae5a"));
        for (int i = 0; i < ids.length; i++) {
            Px[][] f = CharacterArt.frames(CastLooks.of(ids[i]));
            for (int d = 0; d < 4; d++) for (int k = 0; k < 5; k++) sheet.draw(f[d][k], (d * 5 + k) * 18 + 1, i * 26 + 1);
        }
        save(sheet.scale(4), out + "/sprites.png");
        Px por = new Px(5 * 34, ids.length * 34);
        por.rect(0, 0, por.w, por.h, Px.rgb("#e9d7b3"));
        for (int i = 0; i < ids.length; i++) {
            Look l = CastLooks.of(ids[i]);
            CharacterArt.Face[] fs = CharacterArt.Face.values();
            for (int k = 0; k < fs.length; k++) por.draw(CharacterArt.portrait(l, fs[k], false, false), k * 34 + 1, i * 34 + 1);
        }
        save(por.scale(4), out + "/portraits.png");
    }

    public static void save(Px p, String file) throws Exception {
        BufferedImage img = new BufferedImage(p.w, p.h, BufferedImage.TYPE_INT_ARGB);
        img.setRGB(0, 0, p.w, p.h, p.p, 0, p.w);
        ImageIO.write(img, "png", new File(file));
    }
}
