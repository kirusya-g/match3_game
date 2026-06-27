package match3.galat.engine;

import org.junit.Test;
import java.util.*;
import static org.junit.Assert.*;
/**
 * AllOfGoalCompleteTest – testy pre kombinované ciele (ScoreGoal + CollectGoal).
 */
public class AllOfGoalCompleteTest {

    @Test
    public void testAllOfGoalWithMultipleGoals() {
        List<Goal> goals = Arrays.asList(
            new ScoreGoal(100),
            new CollectGoal(Collections.singletonMap(GemType.RUBY, 5))
        );
        AllOfGoal allGoal = new AllOfGoal(goals);

        assertEquals(2, allGoal.getGoals().size());
        assertTrue(allGoal.description().contains("AND"));
    }

    @Test
    public void testAllOfGoalStatus() {
        List<Goal> goals = Arrays.asList(new ScoreGoal(100));
        AllOfGoal allGoal = new AllOfGoal(goals);

        List<GemType> allowed = Arrays.asList(GemType.RUBY);
        GameConfig config = new GameConfig(6, 6, 10, allowed, allGoal);
        Match3Engine engine = new Match3Engine(config);

        String status = allGoal.status(engine);
        assertNotNull(status);
        assertTrue(status.contains("Score") || status.contains("|"));
    }
}
