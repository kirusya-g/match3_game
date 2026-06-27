package match3.galat.engine;

import org.junit.Test;
import static org.junit.Assert.*;
/**
 * BonusTest – testy pre vytváranie bonusov.
 */
public class BonusTest {

    @Test
    public void testBombBonusCreation() {
        BombBonus bomb = new BombBonus(GemType.RUBY);
        assertEquals(GemType.RUBY, bomb.getType());
        assertTrue(bomb instanceof Bonus);
    }

    @Test
    public void testRowBonusCreation() {
        RowBonus row = new RowBonus(GemType.EMERALD);
        assertEquals(GemType.EMERALD, row.getType());
    }

    @Test
    public void testColumnBonusCreation() {
        ColumnBonus col = new ColumnBonus(GemType.SAPPHIRE);
        assertEquals(GemType.SAPPHIRE, col.getType());
    }
}
