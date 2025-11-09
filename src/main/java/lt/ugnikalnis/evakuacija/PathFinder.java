package lt.ugnikalnis.evakuacija;

import lt.ugnikalnis.evakuacija.model.*;

import java.util.*;

// Naudoja A* algoritma trumpiausiam keliui rasti (heuristika – Manheteno atstumas)
public class PathFinder {

    public static List<Position> findPath(MapGrid map, Position start, Position goal) {

        PriorityQueue<Node> openSet = new PriorityQueue<>(Comparator.comparingInt(n -> n.f));
        Map<Position, Position> cameFrom = new HashMap<>();
        Map<Position, Integer> gCost = new HashMap<>();

        gCost.put(start, 0);
        openSet.add(new Node(start, 0, heuristic(start, goal)));

        while (!openSet.isEmpty()) {
            Node current = openSet.poll();

            if (current.position.equals(goal)) {
                return reconstructPath(cameFrom, current.position);
            }

            for (Position neighbor : current.position.neighbors4()) {
                if (!map.isInsideBounds(neighbor.x(), neighbor.y())) continue;

                TileType tileType = map.get(neighbor.x(), neighbor.y()).getType();
                if (!tileType.isWalkable()) continue; // negalima eiti per kliūtis

                int newG = gCost.get(current.position) + 1;

                if (newG < gCost.getOrDefault(neighbor, Integer.MAX_VALUE)) {
                    cameFrom.put(neighbor, current.position);
                    gCost.put(neighbor, newG);
                    int f = newG + heuristic(neighbor, goal);
                    openSet.add(new Node(neighbor, newG, f));
                }
            }
        }

        return Collections.emptyList();
    }

    private static int heuristic(Position a, Position b) {
        return a.manhattanDistance(b);
    }

    private static List<Position> reconstructPath(Map<Position, Position> cameFrom, Position current) {
        List<Position> path = new ArrayList<>();
        path.add(current);
        while (cameFrom.containsKey(current)) {
            current = cameFrom.get(current);
            path.add(current);
        }
        Collections.reverse(path);
        return path;
    }

    private record Node(Position position, int g, int f) {}
}
