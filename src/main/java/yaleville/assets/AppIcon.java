package yaleville.assets;

// Ikon aplikasi pixel art: rumah mungil Yaleville dengan pohon dan matahari
public final class AppIcon {
    private AppIcon() {}

    // Ikon dasar 32x32
    public static Px base() {
        Px p = new Px(32, 32);
        // latar membulat
        p.rect(2, 0, 28, 32, 0xFF8FD0F0);
        p.rect(0, 2, 32, 28, 0xFF8FD0F0);
        p.rect(1, 1, 30, 30, 0xFF8FD0F0);
        p.rect(1, 1, 30, 14, 0xFFA8DCF4);
        p.ellipse(25, 7, 3.5, 3.5, 0xFFFFE070);
        // bukit
        p.ellipse(16, 34, 22, 12, 0xFF6FB84A);
        p.ellipse(8, 30, 12, 6, 0xFF5FA83F);
        // pohon
        p.rect(5, 16, 2, 8, Pal.WOOD2);
        p.ellipse(6, 13, 4.5, 4.5, 0xFF4F9A3A);
        p.ellipse(5, 12, 2.5, 2.5, 0xFF6FB84A);
        // rumah
        p.rect(12, 15, 14, 10, 0xFFF2D7B6);
        for (int i = 0; i < 7; i++) p.hline(19 - i - 1, 19 + i, 9 + i, 0xFFC0463F);
        p.hline(10, 27, 15, 0xFF8A2E2A);
        p.rect(17, 19, 4, 6, Pal.WOOD2);
        p.rect(13, 17, 3, 3, 0xFF8FD0F0);
        p.rect(22, 17, 3, 3, 0xFF8FD0F0);
        p.rect(22, 9, 2, 4, Pal.STN2);
        // bunga
        p.set(9, 27, 0xFFF08AA8);
        p.set(24, 28, 0xFFFFE070);
        p.set(27, 26, 0xFFF08AA8);
        p.selout(0.45);
        return p;
    }

    public static Px image(int size) {
        Px b = base();
        if (size <= 32) return b;
        int k = Math.max(1, size / 32);
        return b.scale(k);
    }
}
