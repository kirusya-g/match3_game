package match3.galat.engine;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;
import java.util.List;
/**
 * LevelsTest – testy pre generovanie úrovní.
 * Overuje vytváranie ľahkých, stredných a ťažkých úrovní,
 * ako aj generovanie náhodných cieľov a povolených typov.
 */

public class LevelsTest {
    private Levels levels = new Levels();

    @Test
    public void testEasyLevel() {
        GameConfig config = levels.easyLevel();
        assertNotNull(config);
        assertTrue(config.rows >= 5 && config.rows <= 6);
        assertTrue(config.cols >= 5 && config.cols <= 6);
        assertTrue(config.maxMoves >= 25 && config.maxMoves <= 34);
    }

    @Test
    public void testMediumLevel() {
        GameConfig config = levels.mediumLevel();
        assertNotNull(config);
        assertTrue(config.rows >= 6 && config.rows <= 7);
        assertTrue(config.cols >= 6 && config.cols <= 7);
    }

    @Test
    public void testHardLevel() {
        GameConfig config = levels.hardLevel();
        assertNotNull(config);
        assertTrue(config.rows >= 7 && config.rows <= 8);
        assertTrue(config.cols >= 7 && config.cols <= 8);
    }

    @Test
    public void testGenerateRandomCollectGoals() {
        Map<GemType, Integer> goals = levels.generateRandomCollectGoals(1, 3);
        assertNotNull(goals);
        assertTrue(goals.size() >= 1 && goals.size() <= 3);
        for (int count : goals.values()) {
            assertTrue(count >= 3 && count <= 12);
        }
    }

    @Test
    public void testGenerateRandomAllowedTypesWithGoals() {
        // Nepriamo otestujeme, že vygenerovaný level obsahuje všetky ciele
        GameConfig config = levels.hardLevel();
        Map<GemType, Integer> goals = ((CollectGoal) ((AllOfGoal) config.goal).getGoals().get(1)).getRequired();

        for (GemType goalType : goals.keySet()) {
            assertTrue("Level should contain goal type: " + goalType,
                config.allowedTypes.contains(goalType));
        }
    }
}
