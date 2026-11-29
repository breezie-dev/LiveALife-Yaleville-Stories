package yaleville.quest;

import yaleville.model.Game;
import yaleville.model.Inventory;
import yaleville.model.Item;

// Quest antar barang: pemain membeli barang lalu menyerahkannya ke pemberi quest
public class DeliveryQuest extends Quest {
    private final Item item;

    public DeliveryQuest(String id, String title, String description, String hint, String giverId, String giverName,
                         Tier tier, int baseXp, Item item) {
        super(id, title, description, hint, giverId, giverName, tier, baseXp, 1);
        this.item = item;
    }

    @Override
    protected boolean handle(GameEvent e, Game game) { return false; }

    @Override
    public boolean canTurnIn(Inventory inv) {
        return getState() == State.ACTIVE && inv.count(item) >= 1;
    }

    @Override
    public void onTurnIn(Inventory inv) { inv.remove(item, 1); }

    public Item getItem() { return item; }

    @Override
    public String objective() {
        return "Beli " + item.getName() + " lalu serahkan ke " + getGiver();
    }
}
