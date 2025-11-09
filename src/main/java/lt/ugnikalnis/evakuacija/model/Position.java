package lt.ugnikalnis.evakuacija.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;


public final class Position {
    private final int x;
    private final int y;

    public Position(int x, int y) {
        this.x = x;
        this.y = y;
    }

    public int x() { return x; }
    public int y() { return y; }


    public Position add(Position other) {
        Objects.requireNonNull(other);
        return new Position(this.x + other.x, this.y + other.y);
    }


    public int manhattanDistance(Position other) {
        Objects.requireNonNull(other);
        return Math.abs(this.x - other.x) + Math.abs(this.y - other.y);
    }

    public List<Position> neighbors4() {
        return List.of(new Position(x, y - 1), new Position(x, y + 1), new Position(x - 1, y), new Position(x + 1, y));
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Position position = (Position) o;
        return x == position.x && y == position.y;
    }

    @Override
    public int hashCode() {
        return Objects.hash(x, y);
    }

    @Override
    public String toString() {
        return "(" + x + "," + y + ")";
    }
}
