package match3.galat.engine;

import org.junit.Before;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;
/**
 * BoardTest – testy pre hernú dosku.
 * Testuje vytvorenie dosky, hranice, susednosť, výmenu, naplnenie bez zhôd.
 */
public class BoardTest {
    private Board board;
    private List<GemType> allowedTypes;
    private Random rnd;

    @Before
    public void setUp() {
        board = new Board(6, 6);
        allowedTypes = Arrays.asList(GemType.RUBY, GemType.AMBER, GemType.CRYSTAL);
        rnd = new Random(123);
    }

    @Test
    public void testBoardCreation() {
        assertEquals(6, board.rows());
        assertEquals(6, board.cols());
    }

    @Test
    public void testInBounds() {
        assertTrue(board.inBounds(0, 0));
        assertTrue(board.inBounds(5, 5));
        assertFalse(board.inBounds(-1, 0));
        assertFalse(board.inBounds(0, 6));
    }

    @Test
    public void testAreAdjacent() {
        Pos a = new Pos(2, 2);
        Pos b = new Pos(2, 3);
        Pos c = new Pos(3, 3);
        assertTrue(board.areAdjacent(a, b));
        assertFalse(board.areAdjacent(a, c));
    }

    @Test
    public void testSwap() {
        Gem gem1 = new Gem(GemType.RUBY);
        Gem gem2 = new Gem(GemType.AMBER);
        board.set(0, 0, gem1);
        board.set(0, 1, gem2);
        board.swap(new Pos(0, 0), new Pos(0, 1));
        assertEquals(gem2, board.get(0, 0));
        assertEquals(gem1, board.get(0, 1));
    }

    @Test
    public void testGetAndSet() {
        Gem gem = new Gem(GemType.DIAMOND);
        board.set(3, 4, gem);
        assertEquals(gem, board.get(3, 4));
    }

    @Test
    public void testFillRandomNoInitialMatches() {
        board.fillRandomNoInitialMatches(allowedTypes, rnd);
        // skontrolujeme, že neexistuje trojica
        MatchDetector detector = new MatchDetector();
        assertTrue(detector.findAllMatches(board).isEmpty());
    }

}
