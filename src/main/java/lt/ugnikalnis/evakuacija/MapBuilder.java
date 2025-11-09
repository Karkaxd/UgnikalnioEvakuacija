package lt.ugnikalnis.evakuacija;

import lt.ugnikalnis.evakuacija.game.Lava;
import lt.ugnikalnis.evakuacija.model.*;

//Builder pattern – MapBuilder atsakingas uz zemelapio kurimą is daliu (lava, namai, zonos, barikados)
public class MapBuilder {

    private final MapGrid map;
    private final Lava lava;

    public MapBuilder(MapGrid map, Lava lava) {
        this.map = map;
        this.lava = lava;
    }

    public void setupMap(int lavaSpots, int minHouses, int maxHouses,
                         int minSafeZones, int maxSafeZones, int minBarricades, int maxBarricades) {

        placeLavaSources(lavaSpots);
        placeStaticTiles(TileType.HOUSE, minHouses, maxHouses);
        placeStaticTiles(TileType.SAFE_ZONE, minSafeZones, maxSafeZones);
        placeBarricades(minBarricades, maxBarricades);
    }

    private void placeLavaSources(int count) {
        int placed = 0;
        while (placed < count) {
            int x = randomX(), y = randomY();
            Tile tile = map.get(x, y);

            // lava dedama tik ant neblokuotu tiles ir ant kelio
            if (tile.getType().isBurnable() && !tile.getType().blocksLava()) {
                map.changeType(x, y, TileType.LAVA);
                lava.addInitialSource(new Position(x, y));
                placed++;
            }
        }
    }

    private void placeStaticTiles(TileType type, int min, int max) {
        int count = randomBetween(min, max);
        for (int i = 0; i < count; i++) {
            int x = randomX(), y = randomY();
            Tile tile = map.get(x, y);

            if (tile.getType().isWalkable() && tile.getType() == TileType.ROAD) {
                map.changeType(x, y, type);
            }
        }
    }

    private void placeBarricades(int min, int max) {
        int count = randomBetween(min, max);
        for (int i = 0; i < count; i++) {
            int x = randomX(), y = randomY();
            Tile tile = map.get(x, y);

            if (tile.getType().isWalkable() && tile.getType() == TileType.ROAD) {
                map.changeType(x, y, TileType.BARRICADE);
                tile.setPlayerPlaced(false); // sistemos sugeneruota barikada
            }
        }
    }

    private int randomX() { return (int) (Math.random() * map.getWidth()); }
    private int randomY() { return (int) (Math.random() * map.getHeight()); }
    private int randomBetween(int min, int max) {
        return min + (int) (Math.random() * (max - min + 1));
    }
}
