package yaleville.ui;

import java.util.List;
import java.util.Random;

// Kumpulan tips acak yang ditampilkan saat layar transisi/loading
public final class LoadingTips {
    private static final Random RNG = new Random();
    private static final List<String> TIPS = List.of(
            "Tips: Tahan SHIFT untuk berlari lebih cepat.",
            "Tips: Gunakan peta (M) untuk teleport ke lokasi yang sudah pernah dikunjungi.",
            "Tips: Tidur di rumah memulihkan energi penuh dan memulai pagi pukul 07:00.",
            "Tips: Menyelesaikan quest menambah +1 jam waktu permainan.",
            "Tips: Jangan terlalu lama begadang kalau tidak mau jadi Kalong!",
            "Tips: Jika energimu mencapai 0, kamu akan pingsan dan bangun pukul 12:00 siang."
    );

    private LoadingTips() {}

    public static String randomTip() {
        return TIPS.get(RNG.nextInt(TIPS.size()));
    }
}