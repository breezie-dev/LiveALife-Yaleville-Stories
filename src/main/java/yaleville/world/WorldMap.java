package yaleville.world;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;

import yaleville.assets.Px;

// Satu peta (lokasi): tanah, objek, pintu keluar, cahaya, warga, dan tabrakan. 
public final class WorldMap {
    public static final int NAV = 8;

    public final String id;
    public final int w, h;
    public final boolean interior;
    public final Px ground;
    public final List<Prop> props = new ArrayList<>();
    public final List<Exit> exits = new ArrayList<>();
    public final List<Light> lights = new ArrayList<>();
    public final List<NpcSpot> npcs = new ArrayList<>();
    // Kotak tabrakan tambahan (dinding, air, tepi peta). 
    public final List<int[]> blocks = new ArrayList<>();
    public double spawnX, spawnY;
    public int spawnDir;
    // Area air (untuk kilau beranimasi). 
    public final List<int[]> water = new ArrayList<>();
    private boolean[][] nav;

    public WorldMap(String id, Px ground, boolean interior) {
        this.id = id;
        this.ground = ground;
        this.w = ground.w;
        this.h = ground.h;
        this.interior = interior;
    }

    public Prop add(Prop p) {
        props.add(p);
        return p;
    }

    public void block(int x, int y, int bw, int bh) { blocks.add(new int[]{x, y, bw, bh}); }

    // Apakah kotak kaki (x0,y0,x1,y1) bertabrakan? 
    public boolean blocked(double x0, double y0, double x1, double y1) {
        if (x0 < 0 || y0 < 0 || x1 > w || y1 > h) return true;
        for (int[] b : blocks) if (overlap(b, x0, y0, x1, y1)) return true;
        for (Prop p : props) if (p.solid != null && overlap(p.solid, x0, y0, x1, y1)) return true;
        return false;
    }

    private static boolean overlap(int[] r, double x0, double y0, double x1, double y1) {
        // Toleransi sub-piksel mencegah nilai floating-point seperti 296.0000000002
        // dianggap menembus collider saat kaki pemain tepat menyentuh sisi objek.
        final double epsilon = 1e-6;
        return x1 > r[0] + epsilon && x0 < r[0] + r[2] - epsilon
                && y1 > r[1] + epsilon && y0 < r[1] + r[3] - epsilon;
    }

    // Kotak kaki standar untuk karakter di titik (x, y). 
    public boolean blockedAt(double x, double y) { return blocked(x - 4, y - 3, x + 4, y + 1); }

    // navigasi (klik untuk berjalan)
    public void buildNav() {
        int nw = w / NAV, nh = h / NAV;
        nav = new boolean[nh][nw];
        for (int j = 0; j < nh; j++) for (int i = 0; i < nw; i++) nav[j][i] = !blockedAt(i * NAV + NAV / 2.0, j * NAV + NAV / 2.0 + 2);
    }

    public boolean walkableCell(int i, int j) {
        return nav != null && j >= 0 && i >= 0 && j < nav.length && i < nav[0].length && nav[j][i];
    }

    // Jalur BFS dari (sx,sy) ke (tx,ty); null bila tidak terjangkau. Titik akhir = sel terdekat yang bisa dilalui. 
    public List<double[]> findPath(double sx, double sy, double tx, double ty) {
        if (nav == null) buildNav();
        int nw = nav[0].length, nh = nav.length;
        int si = clamp((int) (sx / NAV), nw), sj = clamp((int) ((sy - 2) / NAV), nh);
        int ti = clamp((int) (tx / NAV), nw), tj = clamp((int) ((ty - 2) / NAV), nh);
        if (!nav[tj][ti]) {
            // cari sel bisa dilalui terdekat dari target
            int best = -1;
            double bd = 1e9;
            for (int r = 1; r < 6 && best < 0; r++) {
                for (int dj = -r; dj <= r; dj++) for (int di = -r; di <= r; di++) {
                    int i = ti + di, j = tj + dj;
                    if (i < 0 || j < 0 || i >= nw || j >= nh || !nav[j][i]) continue;
                    double d = Math.hypot(di, dj);
                    if (d < bd) { bd = d; best = j * nw + i; }
                }
            }
            if (best < 0) return null;
            ti = best % nw;
            tj = best / nw;
        }
        int[] prev = new int[nw * nh];
        java.util.Arrays.fill(prev, -2);
        ArrayDeque<Integer> q = new ArrayDeque<>();
        int start = sj * nw + si, goal = tj * nw + ti;
        prev[start] = -1;
        q.add(start);
        int[][] dirs = {{1, 0}, {-1, 0}, {0, 1}, {0, -1}, {1, 1}, {-1, 1}, {1, -1}, {-1, -1}};
        while (!q.isEmpty()) {
            int c = q.poll();
            if (c == goal) break;
            int ci = c % nw, cj = c / nw;
            for (int[] d : dirs) {
                int i = ci + d[0], j = cj + d[1];
                if (i < 0 || j < 0 || i >= nw || j >= nh || !nav[j][i] || prev[j * nw + i] != -2) continue;
                if (d[0] != 0 && d[1] != 0 && (!nav[cj][i] || !nav[j][ci])) continue;
                prev[j * nw + i] = c;
                q.add(j * nw + i);
            }
        }
        if (prev[goal] == -2) return null;
        List<double[]> out = new ArrayList<>();
        for (int c = goal; c != -1 && c != start; c = prev[c]) out.add(0, new double[]{(c % nw) * NAV + NAV / 2.0, (c / nw) * NAV + NAV / 2.0 + 2});
        return out;
    }

    private static int clamp(int v, int n) { return Math.max(0, Math.min(n - 1, v)); }
}
