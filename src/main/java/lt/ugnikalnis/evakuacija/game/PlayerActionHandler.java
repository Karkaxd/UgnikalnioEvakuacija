package lt.ugnikalnis.evakuacija.game;

import javafx.scene.control.Alert;
import lt.ugnikalnis.evakuacija.model.MapGrid;
import lt.ugnikalnis.evakuacija.model.Position;
import lt.ugnikalnis.evakuacija.model.Tile;
import lt.ugnikalnis.evakuacija.model.TileType;



//SRP – si klase atsakinga tik uz zaidejo veiksmus
public class PlayerActionHandler {

    private final MapGrid map;
    private final Lava lava; //
    private int remainingBarricades;
    private int remainingBridges;

    public PlayerActionHandler(MapGrid map, Lava lava, int barricades, int bridges) {
        this.map = map;
        this.lava = lava;
        this.remainingBarricades = barricades;
        this.remainingBridges = bridges;
    }

    public void handleClick(Tile tile, int x, int y) {
        switch (tile.getType()) {
            case LAVA -> buildBridgeIfPossible(tile, x, y);
            case ROAD -> placeBarricadeIfPossible(tile, x, y);
            case BARRICADE -> removePlayerBarricade(tile, x, y);
            case HOUSE, SAFE_ZONE -> {
            }
        }
    }

    private void placeBarricadeIfPossible(Tile tile, int x, int y) {
        if (remainingBarricades <= 0) {
            showInfo("Nera barikadu", "Tu jau panaudojai visas barikadas.");
            return;
        }
        map.changeType(x, y, TileType.BARRICADE);
        tile.setPlayerPlaced(true);
        remainingBarricades--;
    }

    private void removePlayerBarricade(Tile tile, int x, int y) {
        if (!tile.isPlayerPlaced()) {
            showInfo("Negalima", "Negali pasalinti senos barikados!");
            return;
        }
        map.changeType(x, y, TileType.ROAD);
        remainingBarricades++;
    }

    private void buildBridgeIfPossible(Tile tile, int x, int y) {
        Position pos = tile.getPosition();

        if (lava.isInitialSource(pos)) {
            showInfo("Negalima", "Negali statyti tilto ant lavos šaltinio!");
            return;
        }
        if (remainingBridges <= 0) {
            showInfo("Nėra tiltų", "Tu jau panaudojai visus tiltus.");
            return;
        }

        map.changeType(x, y, TileType.ROAD);
        tile.setBridge(true);
        remainingBridges--;
    }

    private void showInfo(String title, String msg) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(msg);
        alert.showAndWait();
    }

    public int getRemainingBarricades() { return remainingBarricades; }
    public int getRemainingBridges() { return remainingBridges; }
}
