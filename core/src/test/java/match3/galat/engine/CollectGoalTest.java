package match3.galat.engine;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;
/**
 * CollectGoalTest – testy pre zberné ciele.
 */
public class CollectGoalTest {

    @Test
    public void testDescription() {
        Map<GemType, Integer> required = new EnumMap<>(GemType.class);
        required.put(GemType.RUBY, 10);
        required.put(GemType.SAPPHIRE, 5);
        CollectGoal goal = new CollectGoal(required);
        String desc = goal.description();
        assertTrue(desc.contains("RUBY x10"));
        assertTrue(desc.contains("SAPPHIRE x5"));
    }

    @Test
    public void testStatus() {
        Map<GemType, Integer> required = new EnumMap<>(GemType.class);
        required.put(GemType.RUBY, 10);
        CollectGoal goal = new CollectGoal(required);
        GameConfig config = new GameConfig(6, 6, 20, Arrays.asList(GemType.RUBY), goal);
        Match3Engine engine = new Match3Engine(config);
        String status = goal.status(engine);
        assertTrue(status.contains("RUBY 0/10"));
    }

    @Test
    public void testIsSatisfiedInitiallyFalse() {
        Map<GemType, Integer> required = new EnumMap<>(GemType.class);
        required.put(GemType.DIAMOND, 1);
        CollectGoal goal = new CollectGoal(required);
        GameConfig config = new GameConfig(6, 6, 20, Arrays.asList(GemType.DIAMOND), goal);
        Match3Engine engine = new Match3Engine(config);
        assertFalse(goal.isSatisfied(engine));
    }
}
