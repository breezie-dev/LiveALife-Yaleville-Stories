package yaleville.tools;

import yaleville.assets.AppIcon;
import yaleville.assets.Px;

// Menulis ikon aplikasi (PNG berbagai ukuran) untuk dibuat menjadi berkas .ico
public final class IconExport {
    public static void main(String[] a) throws Exception {
        for (int s : new int[]{16, 24, 32, 48, 64, 128, 256}) {
            Px base = AppIcon.base();
            Px out;
            if (s >= 32) out = base.scale(s / 32);
            else {
                out = new Px(s, s);
                for (int y = 0; y < s; y++) for (int x = 0; x < s; x++) out.set(x, y, base.get(x * 32 / s, y * 32 / s));
            }
            ArtPreview.save(out, a[0] + "/icon-" + s + ".png");
        }
    }
}
