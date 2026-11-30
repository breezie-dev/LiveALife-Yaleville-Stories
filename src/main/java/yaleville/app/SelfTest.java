package yaleville.app;

import java.io.IOException;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.function.BooleanSupplier;
import java.util.zip.CRC32;
import java.util.zip.Deflater;
import java.util.zip.DeflaterOutputStream;

import javafx.animation.AnimationTimer;
import javafx.application.Platform;
import javafx.scene.canvas.Canvas;
import javafx.scene.image.PixelReader;
import javafx.scene.image.WritableImage;
import javafx.scene.input.KeyCode;
import javafx.stage.Stage;
import yaleville.assets.CharacterArt;
import yaleville.model.Game;
import yaleville.model.Item;
import yaleville.quest.Quest;
import yaleville.save.SaveManager;
import yaleville.ui.JournalPanel;
import yaleville.ui.ShopPanel;

/*
 * Uji otomatis menyeluruh: memainkan game dari menu utama, membuka semua panel, tidur,
 * memilih karakter, berjalan ke semua lokasi, menyelesaikan quest,
 * menguji simpan/muat, musim, cerita hati, dan ending, sambil mengambil tangkapan layar.
 * Waktu game dimajukan dengan langkah tetap sehingga hasilnya konsisten
 */
final class SelfTest {
    private record Step(String name, Runnable action, double waitAfter, BooleanSupplier until) {}

    private static final double DT = 1 / 30.0;
    private final GameController c;
    private final Canvas canvas;
    private final Stage stage;
    private final List<Step> steps = new ArrayList<>();
    private final List<String> log = new ArrayList<>();
    private final Path out;
    private int failures, index, shotNo;
    private double wait = 0.5;
    private BooleanSupplier until;
    private double untilTimeout;

    SelfTest(GameController c, Canvas canvas, Stage stage) {
        this.c = c;
        this.canvas = canvas;
        this.stage = stage;
        this.out = Paths.get(System.getProperty("yaleville.selftest.out", "selftest-output"));
    }

    void start() {
        try {
            Files.createDirectories(out);
            Path data = Paths.get(System.getProperty("yaleville.selftest.data", out.resolve("data").toString()));
            Files.createDirectories(data);
            try (var files = Files.list(data)) {
                for (Path f : (Iterable<Path>) files::iterator) Files.deleteIfExists(f);
            }
            SaveManager.setDataDirForTests(data);
            log("Folder simpanan uji: " + data.toAbsolutePath());
        } catch (IOException e) {
            throw new IllegalStateException(e);
        }
        script();
        new AnimationTimer() {
            @Override
            public void handle(long now) {
                // majukan waktu game 4 langkah per frame
                for (int i = 0; i < 4; i++) {
                    c.update(DT);
                    if (until != null) {
                        untilTimeout -= DT;
                        if (until.getAsBoolean() || untilTimeout <= 0) {
                            if (untilTimeout <= 0) {
                                failures++;
                                log("GAGAL menunggu kondisi (timeout) pada langkah " + index);
                            }
                            until = null;
                            wait = 0.1;
                        }
                        continue;
                    }
                    wait -= DT;
                }
                if (until != null || wait > 0) return;
                if (index >= steps.size()) {
                    stop();
                    finish();
                    return;
                }
                Step s = steps.get(index++);
                try {
                    s.action().run();
                    log("OK   " + s.name());
                } catch (RuntimeException | AssertionError e) {
                    failures++;
                    log("GAGAL " + s.name() + " -> " + e);
                    e.printStackTrace();
                }
                wait = s.waitAfter();
                if (s.until() != null) {
                    until = s.until();
                    untilTimeout = 30;
                }
            }
        }.start();
    }

    // skenario
    private Game g() { return c.game(); }

    private void energy() {
        g().getPlayer().restoreEnergy(500);
    }

    private void script() {
        step("Menu utama tampil", () -> check(c.screen() == GameController.Screen.TITLE, "harus di menu"), 1.2);
        shot("01-menu-utama");
        step("Mulai baru -> pilih karakter", c::newGame, 0.6);
        shot("02-pilih-karakter");
        step("Pilih Nara", () -> c.chooseAvatar("nara"), 0.25);
        shot("03-memuat");
        waitUntil("Dunia termuat", () -> c.screen() == GameController.Screen.PLAY && c.dialog().isVisible());
        step("Prolog tampil", () -> check(c.dialog().isVisible(), "prolog harus tampil"), 0.8);
        shot("04-prolog");
        step("Lewati prolog", c::debugSkipDialog, 1.0);
        step("Gerak dengan keyboard (D)", () -> c.keyPressed(KeyCode.D), 0.8);
        step("Lepas tombol", () -> {
            c.keyReleased(KeyCode.D);
            check(c.world().player.x > 322, "pemain harus bergerak ke kanan: x=" + c.world().player.x);
        }, 0.6);
        shot("05-alun-alun-pagi");

        // Pak Lurah & papan quest
        step("Bicara dengan Pak Lurah", () -> c.debugInteract("npc:lurah"), 0.8);
        shot("06-dialog-lurah");
        step("Tanya quest", () -> c.debugChoose("Ada yang bisa"), 0.4);
        step("Baca permintaan", c::debugSkipDialog, 0.3);
        step("Terima quest lurah", () -> c.debugChoose("Terima"), 0.3);
        step("Selesai bicara", () -> {
            c.debugSkipDialog();
            check(g().quest("lurah").getState() == Quest.State.ACTIVE, "quest lurah aktif");
        }, 0.5);
        step("Buka papan quest", () -> c.debugInteract("board"), 0.6);
        shot("07-papan-quest");
        for (String id : new String[]{"helping", "earlybird", "bookworm", "community", "healthy", "explorer", "heart", "legacy"}) {
            step("Ambil quest " + id, () -> {
                Quest q = g().quest(id);
                c.debugChoose("[" + (q.getTier().name().equals("HARIAN") 
                ? "Harian" : q.getTier().name().equals("MINGGUAN") ? "Mingguan" : "EPIC") + "] " + q.getTitle());
                c.dialog().finish();
                c.debugChoose("Ambil quest");
                check(q.getState() == Quest.State.ACTIVE, id + " aktif");
            }, 0.15);
        }
        step("Tutup papan", () -> c.debugChoose("Tutup"), 0.4);
        step("Buka ulang papan quest untuk uji tombol angka 9", () -> c.debugInteract("board"), 0.3);
        step("Tutup papan dengan tombol angka 9", () -> {
            check(c.dialog().isVisible(), "papan quest harus terbuka");
            c.keyPressed(KeyCode.DIGIT9);
            check(!c.dialog().isVisible(), "angka 9 harus memilih opsi Tutup papan");
        }, 0.4);

        // warga sekitar
        step("Bantu Pak Tono", () -> {
            c.debugInteract("npc:tono");
            c.dialog().finish();
            c.debugChoose("Bantu menyapu");
        }, 3.0);
        shot("08-bantu-tono");
        step("Tutup ucapan Tono", () -> {
            c.debugSkipDialog();
            check(g().helpedToday("tono"), "tono dibantu");
        }, 0.3);

        // Gym
        step("Masuk Gym", () -> c.debugGo("gym", -1, -1, CharacterArt.UP), 1.0);
        shot("09-gym");
        step("Terima quest Pak Bayu", () -> {
            c.debugInteract("npc:bayu");
            c.debugChoose("Ada yang bisa");
            c.debugSkipDialog();
            c.debugChoose("Terima");
            c.debugSkipDialog();
        }, 0.4);
        step("Latihan treadmill", () -> {
            energy();
            c.debugInteract("treadmill");
        }, 1.2);
        shot("10-treadmill");
        step("Selesai treadmill", () -> {
        }, 2.0);
        step("Tutup adegan", () -> {
            c.debugSkipDialog();
            check(g().stat("act.GYM") == 1, "act.GYM = 1");
            check(g().getSlot() == 1, "waktu jadi siang");
            check(g().quest("earlybird").getState() == Quest.State.READY, "early bird siap");
        }, 0.4);
        step("Angkat dumbel", () -> {
            energy();
            c.debugInteract("dumbbell");
        }, 3.0);
        step("Tutup adegan dumbel", c::debugSkipDialog, 0.3);
        step("Lapor ke Pak Bayu", () -> {
            check(g().quest("gym").getState() == Quest.State.READY, "quest gym siap");
            c.debugInteract("npc:bayu");
            c.debugChoose("Laporkan");
        }, 0.6);
        shot("11-quest-selesai");
        step("Tutup laporan", c::debugSkipDialog, 3.0);
        step("Yoga & samsak", () -> {
            energy();
            c.debugInteract("yoga");
        }, 1.4);
        shot("12-yoga");
        step("Tutup yoga", () -> {
            c.debugSkipDialog();
            check(g().quest("gym").getState() == Quest.State.DONE, "gym selesai");
        }, 0.5);

        // Swalayan
        step("Ke Swalayan", () -> c.debugGo("shop", -1, -1, CharacterArt.UP), 1.0);
        shot("13-swalayan");
        step("Terima quest Bu Sari", () -> {
            c.debugInteract("npc:sari");
            c.debugChoose("Ada yang bisa");
            c.debugSkipDialog();
            c.debugChoose("Terima");
            c.debugSkipDialog();
        }, 0.3);
        step("Buka toko", () -> c.debugInteract("shop"), 0.6);
        shot("14-toko");
        step("Beli makanan", () -> {
            g().getPlayer().addCoins(200);
            c.buyItem(Item.NASI_GORENG);
            c.buyItem(Item.ROTI);
            c.buyItem(Item.ROTI);
            check(g().getPlayer().getInventory().count(Item.ROTI) == 2, "2 roti");
        }, 0.4);
        step("Butik", () -> {
            c.closePanels();
            c.debugInteract("boutique");
            check(c.shop().isVisible() && c.shop().mode() == ShopPanel.Mode.BOUTIQUE, "butik terbuka");
        }, 0.4);
        shot("15-butik");
        step("Beli topi jerami & katalog dekorasi", () -> {
            c.buyUnlock(yaleville.model.Catalog.get("hat_jerami"));
            c.buyUnlock(yaleville.model.Catalog.get("f_tanaman"));
            c.buyUnlock(yaleville.model.Catalog.get("f_lampu"));
            check(g().getCollection().has("hat_jerami"), "topi dimiliki");
            c.closePanels();
        }, 0.3);
        step("Makan nasi goreng dari tas", () -> {
            c.togglePanel(JournalPanel.BAG);
            c.useItem(Item.NASI_GORENG);
            check(g().quest("sarapan").getState() == Quest.State.READY, "sarapan siap");
        }, 0.6);
        shot("16-tas");
        step("Lapor Bu Sari", () -> {
            c.closePanels();
            c.debugInteract("npc:sari");
            c.debugChoose("Laporkan");
        }, 0.5);
        step("Tutup laporan Bu Sari", c::debugSkipDialog, 3.0);

        // Rumah Bu Rahma
        step("Ke rumah Bu Rahma", () -> c.debugGo("rahma", -1, -1, CharacterArt.UP), 1.0);
        shot("17-rumah-bu-rahma");
        step("Terima & serahkan roti", () -> {
            c.debugInteract("npc:rahma");
            c.debugChoose("Ada yang bisa");
            c.debugSkipDialog();
            c.debugChoose("Terima");
            c.debugSkipDialog();
            c.debugInteract("npc:rahma");
            c.debugChoose("Serahkan");
        }, 0.5);
        step("Tutup laporan Bu Rahma", () -> {
            c.debugSkipDialog();
            check(g().quest("antar").getState() == Quest.State.DONE, "antar selesai");
        }, 3.0);
        waitUntil("Etalase gaun dari Bu Rahma", () -> c.dialog().isVisible() && c.dialog().hasChoices());
        step("Animasi etalase", () -> { }, 0.8);
        shot("17a-pakaian-baru-gaun");
        step("Pakai gaun sekarang", () -> {
            c.debugChoose("Pakai sekarang");
            check("outfit_gaun".equals(g().getCollection().equipped(yaleville.model.Catalog.Category.OUTFIT)), "gaun dipakai");
        }, 1.0);
        shot("17b-memakai-gaun");
        step("Minum teh", () -> c.debugInteract("tea"), 0.5);
        step("Tutup teh", c::debugSkipDialog, 0.3);

        // Balai Desa: regresi bug "sapa 2 penampil tapi terhitung 1"
        step("Ke Balai Desa", () -> c.debugGo("hall", -1, -1, CharacterArt.UP), 1.0);
        step("Sapa Maya sebelum quest diterima", () -> {
            c.debugInteract("npc:maya");
            c.debugSkipDialog();
            c.debugChoose("Sampai jumpa");
        }, 0.4);
        step("Terima quest dari Naya", () -> {
            c.debugInteract("npc:naya");
            c.debugChoose("Ada yang bisa");
            c.debugSkipDialog();
            c.debugChoose("Terima");
            c.debugSkipDialog();
        }, 0.4);
        step("Sapa Seno lalu Maya lagi", () -> {
            c.debugInteract("npc:seno");
            c.debugSkipDialog();
            c.debugChoose("Sampai jumpa");
            c.debugInteract("npc:maya");
            c.debugSkipDialog();
            c.debugChoose("Sampai jumpa");
            check(g().quest("hall_friends").getProgress() == 2, "kedua penampil terhitung (progres "
                    + g().quest("hall_friends").getProgress() + "/2)");
            check(g().quest("hall_friends").getState() == Quest.State.READY, "quest balai desa siap diklaim");
        }, 0.4);
        step("Klaim hadiah ke Naya", () -> {
            c.debugInteract("npc:naya");
            c.debugChoose("Laporkan");
        }, 0.5);
        step("Tutup laporan Naya", c::debugSkipDialog, 0.5);
        waitUntil("Etalase hadiah Naya", () -> c.dialog().isVisible() && c.dialog().hasChoices());
        step("Animasi etalase", () -> { }, 1.2);
        shot("17c-hadiah-balai-desa");
        step("Simpan kemeja, pakai kaos hijau", () -> {
            c.debugChoose("Simpan");
        }, 0.1);
        waitUntil("Etalase kaos hijau", () -> c.dialog().isVisible() && c.dialog().hasChoices());
        step("Pakai kaos hijau", () -> {
            c.debugChoose("Pakai sekarang");
            check(g().getCollection().has("outfit_festival") && g().getCollection().has("outfit_kaos"), "dua pakaian hadiah");
            check("outfit_kaos".equals(g().getCollection().equipped(yaleville.model.Catalog.Category.OUTFIT)), "kaos dipakai");
            c.debugSkipDialog();
        }, 1.0);
        shot("17d-balai-desa-kaos");

        // Perpustakaan
        step("Ke Perpustakaan", () -> c.debugGo("library", -1, -1, CharacterArt.UP), 1.0);
        shot("18-perpustakaan");
        step("Baca rak buku besar", () -> {
            energy();
            c.debugInteract("bigshelf");
        }, 2.2);
        shot("19-baca-pengetahuan");
        step("Tutup bacaan", () -> {
            c.debugSkipDialog();
            check(g().quest("bookworm").getState() == Quest.State.READY, "bookworm siap");
        }, 0.3);
        step("Sudut riset", () -> {
            g().getPlayer().addKnowledge(3);
            c.debugInteract("research");
        }, 0.5);
        shot("20-riset");
        step("Riset Gizi Seimbang", () -> {
            c.debugChoose("Gizi Seimbang");
            check(g().getCollection().has("r_gizi"), "riset gizi");
        }, 0.4);
        step("Tutup riset", () -> {
            c.debugSkipDialog();
            if (c.dialog().hasChoices()) c.debugChoose("Selesai");
        }, 0.3);
        step("Belajar (Mbak Dina)", () -> {
            c.debugInteract("npc:dina");
            c.debugChoose("Ada yang bisa");
            c.debugSkipDialog();
            c.debugChoose("Terima");
            c.debugSkipDialog();
            energy();
            c.debugInteract("study");
        }, 3.0);
        step("Tutup belajar", c::debugSkipDialog, 0.3);

        // Taman
        step("Ke Taman", () -> c.debugGo("park", -1, -1, CharacterArt.DOWN), 1.0);
        shot("21-taman");
        step("Terima quest Kakek Anto", () -> {
            c.debugInteract("npc:anto");
            c.debugChoose("Ada yang bisa");
            c.debugSkipDialog();
            c.debugChoose("Terima");
            c.debugSkipDialog();
        }, 0.3);
        step("Jalan santai", () -> {
            energy();
            c.debugInteract("walk");
        }, 4.0);
        shot("22-jalan-santai");
        waitUntil("Jalan selesai", () -> c.dialog().isVisible());
        step("Tutup jalan", c::debugSkipDialog, 0.3);
        step("Hadiah festival", () -> c.debugInteract("festival"), 0.6);
        shot("23-festival");
        step("Tutup festival", () -> {
            c.debugSkipDialog();
            check(g().getCollection().has("f_vas_sakura"), "vas sakura");
        }, 0.3);

        // Malam, cahaya
        step("Malam di alun-alun", () -> {
            g().setSlot(3);
            c.debugGo("square", 320, 236, CharacterArt.UP);
        }, 3.0);
        shot("24-alun-alun-malam");

        // Lapor Pak Lurah (3 warga) -> ending
        step("Klaim quest papan yang siap", () -> {
            for (String id : new String[]{"earlybird", "bookworm", "helping", "explorer"}) {
                Quest q = g().quest(id);
                if (q.getState() == Quest.State.READY) {
                    c.claimQuest(q);
                    c.debugSkipDialog();
                }
            }
        }, 2.0);
        step("Lapor Pak Lurah", () -> {
            c.debugSkipDialog();
            check(g().quest("lurah").getState() == Quest.State.READY, "quest lurah siap: " + g().quest("lurah").progressText());
            c.debugInteract("npc:lurah");
            c.debugChoose("Laporkan");
        }, 0.5);
        step("Lanjut ke ending", c::debugSkipDialog, 2.0);
        waitUntil("Ending dimulai", () -> c.dialog().isVisible());
        shot("25-ending-warga-teladan");
        step("Selesaikan ending", c::debugSkipDialog, 2.5);
        shot("26-kembang-api");
        step("Ending tersimpan", () -> check(g().flag("ending:lurah"), "flag ending"), 6.0);

        // Panel
        step("Jurnal: Quest", () -> c.togglePanel(JournalPanel.QUEST), 0.4);
        shot("27-jurnal-quest");
        step("Jurnal: Prestasi", () -> c.togglePanel(JournalPanel.ACHIEVEMENT), 0.4);
        shot("28-jurnal-prestasi");
        step("Jurnal: Koleksi", () -> c.togglePanel(JournalPanel.COLLECTION), 0.4);
        shot("29-jurnal-koleksi");
        step("Profil: pakai topi", () -> {
            c.togglePanel(JournalPanel.PROFILE);
            c.equip(yaleville.model.Catalog.Category.HAT, "hat_jerami");
            check("hat_jerami".equals(g().getCollection().equipped(yaleville.model.Catalog.Category.HAT)), "topi dipakai");
            g().getPlayer().addCoins(200);
            c.buyUnlock(yaleville.model.Catalog.get("pants_jeans"));
            c.buyUnlock(yaleville.model.Catalog.get("shoes_kets"));
            c.equip(yaleville.model.Catalog.Category.PANTS, "pants_jeans");
            c.equip(yaleville.model.Catalog.Category.SHOES, "shoes_kets");
            check("pants_jeans".equals(g().getCollection().equipped(yaleville.model.Catalog.Category.PANTS)), "celana dipakai");
            check("shoes_kets".equals(g().getCollection().equipped(yaleville.model.Catalog.Category.SHOES)), "sepatu dipakai");
        }, 0.6);
        shot("30-jurnal-profil");
        step("Prestasi negatif", () -> c.togglePanel(JournalPanel.NEGATIVE_ACHIEVEMENT), 0.4);
        shot("31-jurnal-prestasi-negatif");
        step("Peta desa", () -> {
            c.closePanels();
            c.toggleMap();
        }, 0.5);
        shot("32-peta");
        step("Pindah lewat peta ke rumah", () -> c.travel("home"), 1.6);
        shot("33-rumah");
        step("Tidur", () -> {
            c.debugInteract("bed");
            c.debugChoose("Tidur");
        }, 0.1);
        waitUntil("Pagi berikutnya", () -> g().getDay() == 2 && c.dialog().isVisible());
        shot("34-pagi-hari-2");
        step("Hari 2", () -> {
            c.debugSkipDialog();
            check(g().getSlot() == 0, "pagi");
            check(g().getPlayer().getEnergy() == g().getPlayer().getMaxEnergy(), "energi penuh");
            check(g().quest("gym").getState() == Quest.State.AVAILABLE, "quest harian kembali");
        }, 0.3);

        // cerita hati
        step("Cerita hati Bu Rahma", () -> {
            g().addFriendship("rahma", 40);
            c.debugGo("rahma", -1, -1, CharacterArt.UP);
            c.debugInteract("npc:rahma");
        }, 0.8);
        shot("35-cerita-hati");
        step("Selesaikan cerita hati", () -> {
            c.debugSkipDialog();
            check(g().getCollection().has("f_selimut"), "selimut rajut");
            if (c.dialog().hasChoices()) c.debugChoose("Sampai jumpa");
        }, 2.5);

        // simpan & muat
        String[] snap = new String[1];
        step("Simpan lalu kembali ke menu", () -> {
            c.saveNow();
            snap[0] = c.debugState();
            c.backToTitle();
        }, 1.0);
        step("Lanjutkan permainan", c::continueGame, 0.2);
        waitUntil("Permainan dimuat", () -> c.screen() == GameController.Screen.PLAY);
        step("Status sama setelah dimuat", () 
        -> check(c.debugState().equals(snap[0]), "status berbeda:\n" + snap[0] + "\nvs\n" + c.debugState()), 1.0);

        // musim
        for (int s = 1; s < 4; s++) {
            final int season = s;
            step("Musim " + Game.SEASONS[s], () -> {
                g().restore(1 + season * Game.DAYS_PER_SEASON, g().getStreak(), g().getLastActiveDay(), g().getCompletedCount());
                g().setSlot(season == 2 ? 2 : 1);
                c.debugGo(season == 1 ? "park" : "square", season == 1 ? 300 : 320, season == 1 ? 120 : 236, CharacterArt.DOWN);
            }, 3.0);
            shot(String.format("%d-musim-%s", 36 + s, Game.SEASONS[s].toLowerCase()));
        }
        step("Laporan akhir", () -> log(c.debugState()), 0.1);
    }

    private void step(String name, Runnable r, double waitAfter) { 
        steps.add(new Step(name, r, waitAfter, null)); 
    }

    private void waitUntil(String name, BooleanSupplier cond) { 
        steps.add(new Step("Tunggu: " + name, () -> { }, 0, cond)); 
    }

    private void shot(String name) {
        steps.add(new Step("Tangkapan layar " + name, () -> {
            c.render(canvas.getGraphicsContext2D());
            WritableImage img = canvas.snapshot(null, null);
            try {
                writePng(img, out.resolve(name + ".png"));
                shotNo++;
            } catch (IOException e) {
                throw new IllegalStateException(e);
            }
        }, 0, null));
    }

    private static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
    }

    private void log(String s) {
        log.add(s);
        System.out.println("[selftest] " + s);
    }

    private void finish() {
        log("Selesai: " + steps.size() + " langkah, " + shotNo + " tangkapan layar, " + failures + " gagal.");
        try {
            Files.write(out.resolve("laporan-selftest.txt"), log, StandardCharsets.UTF_8);
        } catch (IOException e) {
            e.printStackTrace();
        }
        int code = failures == 0 ? 0 : 1;
        Platform.exit();
        System.exit(code);
    }

    // PNG tanpa javafx.swing
    static void writePng(WritableImage img, Path file) throws IOException {
        int w = (int) img.getWidth(), h = (int) img.getHeight();
        PixelReader pr = img.getPixelReader();
        byte[] raw = new byte[(w * 3 + 1) * h];
        int p = 0;
        for (int y = 0; y < h; y++) {
            raw[p++] = 0;
            for (int x = 0; x < w; x++) {
                int argb = pr.getArgb(x, y);
                raw[p++] = (byte) (argb >> 16);
                raw[p++] = (byte) (argb >> 8);
                raw[p++] = (byte) argb;
            }
        }
        java.io.ByteArrayOutputStream z = new java.io.ByteArrayOutputStream();
        try (DeflaterOutputStream d = new DeflaterOutputStream(z, new Deflater(6))) {
            d.write(raw);
        }
        try (OutputStream os = Files.newOutputStream(file)) {
            os.write(new byte[]{(byte) 0x89, 'P', 'N', 'G', '\r', '\n', 0x1a, '\n'});
            java.nio.ByteBuffer ihdr = java.nio.ByteBuffer.allocate(13);
            ihdr.putInt(w).putInt(h).put((byte) 8).put((byte) 2).put((byte) 0).put((byte) 0).put((byte) 0);
            chunk(os, "IHDR", ihdr.array());
            chunk(os, "IDAT", z.toByteArray());
            chunk(os, "IEND", new byte[0]);
        }
    }

    private static void chunk(OutputStream os, String type, byte[] data) throws IOException {
        java.nio.ByteBuffer len = java.nio.ByteBuffer.allocate(4).putInt(data.length);
        os.write(len.array());
        byte[] t = type.getBytes(StandardCharsets.US_ASCII);
        os.write(t);
        os.write(data);
        CRC32 crc = new CRC32();
        crc.update(t);
        crc.update(data);
        os.write(java.nio.ByteBuffer.allocate(4).putInt((int) crc.getValue()).array());
    }
}