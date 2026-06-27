package match3.galat.engine;

import org.junit.Before;
import org.junit.Test;
import java.lang.reflect.Method;
import java.util.*;
import static org.junit.Assert.*;
/**
 * Match3EnginePrivateTest – testy privátnych metód (reflexia).
 */
public class Match3EnginePrivateTest {

    private Match3Engine engine;
    private Board board;

    @Before
    public void setUp() {
        List<GemType> allowed = Arrays.asList(GemType.RUBY, GemType.EMERALD);
        Goal goal = new ScoreGoal(1000);
        GameConfig config = new GameConfig(6, 6, 20, allowed, goal);
        engine = new Match3Engine(config);
        board = engine.getBoard();
    }

    @Test
    public void testApplyGravity() throws Exception {

        int rows = board.rows();
        int cols = board.cols();

        board.set(rows - 1, 0, null);

        Method method = Match3Engine.class.getDeclaredMethod("applyGravity");
        method.setAccessible(true);
        method.invoke(engine);


        assertNotNull("After gravity, cell should not be null", board.get(rows - 1, 0));
    }

    @Test
    public void testRemoveAndScore() throws Exception {

        int beforeScore = engine.getScore();


        Pos pos = null;
        for (int i = 0; i < board.rows(); i++) {
            for (int j = 0; j < board.cols(); j++) {
                if (board.get(i, j) != null && !(board.get(i, j) instanceof Bonus)) {
                    pos = new Pos(i, j);
                    break;
                }
            }
        }

        assertNotNull("Should find a gem position", pos);

        Set<Pos> matches = new HashSet<>();
        matches.add(pos);


        Method method = Match3Engine.class.getDeclaredMethod("removeAndScore", Set.class);
        method.setAccessible(true);
        method.invoke(engine, matches);


        assertNull("Gem should be removed", board.get(pos.r, pos.c));


        assertTrue("Score should increase", engine.getScore() > beforeScore);
    }

    @Test
    public void testGetTargetCountForType() throws Exception {
        Method method = Match3Engine.class.getDeclaredMethod("getTargetCountForType", GemType.class);
        method.setAccessible(true);


        Integer result = (Integer) method.invoke(engine, GemType.RUBY);
        assertEquals(-1, result.intValue());
    }

    @Test
    public void testGetTargetScore() throws Exception {
        Method method = Match3Engine.class.getDeclaredMethod("getTargetStore");
        method.setAccessible(true);


        Integer result = (Integer) method.invoke(engine);
        assertEquals(1000, result.intValue());
    }
}
