package yaleville.render;

import java.util.ArrayList;
import java.util.List;

import javafx.scene.canvas.GraphicsContext;
import yaleville.assets.Assets;
import yaleville.assets.CharacterArt;
import yaleville.assets.Px;
import yaleville.assets.Season;
import yaleville.assets.TownArt;
import yaleville.ui.Gfx;
import yaleville.world.Actor;
import yaleville.world.Npc;
import yaleville.world.Prop;
import yaleville.world.World;
import yaleville.world.WorldMap;

/*
 * Menggambar dunia: tanah, objek & karakter yang diurutkan menurut kedalaman (y-sort), bayangan,
 * kilau air, partikel musiman, lalu lapisan cahaya waktu. Skala selalu bilangan bulat agar pixel tajam.
 */
public final class WorldRenderer {
    public final Particles particles = new Particles();
    private final List<Object> sorted = new ArrayList<>();
    private final Px shadow = makeShadow();
    private final Px[] cat = {TownArt.cat(0, 0xFFE89A4A), TownArt.cat(1, 0xFFE89A4A)};
    private final Px[] grayCat = {TownArt.cat(0, 0xFF9A9AA8), TownArt.cat(1, 0xFF9A9AA8)};
    private final Px[] duck = {TownArt.duck(0), TownArt.duck(1)};
    private double spawnAcc, dropAcc, sparkAcc;
    private boolean interior;

    private static Px makeShadow() {
        Px p = new Px(12, 4);
        p.ellipse(6, 2, 5.6, 1.8, 0x44000000);
        p.ellipse(6, 2, 3.6, 1.1, 0x22000000);
        return p;
    }

    // Partikel suasana: musim, air mancur, perapian, debu cahaya
    public void update(World w, double dt, int season, int slot) {
        particles.update(dt);
        WorldMap m = w.map;
        if (m == null) return;
        double vx = w.camX, vy = w.camY, vw = w.viewW, vh = w.viewH;
        if (!m.interior) {
            spawnAcc += dt;
            double rate = season == 3 ? 0.05 : season == 2 ? 0.22 : season == 0 ? 0.3 : 0.6;
            while (spawnAcc > rate) {
                spawnAcc -= rate;
                double x = vx + particles.rnd() * (vw + 40) - 20, y = vy - 4 + particles.rnd() * 20;
                switch (season) {
                    case 0 -> particles.add(Particles.Kind.PETAL, x, y, 8 + particles.rnd() * 6, 14 + particles.rnd() * 6, 9, particles.rnd() < 0.5 ? 0xFFF7B6CB : 0xFFFFD6E2);
                    case 2 -> {
                        int[] c = {0xFFE07A2E, 0xFFC94A2A, 0xFFF0B040, 0xFFB86A2A};
                        particles.add(Particles.Kind.LEAF, x, y, 6 + particles.rnd() * 8, 12 + particles.rnd() * 8, 10, c[(int) (particles.rnd() * 4)]);
                    }
                    case 3 -> particles.add(Particles.Kind.SNOW, x, y, 0, 10 + particles.rnd() * 8, 14, 0xFFFFFFFF);
                    default -> {
                        if (slot >= 2) {
                            double fx = vx + particles.rnd() * vw, fy = vy + particles.rnd() * vh;
                            particles.add(Particles.Kind.FIREFLY, fx, fy, 0, 0, 5 + particles.rnd() * 3, 0xFFE8FF70);
                        }
                    }
                }
            }
            if (season == 0 && slot == 3) {
                sparkAcc += dt;
                if (sparkAcc > 1.2) { sparkAcc = 0; particles.add(Particles.Kind.FIREFLY, vx + particles.rnd() * vw, vy + particles.rnd() * vh, 0, 0, 5, 0xFFC8FFB0); }
            }
        }
        dropAcc += dt;
        while (dropAcc > 0.045) {
            dropAcc -= 0.045;
            for (Prop p : m.props) {
                if (p.id.equals("fountain")) {
                    double a = particles.rnd() * Math.PI * 2;
                    Particles.P d = particles.add(Particles.Kind.DROP, p.x + 28 + Math.cos(a) * 2, p.y + 8, Math.cos(a) * 14, -26 - particles.rnd() * 10, 1.0, particles.rnd() < 0.6 ? 0xFFBFEAFF : 0xFFFFFFFF);
                    d.gravity = 70;
                } else if (p.id.equals("fire") && particles.rnd() < 0.3) {
                    Particles.P d = particles.add(Particles.Kind.PIXEL, p.x + 12 + particles.rnd() * 12, p.y + 22, (particles.rnd() - 0.5) * 6, -14 - particles.rnd() * 10, 0.9, particles.rnd() < 0.5 ? 0xFFFFC040 : 0xFFFF7020);
                    d.glow = true;
                }
            }
            if (m.interior && slot < 3 && particles.rnd() < 0.08) {
                for (var l : m.lights) {
                    if (!l.day()) continue;
                    particles.add(Particles.Kind.DUST, l.x() + (particles.rnd() - 0.5) * 30, l.y() + (particles.rnd() - 0.5) * 30, (particles.rnd() - 0.5) * 3, -1, 4, 0x99FFF4D0);
                }
            }
        }
    }

    /*
     * Menggambar dunia ke kanvas berukuran (cw x ch) dengan skala dunia s.
     * blend: 0...1 perpaduan cahaya dari fase slotA ke slotB
     */
    public void draw(GraphicsContext g, World w, double cw, double ch, int s, int season, int slotA, int slotB, double blend, double t) {
        WorldMap m = w.map;
        interior = m.interior;
        w.viewW = cw / s;
        w.viewH = ch / s;
        Gfx.fill(g, 0, 0, cw, ch, m.interior ? 0xFF1B1418 : 0xFF2E4A2A);
        g.save();
        g.scale(s, s);
        double cx = Math.round(w.camX), cy = Math.round(w.camY);
        g.translate(-cx, -cy);
        g.drawImage(Assets.img(m.ground), 0, 0);
        for (Prop p : m.props) 
            if (p.flat) 
                g.drawImage(Assets.img(p.frame(t)), p.x, p.y);
        drawWater(g, m, t, season);
        // bayangan karakter
        drawShadow(g, w.player);
        for (Npc n : w.npcs) 
            if (!n.id.startsWith("duck")) 
                drawShadow(g, n);
        // y-sort
        sorted.clear();
        for (Prop p : m.props) 
            if (!p.flat && !p.overhead) 
                sorted.add(p);
        sorted.add(w.player);
        sorted.addAll(w.npcs);
        sorted.sort((a, b) -> Double.compare(depth(a), depth(b)));
        for (Object o : sorted) {
            if (o instanceof Prop p) {
                if (p.frames[0].w <= 1) continue;
                g.drawImage(Assets.img(p.frame(t)), p.x, p.y);
            } else {
                drawActor(g, (Actor) o, t);
            }
        }
        for (Prop p : m.props) if (p.overhead) g.drawImage(Assets.img(p.frame(t)), p.x, p.y);
        particles.draw(g, false);
        // cahaya
        Px a = Lighting.overlay(m, slotA);
        Px b = slotB == slotA ? null : Lighting.overlay(m, slotB);
        if (b == null || blend <= 0) {
            if (a != null) 
                g.drawImage(Assets.img(a), 0, 0);
        } else {
            if (a != null) { 
                g.setGlobalAlpha(1 - blend); g.drawImage(Assets.img(a), 0, 0); 
            }
            g.setGlobalAlpha(blend);
            g.drawImage(Assets.img(b), 0, 0);
            g.setGlobalAlpha(1);
        }
        particles.draw(g, true);
        g.restore();
    }

    private static double depth(Object o) {
        if (o instanceof Prop p) return p.baseline;
        return ((Actor) o).y + 0.5;
    }

    private void drawShadow(GraphicsContext g, Actor a) {
        g.drawImage(Assets.img(shadow), Math.round(a.x) - 6, Math.round(a.y + a.drawDy) - 2);
    }

    private void drawActor(GraphicsContext g, Actor a, double t) {
        if (a.id.equals("cat")) {
            Px[] f = interior ? grayCat : cat;
            Px img = f[(int) (a.animT * 1.2) % 2];
            if (a.dir == CharacterArt.LEFT) img = img.flipX();
            g.drawImage(Assets.img(img), Math.round(a.x) - 8, Math.round(a.y) - 11);
            return;
        }
        if (a.id.startsWith("duck")) {
            Px img = duck[(int) (a.animT * 2) % 2];
            double bob = Math.sin(a.animT * 3) > 0 ? 0 : 1;
            if (a.dir == CharacterArt.RIGHT) 
                g.drawImage(Assets.img(img), Math.round(a.x) + 6, Math.round(a.y) - 9 + bob, -12, 10);
            else g.drawImage(Assets.img(img), Math.round(a.x) - 6, Math.round(a.y) - 9 + bob);
            return;
        }
        double hop = a.bounce > 0 ? Math.round(Math.abs(Math.sin(a.bounce * Math.PI * 2)) * 4) : 0;
        g.drawImage(Assets.frame(a.look, a.dir, a.frame()), Math.round(a.x) - 8, Math.round(a.y + a.drawDy) - 23 - hop);
    }

    private void drawWater(GraphicsContext g, WorldMap m, double t, int season) {
        // Kolam taman berubah menjadi es pada musim dingin: hentikan animasi kilau air.
        if ("park".equals(m.id) && season == Season.WINTER) return;
        for (int[] r : m.water) {
            int n = r[2] * r[3] / 140;
            for (int i = 0; i < n; i++) {
                int h = i * 7919 + r[0] * 31 + r[1];
                int x = r[0] + Math.floorMod(h * 13, r[2]), y = r[1] + Math.floorMod(h * 7 + 3, r[3]);
                int gc = m.ground.get(x, y);
                if (!m.interior && (gc & 0xFF) < ((gc >> 16) & 0xFF) + 30) continue;
                double s = Math.sin(t * 1.7 + i * 1.37);
                if (s > 0.86) {
                    Gfx.fill(g, x, y, 1, 1, 0xCCFFFFFF);
                    if (s > 0.95) 
                        Gfx.fill(g, x - 1, y, 3, 1, 0x88FFFFFF);
                } else if (s < -0.9) {
                    Gfx.fill(g, x - 1, y, 3, 1, 0x55E8F8FF);
                }
            }
        }
    }
}
