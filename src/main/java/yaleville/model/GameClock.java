package yaleville.model;

/*
 * Mengelola waktu dinamis 24 jam (00:00 - 23:59), pergantian hari otomatis,
 * serta pelacakan durasi waktu sejak pemain terakhir memilih tidur (untuk achievement Kalong/Zombie).
 */
public class GameClock {
    private int day = 1;
    private int minutesOfDay = GameConstants.START_TIME_MINUTES; // 07:00
    private double accumulatorSeconds = 0.0;
    private int awakeMinutes = 0;

    private int cachedMinute = -1;
    private String cachedFormatted = "07:00";

    // Hasil perubahan waktu setiap tick/lompatan
    public record TickResult(int daysAdvanced, boolean reachedKalong, boolean reachedExtremeAwake) {}

    /*
     * Memajukan waktu berdasarkan delta waktu real-time (detik).
     * Dipanggil terus-menerus selama gameplay aktif (tidak di menu utama / pause).
     */
    public TickResult tick(double deltaSeconds) {
        if (deltaSeconds <= 0) return new TickResult(0, false, false);
        accumulatorSeconds += deltaSeconds;
        int gainedMinutes = (int) (accumulatorSeconds / GameConstants.REAL_SECONDS_PER_GAME_MINUTE);
        if (gainedMinutes <= 0) return new TickResult(0, false, false);

        accumulatorSeconds -= gainedMinutes * GameConstants.REAL_SECONDS_PER_GAME_MINUTE;
        return addMinutes(gainedMinutes);
    }

    // Menambah menit ke jam game (misal +60 menit saat quest selesai)
    public TickResult addMinutes(int minutes) {
        if (minutes <= 0) return new TickResult(0, false, false);
        int prevAwake = awakeMinutes;
        awakeMinutes += minutes;

        int total = minutesOfDay + minutes;
        int daysAdvanced = total / GameConstants.MINUTES_PER_DAY;
        minutesOfDay = total % GameConstants.MINUTES_PER_DAY;
        day += daysAdvanced;

        boolean kalong = prevAwake < GameConstants.KALONG_AWAKE_MINUTES
                && awakeMinutes >= GameConstants.KALONG_AWAKE_MINUTES;
        boolean extreme = prevAwake < GameConstants.EXTREME_AWAKE_MINUTES
                && awakeMinutes >= GameConstants.EXTREME_AWAKE_MINUTES;
        return new TickResult(daysAdvanced, kalong, extreme);
    }

    // Tidur normal: hari +1, jam menjadi 07:00, durasi terjaga reset
    public void sleepToMorning() {
        day++;
        minutesOfDay = GameConstants.START_TIME_MINUTES;
        accumulatorSeconds = 0.0;
        awakeMinutes = 0;
    }

    // Pingsan bukan tidur yang dipilih pemain. Waktu yang dilewati sampai siang esok
    // tetap dihitung sebagai waktu sejak terakhir kali memilih tidur di kasur.
    public TickResult faintToNoon() {
        int previousAwake = awakeMinutes;
        int elapsedUntilNoon = GameConstants.MINUTES_PER_DAY
                - minutesOfDay + GameConstants.FAINT_WAKE_TIME_MINUTES;
        awakeMinutes += elapsedUntilNoon;
        day++;
        minutesOfDay = GameConstants.FAINT_WAKE_TIME_MINUTES;
        accumulatorSeconds = 0.0;
        boolean kalong = previousAwake < GameConstants.KALONG_AWAKE_MINUTES
                && awakeMinutes >= GameConstants.KALONG_AWAKE_MINUTES;
        boolean extreme = previousAwake < GameConstants.EXTREME_AWAKE_MINUTES
                && awakeMinutes >= GameConstants.EXTREME_AWAKE_MINUTES;
        return new TickResult(1, kalong, extreme);
    }

    // Memulihkan state persis dari file simpanan tanpa reset ke 07:00
    public void restore(int day, int minutesOfDay, double accumulatorSeconds, int awakeMinutes) {
        this.day = Math.max(1, day);
        this.minutesOfDay = Math.floorMod(minutesOfDay, GameConstants.MINUTES_PER_DAY);
        this.accumulatorSeconds = Math.max(0.0, Math.min(GameConstants.REAL_SECONDS_PER_GAME_MINUTE - 0.001, accumulatorSeconds));
        this.awakeMinutes = Math.max(0, awakeMinutes);
        this.cachedMinute = -1;
    }

    public int getDay() { return day; }
    public int getMinutesOfDay() { return minutesOfDay; }
    public int getHour() { return minutesOfDay / 60; }
    public int getMinute() { return minutesOfDay % 60; }
    public double getAccumulatorSeconds() { return accumulatorSeconds; }
    public int getAwakeMinutes() { return awakeMinutes; }

    // Format 24 jam (contoh: 07:00, 14:35, 00:05) dengan caching agar bebas alokasi per frame
    public String formatted() {
        if (cachedMinute != minutesOfDay) {
            cachedMinute = minutesOfDay;
            cachedFormatted = String.format("%02d:%02d", getHour(), getMinute());
        }
        return cachedFormatted;
    }

    // Pemetaan jam 24h ke fase visual (0=Pagi, 1=Siang, 2=Sore, 3=Malam) untuk Lighting & HUD
    public int getPhaseSlot() {
        int h = getHour();
        if (h >= 5 && h < 11) return 0;   // Pagi
        if (h >= 11 && h < 15) return 1;  // Siang
        if (h >= 15 && h < 19) return 2;  // Sore
        return 3;                         // Malam (19:00 - 04:59)
    }

    // Mengonversi slot lama (save v2) ke menit untuk backward-compatibility
    public static int slotToMinutes(int legacySlot) {
        return switch (Math.max(0, Math.min(3, legacySlot))) {
            case 0 -> 7 * 60;
            case 1 -> 12 * 60;
            case 2 -> 16 * 60;
            default -> 20 * 60;
        };
    }
}