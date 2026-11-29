package yaleville.quest;

import yaleville.model.Game;
import yaleville.model.Item;

// Quest makan/minum: pemain harus membeli barangnya dulu lalu mengonsumsinya dari tas
public class ConsumeQuest extends Quest {
    private final Item.Kind kind;
    private final String label;

    public ConsumeQuest(String id, String title, String description, String hint, String giverId, String giverName,
                        Tier tier, int baseXp, int target, Item.Kind kind, String label) {
        super(id, title, description, hint, giverId, giverName, tier, baseXp, target);
        this.kind = kind;
        this.label = label;
    }

    @Override
    protected boolean handle(GameEvent e, Game game) {
        if (e.type() == GameEvent.Type.CONSUMED && e.key().equals(kind.name())) {
            advance();
            return true;
        }
        return false;
    }

    @Override
    public String objective() { return label + " (" + progressText() + ")"; }
}
