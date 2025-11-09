package lt.ugnikalnis.evakuacija.game;

import javafx.scene.control.Alert;
import lt.ugnikalnis.evakuacija.model.*;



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
        TileType type = tile.getType();

        if (type == TileType.HOUSE || type == TileType.SAFE_ZONE) return;

        if (type == TileType.LAVA) {
            buildBridgeIfPossible(tile, x, y);
        } else if (type.isWalkable() && type == TileType.ROAD) {
            placeBarricadeIfPossible(tile, x, y);
        } else if (type == TileType.BARRICADE) {
            removePlayerBarricade(tile, x, y);
        }
    }

    private void placeBarricadeIfPossible(Tile tile, int x, int y) {
        if (remainingBarricades <= 0) {
            showInfo("Nėra barikadų", "Tu jau panaudojai visas barikadas.");
            return;
        }
        map.changeType(x, y, TileType.BARRICADE);
        tile.setPlayerPlaced(true);
        remainingBarricades--;
    }

    private void removePlayerBarricade(Tile tile, int x, int y) {
        if (!tile.isPlayerPlaced()) {
            showInfo("Negalima", "Negali pašalinti fiksuotos (sistemos) barikados!");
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
