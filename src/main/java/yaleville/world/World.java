package yaleville.world;

import java.util.ArrayList;
import java.util.List;

import yaleville.assets.CastLooks;
import yaleville.assets.CharacterArt;
import yaleville.assets.Look;

/*
 * Dunia yang sedang dijelajahi: peta aktif, pemain, warga, kamera, tabrakan, pintu keluar,
 * dan pencarian objek yang bisa diajak berinteraksi. Tidak bergantung pada JavaFX.
 */
public final class World {
    public static final double WALK = 64, RUN = 104;

    // Sesuatu yang bisa diajak berinteraksi di depan pemain. 
    public record Target(String action, String label, Prop prop, Npc npc) {
        public double x() { return npc != null ? npc.x : prop.cx(); }
        public double y() { return npc != null ? npc.y : prop.cy(); }
        public double topY() { return npc != null ? npc.y - 26 : Math.min(prop.y, prop.cy() - 10); }
    }

    public WorldMap map;
    public final Actor player;
    public final List<Npc> npcs = new ArrayList<>();
    public double camX, camY;
    public double viewW = 320, viewH = 180;
    // Input arah dari keyboard (-1..1). 
    public double inX, inY;
    public boolean running;
    // Interaksi yang akan dijalankan setelah jalan otomatis (klik). 
    public Target pending;
    public boolean frozen;
    private boolean exitArmed;
    private double stepTimer;
    public boolean stepped;
    // Kamera dikendalikan dari luar (layar judul / adegan). 
    public boolean cameraLocked;

    public World(Look playerLook) {
        player = new Actor("hero", playerLook, 160, 120);
    }

    // Masuk ke peta: pemain di (x, y) menghadap dir; warga ditempatkan di titik asal. 
    public void enter(WorldMap m, double x, double y, int dir) {
        map = m;
        if (x < 0 || y < 0) {
            x = m.spawnX;
            y = m.spawnY;
            dir = m.spawnDir;
        }
        npcs.clear();
        for (NpcSpot s : m.npcs) npcs.add(new Npc(s, CastLooks.of(s.id())));
        m.buildNav();

        // Pastikan posisi spawn valid (tidak menabrak solid tile / prop / NPC)
        int guard = 0;
        while ((map.blockedAt(x, y) || isOccupiedByNpc(x, y)) && guard < 8) {
            y += MapFactory.TILE; // geser 1 tile (16 px) ke selatan menuju jalan utama
            dir = CharacterArt.DOWN;
            guard++;
        }

        player.x = x;
        player.y = y;
        player.dir = dir;
        player.path.clear();
        player.moving = false;
        player.pose = null;
        pending = null;
        exitArmed = false;
        snapCamera();
    }

    // Mengecek apakah titik (x, y) tumpang tindih dengan posisi berdiri NPC. 
    public boolean isOccupiedByNpc(double x, double y) {
        for (Npc n : npcs) {
            if (Math.hypot(n.x - x, n.y - y) < 14.0) {
                return true;
            }
        }
        return false;
    }

    public Npc npc(String id) {
        for (Npc n : npcs) if (n.id.equals(id)) return n;
        return null;
    }

    /** Memerintahkan NPC berjalan ke titik dunia dengan jalur navigasi peta aktif. */
    public boolean walkNpcTo(String id, double x, double y) {
        Npc npc = npc(id);
        if (npc == null || map == null || map.blockedAt(x, y)) return false;
        List<double[]> route = map.findPath(npc.x, npc.y, x, y);
        if (route == null) return false;

        npc.path.clear();
        npc.talking = false;
        npc.moving = false;
        if (route.isEmpty()) {
            npc.x = x;
            npc.y = y;
            return true;
        }
        npc.path.addAll(route);
        double[] last = route.get(route.size() - 1);
        if (Math.hypot(last[0] - x, last[1] - y) < 6.0) {
            npc.path.addLast(new double[]{x, y});
        }
        return true;
    }

    public static boolean isAnimal(String id) { return id.equals("cat") || id.startsWith("duck"); }

    // ------------------------------------------------------------------ pembaruan
    // Memperbarui dunia; mengembalikan pintu keluar yang dimasuki (atau null). 
    public Exit update(double dt) {
        stepped = false;
        player.update(dt);
        Exit hit = null;
        if (!frozen) hit = movePlayer(dt);
        else scriptMove(dt);
        for (Npc n : npcs) updateNpc(n, dt);
        if (!cameraLocked) followCamera(dt);
        return hit;
    }

    private Exit movePlayer(double dt) {
        double dx = inX, dy = inY;
        boolean keyboard = dx != 0 || dy != 0;
        if (keyboard) {
            player.path.clear();
            pending = null;
        } else if (!player.path.isEmpty()) {
            double[] p = player.path.peekFirst();
            double ex = p[0] - player.x, ey = p[1] - player.y;
            double d = Math.hypot(ex, ey);
            if (d < 1.5) {
                player.path.pollFirst();
                if (player.path.isEmpty()) { player.x = p[0]; player.y = p[1]; }
                dx = dy = 0;
            } else {
                dx = ex / d;
                dy = ey / d;
            }
        }
        double len = Math.hypot(dx, dy);
        player.moving = len > 0.01;
        if (player.moving) {
            player.pose = null;
            dx /= len;
            dy /= len;
            double sp = (running ? RUN : WALK) * dt;
            if (Math.abs(dx) > Math.abs(dy) + 0.05) player.dir = dx < 0 ? CharacterArt.LEFT : CharacterArt.RIGHT;
            else if (Math.abs(dy) > 0.05) player.dir = dy < 0 ? CharacterArt.UP : CharacterArt.DOWN;
            double nx = player.x + dx * sp, ny = player.y + dy * sp;
            boolean moved = false;
            if (!map.blockedAt(nx, player.y)) { player.x = nx; moved = true; }
            else if (keyboard && dy == 0) moved |= slide(dx * sp, true);
            if (!map.blockedAt(player.x, ny)) { player.y = ny; moved = true; }
            else if (keyboard && dx == 0) moved |= slide(dy * sp, false);
            if (!moved && !keyboard) player.path.clear();
            player.animT += dt * (running ? 0.6 : 0);
            stepTimer += dt * (running ? 1.5 : 1);
            if (stepTimer > 0.34) { stepTimer = 0; stepped = true; }
        }
        // pintu keluar
        boolean inside = false;
        for (Exit e : map.exits) {
            if (e.contains(player.x, player.y)) {
                inside = true;
                if (exitArmed) return e;
            }
        }
        if (!inside) exitArmed = true;
        return null;
    }

    // Jalan sesuai naskah (adegan): mengikuti jalur tanpa memeriksa tabrakan. 
    private void scriptMove(double dt) {
        if (player.path.isEmpty()) { player.moving = false; return; }
        double[] p = player.path.peekFirst();
        double ex = p[0] - player.x, ey = p[1] - player.y, d = Math.hypot(ex, ey);
        double sp = WALK * 0.8 * dt;
        if (d <= sp) {
            player.x = p[0];
            player.y = p[1];
            player.path.pollFirst();
        } else {
            player.x += ex / d * sp;
            player.y += ey / d * sp;
            player.face(p[0], p[1]);
        }
        player.moving = !player.path.isEmpty();
        stepTimer += dt;
        if (stepTimer > 0.4) { stepTimer = 0; stepped = true; }
    }

    // Bergeser sedikit di sekitar sudut supaya tidak tersangkut. 
    private boolean slide(double amount, boolean horizontal) {
        for (int off = 1; off <= 5; off++) {
            for (int sgn = -1; sgn <= 1; sgn += 2) {
                double ox = horizontal ? player.x + amount : player.x + sgn * off;
                double oy = horizontal ? player.y + sgn * off : player.y + amount;
                if (!map.blockedAt(ox, oy)) {
                    if (horizontal) player.y += sgn * Math.min(off, 0.8);
                    else player.x += sgn * Math.min(off, 0.8);
                    return true;
                }
            }
        }
        return false;
    }

    private void updateNpc(Npc n, double dt) {
        n.update(dt);
        if (n.id.startsWith("duck")) {
            double a = n.animT * 0.35 + (n.id.equals("duck2") ? 3 : 0);
            n.x = n.spot.x() + Math.cos(a) * 26;
            n.y = n.spot.y() + Math.sin(a) * 10;
            n.dir = Math.sin(a) > 0 ? CharacterArt.LEFT : CharacterArt.RIGHT;
            return;
        }
        if (n.talking || frozen) {
            n.moving = false;
            return;
        }
        if (!n.path.isEmpty()) {
            double[] p = n.path.peekFirst();
            double ex = p[0] - n.x, ey = p[1] - n.y;
            double d = Math.hypot(ex, ey);
            if (d < 1) {
                n.path.pollFirst();
                n.moving = !n.path.isEmpty();
                if (!n.moving) n.idleTimer = 2 + (Math.abs(n.id.hashCode() + (int) n.animT) % 4);
            } else {
                n.moving = true;
                double sp = n.speed * dt;
                n.x += ex / d * Math.min(sp, d);
                n.y += ey / d * Math.min(sp, d);
                n.face(p[0], p[1]);
            }
            return;
        }
        n.moving = false;
        if (n.spot.wander() <= 0) return;
        n.idleTimer -= dt;
        if (n.idleTimer <= 0) {
            double[] t = n.nextWanderTarget();
            List<double[]> path = map.findPath(n.x, n.y, t[0], t[1]);
            if (path != null && path.size() < 14) n.path.addAll(path);
            n.idleTimer = 2.5;
        }
    }

    // kamera
    public void snapCamera() {
        camX = clampCam(player.x - viewW / 2, map.w, viewW);
        camY = clampCam(player.y - 12 - viewH / 2, map.h, viewH);
    }

    private void followCamera(double dt) {
        double tx = clampCam(player.x - viewW / 2, map.w, viewW);
        double ty = clampCam(player.y - 12 - viewH / 2, map.h, viewH);
        double k = 1 - Math.exp(-dt * 8);
        camX += (tx - camX) * k;
        camY += (ty - camY) * k;
        if (Math.abs(tx - camX) < 0.2) camX = tx;
        if (Math.abs(ty - camY) < 0.2) camY = ty;
    }

    private static double clampCam(double c, double size, double view) {
        if (size <= view) return -(view - size) / 2;
        return Math.max(0, Math.min(size - view, c));
    }

    // interaksi
    // Objek/warga terdekat di depan pemain yang bisa diajak berinteraksi. 
    public Target findTarget() {
        Target best = null;
        double bestScore = 1e9;
        double fx = player.x, fy = player.y - 4;
        double[] f = facing();
        for (Npc n : npcs) {
            if (n.id.startsWith("duck")) continue;
            double d = Math.hypot(n.x - player.x, (n.y - player.y) * 1.2);
            if (d > 24) continue;
            double score = d - facingBonus(n.x - fx, n.y - 4 - fy, f) * 8;
            if (score < bestScore) {
                bestScore = score;
                best = new Target("npc:" + n.id, isAnimal(n.id) ? "Elus kucing" : "Bicara", null, n);
            }
        }
        for (Prop p : map.props) {
            if (p.interact == null) continue;
            double d = p.distanceTo(player.x, player.y - 3);
            if (d > 11) continue;
            double score = d + 4 - facingBonus(p.cx() - fx, p.cy() - fy, f) * 8;
            if (score < bestScore) {
                bestScore = score;
                best = new Target(p.interact, p.label, p, null);
            }
        }
        return best;
    }

    private double[] facing() {
        switch (player.dir) {
            case CharacterArt.UP: return new double[]{0, -1};
            case CharacterArt.LEFT: return new double[]{-1, 0};
            case CharacterArt.RIGHT: return new double[]{1, 0};
            default: return new double[]{0, 1};
        }
    }

    private static double facingBonus(double dx, double dy, double[] f) {
        double d = Math.hypot(dx, dy);
        if (d < 0.01) return 1;
        return (dx * f[0] + dy * f[1]) / d;
    }

    // Target interaksi yang diklik di titik dunia (x, y), atau null. 
    public Target targetAt(double x, double y) {
        for (Npc n : npcs) {
            if (n.id.startsWith("duck")) continue;
            if (x >= n.x - 8 && x <= n.x + 8 && y >= n.y - 24 && y <= n.y + 1)
                return new Target("npc:" + n.id, isAnimal(n.id) ? "Elus kucing" : "Bicara", null, n);
        }
        Prop best = null;
        for (Prop p : map.props) {
            if (p.interact == null) continue;
            int[] r = p.reach != null ? p.reach : new int[]{p.x, p.y, p.w(), p.h()};
            boolean inImg = x >= p.x && x < p.x + p.w() && y >= p.y && y < p.y + p.h() && p.frame(0).solid((int) x - p.x, (int) y - p.y);
            boolean inReach = x >= r[0] && x < r[0] + r[2] && y >= r[1] && y < r[1] + r[3];
            if ((inImg || inReach) && (best == null || p.baseline > best.baseline)) best = p;
        }
        return best == null ? null : new Target(best.interact, best.label, best, null);
    }

    // Jalan otomatis ke titik (x, y). 
    public boolean walkTo(double x, double y) {
        List<double[]> path = map.findPath(player.x, player.y, x, y);
        player.path.clear();
        if (path == null) return false;
        player.path.addAll(path);
        if (!path.isEmpty()) {
            double[] last = path.get(path.size() - 1);
            if (Math.hypot(last[0] - x, last[1] - y) < 6 && !map.blockedAt(x, y)) last[0] = x;
        }
        return true;
    }

    // Jalan otomatis mendekati target lalu berinteraksi. 
    public void approach(Target t) {
        pending = t;
        double tx = t.x(), ty;
        if (t.npc() != null) ty = t.npc().y + 10;
        else {
            int[] r = t.prop().reach != null ? t.prop().reach : t.prop().solid != null ? t.prop().solid : new int[]{t.prop().x, t.prop().y, t.prop().w(), t.prop().h()};
            ty = r[1] + r[3] + 5;
        }
        if (!walkTo(tx, ty)) pending = null;
    }

    // Apakah pemain sudah cukup dekat dengan target tertunda. 
    public boolean pendingReached() {
        if (pending == null || !player.path.isEmpty()) return false;
        if (pending.npc() != null) return Math.hypot(pending.npc().x - player.x, pending.npc().y - player.y) < 30;
        return pending.prop().distanceTo(player.x, player.y - 3) < 16;
    }
}