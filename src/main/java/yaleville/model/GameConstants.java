package yaleville.model;

// Konstanta global permainan untuk menghindari magic numbers
public final class GameConstants {
    private GameConstants() {}

    // Waktu: 5 menit real-time (300 detik) = 60 menit game => 5 detik real-time = 1 menit game
    public static final double REAL_SECONDS_PER_GAME_MINUTE = 5.0;
    public static final int MINUTES_PER_HOUR = 60;
    public static final int MINUTES_PER_DAY = 24 * MINUTES_PER_HOUR; // 1440
    public static final int MINUTES_PER_HALF_HOUR = MINUTES_PER_HOUR / 2;
    public static final int START_TIME_MINUTES = 7 * MINUTES_PER_HOUR; // 07:00
    public static final int FAINT_WAKE_TIME_MINUTES = 12 * MINUTES_PER_HOUR; // 12:00
    public static final int QUEST_TIME_BONUS_MINUTES = 60; // +1 jam saat quest selesai

    // Batas achievement negatif
    public static final int KALONG_AWAKE_MINUTES = MINUTES_PER_DAY; // 24 jam penuh tanpa tidur
    public static final int EXTREME_AWAKE_MINUTES = MINUTES_PER_DAY * 2; // 48 jam tanpa tidur
    public static final int FAINT_RECOVERY_PERCENT = 100; // 100% energi pulih saat bangun pukul 12:00
}