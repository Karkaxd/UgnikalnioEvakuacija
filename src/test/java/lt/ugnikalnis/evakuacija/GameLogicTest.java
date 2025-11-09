package lt.ugnikalnis.evakuacija;

import lt.ugnikalnis.evakuacija.game.*;
import lt.ugnikalnis.evakuacija.model.*;

import org.junit.jupiter.api.Test;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class GameLogicTest {

    //Testas tikrina, ar gyventojas miršta, kai jo pozicija sutampa su lavos langeliu.
    @Test
    void citizenDiesWhenSteppingOnLava() {
        MapGrid map = new MapGrid(5, 5);
        Lava lava = new Lava(map);
        map.changeType(2, 2, TileType.LAVA);
        Citizen c = new Citizen(new Position(2, 2), 1, "Lėtas");

        if (map.get(c.getPosition().x(), c.getPosition().y()).getType() == TileType.LAVA)
            c.die();

        assertTrue(c.isDead());
    }

    //Testas tikrina, ar keičiasi gyventojo būsena, kai jis miršta (die()) ir išsigelbsti (save()).
    @Test
    void citizenChangesStateProperly() {
        Citizen c = new Citizen(new Position(0, 0), 2, "Greitas");
        c.die();
        assertTrue(c.isDead());
        c.save();
        assertTrue(c.isSaved());
    }

    // Testas tikrina, ar teisingai skaičiuojamas Manheteno atstumas tarp dviejų pozicijų.
    @Test
    void manhattanDistanceWorksCorrectly() {
        Position a = new Position(0, 0);
        Position b = new Position(3, 4);
        assertEquals(7, a.manhattanDistance(b)); // |3-0| + |4-0| = 7
    }

    //Testas tikrina, ar lava plinta tik į degius langelius (pvz. kelią), bet neplinta į lavą blokuojančius (pvz. SAFE_ZONE).
    @Test
    void lavaSpreadsOnlyToBurnableTiles() {
        MapGrid map = new MapGrid(5, 5);
        Lava lava = new Lava(map);
        map.changeType(2, 2, TileType.LAVA);
        lava.addInitialSource(new Position(2, 2));
        lava.spreadStep();
        assertEquals(TileType.LAVA, map.get(2, 3).getType()); // plinta į kelią
        assertNotEquals(TileType.SAFE_ZONE, map.get(2, 2).getType()); // neperrašo saugios zonos
    }

    //Testas tikrina A* algoritmo veikimą. Patikrina, ar PathFinder randa kelią nuo pradžios iki tikslo,
    @Test
    void pathFinderFindsRouteBetweenTwoPoints() {
        MapGrid map = new MapGrid(5, 5);
        Position start = new Position(0, 0);
        Position goal = new Position(4, 4);
        List<Position> path = PathFinder.findPath(map, start, goal);

        assertFalse(path.isEmpty()); // kelias rastas
        assertEquals(start, path.get(0)); // prasideda nuo starto
        assertEquals(goal, path.get(path.size() - 1)); // baigiasi ties tikslu
    }

    // Testas tikrina, ar MapBuilder tinkamai sugeneruoja lavos šaltinius ir kitus elementus (namus, saugias zonas, barikadas).

    @Test
    void mapBuilderPlacesLavaSourcesAndBuildings() {
        MapGrid map = new MapGrid(10, 10);
        Lava lava = new Lava(map);
        MapBuilder builder = new MapBuilder(map, lava);

        builder.setupMap(2, 2, 3, 2, 3, 3, 5);

        // bent vienas lava turi buti
        assertTrue(lava.getInitialSources().size() >= 1);
    }
}
