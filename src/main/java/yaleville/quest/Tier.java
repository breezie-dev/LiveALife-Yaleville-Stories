package yaleville.quest;

// Tingkatan quest: menentukan pengali XP dan jadwal quest tersedia lagi
public enum Tier {
    HARIAN("Harian", 1),
    MINGGUAN("Mingguan", 2),
    EPIC("EPIC", 4);

    private final String label;
    private final int multiplier;

    Tier(String label, int multiplier) {
        this.label = label;
        this.multiplier = multiplier;
    }

    public String getLabel() { 
        return label; 
    }
    public int getMultiplier() { 
        return multiplier; 
    }
}
