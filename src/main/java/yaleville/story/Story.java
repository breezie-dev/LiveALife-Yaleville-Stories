package yaleville.story;

import java.util.List;
import java.util.Map;
import java.util.Random;

import yaleville.assets.CharacterArt.Face;
import yaleville.model.Game;

/*
 * Naskah Yaleville: sapaan warga sesuai waktu, dialog quest, adegan aktivitas, prolog, tiga ending,
 * cerita hati (heart event) setiap warga utama, dan obrolan warga sekitar.
 * Cerita utama sama dengan versi Greenvale; nama desa kini Yaleville.
 */
public final class Story {
    private Story() {}

    // Satu baris dialog dengan ekspresi pembicara
    public record Line(String speaker, String text, Face face) {
        public Line(String speaker, String text) { this(speaker, text, Face.SMILE); }
    }

    // Data lokasi: nama, judul besar saat masuk, dan deskripsi singkat
    public record Loc(String id, String name, String banner, String subtitle, String npc, boolean interior) {}

    public static final String[] PHASES = {"Pagi", "Siang", "Sore", "Malam"};
    private static final Random RNG = new Random(7);

    public static final List<Loc> LOCS = List.of(
            new Loc("square", "Alun-alun Yaleville", "YALEVILLE TOWN SQUARE",
                    "Jantung desa: air mancur, papan quest, dan warga yang sibuk.", "lurah", false),
            new Loc("hall", "Balai Desa", "BALAI DESA YALEVILLE",
                    "Ruang pertemuan dengan panggung kecil; Naya, Seno, dan Maya menyiapkan acara warga.", "naya", true),
            new Loc("home", "Rumah Kamu", "RUMAH KAMU",
                    "Rumah mungil yang makin nyaman seiring perjalananmu.", null, true),
            new Loc("gym", "Gym Yaleville", "GYM YALEVILLE",
                    "Treadmill, dumbel, samsak, dan matras yoga. Pak Bayu siap melatih.", "bayu", true),
            new Loc("library", "Perpustakaan", "PERPUSTAKAAN YALEVILLE",
                    "Rak-rak tinggi, meja baca, dan sudut riset. Mbak Dina menjaga tempat ini.", "dina", true),
            new Loc("shop", "Swalayan", "SWALAYAN",
                    "Makanan, ramuan, butik pakaian, dan katalog dekorasi rumah.", "sari", true),
            new Loc("park", "Taman Yaleville", "TAMAN YALEVILLE",
                    "Kolam bebek, jalur jalan sehat, gazebo, dan stan festival musiman.", "anto", false),
            new Loc("rahma", "Rumah Bu Rahma", "RUMAH BU RAHMA",
                    "Rumah hangat penuh kain perca, foto lama, dan aroma teh melati.", "rahma", true));

    public static Loc loc(String id) {
        for (Loc l : LOCS) if (l.id().equals(id)) return l;
        return LOCS.get(0);
    }

    // sapaan
    private static final Map<String, String[]> GREET = Map.ofEntries(
            Map.entry("lurah", new String[]{
                    "Selamat pagi, Petualang! Udara Yaleville sedang segar-segarnya.",
                    "Siang! Matahari tinggi, tapi semangat warga lebih tinggi lagi.",
                    "Sore yang indah. Sudah berapa warga yang kamu bantu hari ini?",
                    "Sudah malam, ya. Istirahatlah; besok desa masih butuh bantuanmu."}),
            Map.entry("bayu", new String[]{
                    "Pagi! Waktu terbaik untuk berkeringat. Siap latihan?",
                    "Siang begini gym sepi. Enak buat latihan serius!",
                    "Sore! Pas untuk latihan ringan sebelum makan malam.",
                    "Malam-malam masih semangat? Boleh, asal jangan kehabisan tenaga."}),
            Map.entry("sari", new String[]{
                    "Selamat pagi! Nasi gorengnya baru matang, lho.",
                    "Siang! Perut keroncongan? Aku siap melayani.",
                    "Sore! Roti dan apel masih segar. Mau bawa bekal?",
                    "Toko hampir tutup, tapi untukmu selalu buka. Mau beli apa?"}),
            Map.entry("dina", new String[]{
                    "Selamat pagi. Perpustakaan baru dibuka, masih sangat tenang.",
                    "Siang. Belajar ditemani cahaya jendela itu nikmat sekali.",
                    "Sore. Lampu baca sudah kunyalakan, silakan duduk.",
                    "Malam hari bagus untuk fokus. Tapi jangan begadang, ya."}),
            Map.entry("rahma", new String[]{
                    "Pagi, Nak. Maaf merepotkan, perutku sudah keroncongan.",
                    "Siang, Nak. Terima kasih sudah mau mampir.",
                    "Sore, Nak. Ada teh hangat di meja kalau kamu mau.",
                    "Malam, Nak. Hati-hati di jalan pulang, ya."}),
            Map.entry("anto", new String[]{
                    "Pagi! Biasanya kakek sudah dua putaran di taman jam segini.",
                    "Siang terik begini, kakek duduk dulu. Kamu mau jalan?",
                    "Sore adalah waktu paling indah di taman. Lihat langitnya!",
                    "Malam di taman itu tenang. Tapi hati-hati, jalannya agak gelap."}),
            Map.entry("tono", new String[]{
                    "Pagi! Daun-daun ini tidak pernah lelah jatuh, jadi sapu ini juga tidak boleh lelah.",
                    "Siang, Nak. Alun-alun bersih bikin warga betah, kan?",
                    "Sore begini daunnya makin banyak. Hehe, tugasku tidak pernah selesai.",
                    "Malam! Lampu-lampu itu aku yang menyalakan tadi."}),
            Map.entry("lala", new String[]{
                    "Kakak! Kakak! Mau main kejar-kejaran?",
                    "Siang-siang enaknya makan es. Kakak punya koin?",
                    "Bolaku hilang lagi... eh, sudah ketemu! Hehe.",
                    "Ibu bilang aku harus pulang. Tapi bintangnya bagus sekali!"}),
            Map.entry("wulan", new String[]{
                    "Pagi! Bunga-bunga ini baru kupetik, masih ada embunnya.",
                    "Siang! Bunga matahari paling suka cuaca begini.",
                    "Sore. Cahaya jingga membuat bungaku tampak lebih cantik, ya?",
                    "Malam... aku sedang merapikan gerobak. Besok jualan lagi!"}),
            Map.entry("naya", new String[]{
                    "Selamat datang! Aku Naya, koordinator acara kecil di Balai Desa.",
                    "Halo! Kami sedang merapikan susunan acara supaya semua warga nyaman.",
                    "Senang kamu mampir. Pentas warga dimulai setelah persiapan selesai.",
                    "Malam ini kami mengecek daftar acara. Terima kasih sudah datang!"}),
            Map.entry("seno", new String[]{
                    "Hai! Aku Seno, yang mengurus mikrofon dan pengeras suara.",
                    "Suara speaker harus pas: jelas terdengar, tapi tidak memekakkan telinga.",
                    "Aku sedang mengecek kabel dan volume. Sebentar lagi siap.",
                    "Peralatan sudah kusimpan rapi. Besok tinggal cek ulang."}),
            Map.entry("maya", new String[]{
                    "Halo! Aku Maya. Aku menyiapkan tarian pembuka untuk pentas warga.",
                    "Gerak tari yang sederhana juga bisa bercerita, lho.",
                    "Aku sedang mengulang hitungan gerakan agar semua kompak.",
                    "Latihan hari ini cukup. Kostum yang nyaman membuatku lebih leluasa bergerak."})
    );

    public static String greeting(String npc, int slot) {
        String[] g = GREET.get(npc);
        return g == null ? "Halo, Petualang!" : g[Math.max(0, Math.min(3, slot))];
    }

    public static String greeting(Game g, String npcId) {
        return greeting(g, npcId, g != null ? g.getSlot() : 0);
    }

    public static String greeting(Game g, String npcId, int slot) {
        if (g != null && g.getPlayer().getCoins() == 0) {
            if ("sari".equals(npcId)) {
                return "Dompetmu kosong melompong ya? Tenang, di Yaleville kamu selalu bisa bantu warga atau kerjakan quest di Papan Pengumuman untuk dapat koin!";
            }
            if ("lurah".equals(npcId)) {
                return "Wah, koinmu habis? Jangan khawatir, semangat warga Yaleville tidak diukur dari isi dompet—coba cek Papan Quest di alun-alun!";
            }
        }
        return greeting(npcId, slot);
    }

    // quest
    private static final Map<String, String> ACCEPT = Map.of(
            "bayu", "Itu semangat yang kucari! Atur napas, dan jangan paksakan diri.",
            "sari", "Bagus! Perut kenyang, pikiran tenang. Pilih yang kamu suka.",
            "dina", "Pilihan bijak. Ilmu tidak pernah membebani.",
            "rahma", "Terima kasih banyak, Nak. Sepotong roti saja sudah membuatku senang.",
            "anto", "Hehe, kakek senang ada teman jalan. Ayo pelan-pelan saja.",
            "lurah", "Aku percaya padamu. Satu per satu, warga pasti akan mengenalmu.",
            "naya", "Terima kasih! Bantu aku menyapa Seno dan Maya agar kami makin kompak menyiapkan pentas.");

    public static String acceptLine(String npc) { 
        return ACCEPT.getOrDefault(npc, "Terima kasih!"); 
}

    private static final String[] HERO_ACCEPT = {
            "Baik, serahkan padaku!", "Siap, akan kukerjakan.", "Oke, aku mulai sekarang!"};

    public static String heroAccept() { 
        return HERO_ACCEPT[RNG.nextInt(HERO_ACCEPT.length)]; 
}

    private static final Map<String, String> THANKS = Map.of(
            "bayu", "Mantap! Keringatmu tidak sia-sia. Ini hadiahmu.",
            "sari", "Senang melihatmu makan dengan lahap! Ini untukmu.",
            "dina", "Wah, kamu benar-benar belajar. Ini hadiah kecil dariku.",
            "rahma", "Roti hangat... terima kasih, Nak. Ini sedikit tanda terima kasih.",
            "anto", "Hahaha, kaki kakek terasa ringan lagi. Terima kasih, Cu!",
            "lurah", "Tiga warga telah kamu bantu. Kamu sudah menjadi bagian desa ini.",
            "naya", "Kamu berhasil menyatukan tim kecil kami. Terimalah kemeja panitia sederhana ini sebagai tanda terima kasih.");

    public static String thanks(String npc) { 
        return THANKS.getOrDefault(npc, "Terima kasih banyak!"); 
}

    private static final Map<String, String> DONE = Map.of(
            "bayu", "Latihanmu mantap! Besok kita ulangi ya.",
            "sari", "Semoga kenyang! Datang lagi besok, ya.",
            "dina", "Rajin sekali! Ilmu itu tidak pernah sia-sia.",
            "rahma", "Rotinya enak sekali. Terima kasih, Nak!",
            "anto", "Jalan kaki bikin awet muda. Minggu depan lagi ya!",
            "lurah", "Kamu warga teladan Yaleville. Desa bangga padamu!",
            "naya", "Terima kasih sudah membantu persiapan. Semoga kita bisa membuat acara warga yang hangat bersama-sama.");

    public static String doneLine(String npc) { 
        return DONE.getOrDefault(npc, "Sampai jumpa!"); 
}

    // aktivitas
    private static final Map<String, String[]> ACTIVITY = Map.of(
            "GYM", new String[]{
                    "Kamu naik ke treadmill. Langkah demi langkah, napasmu mulai teratur.",
                    "Lampu gym berkilat di cermin. Kamu berlari makin cepat dan makin yakin."},
            "LIFT", new String[]{
                    "Satu, dua, tiga... dumbel terasa berat, tapi kamu tidak menyerah.",
                    "Pak Bayu menghitung keras-keras. Ototmu bergetar, lalu berhasil!"},
            "PUNCH", new String[]{
                    "Buk! Buk! Samsak bergoyang. Semua penat hari ini ikut terlepas.",
                    "Kamu mengatur kuda-kuda seperti diajarkan Pak Bayu, lalu memukul dengan mantap."},
            "YOGA", new String[]{
                    "Tarik napas... hembuskan. Badanmu meregang, pikiranmu menjadi jernih.",
                    "Pose pohon! Kamu sempat goyah, lalu menemukan keseimbangan."},
            "STUDY", new String[]{
                    "Kamu membuka buku dan membaca dengan tenang. Waktu berlalu tanpa terasa.",
                    "Pena bergerak di atas kertas. Kamu mencatat hal-hal penting dengan rapi."},
            "WALK", new String[]{
                    "Kamu berjalan mengelilingi kolam. Angin sepoi-sepoi menyapa wajahmu.",
                    "Burung bernyanyi dan bunga bergoyang saat kamu melangkah pelan."});

    public static String activityScene(String key) {
        String[] a = ACTIVITY.get(key);
        return a == null ? "" : a[RNG.nextInt(a.length)];
    }

    public static String phaseShift(int slot) {
        switch (slot) {
            case 1:  return "Matahari naik tinggi. Sekarang sudah siang.";
            case 2:  return "Bayangan memanjang dan langit mulai jingga. Sore telah tiba.";
            case 3:  return "Bintang-bintang bermunculan dan lampu desa menyala. Sudah malam; mungkin saatnya pulang dan tidur.";
            default: return "";
        }
    }

    // pengetahuan perpustakaan
    private static final String[] FACTS = {
            "Buku Gizi: sarapan dengan protein membuat kenyang lebih lama dan fokus lebih tajam.",
            "Sejarah Yaleville: kincir angin di timur desa dibangun gotong royong pada musim panen tahun 1952.",
            "Buku Tidur: orang dewasa butuh 7 sampai 9 jam tidur agar tubuh pulih sempurna.",
            "Ensiklopedia Alam: bebek di kolam taman bermigrasi dari rawa utara setiap musim semi.",
            "Catatan Lurah Pertama: \"Desa yang kuat dibangun dari tetangga yang saling menyapa.\"",
            "Buku Olahraga: jalan kaki 30 menit sehari menjaga jantung tetap sehat.",
            "Astronomi Desa: bintang paling terang di langit musim dingin Yaleville disebut Bintang Penjaga.",
            "Resep Lama: nasi goreng Bu Sari memakai bumbu rahasia dari kebun belakang swalayan.",
            "Buku Kebiasaan: kebiasaan baru butuh sekitar 66 hari untuk melekat. Jangan menyerah!",
            "Kisah Penjahit: kebaya pertama festival Yaleville dijahit tangan oleh seorang gadis muda bernama Rahma."};

    public static String fact(int n) { return FACTS[Math.floorMod(n, FACTS.length)]; }

    // prolog & ending
    public static List<Line> prologue(String heroName) {
        return List.of(
                new Line("narrator", "Bus tua itu berhenti di ujung jalan berbatu. Di balik kabut pagi, papan kayu menyambutmu: \"Selamat Datang di Yaleville\"."),
                new Line("narrator", "Kamu, " + heroName + ", datang membawa satu tas, tiga puluh koin, dan keinginan sederhana: hidup lebih sehat dan lebih berarti."),
                new Line("hero", "Mulai hari ini, aku akan mengubah kebiasaan sehari-hari menjadi petualangan!", Face.HAPPY),
                new Line("lurah", "Ah, pendatang baru! Selamat datang di Yaleville. Di sini, setiap kebaikan kecil dihargai besar.", Face.HAPPY),
                new Line("lurah", "Warga kami punya beberapa permintaan. Bantu mereka, dan kamu akan menjadi bagian dari desa ini."),
                new Line("lurah", "Oh, dan lihat papan kayu di dekat air mancur itu. Papan Quest berisi tantangan harian, mingguan, bahkan tantangan legendaris!"),
                new Line("narrator", "Petunjuk: jalan dengan WASD/panah atau klik tanah. Tekan E atau Spasi di dekat warga dan benda untuk berinteraksi. Energimu terbatas, jadi atur harimu dengan bijak."));
    }

    public static List<Line> ending() {
        return List.of(
                new Line("lurah", "Tiga warga sudah kamu bantu sampai tuntas. Yaleville tidak akan melupakannya.", Face.HAPPY),
                new Line("narrator", "Lonceng balai desa berdentang. Warga berdatangan, bertepuk tangan, dan melempar bunga ke udara."),
                new Line("hero", "Ternyata petualangan terbaik adalah kebiasaan baik yang dijalani setiap hari.", Face.HAPPY),
                new Line("lurah", "Kisahmu belum selesai, Petualang. Besok selalu ada quest baru. Selamat, Warga Teladan!", Face.HAPPY));
    }

    public static List<Line> heartEnding() {
        return List.of(
                new Line("narrator", "Malam itu, lentera-lentera kertas dinyalakan di sepanjang alun-alun. Seluruh warga utama berkumpul di dekat air mancur."),
                new Line("bayu", "Badanmu makin kuat, tapi yang paling kuat itu hatimu.", Face.HAPPY),
                new Line("sari", "Tokoku tidak pernah seramai sejak kamu datang!", Face.HAPPY),
                new Line("dina", "Aku sudah menulis namamu di buku sejarah Yaleville. Halaman paling depan.", Face.SMILE),
                new Line("rahma", "Nak... kamu sudah seperti keluarga sendiri. Rumahku selalu terbuka untukmu.", Face.HAPPY),
                new Line("anto", "Kakek sudah tujuh puluh tahun di sini. Baru kali ini desa terasa semuda ini. Hahaha!", Face.HAPPY),
                new Line("lurah", "Atas nama seluruh warga, terimalah Legendary Community Trophy. Kamu adalah Hati Yaleville.", Face.HAPPY),
                new Line("hero", "Terima kasih semuanya... Yaleville adalah rumahku sekarang.", Face.HAPPY));
    }

    public static List<Line> legacyEnding() {
        return List.of(
                new Line("narrator", "Fajar menyingsing di atas kincir angin. Kabut tipis turun, persis seperti hari pertama kamu tiba."),
                new Line("anto", "Cu, kemarilah. Kakek mau memberikan sesuatu yang sudah lama kakek simpan.", Face.SMILE),
                new Line("anto", "Kompas ini milik pendiri Yaleville. Jarumnya tidak menunjuk utara, tapi menunjuk orang yang paling membutuhkan bantuan.", Face.NEUTRAL),
                new Line("hero", "Kompas ini... untukku?", Face.SURPRISED),
                new Line("lurah", "Kebiasaan baikmu sudah menjadi warisan. Anak-anak desa kini ikut jalan pagi dan belajar bersama.", Face.HAPPY),
                new Line("rahma", "Dan busana ini kujahit khusus untukmu. Busana para legenda Yaleville.", Face.HAPPY),
                new Line("narrator", "Namamu diukir di batu air mancur, di samping nama para pendiri desa. Legacy of Yaleville telah tercipta."),
                new Line("hero", "Ini bukan akhir. Ini awal dari kebiasaan seumur hidup.", Face.HAPPY));
    }

    // cerita hati (3 hati)
    // Hadiah cerita hati setiap warga utama
    public static final Map<String, String> HEART_GIFT = Map.of(
            "bayu", "outfit_olahraga", "lurah", "outfit_batik", "rahma", "f_selimut",
            "sari", "f_toples", "dina", "f_rak_langka", "anto", "f_foto_lama");

    public static List<Line> heartEvent(String npc) {
        switch (npc) {
            case "bayu":
                return List.of(
                        new Line("bayu", "Hei, boleh aku cerita sebentar? Dulu aku atlet lari tingkat provinsi.", Face.NEUTRAL),
                        new Line("bayu", "Cedera lutut membuatku berhenti. Lama aku malu datang ke tempat olahraga.", Face.WORRIED),
                        new Line("bayu", "Tapi melihatmu latihan dengan konsisten, aku ingat kenapa aku mencintai olahraga.", Face.SMILE),
                        new Line("bayu", "Ini setelan olahraga lamaku dari kejuaraan. Pakailah, kamu lebih pantas!", Face.HAPPY));
            case "sari":
                return List.of(
                        new Line("sari", "Kamu tahu kenapa swalayan ini selalu buka sampai malam?", Face.NEUTRAL),
                        new Line("sari", "Almarhum ibuku dulu bilang, jangan sampai ada warga yang tidur kelaparan.", Face.WORRIED),
                        new Line("sari", "Kamu selalu makan teratur sekarang. Ibu pasti senang melihatnya.", Face.SMILE),
                        new Line("sari", "Ini toples kue nastar resep ibuku. Taruh di rumahmu, ya!", Face.HAPPY));
            case "dina":
                return List.of(
                        new Line("dina", "Aku pernah hampir menutup perpustakaan ini. Tidak ada yang datang membaca.", Face.WORRIED),
                        new Line("dina", "Lalu kamu datang, hampir setiap hari. Anak-anak desa mulai ikut-ikutan.", Face.SMILE),
                        new Line("dina", "Rak buku langka ini koleksi pribadiku. Aku ingin kamu yang menjaganya.", Face.HAPPY));
            case "rahma":
                return List.of(
                        new Line("rahma", "Duduklah dulu, Nak. Teh melatinya masih hangat.", Face.SMILE),
                        new Line("rahma", "Foto di dinding itu suamiku, Pak Harjo. Dia penjahit terbaik Yaleville.", Face.NEUTRAL),
                        new Line("rahma", "Anak kami merantau ke kota dan jarang pulang. Sejak itu rumah ini terasa sepi.", Face.WORRIED),
                        new Line("rahma", "Tapi sekarang ada kamu yang sering mampir. Rasanya seperti punya cucu lagi.", Face.SMILE),
                        new Line("rahma", "Aku menjahit selimut perca ini dari kain-kain kenangan. Simpanlah, Nak.", Face.HAPPY));
            case "anto":
                return List.of(
                        new Line("anto", "Cu, lihat foto ini. Yaleville tahun 1970. Taman ini dulu masih sawah.", Face.SMILE),
                        new Line("anto", "Kakek dan teman-teman menanam pohon-pohon besar itu dengan tangan sendiri.", Face.NEUTRAL),
                        new Line("anto", "Teman-teman kakek sudah tiada. Untung ada kamu yang menemani jalan pagi.", Face.WORRIED),
                        new Line("anto", "Simpan foto ini. Supaya kamu ingat, desa ini dibangun oleh langkah-langkah kecil.", Face.HAPPY));
            default:
                return List.of(
                        new Line("lurah", "Kamu tahu, menjadi lurah itu kadang sepi. Semua orang datang membawa masalah.", Face.NEUTRAL),
                        new Line("lurah", "Tapi kamu datang membawa solusi. Warga mulai saling membantu karena kamu.", Face.SMILE),
                        new Line("lurah", "Ini batik motif daun khas Yaleville. Hanya warga terhormat yang memakainya.", Face.HAPPY));
        }
    }

    // warga sekitar & benda
    public static String favorPrompt(String npc) {
        switch (npc) {
            case "tono": return "Nak, punggungku pegal. Mau bantu menyapu daun di sekitar air mancur? (-10 energi)";
            case "lala": return "Kak, bolaku tersangkut di semak-semak! Bantu ambilkan, ya? (-5 energi)";
            case "wulan": return "Bisa bantu menyiram bunga di gerobakku? Airnya berat sekali. (-8 energi)";
            case "seno": return "Bisa bantu merapikan kabel speaker? Hati-hati melangkah, ya. (-8 energi)";
            case "maya": return "Bisa bantu menata pita dan properti kecil untuk tarian? (-8 energi)";
            default: return "Bisa bantu aku sebentar?";
        }
    }

    public static int favorCost(String npc) {
        switch (npc) {
            case "tono": return 10;
            case "lala": return 5;
            case "seno": case "maya": return 8;
            default: return 8;
        }
    }

    public static String favorThanks(String npc) {
        switch (npc) {
            case "tono": return "Wah, alun-alun jadi kinclong! Terima kasih, Nak.";
            case "lala": return "Yeay, bolaku kembali! Kakak hebat!";
            case "wulan": return "Bungaku segar lagi! Ini, ambil setangkai untuk rumahmu.";
            case "seno": return "Kabelnya sudah rapi dan aman. Terima kasih sudah membantu!";
            case "maya": return "Properti pentas sudah siap. Terima kasih, sekarang aku bisa latihan dengan tenang!";
            default: return "Terima kasih!";
        }
    }

    public static String chatter(String npc, int n) {
        String[] lines = switch (npc) {
            case "tono" -> new String[]{"Pak Lurah itu dulunya juara lomba panjat pinang, lho.", "Kalau malam, jangan lupa lihat lampu-lampu di alun-alun.", "Kincir angin itu berputar sejak kakekku masih kecil."};
            case "lala" -> new String[]{"Kucing oranye itu namanya Jeruk. Dia suka tidur di dekat kotak surat.", "Aku mau jadi pustakawan seperti Mbak Dina!", "Kata Kakek Anto, bebek di taman bisa menari. Masa sih?"};
            case "wulan" -> new String[]{"Setiap musim aku menjual bunga yang berbeda.", "Kakek Anto selalu membeli satu tangkai untuk Bu Rahma.", "Festival musim di taman selalu ramai. Jangan lewatkan!"};
            case "seno" -> new String[]{"Speaker cadangan kusimpan di lemari kecil dekat panggung.", "Naya selalu mengingatkan kami untuk mengecek kabel sebelum acara.", "Aku suka suara gitar akustik yang tidak terlalu keras."};
            case "maya" -> new String[]{"Aku belajar tarian ini dari video pertunjukan rakyat.", "Naya ingin setiap acara memberi ruang untuk penampil baru.", "Sepatu yang nyaman lebih penting daripada kostum yang ramai."};
            default -> new String[]{"Senang bertemu denganmu!", "Semoga harimu menyenangkan di Yaleville."};
        };
        return lines[Math.floorMod(n, lines.length)];
    }

    public static String smallTalk(String npc, int n) {
        String[] l = switch (npc) {
            case "lurah" -> new String[]{"Balai desa sedang menyiapkan festival musim berikutnya. Datanglah ke taman!",
                    "Papan Quest selalu kuperbarui. Tantangan epiknya belum pernah ada yang menuntaskan, lho."};
            case "bayu" -> new String[]{"Kunci latihan itu konsisten, bukan berat. Sedikit tiap hari lebih baik!",
                    "Sudah coba matras yoga di pojok? Bagus untuk pemulihan otot."};
            case "sari" -> new String[]{"Ramuan Energy Potion itu resep nenekku. Manjur sekali!",
                    "Katalog dekorasi baru datang. Rumahmu pasti makin cantik."};
            case "dina" -> new String[]{"Rak buku besar penuh pengetahuan. Baca satu bab setiap hari, ya.",
                    "Sudut riset bisa mengubah Poin Pengetahuan jadi keahlian yang berguna."};
            case "rahma" -> new String[]{"Dulu aku menjahit kebaya untuk seluruh penari festival.",
                    "Mochi, kucingku, suka sekali tidur di dekat perapian."};
            case "anto" -> new String[]{"Bebek-bebek itu sudah seperti cucu kakek sendiri.",
                    "Pohon-pohon besar di taman ini kakek tanam waktu masih muda."};
            case "naya" -> new String[]{"Aku ingin Balai Desa menjadi tempat semua orang merasa diterima.",
                    "Seno mengurus suara, sedangkan Maya menyiapkan tarian pembuka."};
            case "seno" -> new String[]{"Aku selalu membawa selotip kain untuk merapikan kabel.",
                    "Panggung yang sederhana tetap butuh suara yang jernih."};
            case "maya" -> new String[]{"Gerak tari pembuka terinspirasi dari daun yang tertiup angin.",
                    "Aku memilih warna kostum yang lembut agar nyaman untuk bergerak."};
            default -> new String[]{"Senang bertemu denganmu!"};
        };
        return l[Math.floorMod(n, l.length)];
    }

    public static String inspect(String what, int season, int slot) {
        switch (what) {
            case "fountain": return "Air mancur Yaleville. Konon, koin yang dilempar ke sini membawa keberuntungan kecil.";
            case "well": return "Sumur tua desa. Airnya dingin dan jernih. Di bibir sumur terukir \"1952\".";
            case "mailbox": return "Kotak surat desa. Ada brosur: \"Festival musim " + yaleville.model.Game.SEASONS[season] + " di Taman Yaleville!\"";
            case "sign_park": return season == 3
                    ? "Papan petunjuk: \"Taman Yaleville  ↓   Jalur jalan sehat, danau beku, serta festival.\""
                    : "Papan petunjuk: \"Taman Yaleville  ↓   Jalur jalan sehat, kolam bebek, dan festival.\"";
            case "pond": return season == 3
                    ? "Permukaan danau membeku dan tertutup lapisan es tipis. Bebek-bebek berlindung di tempat yang lebih hangat."
                    : slot == 3 ? "Bulan terpantul di permukaan kolam. Bebek-bebek tidur berdempetan."
                    : "Bebek-bebek berenang santai di antara daun teratai.";
            case "gazebo": return "Gazebo kayu tempat warga berteduh. Ada ukiran nama-nama pasangan di tiangnya.";
            case "shelf_home": return "Rak bukumu. Isinya buku harian, peta Yaleville, dan beberapa novel petualangan.";
            case "aquarium": return "Dua ikan mas berenang berputar-putar. Kamu menamai mereka Koi dan Kecil.";
            case "gramophone": return "Piringan hitam berputar pelan. Lagu keroncong lama memenuhi ruangan.";
            case "trophy": return "Rak trofimu. Setiap lencana menyimpan cerita perjalananmu di Yaleville.";
            case "rare_books": return "Buku-buku langka titipan Mbak Dina. Baunya seperti kertas tua dan petualangan.";
            case "cooler": return "Air dingin yang menyegarkan. Kamu minum beberapa teguk.";
            case "sewing": return "Mesin jahit tua merek Singer. Masih ada kain kebaya setengah jadi di bawah jarumnya.";
            case "cupboard": return "Lemari piring berisi cangkir-cangkir porselen bermotif bunga.";
            case "fireplace": return "Api perapian berderak hangat. Ruangan terasa nyaman sekali.";
            case "rocking": return "Kursi goyang kesayangan almarhum Pak Harjo. Bu Rahma merawatnya dengan baik.";
            case "photo": return "Foto keluarga Bu Rahma: Pak Harjo berjas, Bu Rahma muda berkebaya, dan seorang anak kecil tersenyum lebar.";
            case "cart": return "Gerobak bunga Mbak Wulan. Bunga musim ini tampak segar sekali.";
            default: return "Tidak ada yang istimewa.";
        }
    }

    public static String hint(int n) {
        String[] tips = {
                "Tips: bicara dengan warga setiap hari menambah persahabatan. Pada 3 hati, mereka akan berbagi cerita.",
                "Tips: kerjakan aktivitas saat Pagi untuk menyelesaikan quest Early Bird.",
                "Tips: Poin Pengetahuan bisa dipakai di Sudut Riset perpustakaan untuk membuka keahlian.",
                "Tips: dekorasi rumahmu di Katalog Swalayan. Rumahmu akan berkembang seiring progres.",
                "Tips: tekan M untuk membuka peta dan berpindah lokasi dengan cepat.",
                "Tips: selesaikan quest setiap hari agar streak tidak putus dan bonus XP terus naik.",
                "Tips: setiap musim ada hadiah dekorasi gratis di Stan Festival taman."};
        return tips[Math.floorMod(n, tips.length)];
    }
}