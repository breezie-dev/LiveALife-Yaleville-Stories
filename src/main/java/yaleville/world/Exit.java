package yaleville.world;

// Area perpindahan ke peta lain
public record Exit(int x, int y, int w, int h, String target, double spawnX, double spawnY, int facing, String label) {
    public boolean contains(double px, double py) { return px >= x && px < x + w && py >= y && py < y + h; }
}
