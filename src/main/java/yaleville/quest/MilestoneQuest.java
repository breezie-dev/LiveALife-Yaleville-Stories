package yaleville.quest;

import java.util.Set;

import yaleville.model.Game;

// Quest EPIC: selesaikan sejumlah quest lain dari warga
public class MilestoneQuest extends Quest {
    private final Set<String> eligible;

    public MilestoneQuest(String id, String title, String description, String hint, String giverId, String giverName,
                          Tier tier, int baseXp, int target, Set<String> eligible) {
        super(id, title, description, hint, giverId, giverName, tier, baseXp, target);
        this.eligible = eligible;
    }

    @Override
    protected boolean handle(GameEvent e, Game game) {
        if (e.type() == GameEvent.Type.QUEST_DONE && !e.key().equals(getId()) && eligible.contains(e.key())) {
            advance();
            return true;
        }
        return false;
    }

    @Override
    public String objective() { 
        return "Selesaikan quest warga lain (" + progressText() + ")"; 
    }
}
