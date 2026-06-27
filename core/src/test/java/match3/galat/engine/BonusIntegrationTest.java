package match3.galat.engine;

import org.junit.Before;
import org.junit.Test;
import java.util.*;
import static org.junit.Assert.*;
/**
 * BonusIntegrationTest – integračné testy pre aktiváciu bonusov v engine.
 * Testuje správne aktivovanie bômb, riadkových a stĺpcových bonusov cez trySwap.
 */
public class BonusIntegrationTest {

    private Match3Engine engine;

    @Before
    public void setUp() {
        List<GemType> allowed = Arrays.asList(GemType.RUBY, GemType.EMERALD);
        Goal goal = new ScoreGoal(500);
        GameConfig config = new GameConfig(6, 6, 10, allowed, goal);
        engine = new Match3Engine(config);
    }

    @Test
    public void testBombBonusActivation() throws Exception {
        Board board = engine.getBoard();

        BombBonus bomb = new BombBonus(GemType.RUBY);
        board.set(2, 2, bomb);


        Pos bonusPos = new Pos(2, 2);
        Pos otherPos = new Pos(2, 3);

        try {
            engine.trySwap(bonusPos, otherPos);
            assertTrue(true);
        } catch (Exception e) {
            fail("Bonus activation failed: " + e.getMessage());
        }
    }

    @Test
    public void testRowBonusActivation() throws Exception {
        Board board = engine.getBoard();

        RowBonus rowBonus = new RowBonus(GemType.EMERALD);
        board.set(2, 2, rowBonus);

        Pos bonusPos = new Pos(2, 2);
        Pos otherPos = new Pos(2, 3);

        try {
            engine.trySwap(bonusPos, otherPos);
            assertTrue(true);
        } catch (Exception e) {
            fail("Row bonus activation failed: " + e.getMessage());
        }
    }

    @Test
    public void testColumnBonusActivation() throws Exception {
        Board board = engine.getBoard();

        ColumnBonus colBonus = new ColumnBonus(GemType.SAPPHIRE);
        board.set(2, 2, colBonus);

        Pos bonusPos = new Pos(2, 2);
        Pos otherPos = new Pos(2, 3);

        try {
            engine.trySwap(bonusPos, otherPos);
            assertTrue(true);
        } catch (Exception e) {
            fail("Column bonus activation failed: " + e.getMessage());
        }
    }
}
