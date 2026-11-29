package yaleville.quest;

/*
 * Kejadian di dunia game yang bisa memajukan quest.
 *
 * <ul>
 *   <li>ACTIVITY: aktivitas di lokasi (GYM, STUDY, WALK)</li>
 *   <li>EARLY: aktivitas yang diselesaikan pada pagi hari</li>
 *   <li>CONSUMED: makan/minum (key = jenis barang)</li>
 *   <li>QUEST_DONE: quest selesai dilaporkan (key = id quest)</li>
 *   <li>TALK: interaksi pertama hari ini dengan seorang warga (key = id warga)</li>
 *   <li>MEET: setiap percakapan dengan warga, tidak dibatasi sekali per hari (key = id warga)</li>
 *   <li>HELP: membantu warga (key = id warga)</li>
 *   <li>VISIT: mengunjungi lokasi (key = id lokasi)</li>
 *   <li>READ: membaca pengetahuan di perpustakaan</li>
 *   <li>CHECK: pemeriksaan kondisi (level, streak) tanpa aksi khusus</li>
 * </ul>
 */
public record GameEvent(Type type, String key) {
    public enum Type { ACTIVITY, EARLY, CONSUMED, QUEST_DONE, TALK, MEET, HELP, VISIT, READ, CHECK }

    public static GameEvent check() { 
        return new GameEvent(Type.CHECK, ""); 
    }
}
