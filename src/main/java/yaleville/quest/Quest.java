package yaleville.quest;

import yaleville.model.Game;
import yaleville.model.Inventory;
import yaleville.model.RewardBundle;

/*
 * Class abstrak quest. Subclass menentukan cara quest dianggap maju (polymorphism).
 * Siklus: AVAILABLE -> (terima) ACTIVE -> (target tercapai) READY -> (lapor) DONE -> (reset) AVAILABLE.
 */
public abstract class Quest {
    public enum State { AVAILABLE, ACTIVE, READY, DONE }

    private final String id, title, description, hint, giverId, giverName;
    private final Tier tier;
    private final int baseXp;
    private final int target;
    private State state = State.AVAILABLE;
    private int progress;
    private int doneDay = -1;
    private RewardBundle bonus = RewardBundle.NONE;
    private boolean dailyProgressReset;

    protected Quest(String id, String title, String description, String hint,
                    String giverId, String giverName, Tier tier, int baseXp, int target) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.hint = hint;
        this.giverId = giverId;
        this.giverName = giverName;
        this.tier = tier;
        this.baseXp = baseXp;
        this.target = target;
    }

    // Dipanggil saat ada kejadian; return true jika progress bertambah
    protected abstract boolean handle(GameEvent e, Game game);
    // Deskripsi tujuan beserta progress
    public abstract String objective();

    // Apakah quest bisa dilaporkan ke pemberi quest sekarang?
    public boolean canTurnIn(Inventory inv) { return state == State.READY; }
    // Aksi saat dilaporkan (misalnya menyerahkan barang)
    public void onTurnIn(Inventory inv) { }

    protected void advance() { progress++; }
    protected void setProgress(int p) { progress = Math.max(0, p); }

    public final void accept() { if (state == State.AVAILABLE) state = State.ACTIVE; }

    // Mengembalikan true bila quest baru saja menjadi READY
    public final boolean feed(GameEvent e, Game game) {
        if (state != State.ACTIVE) return false;
        if (handle(e, game) && progress >= target) {
            progress = target;
            state = State.READY;
            return true;
        }
        return false;
    }

    public void complete(int day) { state = State.DONE; doneDay = day; }

    public boolean shouldReset(int today) {
        if (state != State.DONE) return false;
        switch (tier) {
            case HARIAN:    return today > doneDay;
            case MINGGUAN:  return today - doneDay >= 7;
            default:        return false;
        }
    }

    public void reset() { state = State.AVAILABLE; progress = 0; clearExtra(); }

    // Dipanggil saat hari berganti untuk quest yang masih berjalan
    public void onNewDay() {
        if (dailyProgressReset && state == State.ACTIVE) { progress = 0; clearExtra(); }
    }

    // Data tambahan untuk disimpan (misalnya daftar kunci unik)
    public String extraData() { return ""; }
    public void restoreExtra(String data) { }
    protected void clearExtra() { }

    // Memulihkan status dari file simpanan
    public void restore(State s, int progress, int doneDay) {
        this.state = s;
        this.progress = Math.max(0, Math.min(target, progress));
        this.doneDay = doneDay;
    }

    public Quest withBonus(RewardBundle b) { this.bonus = b; return this; }
    public Quest resetProgressDaily() { this.dailyProgressReset = true; return this; }

    public RewardBundle getBonus() { return bonus; }
    public int getDoneDay() { return doneDay; }

    // XP quest: nilai tetap dari bonus bila ada, kalau tidak XP dasar x pengali tier
    public int xpReward() { return bonus.xp() > 0 ? bonus.xp() : baseXp * tier.getMultiplier(); }
    public String progressText() { return progress + "/" + target; }
    public double progressRatio() { return target == 0 ? 1 : Math.min(1.0, progress / (double) target); }

    public String getId() { return id; }
    public String getTitle() { return title; }
    public String getDescription() { return description; }
    public String getHint() { return hint; }
    public String getGiverId() { return giverId; }
    public String getGiver() { return giverName; }
    public Tier getTier() { return tier; }
    public State getState() { return state; }
    public int getProgress() { return progress; }
    public int getTarget() { return target; }
    public boolean isFromBoard() { return QuestCatalog.BOARD.equals(giverId); }
}
