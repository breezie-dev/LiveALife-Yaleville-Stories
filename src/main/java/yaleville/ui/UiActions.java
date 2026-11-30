package yaleville.ui;

import yaleville.assets.Look;
import yaleville.model.Catalog;
import yaleville.model.Game;
import yaleville.model.Item;
import yaleville.quest.Quest;

// Aksi yang bisa dipicu dari panel UI; diimplementasikan oleh pengendali permainan
public interface UiActions {
    Game game();
    Look playerLook();
    String currentLocation();
    void useItem(Item it);
    void claimQuest(Quest q);
    void equip(Catalog.Category c, String id);
    void setTitle(String id);
    void setFrame(String id);
    void setEffect(String id);
    void buyItem(Item it);
    void buyUnlock(Catalog.Def d);
    void toggleHomeDecoration(String id);
    void moveHomeDecoration(String id, int direction);
    void travel(String loc);
    void closePanels();
    // Penanda quest untuk lokasi di peta: "!", "?", "✓" atau ""
    String mapMark(String loc);
    // Menampilkan notifikasi singkat (toast) ke pemain
    void toast(String message);
}