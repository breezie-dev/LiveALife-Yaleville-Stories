package yaleville.model;

import java.util.function.Predicate;

// Prestasi: terbuka saat kondisi terpenuhi dan dapat memberi hadiah
public class Achievement implements Unlockable {
    private final String id;
    private final String name;
    private final String description;
    private final Predicate<Game> condition;
    private final RewardBundle reward;
    private final boolean negative;
    private boolean unlocked;

    // Constructor standar untuk prestasi positif (negative = false)
    public Achievement(String id, String name, String description, RewardBundle reward,
                       Predicate<Game> condition) {
        this(id, name, description, reward, false, condition);
    }

    // Constructor lengkap untuk prestasi positif maupun negatif
    public Achievement(String id, String name, String description, RewardBundle reward,
                       boolean negative, Predicate<Game> condition) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.reward = reward;
        this.negative = negative;
        this.condition = condition;
    }

    @Override
    public void refresh(Game game) {
        if (!unlocked && condition.test(game)) {
            unlocked = true;
        }
    }

    public void unlock() {
        unlocked = true;
    }

    public String getId() {
        return id;
    }

    public RewardBundle getReward() {
        return reward;
    }

    public boolean isNegative() {
        return negative;
    }

    @Override
    public boolean isUnlocked() {
        return unlocked;
    }

    @Override
    public String getName() {
        return name;
    }

    @Override
    public String getDescription() {
        return description;
    }
}