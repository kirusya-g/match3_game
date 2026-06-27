package match3.galat.engine;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;
/**
 * ScoreGoalTest – testy pre skórovací cieľ.
 */
public class ScoreGoalTest {

    @Test
    public void testDescription() {
        ScoreGoal goal = new ScoreGoal(500);
        assertEquals("Score >= 500", goal.description());
    }

    @Test
    public void testIsSatisfied() {
        ScoreGoal goal = new ScoreGoal(100);
        GameConfig config = new GameConfig(6, 6, 20, Arrays.asList(GemType.RUBY), goal);
        Match3Engine engine = new Match3Engine(config);
        assertFalse(goal.isSatisfied(engine));
    }

    @Test
    public void testStatus() {
        ScoreGoal goal = new ScoreGoal(800);
        GameConfig config = new GameConfig(6, 6, 20, Arrays.asList(GemType.RUBY), goal);
        Match3Engine engine = new Match3Engine(config);
        String status = goal.status(engine);
        assertTrue(status.contains("Score:"));
        assertTrue(status.contains("800"));
    }
}
