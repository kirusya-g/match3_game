package match3.galat.engine;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;
/**
 * Testy pre AllOfGoal – cieľ, ktorý vyžaduje splnenie všetkých podcieľov
 */
public class AllOfGoalTest {

    @Test
    public void testDescription() {
        List<Goal> goals = Arrays.asList(
            new ScoreGoal(500),
            new ScoreGoal(200)
        );
        AllOfGoal all = new AllOfGoal(goals);
        assertTrue(all.description().contains("AND"));
        assertTrue(all.description().contains("500"));
        assertTrue(all.description().contains("200"));
    }

    @Test
    public void testStatus() {
        List<Goal> goals = Arrays.asList(
            new ScoreGoal(500),
            new ScoreGoal(200)
        );
        AllOfGoal all = new AllOfGoal(goals);
        GameConfig config = new GameConfig(6, 6, 10,
            Arrays.asList(GemType.RUBY), all);
        Match3Engine engine = new Match3Engine(config);
        String status = all.status(engine);
        assertTrue(status.contains("|"));
        assertTrue(status.contains("Score:"));
    }

    @Test
    public void testGetGoals() {
        List<Goal> goals = Arrays.asList(new ScoreGoal(100));
        AllOfGoal all = new AllOfGoal(goals);
        assertEquals(1, all.getGoals().size());
        assertEquals(100, ((ScoreGoal) all.getGoals().get(0)).getTarget());
    }

    @Test
    public void testIsSatisfiedInitiallyFalse() {
        List<Goal> goals = Arrays.asList(new ScoreGoal(10));
        AllOfGoal all = new AllOfGoal(goals);
        GameConfig config = new GameConfig(6, 6, 10,
            Arrays.asList(GemType.RUBY), all);
        Match3Engine engine = new Match3Engine(config);
        assertFalse(all.isSatisfied(engine));
    }

    @Test
    public void testAllOfGoalWithEngine() {
        List<Goal> goals = Arrays.asList(
            new ScoreGoal(100),
            new CollectGoal(Collections.singletonMap(GemType.RUBY, 5))
        );
        AllOfGoal allGoal = new AllOfGoal(goals);

        List<GemType> allowed = Arrays.asList(GemType.RUBY, GemType.EMERALD);
        GameConfig config = new GameConfig(6, 6, 10, allowed, allGoal);
        Match3Engine testEngine = new Match3Engine(config);

        assertFalse(testEngine.isWin());

        String status = allGoal.status(testEngine);
        assertNotNull(status);
        assertTrue(status.contains("Score") || status.contains("AND"));
    }
}
