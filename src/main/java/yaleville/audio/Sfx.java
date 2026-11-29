package yaleville.audio;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;

import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;
import javax.sound.sampled.FloatControl;
import javax.sound.sampled.LineEvent;

/*
 * Efek suara dan musik latar yang disintesis lewat kode (tanpa file audio, tanpa internet).
 * Musik memiliki dua suasana: siang (ceria) dan malam (tenang); keduanya berganti otomatis.
 * Bila perangkat audio tidak tersedia, game tetap berjalan tanpa suara
 */
public final class Sfx {
    private Sfx() {}

    private static final float RATE = 22050f;
    private static final AudioFormat FORMAT = new AudioFormat(RATE, 16, 1, true, false);

    private record Note(double start, double dur, double freq, double vol, boolean pad) {
        Note(double start, double dur, double freq, double vol) { 
            this(start, dur, freq, vol, false); 
        }
    }

    private static volatile boolean muted = false;
    private static volatile boolean broken = false;
    private static Clip bgm;
    private static boolean nightMusic;
    private static boolean musicWanted;

    private static final byte[] CLICK, COIN, LEVELUP, CONFIRM, ERROR, ACHIEVE, OPEN, QUEST, TRAVEL, DOOR, STEP, PICKUP, BLIP;
    private static final CompletableFuture<byte[]> DAY_MUSIC, NIGHT_MUSIC;

    static {
        CLICK = synth(List.of(new Note(0, 0.05, 1320, 0.16), new Note(0.02, 0.06, 1760, 0.08)), 0.09, false);
        OPEN = synth(List.of(new Note(0, 0.08, 784, 0.18), new Note(0.06, 0.12, 1175, 0.16)), 0.22, false);
        CONFIRM = synth(List.of(new Note(0, 0.09, 659, 0.25), new Note(0.09, 0.16, 988, 0.25)), 0.3, false);
        COIN = synth(List.of(new Note(0, 0.07, 1319, 0.24), new Note(0.07, 0.25, 1760, 0.24)), 0.36, false);
        ERROR = synth(List.of(new Note(0, 0.12, 330, 0.25), new Note(0.12, 0.2, 262, 0.25)), 0.36, false);
        ACHIEVE = synth(List.of(new Note(0, 0.12, 784, 0.25), new Note(0.1, 0.12, 988, 0.25),
                new Note(0.2, 0.4, 1319, 0.25)), 0.7, true);
        QUEST = synth(List.of(new Note(0, 0.14, 523, 0.25), new Note(0.12, 0.14, 659, 0.25),
                new Note(0.24, 0.14, 784, 0.25), new Note(0.36, 0.5, 1047, 0.25),
                new Note(0.36, 0.6, 659, 0.12)), 1.1, true);
        LEVELUP = synth(List.of(
                new Note(0.00, 0.14, 523, 0.25), new Note(0.12, 0.14, 659, 0.25),
                new Note(0.24, 0.14, 784, 0.25), new Note(0.36, 0.14, 1047, 0.25),
                new Note(0.50, 0.7, 1319, 0.26), new Note(0.50, 0.7, 784, 0.14), new Note(0.50, 0.7, 523, 0.12)), 1.4, true);
        TRAVEL = synth(List.of(new Note(0, 0.18, 523, 0.14), new Note(0.12, 0.18, 659, 0.12),
                new Note(0.24, 0.3, 880, 0.1)), 0.6, true);
        DOOR = synth(List.of(new Note(0, 0.06, 220, 0.22), new Note(0.05, 0.1, 330, 0.18), new Note(0.12, 0.16, 440, 0.12)), 0.32, false);
        STEP = synth(List.of(new Note(0, 0.03, 180, 0.07)), 0.05, false);
        PICKUP = synth(List.of(new Note(0, 0.05, 988, 0.2), new Note(0.05, 0.05, 1319, 0.2), new Note(0.1, 0.12, 1976, 0.16)), 0.28, false);
        BLIP = synth(List.of(new Note(0, 0.025, 880, 0.08)), 0.04, false);
        DAY_MUSIC = CompletableFuture.supplyAsync(Sfx::buildDayMusic);
        NIGHT_MUSIC = CompletableFuture.supplyAsync(Sfx::buildNightMusic);
    }

    // Menyintesis nada menjadi PCM 16-bit mono; nada "pad" lembut, nada biasa seperti kotak musik
    private static byte[] synth(List<Note> notes, double totalSec, boolean echo) {
        int n = (int) (totalSec * RATE);
        double[] mix = new double[n];
        for (Note nt : notes) {
            int s0 = (int) (nt.start() * RATE);
            int len = (int) (nt.dur() * RATE);
            double w0 = 2 * Math.PI * nt.freq() / RATE;
            for (int i = 0; i < len && s0 + i < n; i++) {
                double env;
                double w;
                if (nt.pad()) {
                    double a = Math.min(1.0, i / (0.25 * RATE));
                    double r = Math.min(1.0, (len - i) / (0.35 * RATE));
                    env = a * r;
                    w = Math.sin(w0 * i) + 0.18 * Math.sin(w0 * 2 * i + 0.3) + 0.1 * Math.sin(w0 * 0.5 * i);
                } else {
                    double attack = Math.min(1.0, i / (0.006 * RATE));
                    env = attack * Math.exp(-3.2 * i / (double) len) * Math.min(1.0, (len - i) / (0.02 * RATE));
                    w = Math.sin(w0 * i) + 0.32 * Math.sin(w0 * 2 * i) * Math.exp(-6.0 * i / (double) len)
                            + 0.08 * Math.sin(w0 * 3 * i);
                }
                mix[s0 + i] += w * env * nt.vol();
            }
        }
        if (echo) {
            int d = (int) (0.23 * RATE);
            for (int i = d; i < n; i++) mix[i] += mix[i - d] * 0.28;
        }
        byte[] out = new byte[n * 2];
        for (int i = 0; i < n; i++) {
            double v = Math.tanh(mix[i] * 1.1) * 0.92;
            short sv = (short) (v * 30000);
            out[2 * i] = (byte) (sv & 0xFF);
            out[2 * i + 1] = (byte) ((sv >> 8) & 0xFF);
        }
        return out;
    }

    private static double midi(int m) { return 440.0 * Math.pow(2, (m - 69) / 12.0); }

    // Musik siang menggunakan progresi C - Am - F - G
    private static byte[] buildDayMusic() {
        int[][] chords = {{60, 64, 67}, {57, 60, 64}, {53, 57, 60}, {55, 59, 62},
                {60, 64, 67}, {57, 60, 64}, {53, 57, 60}, {55, 59, 62}};
        int[] melody = {
                76, -1, 79, 76, 74, -1, 72, -1,
                72, -1, 76, 74, 72, -1, 69, -1,
                69, -1, 72, 74, 76, -1, 74, 72,
                71, -1, 74, -1, 79, -1, -1, -1,
                76, -1, 79, 81, 79, -1, 76, -1,
                72, -1, 74, 76, 72, -1, 69, -1,
                69, 72, 74, -1, 77, -1, 76, 74,
                74, -1, 71, -1, 72, -1, -1, -1};
        double bar = 2.2, step = bar / 8;
        List<Note> notes = new ArrayList<>();
        for (int c = 0; c < chords.length; c++) {
            double t0 = c * bar;
            for (int k = 0; k < 3; k++) notes.add(new Note(t0, bar + 0.1, midi(chords[c][k]), 0.045, true));
            notes.add(new Note(t0, bar * 0.9, midi(chords[c][0] - 12), 0.07, true));
            for (int k = 0; k < 4; k++) {
                notes.add(new Note(t0 + k * step * 2 + step, 0.5, midi(chords[c][(k + 1) % 3] + 12), 0.05));
            }
            for (int k = 0; k < 8; k++) {
                int m = melody[c * 8 + k];
                if (m > 0) notes.add(new Note(t0 + k * step, 0.9, midi(m), 0.12));
            }
        }
        return synth(notes, chords.length * bar, true);
    }

    // Musik malam menggunakan akor maj7 yang lambat
    private static byte[] buildNightMusic() {
        int[][] chords = {{53, 57, 60, 64}, {52, 55, 59, 62}, {50, 53, 57, 60}, {48, 52, 55, 59}};
        int[] melody = {72, -1, -1, 69, -1, 67, -1, -1,
                71, -1, 67, -1, 64, -1, -1, -1,
                69, -1, -1, 65, -1, 64, 62, -1,
                64, -1, 67, -1, -1, -1, -1, -1};
        double bar = 3.0, step = bar / 8;
        List<Note> notes = new ArrayList<>();
        for (int round = 0; round < 2; round++) {
            for (int c = 0; c < chords.length; c++) {
                double t0 = (round * chords.length + c) * bar;
                for (int k = 0; k < 4; k++) notes.add(new Note(t0, bar + 0.2, midi(chords[c][k]), 0.04, true));
                notes.add(new Note(t0, bar, midi(chords[c][0] - 12), 0.06, true));
                for (int k = 0; k < 8; k++) {
                    int m = melody[c * 8 + k];
                    if (m > 0) notes.add(new Note(t0 + k * step, 1.4, midi(m + (round == 1 && k % 3 == 0 ? 12 : 0)), 0.09));
                }
            }
        }
        return synth(notes, 2 * chords.length * bar, true);
    }

    private static void play(byte[] data) {
        if (muted || broken) return;
        try {
            Clip clip = AudioSystem.getClip();
            clip.open(FORMAT, data, 0, data.length);
            clip.addLineListener(ev -> {
                if (ev.getType() == LineEvent.Type.STOP) clip.close();
            });
            clip.start();
        } catch (Exception | LinkageError e) {
            broken = true;
        }
    }

    public static void click() { play(CLICK); }
    public static void open() { play(OPEN); }
    public static void confirm() { play(CONFIRM); }
    public static void coin() { play(COIN); }
    public static void error() { play(ERROR); }
    public static void achieve() { play(ACHIEVE); }
    public static void questComplete() { play(QUEST); }
    public static void levelUp() { play(LEVELUP); }
    public static void travel() { play(TRAVEL); }
    public static void door() { play(DOOR); }
    public static void step() { play(STEP); }
    public static void pickup() { play(PICKUP); }
    // Bunyi ketik dialog
    public static void blip() { play(BLIP); }

    public static boolean isMuted() { return muted; }

    public static synchronized void setMuted(boolean m) {
        muted = m;
        if (m) stopClip();
        else if (musicWanted) startMusic();
    }

    // Memilih musik siang atau malam
    public static synchronized void setNight(boolean night) {
        if (night == nightMusic) return;
        nightMusic = night;
        if (bgm != null) {
            stopClip();
            startMusic();
        }
    }

    public static synchronized void startMusic() {
        musicWanted = true;
        if (muted || broken || bgm != null) return;
        CompletableFuture<byte[]> src = nightMusic ? NIGHT_MUSIC : DAY_MUSIC;
        src.thenAccept(data -> startClip(data, src));
    }

    private static synchronized void startClip(byte[] data, CompletableFuture<byte[]> src) {
        if (muted || broken || bgm != null || !musicWanted) return;
        if (src != (nightMusic ? NIGHT_MUSIC : DAY_MUSIC)) return;
        try {
            Clip clip = AudioSystem.getClip();
            clip.open(FORMAT, data, 0, data.length);
            try {
                FloatControl gain = (FloatControl) clip.getControl(FloatControl.Type.MASTER_GAIN);
                gain.setValue(Math.max(gain.getMinimum(), -7.0f));
            } catch (Exception ignored) {
                // kontrol volume tidak tersedia
            }
            clip.loop(Clip.LOOP_CONTINUOUSLY);
            bgm = clip;
        } catch (Exception | LinkageError e) {
            broken = true;
        }
    }

    private static void stopClip() {
        if (bgm != null) {
            try {
                bgm.stop();
                bgm.close();
            } catch (Exception ignored) {
                // abaikan
            }
            bgm = null;
        }
    }

    public static synchronized void stopMusic() {
        musicWanted = false;
        stopClip();
    }
}
