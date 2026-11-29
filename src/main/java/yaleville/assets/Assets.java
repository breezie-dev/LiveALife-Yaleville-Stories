package yaleville.assets;

import java.util.HashMap;
import java.util.Map;
import java.util.WeakHashMap;

import javafx.scene.image.Image;
import javafx.scene.image.PixelFormat;
import javafx.scene.image.WritableImage;

/*
 * Mengubah gambar pixel ({@link Px}) menjadi gambar JavaFX sekali saja,
 * menyimpan atlas huruf per warna, frame karakter, potret, dan ikon. Semua aset dibuat secara
 * prosedural di memori sehingga game tidak bergantung pada berkas luar dan berjalan offline
 */
public final class Assets {
    private Assets() {}

    private static final Map<Px, Image> IMAGES = new WeakHashMap<>();
    private static final Map<Integer, Image> FONT = new HashMap<>();
    private static final Map<Character, Integer> GLYPH_X = new HashMap<>();
    private static int atlasW;

    // Gambar JavaFX untuk sebuah Px
    public static Image img(Px p) {
        Image i = IMAGES.get(p);
        if (i == null) {
            WritableImage w = new WritableImage(Math.max(1, p.w), Math.max(1, p.h));
            w.getPixelWriter().setPixels(0, 0, p.w, p.h, PixelFormat.getIntArgbInstance(), p.p, 0, p.w);
            IMAGES.put(p, w);
            i = w;
        }
        return i;
    }

    public static Image icon(String id) { 
        return img(IconArt.get(id)); 
    }

    public static Image frame(Look look, int dir, int frame) { 
        return img(CharacterArt.frames(look)[dir][frame]); 
    }

    // atlas huruf
    private static void layoutAtlas() {
        if (atlasW > 0) return;
        int x = 0;
        for (char c : PixelFont.chars()) {
            GLYPH_X.put(c, x);
            x += PixelFont.glyph(c)[0].length + 1;
        }
        atlasW = x;
    }

    // Atlas huruf untuk satu warna (ARGB)
    public static Image font(int color) {
        Image a = FONT.get(color);
        if (a != null) return a;
        layoutAtlas();
        Px p = new Px(atlasW, PixelFont.HEIGHT);
        for (char c : PixelFont.chars()) {
            boolean[][] g = PixelFont.glyph(c);
            int gx = GLYPH_X.get(c);
            for (int y = 0; y < g.length; y++) 
                for (int x = 0; x < g[y].length; x++) 
                    if (g[y][x]) p.set(gx + x, y, color);
        }
        a = img(p);
        FONT.put(color, a);
        return a;
    }

    // Posisi x glyph dalam atlas
    public static int glyphX(char c) {
        layoutAtlas();
        Integer x = GLYPH_X.get(PixelFont.normalize(c));
        return x == null ? -1 : x;
    }
}
