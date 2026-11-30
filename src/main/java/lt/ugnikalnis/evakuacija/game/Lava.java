package lt.ugnikalnis.evakuacija.game;

import java.util.ArrayList;
import java.util.List;
import lt.ugnikalnis.evakuacija.model.MapGrid;
import lt.ugnikalnis.evakuacija.model.Position;
import lt.ugnikalnis.evakuacija.model.Tile;
import lt.ugnikalnis.evakuacija.model.TileType;

//Atskirta atsakomybe – Lava klase yra tik plitimo logika (SRP principas)


public class Lava {

    private final MapGrid map;
    private final List<Position> initialSources = new ArrayList<>();

    public Lava(MapGrid map) {

        this.map = map;
    }

    public void spreadStep() {
        TileType[][] newTypes = copyTypes();
        spreadFromLavaTiles(newTypes);
        applyTypes(newTypes);
    }

    private TileType[][] copyTypes() {
        TileType[][] types = new TileType[map.getHeight()][map.getWidth()];
        for (int y = 0; y < types.length; y++) {
            for (int x = 0; x < types[y].length; x++) {
                types[y][x] = map.get(x, y).getType();
            }
        }
        return types;
    }

    private void spreadFromLavaTiles(TileType[][] newTypes) {
        for (int y = 0; y < newTypes.length; y++) {
            for (int x = 0; x < newTypes[y].length; x++) {
                if (map.get(x, y).getType() == TileType.LAVA) {
                    spreadTo(x + 1, y, newTypes);
                    spreadTo(x - 1, y, newTypes);
                    spreadTo(x, y + 1, newTypes);
                    spreadTo(x, y - 1, newTypes);
                }
            }
        }
    }

    private void applyTypes(TileType[][] newTypes) {
        for (int y = 0; y < newTypes.length; y++) {
            for (int x = 0; x < newTypes[y].length; x++) {
                map.changeType(x, y, newTypes[y][x]);
            }
        }
    }

    private void spreadTo(int x, int y, TileType[][] newTypes) {
        if (!map.isInsideBounds(x, y)) {
            return;
        }

        Tile tile = map.get(x, y);
        TileType target = tile.getType();

        if (target.blocksLava() || tile.isBridge()) {
            return;
        }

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
