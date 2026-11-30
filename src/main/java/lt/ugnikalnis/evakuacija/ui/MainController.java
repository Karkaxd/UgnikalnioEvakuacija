package lt.ugnikalnis.evakuacija.ui;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Rectangle;
import lt.ugnikalnis.evakuacija.game.Lava;
import lt.ugnikalnis.evakuacija.game.PlayerActionHandler;
import lt.ugnikalnis.evakuacija.model.*;
import lt.ugnikalnis.evakuacija.MapBuilder;
import lt.ugnikalnis.evakuacija.PathFinder;

import java.util.*;
import java.util.function.Predicate;

public class MainController {

    private static final int MAP_WIDTH = 12, MAP_HEIGHT = 8, TILE_SIZE = 40;
    private static final int INITIAL_BARRICADES = 3, INITIAL_BRIDGES = 2, INITIAL_LAVA_SPOTS = 2;
    private static final int MIN_HOUSES = 2, MAX_HOUSES = 3, MIN_SAFE_ZONES = 2, MAX_SAFE_ZONES = 3;
    private static final int MIN_BARRICADES = 6, MAX_BARRICADES = 10;

    @FXML private GridPane mapGrid;
    @FXML private Button btnNextStep, btnRestart;
    @FXML private Label lblStatus;

    private MapGrid map;
    private Lava lava;
    private PlayerActionHandler actionHandler;
    private final List<Entity> entities = new ArrayList<>();
    private int remainingBarricades = INITIAL_BARRICADES;
    private int remainingBridges = INITIAL_BRIDGES;
    private final Map<Position, Citizen> citizensByPosition = new HashMap<>();

    @FXML
    public void initialize() {
        setupGame();
        btnRestart.setOnAction(e -> restartGame());
        btnNextStep.setOnAction(e -> nextStep());
    }

    private void setupGame() {
        map = new MapGrid(MAP_WIDTH, MAP_HEIGHT);
        lava = new Lava(map);
        actionHandler = new PlayerActionHandler(map, lava, INITIAL_BARRICADES, INITIAL_BRIDGES);
        new MapBuilder(map, lava).setupMap(INITIAL_LAVA_SPOTS, MIN_HOUSES, MAX_HOUSES,
                MIN_SAFE_ZONES, MAX_SAFE_ZONES, MIN_BARRICADES, MAX_BARRICADES);
        spawnCitizens();
        redraw();
        updateStatus();
    }

    private void nextStep() {
        moveCitizens();
        lava.spreadStep();
        resolveDeaths();
        redraw();
        updateStatus();
    }

    private void moveCitizens() {
        List<Position> safeZones = findTilesOfType(TileType.SAFE_ZONE);
        if (safeZones.isEmpty()) return;
        getCitizens(Citizen::isAlive).stream()
                .sorted(Comparator.comparingInt(Citizen::getSpeed).reversed())
                .forEach(c -> moveCitizen(c, safeZones));
    }

    private void moveCitizen(Citizen citizen, List<Position> safeZones) {
        Position target = nearestSafeZone(citizen.getPosition(), safeZones);
        List<Position> path = PathFinder.findPath(map, citizen.getPosition(), target);

        if (path.size() > 1) {
            int steps = Math.min(citizen.getSpeed(), path.size() - 1);
            citizen.move(path.get(steps).x(), path.get(steps).y());
        }
        if (isInSafeZone(citizen)) citizen.save();
    }

    private boolean isInSafeZone(Citizen c) {
        return map.get(c.getPosition().x(), c.getPosition().y()).getType() == TileType.SAFE_ZONE;
    }

    private void resolveDeaths() {
        getCitizens(Citizen::isAlive).stream()
                .filter(c -> map.get(c.getPosition().x(), c.getPosition().y()).getType() == TileType.LAVA)
                .forEach(Citizen::die);
    }

  private void redraw() {
      citizensByPosition.clear();
  
      for (Entity entity : entities) {
          if (entity instanceof Citizen citizen && citizen.isAlive()) {
              citizensByPosition.putIfAbsent(citizen.getPosition(), citizen);
          }
      }
  
      mapGrid.getChildren().clear();
      forEachTile((x, y) -> mapGrid.add(createCell(x, y), x, y));
  }

    private StackPane createCell(int x, int y) {
        StackPane cell = new StackPane();
        cell.setPrefSize(TILE_SIZE, TILE_SIZE);

        Rectangle bg = new Rectangle(TILE_SIZE, TILE_SIZE);
        bg.setFill(tileColor(map.get(x, y).getType()));
        bg.setStroke(Color.BLACK);
        cell.getChildren().add(bg);

        Citizen citizen = citizenAt(x, y);
        if (citizen != null) {
            Circle dot = new Circle(TILE_SIZE * 0.35);
            dot.setFill(citizen.getSpeed() == 2 ? Color.DARKBLUE : Color.LIGHTBLUE);
            dot.setStroke(Color.BLACK);
            cell.getChildren().add(dot);
        }

        cell.setOnMouseClicked(ev -> onCellClicked(x, y));
        return cell;
    }

    private Color tileColor(TileType type) {
        return switch (type) {
            case ROAD -> Color.LIGHTGRAY;
            case HOUSE -> Color.BEIGE;
            case SAFE_ZONE -> Color.LIGHTGREEN;
            case LAVA -> Color.RED;
            case BARRICADE -> Color.ORANGE;
        };
    }

    private void onCellClicked(int x, int y) {
        Tile tile = map.get(x, y);
        actionHandler.handleClick(tile, x, y);

        remainingBarricades = actionHandler.getRemainingBarricades();
        remainingBridges = actionHandler.getRemainingBridges();

        redraw();
        updateStatus();
    }

    private void updateStatus() {
        long saved = 0;
        long dead = 0;
        long alive = 0;
    
        for (Entity entity : entities) {
            if (entity instanceof Citizen citizen) {
                if (citizen.isSaved()) saved++;
                if (citizen.isDead()) dead++;
                if (citizen.isAlive()) alive++;
            }
        }
    
        lblStatus.setText(String.format(
                "Isgelbėti: %d | Žuvo: %d | Liko: %d | Barikados: %d | Tiltai: %d",
                saved, dead, alive, remainingBarricades, remainingBridges));
    
        if (alive == 0) endGame(saved, dead);
    }

    private void endGame(long saved, long dead) {
        btnNextStep.setDisable(true);
        String result = (saved == 0 && dead > 0) ? "Visi gyventojai žuvo."
                : (saved > 0 && dead == 0) ? "Visi gyventojai išsigelbėjo."
                : "Žaidimas baigtas.";

        javafx.scene.control.Alert alert =
                new javafx.scene.control.Alert(javafx.scene.control.Alert.AlertType.INFORMATION);
        alert.setTitle("Žaidimo pabaiga");
        alert.setHeaderText(result);
        alert.setContentText(String.format(
                "Išgelbėti: %d\nŽuvo: %d\nTiltai: %d\nBarikados: %d",
                saved, dead, remainingBridges, remainingBarricades));
        alert.showAndWait();
    }

    private List<Citizen> getCitizens(Predicate<Citizen> filter) {
        return entities.stream()
                .filter(e -> e instanceof Citizen c && filter.test(c))
                .map(e -> (Citizen) e)
                .toList();
    }

    private List<Position> findTilesOfType(TileType type) {
        List<Position> list = new ArrayList<>();
        forEachTile((x, y) -> {
            if (map.get(x, y).getType() == type)
                list.add(new Position(x, y));
        });
        return list;
    }

    private void forEachTile(TileConsumer action) {
        for (int y = 0; y < map.getHeight(); y++)
            for (int x = 0; x < map.getWidth(); x++)
                action.accept(x, y);
    }

    private Citizen citizenAt(int x, int y) {
        return citizensByPosition.get(new Position(x, y));
    }

    private Position nearestSafeZone(Position from, List<Position> zones) {
        return zones.stream().min(Comparator.comparingInt(from::manhattanDistance)).orElse(from);
    }

    private void spawnCitizens() {
        forEachTile((x, y) -> {
            if (map.get(x, y).getType() == TileType.HOUSE) {
                int speed = Math.random() < 0.5 ? 1 : 2;
                String type = speed == 1 ? "Lėtas" : "Greitas";
                entities.add(new Citizen(new Position(x, y), speed, type));
            }
        });
    }

    private void restartGame() {
        entities.clear();
        setupGame();
        btnNextStep.setDisable(false);
    }

    @FunctionalInterface
    private interface TileConsumer {
        void accept(int x, int y);
    }
}
