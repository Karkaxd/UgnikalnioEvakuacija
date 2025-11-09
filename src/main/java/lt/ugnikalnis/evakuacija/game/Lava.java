package lt.ugnikalnis.evakuacija.game;

import lt.ugnikalnis.evakuacija.model.MapGrid;
import lt.ugnikalnis.evakuacija.model.Position;
import lt.ugnikalnis.evakuacija.model.Tile;
import lt.ugnikalnis.evakuacija.model.TileType;

import java.util.ArrayList;
import java.util.List;


//Atskirta atsakomybe – Lava klase yra tik plitimo logika (SRP principas)


//clean code – logika padalinta i mazus metodus: spreadStep(), spreadTo(), showInfo()...
public class Lava {

    private final MapGrid map;
    private final List<Position> initialSources = new ArrayList<>();

    public Lava(MapGrid map) {
        this.map = map;
    }

    public void spreadStep() {
        int h = map.getHeight();
        int w = map.getWidth();
        TileType[][] newTypes = new TileType[h][w];

        for (int y = 0; y < h; y++)
            for (int x = 0; x < w; x++)
                newTypes[y][x] = map.get(x, y).getType();

        for (int y = 0; y < h; y++) {
            for (int x = 0; x < w; x++) {
                if (map.get(x, y).getType() == TileType.LAVA) {
                    spreadTo(x + 1, y, newTypes);
                    spreadTo(x - 1, y, newTypes);
                    spreadTo(x, y + 1, newTypes);
                    spreadTo(x, y - 1, newTypes);
                }
            }
        }

        for (int y = 0; y < h; y++)
            for (int x = 0; x < w; x++)
                map.changeType(x, y, newTypes[y][x]);
    }

    private void spreadTo(int x, int y, TileType[][] newTypes) {
        if (!map.isInsideBounds(x, y)) return;

        Tile tile = map.get(x, y);
        TileType target = tile.getType();

        if (target.blocksLava() || tile.isBridge()) return;

        if (target.isBurnable()) {
            newTypes[y][x] = TileType.LAVA;
        }
    }

    public void addInitialSource(Position pos) {
        if (!initialSources.contains(pos)) {
            initialSources.add(pos);
        }
    }

    public boolean isInitialSource(Position pos) {
        return initialSources.stream().anyMatch(p -> p.equals(pos));
    }

    public List<Position> getInitialSources() {
        return List.copyOf(initialSources);
    }
}
