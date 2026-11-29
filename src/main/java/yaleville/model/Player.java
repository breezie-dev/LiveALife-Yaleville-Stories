package yaleville.model;

import java.util.ArrayList;
import java.util.List;

// Data pemain: level, XP, energi, koin, poin pengetahuan, dan tas
public class Player {
    public static final int MAX_ENERGY = 100;
    public static final int MAX_STAMINA_BONUS = 50;

    private final String name;
    private int level = 1;
    private int xp = 0;
    private int energy = MAX_ENERGY;
    private int coins = 30;
    private int staminaBonus = 0;
    private int knowledge = 0;
    private int luckyCharges = 0;
    private int passDay = -1;
    private String avatar = "nara";
    private final Inventory inventory = new Inventory();

    public Player(String name) { 
        this.name = name; 
    }

    public int xpToNextLevel() { 
        return level * 100; 
    }

    // Menambah XP; mengembalikan pesan jika naik level
    public List<String> addXp(int amount) {
        List<String> msgs = new ArrayList<>();
        xp += Math.max(0, amount);
        while (xp >= xpToNextLevel()) {
            xp -= xpToNextLevel();
            level++;
            msgs.add("LEVEL UP! Sekarang Level " + level + ".");
        }
        return msgs;
    }

    public void restore(int level, int xp, int energy, int coins) {
        this.level = Math.max(1, level);
        this.xp = Math.max(0, xp);
        this.energy = Math.max(0, Math.min(getMaxEnergy(), energy));
        this.coins = Math.max(0, coins);
    }

    public void restoreExtras(int staminaBonus, int knowledge, int luckyCharges, int passDay, String avatar) {
        this.staminaBonus = Math.max(0, Math.min(MAX_STAMINA_BONUS, staminaBonus));
        this.knowledge = Math.max(0, knowledge);
        this.luckyCharges = Math.max(0, luckyCharges);
        this.passDay = passDay;
        if (avatar != null && !avatar.isBlank()) this.avatar = avatar;
    }

    public int getMaxEnergy() { 
        return MAX_ENERGY + staminaBonus; 
    }

    public void restoreEnergy(int n) { 
        energy = Math.min(getMaxEnergy(), energy + n); 
    }

    public void spendEnergy(int n) { 
        energy = Math.max(0, energy - n); 
    }

    public void addCoins(int n) { 
        coins += n; 
    }

    public void spendCoins(int n) { 
        coins = Math.max(0, coins - n); 
    }

    // Menambah energi maksimum (Stamina Boost); mengembalikan true bila bertambah
    public boolean addStamina(int n) {
        int before = staminaBonus;
        staminaBonus = Math.min(MAX_STAMINA_BONUS, staminaBonus + n);
        energy = Math.min(getMaxEnergy(), energy + (staminaBonus - before));
        return staminaBonus > before;
    }

    public void addKnowledge(int n) { knowledge += n; }
    public boolean spendKnowledge(int n) {
        if (knowledge < n) return false;
        knowledge -= n;
        return true;
    }

    public void addLuck(int charges) { luckyCharges += charges; }
    // Memakai satu muatan Lucky Charm; true jikalau ada
    public boolean useLuck() {
        if (luckyCharges <= 0) return false;
        luckyCharges--;
        return true;
    }

    public void setPassDay(int day) { passDay = day; }
    public boolean hasPass(int day) { return passDay == day; }

    public String getTitle() {
        if (level >= 8) return "Legenda Desa";
        if (level >= 5) return "Pahlawan";
        if (level >= 3) return "Petualang";
        return "Pemula";
    }

    public String getName() { return name; }
    public int getLevel() { return level; }
    public int getXp() { return xp; }
    public int getEnergy() { return energy; }
    public int getCoins() { return coins; }
    public int getStaminaBonus() { return staminaBonus; }
    public int getKnowledge() { return knowledge; }
    public int getLuckyCharges() { return luckyCharges; }
    public int getPassDay() { return passDay; }
    public String getAvatar() { return avatar; }
    public void setAvatar(String a) { if (a != null && !a.isBlank()) avatar = a; }
    public Inventory getInventory() { return inventory; }
}
