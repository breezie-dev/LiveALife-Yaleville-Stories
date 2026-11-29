package yaleville.save;

import java.io.IOException;
import java.util.Properties;

// Pengaturan pemain (suara, musik) yang disimpan terpisah dari progress
public final class Settings {
    private Settings() {}

    private static final String FILE = "settings.properties";

    public static boolean loadMuted() {
        Properties p = SaveManager.read(SaveManager.dataDir().resolve(FILE));
        return p != null && Boolean.parseBoolean(p.getProperty("muted", "false"));
    }

    public static void saveMuted(boolean muted) {
        try {
            Properties p = new Properties();
            p.setProperty("muted", String.valueOf(muted));
            SaveManager.writeAtomic(p, SaveManager.dataDir().resolve(FILE), "Live a Life: Yaleville Stories - settings");
        } catch (IOException | RuntimeException ignored) {
            // pengaturan tidak kritis
        }
    }
}
