package yaleville.world;

import yaleville.assets.Look;

// Warga: berjalan-jalan pelan di sekitar titik asal, berhenti dan menoleh saat diajak bicara. 
public final class Npc extends Actor {
    public final NpcSpot spot;
    public double idleTimer;
    public boolean talking;
    private int seed;

    public Npc(NpcSpot spot, Look look) {
        super(spot.id(), look, spot.x(), spot.y());
        this.spot = spot;
        this.dir = spot.facing();
        this.speed = 26;
        this.pose = spot.activity();
        this.seed = spot.id().hashCode();
        this.idleTimer = 1 + Math.abs(seed % 5);
        this.animT = Math.abs(seed % 100) / 37.0;
    }

    // Memilih tujuan jalan-jalan berikutnya (dipanggil pengendali dunia). 
    public double[] nextWanderTarget() {
        seed = seed * 1103515245 + 12345;
        double a = ((seed >>> 8) & 0xFFFF) / 65535.0 * Math.PI * 2;
        double r = spot.wander() * (0.4 + (((seed >>> 3) & 0xFF) / 255.0) * 0.6);
        return new double[]{spot.x() + Math.cos(a) * r, spot.y() + Math.sin(a) * r * 0.6};
    }
}
