package yaleville.world;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;

import yaleville.assets.CastLooks;
import yaleville.assets.CharacterArt;
import yaleville.model.Catalog;
import yaleville.model.Game;
import yaleville.story.Story;

class MapNavigationTest {
    // Urutan sama dengan daftar pintu di bawah (gym, perpustakaan, rumah, swalayan, rumah Bu Rahma, balai desa)
    private static final String[] INTERIORS = {"gym", "library", "home", "shop", "rahma", "hall"};

    @Test
    void homeDecorationsUseTheirSelectedAnchorsAndKeepSurfaceRestrictions() {
        Game game = new Game();
        game.unlock("f_karpet");
        game.unlock("f_lukisan");
        assertTrue(game.getCollection().moveHomeDecorationPosition("f_karpet", 1));
        assertTrue(game.getCollection().moveHomeDecorationPosition("f_lukisan", 1));

        WorldMap home = MapFactory.build("home", game);
        Catalog.HomeSpot rugSpot = Catalog.homeDecorationSpot("f_karpet", 1);
        Catalog.HomeSpot paintingSpot = Catalog.homeDecorationSpot("f_lukisan", 1);
        Prop rug = home.props.stream().filter(p -> "rug2".equals(p.id)).findFirst().orElseThrow();
        Prop painting = home.props.stream().filter(p -> "painting".equals(p.id)).findFirst().orElseThrow();
        assertEquals(rugSpot.x(), rug.x);
        assertEquals(rugSpot.y(), rug.y);
        assertEquals(paintingSpot.x(), painting.x);
        assertEquals(paintingSpot.y(), painting.y);
        assertEquals(Catalog.DecorSurface.FLOOR, Catalog.homeDecorationLayout("f_karpet").surface());
        assertEquals(Catalog.DecorSurface.WALL, Catalog.homeDecorationLayout("f_lukisan").surface());
    }

    @Test
    void winterParkHasFrozenLakeWithoutDucksOrLilypads() {
        WorldMap springPark = MapFactory.build("park", new Game());
        assertEquals(2, springPark.npcs.stream().filter(n -> n.id().startsWith("duck")).count());
        assertEquals(2, springPark.props.stream().filter(p -> "lily".equals(p.id)).count());

        Game winter = new Game();
        winter.restore(22, 0, 0, 0);
        assertEquals(3, winter.getSeason(), "Hari 22 tetap musim dingin");
        WorldMap winterPark = MapFactory.build("park", winter);
        assertTrue(winterPark.npcs.stream().noneMatch(n -> n.id().startsWith("duck")));
        assertTrue(winterPark.props.stream().noneMatch(p -> "lily".equals(p.id)));
        Prop pond = winterPark.props.stream().filter(p -> "pond".equals(p.interact)).findFirst().orElseThrow();
        assertEquals("Lihat danau beku", pond.label);
        assertTrue(Story.inspect("pond", winter.getSeason(), 0).contains("membeku"));
    }

    @Test
    void everyBuildingHasAReachableDoorAndSolidWalls() {
        WorldMap square = MapFactory.build("square", new Game());
        int[][] doors = {
                {105, 82},   // Gym
                {537, 82},   // Perpustakaan
                {81, 226},   // Rumah Kamu
                {561, 226},  // Swalayan
                {97, 346},   // Rumah Bu Rahma
                {320, 92}    // Balai Desa
        };

        for (int i = 0; i < INTERIORS.length; i++) {
            int x = doors[i][0];
            int y = doors[i][1];
            String target = INTERIORS[i];
            assertFalse(square.blockedAt(x, y), target + " doorway should be passable");
            assertTrue(square.blockedAt(x - 22, y), target + " left wall should block the player");
            assertTrue(square.blockedAt(x + 22, y), target + " right wall should block the player");
            assertTrue(square.blockedAt(x, y - 50), target + " upper wall should block the player");
            assertTrue(square.exits.stream().anyMatch(e -> target.equals(e.target()) && e.contains(x, y)),
                    target + " should have an exit trigger at its doorway");
            assertNotNull(square.findPath(320, 150, x, y), target + " should be reachable from the square");
        }
    }

    @Test
    void everyInteriorHasAnUnobstructedExitCorridor() {
        Game game = new Game();
        for (String id : INTERIORS) {
            WorldMap interior = MapFactory.build(id, game);
            assertFalse(interior.blockedAt(interior.spawnX, interior.spawnY), id + " spawn should be clear");
            assertNotNull(interior.findPath(interior.spawnX, interior.spawnY, 160, 170),
                    id + " should have a clear path to the exit");

            World world = new World(CastLooks.of("nara"));
            world.enter(interior, interior.spawnX, interior.spawnY, interior.spawnDir);
            world.update(1.0 / 60.0); // mengaktifkan sensor pintu pindah peta
            assertTrue(world.walkTo(160, 170), id + " exit route should start");
            Exit reached = null;
            for (int frame = 0; frame < 1200 && reached == null; frame++) {
                reached = world.update(1.0 / 60.0);
            }
            assertNotNull(reached, id + " should physically reach its exit");
            assertEquals("square", reached.target(), id + " should exit to the square");
        }
    }

    @Test
    void playerCanPhysicallyWalkIntoEveryBuildingThroughItsDoor() {
        int[][] doors = {
                {105, 82},   // Gym
                {537, 82},   // Perpustakaan
                {81, 226},   // Rumah Kamu
                {561, 226},  // Swalayan
                {97, 346},   // Rumah Bu Rahma
                {320, 92}    // Balai Desa
        };

        for (int i = 0; i < INTERIORS.length; i++) {
            World world = new World(CastLooks.of("nara"));
            world.enter(MapFactory.build("square", new Game()), 320, 150, 0);
            world.update(1.0 / 60.0); // mengaktifkan sensor pintu pindah peta 
            assertTrue(world.walkTo(doors[i][0], doors[i][1]), INTERIORS[i] + " path should start");

            Exit reached = null;
            for (int frame = 0; frame < 1200 && reached == null; frame++) {
                reached = world.update(1.0 / 60.0);
            }
            assertNotNull(reached, INTERIORS[i] + " doorway should trigger during real movement");
            assertEquals(INTERIORS[i], reached.target(), "player should enter the intended building");
        }
    }

    @Test
    void everyGatheredMissionEndingCanSendResidentsBackToTheirRoutines() {
        // Ketiga penyelesaian misi menggunakan ending() yang sama:
        // Warga Teladan, Hati Yaleville, dan Legenda Yaleville.
        String[] endings = {"lurah", "heart", "legacy"};
        String[] ids = {"bayu", "sari", "dina", "rahma", "anto", "lurah"};
        double[][] ceremony = {{284, 226}, {300, 236}, {340, 236}, {356, 226}, {268, 240}, {320, 214}};
        String[] destinations = {"gym", "shop", "library", "rahma", "park", "square"};

        for (String ending : endings) {
            Game game = new Game();
            WorldMap square = MapFactory.build("square", game);
            World world = new World(CastLooks.of("nara"));
            world.enter(square, 320, 238, CharacterArt.UP);
            world.npcs.removeIf(n -> Set.of(ids).contains(n.id));

            for (int i = 0; i < ids.length; i++) {
                world.npcs.add(new Npc(new NpcSpot(ids[i], ceremony[i][0], ceremony[i][1], CharacterArt.DOWN, 0, null),
                        CastLooks.of(ids[i])));
            }

            for (int i = 0; i < ids.length; i++) {
                String id = ids[i];
                String target = destinations[i];
                double x;
                double y;
                if ("square".equals(target)) {
                    NpcSpot home = square.npcs.stream().filter(n -> id.equals(n.id())).findFirst().orElseThrow();
                    x = home.x();
                    y = home.y();
                } else {
                    Exit door = square.exits.stream().filter(e -> target.equals(e.target())).findFirst().orElseThrow();
                    x = door.x() + door.w() / 2.0;
                    y = door.y() + door.h() / 2.0;
                }

                assertTrue(world.walkNpcTo(id, x, y), ending + ": " + id + " should receive a return route");
                Npc npc = world.npc(id);
                assertNotNull(npc, ending + ": " + id + " should remain visible while walking");
                if (!"square".equals(target)) {
                    assertFalse(npc.path.isEmpty(), ending + ": " + id + " should visibly walk instead of disappearing immediately");
                }
                for (int frame = 0; frame < 1200 && (!npc.path.isEmpty() || npc.moving); frame++) {
                    world.update(1.0 / 60.0);
                }
                assertTrue(npc.path.isEmpty(), ending + ": " + id + " should finish the return route");
                assertTrue(Math.hypot(npc.x - x, npc.y - y) < 1.1,
                        ending + ": " + id + " should reach their correct routine location");
            }
        }
    }

    @Test
    void townHallIsRegisteredAsAnInteriorLocation() {
        Story.Loc hall = Story.loc("hall");
        assertEquals("hall", hall.id());
        assertTrue(hall.interior());
        assertArrayEquals(new double[]{MapFactory.HALL_DOOR_X, MapFactory.HALL_DOOR_Y + MapFactory.TILE},
                MapFactory.outsideOf("hall"));

        WorldMap hallMap = MapFactory.build("hall", new Game());
        assertTrue(hallMap.props.stream().anyMatch(p -> "hall_show".equals(p.interact)
                && p.label.contains("+5 energi")), "hall should expose its +5 energy entertainment activity");
        Prop stage = hallMap.props.stream().filter(p -> "hall_show".equals(p.interact)).findFirst().orElseThrow();
        assertNotNull(stage.solid, "stage must have a physical boundary");
        assertTrue(hallMap.blockedAt(160, 60), "player must not walk through the stage curtain");
        assertTrue(hallMap.blockedAt(104, 68), "player must not step into the stage edge");
        assertFalse(hallMap.blockedAt(160, 94), "audience area in front of the stage must remain walkable");
        assertNotNull(hallMap.findPath(160, 158, 160, 94), "audience must be reachable from the exit");
        assertEquals(Set.of("naya", "seno", "maya"), hallMap.npcs.stream().map(n -> n.id()).collect(java.util.stream.Collectors.toSet()),
                "only the new residents should appear inside the hall");
        assertEquals("naya", Story.loc("hall").npc(), "Naya should be the hall quest host");
    }

    @Test
    void exitingTownHallSpawnsOnWalkableTileInFrontOfDoorWithoutOverlap() {
        double[] out = MapFactory.outsideOf("hall");
        assertArrayEquals(new double[]{320, 108}, out, "hall exit should land 1 tile (16px) in front of the door");

        WorldMap square = MapFactory.build("square", new Game());
        assertFalse(square.blockedAt(out[0], out[1]), "hall exterior spawn must not collide with walls or flower beds");
        assertFalse(square.exits.stream().anyMatch(e -> e.contains(out[0], out[1])),
                "hall exterior spawn must not immediately re-trigger the door exit");

        World world = new World(CastLooks.of("nara"));
        world.enter(square, out[0], out[1], CharacterArt.DOWN);

        assertEquals(320, world.player.x);
        assertEquals(108, world.player.y);
        assertEquals(CharacterArt.DOWN, world.player.dir, "player should face south toward the square");
        assertFalse(world.isOccupiedByNpc(world.player.x, world.player.y),
                "player must not overlap Pak Lurah or any other NPC");
        assertNotNull(square.findPath(world.player.x, world.player.y, 320, 150),
                "player should have a clear path into the main square");
        assertNotNull(square.findPath(world.player.x, world.player.y, MapFactory.HALL_DOOR_X, MapFactory.HALL_DOOR_Y),
                "player should be able to walk straight back into the hall door");

        // Verifikasi juga mekanisme pengaman World.enter saat titik spawn awal terhalang NPC (Pak Lurah di 320, 150)
        world.enter(square, 320, 150, CharacterArt.UP);
        assertFalse(square.blockedAt(world.player.x, world.player.y), "shifted spawn must remain walkable");
        assertFalse(world.isOccupiedByNpc(world.player.x, world.player.y), "shifted spawn must avoid NPC overlap");
        assertEquals(CharacterArt.DOWN, world.player.dir, "shifted spawn should face south");
    }
}