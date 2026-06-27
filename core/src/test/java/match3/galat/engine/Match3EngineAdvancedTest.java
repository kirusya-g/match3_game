package match3.galat.engine;

import org.junit.Before;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;
import match3.galat.engine.exceptions.InvalidSwapException;
/**
 * Match3EngineAdvancedTest – pokročilé testy enginu.
 */
public class Match3EngineAdvancedTest {
    private Match3Engine engine;
    private GameConfig config;

    @Before
    public void setUp() {
        config = new GameConfig(6, 6, 20,
            Arrays.asList(GemType.RUBY, GemType.AMBER, GemType.CRYSTAL),
            new ScoreGoal(500));
        engine = new Match3Engine(config);
    }

    @Test
    public void testIsWinInitiallyFalse() {
        assertFalse(engine.isWin());
    }

    @Test
    public void testIsLoseInitiallyFalse() {
        assertFalse(engine.isLose());
    }

    @Test
    public void testGetCollectedCount() {
        assertEquals(0, engine.getCollectedCount(GemType.RUBY));
        assertEquals(0, engine.getCollectedCount(GemType.DIAMOND));
    }

    @Test
    public void testGameFinishedInitiallyFalse() {
        assertFalse(engine.isGameFinished());
    }

    @Test
    public void testNotifyListenersDoesNotCrash() {
        engine.addListener(event -> {});
        engine.undo();
    }

    @Test
    public void testShuffleBoardPreservesScoreAndMoves() {
        int originalScore = engine.getScore();
        int originalMoves = engine.getMovesLeft();
        engine.shuffleBoard();
        assertEquals(originalScore, engine.getScore());
        assertEquals(originalMoves, engine.getMovesLeft());
    }
}
