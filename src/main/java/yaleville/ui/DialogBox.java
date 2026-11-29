package yaleville.ui;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;

import javafx.scene.canvas.GraphicsContext;
import yaleville.assets.CharacterArt;
import yaleville.assets.CharacterArt.Face;
import yaleville.assets.Look;
import yaleville.assets.Pal;
import yaleville.assets.PixelFont;
import yaleville.assets.Px;
import yaleville.audio.Sfx;
import yaleville.story.Cast;

/*
 * Kotak dialog pixel: potret berekspresi (berkedip & bicara), papan nama berwarna, teks
 * mesin ketik, dan pilihan bernomor (klik, angka 1–5, atau panah + Enter).
 */
public final class DialogBox {
    public record Choice(String label, String icon, Runnable action, boolean enabled) {
        public Choice(String label, String icon, Runnable action) { this(label, icon, action, true); }
    }

    private boolean visible;
    private String speaker = Cast.NARRATOR, tag;
    private String text = "";
    private Face face = Face.SMILE;
    private double shown;
    private final List<Choice> choices = new ArrayList<>();
    private int selected;
    private double blinkT = 2, t;
    private Runnable onAdvance = () -> { };
    private final Function<String, Look> looks;
    private int blipCount;

    public DialogBox(Function<String, Look> looks) { this.looks = looks; }

    public void setOnAdvance(Runnable r) { onAdvance = r; }
    public boolean isVisible() { return visible; }
    public boolean isTyping() { return visible && shown < text.length(); }
    public boolean hasChoices() { return !choices.isEmpty(); }
    public String speaker() { return speaker; }
    public String text() { return text; }
    public List<Choice> choices() { return choices; }

    public void show(String speaker, String text, Face face, String tag) {
        this.speaker = speaker;
        this.text = text;
        this.face = face == null ? Face.SMILE : face;
        this.tag = tag;
        this.shown = 0;
        this.visible = true;
        choices.clear();
        selected = 0;
    }

    public void setChoices(List<Choice> cs) {
        choices.clear();
        choices.addAll(cs);
        selected = 0;
    }

    public void hide() {
        visible = false;
        choices.clear();
    }

    public void finish() { shown = text.length(); }

    public void update(double dt) {
        t += dt;
        blinkT -= dt;
        if (blinkT < -0.14) 
            blinkT = 2 + (t * 7) % 2.5;
        if (visible && shown < text.length()) {
            int before = (int) shown;
            shown = Math.min(text.length(), shown + dt * 52);
            if ((int) shown / 4 != before / 4 && !Cast.NARRATOR.equals(speaker)) {
                if (++blipCount % 2 == 0) Sfx.blip();
            }
        }
    }

    // Lanjut: selesaikan ketikan, atau lanjut ke baris berikutnya bila tidak ada pilihan
    public void advance() {
        if (!visible) return;
        if (isTyping()) { finish(); return; }
        if (!choices.isEmpty()) return;
        onAdvance.run();
    }

    public void choose(int index) {
        if (!visible || isTyping() || index < 0 || index >= choices.size()) 
            return;
        Choice c = choices.get(index);
        if (!c.enabled()) { Sfx.error(); return; }
        Sfx.click();
        c.action().run();
    }

    public void move(int d) {
        if (choices.isEmpty()) 
            return;
        selected = Math.floorMod(selected + d, choices.size());
        Sfx.blip();
    }

    public void confirm() {
        if (isTyping()) { 
            finish(); return; 
        }
        if (!choices.isEmpty()) 
            choose(selected);
        else advance();
    }

    // gambar
    public void draw(GraphicsContext g, UiManager ui, double uiW, double uiH) {
        if (!visible) return;
        boolean narrator = Cast.NARRATOR.equals(speaker) || Cast.BOARD.equals(speaker);
        int w = (int) Math.min(uiW - 24, 580), h = 82;
        double x = Math.round((uiW - w) / 2), y = Math.round(uiH - h - 8);
        ui.region(x, y, w, h, this::advance);
        Gfx.panel(g, x, y, w, h, Gfx.Style.PAPER);
        double tx = x + 12;
        if (!narrator) {
            // potret
            Look l = looks.apply(speaker);
            boolean talk = isTyping() && ((int) (t * 9)) % 2 == 0;
            Px p = CharacterArt.portrait(l, face, blinkT < 0, talk);
            Gfx.panel(g, x + 8, y + 8, 68, 68, Gfx.Style.WOOD);
            Gfx.fill(g, x + 11, y + 11, 62, 62, Px.lighter(Px.rgb(Cast.color(speaker)), 0.55));
            Gfx.fill(g, x + 11, y + 52, 62, 21, Px.lighter(Px.rgb(Cast.color(speaker)), 0.35));
            Gfx.image(g, p, x + 10, y + 10, 2);
            tx = x + 86;
        }
        // papan nama
        String name = Cast.name(speaker);
        int nw = Gfx.width(name) + 14;
        double nx = narrator ? x + 10 : x + 84, ny = y - 9;
        int nc = narrator ? Pal.UI_WOOD : Px.rgb(Cast.color(speaker));
        Gfx.panel(g, nx, ny, nw, 15, Gfx.Style.CHIP);
        Gfx.fill(g, nx + 1, ny + 1, nw - 2, 13, nc);
        Gfx.fill(g, nx + 1, ny + 1, nw - 2, 1, Px.lighter(nc, 0.35));
        Gfx.textOutline(g, name, nx + 7, ny + 3, Pal.WHITE, Px.darker(nc, 0.5));
        if (tag != null) {
            int tw = Gfx.chipWidth(tag);
            Gfx.chip(g, tag, x + w - tw - 12, y + 7, Pal.UI_GREEN, Pal.WHITE);
        }
        // teks
        int maxW = (int) (x + w - 14 - tx);
        String vis = text.substring(0, (int) shown);
        List<String> all = Gfx.wrap(text, maxW);
        int remaining = vis.length();
        int ly = (int) y + 12;
        for (String line : all) {
            if (remaining <= 0) break;
            String part = line.length() <= remaining ? line : line.substring(0, remaining);
            Gfx.text(g, part, tx, ly, Pal.UI_TEXT);
            remaining -= line.length() + 1;
            ly += PixelFont.LINE;
            if (ly > y + h - 14) break;
        }
        if (!isTyping() && choices.isEmpty() && ((int) (t * 2.5)) % 2 == 0) 
            Gfx.text(g, "▼", x + w - 18, y + h - 17, Pal.UI_WOOD2);
        if (!choices.isEmpty() && !isTyping()) 
            drawChoices(g, ui, uiW, x + w, y);
    }

    private void drawChoices(GraphicsContext g, UiManager ui, double uiW, double right, double top) {
        int cw = 0;
        for (Choice c : choices) 
            cw = Math.max(cw, Gfx.width(c.label()) + 40);
        cw = Math.min(cw, (int) uiW - 20);
        int ch = 15;
        int h = choices.size() * (ch + 2) + 10;
        double x = Math.round(right - cw), y = Math.round(top - h - 14);
        Gfx.panel(g, x, y, cw, h, Gfx.Style.PAPER);
        ui.block(x, y, cw, h);
        for (int i = 0; i < choices.size(); i++) {
            Choice c = choices.get(i);
            double cy = y + 5 + i * (ch + 2);
            boolean hov = ui.hovering(x + 5, cy, cw - 10, ch);
            if (hov) selected = i;
            boolean sel = i == selected;
            if (sel) Gfx.panel(g, x + 5, cy, cw - 10, ch, Gfx.Style.SLOT_SEL);
            int col = c.enabled() ? Pal.UI_TEXT : 0xFF9A8A7A;
            Gfx.text(g, (i + 1) + "", x + 9, cy + 3, Pal.UI_MUTED);
            if (c.icon() != null && yaleville.assets.IconArt.exists(c.icon())) Gfx.icon(g, c.icon(), x + 16, cy + 1);
            Gfx.text(g, c.label(), x + 31, cy + 3, col);
            if (sel) Gfx.text(g, "▶", x + cw - 14, cy + 3, Pal.UI_ORANGE);
            final int idx = i;
            ui.region(x + 5, cy, cw - 10, ch, () -> choose(idx));
        }
    }
}
