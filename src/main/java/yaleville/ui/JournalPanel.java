package yaleville.ui;

import java.util.ArrayList;
import java.util.List;

import javafx.scene.canvas.GraphicsContext;
import yaleville.assets.CharacterArt;
import yaleville.assets.Pal;
import yaleville.assets.Px;
import yaleville.assets.WardrobeArt;
import yaleville.model.Achievement;
import yaleville.model.Catalog;
import yaleville.model.Collection;
import yaleville.model.Game;
import yaleville.model.Inventory;
import yaleville.model.Item;
import yaleville.model.Player;
import yaleville.quest.Quest;
import yaleville.quest.Tier;
import yaleville.story.Cast;

// Jurnal bertab: Tas (inventory), Quest, Prestasi, Koleksi, Prestasi Negatif, dan Profil
public final class JournalPanel {
    public static final int BAG = 0, QUEST = 1, ACHIEVEMENT = 2, COLLECTION = 3, NEGATIVE_ACHIEVEMENT = 4, PROFILE = 5;
    private static final String[] TABS = {"Tas", "Quest", "Prestasi", "Koleksi", "Prestasi Negatif", "Profil"};
    private static final String[] TAB_ICONS = {"bag", "quest", "trophy", "star", "trophy", "profile"};

    private boolean visible;
    private int tab;
    private int bagSel, questSel, colCat, scroll;
    private final UiActions act;

    public JournalPanel(UiActions act) { this.act = act; }

    public boolean isVisible() { return visible; }
    public int tab() { return tab; }
    public void open(int t) { tab = t; visible = true; scroll = 0; }
    public void close() { visible = false; }

    public void selectQuest(String id) {
        List<Quest> qs = act.game().getQuests();
        for (int i = 0; i < qs.size(); i++) if (qs.get(i).getId().equals(id)) questSel = i;
    }

    public void draw(GraphicsContext g, UiManager ui, double uiW, double uiH, double time) {
        if (!visible) return;
        Gfx.fill(g, 0, 0, uiW, uiH, 0x88140C10);
        ui.block(0, 0, uiW, uiH);
        int w = (int) Math.min(uiW - 16, 600), h = (int) Math.min(uiH - 30, 320);
        double x = Math.round((uiW - w) / 2), y = Math.round((uiH - h) / 2 + 8);
        // tab
        double tx = x + 12;
        for (int i = 0; i < TABS.length; i++) {
            int tw = Gfx.width(TABS[i]) + 28;
            boolean sel = i == tab;
            boolean hov = ui.hovering(tx, y - 18, tw, 20);
            double ty = y - (sel ? 18 : hov ? 16 : 14);
            Gfx.panel(g, tx, ty, tw, 24, sel ? Gfx.Style.PAPER : Gfx.Style.WOOD);
            Gfx.icon(g, TAB_ICONS[i], tx + 6, ty + 5);
            Gfx.text(g, TABS[i], tx + 20, ty + 6, sel ? Pal.UI_TEXT : Pal.CREAM2);
            final int idx = i;
            ui.region(tx, y - 18, tw, 18, () -> { tab = idx; scroll = 0; });
            tx += tw + 2;
        }
        Gfx.panel(g, x, y, w, h, Gfx.Style.PAPER);
        ui.block(x, y, w, h);
        ui.iconButton(g, x + w - 24, y + 4, "close", "Tutup  [Esc]", false, act::closePanels);
        double cx = x + 12, cy = y + 12, cw = w - 24, ch = h - 22;
        switch (tab) {
            case BAG -> bag(g, ui, cx, cy, cw, ch);
            case QUEST -> quests(g, ui, cx, cy, cw, ch);
            case ACHIEVEMENT -> achievements(g, ui, cx, cy, cw, ch);
            case COLLECTION -> collection(g, ui, cx, cy, cw, ch);
            case NEGATIVE_ACHIEVEMENT -> negativeAchievements(g, ui, cx, cy, cw, ch);
            default -> profile(g, ui, cx, cy, cw, ch, time);
        }
    }

    private static void heading(GraphicsContext g, String s, double x, double y) {
        Gfx.text(g, s, x, y, Pal.UI_WOOD);
        Gfx.fill(g, x, y + 10, Gfx.width(s), 1, Pal.UI_WOOD3);
    }

    // TAS
    private void bag(GraphicsContext g, UiManager ui, double x, double y, double w, double h) {
        Game game = act.game();
        Player p = game.getPlayer();
        Inventory inv = p.getInventory();
    
        heading(
                g,
                "Tas (" + inv.usedSlots() + "/" + inv.capacity()
                + " slot, maks " + Inventory.MAX_STACK + " per slot)",
                x,
                y
        );
    
        int cols = 4;
        int s = 40;
    
        int total = Math.max(inv.capacity(), 6)
                + (inv.capacity() < 9 ? 1 : 0);
    
        List<Inventory.ItemStack> st = inv.getStacks();
    
        if (bagSel >= st.size()) {
            bagSel = Math.max(0, st.size() - 1);
        }
    
        // Tampilan slot barang di tas.
        for (int i = 0; i < total; i++) {
            double sx = x + (i % cols) * (s + 4);
            double sy = y + 18 + (i / cols) * (s + 4);
    
            boolean locked = i >= inv.capacity();
    
            Gfx.panel(
                    g,
                    sx,
                    sy,
                    s,
                    s,
                    i == bagSel && i < st.size()
                            ? Gfx.Style.SLOT_SEL
                            : Gfx.Style.SLOT
            );
    
            if (locked) {
                Gfx.icon(g, "lock", sx + 14, sy + 14);
    
                ui.region(
                        sx,
                        sy,
                        s,
                        s,
                        null,
                        "Slot terkunci: dapatkan tas (Butik Swalayan) untuk slot tambahan"
                );
    
                continue;
            }
    
            if (i < st.size()) {
                Inventory.ItemStack it = st.get(i);
    
                boolean hov = ui.hovering(sx, sy, s, s);
    
                Gfx.icon(
                        g,
                        it.getItem().getId(),
                        sx + 4,
                        sy + 4 - (hov ? 1 : 0),
                        2
                );
    
                Gfx.textOutline(
                        g,
                        "x" + it.getCount(),
                        sx + s - 14,
                        sy + s - 11,
                        Pal.WHITE,
                        Pal.INK
                );
    
                final int idx = i;
    
                ui.region(
                        sx,
                        sy,
                        s,
                        s,
                        () -> bagSel = idx,
                        it.getItem().getName()
                );
            }
        }
    
        // Detail barang yang sedang dipilih.
        double dx = x + cols * (s + 4) + 14;
        double dw = w - (dx - x);
    
        Gfx.fill(g, dx - 8, y, 1, h, Pal.UI_PAPER2);
    
        if (st.isEmpty()) {
            Gfx.paragraph(
                    g,
                    "Tasmu masih kosong. Beli makanan dan ramuan di Swalayan, "
                    + "atau dapatkan hadiah dari quest.",
                    dx,
                    y + 4,
                    (int) dw - 8,
                    Pal.UI_MUTED
            );
        } else {
            Item it = st.get(bagSel).getItem();
    
            Gfx.icon(g, it.getId(), dx, y, 2);
            Gfx.textScaled(
                    g,
                    it.getName(),
                    dx + 38,
                    y + 2,
                    1,
                    Pal.UI_TEXT
            );
    
            String kind = switch (it.getKind()) {
                case FOOD -> "Makanan";
                case DRINK -> "Minuman";
                case SPECIAL -> "Item Spesial";
                case KEEPSAKE -> "Kenang-kenangan";
            };
    
            Gfx.chip(
                    g,
                    kind,
                    dx + 38,
                    y + 14,
                    it.getKind() == Item.Kind.SPECIAL
                            ? 0xFF8F72C9
                            : it.getKind() == Item.Kind.KEEPSAKE
                                    ? 0xFFC0463F
                                    : Pal.UI_GREEN,
                    Pal.WHITE
            );
    
            int ph = Gfx.paragraph(
                    g,
                    it.getDescription(),
                    dx,
                    y + 38,
                    (int) dw - 8,
                    Pal.UI_TEXT
            );
    
            if (it.getEnergy() > 0) {
                Gfx.icon(g, "energy", dx, y + 44 + ph);
    
                Gfx.text(
                        g,
                        "+" + it.getEnergy() + " energi"
                        + (game.getCollection().has("r_gizi")
                                ? " (+25% riset Gizi)"
                                : ""),
                        dx + 15,
                        y + 46 + ph,
                        0xFF4F8F3A
                );
            }
    
            // Lucky Charm memakai label Aktifkan.
            String useLabel = it.getEffect() == Item.Effect.LUCK
                    ? "Aktifkan"
                    : (it.isUsable() ? "Gunakan" : "Simpan");
    
            ui.button(
                    g,
                    dx,
                    y + 64 + ph,
                    90,
                    18,
                    useLabel,
                    it.isUsable(),
                    () -> act.useItem(it)
            );
        }
    
        // Ringkasan koin, pengetahuan, dan muatan keberuntungan.
        double by = y + h - 30;
    
        Gfx.panel(
                g,
                dx - 2,
                by,
                dw,
                28,
                Gfx.Style.SLOT
        );
    
        Gfx.icon(g, "coin", dx + 4, by + 8);
        Gfx.text(g, p.getCoins() + "", dx + 18, by + 10, Pal.UI_TEXT);
    
        Gfx.icon(g, "knowledge", dx + 50, by + 8);
        Gfx.text(
                g,
                p.getKnowledge() + " KP",
                dx + 64,
                by + 10,
                Pal.UI_TEXT
        );
    
        ui.region(
                dx + 48,
                by + 4,
                50,
                18,
                null,
                "Poin Pengetahuan: tukar di Sudut Riset perpustakaan"
        );
    
        Gfx.icon(g, "star", dx + 104, by + 8);
    
        Gfx.text(
                g,
                "Lucky x" + p.getLuckyCharges(),
                dx + 118,
                by + 10,
                Pal.UI_TEXT
        );
    
        ui.region(
                dx + 112,
                by + 4,
                58,
                20,
                null,
                p.getLuckyCharges() > 0
                        ? "Keberuntungan aktif: "
                        + p.getLuckyCharges()
                        + " quest berikutnya mendapat +50% koin saat hadiah diklaim."
                        : "Belum ada muatan keberuntungan. "
                        + "Aktifkan Lucky Charm dari Tas untuk mendapat 3 muatan."
        );
    
        if (p.hasPass(game.getDay())) {
            Gfx.chip(
                    g,
                    "Pass aktif -50%",
                    dx + 172,
                    by + 8,
                    0xFF8F72C9,
                    Pal.WHITE
            );
        }
    }
    // QUEST
    private void quests(GraphicsContext g, UiManager ui, double x, double y, double w, double h) {
        Game game = act.game();
        List<Quest> qs = game.getQuests();
        double lw = 200;
        heading(g, "Daftar Quest", x, y);
        int rowH = 19, visibleRows = (int) ((h - 18) / rowH);
        int maxScroll = Math.max(0, qs.size() - visibleRows);
        if (ui.mx > x && ui.mx < x + lw) scroll = Math.max(0, Math.min(maxScroll, scroll + ui.takeWheel()));
        for (int r = 0; r < visibleRows && r + scroll < qs.size(); r++) {
            int i = r + scroll;
            Quest q = qs.get(i);
            double ry = y + 16 + r * rowH;
            boolean sel = i == questSel;
            if (sel) Gfx.panel(g, x - 2, ry - 2, lw, rowH - 1, Gfx.Style.SLOT_SEL);
            else if (ui.hovering(x - 2, ry - 2, lw, rowH - 1)) Gfx.fill(g, x - 1, ry - 1, lw - 2, rowH - 3, 0x22000000);
            int tc = tierColor(q.getTier());
            Gfx.fill(g, x, ry, 3, 13, tc);
            String mark = stateMark(q, game);
            Gfx.text(g, mark, x + 6, ry + 2, stateColor(q, game));
            String t = q.getTitle();
            while (Gfx.width(t) > lw - 50 && t.length() > 4) t = t.substring(0, t.length() - 2);
            if (!t.equals(q.getTitle())) t += "…";
            Gfx.text(g, t, x + 16, ry + 2, q.getState() == Quest.State.DONE ? Pal.UI_MUTED : Pal.UI_TEXT);
            Gfx.text(g, q.isFromBoard() ? "Papan" : "Warga", x + lw - 34, ry + 2, Pal.UI_MUTED);
            final int idx = i;
            ui.region(x - 2, ry - 2, lw, rowH - 1, () -> questSel = idx);
        }
        if (maxScroll > 0) {
            double sh = (h - 18) * visibleRows / qs.size();
            double sy = y + 16 + (h - 18 - sh) * scroll / maxScroll;
            Gfx.fill(g, x + lw + 2, y + 16, 2, h - 18, Pal.UI_PAPER2);
            Gfx.fill(g, x + lw + 2, sy, 2, sh, Pal.UI_WOOD3);
        }
        // detail
        if (questSel >= qs.size()) questSel = 0;
        Quest q = qs.get(questSel);
        double dx = x + lw + 14, dw = w - lw - 14;
        Gfx.fill(g, dx - 6, y, 1, h, Pal.UI_PAPER2);
        Gfx.textScaled(g, q.getTitle(), dx, y, 1, Pal.UI_TEXT);
        double cx = dx;
        Gfx.chip(g, q.getTier().getLabel(), cx, y + 13, tierColor(q.getTier()), Pal.WHITE);
        cx += Gfx.chipWidth(q.getTier().getLabel()) + 3;
        String st = stateLabel(q, game);
        Gfx.chip(g, st, cx, y + 13, stateColor(q, game), Pal.WHITE);
        cx += Gfx.chipWidth(st) + 3;
        Gfx.text(g, "dari " + Cast.shortName(q.getGiverId()), cx + 2, y + 14, Pal.UI_MUTED);
        double cy = y + 30;
        cy += Gfx.paragraph(g, "\"" + q.getDescription() + "\"", dx, cy, (int) dw, Pal.UI_TEXT) + 4;
        Gfx.text(g, "Tujuan:", dx, cy, Pal.UI_WOOD);
        cy += 11;
        cy += Gfx.paragraph(g, q.objective(), dx + 6, cy, (int) dw - 6, Pal.UI_TEXT);
        Gfx.bar(g, dx + 6, cy + 2, Math.min(160, dw - 50), 7, q.progressRatio(), 0xFF6FA8E0);
        Gfx.text(g, q.progressText(), dx + 12 + Math.min(160, dw - 50), cy + 1, Pal.UI_MUTED);
        cy += 14;
        Gfx.text(g, "Petunjuk:", dx, cy, Pal.UI_WOOD);
        cy += 11;
        cy += Gfx.paragraph(g, q.getHint(), dx + 6, cy, (int) dw - 6, Pal.UI_MUTED) + 3;
        Gfx.text(g, "Hadiah:", dx, cy, Pal.UI_WOOD);
        cy += 11;
        List<String> rw = new ArrayList<>();
        rw.add(q.xpReward() + " XP" + (q.getBonus().coins() > 0 ? ", " + q.getBonus().coins() + " koin" : " + koin") + " + bonus streak");
        rw.addAll(game.describeReward(q.getBonus()));
        for (String r : rw) {
            if (r.contains(" XP") && rw.indexOf(r) > 0) continue;
            Gfx.icon(g, rw.indexOf(r) == 0 ? "xp" : "gift", dx + 4, cy - 2);
            Gfx.text(g, r, dx + 19, cy, Pal.UI_TEXT);
            cy += 13;
            if (cy > y + h - 26) break;
        }
        if (q.isFromBoard() && q.getState() == Quest.State.READY) {
            ui.button(g, dx + dw - 104, y + h - 22, 100, 20, "Klaim hadiah!", true, () -> act.claimQuest(q));
        } else if (q.isFromBoard() && q.getState() == Quest.State.AVAILABLE) {
            Gfx.text(g, "Ambil quest ini di Papan Quest alun-alun.", dx, y + h - 14, Pal.UI_MUTED);
        }
    }

    public static int tierColor(Tier t) {
        return switch (t) {
            case HARIAN -> 0xFF5F9C4A;
            case MINGGUAN -> 0xFF4F7FC0;
            case EPIC -> 0xFFB0463F;
        };
    }

    private static String stateMark(Quest q, Game g) {
        if (q.getState() == Quest.State.DONE) return "✓";
        if (q.getState() == Quest.State.AVAILABLE) return "!";
        if (q.getState() == Quest.State.READY || q.canTurnIn(g.getPlayer().getInventory())) return "★";
        return "•";
    }

    private static String stateLabel(Quest q, Game g) {
        if (q.getState() == Quest.State.DONE) return "Selesai";
        if (q.getState() == Quest.State.AVAILABLE) return "Tersedia";
        if (q.getState() == Quest.State.READY || q.canTurnIn(g.getPlayer().getInventory())) return "Siap lapor";
        return "Berjalan";
    }

    private static int stateColor(Quest q, Game g) {
        if (q.getState() == Quest.State.DONE) return 0xFF8A7A6A;
        if (q.getState() == Quest.State.AVAILABLE) return 0xFFE39A3B;
        if (q.getState() == Quest.State.READY || q.canTurnIn(g.getPlayer().getInventory())) return 0xFF4F8F3A;
        return 0xFF4F7FC0;
    }

    // PRESTASI (POSITIF)
    private void achievements(GraphicsContext g, UiManager ui, double x, double y, double w, double h) {
        List<Achievement> as = act.game().getAchievements().stream()
                .filter(a -> !a.isNegative())
                .toList();
        long n = as.stream().filter(Achievement::isUnlocked).count();
        heading(g, "Prestasi  " + n + "/" + as.size(), x, y);
        int cols = 4, visibleRows = 4;
        int totalRows = (as.size() + cols - 1) / cols;
        int maxScroll = Math.max(0, totalRows - visibleRows);
        scroll = Math.max(0, Math.min(maxScroll, scroll + ui.takeWheel()));
        double gridW = maxScroll > 0 ? w - 6 : w;
        double cw = (gridW - (cols - 1) * 4) / cols;
        double chh = Math.min(62, (h - 18) / (double) visibleRows - 4);
        for (int i = scroll * cols; i < as.size(); i++) {
            int row = i / cols - scroll;
            if (row >= visibleRows) break;
            Achievement a = as.get(i);
            double ax = x + (i % cols) * (cw + 4), ay = y + 16 + row * (chh + 4);
            boolean on = a.isUnlocked();
            Gfx.panel(g, ax, ay, cw, chh, on ? Gfx.Style.SLOT_SEL : Gfx.Style.SLOT);
            Gfx.icon(g, on ? "trophy" : "lock", ax + 4, ay + 4);
            String nm = a.getName();
            while (Gfx.width(nm) > cw - 24 && nm.length() > 4) nm = nm.substring(0, nm.length() - 2);
            if (!nm.equals(a.getName())) nm += "…";
            Gfx.text(g, nm, ax + 19, ay + 5, on ? Pal.UI_TEXT : Pal.UI_MUTED);
            List<String> d = Gfx.wrap(a.getDescription(), (int) cw - 10);
            for (int k = 0; k < Math.min(2, d.size()); k++) Gfx.text(g, d.get(k), ax + 5, ay + 18 + k * 10, on ? 0xFF5A4636 : 0xFF9A8A7A);
            List<String> rw = a.getReward().describe();
            if (!rw.isEmpty() && chh > 46) {
                String r = rw.get(0);
                while (Gfx.width(r) > cw - 22 && r.length() > 4) r = r.substring(0, r.length() - 2);
                Gfx.icon(g, "gift", ax + 4, ay + chh - 15);
                Gfx.text(g, r, ax + 18, ay + chh - 13, on ? 0xFF4F8F3A : 0xFF9A8A7A);
            }
            ui.region(ax, ay, cw, chh, null, on ? "Terbuka! " + String.join(", ", rw) : "Hadiah: " + String.join(", ", rw));
        }
        if (maxScroll > 0) {
            double trackH = h - 18;
            double sh = trackH * visibleRows / totalRows;
            double sy = y + 16 + (trackH - sh) * scroll / maxScroll;
            Gfx.fill(g, x + w - 2, y + 16, 2, trackH, Pal.UI_PAPER2);
            Gfx.fill(g, x + w - 2, sy, 2, sh, Pal.UI_WOOD3);
        }
    }

    // KOLEKSI
    private static final String[] COL_TABS = {"Lencana", "Dekorasi", "Lemari", "Gaya", "Riset"};

    private void collection(GraphicsContext g, UiManager ui, double x, double y, double w, double h) {
        Collection c = act.game().getCollection();
        heading(g, "Koleksi  (" + c.collectibleCount() + " item)", x, y);
        double tx = x + 140;
        for (int i = 0; i < COL_TABS.length; i++) {
            int tw = Gfx.width(COL_TABS[i]) + 10;
            boolean sel = i == colCat;
            Gfx.panel(g, tx, y - 2, tw, 13, sel ? Gfx.Style.SLOT_SEL : Gfx.Style.SLOT);
            Gfx.text(g, COL_TABS[i], tx + 5, y + 1, sel ? Pal.UI_TEXT : Pal.UI_MUTED);
            final int idx = i;
            ui.region(tx, y - 2, tw, 13, () -> { colCat = idx; scroll = 0; });
            tx += tw + 3;
        }
        List<Catalog.Def> defs = new ArrayList<>();
        switch (colCat) {
            case 0 -> defs.addAll(Catalog.byCategory(Catalog.Category.BADGE));
            case 1 -> defs.addAll(Catalog.byCategory(Catalog.Category.FURNITURE));
            case 2 -> {
                for (Catalog.Category k : Catalog.Category.WARDROBE)
                    defs.addAll(Catalog.byCategory(k));
            }
            case 3 -> {
                for (Catalog.Category k : new Catalog.Category[]{Catalog.Category.TITLE, Catalog.Category.FRAME, Catalog.Category.EFFECT})
                    defs.addAll(Catalog.byCategory(k));
            }
            default -> defs.addAll(Catalog.byCategory(Catalog.Category.RESEARCH));
        }
        int cols = 2, rowH = 26;
        double cw = (w - 6) / cols;
        boolean decorTab = colCat == 1;
        if (decorTab) {
            Gfx.text(g, "Klik item untuk tampil/simpan; panah untuk pindah di permukaan yang sesuai.", x, y + 13, Pal.UI_MUTED);
        }
        double listY = y + (decorTab ? 30 : 18);
        int listH = (int) (h - (decorTab ? 34 : 20));
        int rows = Math.max(1, listH / rowH);
        int maxScroll = Math.max(0, (defs.size() + 1) / cols - rows);
        scroll = Math.max(0, Math.min(maxScroll, scroll + ui.takeWheel()));
        for (int i = scroll * cols; i < defs.size(); i++) {
            int r = i / cols - scroll;
            if (r >= rows) break;
            Catalog.Def d = defs.get(i);
            boolean has = c.has(d.id());
            boolean shown = decorTab && has && c.isHomeDecorationVisible(d.id());
            double ix = x + (i % cols) * (cw + 6), iy = listY + r * rowH;
            Gfx.panel(g, ix, iy, cw, rowH - 3, has ? Gfx.Style.SLOT_SEL : Gfx.Style.SLOT);
            if (has) Gfx.icon(g, d.id(), ix + 3, iy + 3);
            else {
                g.setGlobalAlpha(0.35);
                Gfx.icon(g, d.id(), ix + 3, iy + 3);
                g.setGlobalAlpha(1);
            }
            Gfx.text(g, d.name(), ix + 23, iy + 2, has ? Pal.UI_TEXT : Pal.UI_MUTED);
            String sub;
            Catalog.DecorLayout decorLayout = decorTab ? Catalog.homeDecorationLayout(d.id()) : null;
            int position = decorTab && decorLayout != null ? c.homeDecorationPosition(d.id()) : 0;
            boolean canMove = decorTab && has && decorLayout != null && decorLayout.spots().size() > 1;
            if (decorTab && has && decorLayout != null) {
                String state = shown ? "Tampil" : "Disimpan";
                sub = state + " • " + decorLayout.surface().label() + " • " + (position + 1) + "/" + decorLayout.spots().size();
            } else {
                sub = has ? (d.description().isEmpty() ? d.category().label() : d.description()) : "Cara: " + d.source();
            }
            if (colCat == 4) sub = (has ? "Dikuasai • " : d.price() + " KP • ") + d.description();
            double subMax = cw - (canMove ? 54 : 28);
            while (Gfx.width(sub) > subMax && sub.length() > 4) sub = sub.substring(0, sub.length() - 2);
            Gfx.text(g, sub, ix + 23, iy + 12, has ? (decorTab && !shown ? 0xFF9A8A7A : 0xFF5A7A4A) : 0xFF9A8A7A);
            if (has) Gfx.text(g, decorTab ? (shown ? "●" : "○") : "✓", ix + cw - (canMove ? 30 : 10), iy + 2,
                    decorTab && !shown ? 0xFF9A8A7A : 0xFF4F8F3A);
            Runnable action = decorTab && has ? () -> act.toggleHomeDecoration(d.id()) : null;
            String tip = decorTab && has
                    ? (shown ? "Sedang ditampilkan. Klik untuk menyimpan dekorasi ini." : "Sedang disimpan. Klik untuk menampilkan dekorasi ini.")
                    : (d.description().isEmpty() ? d.source() : d.description());
            ui.region(ix, iy, cw, rowH - 3, action, tip);
            if (canMove) {
                double leftX = ix + cw - 25, rightX = ix + cw - 13, btnY = iy + 7;
                Gfx.panel(g, leftX, btnY, 10, 12, Gfx.Style.WOOD);
                Gfx.textCenter(g, "‹", leftX + 5, btnY + 2, Pal.WHITE);
                Gfx.panel(g, rightX, btnY, 10, 12, Gfx.Style.WOOD);
                Gfx.textCenter(g, "›", rightX + 5, btnY + 2, Pal.WHITE);
                ui.region(leftX - 1, btnY - 1, 12, 14, () -> act.moveHomeDecoration(d.id(), -1),
                        "Pindah ke posisi sebelumnya pada permukaan " + decorLayout.surface().label() + ".");
                ui.region(rightX - 1, btnY - 1, 12, 14, () -> act.moveHomeDecoration(d.id(), 1),
                        "Pindah ke posisi berikutnya pada permukaan " + decorLayout.surface().label() + ".");
            }
        }
    }

    // PRESTASI NEGATIF
    private void negativeAchievements(GraphicsContext g, UiManager ui, double x, double y, double w, double h) {
        List<Achievement> neg = act.game().getAchievements().stream()
                .filter(Achievement::isNegative)
                .toList();
        long n = neg.stream().filter(Achievement::isUnlocked).count();
        heading(g, "Prestasi Negatif  " + n + "/" + neg.size(), x, y);
        int introH = Gfx.paragraph(g, "Catatan kejadian kocak atau kurang beruntung selama hidup di Yaleville. Tidak memberi hadiah, cukup jadi pengingat!", x, y + 16, (int) w, Pal.UI_MUTED);
        double listY = y + 22 + introH;
        double listH = h - (listY - y);
        if (neg.isEmpty()) {
            Gfx.text(g, "Belum ada prestasi negatif.", x, listY + 4, Pal.UI_MUTED);
            return;
        }
        int cols = 2, rowH = 74;
        int visibleRows = Math.max(1, (int) ((listH + 4) / rowH));
        int totalRows = (neg.size() + cols - 1) / cols;
        int maxScroll = Math.max(0, totalRows - visibleRows);
        scroll = Math.max(0, Math.min(maxScroll, scroll + ui.takeWheel()));
        double gridW = maxScroll > 0 ? w - 6 : w;
        double cw = (gridW - (cols - 1) * 6) / cols;
        double chh = rowH - 4;
        for (int i = scroll * cols; i < neg.size(); i++) {
            int row = i / cols - scroll;
            if (row >= visibleRows) break;
            Achievement a = neg.get(i);
            double ax = x + (i % cols) * (cw + 6);
            double ay = listY + row * rowH;
            boolean on = a.isUnlocked();
            Gfx.panel(g, ax, ay, cw, chh, on ? Gfx.Style.SLOT_SEL : Gfx.Style.SLOT);
            Gfx.fill(g, ax + 2, ay + 2, 3, chh - 4, on ? 0xFFB0463F : 0xFFC5B49E);
            Gfx.icon(g, on ? "trophy" : "lock", ax + 8, ay + 6);
            String badge = on ? "Tercapai" : "Terkunci";
            int bw = Gfx.chipWidth(badge);
            Gfx.chip(g, badge, ax + cw - bw - 6, ay + 6, on ? 0xFFB0463F : 0xFFA49482, Pal.WHITE);
            String nm = a.getName();
            double maxNameW = cw - 34 - bw;
            while (Gfx.width(nm) > maxNameW && nm.length() > 4) nm = nm.substring(0, nm.length() - 2);
            if (!nm.equals(a.getName())) nm += "…";
            Gfx.text(g, nm, ax + 23, ay + 7, on ? 0xFF8C2D27 : Pal.UI_MUTED);
            List<String> lines = Gfx.wrap(a.getDescription(), (int) cw - 18);
            for (int k = 0; k < Math.min(2, lines.size()); k++) {
                Gfx.text(g, lines.get(k), ax + 10, ay + 24 + k * 11, on ? Pal.UI_TEXT : 0xFF9A8A7A);
            }
            String progress = null;
            int awake = act.game().getClock().getAwakeMinutes();
            if ("neg_kalong".equals(a.getId())) progress = "Tanpa tidur: " + formatAwake(awake) + " / 24j";
            if ("neg_zombie".equals(a.getId())) progress = "Tanpa tidur: " + formatAwake(awake) + " / 48j";
            if (progress != null) Gfx.text(g, progress, ax + 10, ay + chh - 12, on ? 0xFF8C2D27 : 0xFF8A6848);
            ui.region(ax, ay, cw, chh, null, (on ? "Tercapai: " : "Belum terbuka: ") + a.getDescription());
        }
        if (maxScroll > 0) {
            double sh = listH * visibleRows / totalRows;
            double sy = listY + (listH - sh) * scroll / maxScroll;
            Gfx.fill(g, x + w - 2, listY, 2, listH, Pal.UI_PAPER2);
            Gfx.fill(g, x + w - 2, sy, 2, sh, Pal.UI_WOOD3);
        }
    }

    private static String formatAwake(int minutes) {
        int safe = Math.max(0, minutes);
        int hours = safe / 60;
        int mins = safe % 60;
        return mins == 0 ? hours + "j" : hours + "j " + mins + "m";
    }

    // PROFIL
    private void profile(GraphicsContext g, UiManager ui, double x, double y, double w, double h, double time) {
        Game game = act.game();
        Player p = game.getPlayer();
        Collection c = game.getCollection();
        // panggung karakter
        Gfx.panel(g, x, y, 112, 134, Gfx.Style.SLOT);
        Gfx.fill(g, x + 2, y + 2, 108, 90, 0xFFCFE6F2);
        Gfx.fill(g, x + 2, y + 92, 108, 40, 0xFF9CCB7A);
        Gfx.fill(g, x + 22, y + 112, 68, 6, 0x33000000);
        int[] dirs = {CharacterArt.DOWN, CharacterArt.RIGHT, CharacterArt.UP, CharacterArt.LEFT};
        int dir = dirs[(int) (time / 1.6) % 4];
        int frame = ((int) (time * 6)) % 2 == 0 ? CharacterArt.STEP_A : CharacterArt.STEP_B;
        if (((int) (time / 1.6)) % 2 == 0) frame = ((int) (time * 1.5)) % 2 == 0 ? CharacterArt.STAND : CharacterArt.BREATH;
        Gfx.image(g, CharacterArt.frames(act.playerLook())[dir][frame], x + 24, y + 20, 4);
        String name = "arka".equals(p.getAvatar()) ? "Arka" : "Nara";
        Gfx.textCenter(g, name + "  •  Level " + p.getLevel(), x + 56, y + 122, Pal.UI_TEXT);
        // lemari
        double wx = x + 122;
        heading(g, "Lemari & Gaya", wx, y);
        List<Catalog.Category> wear = Catalog.Category.WARDROBE;
        double ry = y + 16;
        for (Catalog.Category k : wear) {
            List<String> opts = new ArrayList<>();
            opts.add(null);
            opts.addAll(c.unlockedIn(k));
            String cur = c.equipped(k);
            cycler(g, ui, wx, ry, k.label(), cur == null ? "Tidak dipakai" : Catalog.get(cur).name(), opts.size() > 1,
                    d -> act.equip(k, opts.get(Math.floorMod(opts.indexOf(cur) + d, opts.size()))));
            ry += 18;
        }
        List<String> titles = new ArrayList<>();
        titles.add("");
        titles.addAll(c.unlockedIn(Catalog.Category.TITLE));
        String ct = c.title() == null ? "" : c.title();
        cycler(g, ui, wx, ry, "Gelar", ct.isEmpty() ? p.getTitle() + " (otomatis)" : Catalog.get(ct).name(), titles.size() > 1,
                d -> act.setTitle(titles.get(Math.floorMod(titles.indexOf(ct) + d, titles.size()))));
        ry += 18;
        List<String> frames = c.unlockedIn(Catalog.Category.FRAME);
        cycler(g, ui, wx, ry, "Bingkai", Catalog.get(c.frame()).name(), frames.size() > 1,
                d -> act.setFrame(frames.get(Math.floorMod(frames.indexOf(c.frame()) + d, frames.size()))));
        ry += 18;
        List<String> fx = c.unlockedIn(Catalog.Category.EFFECT);
        cycler(g, ui, wx, ry, "Efek", Catalog.get(c.effect()).name(), fx.size() > 1,
                d -> act.setEffect(fx.get(Math.floorMod(fx.indexOf(c.effect()) + d, fx.size()))));
        ry += 24;
        outfitCard(g, wx, ry, 188, Math.min(86, y + h - ry - 4), c, time);
        // statistik
        double sy = y + 148;
        heading(g, "Statistik", x, sy);
        String[][] stats = {
                {"Hari di Yaleville", String.valueOf(game.getDay())},
                {"Quest selesai", String.valueOf(game.getCompletedCount())},
                {"Streak", game.getStreak() + " hari"},
                {"Latihan gym", String.valueOf(game.stat("act.GYM"))},
                {"Sesi belajar/baca", String.valueOf(game.stat("act.STUDY") + game.stat("act.READ"))},
                {"Poin Pengetahuan", String.valueOf(p.getKnowledge())},
                {"Energi maksimum", String.valueOf(p.getMaxEnergy())}};
        for (int i = 0; i < stats.length; i++) {
            double ly = sy + 15 + i * 11;
            if (ly > y + h - 10) break;
            Gfx.text(g, stats[i][0], x, ly, Pal.UI_MUTED);
            Gfx.text(g, stats[i][1], x + 112 - Gfx.width(stats[i][1]), ly, Pal.UI_TEXT);
        }
        // persahabatan
        double hx = wx + 196;
        if (hx + 120 > x + w) hx = x + w - 150;
        heading(g, "Persahabatan", hx, y);
        int i = 0;
        for (Cast.Npc n : Cast.all()) {
            double ly = y + 16 + i * 17;
            if (ly > y + h - 14) break;
            Gfx.text(g, n.shortName(), hx, ly + 2, Pal.UI_TEXT);
            int hearts = game.hearts(n.id());
            for (int k = 0; k < 10; k++) {
                double hx2 = hx + 58 + k * 9;
                Gfx.text(g, k < hearts ? "♥" : "♡", hx2, ly + 2, k < hearts ? 0xFFE0573F : 0xFFC8B49A);
            }
            ui.region(hx, ly, 150, 14, null, n.role() + " • " + game.friendship().getOrDefault(n.id(), 0) + "/100"
                    + (n.main() ? (game.flag("heart:" + n.id()) ? " • cerita hati terbuka" : " • cerita hati di 3♥") : ""));
            i++;
        }
    }

    // Kartu pakaian yang sedang dipakai: memakai gambar pakaian resolusi penuh bila ada (aset pemain)
    private void outfitCard(GraphicsContext g, double x, double y, double w, double h, Collection c, double time) {
        if (h < 40) return;
        Gfx.panel(g, x, y, w, h, Gfx.Style.SLOT);
        String id = c.equipped(Catalog.Category.OUTFIT);
        Gfx.fill(g, x + 3, y + 3, 64, h - 6, 0xFFFDF0BB);
        if (id == null) {
            Gfx.text(g, "Belum memakai", x + 74, y + 6, Pal.UI_TEXT);
            Gfx.paragraph(g, "Pakaian hadiah quest muncul di sini. Coba quest Bu Rahma, Naya, Kakek Anto, atau Healthy Lifestyle.",
                    x + 74, y + 18, (int) w - 78, Pal.UI_MUTED);
            return;
        }
        Catalog.Def d = Catalog.get(id);
        Px art = WardrobeArt.garment(id);
        double bob = Math.round(Math.sin(time * 2) * 1);
        if (art != null) {
            int k = art.h * 2 <= h - 8 ? 2 : 1;
            Gfx.image(g, art, Math.round(x + 35 - art.w * k / 2.0), Math.round(y + h / 2.0 - art.h * k / 2.0 + bob), k);
        } else {
            Gfx.icon(g, id, Math.round(x + 35 - 16), Math.round(y + h / 2.0 - 16 + bob), 2);
        }
        Gfx.text(g, d.name(), x + 74, y + 6, Pal.UI_TEXT);
        Gfx.paragraph(g, d.description(), x + 74, y + 18, (int) w - 78, Pal.UI_MUTED);
    }

    private interface Cycle { void step(int d); }

    private void cycler(GraphicsContext g, UiManager ui, double x, double y, String label, String value, boolean enabled, Cycle c) {
        Gfx.text(g, label, x, y + 3, Pal.UI_MUTED);
        double bx = x + 48;
        Gfx.panel(g, bx, y, 140, 15, Gfx.Style.SLOT);
        String v = value;
        while (Gfx.width(v) > 104 && v.length() > 4) v = v.substring(0, v.length() - 2);
        Gfx.text(g, v, bx + (140 - Gfx.width(v)) / 2.0, y + 3, Pal.UI_TEXT);
        boolean hl = enabled && ui.hovering(bx + 1, y + 1, 14, 13), hr = enabled && ui.hovering(bx + 125, y + 1, 14, 13);
        Gfx.text(g, "←", bx + 4, y + 3, enabled ? (hl ? Pal.UI_ORANGE : Pal.UI_WOOD) : 0xFFC8B49A);
        Gfx.text(g, "→", bx + 130, y + 3, enabled ? (hr ? Pal.UI_ORANGE : Pal.UI_WOOD) : 0xFFC8B49A);
        if (enabled) {
            ui.region(bx + 1, y + 1, 14, 13, () -> c.step(-1));
            ui.region(bx + 125, y + 1, 14, 13, () -> c.step(1));
        }
    }
}
