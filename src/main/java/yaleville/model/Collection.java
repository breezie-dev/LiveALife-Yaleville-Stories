package yaleville.model;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/*
 * Koleksi pemain: semua yang sudah dibuka dari {@link Catalog} beserta yang sedang dipakai
 * (kosmetik per slot, gelar, bingkai profil, efek visual).
 */
public class Collection {
    private final Set<String> unlocked = new LinkedHashSet<>();
    // Dekorasi yang disimpan tidak ditampilkan di rumah; item baru/legacy tetap tampil secara default.
    private final Set<String> hiddenHomeDecorations = new LinkedHashSet<>();
    private final Map<String, Integer> homeDecorationPositions = new java.util.LinkedHashMap<>();
    private final Map<Catalog.Category, String> equipped = new EnumMap<>(Catalog.Category.class);
    private String title = "";
    private String frame = "fr_kayu";
    private String effect = "fx_none";

    public Collection() {
        unlocked.add("fr_kayu");
        unlocked.add("fx_none");
    }

    // Membuka item; true jika baru terbuka
    public boolean unlock(String id) {
        if (Catalog.get(id) == null) return false;
        return unlocked.add(id);
    }

    public boolean has(String id) { return unlocked.contains(id); }

    /** True when an owned furniture item is currently displayed in the player's home. */
    public boolean isHomeDecorationVisible(String id) {
        Catalog.Def def = Catalog.get(id);
        return has(id) && def != null && def.category() == Catalog.Category.FURNITURE
                && !hiddenHomeDecorations.contains(id);
    }

    /** Toggle a purchased/unlocked furniture item between displayed and stored. */
    public boolean toggleHomeDecoration(String id) {
        Catalog.Def def = Catalog.get(id);
        if (!has(id) || def == null || def.category() != Catalog.Category.FURNITURE) return false;
        if (!hiddenHomeDecorations.remove(id)) hiddenHomeDecorations.add(id);
        return true;
    }

    /** Restore visibility state from a save while validating that each item is owned furniture. */
    public void restoreHiddenHomeDecorations(String[] ids) {
        hiddenHomeDecorations.clear();
        if (ids == null) return;
        for (String id : ids) {
            Catalog.Def def = Catalog.get(id);
            if (has(id) && def != null && def.category() == Catalog.Category.FURNITURE) {
                hiddenHomeDecorations.add(id);
            }
        }
    }

    public Set<String> hiddenHomeDecorations() { return hiddenHomeDecorations; }

    /** Indeks titik penempatan yang valid untuk item dekorasi yang dimiliki. */
    public int homeDecorationPosition(String id) {
        Catalog.DecorLayout layout = Catalog.homeDecorationLayout(id);
        if (layout == null || layout.spots().isEmpty()) return 0;
        return Math.floorMod(homeDecorationPositions.getOrDefault(id, 0), layout.spots().size());
    }

    /** Pindah ke titik berikutnya pada permukaan yang sama; tidak menerima item non-dekorasi. */
    public boolean moveHomeDecorationPosition(String id, int direction) {
        Catalog.Def def = Catalog.get(id);
        Catalog.DecorLayout layout = Catalog.homeDecorationLayout(id);
        if (!has(id) || def == null || def.category() != Catalog.Category.FURNITURE
                || layout == null || layout.spots().size() < 2 || direction == 0) return false;
        int next = Math.floorMod(homeDecorationPosition(id) + Integer.signum(direction), layout.spots().size());
        homeDecorationPositions.put(id, next);
        return true;
    }

    /** Pulihkan indeks posisi dari save lama/baru; nilai di luar daftar aman dikembalikan ke rentang valid. */
    public void restoreHomeDecorationPositions(String[] entries) {
        homeDecorationPositions.clear();
        if (entries == null) return;
        for (String entry : entries) {
            if (entry == null || entry.isBlank()) continue;
            String[] parts = entry.split(":", 2);
            if (parts.length != 2) continue;
            Catalog.Def def = Catalog.get(parts[0]);
            Catalog.DecorLayout layout = Catalog.homeDecorationLayout(parts[0]);
            if (!has(parts[0]) || def == null || def.category() != Catalog.Category.FURNITURE
                    || layout == null || layout.spots().isEmpty()) continue;
            try { homeDecorationPositions.put(parts[0], Math.floorMod(Integer.parseInt(parts[1]), layout.spots().size())); }
            catch (NumberFormatException ignored) { /* indeks save rusak diabaikan */ }
        }
    }

    public Map<String, Integer> homeDecorationPositions() { return Map.copyOf(homeDecorationPositions); }

    /** Replace a previously unlocked cosmetic while preserving its equipped slot. */
    public boolean replaceUnlock(String oldId, String newId) {
        if (!unlocked.contains(oldId) || Catalog.get(newId) == null) return false;
        unlocked.remove(oldId);
        unlocked.add(newId);
        equipped.replaceAll((slot, equippedId) -> oldId.equals(equippedId) ? newId : equippedId);
        return true;
    }

    public Set<String> unlocked() { return unlocked; }

    public List<String> unlockedIn(Catalog.Category c) {
        List<String> out = new ArrayList<>();
        for (String id : unlocked) {
            Catalog.Def d = Catalog.get(id);
            if (d != null && d.category() == c) out.add(id);
        }
        return out;
    }

    // Jumlah koleksi (tanpa item bawaan dan riset)
    public int collectibleCount() {
        int n = 0;
        for (String id : unlocked) {
            Catalog.Def d = Catalog.get(id);
            if (d == null || id.equals("fr_kayu") || id.equals("fx_none") || d.category() == Catalog.Category.RESEARCH) continue;
            n++;
        }
        return n;
    }

    // Memakai/melepas kosmetik. id null = lepas
    public boolean equip(Catalog.Category slot, String id) {
        if (id == null) {
            equipped.remove(slot);
            return true;
        }
        Catalog.Def d = Catalog.get(id);
        if (d == null || d.category() != slot || !has(id)) return false;
        equipped.put(slot, id);
        return true;
    }

    public String equipped(Catalog.Category slot) { return equipped.get(slot); }
    public Map<Catalog.Category, String> equippedAll() { return equipped; }
    public boolean wearsAnything() { return !equipped.isEmpty(); }

    public boolean setTitle(String id) {
        if (id == null || id.isEmpty()) { title = ""; return true; }
        if (!has(id)) return false;
        title = id;
        return true;
    }

    public boolean setFrame(String id) {
        if (!has(id)) return false;
        frame = id;
        return true;
    }

    public boolean setEffect(String id) {
        if (!has(id)) return false;
        effect = id;
        return true;
    }

    public String title() { 
        return title; 
    }
    public String frame() { 
        return frame; 

    }
    public String effect() { 
        return effect; 
    }

    // Slot tas tambahan dari tas yang dimiliki
    public int bonusBagSlots() {
        return (has("bag_selempang") ? 1 : 0) + (has("bag_penjelajah") ? 2 : 0);
    }
}
