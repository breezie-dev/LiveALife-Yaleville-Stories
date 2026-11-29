package yaleville.world;

/*
 * Sumber cahaya: lampu, jendela menyala, api. {@code night} = hanya menyala sore/malam.
 * {@code day} = berkas cahaya jendela siang hari.
 */
public record Light(double x, double y, double radius, int color, boolean night, boolean flicker, boolean day) {
    public static Light lamp(double x, double y, double r) { return new Light(x, y, r, 0xFFFFC870, true, false, false); }
    public static Light fire(double x, double y, double r) { return new Light(x, y, r, 0xFFFF9A40, false, true, false); }
    public static Light window(double x, double y, double r) { return new Light(x, y, r, 0xFFFFD890, true, false, false); }
    public static Light sun(double x, double y, double r) { return new Light(x, y, r, 0xFFFFF4C0, false, false, true); }
    public static Light always(double x, double y, double r, int c) { return new Light(x, y, r, c, false, false, false); }
}
