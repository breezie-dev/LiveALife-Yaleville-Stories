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
