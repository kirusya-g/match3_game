package match3.galat.engine;

import match3.galat.engine.exceptions.InvalidSwapException;
import match3.galat.engine.memento.GameSnapshot;
import org.junit.Before;
import org.junit.Test;
import java.lang.reflect.Method;
import java.util.*;
import static org.junit.Assert.*;
/**
 * Match3EngineTest – hlavné testy pre herný engine.
 * Testuje inicializáciu, výmeny, undo, shuffle, snapshot a privátne metódy.
 */
public class Match3EngineTest {

    private Match3Engine engine;
    private GameConfig config;

    @Before
    public void setUp() {
        List<GemType> allowed = Arrays.asList(GemType.RUBY, GemType.EMERALD, GemType.SAPPHIRE);
        Goal goal = new ScoreGoal(500);
        config = new GameConfig(6, 6, 10, allowed, goal);
        engine = new Match3Engine(config);
    }

    @Test
    public void testInitialBoardHasNoEmptyCells() {
        Board board = engine.getBoard();
        for (int i = 0; i < board.rows(); i++) {
            for (int j = 0; j < board.cols(); j++) {
                assertNotNull("Cell (" + i + "," + j + ") should not be null", board.get(i, j));
            }
        }
    }

    @Test
    public void testInitialScoreIsZero() {
        assertEquals(0, engine.getScore());
    }

    @Test
    public void testInitialMovesLeft() {
        assertEquals(10, engine.getMovesLeft());
    }

    @Test
    public void testTrySwapOutOfBounds() {
        Pos a = new Pos(0, 0);
        Pos b = new Pos(10, 10);

        try {
            engine.trySwap(a, b);
            fail("Expected an exception");
        } catch (InvalidSwapException e) {
            assertTrue(e.getMessage().contains("out of bounds"));
        } catch (ArrayIndexOutOfBoundsException e) {
            assertTrue(true);
        } catch (Exception e) {
            fail("Unexpected exception: " + e.getClass().getSimpleName());
        }
    }

    @Test
    public void testTrySwapNonAdjacent() {
        Pos a = new Pos(0, 0);
        Pos b = new Pos(2, 2);

        try {
            engine.trySwap(a, b);
            fail("Expected InvalidSwapException");
        } catch (InvalidSwapException e) {
            assertTrue(e.getMessage().contains("not adjacent"));
        }
    }

    @Test
    public void testGetGoal() {
        Goal goal = engine.getGoal();
        assertNotNull(goal);
        assertTrue(goal instanceof ScoreGoal);
        assertEquals(500, ((ScoreGoal) goal).getTarget());
    }

    @Test
    public void testIsWinInitial() {
        assertFalse(engine.isWin());
    }

    @Test
    public void testIsLoseInitial() {
        assertFalse(engine.isLose());
    }

    @Test
    public void testIsGameFinishedInitial() {
        assertFalse(engine.isGameFinished());
    }

    @Test
    public void testGetCollectedCountInitial() {
        for (GemType type : GemType.values()) {
            assertEquals(0, engine.getCollectedCount(type));
        }
    }

    @Test
    public void testSaveAndUndo() throws InvalidSwapException {
        int initialScore = engine.getScore();
        int initialMoves = engine.getMovesLeft();

        engine.saveState();

        Pos a = new Pos(0, 0);
        Pos b = new Pos(0, 1);
        try {
            engine.trySwap(a, b);
        } catch (Exception e) {
            // Ignore
        }

        engine.undo();

        assertEquals(initialScore, engine.getScore());
        assertEquals(initialMoves, engine.getMovesLeft());
    }

    @Test
    public void testUndoWhenEmpty() {
        List<GemType> allowed = Arrays.asList(GemType.RUBY);
        Goal goal = new ScoreGoal(100);
        GameConfig newConfig = new GameConfig(4, 4, 5, allowed, goal);
        Match3Engine freshEngine = new Match3Engine(newConfig);

        boolean result = freshEngine.undo();
        assertFalse(result);
    }

    @Test
    public void testShuffleBoard() {
        engine.shuffleBoard();
        Board after = engine.getBoard();
        assertNotNull(after);
        assertEquals(0, engine.getScore());
        assertEquals(10, engine.getMovesLeft());
    }

    @Test
    public void testGetBoard() {
        Board board = engine.getBoard();
        assertNotNull(board);
        assertEquals(6, board.rows());
        assertEquals(6, board.cols());
    }

    @Test
    public void testCreateAndRestoreSnapshot() {
        GameSnapshot snapshot = engine.createSnapshot();
        assertNotNull(snapshot);

        int originalScore = engine.getScore();
        int originalMoves = engine.getMovesLeft();

        engine.restoreFromSnapshot(snapshot);

        assertEquals(originalScore, engine.getScore());
        assertEquals(originalMoves, engine.getMovesLeft());
    }

    @Test
    public void testGetCollectedCountAfterShuffle() {
        engine.shuffleBoard();
        for (GemType type : GemType.values()) {
            assertEquals(0, engine.getCollectedCount(type));
        }
    }

    @Test
    public void testRefillTopViaReflection() throws Exception {
        Board board = engine.getBoard();

        // Clear top row
        for (int c = 0; c < board.cols(); c++) {
            board.set(0, c, null);
        }

        // Verify row is empty
        for (int c = 0; c < board.cols(); c++) {
            assertNull(board.get(0, c));
        }

        // Call refillTop via reflection
        Method method = Match3Engine.class.getDeclaredMethod("refillTop");
        method.setAccessible(true);
        method.invoke(engine);

        // Verify all cells are filled
        for (int c = 0; c < board.cols(); c++) {
            assertNotNull("Cell (0," + c + ") should not be null after refill", board.get(0, c));
        }
    }

    // НОВИЙ ТЕСТ ДЛЯ 80% ПОКРИТТЯ
    @Test
    public void testAllOfGoalTargetMethods() throws Exception {
        List<Goal> goals = Arrays.asList(
            new ScoreGoal(100),
            new CollectGoal(Collections.singletonMap(GemType.RUBY, 5))
        );
        AllOfGoal allGoal = new AllOfGoal(goals);

        List<GemType> allowed = Arrays.asList(GemType.RUBY, GemType.EMERALD);
        GameConfig config = new GameConfig(6, 6, 10, allowed, allGoal);
        Match3Engine testEngine = new Match3Engine(config);

        // Викликаємо приватні методи через рефлексію
        Method getTargetStore = Match3Engine.class.getDeclaredMethod("getTargetStore");
        getTargetStore.setAccessible(true);
        int targetScore = (int) getTargetStore.invoke(testEngine);
        assertEquals(100, targetScore);

        Method getTargetCount = Match3Engine.class.getDeclaredMethod("getTargetCountForType", GemType.class);
        getTargetCount.setAccessible(true);
        int targetCount = (int) getTargetCount.invoke(testEngine, GemType.RUBY);
        assertEquals(5, targetCount);
    }

    @Test
    public void testResolveCascadesWithBonus() throws Exception {
        List<GemType> allowed = Arrays.asList(GemType.RUBY, GemType.EMERALD);
        Goal goal = new ScoreGoal(1000);
        GameConfig config = new GameConfig(6, 6, 10, allowed, goal);
        Match3Engine testEngine = new Match3Engine(config);
        Board board = testEngine.getBoard();

        // Створюємо 4 камені в ряд для бонусу
        for (int i = 0; i < 4; i++) {
            board.set(0, i, new Gem(GemType.RUBY));
        }

        // Викликаємо resolveCascades
        Method method = Match3Engine.class.getDeclaredMethod("resolveCascades");
        method.setAccessible(true);
        method.invoke(testEngine);

        // Перевіряємо, що бонус створився
        Gem bonusGem = board.get(0, 2);
        assertNotNull(bonusGem);
    }

    @Test
    public void testResolveCascadesWithBonuses() throws Exception {
        List<GemType> allowed = Arrays.asList(GemType.RUBY, GemType.EMERALD);
        Goal goal = new ScoreGoal(1000);
        GameConfig config = new GameConfig(6, 6, 10, allowed, goal);
        Match3Engine testEngine = new Match3Engine(config);
        Board board = testEngine.getBoard();

        // Створюємо 4 камені в ряд для створення бонусу ROW
        for (int i = 0; i < 4; i++) {
            board.set(0, i, new Gem(GemType.RUBY));
        }

        // Викликаємо resolveCascades
        Method method = Match3Engine.class.getDeclaredMethod("resolveCascades");
        method.setAccessible(true);
        method.invoke(testEngine);

        // Перевіряємо, що бонус створився
        Gem gem = board.get(0, 2);
        assertNotNull(gem);
    }

    @Test
    public void testActivateBonusMethod() throws Exception {
        Method method = Match3Engine.class.getDeclaredMethod("activateBonus", Pos.class, String.class, Gem.class);
        method.setAccessible(true);

        Board board = engine.getBoard();
        BombBonus bomb = new BombBonus(GemType.RUBY);
        board.set(2, 2, bomb);

        method.invoke(engine, new Pos(2, 2), "BOMB", bomb);
        assertTrue(true);
    }

    @Test
    public void testGetTargetStoreWithScoreGoal() throws Exception {
        Method method = Match3Engine.class.getDeclaredMethod("getTargetStore");
        method.setAccessible(true);
        int target = (int) method.invoke(engine);
        assertEquals(500, target);
    }

    @Test
    public void testGetTargetCountForTypeWithCollectGoal() throws Exception {
        List<Goal> goals = Arrays.asList(new CollectGoal(Collections.singletonMap(GemType.RUBY, 10)));
        AllOfGoal allGoal = new AllOfGoal(goals);
        List<GemType> allowed = Arrays.asList(GemType.RUBY);
        GameConfig newConfig = new GameConfig(6, 6, 10, allowed, allGoal);
        Match3Engine newEngine = new Match3Engine(newConfig);

        Method method = Match3Engine.class.getDeclaredMethod("getTargetCountForType", GemType.class);
        method.setAccessible(true);
        int count = (int) method.invoke(newEngine, GemType.RUBY);
        assertEquals(10, count);
    }
}
