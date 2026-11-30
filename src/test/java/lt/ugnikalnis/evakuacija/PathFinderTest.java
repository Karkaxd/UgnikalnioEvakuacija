package lt.ugnikalnis.evakuacija;

import lt.ugnikalnis.evakuacija.model.MapGrid;
import lt.ugnikalnis.evakuacija.model.Position;
import lt.ugnikalnis.evakuacija.model.TileType;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PathFinderTest {

    @Test
    void returnsOnlyStartWhenAlreadyAtGoal() {
        MapGrid map = new MapGrid(2, 2);
        Position start = new Position(0, 0);

        assertEquals(List.of(start), PathFinder.findPath(map, start, start));
    }

    @Test
    void findsShortestPathAroundBarricade() {
        MapGrid map = new MapGrid(3, 2);
        Position start = new Position(0, 0);
        Position goal = new Position(2, 0);
        map.changeType(0, 0, TileType.HOUSE);
        map.changeType(1, 0, TileType.BARRICADE);
        map.changeType(2, 0, TileType.SAFE_ZONE);

        assertEquals(List.of(start, new Position(0, 1), new Position(1, 1),
                new Position(2, 1), goal), PathFinder.findPath(map, start, goal));
    }

    @Test
    void returnsEmptyPathWhenGoalIsUnreachable() {
        MapGrid map = new MapGrid(3, 1);
        map.changeType(1, 0, TileType.LAVA);

        assertTrue(PathFinder.findPath(map, new Position(0, 0), new Position(2, 0)).isEmpty());
    }
}
