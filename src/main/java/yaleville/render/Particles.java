package yaleville.render;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Random;

import javafx.scene.canvas.GraphicsContext;
import yaleville.ui.Gfx;

// Partikel ringan dalam koordinat dunia: debu, daun, kelopak, salju, kunang-kunang, kilau, hati
public final class Particles {
    public enum Kind { PIXEL, LEAF, PETAL, SNOW, FIREFLY, SPARKLE, HEART, DROP, DUST, NOTE, ZZZ }

    public static final class P {
        double x, y, vx, vy, life, max, phase;
        int color;
        Kind kind;
        public double gravity;
        public boolean glow;
    }

    private final List<P> list = new ArrayList<>();
    private final Random rng = new Random(5);

    public void clear() { 
        list.clear(); 
    }
    public int size() { 
        return list.size(); 
    }

    public P add(Kind k, double x, double y, double vx, double vy, double life, int color) {
        if (list.size() > 600) return new P();
        P p = new P();
        p.kind = k;
        p.x = x;
        p.y = y;
        p.vx = vx;
        p.vy = vy;
        p.life = p.max = life;
        p.color = color;
        p.phase = rng.nextDouble() * 6.28;
        p.glow = k == Kind.FIREFLY;
        list.add(p);
        return p;
    }

    public double rnd() { 
        return rng.nextDouble(); 
    }

    public void burst(double x, double y, int n, int[] colors, double speed) {
        for (int i = 0; i < n; i++) {
            double a = rng.nextDouble() * Math.PI * 2, s = speed * (0.4 + rng.nextDouble() * 0.8);
            P p = add(Kind.PIXEL, x, y, Math.cos(a) * s, Math.sin(a) * s - speed * 0.6, 0.6 + rng.nextDouble() * 0.6, colors[rng.nextInt(colors.length)]);
            p.gravity = 140;
        }
    }

    public void update(double dt) {
        for (Iterator<P> it = list.iterator(); it.hasNext(); ) {
            P p = it.next();
            p.life -= dt;
            if (p.life <= 0) { 
                it.remove(); continue; 
            }
            p.phase += dt;
            switch (p.kind) {
                case LEAF, PETAL -> { p.vx += Math.sin(p.phase * 2.2) * 18 * dt; }
                case SNOW -> p.vx = Math.sin(p.phase * 1.4) * 6;
                case FIREFLY -> { p.vx = Math.sin(p.phase * 1.3) * 8; p.vy = Math.cos(p.phase * 0.9) * 6; }
                default -> { }
            }
            p.vy += p.gravity * dt;
            p.x += p.vx * dt;
            p.y += p.vy * dt;
        }
    }

    // Menggambar partikel biasa (glow = false) atau bercahaya (glow = true, setelah lapisan cahaya)
    public void draw(GraphicsContext g, boolean glow) {
        for (P p : list) {
            if (p.glow != glow) continue;
            double a = Math.min(1, p.life / Math.min(0.4, p.max * 0.5));
            int x = (int) Math.floor(p.x), y = (int) Math.floor(p.y);
            switch (p.kind) {
                case PIXEL, DROP, DUST -> Gfx.fill(g, x, y, 1, 1, Gfx.alpha(p.color, a));
                case LEAF -> {
                    Gfx.fill(g, x, y, 2, 1, Gfx.alpha(p.color, a));
                    Gfx.fill(g, x + ((int) (p.phase * 3) % 2), y + 1, 1, 1, Gfx.alpha(p.color, a));
                }
                case PETAL -> {
                    Gfx.fill(g, x, y, 2, 1, Gfx.alpha(p.color, a));
                    Gfx.fill(g, x + 1, y + 1, 1, 1, Gfx.alpha(0xFFFFFFFF, a * 0.7));
                }
                case SNOW -> Gfx.fill(g, x, y, 1, 1, Gfx.alpha(0xFFFFFFFF, a * 0.95));
                case FIREFLY -> {
                    double tw = 0.5 + 0.5 * Math.sin(p.phase * 4);
                    Gfx.fill(g, x - 1, y, 3, 1, Gfx.alpha(p.color, a * tw * 0.35));
                    Gfx.fill(g, x, y - 1, 1, 3, Gfx.alpha(p.color, a * tw * 0.35));
                    Gfx.fill(g, x, y, 1, 1, Gfx.alpha(0xFFFFFFC0, a * (0.4 + tw * 0.6)));
                }
                case SPARKLE -> {
                    boolean big = ((int) (p.phase * 8)) % 2 == 0;
                    Gfx.fill(g, x, y, 1, 1, Gfx.alpha(0xFFFFFFFF, a));
                    if (big) {
                        Gfx.fill(g, x - 1, y, 1, 1, Gfx.alpha(p.color, a));
                        Gfx.fill(g, x + 1, y, 1, 1, Gfx.alpha(p.color, a));
                        Gfx.fill(g, x, y - 1, 1, 1, Gfx.alpha(p.color, a));
                        Gfx.fill(g, x, y + 1, 1, 1, Gfx.alpha(p.color, a));
                    }
                }
                case HEART -> {
                    int c = Gfx.alpha(p.color, a);
                    Gfx.fill(g, x, y, 1, 1, c);
                    Gfx.fill(g, x + 2, y, 1, 1, c);
                    Gfx.fill(g, x - 0.0, y + 1, 3, 1, c);
                    Gfx.fill(g, x + 1, y + 2, 1, 1, c);
                }
                case NOTE -> {
                    int c = Gfx.alpha(p.color, a);
                    Gfx.fill(g, x, y + 2, 2, 2, c);
                    Gfx.fill(g, x + 1, y - 1, 1, 3, c);
                    Gfx.fill(g, x + 2, y - 1, 1, 1, c);
                }
                case ZZZ -> {
                    int c = Gfx.alpha(p.color, a);
                    Gfx.fill(g, x, y, 3, 1, c);
                    Gfx.fill(g, x + 1, y + 1, 1, 1, c);
                    Gfx.fill(g, x, y + 2, 3, 1, c);
                }
            }
        }
    }
}
