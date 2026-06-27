package match3.galat.engine;

import org.junit.Before;
import org.junit.Test;
import java.util.*;
import static org.junit.Assert.*;
/**
 * MatchDetectorTest – testy pre detekciu zhôd a bonusov.
 * Overuje vyhľadávanie trojíc, štvoric v rade/riadku a prípady bez zhôd.
 */

public class MatchDetectorTest {

    private MatchDetector detector;

    @Before
    public void setUp() {
        detector = new MatchDetector();
    }

    @Test
    public void testFindAllMatchesEmptyBoard() {
        Board board = new Board(4, 4);
        Set<Pos> matches = detector.findAllMatches(board);
        assertTrue(matches.isEmpty());
    }

    @Test
    public void testFindAllMatchesWithSingleGem() {
        Board board = new Board(4, 4);
        for (int i = 0; i < board.rows(); i++) {
            for (int j = 0; j < board.cols(); j++) {
                board.set(i, j, new Gem(GemType.RUBY));
            }
        }
        Set<Pos> matches = detector.findAllMatches(board);

        assertTrue(matches.size() >= 4);
    }

    @Test
    public void testFindBonusPositionWithNoBonus() {
        Board board = new Board(4, 4);

        board.set(0, 0, new Gem(GemType.RUBY));
        board.set(0, 1, new Gem(GemType.EMERALD));
        board.set(0, 2, new Gem(GemType.SAPPHIRE));
        board.set(0, 3, new Gem(GemType.AMBER));
        board.set(1, 0, new Gem(GemType.DIAMOND));
        board.set(1, 1, new Gem(GemType.CRYSTAL));
        board.set(1, 2, new Gem(GemType.AMETHYST));
        board.set(1, 3, new Gem(GemType.RUBY));

        var result = detector.findBonusPosition(board);
        assertNull("Expected no bonus, but found: " + result, result);
    }

    @Test
    public void testFindBonusPositionWithFourInRow() {
        Board board = new Board(4, 4);

        for (int i = 0; i < 4; i++) {
            board.set(0, i, new Gem(GemType.RUBY));
        }

        board.set(1, 0, new Gem(GemType.EMERALD));
        board.set(1, 1, new Gem(GemType.EMERALD));
        board.set(1, 2, new Gem(GemType.EMERALD));
        board.set(1, 3, new Gem(GemType.EMERALD));

        var result = detector.findBonusPosition(board);
        assertNotNull("Expected a bonus, but found null", result);
    }

    @Test
    public void testFindBonusPositionWithFourInColumn() {
        Board board = new Board(4, 4);

        for (int i = 0; i < 4; i++) {
            board.set(i, 0, new Gem(GemType.SAPPHIRE));
        }

        var result = detector.findBonusPosition(board);
        assertNotNull("Expected a bonus, but found null", result);
    }

    @Test
    public void testFindAllMatchesWithNoMatches() {
        Board board = new Board(3, 3);

        board.set(0, 0, new Gem(GemType.RUBY));
        board.set(0, 1, new Gem(GemType.EMERALD));
        board.set(0, 2, new Gem(GemType.SAPPHIRE));
        board.set(1, 0, new Gem(GemType.SAPPHIRE));
        board.set(1, 1, new Gem(GemType.RUBY));
        board.set(1, 2, new Gem(GemType.EMERALD));
        board.set(2, 0, new Gem(GemType.EMERALD));
        board.set(2, 1, new Gem(GemType.SAPPHIRE));
        board.set(2, 2, new Gem(GemType.RUBY));

        Set<Pos> matches = detector.findAllMatches(board);
        assertTrue(matches.isEmpty());
    }
}
