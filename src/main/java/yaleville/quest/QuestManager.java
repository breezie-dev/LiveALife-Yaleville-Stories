package yaleville.quest;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import yaleville.model.Game;
import yaleville.story.Cast;

// Mengelola daftar quest: pencarian, penyebaran kejadian, reset harian/mingguan, dan papan quest
public final class QuestManager {
    private final List<Quest> quests = new ArrayList<>(QuestCatalog.create());

    public List<Quest> all() { 
        return Collections.unmodifiableList(quests); 
    }

    public Quest get(String id) {
        for (Quest q : quests) if (q.getId().equals(id)) return q;
        throw new IllegalArgumentException("Quest tidak ada: " + id);
    }

    public Quest find(String id) {
        for (Quest q : quests) 
            if (q.getId().equals(id)) 
                return q;
        return null;
    }

    // Quest yang diberikan oleh warga tertentu
    public Quest ofNpc(String npc) {
        for (Quest q : quests) 
            if (q.getGiverId().equals(npc)) 
                return q;
        return null;
    }

    // Id quest milik warga tertentu
    public String ofNpcId(String npc) {
        Quest q = ofNpc(npc);
        return q == null ? null : q.getId();
    }

    public List<Quest> board() {
        List<Quest> out = new ArrayList<>();
        for (Quest q : quests) 
            if (q.isFromBoard()) 
                out.add(q);
        return out;
    }

    public List<Quest> active() {
        List<Quest> out = new ArrayList<>();
        for (Quest q : quests) 
            if (q.getState() == Quest.State.ACTIVE || q.getState() == Quest.State.READY) 
                out.add(q);
        return out;
    }

    public boolean hasActiveActivity(String key) {
        for (Quest q : quests) {
            if (q instanceof ActivityQuest a && q.getState() == Quest.State.ACTIVE && a.getActivityKey().equals(key)) 
                return true;
        }
        return false;
    }

    // Menyebarkan kejadian ke semua quest aktif; mengembalikan pesan untuk quest yang menjadi siap
    public List<String> fire(GameEvent e, Game game) {
        List<String> msgs = new ArrayList<>();
        for (Quest q : quests) {
            if (q.feed(e, game)) {
                msgs.add(q.isFromBoard()
                        ? "Quest \"" + q.getTitle() + "\" selesai! Klaim hadiahnya di Papan Quest atau Jurnal."
                        : "Quest \"" + q.getTitle() + "\" selesai dikerjakan! Lapor ke " + Cast.shortName(q.getGiverId()) + ".");
            }
        }
        return msgs;
    }

    // Hari baru: quest selesai yang jadwalnya tiba tersedia lagi. Mengembalikan jumlah quest yang direset
    public int newDay(int day) {
        int reset = 0;
        for (Quest q : quests) {
            if (q.shouldReset(day)) {
                q.reset();
                reset++;
            } else {
                q.onNewDay();
            }
        }
        return reset;
    }
}
