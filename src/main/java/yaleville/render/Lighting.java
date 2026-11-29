package yaleville.render;

import java.util.HashMap;
import java.util.Map;

import yaleville.assets.Px;
import yaleville.world.Light;
import yaleville.world.WorldMap;

/*
 * Pencahayaan dinamis pagi–siang–sore–malam. Untuk setiap peta dan fase dibuat satu lapisan
 * cahaya (tint suasana + lubang terang dari lampu, jendela, api, dan berkas sinar matahari)
 * dengan dithering Bayer agar tetap bergaya pixel. Lapisan dihitung sekali lalu disimpan,
 * sehingga saat bermain cukup satu gambar per frame
 */
public final class Lighting {
    private Lighting() {}

    private static final int[][] BAYER = {{0, 8, 2, 10}, {12, 4, 14, 6}, {3, 11, 1, 9}, {15, 7, 13, 5}};
    private static final Map<String, Px> CACHE = new HashMap<>();

    // Warna & kekuatan tint per fase: luar ruangan dan dalam ruangan
    private static final int[] TINT = {0xFFFFC27A, 0xFFFFF4D0, 0xFFFF8436, 0xFF141838};
    private static final double[] OUT_A = {0.12, 0.0, 0.22, 0.56};
    private static final double[] IN_A = {0.06, 0.0, 0.13, 0.36};

    public static synchronized void clear() { 
        CACHE.clear(); 
    }

    public static synchronized void forget(WorldMap m) { 
        CACHE.keySet().removeIf(k -> k.startsWith(System.identityHashCode(m) + ":")); 
    }

    // Lapisan cahaya untuk peta pada fase tertentu
    public static synchronized Px overlay(WorldMap m, int slot) {
        String key = System.identityHashCode(m) + ":" + slot;
        if (CACHE.containsKey(key)) 
            return CACHE.get(key);
        Px p = build(m, slot);
        CACHE.put(key, p);
        return p;
    }

    private static Px build(WorldMap m, int slot) {
        int w = m.w, h = m.h;
        double baseA = (m.interior ? IN_A : OUT_A)[slot];
        int tint = TINT[slot];
        boolean anyLight = false;
        float[] lum = new float[w * h];
        float[] lr = new float[w * h], lg = new float[w * h], lb = new float[w * h];
        float[] sun = new float[w * h];
        for (Light l : m.lights) {
            double k;
            boolean isSun = l.day();
            if (isSun) k = slot == 3 ? 0 : new double[]{0.55, 0.75, 0.5}[slot];
            else if (l.night()) k = slot == 3 ? 1.0 : slot == 2 ? 0.45 : 0;
            else k = slot == 3 ? 1.0 : slot == 2 ? 0.7 : 0.4;
            if (k <= 0) continue;
            anyLight = true;
            int r = (int) Math.ceil(l.radius());
            int x0 = Math.max(0, (int) l.x() - r), x1 = Math.min(w - 1, (int) l.x() + r);
            int y0 = Math.max(0, (int) l.y() - r), y1 = Math.min(h - 1, (int) l.y() + r);
            float cr = ((l.color() >> 16) & 255) / 255f, cg = ((l.color() >> 8) & 255) / 255f, cb = (l.color() & 255) / 255f;
            for (int y = y0; y <= y1; y++) {
                for (int x = x0; x <= x1; x++) {
                    double dx = x - l.x(), dy = (y - l.y()) * (isSun ? 0.7 : 1.15);
                    double d = Math.sqrt(dx * dx + dy * dy) / l.radius();
                    if (d >= 1) continue;
                    float v = (float) (k * Math.pow(1 - d, 1.4));
                    int i = y * w + x;
                    if (isSun) sun[i] = Math.min(1, sun[i] + v);
                    else {
                        lum[i] += v;
                        lr[i] += cr * v;
                        lg[i] += cg * v;
                        lb[i] += cb * v;
                    }
                }
            }
        }
        if (baseA <= 0 && !anyLight) return null;
        Px p = new Px(w, h);
        float tr = ((tint >> 16) & 255) / 255f, tg = ((tint >> 8) & 255) / 255f, tb = (tint & 255) / 255f;
        double glowK = slot == 3 ? 0.30 : slot == 2 ? 0.18 : 0.10;
        for (int y = 0; y < h; y++) {
            for (int x = 0; x < w; x++) {
                int i = y * w + x;
                double th = (BAYER[y & 3][x & 3] + 0.5) / 16.0;
                double L = quant(Math.min(1, lum[i]), th);
                double S = quant(sun[i], th);
                double dark = baseA * (1 - L * 0.9);
                double glow = L * glowK + S * 0.22;
                double a = 1 - (1 - dark) * (1 - glow);
                if (a < 0.004) continue;
                double cr, cg, cb;
                double sumL = lum[i] > 0 ? lum[i] : 1;
                double gr = lum[i] > 0 ? lr[i] / sumL : 1, gg = lum[i] > 0 ? lg[i] / sumL : 0.96, gb = lum[i] > 0 ? lb[i] / sumL : 0.8;
                if (S > 0 && L == 0) { gr = 1; gg = 0.96; gb = 0.78; }
                cr = (tr * dark * (1 - glow) + gr * glow) / a;
                cg = (tg * dark * (1 - glow) + gg * glow) / a;
                cb = (tb * dark * (1 - glow) + gb * glow) / a;
                p.p[i] = ((int) Math.round(Math.min(1, a) * 255) << 24)
                        | ((int) Math.round(Math.min(1, cr) * 255) << 16)
                        | ((int) Math.round(Math.min(1, cg) * 255) << 8)
                        | (int) Math.round(Math.min(1, cb) * 255);
            }
        }
        return p;
    }

    // Kuantisasi 5 tingkat dengan dithering supaya cahaya tampak bertingkat khas pixel art
    private static double quant(double v, double th) {
        if (v <= 0) return 0;
        double steps = 5;
        double s = v * steps;
        int base = (int) s;
        return Math.min(1, (base + ((s - base) > th ? 1 : 0)) / steps);
    }
}
