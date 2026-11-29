package yaleville.tools;

import yaleville.assets.Px;
import yaleville.model.Game;
import yaleville.world.MapFactory;
import yaleville.world.Prop;
import yaleville.world.WorldMap;

// Pratinjau peta statis (tanah + objek, tanpa cahaya) untuk memeriksa tata letak
public final class MapPreview {
    public static void main(String[] a) throws Exception {
        Game g = new Game();
        for (String id : new String[]{"square", "park", "home", "gym", "library", "shop", "rahma"}) {
            WorldMap m = MapFactory.build(id, g);
            Px out = m.ground.copy();
            m.props.stream().filter(p -> p.flat).forEach(p -> out.draw(p.frame(0), p.x, p.y));
            m.props.stream().filter(p -> !p.flat).sorted((x, y) -> Integer.compare(x.baseline, y.baseline)).forEach(p -> out.draw(p.frame(0), p.x, p.y));
            for (Prop p : m.props) if (p.solid != null) for (int i = 0; i < p.solid[2]; i++) out.set(p.solid[0] + i, p.solid[1] + p.solid[3] - 1, 0x80FF0000);
            ArtPreview.save(out.scale(2), a[0] + "/map-" + id + ".png");
        }
    }
}
