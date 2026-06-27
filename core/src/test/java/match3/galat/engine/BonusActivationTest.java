package match3.galat.engine;

import org.junit.Test;
import static org.junit.Assert.*;
/**
 * BonusActivationTest – testy aktivácie bonusov.
 * Overuje správne zničenie oblasti pri bombe, riadku a stĺpci.
 */
public class BonusActivationTest {

    @Test
    public void testBombBonusDestroys3x3Area() {
        Board board = new Board(5, 5);
        BombBonus bomb = new BombBonus(GemType.RUBY);
        Pos center = new Pos(2, 2);

        // naplníme okolie
        for (int dr = -1; dr <= 1; dr++) {
            for (int dc = -1; dc <= 1; dc++) {
                board.set(center.r + dr, center.c + dc, new Gem(GemType.RUBY));
            }
        }

        bomb.activate(board, center);

        for (int dr = -1; dr <= 1; dr++) {
            for (int dc = -1; dc <= 1; dc++) {
                assertNull(board.get(center.r + dr, center.c + dc));
            }
        }
    }

    @Test
    public void testRowBonusDestroysEntireRow() {
        Board board = new Board(5, 5);
        RowBonus rowBonus = new RowBonus(GemType.AMBER);
        Pos center = new Pos(2, 2);

        for (int c = 0; c < board.cols(); c++) {
            board.set(center.r, c, new Gem(GemType.AMBER));
        }

        rowBonus.activate(board, center);

        for (int c = 0; c < board.cols(); c++) {
            assertNull(board.get(center.r, c));
        }
    }

    @Test
    public void testColumnBonusDestroysEntireColumn() {
        Board board = new Board(5, 5);
        ColumnBonus colBonus = new ColumnBonus(GemType.SAPPHIRE);
        Pos center = new Pos(2, 2);

        for (int r = 0; r < board.rows(); r++) {
            board.set(r, center.c, new Gem(GemType.SAPPHIRE));
        }

        colBonus.activate(board, center);

        for (int r = 0; r < board.rows(); r++) {
            assertNull(board.get(r, center.c));
        }
    }

    @Test
    public void testBombBonusDestroyArea() {
        Board board = new Board(5, 5);
        BombBonus bomb = new BombBonus(GemType.RUBY);
        Pos center = new Pos(2, 2);
        for (int dr = -1; dr <= 1; dr++) {
            for (int dc = -1; dc <= 1; dc++) {
                board.set(center.r + dr, center.c + dc, new Gem(GemType.RUBY));
            }
        }
        bomb.activate(board, center);
        for (int dr = -1; dr <= 1; dr++) {
            for (int dc = -1; dc <= 1; dc++) {
                assertNull(board.get(center.r + dr, center.c + dc));
            }
        }
    }
}
