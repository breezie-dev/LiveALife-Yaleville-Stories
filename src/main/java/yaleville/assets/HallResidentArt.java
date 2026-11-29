package yaleville.assets;

import java.util.List;
import java.util.Set;

/*
 * Aset karakter orisinal untuk warga baru Balai Desa.
 * Sprite final dibentuk oleh CharacterArt dari Look ini pada saat game berjalan
 */
public final class HallResidentArt {
    private HallResidentArt() {}

    private static int c(String hex) { return Px.rgb(hex); }

    public static List<Look> residents() {
        return List.of(
                // Naya: koordinator acara, rambut ikal pendek dan kemeja teal dengan detail panitia.
                new Look("naya", "CURLY", c("#49312c"), c("#e2b18d"), c("#49312c"),
                        c("#438d87"), c("#e7c36a"), c("#344353"), c("#61432e"),
                        "PANTS", "FESTIVAL", Set.of("hairclip"), null, null, 0),
                // Seno: operator suara, gaya rambut acak dan rompi kerja warna tanah.
                new Look("seno", "MESSY", c("#342925"), c("#c98b66"), c("#3d2924"),
                        c("#c86f43"), c("#f1d8a7"), c("#495344"), c("#4a3329"),
                        "PANTS", "VEST", Set.of(), null, null, 0),
                // Maya: penari pembuka, rambut kepang dan blus mauve sederhana.
                new Look("maya", "BRAID", c("#583329"), c("#f0c7a6"), c("#51352d"),
                        c("#a96583"), c("#f2d4df"), c("#514766"), c("#684331"),
                        "SKIRT", "BLOUSE", Set.of("flower"), null, null, 0)
        );
    }
}
