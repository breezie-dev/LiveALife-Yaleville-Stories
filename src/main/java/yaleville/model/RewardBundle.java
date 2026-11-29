package yaleville.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/*
 * Paket hadiah: XP/koin tetap (opsional), barang, unlock (kosmetik, furnitur, gelar, bingkai,
 * efek, lencana), poin pengetahuan, dan tambahan stamina
 */
public final class RewardBundle {
    public static final RewardBundle NONE = new RewardBundle(0, 0, Map.of(), List.of(), 0, 0);

    private final int xp, coins, knowledge, stamina;
    private final Map<Item, Integer> items;
    private final List<String> unlocks;

    private RewardBundle(int xp, int coins, Map<Item, Integer> items, List<String> unlocks, int knowledge, int stamina) {
        this.xp = xp;
        this.coins = coins;
        this.items = Collections.unmodifiableMap(new LinkedHashMap<>(items));
        this.unlocks = List.copyOf(unlocks);
        this.knowledge = knowledge;
        this.stamina = stamina;
    }

    public static Builder of() { return new Builder(); }

    public int xp() { return xp; }
    public int coins() { return coins; }
    public int knowledge() { return knowledge; }
    public int stamina() { return stamina; }
    public Map<Item, Integer> items() { return items; }
    public List<String> unlocks() { return unlocks; }

    public boolean hasExtras() { return !items.isEmpty() || !unlocks.isEmpty() || knowledge > 0 || stamina > 0; }

    // Ringkasan hadiah tambahan untuk ditampilkan di UI
    public List<String> describe() {
        List<String> out = new ArrayList<>();
        for (Map.Entry<Item, Integer> e : items.entrySet()) {
            out.add(e.getKey().getName() + (e.getValue() > 1 ? " x" + e.getValue() : ""));
        }
        for (String u : unlocks) {
            Catalog.Def d = Catalog.get(u);
            if (d != null) out.add(d.name() + " (" + d.category().label() + ")");
        }
        if (knowledge > 0) out.add(knowledge + " Poin Pengetahuan");
        if (stamina > 0) out.add("Stamina Boost (+" + stamina + " energi maks)");
        return out;
    }

    public static final class Builder {
        private int xp, coins, knowledge, stamina;
        private final Map<Item, Integer> items = new LinkedHashMap<>();
        private final List<String> unlocks = new ArrayList<>();

        public Builder xp(int v) { xp = v; return this; }
        public Builder coins(int v) { coins = v; return this; }
        public Builder knowledge(int v) { knowledge = v; return this; }
        public Builder stamina(int v) { stamina = v; return this; }
        public Builder item(Item it, int n) { items.merge(it, n, Integer::sum); return this; }
        public Builder unlock(String... ids) { unlocks.addAll(List.of(ids)); return this; }
        public RewardBundle build() { return new RewardBundle(xp, coins, items, unlocks, knowledge, stamina); }
    }
}
