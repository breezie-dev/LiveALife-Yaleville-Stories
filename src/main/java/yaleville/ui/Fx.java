package yaleville.ui;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Random;

import javafx.scene.canvas.GraphicsContext;
import yaleville.assets.Pal;
import yaleville.assets.Px;
import yaleville.audio.Sfx;

/*
 * Efek layar ringan: teks hadiah melayang, koin terbang ke penghitung koin, banner quest/level,
 * konfeti, kembang api, kartu lokasi, toast, dan transisi fade berpola pixel (Bayer).
 */
public final class Fx {
    public enum Banner { QUEST, LEVEL, ACHIEVE, FINALE, DAY }

    private static final class Floater { 
        String text; String icon; double x, y, t, max; int color; 
    }
    private static final class Coin { 
        double x0, y0, x1, y1, t, delay; boolean done; 
    }
    private static final class Bit { 
        double x, y, vx, vy, life, spin; int color; boolean firework; 
    }
    private record Toast(String text, String icon, double[] t) {}

    private final List<Floater> floaters = new ArrayList<>();
    private final List<Coin> coins = new ArrayList<>();
    private final List<Bit> bits = new ArrayList<>();
    private final List<Toast> toasts = new ArrayList<>();
    private final Random rng = new Random(3);
    private String bannerTitle, bannerSub;
    private Banner bannerStyle;
    private double bannerT, bannerDur;
    private String cardTitle, cardSub;
    private double cardT;
    private double fireworksLeft, fireworkTimer;
    // Penghitung koin di HUD memantul saat koin tiba
    public double coinPulse;
    public double coinTargetX = 600, coinTargetY = 40;
    private static final int[] CONFETTI = {0xFFF2C14E, 0xFFE86F6F, 0xFF6FC3E8, 0xFF8BD06F, 0xFFC08BE8, 0xFFFFFFFF};

    public void clear() {
        floaters.clear();
        coins.clear();
        bits.clear();
        toasts.clear();
        bannerTitle = null;
        cardTitle = null;
        fireworksLeft = 0;
    }

    public boolean bannerActive() { return bannerTitle != null; }

    // etalase pakaian baru (tampil sampai ditutup)
    private Px showcase;
    private String showcaseTitle, showcaseSub;
    private double showcaseT;

    // Menampilkan kartu etalase berisi gambar pakaian baru di tengah layar
    public void showcase(Px art, String title, String sub) {
        showcase = art;
        showcaseTitle = title;
        showcaseSub = sub;
        showcaseT = 0;
    }

    public void clearShowcase() { showcase = null; }


    public void floater(String text, String icon, double x, double y, int color) {
        Floater f = new Floater();
        f.text = text;
        f.icon = icon;
        f.x = x;
        f.y = y;
        f.t = 0;
        f.max = 1.8;
        f.color = color;
        floaters.add(f);
    }

    public void coinsFly(double x, double y, int amount) {
        int n = Math.min(10, Math.max(1, amount / 6 + 1));
        for (int i = 0; i < n; i++) {
            Coin c = new Coin();
            c.x0 = x + (rng.nextDouble() - 0.5) * 24;
            c.y0 = y + (rng.nextDouble() - 0.5) * 12;
            c.x1 = coinTargetX;
            c.y1 = coinTargetY;
            c.delay = i * 0.07;
            coins.add(c);
        }
    }

    public void banner(String title, String sub, Banner style, double seconds) {
        bannerTitle = title;
        bannerSub = sub;
        bannerStyle = style;
        bannerT = 0;
        bannerDur = seconds;
    }

    public void card(String title, String sub) {
        cardTitle = title;
        cardSub = sub;
        cardT = 0;
    }

    public void toast(String text, String icon) {
        toasts.add(new Toast(text, icon, new double[]{0}));
        if (toasts.size() > 3) toasts.remove(0);
    }

    public void confetti(int n, double uiW) {
        for (int i = 0; i < n; i++) {
            Bit b = new Bit();
            b.x = rng.nextDouble() * uiW;
            b.y = -10 - rng.nextDouble() * 80;
            b.vx = (rng.nextDouble() - 0.5) * 30;
            b.vy = 40 + rng.nextDouble() * 50;
            b.life = 4 + rng.nextDouble() * 2;
            b.spin = rng.nextDouble() * 6;
            b.color = CONFETTI[rng.nextInt(CONFETTI.length)];
            bits.add(b);
        }
    }

    public void burst(double x, double y, int n) {
        for (int i = 0; i < n; i++) {
            Bit b = new Bit();
            double a = rng.nextDouble() * Math.PI * 2, s = 40 + rng.nextDouble() * 90;
            b.x = x;
            b.y = y;
            b.vx = Math.cos(a) * s;
            b.vy = Math.sin(a) * s - 30;
            b.life = 0.8 + rng.nextDouble() * 0.7;
            b.color = CONFETTI[rng.nextInt(CONFETTI.length)];
            b.firework = true;
            bits.add(b);
        }
    }

    public void fireworks(int n) { fireworksLeft = n; }

    public void update(double dt, double uiW, double uiH) {
        for (Iterator<Floater> it = floaters.iterator(); it.hasNext(); ) {
            Floater f = it.next();
            f.t += dt;
            if (f.t > f.max) it.remove();
        }
        for (Iterator<Coin> it = coins.iterator(); it.hasNext(); ) {
            Coin c = it.next();
            if (c.delay > 0) { c.delay -= dt; continue; }
            c.t += dt / 0.7;
            if (c.t >= 1) {
                it.remove();
                coinPulse = 1;
                Sfx.coin();
            }
        }
        coinPulse = Math.max(0, coinPulse - dt * 3);
        for (Iterator<Bit> it = bits.iterator(); it.hasNext(); ) {
            Bit b = it.next();
            b.life -= dt;
            b.spin += dt * 8;
            if (b.firework) b.vy += 60 * dt;
            b.x += b.vx * dt;
            b.y += b.vy * dt;
            if (b.life <= 0 || b.y > uiH + 10) it.remove();
        }
        if (bannerTitle != null) {
            bannerT += dt;
            if (bannerT > bannerDur) bannerTitle = null;
        }
        if (cardTitle != null) {
            cardT += dt;
            if (cardT > 3) cardTitle = null;
        }
        for (Iterator<Toast> it = toasts.iterator(); it.hasNext(); ) {
            Toast t = it.next();
            t.t[0] += dt;
            if (t.t[0] > 3.6) it.remove();
        }
        if (fireworksLeft > 0) {
            fireworkTimer -= dt;
            if (fireworkTimer <= 0) {
                fireworkTimer = 0.45;
                fireworksLeft--;
                burst(60 + rng.nextDouble() * (uiW - 120), 40 + rng.nextDouble() * uiH * 0.35, 40);
                Sfx.blip();
            }
        }
    }

    // gambar
    public void draw(GraphicsContext g, double uiW, double uiH, double time) {
        for (Bit b : bits) {
            double a = Math.min(1, b.life / 0.5);
            int c = Gfx.alpha(b.color, a);
            if (b.firework) {
                Gfx.fill(g, b.x, b.y, 2, 2, c);
            } else {
                int w = Math.abs(Math.sin(b.spin)) > 0.5 ? 3 : 1;
                Gfx.fill(g, b.x, b.y, w, 2, c);
            }
        }
        for (Floater f : floaters) {
            double k = f.t / f.max;
            double y = f.y - 26 * (1 - Math.pow(1 - Math.min(1, k * 1.4), 3));
            double a = k < 0.75 ? 1 : 1 - (k - 0.75) / 0.25;
            int w = Gfx.width(f.text) + (f.icon != null ? 14 : 0);
            double x = Math.round(f.x - w / 2.0);
            g.setGlobalAlpha(a);
            if (f.icon != null) Gfx.icon(g, f.icon, x, y - 2);
            Gfx.textOutline(g, f.text, x + (f.icon != null ? 14 : 0), y, f.color, Pal.INK);
            g.setGlobalAlpha(1);
        }
        for (Coin c : coins) {
            if (c.delay > 0) continue;
            double e = c.t * c.t * (3 - 2 * c.t);
            double x = c.x0 + (c.x1 - c.x0) * e;
            double y = c.y0 + (c.y1 - c.y0) * e - Math.sin(c.t * Math.PI) * 40;
            Gfx.icon(g, "coin", x - 6, y - 6);
        }
        drawCard(g, uiW);
        drawShowcase(g, uiW, uiH, time);
        drawBanner(g, uiW, uiH, time);
        drawToasts(g, uiW);
    }

    private void drawCard(GraphicsContext g, double uiW) {
        if (cardTitle == null) return;
        double k = cardT < 0.4 ? cardT / 0.4 : cardT > 2.5 ? 1 - (cardT - 2.5) / 0.5 : 1;
        k = Math.max(0, Math.min(1, k));
        int w = Math.max(Gfx.width(cardTitle) * 2, Gfx.width(cardSub)) + 40;
        double x = Math.round((uiW - w) / 2), y = Math.round(-40 + k * 70);
        g.setGlobalAlpha(k);
        Gfx.panel(g, x, y, w, 36, Gfx.Style.WOOD);
        Gfx.fill(g, x + 6, y + 21, w - 12, 1, 0xFF8A5A3A);
        Gfx.textOutlineScaled(g, cardTitle, Math.round(x + (w - Gfx.width(cardTitle) * 2) / 2.0), y + 3, 2, Pal.GOLD4, Pal.INK);
        Gfx.text(g, cardSub, Math.round(x + (w - Gfx.width(cardSub)) / 2.0), y + 24, Pal.CREAM2);
        g.setGlobalAlpha(1);
    }

    private void drawShowcase(GraphicsContext g, double uiW, double uiH, double time) {
        if (showcase == null) return;
        showcaseT += 1 / 60.0;
        double k = Math.min(1, showcaseT / 0.3);
        int scale = showcase.w > 20 ? 3 : 5;
        int iw = showcase.w * scale, ih = showcase.h * scale;
        int w = Math.max(iw, Math.max(Gfx.width(showcaseTitle), Gfx.width(showcaseSub))) + 36;
        int h = ih + 44;
        double x = Math.round((uiW - w) / 2), y = Math.round(Math.max(8, uiH * 0.42 - h) - (1 - k) * 20);
        g.setGlobalAlpha(k);
        Gfx.panel(g, x, y, w, h, Gfx.Style.WOOD);
        Gfx.fill(g, x + 6, y + 6, w - 12, ih + 12, 0xFFFDF0BB);
        // kilau berputar di belakang pakaian
        double cx = x + w / 2.0, cy = y + 12 + ih / 2.0;
        for (int i = 0; i < 8; i++) {
            double a = time * 0.8 + i * Math.PI / 4;
            Gfx.fill(g, Math.round(cx + Math.cos(a) * (iw / 2.0 + 2)), Math.round(cy + Math.sin(a) * (ih / 2.0 + 2)), 2, 2, 0xFFF2C14E);
        }
        double bob = Math.round(Math.sin(time * 2.4) * 1.5);
        Gfx.image(g, showcase, Math.round(cx - iw / 2.0), y + 12 + bob, scale);
        Gfx.textOutline(g, showcaseTitle, Math.round(cx - Gfx.width(showcaseTitle) / 2.0), y + ih + 22, Pal.GOLD4, Pal.INK);
        Gfx.text(g, showcaseSub, Math.round(cx - Gfx.width(showcaseSub) / 2.0), y + ih + 33, Pal.CREAM2);
        g.setGlobalAlpha(1);
    }

    private void drawBanner(GraphicsContext g, double uiW, double uiH, double time) {
        if (bannerTitle == null) return;
        double t = bannerT;
        double in = Math.min(1, t / 0.35), out = t > bannerDur - 0.4 ? Math.max(0, (bannerDur - t) / 0.4) : 1;
        double k = Math.min(in, out);
        double scale = bannerStyle == Banner.FINALE || bannerStyle == Banner.LEVEL ? 3 : 2;
        double pop = 1 + (1 - in) * 0.6;
        int tw = (int) (Gfx.width(bannerTitle) * scale);
        int w = Math.max(tw, Gfx.width(bannerSub == null ? "" : bannerSub)) + 60;
        int h = (int) (9 * scale) + 30;
        double cx = uiW / 2, cy = uiH * 0.36;
        g.setGlobalAlpha(k);
        if (bannerStyle == Banner.LEVEL || bannerStyle == Banner.FINALE) {
            // sinar cahaya berputar
            for (int i = 0; i < 12; i++) {
                double a = time * 0.6 + i * Math.PI / 6;
                for (int r = 30; r < 120; r += 4) {
                    Gfx.fill(g, cx + Math.cos(a) * r, cy + Math.sin(a) * r * 0.6, 3, 3, 0x30FFE8A0);
                }
            }
        }
        int ribbon = switch (bannerStyle) {
            case QUEST -> 0xFF5F9C4A;
            case LEVEL -> 0xFFD9822B;
            case ACHIEVE -> 0xFF7A5AB0;
            case FINALE -> 0xFFC0463F;
            case DAY -> 0xFF4A6A9A;
        };
        double bw = w * pop, bh = h;
        double x = Math.round(cx - bw / 2), y = Math.round(cy - bh / 2);
        // ekor pita
        Gfx.fill(g, x - 14, y + 8, 18, bh - 8, Gfx.alpha(Px_darker(ribbon), 1));
        Gfx.fill(g, x + bw - 4, y + 8, 18, bh - 8, Gfx.alpha(Px_darker(ribbon), 1));
        Gfx.fill(g, x - 14, y + 8 + (bh - 8) / 2 - 3, 4, 6, 0);
        Gfx.panel(g, x, y, bw, bh, Gfx.Style.WOOD);
        Gfx.fill(g, x + 3, y + 3, bw - 6, bh - 6, ribbon);
        Gfx.fill(g, x + 3, y + 3, bw - 6, 2, yaleville.assets.Px.lighter(ribbon, 0.35));
        Gfx.fill(g, x + 3, y + bh - 5, bw - 6, 2, Px_darker(ribbon));
        double ty = y + 6;
        Gfx.textOutlineScaled(g, bannerTitle, Math.round(cx - tw / 2.0), ty, scale, Pal.GOLD4, Pal.INK);
        if (bannerSub != null) Gfx.textOutline(g, bannerSub, Math.round(cx - Gfx.width(bannerSub) / 2.0), ty + 9 * scale + 5, Pal.WHITE, Pal.INK);
        // bintang berkilau
        for (int i = 0; i < 6; i++) {
            double a = time * 2 + i;
            double sx = cx + Math.cos(i * 1.05) * (bw / 2 + 10), sy = cy + Math.sin(i * 1.7) * (bh / 2 + 6);
            if (Math.sin(a * 3) > 0) Gfx.text(g, "★", sx, sy, Pal.GOLD4);
        }
        g.setGlobalAlpha(1);
    }

    private static int Px_darker(int c) { 
        return yaleville.assets.Px.darker(c, 0.3); 
    }

    private void drawToasts(GraphicsContext g, double uiW) {
        double y = 64;
        for (Toast t : toasts) {
            double k = Math.min(1, t.t()[0] / 0.25);
            double out = t.t()[0] > 3.2 ? 1 - (t.t()[0] - 3.2) / 0.4 : 1;
            List<String> lines = Gfx.wrap(t.text(), 300);
            int w = 0;
            for (String l : lines) w = Math.max(w, Gfx.width(l));
            w += 28;
            int h = lines.size() * 11 + 10;
            double x = Math.round((uiW - w) / 2);
            g.setGlobalAlpha(Math.max(0, Math.min(k, out)));
            Gfx.panel(g, x, y - (1 - k) * 10, w, h, Gfx.Style.TOOLTIP);
            if (t.icon() != null) Gfx.icon(g, t.icon(), x + 5, y + (h - 12) / 2.0 - (1 - k) * 10);
            for (int i = 0; i < lines.size(); i++) Gfx.text(g, lines.get(i), x + 21, y + 5 + i * 11 - (1 - k) * 10, Pal.UI_TEXT);
            g.setGlobalAlpha(1);
            y += h + 3;
        }
    }

    // transisi pixel
    private static final int[][] BAYER = {{0, 8, 2, 10}, {12, 4, 14, 6}, {3, 11, 1, 9}, {15, 7, 13, 5}};

    // Transisi fade berpola Bayer 4x4 (k = 0 terang .. 1 gelap penuh). Ukuran sel = cell piksel UI
    public static void pixelFade(GraphicsContext g, double uiW, double uiH, double k, int cell) {
        if (k <= 0) return;
        if (k >= 1) {
            Gfx.fill(g, 0, 0, uiW, uiH, 0xFF140C10);
            return;
        }
        int level = (int) Math.round(k * 16);
        g.setFill(Gfx.col(0xFF140C10));
        int cols = (int) Math.ceil(uiW / cell), rows = (int) Math.ceil(uiH / cell);
        for (int j = 0; j < rows; j++) {
            int run = -1;
            for (int i = 0; i <= cols; i++) {
                boolean on = i < cols && BAYER[j & 3][i & 3] < level;
                if (on && run < 0) run = i;
                if (!on && run >= 0) {
                    g.fillRect(run * cell, j * cell, (i - run) * cell, cell);
                    run = -1;
                }
            }
        }
    }
}
