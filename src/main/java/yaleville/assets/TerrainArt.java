package yaleville.assets;

/*
 * Menggambar lapisan tanah satu peta dari grid karakter (1 karakter = 1 tile 16x16).
 * Batas antar-medan dibuat organik (seperti tileset referensi) dengan derau, lalu diberi tepi.
 *
 * <pre>
 *  g rumput   d tanah/jalan   s lantai batu   w air   B jembatan kayu   p pasir
 *  f lantai kayu   r lantai karet gym   t ubin kotak   q parket gelap   c karpet merah   W dinding   x kosong
 * </pre>
 */
public final class TerrainArt {
    private TerrainArt() {}

    public static final int T = 16;

    public static Px render(String[] grid, int season, int seed) {
        int tw = grid[0].length(), th = grid.length;
        Px out = new Px(tw * T, th * T);
        char[][] cell = new char[out.h][out.w];
        for (int y = 0; y < out.h; y++) {
            for (int x = 0; x < out.w; x++) cell[y][x] = sample(grid, x, y, seed);
        }
        int[] gr = Season.grass(season);
        for (int y = 0; y < out.h; y++) {
            for (int x = 0; x < out.w; x++) {
                char c = cell[y][x];
                out.p[y * out.w + x] = shade(c, x, y, cell, out.w, out.h, gr, season, seed, grid);
            }
        }
        decorate(out, cell, season, seed);
        return out;
    }

    private static boolean organic(char c) { 
        return c == 'g' || c == 'd' || c == 'p' || c == 'w'; 
    }

    private static char at(String[] grid, int tx, int ty) {
        if (ty < 0) ty = 0;
        if (tx < 0) tx = 0;
        if (ty >= grid.length) ty = grid.length - 1;
        if (tx >= grid[0].length()) tx = grid[0].length() - 1;
        return grid[ty].charAt(tx);
    }

    // Medan pada piksel, dengan geseran derau di perbatasan medan organik
    private static char sample(String[] grid, int x, int y, int seed) {
        char base = at(grid, x / T, y / T);
        if (!organic(base)) return base;
        double nx = (Px.noise(x / 3, y / 3, seed) - 0.5) * 5.0;
        double ny = (Px.noise(x / 3 + 91, y / 3 + 17, seed) - 0.5) * 5.0;
        char c = at(grid, (int) Math.floor((x + nx) / T), (int) Math.floor((y + ny) / T));
        return organic(c) ? c : base;
    }

    private static char cellAt(char[][] cell, int x, int y, int w, int h) {
        if (x < 0) x = 0;
        if (y < 0) y = 0;
        if (x >= w) x = w - 1;
        if (y >= h) y = h - 1;
        return cell[y][x];
    }

    private static boolean near(char[][] cell, int x, int y, int w, int h, char other, int r) {
        for (int dy = -r; dy <= r; dy++) for (int dx = -r; dx <= r; dx++) {
            if (Math.abs(dx) + Math.abs(dy) > r) continue;
            if (cellAt(cell, x + dx, y + dy, w, h) == other) return true;
        }
        return false;
    }

    private static int shade(char c, int x, int y, char[][] cell, int w, int h, int[] gr, int season, int seed, String[] grid) {
        double n = Px.noise(x, y, seed + 7);
        switch (c) {
            case 'g': {
                if (near(cell, x, y, w, h, 'd', 1) || near(cell, x, y, w, h, 'p', 1)) return gr[4];
                if (near(cell, x, y, w, h, 'w', 1)) return gr[1];
                double n2 = Px.smooth(x, y, 12, seed + 3) * 0.75 + Px.noise(x, y, seed + 4) * 0.25;
                int base = n2 > 0.68 ? gr[1] : n2 < 0.3 ? gr[3] : gr[2];
                if (n < 0.10) return gr[1];
                if (n > 0.95) return gr[3];
                // helai rumput kecil berbentuk "v"
                if (Px.noise(x / 2, y / 3, seed + 11) > 0.93 && (y % 3 == 0)) return gr[0];
                return base;
            }
            case 'd': case 'p': {
                boolean sand = c == 'p';
                int b0 = sand ? Px.rgb("#e8cf98") : Pal.DIRT2, b1 = sand ? Px.rgb("#d4b47a") : Pal.DIRT1, b2 = sand ? Px.rgb("#f4e2b4") : Pal.DIRT3;
                if (near(cell, x, y, w, h, 'g', 1)) 
                    return sand ? Px.rgb("#b8955c") : Pal.DIRT0;
                if (near(cell, x, y, w, h, 'g', 2)) return b1;
                if (season == Season.WINTER && !sand && Px.smooth(x, y, 10, seed) + Px.noise(x, y, 2) * 0.2 > 0.68) 
                    return Px.rgb("#e4dccf");
                if (n < 0.08) return b1;
                if (n > 0.93) return b2;
                return b0;
            }
            case 's': {
                // batu alun-alun: bata 8x6 bergeser
                int row = y / 6, off = (row % 2) * 4;
                int bx = (x + off) % 8, by = y % 6;
                if (bx == 0 || by == 0) return Pal.STN1;
                double v = Px.noise((x + off) / 8, row, seed + 5);
                int base = v > 0.66 ? Pal.STN3 : v < 0.22 ? Px.rgb("#b8a99a") : Px.rgb("#aeaaa6");
                if (by == 1 || bx == 1) return Px.lighter(base, 0.25);
                if (by == 5 || bx == 7) return Px.darker(base, 0.12);
                if (season == Season.WINTER && Px.noise(x, y, 3) > 0.7) return Pal.WHITE;
                return base;
            }
            case 'w': {
                if (near(cell, x, y, w, h, 'g', 1) || near(cell, x, y, w, h, 'd', 1)) return Pal.WAT4;
                if (near(cell, x, y, w, h, 'g', 2) || near(cell, x, y, w, h, 'd', 2)) return Pal.WAT3;
                boolean deep = !near(cell, x, y, w, h, 'g', 7) && !near(cell, x, y, w, h, 'd', 7);
                if (season == Season.WINTER) return deep ? Px.rgb("#a9cde0") : Px.rgb("#c5e2ee");
                int base = deep ? Pal.WAT1 : Pal.WAT2;
                if (Px.noise(x / 5, y, seed + 9) > 0.9) return Pal.WAT3;
                return base;
            }
            case 'B': {
                int py = y % 16;
                if (py % 4 == 0) return Pal.WOOD1;
                if (py % 4 == 1) return Pal.WOOD4;
                return n > 0.9 ? Pal.WOOD2 : Pal.WOOD3;
            }
            case 'f': case 'q': {
                boolean dark = c == 'q';
                int b = dark ? Pal.WOOD2 : Pal.WOOD3, seam = dark ? Pal.WOOD0 : Pal.WOOD1, hi = dark ? Pal.WOOD3 : Pal.WOOD4;
                int row = y / 4, off = (row * 7) % 16;
                if (y % 4 == 3) return seam;
                if ((x + off) % 24 == 0) return seam;
                if (y % 4 == 0) return hi;
                if (Px.noise((x + off) / 24, row, seed) > 0.75) 
                    return Px.darker(b, 0.08);
                if (n > 0.97) return seam;
                return b;
            }
            case 'r': {
                int bx = x % 16, by = y % 16;
                int base = Px.rgb("#4a5266");
                if (bx == 0 || by == 0) return Px.rgb("#3a4052");
                if (bx == 1 || by == 1) return Px.rgb("#5a6378");
                return n > 0.9 ? Px.rgb("#454c5f") : base;
            }
            case 't': {
                int bx = (x / 8 + y / 8) % 2;
                int base = bx == 0 ? Px.rgb("#f0e2c4") : Px.rgb("#c8714f");
                if (x % 8 == 0 || y % 8 == 0) return Px.darker(base, 0.15);
                if (x % 8 == 1 || y % 8 == 1) return Px.lighter(base, 0.2);
                return base;
            }
            case 'c': {
                int bx = x % 16, by = y % 16;
                int base = Px.rgb("#a3423e");
                if (bx < 2 || by < 2 || bx > 13 || by > 13) return Pal.GOLD1;
                if ((bx + by) % 6 == 0) return Px.rgb("#8a3330");
                return base;
            }
            case 'x':
                return Pal.INK;
            default:
                return Pal.GRN3;
        }
    }

    // Hiasan permukaan: bunga kecil, kerikil, daun gugur, salju
    private static void decorate(Px out, char[][] cell, int season, int seed) {
        for (int y = 2; y < out.h - 2; y += 1) {
            for (int x = 2; x < out.w - 2; x += 1) {
                char c = cell[y][x];
                double n = Px.noise(x, y, seed + 21);
                if (c == 'g') {
                    if (n > 0.9965 && cell[y - 1][x] == 'g' && cell[y + 1][x] == 'g') {
                        int f = Px.noise(x, y, 5) > 0.5 ? Season.flowerA(season) : Pal.WHITE;
                        if (season == Season.WINTER) continue;
                        out.set(x, y - 1, f); out.set(x - 1, y, f); out.set(x + 1, y, f); out.set(x, y + 1, f);
                        out.set(x, y, Pal.GOLD3);
                    } else if (season == Season.AUTUMN && n > 0.992) {
                        out.set(x, y, Px.rgb("#d0602c"));
                        out.set(x + 1, y, Px.rgb("#e89a3e"));
                    }
                } else if (c == 'd') {
                    if (n > 0.996) {
                        out.set(x, y, Pal.STN3);
                        out.set(x + 1, y, Pal.STN2);
                        out.set(x, y + 1, Pal.DIRT1);
                    }
                }
            }
        }
    }
}
