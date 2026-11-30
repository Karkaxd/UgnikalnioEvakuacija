package lt.ugnikalnis.evakuacija.game;

import lt.ugnikalnis.evakuacija.model.MapGrid;
import lt.ugnikalnis.evakuacija.model.TileType;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class LavaTest {

    @Test
    void spreadsOneCellPerStepFromTheEdge() {
        MapGrid map = new MapGrid(3, 1);
        Lava lava = new Lava(map);
        map.changeType(0, 0, TileType.LAVA);

        lava.spreadStep();

        assertEquals(TileType.LAVA, map.get(1, 0).getType());
        assertEquals(TileType.ROAD, map.get(2, 0).getType());

        lava.spreadStep();

        assertEquals(TileType.LAVA, map.get(2, 0).getType());
    }

    @Test
    void leavesProtectedTilesAndBridgesInPlace() {
        MapGrid map = new MapGrid(3, 3);
        Lava lava = new Lava(map);
        map.changeType(1, 1, TileType.LAVA);
        map.changeType(0, 1, TileType.SAFE_ZONE);
        map.changeType(2, 1, TileType.BARRICADE);
        map.changeType(1, 0, TileType.HOUSE);
        map.get(1, 2).setBridge(true);

        lava.spreadStep();

        assertEquals(TileType.SAFE_ZONE, map.get(0, 1).getType());
        assertEquals(TileType.BARRICADE, map.get(2, 1).getType());
        assertEquals(TileType.HOUSE, map.get(1, 0).getType());
        assertEquals(TileType.ROAD, map.get(1, 2).getType());
        assertTrue(map.get(1, 2).isBridge());
    }

    @Test
    void keepsAdjacentLavaTiles() {
        MapGrid map = new MapGrid(2, 1);
        Lava lava = new Lava(map);
        map.changeType(0, 0, TileType.LAVA);
        map.changeType(1, 0, TileType.LAVA);

        lava.spreadStep();

        assertEquals(TileType.LAVA, map.get(0, 0).getType());
        assertEquals(TileType.LAVA, map.get(1, 0).getType());
    }
}
