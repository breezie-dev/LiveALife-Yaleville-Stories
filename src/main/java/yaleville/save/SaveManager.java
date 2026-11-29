package yaleville.save;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.List;
import java.util.Properties;

import yaleville.model.Game;

/*
 * Menyimpan dan memuat progres permainan (lapisan berkas; isi diatur {@link SaveCodec}).
 * <p>
 * Lokasi file:
 * <ul>
 *   <li>Windows: {@code %APPDATA%\LiveALifeYalevilleStories\save.properties}</li>
 *   <li>OS lain: {@code ~/.live-a-life-yaleville/save.properties}</li>
 * </ul>
 * Penulisan atomik (tulis ke file sementara lalu dipindah) dengan cadangan .bak. Simpanan
 */
public final class SaveManager {
    private SaveManager() {}

    // Ringkasan singkat isi file simpanan untuk ditampilkan di menu utama
    public record Summary(int day, int level, int coins, String phase, String avatar) {}

    public static final String APP_FOLDER = "LiveALifeYalevilleStories";
    private static final String FILE_NAME = "save.properties";
    private static Path dirOverride;

    // Folder data game (bisa dioverride untuk pengujian)
    public static Path dataDir() {
        if (dirOverride != null) 
            return dirOverride;
        String prop = System.getProperty("yaleville.dataDir");
        if (prop != null && !prop.isBlank()) 
            return Paths.get(prop);
        if (isWindows()) {
            String appData = System.getenv("APPDATA");
            if (appData != null && !appData.isBlank())
                return Paths.get(appData, APP_FOLDER);
            return Paths.get(System.getProperty("user.home"), "AppData", "Roaming", APP_FOLDER);
        }
        return Paths.get(System.getProperty("user.home"), ".live-a-life-yaleville");
    }

    private static boolean isWindows() {
        return System.getProperty("os.name", "").toLowerCase().contains("win");
    }

    // Hanya untuk pengujian
    public static void setDataDirForTests(Path dir) { dirOverride = dir; }

    public static Path saveFile() { return dataDir().resolve(FILE_NAME); }

    // Lokasi simpanan sebelum ganti nama
    static List<Path> legacyFiles() {
        String home = System.getProperty("user.home");
        String appData = System.getenv("APPDATA");
        Path roaming = appData != null && !appData.isBlank() ? Paths.get(appData) : Paths.get(home, "AppData", "Roaming");
        return List.of(roaming.resolve("LifeQuestGreenvale").resolve("save-vn.properties"),
                Paths.get(home, ".lifequest-greenvale", "save-vn.properties"));
    }

    // Mengimpor simpanan Greenvale lama bila belum ada simpanan Yaleville
    public static boolean migrateLegacy() {
        if (dirOverride != null || System.getProperty("yaleville.dataDir") != null) return false;
        try {
            Path target = saveFile();
            if (Files.exists(target)) return false;
            for (Path legacy : legacyFiles()) {
                if (Files.exists(legacy)) {
                    Files.createDirectories(target.getParent());
                    Files.copy(legacy, target);
                    return true;
                }
            }
        } catch (IOException | RuntimeException ignored) {
            // migrasi bersifat opsional
        }
        return false;
    }

    public static boolean exists() { 
        return Files.exists(saveFile()); 
    }

    public static void delete() {
        try {
            Path f = saveFile();
            if (Files.exists(f)) 
                Files.copy(f, f.resolveSibling(FILE_NAME + ".bak"), StandardCopyOption.REPLACE_EXISTING);
            Files.deleteIfExists(f);
        } catch (IOException ignored) {
            // abaikan
        }
    }

    public static boolean save(Game g, SaveCodec.Session s) {
        return save(g, s, saveFile());
    }

    public static boolean save(Game g, SaveCodec.Session s, Path file) {
        try {
            writeAtomic(SaveCodec.encode(g, s), file, "Live a Life: Yaleville Stories - save");
            return true;
        } catch (IOException | RuntimeException e) {
            System.err.println("[save] gagal menyimpan: " + e);
            return false;
        }
    }

    static void writeAtomic(Properties p, Path file, String comment) throws IOException {
        Files.createDirectories(file.getParent());
        Path tmp = file.resolveSibling(file.getFileName() + ".tmp");
        try (OutputStream o = Files.newOutputStream(tmp)) {
            p.store(o, comment);
        }
        if (Files.exists(file)) {
            Files.copy(file, file.resolveSibling(file.getFileName() + ".bak"), StandardCopyOption.REPLACE_EXISTING);
        }
        try {
            Files.move(tmp, file, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
        } catch (AtomicMoveNotSupportedException e) {
            Files.move(tmp, file, StandardCopyOption.REPLACE_EXISTING);
        }
    }

    public static SaveCodec.Saved load() {
        SaveCodec.Saved s = load(saveFile());
        if (s == null) {
            Path bak = saveFile().resolveSibling(FILE_NAME + ".bak");
            if (Files.exists(saveFile()) && Files.exists(bak)) 
                s = load(bak); // file utama rusak: pakai cadangan
        }
        return s;
    }

    public static SaveCodec.Saved load(Path file) {
        return SaveCodec.decode(read(file));
    }

    // Ringkasan simpanan untuk tombol "Lanjutkan"
    public static Summary summary() {
        Properties p = read(saveFile());
        if (p == null || p.getProperty("level") == null) return null;
        return new Summary(SaveCodec.i(p, "day", 1), SaveCodec.i(p, "level", 1), SaveCodec.i(p, "coins", 0),
                Game.PHASES[Math.max(0, Math.min(3, SaveCodec.i(p, "slot", 0)))], p.getProperty("avatar", "nara"));
    }

    static Properties read(Path file) {
        if (!Files.exists(file)) return null;
        try (InputStream in = Files.newInputStream(file)) {
            Properties p = new Properties();
            p.load(in);
            return p;
        } catch (IOException | RuntimeException e) {
            return null;
        }
    }
}
