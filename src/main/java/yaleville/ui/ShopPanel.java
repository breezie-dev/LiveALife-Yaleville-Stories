package yaleville.ui;

import java.util.ArrayList;
import java.util.List;

import javafx.scene.canvas.GraphicsContext;
import yaleville.assets.CastLooks;
import yaleville.assets.CharacterArt;
import yaleville.assets.CharacterArt.Face;
import yaleville.assets.Pal;
import yaleville.model.Catalog;
import yaleville.model.Game;
import yaleville.model.Item;

// Swalayan: makanan & ramuan, butik pakaian, dan katalog dekorasi rumah
public final class ShopPanel {
    public enum Mode { FOOD, BOUTIQUE, CATALOG }

    private boolean visible;
    private Mode mode = Mode.FOOD;
    private int sub, scroll;
    private String note = "";
    private double happyT;
    private final UiActions act;

    public ShopPanel(UiActions act) { this.act = act; }

    public boolean isVisible() { return visible; }
    public Mode mode() { return mode; }

    public void open(Mode m) {
        mode = m;
        sub = 0;
        scroll = 0;
        visible = true;
        note = switch (m) {
            case FOOD -> "Selamat datang! Makanan hangat dan ramuan spesial, silakan dipilih.";
            case BOUTIQUE -> "Butik kecilku! Topi, jaket, celana, sepatu, dan tas untuk gaya bertualangmu.";
            case CATALOG -> "Katalog dekorasi rumah. Barang akan langsung dipasang di rumahmu.";
        };
    }

    public void close() { visible = false; }

    public void say(String text, boolean happy) {
        note = text;
        if (happy) happyT = 1.6;
    }

    public void draw(GraphicsContext g, UiManager ui, double uiW, double uiH, double time, double dt) {
        if (!visible) return;
        happyT = Math.max(0, happyT - dt);
        Gfx.fill(g, 0, 0, uiW, uiH, 0x88140C10);
        ui.block(0, 0, uiW, uiH);
        int w = (int) Math.min(uiW - 16, 470), h = (int) Math.min(uiH - 24, 300);
        double x = Math.round((uiW - w) / 2), y = Math.round((uiH - h) / 2);
        Gfx.panel(g, x, y, w, h, Gfx.Style.PAPER);
        ui.iconButton(g, x + w - 24, y + 4, "close", "Tutup  [Esc]", false, act::closePanels);
        // pedagang
        Gfx.panel(g, x + 8, y + 8, 44, 44, Gfx.Style.WOOD);
        Gfx.fill(g, x + 10, y + 10, 40, 40, 0xFFF6D6A8);
        boolean blink = ((int) (time * 10)) % 31 == 0;
        Gfx.image(g, CharacterArt.portrait(CastLooks.of("sari"), happyT > 0 ? Face.HAPPY : Face.SMILE, blink, happyT > 1.2), x + 14, y + 14);
        String title = switch (mode) {
            case FOOD -> "Swalayan";
            case BOUTIQUE -> "Butik Yaleville";
            case CATALOG -> "Katalog Dekorasi";
        };
        Gfx.textScaled(g, title, x + 60, y + 10, 1, Pal.UI_WOOD);
        Gfx.paragraph(g, note, x + 60, y + 22, w - 100, Pal.UI_TEXT);
        Game game = act.game();
        Gfx.panel(g, x + w - 92, y + 32, 64, 18, Gfx.Style.SLOT);
        Gfx.icon(g, "coin", x + w - 88, y + 35);
        Gfx.text(g, String.valueOf(game.getPlayer().getCoins()), x + w - 73, y + 37, Pal.UI_TEXT);
        if (game.getPlayer().hasPass(game.getDay())) Gfx.chip(g, "Community Pass: -50%", x + 60, y + 46, 0xFF8F72C9, Pal.WHITE);
        // sub-tab makanan/spesial
        double ly = y + 60;
        if (mode == Mode.FOOD) {
            String[] tabs = {"Makanan & Minuman", "Ramuan & Spesial"};
            double tx = x + 10;
            for (int i = 0; i < tabs.length; i++) {
                int tw = Gfx.width(tabs[i]) + 12;
                Gfx.panel(g, tx, ly, tw, 14, i == sub ? Gfx.Style.SLOT_SEL : Gfx.Style.SLOT);
                Gfx.text(g, tabs[i], tx + 6, ly + 3, i == sub ? Pal.UI_TEXT : Pal.UI_MUTED);
                final int idx = i;
                ui.region(tx, ly, tw, 14, () -> { sub = idx; scroll = 0; });
                tx += tw + 4;
            }
            ly += 18;
        }
        // daftar
        List<Row> rows = rows(game);
        int rowH = 30;
        int visibleRows = (int) ((y + h - 10 - ly) / rowH);
        int maxScroll = Math.max(0, rows.size() - visibleRows);
        scroll = Math.max(0, Math.min(maxScroll, scroll + ui.takeWheel()));
        for (int r = 0; r < visibleRows && r + scroll < rows.size(); r++) {
            Row row = rows.get(r + scroll);
            double ry = ly + r * rowH;
            Gfx.panel(g, x + 10, ry, w - 20, rowH - 3, Gfx.Style.SLOT);
            Gfx.icon(g, row.icon, x + 14, ry + 5);
            Gfx.text(g, row.name, x + 36, ry + 4, Pal.UI_TEXT);
            String d = row.desc;
            while (Gfx.width(d) > w - 170 && d.length() > 4) d = d.substring(0, d.length() - 2);
            if (!d.equals(row.desc)) d += "…";
            Gfx.text(g, d, x + 36, ry + 15, Pal.UI_MUTED);
            if (row.owned) {
                Gfx.chip(g, "Dimiliki ✓", x + w - 84, ry + 8, 0xFF5F9C4A, Pal.WHITE);
            } else {
                Gfx.icon(g, "coin", x + w - 126, ry + 8);
                Gfx.text(g, String.valueOf(row.price), x + w - 112, ry + 10, row.price <= game.getPlayer().getCoins() ? Pal.UI_TEXT : 0xFFC0463F);
                ui.button(g, x + w - 76, ry + 5, 60, 17, "Beli", true, row.buy);
            }
            ui.region(x + 10, ry, w - 100, rowH - 3, null, row.desc);
        }
        if (maxScroll > 0) {
            String hint = (scroll < maxScroll ? "▼ " : "") + "Gulir mouse untuk barang lain (" + (scroll + 1) + "/" + (maxScroll + 1) + ")";
            Gfx.text(g, hint, x + w - 14 - Gfx.width(hint), y + 54, Pal.UI_MUTED);
        }
    }

    private record Row(String icon, String name, String desc, int price, boolean owned, Runnable buy) {}

    private List<Row> rows(Game game) {
        List<Row> out = new ArrayList<>();
        if (mode == Mode.FOOD) {
            for (Item it : sub == 0 ? Item.CATALOG : Item.SPECIAL_SHOP) {
                String d = it.getDescription() + (it.getEnergy() > 0 ? "  (+" + it.getEnergy() + " energi)" : "");
                out.add(new Row(it.getId(), it.getName(), d, game.priceOf(it), false, () -> act.buyItem(it)));
            }
        } else {
            List<Catalog.Def> defs = mode == Mode.BOUTIQUE
                    ? Catalog.forSale(Catalog.Category.WARDROBE.toArray(new Catalog.Category[0]))
                    : Catalog.forSale(Catalog.Category.FURNITURE);
            for (Catalog.Def d : defs) {
                int price = game.getPlayer().hasPass(game.getDay()) ? (d.price() + 1) / 2 : d.price();
                out.add(new Row(d.id(), d.name(), d.description(), price, game.getCollection().has(d.id()), () -> act.buyUnlock(d)));
            }
        }
        return out;
    }
}
