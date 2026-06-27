package match3.galat.engine;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;
/**
 * GameConfigTest – testy pre hernú konfiguráciu.
 * Overuje správne vytvorenie konfigurácie hry.
 */
public class GameConfigTest {

    @Test
    public void testGameConfigCreation() {
        List<GemType> allowed = Arrays.asList(GemType.RUBY, GemType.AMBER);
        Goal goal = new ScoreGoal(100);
        GameConfig config = new GameConfig(8, 8, 15, allowed, goal);

        assertEquals(8, config.rows);
        assertEquals(8, config.cols);
        assertEquals(15, config.maxMoves);
        assertEquals(allowed, config.allowedTypes);
        assertEquals(goal, config.goal);
    }
}
