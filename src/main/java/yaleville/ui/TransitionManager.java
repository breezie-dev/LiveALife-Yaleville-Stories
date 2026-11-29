package yaleville.ui;

import java.awt.AlphaComposite;
import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.util.ArrayList;
import java.util.List;

/*
 * Mengelola efek transisi layar gelap (fade out -> hold -> fade in) saat pindah lokasi,
 * tidur, atau pingsan, disertai tips acak dari {@link LoadingTips} di bagian bawah layar.
 */
public class TransitionManager {
    public enum State {
        IDLE,
        FADE_OUT,
        HOLD,
        FADE_IN
    }

    private static final double DEFAULT_FADE_DURATION = 0.35;
    private static final double DEFAULT_HOLD_DURATION = 0.65;

    private static final Color OVERLAY_COLOR = new Color(10, 12, 18);
    private static final Color TITLE_COLOR = new Color(245, 242, 232);
    private static final Color TIP_COLOR = new Color(220, 224, 234);
    private static final Color TIP_BOX_COLOR = new Color(24, 28, 40, 185);
    private static final Color TIP_BORDER_COLOR = new Color(255, 255, 255, 45);

    private static final Font TITLE_FONT = new Font("SansSerif", Font.BOLD, 20);
    private static final Font TIP_FONT = new Font("SansSerif", Font.PLAIN, 13);

    private State state = State.IDLE;
    private double fadeDuration = DEFAULT_FADE_DURATION;
    private double holdDuration = DEFAULT_HOLD_DURATION;
    private double timer = 0.0;
    private float alpha = 0.0f;

    private String label = "";
    private String currentTip = "";
    private Runnable onMidpoint;
    private Runnable onComplete;
    private boolean midpointExecuted = false;

    // Memulai transisi fade standar tanpa teks judul di tengah
    public void start(Runnable onMidpoint) {
        start("", DEFAULT_FADE_DURATION, DEFAULT_HOLD_DURATION, onMidpoint, null);
    }

    // Memulai transisi fade dengan teks judul opsional
    public void start(String label, Runnable onMidpoint) {
        start(label, DEFAULT_FADE_DURATION, DEFAULT_HOLD_DURATION, onMidpoint, null);
    }

    // Memulai transisi fade dengan judul, aksi di titik gelap, dan aksi setelah selesai
    public void start(String label, Runnable onMidpoint, Runnable onComplete) {
        start(label, DEFAULT_FADE_DURATION, DEFAULT_HOLD_DURATION, onMidpoint, onComplete);
    }

    // Memulai transisi fade dengan durasi fade dan durasi tahan (hold) kustom dalam detik
    public void start(String label, double fadeDurationSec, double holdDurationSec,
                      Runnable onMidpoint, Runnable onComplete) {
        this.label = label == null ? "" : label.trim();
        this.fadeDuration = Math.max(0.05, fadeDurationSec);
        this.holdDuration = Math.max(0.0, holdDurationSec);
        this.onMidpoint = onMidpoint;
        this.onComplete = onComplete;
        this.midpointExecuted = false;
        this.currentTip = LoadingTips.randomTip();
        this.timer = 0.0;
        this.alpha = 0.0f;
        this.state = State.FADE_OUT;
    }

    // Memperbarui animasi transisi berdasarkan delta time (detik)
    public void update(double dtSeconds) {
        if (state == State.IDLE || dtSeconds <= 0.0) return;

        timer += dtSeconds;

        switch (state) {
            case FADE_OUT -> {
                alpha = clamp01((float) (timer / fadeDuration));
                if (timer >= fadeDuration) {
                    alpha = 1.0f;
                    timer = 0.0;
                    runMidpointOnce();
                    state = (holdDuration > 0.0) ? State.HOLD : State.FADE_IN;
                }
            }
            case HOLD -> {
                alpha = 1.0f;
                if (timer >= holdDuration) {
                    timer = 0.0;
                    state = State.FADE_IN;
                }
            }
            case FADE_IN -> {
                alpha = clamp01(1.0f - (float) (timer / fadeDuration));
                if (timer >= fadeDuration) {
                    alpha = 0.0f;
                    timer = 0.0;
                    state = State.IDLE;
                    Runnable done = onComplete;
                    onMidpoint = null;
                    onComplete = null;
                    if (done != null) done.run();
                }
            }
            case IDLE -> { /* tidak aktif */ }
        }
    }

    // Menggambar layar gelap transisi dan tips di bagian bawah layar
    public void render(Graphics2D g, int width, int height) {
        if (state == State.IDLE || alpha <= 0.001f || width <= 0 || height <= 0) return;

        Graphics2D g2 = (Graphics2D) g.create();
        try {
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

            g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alpha));

            // Latar belakang gelap transisi
            g2.setColor(OVERLAY_COLOR);
            g2.fillRect(0, 0, width, height);

            // Judul opsional di tengah layar (mis. nama lokasi / tidur / pingsan)
            if (!label.isEmpty()) {
                g2.setFont(TITLE_FONT);
                FontMetrics titleFm = g2.getFontMetrics();
                int tx = (width - titleFm.stringWidth(label)) / 2;
                int ty = (height / 2) - 8;
                g2.setColor(TITLE_COLOR);
                g2.drawString(label, tx, ty);
            }

            // Tips acak di bagian bawah layar gelap
            if (currentTip != null && !currentTip.isBlank()) {
                drawBottomTip(g2, width, height, currentTip);
            }
        } finally {
            g2.dispose();
        }
    }

    private void drawBottomTip(Graphics2D g2, int width, int height, String tip) {
        g2.setFont(TIP_FONT);
        FontMetrics fm = g2.getFontMetrics();

        int horizontalMargin = Math.max(24, width / 10);
        int maxTextWidth = Math.max(160, width - (horizontalMargin * 2) - 32);
        List<String> lines = wrapText(tip, fm, maxTextWidth);

        int lineHeight = fm.getHeight();
        int longestLine = 0;
        for (String line : lines) {
            longestLine = Math.max(longestLine, fm.stringWidth(line));
        }

        int padX = 18;
        int padY = 10;
        int boxWidth = Math.min(width - 24, longestLine + padX * 2);
        int boxHeight = (lines.size() * lineHeight) + padY * 2;
        int boxX = (width - boxWidth) / 2;
        int boxY = height - boxHeight - 28;

        g2.setColor(TIP_BOX_COLOR);
        g2.fillRoundRect(boxX, boxY, boxWidth, boxHeight, 14, 14);
        g2.setColor(TIP_BORDER_COLOR);
        g2.drawRoundRect(boxX, boxY, boxWidth, boxHeight, 14, 14);

        g2.setColor(TIP_COLOR);
        int y = boxY + padY + fm.getAscent();
        for (String line : lines) {
            int x = (width - fm.stringWidth(line)) / 2;
            g2.drawString(line, x, y);
            y += lineHeight;
        }
    }

    private static List<String> wrapText(String text, FontMetrics fm, int maxWidth) {
        List<String> lines = new ArrayList<>();
        String[] words = text.split("\\s+");
        StringBuilder current = new StringBuilder();

        for (String word : words) {
            if (current.isEmpty()) {
                current.append(word);
            } else if (fm.stringWidth(current + " " + word) <= maxWidth) {
                current.append(' ').append(word);
            } else {
                lines.add(current.toString());
                current.setLength(0);
                current.append(word);
            }
        }
        if (!current.isEmpty()) {
            lines.add(current.toString());
        }
        return lines;
    }

    private void runMidpointOnce() {
        if (!midpointExecuted) {
            midpointExecuted = true;
            if (onMidpoint != null) {
                onMidpoint.run();
            }
        }
    }

    private static float clamp01(float v) {
        return Math.max(0.0f, Math.min(1.0f, v));
    }

    public boolean isActive() { return state != State.IDLE; }
    public State getState() { return state; }
    public float getAlpha() { return alpha; }
    public String getCurrentTip() { return currentTip; }
    public String getLabel() { return label; }
}