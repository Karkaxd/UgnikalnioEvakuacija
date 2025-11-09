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

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;


//SRP principas – si klase atsakinga tik už saveika tarp modelio ir vaizdo
//Naudoja PlayerActionHandler, Lava ir MapBuilder bendram žaidimo valdymui.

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
        List<Position> safeZones = allSafeZones();
        if (safeZones.isEmpty()) return;

        List<Citizen> movable = entities.stream()
                .filter(e -> e instanceof Citizen c && c.isAlive())
                .map(e -> (Citizen) e)
                .sorted(Comparator.comparingInt(Citizen::getSpeed).reversed())
                .toList();

        for (Citizen c : movable) moveCitizen(c, safeZones);
    }

    private void moveCitizen(Citizen citizen, List<Position> safeZones) {
        Position target = nearestSafeZone(citizen.getPosition(), safeZones);
        List<Position> path = PathFinder.findPath(map, citizen.getPosition(), target);
        if (path.size() >= 2) {
            int steps = Math.min(citizen.getSpeed(), path.size() - 1);
            citizen.move(path.get(steps).x(), path.get(steps).y());
        }
        if (isInSafeZone(citizen)) citizen.save();
    }

    private boolean isInSafeZone(Citizen c) {
        return map.get(c.getPosition().x(), c.getPosition().y()).getType() == TileType.SAFE_ZONE;
    }

    private void resolveDeaths() {
        for (Entity e : entities)
            if (e instanceof Citizen c && c.isAlive() &&
                    map.get(c.getPosition().x(), c.getPosition().y()).getType() == TileType.LAVA)
                c.die();
    }

    private Position nearestSafeZone(Position from, List<Position> zones) {
        return zones.stream().min(Comparator.comparingInt(from::manhattanDistance)).orElse(from);
    }

    private List<Position> allSafeZones() {
        List<Position> list = new ArrayList<>();
        for (int y = 0; y < map.getHeight(); y++)
            for (int x = 0; x < map.getWidth(); x++)
                if (map.get(x, y).getType() == TileType.SAFE_ZONE)
                    list.add(new Position(x, y));
        return list;
    }

    private void redraw() {
        mapGrid.getChildren().clear();
        for (int y = 0; y < map.getHeight(); y++)
            for (int x = 0; x < map.getWidth(); x++)
                mapGrid.add(createCell(x, y), x, y);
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

    private Citizen citizenAt(int x, int y) {
        return entities.stream()
                .filter(e -> e instanceof Citizen c && c.isAlive()
                        && c.getPosition().x() == x && c.getPosition().y() == y)
                .map(e -> (Citizen) e)
                .findFirst().orElse(null);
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
        long saved = countCitizens(Citizen::isSaved);
        long dead = countCitizens(Citizen::isDead);
        long alive = countCitizens(Citizen::isAlive);
        lblStatus.setText(String.format("Isgelbėti: %d | zuvo: %d | Liko: %d | Barikados: %d | Tiltai: %d",
                saved, dead, alive, remainingBarricades, remainingBridges));

        if (alive == 0) {
            btnNextStep.setDisable(true);

            String result = (saved == 0 && dead > 0)  ? "Visi gyventojai zuvo." : (saved > 0 && dead == 0) ? "Visi gyventojai issigelbejo" : "zaidimas baigtas.";

            javafx.scene.control.Alert alert = new javafx.scene.control.Alert(javafx.scene.control.Alert.AlertType.INFORMATION);
            alert.setTitle("zaidimo pabaiga");
            alert.setHeaderText(result);
            alert.setContentText(String.format("Isgelbeti: %d\nzuvo: %d\nTiltai: %d\nBarikados: %d",
                    saved, dead, remainingBridges, remainingBarricades));
            alert.showAndWait();
        }
    }
    private long countCitizens(java.util.function.Predicate<Citizen> filter) {
        return entities.stream().filter(e -> e instanceof Citizen c && filter.test(c)).count();
    }
    private void spawnCitizens() {
        for (int y = 0; y < map.getHeight(); y++)
            for (int x = 0; x < map.getWidth(); x++)
                if (map.get(x, y).getType() == TileType.HOUSE) {
                    int speed = Math.random() < 0.5 ? 1 : 2;
                    String type = speed == 1 ? "Letas" : "Greitas";
                    entities.add(new Citizen(new Position(x, y), speed, type));
                }
    }
    private void restartGame() {
        entities.clear();
        setupGame();
        btnNextStep.setDisable(false);
    }
}
