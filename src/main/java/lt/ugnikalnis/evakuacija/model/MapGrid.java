package lt.ugnikalnis.evakuacija.model;


public class MapGrid {
    private final int width;
    private final int height;
    private final Tile[][] grid;

    public MapGrid(int width, int height) {
        this.width = width;
        this.height = height;
        this.grid = new Tile[height][width];
        fillWithRoads();
    }

    private void fillWithRoads() {
        for (int y = 0; y < height; y++)
            for (int x = 0; x < width; x++)
                grid[y][x] = new Tile(new Position(x, y), TileType.ROAD);
    }

    public Tile get(int x, int y) {
        return isInsideBounds(x, y) ? grid[y][x] : null;
    }

    public void changeType(int x, int y, TileType type) {
        if (isInsideBounds(x, y)) grid[y][x].setType(type);
    }

    public boolean isInsideBounds(int x, int y) {
        return x >= 0 && y >= 0 && x < width && y < height;
    }

    public void print() {
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++)
                System.out.print(grid[y][x].getSymbol() + " ");
            System.out.println();
        }
    }

    // Geters
    public int getWidth() { return width; }
    public int getHeight() { return height; }
}
