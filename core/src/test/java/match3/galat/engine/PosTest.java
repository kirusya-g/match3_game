package match3.galat.engine;

import org.junit.Test;
import static org.junit.Assert.*;
/**
 * PosTest – testy pre triedu Pos (pozícia na doske).
 * Overuje vytvorenie, rovnosť a hash kód.
 */
public class PosTest {

    @Test
    public void testPosCreation() {
        Pos pos = new Pos(3, 5);
        assertEquals(3, pos.r);
        assertEquals(5, pos.c);
    }

    @Test
    public void testPosEquality() {
        Pos pos1 = new Pos(2, 2);
        Pos pos2 = new Pos(2, 2);
        Pos pos3 = new Pos(3, 3);

        assertEquals(pos1, pos2);
        assertNotEquals(pos1, pos3);
    }

    @Test
    public void testPosHashCode() {
        Pos pos1 = new Pos(1, 2);
        Pos pos2 = new Pos(1, 2);
        assertEquals(pos1.hashCode(), pos2.hashCode());
    }
}
