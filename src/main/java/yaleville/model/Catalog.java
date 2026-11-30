package yaleville.model;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/*
 * Katalog semua hal yang bisa dibuka pemain: kosmetik (topi, jaket, tas, pakaian), furnitur &
 * dekorasi rumah, gelar, bingkai profil, efek visual, lencana koleksi, dan riset perpustakaan
 */
public final class Catalog {
    private Catalog() {}

    public enum Category {
        HAT("Topi", true), OUTFIT("Pakaian", true), JACKET("Jaket", true), PANTS("Bawahan", true),
        SHOES("Sepatu", true), BAG("Tas", true),
        FURNITURE("Furnitur", false), TITLE("Gelar", false), FRAME("Bingkai", false),
        EFFECT("Efek", false), BADGE("Koleksi", false), RESEARCH("Riset", false);

        private final String label;
        private final boolean wearable;

        Category(String label, boolean wearable) {
            this.label = label;
            this.wearable = wearable;
        }

        public String label() { return label; }
        public boolean wearable() { return wearable; }

        // Slot lemari dalam urutan tampil (kepala ke kaki, lalu tas)
        public static final List<Category> WARDROBE = List.of(HAT, OUTFIT, JACKET, PANTS, SHOES, BAG);
    }

    /*
     * @param price harga di swalayan (0 = tidak dijual)
     * @param source keterangan cara mendapatkan
     */
    public record Def(String id, Category category, String name, String description, int price, String source) {}

    /** Permukaan rumah yang valid untuk setiap jenis dekorasi. */
    public enum DecorSurface {
        FLOOR("Lantai"), WALL("Dinding"), TABLE("Atas meja"), CEILING("Langit-langit"), BED("Tempat tidur");
        private final String label;
        DecorSurface(String label) { this.label = label; }
        public String label() { return label; }
    }

    /** Posisi dekorasi yang sudah disediakan di dalam rumah. baseline=-1 memakai baseline default. */
    public record HomeSpot(int x, int y, int baseline) {}
    public record DecorLayout(DecorSurface surface, List<HomeSpot> spots) {
        public DecorLayout { spots = List.copyOf(spots); }
    }

    private static final Map<String, Def> ALL = new LinkedHashMap<>();
    private static final Map<String, DecorLayout> DECOR_LAYOUTS = new LinkedHashMap<>();

    private static void add(String id, Category c, String name, String desc, int price, String source) {
        ALL.put(id, new Def(id, c, name, desc, price, source));
    }

    static {
        // kosmetik
        add("hat_jerami", Category.HAT, "Topi Jerami", "Topi anyaman untuk hari cerah.", 45, "Butik Swalayan");
        add("hat_baret", Category.HAT, "Topi Baret", "Baret wol ala seniman desa.", 70, "Butik Swalayan");
        add("hat_bintang", Category.HAT, "Topi Bintang", "Topi rajut berhias bintang emas.", 0, "Prestasi Bangun Pagi");
        add("hat_pet", Category.HAT, "Topi Pet Biru", "Topi pet katun dengan lidah depan, pas untuk siang terik.", 50, "Butik Swalayan");
        add("hat_kupluk", Category.HAT, "Kupluk Rajut", "Kupluk merah muda bergaris putih untuk pagi yang dingin.", 55, "Butik Swalayan");
        add("hat_bucket", Category.HAT, "Topi Bucket Krem", "Topi bucket kanvas yang ringan untuk menjelajah.", 0, "Quest Village Explorer");
        add("jacket_denim", Category.JACKET, "Jaket Denim", "Jaket biru yang awet dipakai bertualang.", 90, "Butik Swalayan");
        add("jacket_komunitas", Category.JACKET, "Jaket Komunitas", "Jaket hijau resmi relawan Yaleville.", 0, "Prestasi Sahabat Warga");
        add("bag_selempang", Category.BAG, "Tas Selempang", "Tas kulit kecil. +1 slot tas.", 60, "Butik Swalayan");
        add("bag_penjelajah", Category.BAG, "Tas Penjelajah", "Ransel besar penjelajah. +2 slot tas.", 0, "Quest Village Explorer");
        add("outfit_olahraga", Category.OUTFIT, "Kaos Olahraga", "Setelan olahraga pemberian Pak Bayu.", 0, "Cerita Pak Bayu");
        add("outfit_batik", Category.OUTFIT, "Batik Yaleville", "Batik motif daun khas Yaleville.", 0, "Cerita Pak Lurah");
        add("outfit_legenda", Category.OUTFIT, "Busana Legenda", "Busana eksklusif para legenda Yaleville.", 0, "Quest Legacy of Yaleville");
        add("outfit_kaos", Category.OUTFIT, "Kaos Panggung Hijau", "Kaos hijau berkerah oranye dengan lis di lengan dan ujung kaos. Seragam santai pengisi acara.", 0, "Quest Kenalan di Balai Desa");
        add("outfit_jersey", Category.OUTFIT, "Jersey Basket Oranye", "Jersey tanpa lengan bergambar bola basket. Paling cocok dipadu celana pendek.", 0, "Quest Healthy Lifestyle");
        add("outfit_tanktop", Category.OUTFIT, "Tank Top Merah Muda", "Tank top adem dengan tali kuning, nyaman untuk jalan pagi.", 0, "Quest Jalan Sehat di Taman");
        add("outfit_gaun", Category.OUTFIT, "Gaun Hati Limau", "Gaun hijau limau berlengan balon merah muda dengan bordir hati, dijahit Bu Rahma.", 0, "Quest Bantu Bu Rahma");
        add("outfit_kemeja_hati", Category.OUTFIT, "Kemeja Hati Limau", "Kemeja kasual hijau limau dengan kerah dan kancing merah muda serta emblem hati kecil, dijahit Bu Rahma.", 0, "Quest Bantu Bu Rahma");
        add("outfit_festival", Category.OUTFIT, "Kemeja Panitia Festival", "Kemeja kasual teal dengan lis kancing warna madu, emblem kecil, dan celana gelap. Sederhana serta nyaman untuk kegiatan sehari-hari.", 0, "Quest Kenalan di Balai Desa");
        add("pants_jeans", Category.PANTS, "Celana Jeans", "Jeans biru potongan lurus untuk dipakai sehari-hari.", 60, "Butik Swalayan");
        add("pants_kain", Category.PANTS, "Celana Kain Krem", "Celana kain ringan yang rapi untuk acara desa.", 50, "Butik Swalayan");
        add("pants_jogger", Category.PANTS, "Celana Jogger Abu", "Jogger berkaret di pergelangan kaki, enak untuk berlari.", 55, "Butik Swalayan");
        add("pants_rok", Category.PANTS, "Rok Lipit Ungu", "Rok lipit selutut yang ringan.", 60, "Butik Swalayan");
        add("pants_pendek", Category.PANTS, "Celana Pendek Basket", "Celana pendek oranye berlis kuning, pasangan jersey basket.", 0, "Quest Healthy Lifestyle");
        add("shoes_kets", Category.SHOES, "Sepatu Kets Biru", "Kets kanvas putih-biru yang ringan.", 65, "Butik Swalayan");
        add("shoes_bot", Category.SHOES, "Sepatu Bot Kulit", "Bot cokelat setinggi mata kaki untuk jalan becek.", 80, "Butik Swalayan");
        // furnitur & dekorasi rumah
        add("f_tanaman", Category.FURNITURE, "Tanaman Pot", "Monstera hijau di sudut kamar.", 25, "Katalog Dekorasi");
        add("f_karpet", Category.FURNITURE, "Karpet Rajut", "Karpet bundar yang hangat.", 40, "Katalog Dekorasi");
        add("f_lampu", Category.FURNITURE, "Lampu Hias", "Lampu berdiri bercahaya hangat.", 60, "Katalog Dekorasi");
        add("f_lukisan", Category.FURNITURE, "Lukisan Yaleville", "Lukisan pemandangan desa saat senja.", 80, "Katalog Dekorasi");
        add("f_akuarium", Category.FURNITURE, "Akuarium Mini", "Dua ikan mas yang ramah.", 120, "Katalog Dekorasi");
        add("f_gramofon", Category.FURNITURE, "Gramofon Antik", "Pemutar piringan hitam tua.", 150, "Katalog Dekorasi");
        add("f_rak_trofi", Category.FURNITURE, "Rak Trofi", "Tempat memajang lencana dan trofi.", 0, "Lencana pertama");
        add("f_selimut", Category.FURNITURE, "Selimut Rajut Bu Rahma", "Selimut perca buatan tangan Bu Rahma.", 0, "Cerita Bu Rahma");
        add("f_toples", Category.FURNITURE, "Toples Kue Bu Sari", "Toples kaca berisi kue nastar.", 0, "Cerita Bu Sari");
        add("f_rak_langka", Category.FURNITURE, "Rak Buku Langka", "Koleksi buku langka titipan Mbak Dina.", 0, "Cerita Mbak Dina");
        add("f_foto_lama", Category.FURNITURE, "Foto Lama Yaleville", "Foto desa tahun 1970 dari Kakek Anto.", 0, "Cerita Kakek Anto");
        add("f_vas_sakura", Category.FURNITURE, "Vas Bunga Semi", "Vas berisi bunga musim semi.", 0, "Festival Musim Semi");
        add("f_lentera", Category.FURNITURE, "Lentera Kertas", "Lentera dari Festival Musim Panas.", 0, "Festival Musim Panas");
        add("f_keranjang_panen", Category.FURNITURE, "Keranjang Panen", "Labu dan jagung hasil panen raya.", 0, "Festival Musim Gugur");
        add("f_cemara_mini", Category.FURNITURE, "Cemara Mini", "Pohon cemara kecil berhias lampu.", 0, "Festival Musim Dingin");

        // Setiap barang hanya dapat dipindah ke titik yang sesuai dengan permukaannya.
        // Titik pertama mempertahankan posisi bawaan dari versi sebelumnya.
        decor("f_tanaman", DecorSurface.FLOOR, new HomeSpot(248, 40, -1), new HomeSpot(144, 60, -1));
        decor("f_karpet", DecorSurface.FLOOR, new HomeSpot(125, 96, -1), new HomeSpot(112, 132, -1));
        decor("f_lampu", DecorSurface.FLOOR, new HomeSpot(106, 30, -1), new HomeSpot(238, 78, -1));
        decor("f_lukisan", DecorSurface.WALL, new HomeSpot(172, 12, 40), new HomeSpot(208, 12, 40));
        decor("f_akuarium", DecorSurface.FLOOR, new HomeSpot(14, 128, -1), new HomeSpot(180, 142, -1));
        decor("f_gramofon", DecorSurface.FLOOR, new HomeSpot(288, 130, -1), new HomeSpot(168, 54, -1));
        decor("f_rak_trofi", DecorSurface.WALL, new HomeSpot(210, 24, 40), new HomeSpot(150, 24, 40));
        decor("f_selimut", DecorSurface.BED, new HomeSpot(12, 46, -1));
        decor("f_toples", DecorSurface.TABLE, new HomeSpot(274, 36, 66), new HomeSpot(202, 98, 130));
        decor("f_rak_langka", DecorSurface.FLOOR, new HomeSpot(180, 26, -1), new HomeSpot(140, 26, -1));
        decor("f_foto_lama", DecorSurface.WALL, new HomeSpot(82, 6, 40), new HomeSpot(48, 6, 40));
        decor("f_vas_sakura", DecorSurface.FLOOR, new HomeSpot(54, 150, -1), new HomeSpot(26, 90, -1));
        decor("f_lentera", DecorSurface.CEILING, new HomeSpot(230, 0, Integer.MAX_VALUE), new HomeSpot(150, 0, Integer.MAX_VALUE));
        decor("f_keranjang_panen", DecorSurface.FLOOR, new HomeSpot(236, 146, -1), new HomeSpot(268, 146, -1));
        decor("f_cemara_mini", DecorSurface.FLOOR, new HomeSpot(296, 60, -1), new HomeSpot(120, 60, -1));

        // gelar
        add("t_pendatang", Category.TITLE, "Pendatang Baru", "", 0, "Prestasi Langkah Pertama");
        add("t_rajin", Category.TITLE, "Si Rajin", "", 0, "Prestasi Seminggu Penuh");
        add("t_teladan", Category.TITLE, "Warga Teladan", "", 0, "Prestasi Warga Teladan");
        add("t_kutu_buku", Category.TITLE, "Kutu Buku", "", 0, "Prestasi Kutu Buku");
        add("t_atlet", Category.TITLE, "Atlet Desa", "", 0, "Prestasi Atlet Desa");
        add("t_sahabat", Category.TITLE, "Sahabat Warga", "", 0, "Prestasi Sahabat Warga");
        add("t_penjelajah", Category.TITLE, "Penjelajah", "", 0, "Prestasi Penjelajah Sejati");
        add("t_hati", Category.TITLE, "Hati Yaleville", "", 0, "Prestasi Hati Yaleville");
        add("t_legenda", Category.TITLE, "Legenda Yaleville", "", 0, "Prestasi Legenda Yaleville");
        add("t_kolektor", Category.TITLE, "Kolektor", "", 0, "Prestasi Kolektor");
        add("t_sahabat_sejati", Category.TITLE, "Sahabat Sejati", "", 0, "Prestasi Sahabat Sejati");
        add("t_fashion", Category.TITLE, "Fashionista", "", 0, "Prestasi Gaya Yaleville");
        // bingkai profil
        add("fr_kayu", Category.FRAME, "Bingkai Kayu", "Bingkai standar.", 0, "Awal permainan");
        add("fr_daun", Category.FRAME, "Bingkai Daun", "Sulur daun hijau.", 0, "Prestasi Konsisten");
        add("fr_perak", Category.FRAME, "Bingkai Perak", "Perak berkilau.", 0, "Prestasi Naik Daun");
        add("fr_bunga", Category.FRAME, "Bingkai Bunga", "Rangkaian bunga warga.", 0, "Prestasi Sahabat Warga");
        add("fr_emas", Category.FRAME, "Bingkai Emas", "Emas murni bertatah permata.", 0, "Prestasi Hati Yaleville");
        add("fr_legenda", Category.FRAME, "Bingkai Legenda", "Bingkai pelangi para legenda.", 0, "Prestasi Legenda Yaleville");
        // efek visual
        add("fx_none", Category.EFFECT, "Tanpa Efek", "", 0, "Awal permainan");
        add("fx_bintang", Category.EFFECT, "Kilau Bintang", "Bintang kecil berkilau saat berjalan.", 0, "Prestasi Naik Daun");
        add("fx_daun", Category.EFFECT, "Daun Menari", "Daun berguguran mengikuti langkahmu.", 0, "Prestasi Penjelajah Sejati");
        add("fx_hati", Category.EFFECT, "Hati Melayang", "Hati kecil melayang di sekitarmu.", 0, "Prestasi Hati Yaleville");
        add("fx_emas", Category.EFFECT, "Aura Emas", "Cahaya keemasan para legenda.", 0, "Prestasi Legenda Yaleville");
        // lencana koleksi
        add("b_teladan", Category.BADGE, "Medali Warga Teladan", "Dari Pak Lurah untuk warga teladan.", 0, "Quest Warga Teladan");
        add("b_komunitas", Category.BADGE, "Community Badge", "Lencana relawan komunitas Yaleville.", 0, "Quest Community Helper");
        add("b_explorer", Category.BADGE, "Explorer Medal", "Medali penjelajah seluruh penjuru desa.", 0, "Quest Village Explorer");
        add("b_trofi", Category.BADGE, "Legendary Community Trophy", "Trofi tertinggi warga Yaleville.", 0, "Quest Heart of Yaleville");
        // riset perpustakaan (dibeli dengan Poin Pengetahuan)
        add("r_gizi", Category.RESEARCH, "Gizi Seimbang", "Makanan & minuman memberi +25% energi.", 2, "Sudut Riset");
        add("r_latihan", Category.RESEARCH, "Teknik Latihan", "Latihan di Gym hemat 5 energi.", 3, "Sudut Riset");
        add("r_ekonomi", Category.RESEARCH, "Ekonomi Desa", "Koin hadiah quest +10%.", 4, "Sudut Riset");
    }

    public static Def get(String id) { 
        return ALL.get(id); 
    }

    private static void decor(String id, DecorSurface surface, HomeSpot... spots) {
        DECOR_LAYOUTS.put(id, new DecorLayout(surface, List.of(spots)));
    }

    public static DecorLayout homeDecorationLayout(String id) { return DECOR_LAYOUTS.get(id); }

    public static HomeSpot homeDecorationSpot(String id, int index) {
        DecorLayout layout = DECOR_LAYOUTS.get(id);
        if (layout == null || layout.spots().isEmpty()) return new HomeSpot(0, 0, -1);
        return layout.spots().get(Math.floorMod(index, layout.spots().size()));
    }


    public static List<Def> all() { 
        return new ArrayList<>(ALL.values()); 
    }

    public static List<Def> byCategory(Category c) {
        List<Def> out = new ArrayList<>();
        for (Def d : ALL.values()) if (d.category() == c) out.add(d);
        return out;
    }

    // Barang yang bisa dibeli dengan koin pada kategori tertentu
    public static List<Def> forSale(Category... cats) {
        List<Def> out = new ArrayList<>();
        for (Category c : cats) {
            for (Def d : ALL.values()) {
                if (d.price() > 0 && d.category() != Category.RESEARCH && d.category() == c) 
                    out.add(d);
            }
        }
        return out;
    }
}
