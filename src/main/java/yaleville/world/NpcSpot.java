package yaleville.world;

// Posisi awal warga di peta beserta radius jalan-jalan dan aktivitas khasnya
public record NpcSpot(String id, double x, double y, int facing, double wander, String activity) {}
