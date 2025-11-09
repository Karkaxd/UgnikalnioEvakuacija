package lt.ugnikalnis.evakuacija.model;



//Inkapsuliuotas objektas – apraso vieną langeli su busena ir tipu

public class Tile {
    private final Position position;
    private TileType type;
    private boolean playerPlaced;
    private boolean bridge;

    public Tile(Position position, TileType type) {
        this.position = position;
        this.type = type;
        this.playerPlaced = false;
        this.bridge = false;
    }

    public Position getPosition() { return position; }
    public TileType getType() { return type; }


    public void setType(TileType newType) {
        this.type = newType;

        if (newType != TileType.BARRICADE) {
            this.playerPlaced = false;
        }
        if (newType != TileType.ROAD) {
            this.bridge = false;
        }
    }

    public boolean isPlayerPlaced() { return playerPlaced; }
    public void setPlayerPlaced(boolean placed) { this.playerPlaced = placed; }

    public boolean isBridge() { return bridge; }
    public void setBridge(boolean bridge) { this.bridge = bridge; }

    public char getSymbol() {
        return type.getSymbol();
    }

    public boolean isWalkable() {
        return type == TileType.ROAD || type == TileType.SAFE_ZONE || bridge;
    }

    @Override
    public String toString() {
        return String.valueOf(getSymbol());
    }
}
