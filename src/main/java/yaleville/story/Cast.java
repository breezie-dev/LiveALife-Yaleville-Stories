package yaleville.story;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

// Daftar tokoh Yaleville: id, nama tampilan, peran, warna papan nama, dan lokasi
public final class Cast {
    private Cast() {}

    public record Npc(String id, String name, String shortName, String role, String color, String location, boolean main) {}

    private static final Map<String, Npc> ALL = new LinkedHashMap<>();

    private static void add(String id, String name, String shortName, String role, String color, String loc, boolean main) {
        ALL.put(id, new Npc(id, name, shortName, role, color, loc, main));
    }

    static {
        add("lurah", "Pak Lurah", "Pak Lurah", "Kepala Desa", "#c08a4a", "square", true);
        add("bayu", "Pak Bayu (Pelatih)", "Pak Bayu", "Pelatih Gym", "#e0675e", "gym", true);
        add("sari", "Bu Sari (Kasir)", "Bu Sari", "Penjaga Swalayan", "#e8964a", "shop", true);
        add("dina", "Mbak Dina (Pustakawan)", "Mbak Dina", "Pustakawan", "#9b7fd6", "library", true);
        add("rahma", "Bu Rahma", "Bu Rahma", "Penjahit", "#48a892", "rahma", true);
        add("anto", "Kakek Anto (Taman)", "Kakek Anto", "Penjaga Taman", "#7f93a8", "park", true);
        add("tono", "Pak Tono", "Pak Tono", "Tukang Sapu", "#8b9a5b", "square", false);
        add("lala", "Dik Lala", "Dik Lala", "Anak Desa", "#e86f9a", "square", false);
        add("wulan", "Mbak Wulan", "Mbak Wulan", "Penjual Bunga", "#d1789c", "park", false);
        add("naya", "Naya", "Naya", "Koordinator Acara", "#438d87", "hall", false);
        add("seno", "Seno", "Seno", "Operator Suara", "#c86f43", "hall", false);
        add("maya", "Maya", "Maya", "Penari Pembuka", "#a96583", "hall", false);
    }

    public static final String NARRATOR = "narrator", HERO = "hero", BOARD = "board";

    public static Npc get(String id) { 
        return ALL.get(id); 
    }

    public static List<Npc> all() { 
        return List.copyOf(ALL.values()); 
    }

    public static List<Npc> main() { 
        return ALL.values().stream().filter(Npc::main).toList(); 
    }

    public static String name(String id) {
        if (NARRATOR.equals(id)) return "Narator";
        if (HERO.equals(id)) return "Kamu";
        if (BOARD.equals(id)) return "Papan Quest";
        Npc n = ALL.get(id);
        return n == null ? "Warga" : n.name();
    }

    public static String shortName(String id) {
        if (BOARD.equals(id)) return "Papan Quest";
        Npc n = ALL.get(id);
        return n == null ? name(id) : n.shortName();
    }

    public static String color(String id) {
        if (HERO.equals(id)) return "#5b8fd0";
        if (BOARD.equals(id)) return "#a07a4a";
        Npc n = ALL.get(id);
        return n == null ? "#7d6450" : n.color();
    }
}
