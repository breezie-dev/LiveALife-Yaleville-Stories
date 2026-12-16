package yaleville.model;

import java.util.List;

// Barang di tas: makanan, minuman, barang spesial, dan benda kenangan
public final class Item implements Consumable {
    public enum Kind { FOOD, DRINK, SPECIAL, KEEPSAKE }
    public enum Effect { ENERGY, LUCK, WISDOM, PASS, NONE }

    public static final Item NASI_GORENG = new Item("nasi_goreng", "Nasi Goreng", 12, 30, Kind.FOOD, Effect.ENERGY,
            "Nasi goreng hangat buatan Bu Sari. Mengenyangkan!");
    public static final Item ROTI = new Item("roti", "Roti", 6, 15, Kind.FOOD, Effect.ENERGY,
            "Roti lembut yang baru keluar dari oven.");
    public static final Item APEL = new Item("apel", "Apel", 5, 12, Kind.FOOD, Effect.ENERGY,
            "Apel merah segar dari kebun Yaleville.");
    public static final Item AIR = new Item("air", "Air Mineral", 3, 10, Kind.DRINK, Effect.ENERGY,
            "Air dingin yang menyegarkan.");
    public static final Item ENERGY_SNACK = new Item("energy_snack", "Energy Snack", 10, 25, Kind.FOOD, Effect.ENERGY,
            "Batang granola madu. Camilan cepat penambah tenaga.");
    public static final Item ENERGY_POTION = new Item("energy_potion", "Energy Potion", 25, 60, Kind.DRINK, Effect.ENERGY,
            "Ramuan jahe-madu khas Yaleville. Memulihkan banyak energi.");
    public static final Item LUCKY_CHARM = new Item("lucky_charm", "Lucky Charm", 45, 0, Kind.SPECIAL, Effect.LUCK, 
            "Jimat semanggi. Aktifkan dari Tas: 3 quest berikutnya " + "mendapat +50% koin saat hadiah quest diklaim.");
    public static final Item WISDOM_BOOK = new Item("wisdom_book", "Wisdom Book", 35, 0, Kind.SPECIAL, Effect.WISDOM,
            "Buku tua penuh catatan bijak. +1 Poin Pengetahuan dan +30 XP.");
    public static final Item COMMUNITY_PASS = new Item("community_pass", "Community Pass", 0, 0, Kind.SPECIAL, Effect.PASS,
            "Kartu warga Yaleville. Diskon 50% di Swalayan selama satu hari.");
    public static final Item KOMPAS = new Item("kompas_warisan", "Kompas Warisan Yaleville", 0, 0, Kind.KEEPSAKE, Effect.NONE,
            "Benda langka peninggalan pendiri desa. Jarumnya selalu menunjuk ke rumah.");

    // Makanan & minuman yang dijual di swalayan
    public static final List<Item> CATALOG = List.of(NASI_GORENG, ROTI, APEL, AIR);
    // Barang spesial yang dijual di swalayan
    public static final List<Item> SPECIAL_SHOP = List.of(ENERGY_SNACK, ENERGY_POTION, LUCKY_CHARM, WISDOM_BOOK);
    public static final List<Item> ALL = List.of(NASI_GORENG, ROTI, APEL, AIR, ENERGY_SNACK, ENERGY_POTION,
            LUCKY_CHARM, WISDOM_BOOK, COMMUNITY_PASS, KOMPAS);

    private final String id;
    private final String name;
    private final int price;
    private final int energy;
    private final Kind kind;
    private final Effect effect;
    private final String description;

    private Item(String id, String name, int price, int energy, Kind kind, Effect effect, String description) {
        this.id = id;
        this.name = name;
        this.price = price;
        this.energy = energy;
        this.kind = kind;
        this.effect = effect;
        this.description = description;
    }

    // Mencari barang dari id atau nama
    public static Item find(String key) {
        for (Item it : ALL) if (it.id.equals(key) || it.name.equals(key)) return it;
        return null;
    }

    @Override
    public String consume(Player player) {
        return consume(player, 1.0);
    }

    public String consume(Player player, double multiplier) {
        int gain = (int) Math.round(energy * multiplier);
        player.restoreEnergy(gain);
        String verb = kind == Kind.DRINK ? "meminum" : "memakan";
        return "Kamu " + verb + " " + name + " (+" + gain + " energi).";
    }

    public boolean isEdible() { 
        return kind == Kind.FOOD || kind == Kind.DRINK; 
}

    public boolean isUsable() { 
        return kind != Kind.KEEPSAKE; 

    }

    public String getId() { return id; }
    public String getName() { return name; }
    public int getPrice() { return price; }
    public int getEnergy() { return energy; }
    public Kind getKind() { return kind; }
    public Effect getEffect() { return effect; }
    public String getDescription() { return description; }

    @Override
    public String toString() { return name; }
}
