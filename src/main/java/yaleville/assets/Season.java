package yaleville.assets;

// Palet musiman untuk rumput, daun, dan tanah
public final class Season {
    private Season() {}

    public static final int SPRING = 0, SUMMER = 1, AUTUMN = 2, WINTER = 3;

    // [gelap, sedang-gelap, dasar, terang, sangat terang]
    public static int[] grass(int s) {
        switch (s) {
            case SPRING: return new int[]{Px.rgb("#2f6a3a"), Px.rgb("#438a44"), Px.rgb("#5ea84e"), Px.rgb("#86c766"), Px.rgb("#b6e08a")};
            case AUTUMN: return new int[]{Px.rgb("#5a5a2a"), Px.rgb("#7a7a34"), Px.rgb("#99913f"), Px.rgb("#b9a857"), Px.rgb("#d8c27a")};
            case WINTER: return new int[]{Px.rgb("#8a9cb4"), Px.rgb("#aebdd0"), Px.rgb("#d7e2ec"), Px.rgb("#eef4f8"), Px.rgb("#ffffff")};
            default: return new int[]{Px.rgb("#2d6234"), Px.rgb("#3f7f3c"), Px.rgb("#579c47"), Px.rgb("#7cbb59"), Px.rgb("#a7d977")};
        }
    }

    // Warna daun pohon: [gelap, dasar, terang, sorot]
    public static int[] leaves(int s) {
        switch (s) {
            case SPRING: return new int[]{Px.rgb("#2f6a3a"), Px.rgb("#4f9a4a"), Px.rgb("#7cc062"), Px.rgb("#f4b6c6")};
            case AUTUMN: return new int[]{Px.rgb("#8a3a22"), Px.rgb("#c4612e"), Px.rgb("#e89a3e"), Px.rgb("#f6cf62")};
            case WINTER: return new int[]{Px.rgb("#4a5a66"), Px.rgb("#6a7c86"), Px.rgb("#dfe8ef"), Px.rgb("#ffffff")};
            default: return new int[]{Px.rgb("#245a32"), Px.rgb("#3c7f3a"), Px.rgb("#5fa64a"), Px.rgb("#9ad46a")};
        }
    }

    public static int flowerA(int s) {
        switch (s) {
            case SPRING: return Pal.PINK;
            case AUTUMN: return Px.rgb("#e8833a");
            case WINTER: return Px.rgb("#cfe0ff");
            default: return Pal.GOLD3;
        }
    }
}
