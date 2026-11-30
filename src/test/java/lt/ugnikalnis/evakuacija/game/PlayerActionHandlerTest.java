package lt.ugnikalnis.evakuacija.game;

import lt.ugnikalnis.evakuacija.model.MapGrid;
import lt.ugnikalnis.evakuacija.model.Tile;
import lt.ugnikalnis.evakuacija.model.TileType;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PlayerActionHandlerTest {

    @Test
    void placesAndRemovesPlayerBarricade() {
        MapGrid map = new MapGrid(1, 1);
        PlayerActionHandler actions = new PlayerActionHandler(map, new Lava(map), 1, 1);
        Tile tile = map.get(0, 0);

        actions.handleClick(tile, 0, 0);

        assertEquals(TileType.BARRICADE, tile.getType());
        assertTrue(tile.isPlayerPlaced());
        assertEquals(0, actions.getRemainingBarricades());

        actions.handleClick(tile, 0, 0);

        assertEquals(TileType.ROAD, tile.getType());
        assertFalse(tile.isPlayerPlaced());
        assertEquals(1, actions.getRemainingBarricades());
        assertEquals(1, actions.getRemainingBridges());
    }

    @Test
    void buildsBridgeOnLavaThatIsNotAnInitialSource() {
        MapGrid map = new MapGrid(1, 1);
        PlayerActionHandler actions = new PlayerActionHandler(map, new Lava(map), 1, 1);
        map.changeType(0, 0, TileType.LAVA);
        Tile tile = map.get(0, 0);

        actions.handleClick(tile, 0, 0);

        assertEquals(TileType.ROAD, tile.getType());
        assertTrue(tile.isBridge());
        assertEquals(0, actions.getRemainingBridges());
        assertEquals(1, actions.getRemainingBarricades());
    }

    @Test
    void ignoresHousesAndSafeZones() {
        MapGrid map = new MapGrid(2, 1);
        PlayerActionHandler actions = new PlayerActionHandler(map, new Lava(map), 1, 1);
        map.changeType(0, 0, TileType.HOUSE);
        map.changeType(1, 0, TileType.SAFE_ZONE);

        actions.handleClick(map.get(0, 0), 0, 0);
        actions.handleClick(map.get(1, 0), 1, 0);

        assertEquals(TileType.HOUSE, map.get(0, 0).getType());
        assertEquals(TileType.SAFE_ZONE, map.get(1, 0).getType());
        assertEquals(1, actions.getRemainingBarricades());
        assertEquals(1, actions.getRemainingBridges());
    }
}
