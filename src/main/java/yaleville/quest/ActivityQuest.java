package yaleville.quest;

import yaleville.model.Game;

// Quest yang menuntut pemain melakukan aktivitas di lokasi tertentu (gym, perpustakaan, taman)
public class ActivityQuest extends Quest {
    private final String activityKey;
    private final String label;

    public ActivityQuest(String id, String title, String description, String hint, String giverId, String giverName,
                         Tier tier, int baseXp, int target, String activityKey, String label) {
        super(id, title, description, hint, giverId, giverName, tier, baseXp, target);
        this.activityKey = activityKey;
        this.label = label;
    }

    @Override
    protected boolean handle(GameEvent e, Game game) {
        if (e.type() == GameEvent.Type.ACTIVITY && e.key().equals(activityKey)) {
            advance();
            return true;
        }
        return false;
    }

    public String getActivityKey() { return activityKey; }

    @Override
    public String objective() { return label + " (" + progressText() + ")"; }
}
