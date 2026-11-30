package yaleville.save;

import java.nio.file.Files;
import java.nio.file.Path;

import org.junit.jupiter.api.AfterEach;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import yaleville.model.Catalog;
import yaleville.model.Game;
import yaleville.model.Item;
import yaleville.quest.CounterQuest;
import yaleville.quest.Quest;

class SaveTest {
    @TempDir
    Path dir;

    @AfterEach
    void reset() { SaveManager.setDataDirForTests(null); }

    @Test
    void roundTripKeepsEverything() {
        SaveManager.setDataDirForTests(dir);
        Game g = new Game();
        g.getPlayer().setAvatar("arka");
        g.quest("sarapan").accept();
        g.buy(Item.APEL);
        g.useItem(Item.APEL);
        g.turnIn(g.quest("sarapan"));
        g.quest("gym").accept();
        g.doActivity("GYM", 25, 5, "x");
        g.quest("explorer").accept();
        g.visit("square");
        g.visit("gym");
        g.getPlayer().addCoins(100);
        g.buyUnlock(Catalog.get("hat_baret"));
        g.getCollection().equip(Catalog.Category.HAT, "hat_baret");
        g.buyUnlock(Catalog.get("f_karpet"));
        g.getCollection().toggleHomeDecoration("f_karpet");
        assertTrue(g.getCollection().moveHomeDecorationPosition("f_karpet", 1));
        g.getCollection().setTitle("t_pendatang");
        g.talk("bayu");
        g.advanceTime();
        g.setFlag("heart:rahma:1");
        g.getPlayer().getInventory().add(Item.LUCKY_CHARM, 2);

        assertTrue(SaveManager.save(g, new SaveCodec.Session("gym", 120, 96, true)));
        SaveCodec.Saved s = SaveManager.load();
        assertNotNull(s);
        Game h = s.game();
        assertEquals("gym", s.session().location());
        assertEquals(120, s.session().x());
        assertTrue(s.session().introSeen());
        assertEquals(g.getPlayer().getCoins(), h.getPlayer().getCoins());
        assertEquals(g.getPlayer().getEnergy(), h.getPlayer().getEnergy());
        assertEquals(0, h.getSlot(), "tiga aksi + advanceTime masing-masing hanya menambah satu jam; masih fase pagi");
        assertEquals("arka", h.getPlayer().getAvatar());
        assertEquals(Quest.State.DONE, h.quest("sarapan").getState());
        assertEquals(1, h.quest("gym").getProgress());
        assertTrue(((CounterQuest) h.quest("explorer")).hasSeen("gym"));
        assertEquals(2, h.quest("explorer").getProgress());
        assertEquals("hat_baret", h.getCollection().equipped(Catalog.Category.HAT));
        assertTrue(h.getCollection().has("f_karpet"));
        assertFalse(h.getCollection().isHomeDecorationVisible("f_karpet"), "status simpan dekorasi harus bertahan setelah load");
        assertEquals(1, h.getCollection().homeDecorationPosition("f_karpet"), "posisi dekorasi harus bertahan setelah load");
        assertEquals("t_pendatang", h.getCollection().title());
        assertEquals(2, h.getPlayer().getInventory().count(Item.LUCKY_CHARM));
        assertEquals(g.friendship().get("bayu"), h.friendship().get("bayu"));
        assertTrue(h.flag("heart:rahma:1"));
        assertTrue(h.todaySet().contains("talk:bayu"));
        assertEquals(1, h.stat("act.GYM"));
    }

    @Test
    void readsLegacyGreenvaleSave() throws Exception {
        Path f = dir.resolve("save-vn.properties");
        Files.writeString(f, String.join("\n",
                "v=1", "day=3", "streak=2", "lastActive=3", "completed=4", "level=2", "xp=40",
                "energy=55", "coins=77", "slot=2", "intro=true", "ending=false",
                "quest.gym=DONE,2,3", "quest.jalan=ACTIVE,1,-1",
                "inv=Roti:2;Air Mineral:1", "ach=Langkah Pertama", "claimed="));
        SaveCodec.Saved s = SaveManager.load(f);
        assertNotNull(s);
        Game g = s.game();
        assertEquals(3, g.getDay());
        assertEquals(77, g.getPlayer().getCoins());
        assertEquals(2, g.getSlot());
        assertEquals(2, g.getPlayer().getInventory().count(Item.ROTI));
        assertEquals(1, g.getPlayer().getInventory().count(Item.AIR));
        assertEquals(1, g.quest("jalan").getProgress());
        assertTrue(g.getAchievements().get(0).isUnlocked());
        assertEquals("square", s.session().location());
    }

    @Test
    void corruptMainFileFallsBackToBackup() throws Exception {
        SaveManager.setDataDirForTests(dir);
        Game g = new Game();
        g.getPlayer().addCoins(5);
        SaveManager.save(g, SaveCodec.Session.start());
        SaveManager.save(g, SaveCodec.Session.start());
        Files.writeString(SaveManager.saveFile(), "rusak");
        SaveCodec.Saved s = SaveManager.load();
        assertNotNull(s);
        assertEquals(35, s.game().getPlayer().getCoins());
    }

    @Test
    void summaryAndDelete() {
        SaveManager.setDataDirForTests(dir);
        assertNull(SaveManager.summary());
        SaveManager.save(new Game(), SaveCodec.Session.start());
        assertEquals(1, SaveManager.summary().day());
        SaveManager.delete();
        assertFalse(SaveManager.exists());
    }
}
