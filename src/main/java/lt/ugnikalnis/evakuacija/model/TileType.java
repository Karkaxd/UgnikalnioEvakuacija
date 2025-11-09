package lt.ugnikalnis.evakuacija.model;


public enum TileType {
    //Vietoje skaiciu ar raidziu naudojamas aiskus enum su savybemis (walkable, burnable, blocksLava)
    ROAD('.', true, true, false),
    HOUSE('H', false, true, true),
    SAFE_ZONE('S', true, false, true),
    LAVA('#', false, false, false),
    BARRICADE('B', false, false, true);

    private final char symbol;
    private final boolean walkable;   // ar galima eiti
    private final boolean burnable;
    private final boolean blocksLava; // ar lava negali plisti

    TileType(char symbol, boolean walkable, boolean burnable, boolean blocksLava) {
        this.symbol = symbol;
        this.walkable = walkable;
        this.burnable = burnable;
        this.blocksLava = blocksLava;
    }

    public char getSymbol() { return symbol; }

    public boolean isWalkable() { return walkable; }

    public boolean isBurnable() { return burnable; }

    public boolean blocksLava() { return blocksLava; }

    @Override
    public String toString() {
        return name() + " (" + symbol + ")";
    }
}
