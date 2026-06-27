package match3.galat.engine;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;
/**
 * GemTypeTest – testy pre typy drahokamov.
 */
public class GemTypeTest {

    @Test
    public void testPoints() {
        assertEquals(10, GemType.RUBY.getPoints());
        assertEquals(30, GemType.SAPPHIRE.getPoints());
        assertEquals(50, GemType.DIAMOND.getPoints());
    }

    @Test
    public void testRandomOf() {
        List<GemType> types = Arrays.asList(GemType.RUBY, GemType.AMBER);
        Random rnd = new Random();
        GemType random = GemType.randomOf(types, rnd);
        assertTrue(types.contains(random));
    }

    @Test
    public void testTextureFile() {
        assertNotNull(GemType.RUBY.getTextureFile());
        assertTrue(GemType.RUBY.getTextureFile().endsWith(".png"));
    }
}
