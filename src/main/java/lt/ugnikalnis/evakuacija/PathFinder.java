package lt.ugnikalnis.evakuacija;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.PriorityQueue;
import lt.ugnikalnis.evakuacija.model.MapGrid;
import lt.ugnikalnis.evakuacija.model.Position;

public class PathFinder {

    public static List<Position> findPath(MapGrid map, Position start, Position goal) {
        var open = new PriorityQueue<Node>(Comparator.comparingInt(Node::estimatedCost));
        var cameFrom = new HashMap<Position, Position>();
        var pathCosts = new HashMap<Position, Integer>();

        pathCosts.put(start, 0);
        open.add(new Node(start, heuristic(start, goal)));

        while (!open.isEmpty()) {
            Position current = open.poll().position();
            if (current.equals(goal)) {
                return buildPath(cameFrom, current);
            }

            for (var next : current.neighbors4()) {
                if (!isWalkableNeighbor(map, next)) {
                    continue;
                }

                int newCost = pathCosts.get(current) + 1;
                if (newCost < pathCosts.getOrDefault(next, Integer.MAX_VALUE)) {
                    cameFrom.put(next, current);
                    pathCosts.put(next, newCost);
                    open.add(new Node(next, newCost + heuristic(next, goal)));
                }
            }
        }
        return List.of();
    }

    private static boolean isWalkableNeighbor(MapGrid map, Position position) {
        return map.isInsideBounds(position.x(), position.y())
                && map.get(position.x(), position.y()).getType().isWalkable();
    }

    private static int heuristic(Position a, Position b) {
        return a.manhattanDistance(b);
    }

    private static List<Position> buildPath(Map<Position, Position> cameFrom, Position current) {
        var path = new ArrayList<Position>();
        while (current != null) {
            path.add(current);
            current = cameFrom.get(current);
        }
        Collections.reverse(path);
        return path;
    }

    private record Node(Position position, int estimatedCost) {}
}
