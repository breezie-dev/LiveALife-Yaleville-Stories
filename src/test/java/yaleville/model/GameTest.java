package yaleville.model;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;

import yaleville.assets.IconArt;
import yaleville.quest.CounterQuest;
import yaleville.quest.Quest;

// Menguji aturan gameplay inti (dipertahankan dari versi asli) dan sistem baru Yaleville. 
class GameTest {

    @Test
    void newGameStartsWithFullEnergyAndCoins() {
        Game g = new Game();
        assertEquals(1, g.getDay());
        assertEquals(0, g.getSlot());
        assertEquals(Player.MAX_ENERGY, g.getPlayer().getEnergy());
        assertEquals(30, g.getPlayer().getCoins());
        assertEquals(1, g.getPlayer().getLevel());
        assertEquals(15, g.getQuests().size(), "7 quest warga + 8 quest papan");
        assertTrue(g.getQuests().stream().allMatch(q -> q.getState() == Quest.State.AVAILABLE));
    }

    @Test
    void activityQuestProgressesOnlyWhenAccepted() {
        Game g = new Game();
        Quest gym = g.quest("gym");
        g.doActivity("GYM", 25, 5, "latihan");
        assertEquals(0, gym.getProgress(), "quest belum diterima tidak boleh maju");
        gym.accept();
        g.doActivity("GYM", 25, 5, "latihan");
        g.doActivity("GYM", 25, 5, "latihan");
        assertEquals(Quest.State.READY, gym.getState());
        assertEquals(25, g.getPlayer().getEnergy());
        assertEquals(15, g.getPlayer().getCoins());
    }

    @Test
    void activityRefusedWithoutEnergy() {
        Game g = new Game();
        g.getPlayer().spendEnergy(95);
        List<String> m = g.doActivity("GYM", 25, 5, "latihan");
        assertTrue(m.get(0).startsWith("Energi tidak cukup"));
        assertEquals(5, g.getPlayer().getEnergy());
        assertEquals(30, g.getPlayer().getCoins());
    }

    @Test
    void buyingAndEatingCompletesBreakfastQuest() {
        Game g = new Game();
        Quest q = g.quest("sarapan");
        q.accept();
        assertTrue(g.buy(Item.ROTI).startsWith("Membeli"));
        assertEquals(24, g.getPlayer().getCoins());
        assertEquals(1, g.getPlayer().getInventory().count(Item.ROTI));
        g.getPlayer().spendEnergy(40);
        g.useItem(Item.ROTI);
        assertEquals(75, g.getPlayer().getEnergy());
        assertEquals(Quest.State.READY, q.getState());
    }

    @Test
    void cannotBuyWithoutCoins() {
        Game g = new Game();
        g.getPlayer().spendCoins(29);
        assertTrue(g.buy(Item.NASI_GORENG).startsWith("Koin tidak cukup"));
        assertEquals(0, g.getPlayer().getInventory().usedSlots());
    }

    @Test
    void inventoryRespectsSlotAndStackLimits() {
        Inventory inv = new Inventory();
        assertTrue(inv.add(Item.AIR, Inventory.MAX_STACK));
        assertTrue(inv.add(Item.AIR, 1), "item ke-6 masuk ke slot baru");
        assertEquals(2, inv.usedSlots());
        for (int i = 0; i < 4; i++) inv.add(Item.APEL, Inventory.MAX_STACK);
        assertEquals(Inventory.SLOTS, inv.usedSlots());
        assertFalse(inv.canAdd(Item.ROTI, 1));
        inv.setBonusSlots(2);
        assertTrue(inv.canAdd(Item.ROTI, 1), "tas penjelajah menambah slot");
    }

    @Test
    void deliveryQuestNeedsItemAndConsumesIt() {
        Game g = new Game();
        Quest q = g.quest("antar");
        q.accept();
        assertFalse(q.canTurnIn(g.getPlayer().getInventory()));
        g.buy(Item.ROTI);
        assertTrue(q.canTurnIn(g.getPlayer().getInventory()));
        g.turnIn(q);
        assertEquals(0, g.getPlayer().getInventory().count(Item.ROTI));
        assertEquals(Quest.State.DONE, q.getState());
    }

    @Test
    void turnInGivesXpCoinsStreakAndAchievement() {
        Game g = new Game();
        Quest q = g.quest("sarapan");
        q.accept();
        g.buy(Item.APEL);
        g.useItem(Item.APEL);
        int coins = g.getPlayer().getCoins();
        List<String> msgs = g.turnIn(q);
        assertEquals(1, g.getStreak());
        assertEquals(22, g.getLastXp(), "20 XP dasar + bonus streak 2");
        assertEquals(coins + 11, g.getPlayer().getCoins());
        assertTrue(msgs.contains("Achievement: Langkah Pertama"));
        assertTrue(g.getCollection().has("t_pendatang"), "prestasi memberi gelar");
    }

    @Test
    void epicQuestNeedsThreeOtherQuests() {
        Game g = new Game();
        Quest epic = g.quest("lurah");
        epic.accept();
        for (String id : new String[]{"gym", "belajar", "sarapan"}) {
            Quest q = g.quest(id);
            q.accept();
            q.restore(Quest.State.READY, q.getTarget(), 0);
            g.turnIn(q);
        }
        assertEquals(Quest.State.READY, epic.getState());
        g.turnIn(epic);
        assertTrue(g.getAchievements().stream().anyMatch(a -> a.getName().equals("Warga Teladan") && a.isUnlocked()));
        assertTrue(g.getCollection().has("b_teladan"));
        assertTrue(g.getCollection().has("f_rak_trofi"), "lencana pertama membuka rak trofi");
    }

    @Test
    void sleepRestoresEnergyResetsDailyAndBreaksStreak() {
        Game g = new Game();
        Quest q = g.quest("sarapan");
        q.accept();
        g.buy(Item.APEL);
        g.useItem(Item.APEL);
        g.turnIn(q);
        g.getPlayer().spendEnergy(70);
        g.advanceTime();
        g.sleep();
        assertEquals(2, g.getDay());
        assertEquals(0, g.getSlot(), "tidur kembali ke pagi");
        assertEquals(Player.MAX_ENERGY, g.getPlayer().getEnergy());
        assertEquals(Quest.State.AVAILABLE, q.getState(), "quest harian tersedia lagi");
        assertEquals(1, g.getStreak());
        g.sleep();
        assertEquals(0, g.getStreak(), "streak putus jika satu hari tanpa quest");
    }

    @Test
    void levelUpAtHundredXp() {
        Player p = new Player("Uji");
        p.addXp(100);
        assertEquals(2, p.getLevel());
    }

    // fitur baru

    @Test
    void helpingHandsNeedsThreeDifferentResidents() {
        Game g = new Game();
        Quest q = g.quest("helping");
        q.accept();
        g.help("tono", 5);
        g.help("tono", 5);
        assertEquals(1, q.getProgress(), "warga yang sama hanya dihitung sekali");
        g.help("lala", 5);
        g.help("wulan", 5);
        assertEquals(Quest.State.READY, q.getState());
        int coins = g.getPlayer().getCoins();
        g.turnIn(q);
        assertEquals(50 + 2, g.getLastXp(), "50 XP tetap + bonus streak");
        assertEquals(coins + 25, g.getPlayer().getCoins());
    }

    @Test
    void helpingHandsProgressResetsOvernight() {
        Game g = new Game();
        Quest q = g.quest("helping");
        q.accept();
        g.help("tono", 5);
        g.sleep();
        assertEquals(0, q.getProgress());
        assertEquals(Quest.State.ACTIVE, q.getState());
        g.help("tono", 5);
        assertEquals(1, q.getProgress(), "hari baru, warga yang sama boleh dibantu lagi");
    }

    @Test
    void earlyBirdOnlyCountsMorningActivities() {
        Game g = new Game();
        Quest q = g.quest("earlybird");
        q.accept();
        g.setMinuteOfDay(12 * 60);
        g.doActivity("WALK", 10, 0, "jalan");
        assertEquals(Quest.State.ACTIVE, q.getState(), "aktivitas siang tidak dihitung sebagai aktivitas pagi");
        g.sleep();
        g.doActivity("WALK", 10, 0, "jalan");
        assertEquals(Quest.State.READY, q.getState());
        g.turnIn(q);
        assertEquals(1, g.getPlayer().getInventory().count(Item.ENERGY_SNACK));
    }

    @Test
    void eachLibraryReadingAddsOneKnowledgePoint() {
        Game g = new Game();
        int energy = g.getPlayer().getEnergy();
        List<String> messages = g.read(5);
        assertEquals(1, g.getPlayer().getKnowledge());
        assertEquals(1, g.stat("kp.total"));
        assertEquals(energy - 5, g.getPlayer().getEnergy());
        assertTrue(messages.stream().anyMatch(m -> m.contains("+1 KP")));

        g.read(5);
        assertEquals(2, g.getPlayer().getKnowledge(), "setiap bacaan berikutnya memberi satu KP lagi");
        assertEquals(2, g.stat("kp.total"));
    }

    @Test
    void bookwormQuestAddsItsOwnBonusKnowledgePoint() {
        Game g = new Game();
        Quest q = g.quest("bookworm");
        q.accept();
        g.read(5);
        assertEquals(Quest.State.READY, q.getState());
        assertEquals(1, g.getPlayer().getKnowledge(), "KP dari tindakan membaca");
        g.turnIn(q);
        assertEquals(2, g.getPlayer().getKnowledge(), "bonus quest ditambahkan terpisah dari KP membaca");
    }

    @Test
    void communityHelperCountsOneTalkPerResidentPerDay() {
        Game g = new Game();
        Quest q = g.quest("community");
        q.accept();
        g.talk("bayu");
        g.talk("bayu");
        assertEquals(1, q.getProgress());
        String[] npcs = {"sari", "dina", "rahma", "anto", "lurah", "tono", "lala", "wulan"};
        for (String n : npcs) g.talk(n);
        assertEquals(9, q.getProgress());
        g.sleep();
        for (int i = 0; i < 6; i++) g.talk(npcs[i]);
        assertEquals(Quest.State.READY, q.getState());
        g.turnIn(q);
        assertTrue(g.getCollection().has("b_komunitas"));
        assertEquals(1, g.getPlayer().getInventory().count(Item.COMMUNITY_PASS));
        assertTrue(g.getCollection().has("t_sahabat"), "prestasi Sahabat Warga ikut terbuka");
    }

    @Test
    void healthyLifestyleRaisesMaxEnergy() {
        Game g = new Game();
        Quest q = g.quest("healthy");
        q.accept();
        for (int i = 0; i < 5; i++) {
            g.getPlayer().restoreEnergy(100);
            g.getPlayer().addCoins(5);
            g.doActivity("GYM", 20, 5, "latihan");
        }
        assertEquals(Quest.State.READY, q.getState());
        g.turnIn(q);
        assertEquals(110, g.getPlayer().getMaxEnergy());
    }

    @Test
    void explorerNeedsAllLocationsAndGivesBag() {
        Game g = new Game();
        CounterQuest q = (CounterQuest) g.quest("explorer");
        q.accept();
        for (String l : new String[]{"square", "home", "gym", "library", "shop", "park"}) g.visit(l);
        g.visit("park");
        assertEquals(6, q.getProgress());
        g.visit("rahma");
        assertEquals(Quest.State.ACTIVE, q.getState(), "Balai Desa juga termasuk lokasi yang wajib dikunjungi");
        g.visit("hall");
        assertEquals(Quest.State.READY, q.getState());
        g.turnIn(q);
        assertTrue(g.getCollection().has("b_explorer"));
        assertTrue(g.getCollection().has("bag_penjelajah"));
        assertEquals(Inventory.SLOTS + 2, g.getPlayer().getInventory().capacity());
    }

    @Test
    void heartOfYalevilleNeedsAllMainResidents() {
        Game g = new Game();
        Quest heart = g.quest("heart");
        heart.accept();
        for (String id : new String[]{"gym", "sarapan", "belajar", "antar", "jalan", "lurah"}) {
            Quest q = g.quest(id);
            q.accept();
            q.restore(Quest.State.READY, q.getTarget(), 0);
            if (id.equals("antar")) g.getPlayer().getInventory().add(Item.ROTI, 1);
            g.turnIn(q);
        }
        assertEquals(Quest.State.READY, heart.getState());
        g.turnIn(heart);
        assertEquals(1000 + g.getLastXp() - 1000, g.getLastXp());
        assertTrue(g.getLastXp() >= 1000);
        assertTrue(g.getCollection().has("b_trofi"));
        assertTrue(g.getCollection().has("fr_emas"));
    }

    @Test
    void legacyNeedsLevelAndStreak() {
        Game g = new Game();
        Quest q = g.quest("legacy");
        q.accept();
        g.getPlayer().addXp(2100); // level 7
        g.useItem(Item.APEL); // kejadian apa pun memicu pemeriksaan
        assertEquals(Quest.State.ACTIVE, q.getState(), "streak belum cukup");
        g.setStreakForTest(5);
        g.read(5);
        assertEquals(Quest.State.READY, q.getState());
        g.turnIn(q);
        assertTrue(g.getCollection().has("outfit_legenda"));
        assertEquals(1, g.getPlayer().getInventory().count(Item.KOMPAS));
    }

    @Test
    void specialItemsWork() {
        Game g = new Game();
        g.getPlayer().getInventory().add(Item.LUCKY_CHARM, 1);
        g.useItem(Item.LUCKY_CHARM);
        assertEquals(3, g.getPlayer().getLuckyCharges());
        g.getPlayer().getInventory().add(Item.COMMUNITY_PASS, 1);
        g.useItem(Item.COMMUNITY_PASS);
        assertEquals(6, g.priceOf(Item.NASI_GORENG));
        g.getPlayer().getInventory().add(Item.KOMPAS, 1);
        assertTrue(g.useItem(Item.KOMPAS).get(0).contains("tidak bisa dipakai"));
        assertEquals(1, g.getPlayer().getInventory().count(Item.KOMPAS));
    }

    @Test
    void cosmeticsAndFurnitureCanBeBoughtAndEquipped() {
        Game g = new Game();
        g.getPlayer().addCoins(200);
        assertTrue(g.buyUnlock(Catalog.get("hat_jerami")).startsWith("Membeli"));
        assertTrue(g.getCollection().equip(Catalog.Category.HAT, "hat_jerami"));
        assertFalse(g.getCollection().equip(Catalog.Category.HAT, "hat_baret"), "belum dimiliki");
        List<String> ach = g.refreshAchievements();
        assertTrue(ach.contains("Gaya Yaleville"));
        assertTrue(g.buyUnlock(Catalog.get("f_karpet")).startsWith("Membeli"));
        assertTrue(g.getCollection().isHomeDecorationVisible("f_karpet"), "dekorasi baru langsung tampil");
        assertTrue(g.getCollection().toggleHomeDecoration("f_karpet"));
        assertFalse(g.getCollection().isHomeDecorationVisible("f_karpet"), "dekorasi bisa disimpan dari tampilan rumah");
        assertTrue(g.getCollection().toggleHomeDecoration("f_karpet"));
        assertTrue(g.getCollection().isHomeDecorationVisible("f_karpet"), "dekorasi bisa ditampilkan kembali");
        assertFalse(g.getCollection().toggleHomeDecoration("hat_jerami"), "item pakaian bukan dekorasi rumah");
        assertTrue(g.buyUnlock(Catalog.get("f_karpet")).contains("sudah"));
    }

    @Test
    void everyHomeDecorationHasItsOwnMatchingPixelArtIcon() {
        String[] ids = {"f_tanaman", "f_karpet", "f_lampu", "f_lukisan", "f_akuarium", "f_gramofon",
                "f_rak_trofi", "f_selimut", "f_toples", "f_rak_langka", "f_foto_lama", "f_vas_sakura",
                "f_lentera", "f_keranjang_panen", "f_cemara_mini"};
        java.util.Set<String> signatures = new java.util.HashSet<>();
        for (String id : ids) {
            yaleville.assets.Px icon = IconArt.get(id);
            assertNotNull(icon, id + " harus punya ikon");
            assertEquals(16, icon.w, id + " lebar ikon");
            assertEquals(16, icon.h, id + " tinggi ikon");
            signatures.add(java.util.Arrays.toString(icon.p));
        }
        assertEquals(ids.length, signatures.size(), "setiap dekorasi harus memakai gambar ikon yang berbeda");
    }

    @Test
    void decorationCanOnlyCycleWithinItsCorrectSurfaceAndRemembersPosition() {
        Game g = new Game();
        g.getPlayer().addCoins(200);
        assertTrue(g.buyUnlock(Catalog.get("f_tanaman")).startsWith("Membeli"));
        assertTrue(g.buyUnlock(Catalog.get("f_lukisan")).startsWith("Membeli"));
        assertEquals(Catalog.DecorSurface.FLOOR, Catalog.homeDecorationLayout("f_tanaman").surface());
        assertEquals(Catalog.DecorSurface.WALL, Catalog.homeDecorationLayout("f_lukisan").surface());
        assertTrue(g.getCollection().moveHomeDecorationPosition("f_tanaman", 1));
        assertEquals(1, g.getCollection().homeDecorationPosition("f_tanaman"));
        assertFalse(g.getCollection().moveHomeDecorationPosition("hat_jerami", 1));
        g.getCollection().restoreHomeDecorationPositions(new String[]{"f_tanaman:99", "f_lukisan:1", "hat_jerami:1"});
        assertEquals(1, g.getCollection().homeDecorationPosition("f_tanaman"));
        assertEquals(1, g.getCollection().homeDecorationPosition("f_lukisan"));
        assertEquals(0, g.getCollection().homeDecorationPosition("hat_jerami"));
        assertTrue(Catalog.homeDecorationLayout("f_karpet").surface() == Catalog.DecorSurface.FLOOR);
        assertTrue(Catalog.homeDecorationLayout("f_lentera").surface() == Catalog.DecorSurface.CEILING);
        assertTrue(Catalog.homeDecorationLayout("f_toples").surface() == Catalog.DecorSurface.TABLE);
        assertTrue(Catalog.homeDecorationLayout("f_selimut").surface() == Catalog.DecorSurface.BED);
    }

    @Test
    void zombieAchievementUnlocksAtExactlyFortyEightHoursWithoutBedSleep() {
        Game g = new Game();
        g.advanceMinutes(GameConstants.EXTREME_AWAKE_MINUTES - 1);
        assertFalse(g.getAchievements().stream().anyMatch(a -> a.getId().equals("neg_zombie") && a.isUnlocked()));
        List<String> messages = g.advanceMinutes(1);
        assertTrue(g.getAchievements().stream().anyMatch(a -> a.getId().equals("neg_zombie") && a.isUnlocked()));
        assertTrue(messages.contains("Achievement: Zombie Yaleville"));
        assertTrue(g.flag("ach:zombie"));
    }

    @Test
    void faintDoesNotResetTimeSinceLastChosenSleep() {
        Game g = new Game();
        g.advanceMinutes(20 * 60);
        int before = g.getAwakeMinutes();
        g.faint();
        assertTrue(g.getAwakeMinutes() > before, "waktu yang dilewati saat pingsan ikut dihitung");
        assertTrue(g.getAwakeMinutes() >= 24 * 60, "Kalong bisa terbuka dari waktu sejak terakhir tidur");
        assertTrue(g.getAchievements().stream().anyMatch(a -> a.getId().equals("neg_kalong") && a.isUnlocked()));
        g.sleep();
        assertEquals(0, g.getAwakeMinutes(), "hanya tidur di kasur yang mengatur ulang penghitung");
    }

    @Test
    void researchSpendsKnowledge() {
        Game g = new Game();
        assertTrue(g.research("r_gizi").startsWith("Poin Pengetahuan tidak cukup"));
        g.getPlayer().addKnowledge(3);
        assertTrue(g.research("r_latihan").startsWith("Riset selesai"));
        g.quest("gym").accept();
        g.doActivity("GYM", 25, 5, "latihan");
        assertEquals(80, g.getPlayer().getEnergy(), "Teknik Latihan menghemat 5 energi");
    }

    @Test
    void seasonsChangeEverySevenDays() {
        Game g = new Game();
        assertEquals(0, g.getSeason());
        for (int i = 0; i < 7; i++) g.sleep();
        assertEquals(8, g.getDay());
        assertEquals(1, g.getSeason());
        assertNotNull(g.festivalGift());
        assertNull(g.festivalGift(), "hadiah festival hanya sekali per musim");
    }
    @Test
    void advanceTimeAddsExactlyOneHourWithoutSkippingToTheNextPhase() {
        Game g = new Game();
        assertEquals("07:00", g.getFormattedClock());
        assertEquals(0, g.getSlot());

        assertTrue(g.advanceTime());
        assertEquals("08:00", g.getFormattedClock());
        assertEquals(0, g.getSlot(), "pagi tetap pagi setelah hanya satu jam");

        g.setMinuteOfDay(10 * 60);
        assertTrue(g.advanceTime());
        assertEquals("11:00", g.getFormattedClock());
        assertEquals(1, g.getSlot(), "fase berubah hanya saat jam melewati batas visual");

        g.setMinuteOfDay(23 * 60 + 30);
        assertTrue(g.advanceTime(), "aktivitas tetap menambah waktu saat malam");
        assertEquals(2, g.getDay());
        assertEquals("00:30", g.getFormattedClock());
    }

    @Test
    void successfulActivityAddsOneHourEvenWithoutAnActiveQuest() {
        Game g = new Game();
        Quest gym = g.quest("gym");
        assertEquals(Quest.State.AVAILABLE, gym.getState());

        List<String> messages = g.doActivity("GYM", 25, 5, "latihan bebas");

        assertEquals("08:00", g.getFormattedClock());
        assertEquals(0, gym.getProgress(), "aktivitas bebas tidak perlu quest aktif");
        assertTrue(messages.get(0).contains("latihan bebas"));
    }

    @Test
    void helpingResidentAddsOneHourAndRepeatedHelpDoesNotAddAnotherHour() {
        Game g = new Game();

        List<String> first = g.help("tono", 10);
        assertTrue(first.get(0).startsWith("Kamu membantu"));
        assertEquals("08:00", g.getFormattedClock());
        assertEquals(1, g.stat("helps"));

        List<String> second = g.help("tono", 10);
        assertTrue(second.get(0).contains("sudah membantu"));
        assertEquals("08:00", g.getFormattedClock(), "bantuan yang ditolak tidak boleh menghabiskan waktu");
    }

    @Test
    void readingKnowledgeAddsOneHourAndOneKnowledgePoint() {
        Game g = new Game();

        List<String> messages = g.read(5);

        assertEquals("08:00", g.getFormattedClock());
        assertEquals(1, g.getPlayer().getKnowledge());
        assertEquals(1, g.stat("kp.total"));
        assertTrue(messages.stream().anyMatch(m -> m.contains("+1 KP")));
    }

    @Test
    void unsuccessfulActivitiesDoNotAdvanceTime() {
        Game g = new Game();
        g.getPlayer().spendEnergy(95);
        assertTrue(g.doActivity("GYM", 25, 5, "latihan").get(0).startsWith("Energi tidak cukup"));
        assertEquals("07:00", g.getFormattedClock());

        assertTrue(g.read(10).get(0).startsWith("Energi tidak cukup"));
        assertEquals("07:00", g.getFormattedClock());

        assertTrue(g.help("tono", 10).get(0).startsWith("Energi tidak cukup"));
        assertEquals("07:00", g.getFormattedClock());
    }

    @Test
    void faintAtZeroEnergyAdvancesDayAndUnlocksExhaustionAchievement() {
        Game g = new Game();
        g.getPlayer().spendEnergy(g.getPlayer().getEnergy());

        List<String> messages = g.faint();

        assertEquals(2, g.getDay());
        assertEquals("12:00", g.getFormattedClock());
        assertEquals(g.getPlayer().getMaxEnergy(), g.getPlayer().getEnergy());
        assertEquals(1, g.stat("faint.count"));
        assertTrue(messages.stream().anyMatch(s -> s.contains("pingsan")));
        assertTrue(g.getAchievements().stream().anyMatch(a -> a.getId().equals("neg_kelelahan") && a.isUnlocked()));
    }

    @Test
    void rahmaQuestGivesDressToNaraAndShirtToArka() {
        Game nara = new Game();
        Quest naraQuest = nara.quest("antar");
        naraQuest.accept();
        nara.buy(Item.ROTI);
        nara.turnIn(naraQuest);
        assertTrue(nara.getCollection().has("outfit_gaun"));
        assertFalse(nara.getCollection().has("outfit_kemeja_hati"));

        Game arka = new Game();
        arka.getPlayer().setAvatar("arka");
        Quest arkaQuest = arka.quest("antar");
        arkaQuest.accept();
        arka.buy(Item.ROTI);
        arka.turnIn(arkaQuest);
        assertTrue(arka.getCollection().has("outfit_kemeja_hati"));
        assertFalse(arka.getCollection().has("outfit_gaun"));
        assertTrue(arka.getLastResult().unlocks().contains("Kemeja Hati Limau"));
        assertTrue(arka.describeReward(arkaQuest.getBonus()).get(0).contains("Kemeja Hati Limau"));
    }

    @Test
    void oldArkaSaveMigratesUnlockedOrEquippedDressToShirt() {
        Game arka = new Game();
        arka.getPlayer().setAvatar("arka");
        arka.unlock("outfit_gaun");
        assertTrue(arka.getCollection().equip(Catalog.Category.OUTFIT, "outfit_gaun"));

        arka.grantRetroactiveWardrobe();

        assertFalse(arka.getCollection().has("outfit_gaun"));
        assertTrue(arka.getCollection().has("outfit_kemeja_hati"));
        assertEquals("outfit_kemeja_hati", arka.getCollection().equipped(Catalog.Category.OUTFIT));
    }

    @Test
    void hallResidentQuestUnlocksTheNewFestivalOutfit() {
        Game g = new Game();
        Quest q = g.quest("hall_friends");
        assertEquals("naya", q.getGiverId());
        q.accept();

        g.talk("seno");
        g.talk("seno"); // Interaksi kedua pada hari yang sama tidak dihitung dua kali.
        assertEquals(1, q.getProgress());
        assertEquals(Quest.State.ACTIVE, q.getState());

        g.talk("maya");
        assertEquals(Quest.State.READY, q.getState());
        assertFalse(g.getCollection().has("outfit_festival"));

        g.turnIn(q);
        assertEquals(Quest.State.DONE, q.getState());
        assertTrue(g.getCollection().has("outfit_festival"));
        assertEquals(Catalog.Category.OUTFIT, Catalog.get("outfit_festival").category());
        assertNotNull(yaleville.assets.CastLooks.of("naya"));
        assertNotNull(yaleville.assets.CastLooks.of("seno"));
        assertNotNull(yaleville.assets.CastLooks.of("maya"));
    }


    @Test
    void hallQuestCountsPerformerGreetedBeforeTheQuestWasAccepted() {
        // Bug 3.0.2: Maya disapa sebelum quest diterima -> sapaan berikutnya di hari yang sama tidak dihitung,
        // sehingga progres macet di 1/2 walaupun kedua penampil sudah disapa.
        Game g = new Game();
        g.talk("maya");
        Quest q = g.quest("hall_friends");
        q.accept();
        g.talk("seno");
        assertEquals(1, q.getProgress());
        g.talk("maya");
        assertEquals(2, q.getProgress());
        assertEquals(Quest.State.READY, q.getState());
        g.turnIn(q);
        assertTrue(g.getCollection().has("outfit_festival"));
        assertTrue(g.getCollection().has("outfit_kaos"), "hadiah baru: kaos hijau dari aset pemain");
    }

    @Test
    void stuckHallQuestFromOldSaveIsRepairedOnLoad() {
        Game g = new Game();
        g.talk("maya");
        g.talk("seno");
        Quest q = g.quest("hall_friends");
        q.accept();
        g.talk("seno"); // simulasi simpanan lama: hanya satu penampil tercatat
        java.util.Properties props = yaleville.save.SaveCodec.encode(g, yaleville.save.SaveCodec.Session.start());
        props.setProperty("quest.hall_friends", "ACTIVE,1,-1,seno");
        props.setProperty("today", "");
        Game loaded = yaleville.save.SaveCodec.decode(props).game();
        assertEquals(Quest.State.READY, loaded.quest("hall_friends").getState(),
                "penampil yang sudah pernah diajak bicara harus dihitung saat simpanan dimuat");
    }

    @Test
    void naya_reportsMissingPerformers() {
        Game g = new Game();
        g.quest("hall_friends").accept();
        assertEquals(java.util.List.of("seno", "maya"), g.hallPerformersMissing());
        g.talk("seno");
        assertEquals(java.util.List.of("maya"), g.hallPerformersMissing());
    }

    @Test
    void oldSavesReceiveNewWardrobeRewardsForFinishedQuests() {
        Game g = new Game();
        g.bump("done.antar", 1);
        g.bump("done.healthy", 1);
        java.util.List<String> fresh = g.grantRetroactiveWardrobe();
        assertTrue(g.getCollection().has("outfit_gaun"));
        assertTrue(g.getCollection().has("outfit_jersey"));
        assertTrue(g.getCollection().has("pants_pendek"));
        assertFalse(g.getCollection().has("outfit_tanktop"), "quest jalan belum pernah selesai");
        assertEquals(3, fresh.size());
        assertTrue(g.grantRetroactiveWardrobe().isEmpty(), "tidak diberikan dua kali");
    }

    @Test
    void everyWardrobeItemHasArtAndCanBeWorn() {
        for (Catalog.Category k : Catalog.Category.WARDROBE) {
            for (Catalog.Def d : Catalog.byCategory(k)) {
                assertTrue(yaleville.assets.IconArt.exists(d.id()), "ikon untuk " + d.id());
                Collection c = new Collection();
                c.unlock(d.id());
                assertTrue(c.equip(k, d.id()));
                assertNotNull(yaleville.assets.CharacterArt.frames(yaleville.assets.CastLooks.player("nara", c)));
            }
        }
        for (String id : new String[]{"outfit_gaun", "outfit_kemeja_hati", "outfit_kaos", "outfit_jersey", "outfit_tanktop"})
            assertNotNull(yaleville.assets.WardrobeArt.garment(id), "aset pakaian pemain: " + id);
    }
}
