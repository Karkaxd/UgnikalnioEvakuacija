package lt.ugnikalnis.evakuacija;

import lt.ugnikalnis.evakuacija.game.Lava;
import lt.ugnikalnis.evakuacija.model.*;

public class MapBuilder {
    private final MapGrid map;
    private final Lava lava;

    public MapBuilder(MapGrid map, Lava lava) {
        this.map = map;
        this.lava = lava;
    }

    public void setupMap(int lavaSpots, int minHouses, int maxHouses,
                         int minSafeZones, int maxSafeZones, int minBarricades, int maxBarricades) {
        placeTiles(TileType.LAVA, lavaSpots);
        placeTiles(TileType.HOUSE, randomBetween(minHouses, maxHouses));
        placeTiles(TileType.SAFE_ZONE, randomBetween(minSafeZones, maxSafeZones));
        placeTiles(TileType.BARRICADE, randomBetween(minBarricades, maxBarricades));
    }

    private void placeTiles(TileType type, int count) {
        int placed = 0;
        while (placed < count) {
            int x = randomX(), y = randomY();
            Tile tile = map.get(x, y);

            if (canPlace(type, tile)) {
                map.changeType(x, y, type);
                if (type == TileType.LAVA) lava.addInitialSource(new Position(x, y));
                if (type == TileType.BARRICADE) tile.setPlayerPlaced(false);
                placed++;
            }
        }
    }

    private boolean canPlace(TileType type, Tile tile) {
        return switch (type) {
            case LAVA -> tile.getType().isBurnable() && !tile.getType().blocksLava();
            case HOUSE, SAFE_ZONE, BARRICADE -> tile.getType() == TileType.ROAD;
            default -> false;
        };
    }

    private int randomX() { return (int) (Math.random() * map.getWidth()); }
    private int randomY() { return (int) (Math.random() * map.getHeight()); }
    private int randomBetween(int min, int max) { return min + (int) (Math.random() * (max - min + 1)); }
}
