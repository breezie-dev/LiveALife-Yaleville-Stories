package yaleville.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;

// Tas pemain: jumlah slot terbatas, tiap slot menampung maksimal MAX_STACK item sejenis
public class Inventory {
    // Jumlah slot awal (dan bisa bertambah lewat tas kosmetik)
    public static final int SLOTS = 6;
    public static final int MAX_STACK = 5;

    public static class ItemStack {
        private final Item item;
        private int count;

        ItemStack(Item item, int count) {
            this.item = item;
            this.count = count;
        }
        public Item getItem() { return item; }
        public int getCount() { return count; }
    }

    private final List<ItemStack> stacks = new ArrayList<>();
    private int bonusSlots;

    public int capacity() { return SLOTS + bonusSlots; }
    public void setBonusSlots(int n) { bonusSlots = Math.max(0, n); }

    public boolean canAdd(Item item, int n) {
        int space = (capacity() - stacks.size()) * MAX_STACK;
        for (ItemStack s : stacks) if (s.item == item) space += MAX_STACK - s.count;
        return space >= n;
    }

    public boolean add(Item item, int n) {
        if (!canAdd(item, n)) return false;
        for (ItemStack s : stacks) {
            if (s.item != item || n == 0) continue;
            int take = Math.min(n, MAX_STACK - s.count);
            s.count += take;
            n -= take;
        }
        while (n > 0) {
            int take = Math.min(n, MAX_STACK);
            stacks.add(new ItemStack(item, take));
            n -= take;
        }
        return true;
    }

    public int count(Item item) {
        int total = 0;
        for (ItemStack s : stacks) if (s.item == item) total += s.count;
        return total;
    }

    public boolean remove(Item item, int n) {
        if (count(item) < n) return false;
        Iterator<ItemStack> it = stacks.iterator();
        while (it.hasNext() && n > 0) {
            ItemStack s = it.next();
            if (s.item != item) continue;
            int take = Math.min(n, s.count);
            s.count -= take;
            n -= take;
            if (s.count == 0) it.remove();
        }
        return true;
    }

    public void clear() { stacks.clear(); }
    public List<ItemStack> getStacks() { 
        return Collections.unmodifiableList(stacks); 
    }
    public int usedSlots() { return stacks.size(); }
}
