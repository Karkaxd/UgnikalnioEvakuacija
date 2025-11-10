package lt.ugnikalnis.evakuacija;

import lt.ugnikalnis.evakuacija.model.*;
import java.util.*;

public class PathFinder {

    public static List<Position> findPath(MapGrid map, Position start, Position goal) {
        var open = new PriorityQueue<Node>(Comparator.comparingInt(n -> n.f));
        var cameFrom = new HashMap<Position, Position>();
        var g = new HashMap<Position, Integer>();

        g.put(start, 0);
        open.add(new Node(start, 0, heuristic(start, goal)));

        while (!open.isEmpty()) {
            var current = open.poll();
            if (current.position.equals(goal))
                return buildPath(cameFrom, current.position);

            for (var next : current.position.neighbors4()) {
                if (!map.isInsideBounds(next.x(), next.y())) continue;
                if (!map.get(next.x(), next.y()).getType().isWalkable()) continue;

                int newG = g.get(current.position) + 1;
                if (newG < g.getOrDefault(next, Integer.MAX_VALUE)) {
                    cameFrom.put(next, current.position);
                    g.put(next, newG);
                    open.add(new Node(next, newG, newG + heuristic(next, goal)));
                }
            }
        }
        return List.of();
    }

    private static int heuristic(Position a, Position b) {
        return a.manhattanDistance(b);
    }

    private static List<Position> buildPath(Map<Position, Position> cameFrom, Position current) {
        var path = new ArrayList<Position>();
        for (; current != null; current = cameFrom.get(current)) path.add(current);
        Collections.reverse(path);
        return path;
    }

    private record Node(Position position, int g, int f) {}
}
