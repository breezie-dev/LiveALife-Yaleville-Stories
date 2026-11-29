package yaleville.model;

import java.util.ArrayList;
import java.util.List;

import yaleville.quest.Quest;
import yaleville.quest.Tier;

// Daftar prestasi beserta hadiahnya
public final class AchievementCatalog {
    private AchievementCatalog() {}

    public static List<Achievement> create() {
        List<Achievement> a = new ArrayList<>();
        // prestasi asl
        a.add(new Achievement("first", "Langkah Pertama", "Selesaikan 1 quest",
                RewardBundle.of().unlock("t_pendatang").build(), false, g -> g.getCompletedCount() >= 1));
        a.add(new Achievement("friendly", "Warga Ramah", "Selesaikan 5 quest",
                RewardBundle.of().item(Item.LUCKY_CHARM, 1).build(), g -> g.getCompletedCount() >= 5));
        a.add(new Achievement("streak3", "Konsisten", "Streak 3 hari",
                RewardBundle.of().unlock("fr_daun").build(), false, g -> g.getStreak() >= 3));
        a.add(new Achievement("streak7", "Seminggu Penuh", "Streak 7 hari",
                RewardBundle.of().unlock("t_rajin").build(), false, g -> g.getStreak() >= 7));
        a.add(new Achievement("level5", "Naik Daun", "Capai Level 5",
                RewardBundle.of().unlock("fr_perak", "fx_bintang").build(), false, g -> g.getPlayer().getLevel() >= 5));
        a.add(new Achievement("epic", "Warga Teladan", "Selesaikan quest EPIC",
                RewardBundle.of().unlock("t_teladan").build(), false,
                g -> g.quests().all().stream().anyMatch(q -> q.getTier() == Tier.EPIC && q.getState() == Quest.State.DONE)));
        // prestasi baru Yaleville
        a.add(new Achievement("earlybird", "Bangun Pagi", "Selesaikan quest Early Bird 3 kali",
                RewardBundle.of().unlock("hat_bintang").build(), false, g -> g.stat("done.earlybird") >= 3));
        a.add(new Achievement("bookworm", "Kutu Buku", "Kumpulkan 5 Poin Pengetahuan atau baca 5 kali",
                RewardBundle.of().unlock("t_kutu_buku").item(Item.WISDOM_BOOK, 1).build(), false,
                g -> g.stat("act.READ") >= 5 || g.stat("kp.total") >= 5));
        a.add(new Achievement("athlete", "Atlet Desa", "Latihan di Gym 10 kali",
                RewardBundle.of().unlock("t_atlet").build(), false, g -> g.stat("act.GYM") >= 10));
        a.add(new Achievement("community", "Sahabat Warga", "Selesaikan quest Community Helper",
                RewardBundle.of().unlock("t_sahabat", "fr_bunga", "jacket_komunitas").build(), false,
                g -> g.stat("done.community") >= 1));
        a.add(new Achievement("explorer", "Penjelajah Sejati", "Selesaikan quest Village Explorer",
                RewardBundle.of().unlock("t_penjelajah", "fx_daun").build(), false, g -> g.stat("done.explorer") >= 1));
        a.add(new Achievement("heart", "Hati Yaleville", "Selesaikan quest Heart of Yaleville",
                RewardBundle.of().unlock("t_hati", "fr_emas", "fx_hati").build(), false, g -> g.stat("done.heart") >= 1));
        a.add(new Achievement("legacy", "Legenda Yaleville", "Selesaikan quest Legacy of Yaleville",
                RewardBundle.of().unlock("t_legenda", "fr_legenda", "fx_emas").build(), false, g -> g.stat("done.legacy") >= 1));
        a.add(new Achievement("collector", "Kolektor", "Kumpulkan 12 koleksi (kosmetik, dekorasi, lencana, dll.)",
                RewardBundle.of().unlock("t_kolektor").build(), false, g -> g.getCollection().collectibleCount() >= 12));
        a.add(new Achievement("bestfriend", "Sahabat Sejati", "Capai 6 hati dengan seorang warga",
                RewardBundle.of().unlock("t_sahabat_sejati").build(), false, g -> g.maxHearts() >= 6));
        a.add(new Achievement("fashion", "Gaya Yaleville", "Kenakan sebuah kosmetik",
                RewardBundle.of().unlock("t_fashion").build(), false, g -> g.getCollection().wearsAnything()));
        // Achievement Negatif
        a.add(new Achievement("neg_kalong", "Kalong",
                "Makhluk malam yang lupa cara tidur.",
                RewardBundle.of().build(), true,
                g -> g.getClock().getAwakeMinutes() >= GameConstants.KALONG_AWAKE_MINUTES || g.flag("ach:kalong")));
        a.add(new Achievement("neg_kelelahan", "Kelelahan",
                "Tubuhmu menyerah sebelum ambisimu.",
                RewardBundle.of().build(), true,
                g -> g.stat("faint.count") >= 1));
        a.add(new Achievement("neg_miskin", "Jatuh Miskin",
                "Dompetmu kini hanya berisi harapan.",
                RewardBundle.of().build(), true,
                g -> g.flag("ach:broke")));
        a.add(new Achievement("neg_zombie", "Zombie Yaleville",
                "48 jam tanpa tidur. Kasurmu mulai lupa bentuk punggungmu.",
                RewardBundle.of().build(), true,
                g -> g.getClock().getAwakeMinutes() >= GameConstants.EXTREME_AWAKE_MINUTES || g.flag("ach:zombie")));
        a.add(new Achievement("neg_langganan_pingsan", "Langganan Pingsan",
                "Pingsan 3 kali. Warga sudah hafal jalur gotongmu pulang.",
                RewardBundle.of().build(), true,
                g -> g.stat("faint.count") >= 3));
        a.add(new Achievement("neg_boros", "Besar Pasak dari Tiang",
                "Menghabiskan seluruh uang hingga 0 di hari yang sama setelah menerima hadiah quest.",
                RewardBundle.of().build(), true,
                g -> g.flag("ach:broke_same_day")));
        return a;
    }
}
