package yaleville.quest;

import java.util.LinkedHashSet;
import java.util.Set;
import java.util.function.Predicate;

import yaleville.model.Game;

/*
 * Quest serbaguna: menghitung kejadian yang cocok dengan filter. Dalam mode {@code distinct}
 * hanya kunci yang berbeda yang dihitung (mis. "bantu 3 warga berbeda", "kunjungi semua lokasi").
 */
public class CounterQuest extends Quest {
    private final Predicate<GameEvent> filter;
    private final boolean distinct;
    private final String label;
    private final Set<String> seen = new LinkedHashSet<>();

    public CounterQuest(String id, String title, String description, String hint, String giverId, String giverName,
                        Tier tier, int baseXp, int target, String label, boolean distinct, Predicate<GameEvent> filter) {
        super(id, title, description, hint, giverId, giverName, tier, baseXp, target);
        this.filter = filter;
        this.distinct = distinct;
        this.label = label;
    }

    @Override
    protected boolean handle(GameEvent e, Game game) {
        if (!filter.test(e)) return false;
        if (distinct) {
            if (!seen.add(e.key())) return false;
            setProgress(seen.size());
            return true;
        }
        advance();
        return true;
    }

    public boolean hasSeen(String key) { return seen.contains(key); }
    public Set<String> seenKeys() { return seen; }

    @Override
    public String extraData() { return String.join("/", seen); }

    @Override
    public void restoreExtra(String data) {
        seen.clear();
        if (data == null || data.isBlank()) return;
        for (String k : data.split("/")) if (!k.isBlank()) seen.add(k);
        if (distinct && getState() == State.ACTIVE) setProgress(Math.min(getTarget(), seen.size()));
    }

    @Override
    protected void clearExtra() { seen.clear(); }

    @Override
    public String objective() { return label + " (" + progressText() + ")"; }
}
