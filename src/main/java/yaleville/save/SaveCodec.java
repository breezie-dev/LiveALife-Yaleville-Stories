package yaleville.save;

import java.util.Locale;
import java.util.Map;
import java.util.Properties;

import yaleville.model.Achievement;
import yaleville.model.Catalog;
import yaleville.model.Collection;
import yaleville.model.Game;
import yaleville.model.GameClock;
import yaleville.model.GameConstants;
import yaleville.model.Inventory;
import yaleville.model.Item;
import yaleville.model.Player;
import yaleville.quest.Quest;

/*
 * Mengubah status permainan menjadi {@link Properties} dan sebaliknya.
 * Format v3 tetap bisa membaca simpanan v1 dan v2
 */
public final class SaveCodec {
    private SaveCodec() {}

    public static final int VERSION = 3;

    // Status sesi di luar model: lokasi & posisi pemain, apakah prolog sudah dilihat
    public record Session(String location, int x, int y, boolean introSeen) {
        public static Session start() { 
            return new Session("square", -1, -1, false); 
        }
    }

    public record Saved(Game game, Session session) {}

    public static Properties encode(Game g, Session s) {
        Properties p = new Properties();
        Player pl = g.getPlayer();
        p.setProperty("v", String.valueOf(VERSION));
        p.setProperty("day", String.valueOf(g.getClock().getDay()));
        p.setProperty("timeMin", String.valueOf(g.getClock().getMinutesOfDay()));
        p.setProperty("timeSub", String.format(Locale.ROOT, "%.3f", g.getClock().getAccumulatorSeconds()));
        p.setProperty("awakeMin", String.valueOf(g.getClock().getAwakeMinutes()));
        p.setProperty("visited", String.join("|", g.visitedLocations()));

        p.setProperty("streak", String.valueOf(g.getStreak()));
        p.setProperty("lastActive", String.valueOf(g.getLastActiveDay()));
        p.setProperty("completed", String.valueOf(g.getCompletedCount()));
        p.setProperty("level", String.valueOf(pl.getLevel()));
        p.setProperty("xp", String.valueOf(pl.getXp()));
        p.setProperty("energy", String.valueOf(pl.getEnergy()));
        p.setProperty("coins", String.valueOf(pl.getCoins()));
        p.setProperty("stamina", String.valueOf(pl.getStaminaBonus()));
        p.setProperty("knowledge", String.valueOf(pl.getKnowledge()));
        p.setProperty("luck", String.valueOf(pl.getLuckyCharges()));
        p.setProperty("passDay", String.valueOf(pl.getPassDay()));
        p.setProperty("avatar", pl.getAvatar());
        p.setProperty("slot", String.valueOf(g.getSlot()));
        p.setProperty("intro", String.valueOf(s.introSeen()));
        p.setProperty("ending", String.valueOf(g.flag("ending:lurah")));
        p.setProperty("loc", s.location());
        p.setProperty("pos", s.x() + "," + s.y());
        for (Quest q : g.getQuests()) {
            String v = q.getState().name() + "," + q.getProgress() + "," + q.getDoneDay();
            String extra = q.extraData();
            if (!extra.isEmpty()) 
                v += "," + extra;
            p.setProperty("quest." + q.getId(), v);
        }
        p.setProperty("inv", joinInventory(pl.getInventory()));
        p.setProperty("ach", joinNames(g));
        Collection c = g.getCollection();
        p.setProperty("unlocked", String.join("|", c.unlocked()));
        p.setProperty("homeDecorHidden", String.join("|", c.hiddenHomeDecorations()));
        StringBuilder decorPositions = new StringBuilder();
        for (Map.Entry<String, Integer> entry : c.homeDecorationPositions().entrySet()) {
            if (decorPositions.length() > 0) decorPositions.append('|');
            decorPositions.append(entry.getKey()).append(':').append(entry.getValue());
        }
        p.setProperty("homeDecorPositions", decorPositions.toString());
        StringBuilder eq = new StringBuilder();
        for (Map.Entry<Catalog.Category, String> e : c.equippedAll().entrySet()) {
            if (eq.length() > 0) eq.append('|');
            eq.append(e.getKey().name()).append(':').append(e.getValue());
        }
        p.setProperty("equipped", eq.toString());
        p.setProperty("title", c.title());
        p.setProperty("frame", c.frame());
        p.setProperty("effect", c.effect());
        p.setProperty("friends", joinMap(g.friendship()));
        p.setProperty("stats", joinMap(g.stats()));
        p.setProperty("flags", String.join("|", g.flags()));
        p.setProperty("today", String.join("|", g.todaySet()));
        return p;
    }

    private static String joinInventory(Inventory inv) {
        StringBuilder sb = new StringBuilder();
        for (Inventory.ItemStack s : inv.getStacks()) {
            if (sb.length() > 0) sb.append(';');
            sb.append(s.getItem().getId()).append(':').append(s.getCount());
        }
        return sb.toString();
    }

    private static String joinNames(Game g) {
        StringBuilder ach = new StringBuilder();
        for (Achievement a : g.getAchievements()) {
            if (a.isUnlocked()) {
                if (ach.length() > 0) ach.append('|');
                ach.append(a.getName());
            }
        }
        return ach.toString();
    }

    private static String joinMap(Map<String, Integer> m) {
        StringBuilder sb = new StringBuilder();
        for (Map.Entry<String, Integer> e : m.entrySet()) {
            if (e.getValue() == 0) continue;
            if (sb.length() > 0) sb.append(';');
            sb.append(e.getKey()).append(':').append(e.getValue());
        }
        return sb.toString();
    }

    public static Saved decode(Properties p) {
        if (p == null || p.getProperty("level") == null) return null;
        try {
            Game g = new Game();
            int version = i(p, "v", 2);
            int day = i(p, "day", 1);
            g.restore(day, i(p, "streak", 0), i(p, "lastActive", 0), i(p, "completed", 0));

            Player pl = g.getPlayer();
            pl.restoreExtras(i(p, "stamina", 0), i(p, "knowledge", 0), i(p, "luck", 0), i(p, "passDay", -1),
                    p.getProperty("avatar", "nara"));

            int timeMin = (version >= 3 && p.getProperty("timeMin") != null)
                    ? i(p, "timeMin", GameConstants.START_TIME_MINUTES)
                    : GameClock.slotToMinutes(i(p, "slot", 0));
            double timeSub = d(p, "timeSub", 0.0);
            int awakeMin = i(p, "awakeMin", 0);
            g.getClock().restore(day, timeMin, timeSub, awakeMin);
            for (String locId : split(p.getProperty("visited", "square|home"), "\\|")) {
                g.markVisited(locId);
            }

            // koleksi dulu, agar kapasitas tas sudah benar sebelum isi tas dimuat
            for (String id : split(p.getProperty("unlocked", ""), "\\|")) g.unlock(id);
            Collection c = g.getCollection();
            c.restoreHiddenHomeDecorations(split(p.getProperty("homeDecorHidden", ""), "\\|"));
            c.restoreHomeDecorationPositions(split(p.getProperty("homeDecorPositions", ""), "\\|"));
            for (String kv : split(p.getProperty("equipped", ""), "\\|")) {
                String[] a = kv.split(":");
                if (a.length != 2) continue;
                try {
                    c.equip(Catalog.Category.valueOf(a[0]), a[1]);
                } catch (IllegalArgumentException ignored) {
                    // slot tidak dikenal
                }
            }
            c.setTitle(p.getProperty("title", ""));
            c.setFrame(p.getProperty("frame", "fr_kayu"));
            c.setEffect(p.getProperty("effect", "fx_none"));

            pl.restore(i(p, "level", 1), i(p, "xp", 0), i(p, "energy", 100), i(p, "coins", 30));
            for (Quest q : g.getQuests()) {
                String v = p.getProperty("quest." + q.getId());
                if (v == null) continue;
                String[] a = v.split(",", 4);
                try {
                    q.restore(Quest.State.valueOf(a[0]), Integer.parseInt(a[1]), Integer.parseInt(a[2]));
                    if (a.length > 3) q.restoreExtra(a[3]);
                } catch (RuntimeException ignored) {
                    // data quest rusak: biarkan default
                }
            }
            for (String part : split(p.getProperty("inv", ""), ";")) {
                String[] kv = part.split(":");
                if (kv.length != 2) continue;
                Item it = Item.find(kv[0]);
                if (it == null) continue;
                try {
                    pl.getInventory().add(it, Integer.parseInt(kv[1]));
                } catch (RuntimeException ignored) {
                    // jumlah tidak valid
                }
            }
            String ach = p.getProperty("ach", "");
            for (Achievement a : g.getAchievements()) {
                for (String n : ach.split("\\|")) if (n.equals(a.getName())) a.unlock();
            }
            readMap(p.getProperty("friends", ""), g.friendship());
            readMap(p.getProperty("stats", ""), g.stats());
            for (String f : split(p.getProperty("flags", ""), "\\|")) g.setFlag(f);
            if (Boolean.parseBoolean(p.getProperty("ending", "false"))) g.setFlag("ending:lurah");
            for (String f : split(p.getProperty("today", ""), "\\|")) g.todaySet().add(f);
            // simpanan 3.0.2 bisa tersangkut 1/2 di quest Balai Desa; hitung ulang penampil yang sudah dikenal
            g.syncHallQuest();
            g.grantRetroactiveWardrobe();

            String loc = p.getProperty("loc", "square");
            int x = -1, y = -1;
            String[] pos = p.getProperty("pos", "-1,-1").split(",");
            if (pos.length == 2) {
                try {
                    x = Integer.parseInt(pos[0].trim());
                    y = Integer.parseInt(pos[1].trim());
                } catch (NumberFormatException ignored) {
                    // posisi default
                }
            }
            return new Saved(g, new Session(loc, x, y, Boolean.parseBoolean(p.getProperty("intro", "false"))));
        } catch (RuntimeException e) {
            return null;
        }
    }

    private static void readMap(String s, Map<String, Integer> into) {
        for (String part : split(s, ";")) {
            String[] kv = part.split(":");
            if (kv.length != 2) continue;
            try {
                into.put(kv[0], Integer.parseInt(kv[1].trim()));
            } catch (NumberFormatException ignored) {
                // abaikan
            }
        }
    }

    private static String[] split(String s, String regex) {
        if (s == null || s.isBlank()) return new String[0];
        return s.split(regex);
    }

    static int i(Properties p, String k, int def) {
        try {
            return Integer.parseInt(p.getProperty(k, String.valueOf(def)).trim());
        } catch (NumberFormatException e) {
            return def;
        }
    }

    static double d(Properties p, String k, double def) {
        try {
            return Double.parseDouble(p.getProperty(k, String.valueOf(def)).trim());
        } catch (NumberFormatException e) {
            return def;
        }
    }
}