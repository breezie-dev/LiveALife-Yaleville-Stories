package yaleville.quest;

import java.util.function.Predicate;
import java.util.function.ToIntFunction;

import yaleville.model.Game;

/*
 * Quest yang selesai ketika kondisi permainan terpenuhi (mis. level dan streak tertentu).
 * Progres ditampilkan sebagai skor dari fungsi {@code score}
 */
public class ConditionQuest extends Quest {
    private final Predicate<Game> condition;
    private final ToIntFunction<Game> score;
    private final String label;

    public ConditionQuest(String id, String title, String description, String hint, String giverId, String giverName,
                          Tier tier, int baseXp, int target, String label,
                          ToIntFunction<Game> score, Predicate<Game> condition) {
        super(id, title, description, hint, giverId, giverName, tier, baseXp, target);
        this.condition = condition;
        this.score = score;
        this.label = label;
    }

    @Override
    protected boolean handle(GameEvent e, Game game) {
        if (condition.test(game)) {
            setProgress(getTarget());
            return true;
        }
        int s = Math.min(getTarget() - 1, score.applyAsInt(game));
        if (s != getProgress()) setProgress(s);
        return false;
    }

    @Override
    public String objective() { return label; }
}
