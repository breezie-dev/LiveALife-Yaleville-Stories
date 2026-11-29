package yaleville.quest;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import yaleville.model.Item;
import yaleville.model.RewardBundle;
import yaleville.story.Cast;

// Definisi semua quest Yaleville: quest warga asli + quest papan
public final class QuestCatalog {
    private QuestCatalog() {}

    public static final String BOARD = Cast.BOARD;
    // Quest milik warga utama
    public static final Set<String> NPC_QUESTS = Set.of("gym", "sarapan", "belajar", "antar", "jalan");
    public static final Set<String> HEART_QUESTS = Set.of("gym", "sarapan", "belajar", "antar", "jalan", "lurah");
    public static final List<String> LOCATIONS = List.of("square", "home", "gym", "library", "shop", "park", "rahma", "hall");
    // Penampil acara yang harus disapa untuk quest "Kenalan di Balai Desa"
    public static final List<String> HALL_PERFORMERS = List.of("seno", "maya");
    public static final String HALL_QUEST = "hall_friends";
    public static final int LEGACY_LEVEL = 7, LEGACY_STREAK = 5;

    public static List<Quest> create() {
        List<Quest> q = new ArrayList<>();
        // quest warga
        q.add(new ActivityQuest("gym", "Olahraga 20 Menit",
                "Badan sehat itu modal petualangan! Latihan dua kali di Gym ya.",
                "Masuk ke Gym (bangunan kiri atas alun-alun) dan pakai alat latihan.",
                "bayu", "Pak Bayu", Tier.HARIAN, 30, 2, "GYM", "Latihan di Gym"));
        q.add(new ConsumeQuest("sarapan", "Sarapan Sehat",
                "Jangan bertualang dengan perut kosong. Beli makanan di tokoku, lalu makan!",
                "Beli makanan di Swalayan, buka Tas (tekan I), lalu pilih Gunakan.",
                "sari", "Bu Sari", Tier.HARIAN, 20, 1, Item.Kind.FOOD, "Beli dan makan makanan"));
        q.add(new ActivityQuest("belajar", "Belajar 1 Jam",
                "Ilmu itu harta. Belajarlah dua sesi di perpustakaan hari ini.",
                "Masuk ke Perpustakaan (kanan atas alun-alun) dan duduk di meja belajar.",
                "dina", "Mbak Dina", Tier.HARIAN, 25, 2, "STUDY", "Belajar di Perpustakaan"));
        q.add(new DeliveryQuest("antar", "Bantu Bu Rahma",
                "Aduh, aku lapar tapi tidak sempat ke swalayan. Bisa belikan aku Roti?",
                "Beli Roti di Swalayan, lalu serahkan ke Bu Rahma di rumahnya (kiri bawah alun-alun).",
                "rahma", "Bu Rahma", Tier.HARIAN, 15, Item.ROTI)
                .withBonus(RewardBundle.of().unlock("outfit_gaun").build()));
        q.add(new ActivityQuest("jalan", "Jalan Sehat di Taman",
                "Dulu kakek jalan kaki tiap pagi. Temani kakek jalan santai di taman tiga kali minggu ini.",
                "Pergi ke Taman (jalan ke selatan dari alun-alun) dan jalan santai di jalur taman.",
                "anto", "Kakek Anto", Tier.MINGGUAN, 20, 3, "WALK", "Jalan santai di Taman")
                .withBonus(RewardBundle.of().unlock("outfit_tanktop").build()));
        q.add(new MilestoneQuest("lurah", "Warga Teladan",
                "Tunjukkan kamu bagian dari desa ini: bantu tiga warga lain sampai tuntas.",
                "Selesaikan 3 quest dari warga lain.",
                "lurah", "Pak Lurah", Tier.EPIC, 30, 3, NPC_QUESTS)
                .withBonus(RewardBundle.of().unlock("b_teladan").build()));
        q.add(new CounterQuest("hall_friends", "Kenalan di Balai Desa",
                "Naya sedang menyiapkan pentas warga. Bantu semua pengisi acara saling mengenal dengan menyapa Seno dan Maya.",
                "Ajak bicara Seno (operator suara) dan Maya (penari) di Balai Desa. Setiap penampil dihitung sekali, kapan pun kamu menyapanya.",
                "naya", "Naya", Tier.EPIC, 20, 2, "Pengisi acara yang disapa", true,
                e -> e.type() == GameEvent.Type.MEET && HALL_PERFORMERS.contains(e.key()))
                .withBonus(RewardBundle.of().unlock("outfit_festival", "outfit_kaos").build()));

        // quest harian (papan)
        q.add(new CounterQuest("helping", "Helping Hands",
                "Yaleville tumbuh dari tangan yang saling membantu. Bantu tiga warga berbeda hari ini.",
                "Selesaikan quest warga atau bantu warga di alun-alun & taman (Pak Tono, Dik Lala, Mbak Wulan).",
                BOARD, "Papan Quest", Tier.HARIAN, 0, 3, "Bantu warga berbeda", true,
                e -> e.type() == GameEvent.Type.HELP)
                .withBonus(RewardBundle.of().xp(50).coins(25).build()).resetProgressDaily());
        q.add(new CounterQuest("earlybird", "Early Bird",
                "Burung yang bangun pagi mendapat cacing paling gemuk! Selesaikan satu aktivitas sebelum siang.",
                "Latihan, belajar, membaca, atau jalan santai saat waktu masih Pagi.",
                BOARD, "Papan Quest", Tier.HARIAN, 0, 1, "Aktivitas saat Pagi", false,
                e -> e.type() == GameEvent.Type.EARLY)
                .withBonus(RewardBundle.of().xp(40).item(Item.ENERGY_SNACK, 1).build()).resetProgressDaily());
        q.add(new CounterQuest("bookworm", "Bookworm",
                "Kunjungi perpustakaan dan baca pengetahuan baru dari rak buku besar.",
                "Di Perpustakaan, periksa rak buku besar lalu pilih Baca pengetahuan.",
                BOARD, "Papan Quest", Tier.HARIAN, 0, 1, "Baca pengetahuan di Perpustakaan", false,
                e -> e.type() == GameEvent.Type.READ)
                .withBonus(RewardBundle.of().xp(35).knowledge(1).build()).resetProgressDaily());

        // quest mingguan (papan)
        q.add(new CounterQuest("community", "Yaleville Community Helper",
                "Kenali tetanggamu! Selesaikan 15 interaksi dengan warga (satu kali per warga per hari).",
                "Ajak bicara warga mana pun. Setiap warga dihitung sekali per hari.",
                BOARD, "Papan Quest", Tier.MINGGUAN, 0, 15, "Interaksi warga", false,
                e -> e.type() == GameEvent.Type.TALK)
                .withBonus(RewardBundle.of().xp(250).coins(120).unlock("b_komunitas")
                        .item(Item.COMMUNITY_PASS, 1).build()));
        q.add(new CounterQuest("healthy", "Healthy Lifestyle",
                "Tubuh kuat, hati riang. Latihan di Gym lima kali minggu ini.",
                "Gunakan treadmill, dumbel, atau matras yoga di Gym.",
                BOARD, "Papan Quest", Tier.MINGGUAN, 0, 5, "Latihan di Gym", false,
                e -> e.type() == GameEvent.Type.ACTIVITY && e.key().equals("GYM"))
                .withBonus(RewardBundle.of().xp(150).stamina(10).item(Item.ENERGY_POTION, 1)
                        .unlock("outfit_jersey", "pants_pendek").build()));
        q.add(new CounterQuest("explorer", "Village Explorer",
                "Setiap sudut Yaleville punya cerita. Kunjungi seluruh lokasi desa.",
                "Datangi Alun-alun, Rumahmu, Balai Desa, Gym, Perpustakaan, Swalayan, Taman, dan Rumah Bu Rahma.",
                BOARD, "Papan Quest", Tier.MINGGUAN, 0, LOCATIONS.size(), "Lokasi dikunjungi", true,
                e -> e.type() == GameEvent.Type.VISIT && LOCATIONS.contains(e.key()))
                .withBonus(RewardBundle.of().xp(120).unlock("b_explorer", "bag_penjelajah", "hat_bucket")
                        .item(Item.LUCKY_CHARM, 1).build()));

        // quest epic (papan)
        q.add(new CounterQuest("heart", "Heart of Yaleville",
                "Bantu seluruh warga utama menyelesaikan masalah mereka: Pak Bayu, Bu Sari, Mbak Dina, "
                        + "Bu Rahma, Kakek Anto, dan Pak Lurah.",
                "Selesaikan quest dari keenam warga utama setelah quest ini diterima.",
                BOARD, "Papan Quest", Tier.EPIC, 0, HEART_QUESTS.size(), "Warga utama dibantu", true,
                e -> e.type() == GameEvent.Type.QUEST_DONE && HEART_QUESTS.contains(e.key()))
                .withBonus(RewardBundle.of().xp(1000).unlock("b_trofi").build()));
        q.add(new ConditionQuest("legacy", "Legacy of Yaleville",
                "Jadilah legenda: capai Level " + LEGACY_LEVEL + " sambil menjaga streak " + LEGACY_STREAK + " hari.",
                "Selesaikan quest setiap hari untuk menjaga streak, dan terus naik level.",
                BOARD, "Papan Quest", Tier.EPIC, 0, 10,
                "Capai Level " + LEGACY_LEVEL + " dengan streak " + LEGACY_STREAK + " hari",
                g -> Math.min(5, g.getPlayer().getLevel() * 5 / LEGACY_LEVEL) + Math.min(5, g.getStreak() * 5 / LEGACY_STREAK),
                g -> g.getPlayer().getLevel() >= LEGACY_LEVEL && g.getStreak() >= LEGACY_STREAK)
                .withBonus(RewardBundle.of().xp(500).unlock("outfit_legenda").item(Item.KOMPAS, 1).build()));
        return q;
    }
}
