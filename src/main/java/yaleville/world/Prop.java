package yaleville.world;

import yaleville.assets.Px;

/*
 * Objek statis di peta: gambar (bisa beranimasi), posisi, kotak tabrakan, dan interaksi.
 * Koordinat dalam piksel dunia; {@code baseline} dipakai untuk urutan gambar (y-sort).
 */
public final class Prop {
    public final String id;
    public final Px[] frames;
    public final int x, y;
    public double fps = 0;
    public int baseline;
    // Kotak tabrakan (absolut) atau null. 
    public int[] solid;
    // Lapisan datar (karpet, keset): digambar di bawah semua objek. 
    public boolean flat;
    // Digambar di atas semua objek (lampion gantung, dsb.). 
    public boolean overhead;
    public String interact;
    public String label;
    // Area interaksi tambahan (absolut). 
    public int[] reach;

    public Prop(String id, Px img, int x, int y) {
        this(id, new Px[]{img}, x, y);
    }

    public Prop(String id, Px[] frames, int x, int y) {
        this.id = id;
        this.frames = frames;
        this.x = x;
        this.y = y;
        this.baseline = y + frames[0].h;
    }

    public int w() { return frames[0].w; }
    public int h() { return frames[0].h; }

    // Kotak tabrakan relatif terhadap sudut kiri atas gambar. 
    public Prop solidRel(int rx, int ry, int rw, int rh) {
        solid = new int[]{x + rx, y + ry, rw, rh};
        return this;
    }

    // Kotak tabrakan = bagian bawah gambar setinggi h. 
    public Prop solidBottom(int h) { return solidRel(1, h() - h, w() - 2, h); }

    public Prop flat() { flat = true; baseline = Integer.MIN_VALUE / 2; return this; }
    public Prop overhead() { overhead = true; baseline = Integer.MAX_VALUE / 2; return this; }
    public Prop baseline(int b) { baseline = b; return this; }
    public Prop anim(double fps) { this.fps = fps; return this; }

    public Prop interact(String action, String label) {
        this.interact = action;
        this.label = label;
        return this;
    }

    public Prop reachRel(int rx, int ry, int rw, int rh) {
        reach = new int[]{x + rx, y + ry, rw, rh};
        return this;
    }

    public Px frame(double t) {
        if (frames.length == 1 || fps <= 0) return frames[0];
        return frames[(int) (t * fps) % frames.length];
    }

    // Titik tengah area interaksi. 
    public double cx() {
        int[] r = reach != null ? reach : solid != null ? solid : new int[]{x, y, w(), h()};
        return r[0] + r[2] / 2.0;
    }

    public double cy() {
        int[] r = reach != null ? reach : solid != null ? solid : new int[]{x, y, w(), h()};
        return r[1] + r[3] / 2.0;
    }

    // Jarak titik ke kotak interaksi. 
    public double distanceTo(double px, double py) {
        int[] r = reach != null ? reach : solid != null ? solid : new int[]{x, y, w(), h()};
        double dx = Math.max(Math.max(r[0] - px, 0), px - (r[0] + r[2]));
        double dy = Math.max(Math.max(r[1] - py, 0), py - (r[1] + r[3]));
        return Math.hypot(dx, dy);
    }
}
