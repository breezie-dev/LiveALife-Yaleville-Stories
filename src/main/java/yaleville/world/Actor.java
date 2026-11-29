package yaleville.world;

import java.util.ArrayDeque;
import java.util.Deque;

import yaleville.assets.CharacterArt;
import yaleville.assets.Look;

// Karakter yang bisa berjalan: pemain atau warga. Posisi (x, y) = titik kaki
public class Actor {
    public final String id;
    public Look look;
    public double x, y;
    public int dir = CharacterArt.DOWN;
    public boolean moving;
    public double animT;
    public double speed = 62;
    public final Deque<double[]> path = new ArrayDeque<>();
    // Sisa waktu pose interaksi. 
    public double interactT;
    // Pose khusus aktivitas: RUN (treadmill), LIFT, SIT, SWEEP, PLAY. 
    public String pose;
    public double bounce;
    // Geser gambar vertikal (mis. berdiri di atas treadmill) tanpa mengubah urutan kedalaman. 
    public double drawDy;

    public Actor(String id, Look look, double x, double y) {
        this.id = id;
        this.look = look;
        this.x = x;
        this.y = y;
    }

    public int frame() {
        if (interactT > 0) return CharacterArt.INTERACT;
        if ("RUN".equals(pose)) return new int[]{CharacterArt.STEP_A, CharacterArt.STAND, CharacterArt.STEP_B, CharacterArt.STAND}[(int) (animT * 14) % 4];
        if ("LIFT".equals(pose)) return ((int) (animT * 3) % 2 == 0) ? CharacterArt.INTERACT : CharacterArt.STAND;
        if ("PUNCH".equals(pose)) return ((int) (animT * 5) % 2 == 0) ? CharacterArt.INTERACT : CharacterArt.STAND;
        if ("YOGA".equals(pose)) return ((int) (animT * 0.8) % 2 == 0) ? CharacterArt.INTERACT : CharacterArt.BREATH;
        if ("SIT".equals(pose)) return ((int) (animT * 1.2) % 2 == 0) ? CharacterArt.BREATH : CharacterArt.STAND;
        if ("WATER".equals(pose)) return ((int) (animT * 2) % 2 == 0) ? CharacterArt.INTERACT : CharacterArt.STAND;
        if ("SWEEP".equals(pose)) return ((int) (animT * 3) % 2 == 0) ? CharacterArt.INTERACT : CharacterArt.BREATH;
        if (moving) return new int[]{CharacterArt.STEP_A, CharacterArt.STAND, CharacterArt.STEP_B, CharacterArt.STAND}[(int) (animT * 8) % 4];
        return ((int) (animT * 1.4) % 2 == 0) ? CharacterArt.STAND : CharacterArt.BREATH;
    }

    public void face(double tx, double ty) {
        double dx = tx - x, dy = ty - y;
        if (Math.abs(dx) > Math.abs(dy)) dir = dx < 0 ? CharacterArt.LEFT : CharacterArt.RIGHT;
        else dir = dy < 0 ? CharacterArt.UP : CharacterArt.DOWN;
    }

    public void update(double dt) {
        animT += dt;
        if (interactT > 0) interactT -= dt;
        bounce = Math.max(0, bounce - dt * 2.5);
    }
}
