package yaleville.ui;

import javafx.scene.canvas.GraphicsContext;
import yaleville.assets.Pal;

// Dialog konfirmasi modal dengan dua tombol
public final class ConfirmDialog {
    private boolean visible;
    private String title, message, okLabel;
    private Runnable onOk;

    public boolean isVisible() { return visible; }

    public void ask(String title, String message, String okLabel, Runnable onOk) {
        this.title = title;
        this.message = message;
        this.okLabel = okLabel;
        this.onOk = onOk;
        visible = true;
    }

    public void hide() { visible = false; }

    public void confirm() {
        visible = false;
        if (onOk != null) onOk.run();
    }

    public void draw(GraphicsContext g, UiManager ui, double uiW, double uiH) {
        if (!visible) return;
        Gfx.fill(g, 0, 0, uiW, uiH, 0x99140C10);
        ui.block(0, 0, uiW, uiH);
        int w = 300;
        int mh = Gfx.wrap(message, w - 30).size() * 11;
        int h = 66 + mh;
        double x = Math.round((uiW - w) / 2), y = Math.round((uiH - h) / 2);
        Gfx.panel(g, x, y, w, h, Gfx.Style.PAPER);
        Gfx.textScaled(g, title, x + 14, y + 12, 1, Pal.UI_WOOD);
        Gfx.paragraph(g, message, x + 14, y + 28, w - 30, Pal.UI_TEXT);
        ui.button(g, x + w - 214, y + h - 30, 100, 20, okLabel, true, this::confirm);
        ui.button(g, x + w - 108, y + h - 30, 94, 20, "Batal", true, this::hide);
    }
}
