package match3.galat.utils;

import org.junit.Test;
import static org.junit.Assert.*;
/**
 * GameLoggerTest – testy pre logovací systém.
 * Overuje, že logovacie metódy nevyhadzujú výnimky pre rôzne vstupy.
 */
public class GameLoggerTest {

    @Test
    public void testInfoLoggingDoesNotThrow() {
        try {
            GameLogger.info("Test info message");
            assertTrue(true);
        } catch (Exception e) {
            fail("GameLogger.info threw exception: " + e.getMessage());
        }
    }

    @Test
    public void testDebugLoggingDoesNotThrow() {
        try {
            GameLogger.debug("Test debug message");
            assertTrue(true);
        } catch (Exception e) {
            fail("GameLogger.debug threw exception: " + e.getMessage());
        }
    }

    @Test
    public void testWarningLoggingDoesNotThrow() {
        try {
            GameLogger.warning("Test warning message");
            assertTrue(true);
        } catch (Exception e) {
            fail("GameLogger.warning threw exception: " + e.getMessage());
        }
    }

    @Test
    public void testErrorLoggingDoesNotThrow() {
        try {
            GameLogger.error("Test error message");
            assertTrue(true);
        } catch (Exception e) {
            fail("GameLogger.error threw exception: " + e.getMessage());
        }
    }

    @Test
    public void testMultipleLogCalls() {
        try {
            GameLogger.info("Message 1");
            GameLogger.debug("Message 2");
            GameLogger.warning("Message 3");
            GameLogger.error("Message 4");
            assertTrue(true);
        } catch (Exception e) {
            fail("Multiple log calls failed: " + e.getMessage());
        }
    }

    @Test
    public void testNullMessage() {
        try {
            GameLogger.info(null);
            GameLogger.debug(null);
            GameLogger.warning(null);
            GameLogger.error(null);
            assertTrue(true);
        } catch (Exception e) {
            fail("Null message caused exception: " + e.getMessage());
        }
    }

    @Test
    public void testEmptyMessage() {
        try {
            GameLogger.info("");
            GameLogger.debug("");
            GameLogger.warning("");
            GameLogger.error("");
            assertTrue(true);
        } catch (Exception e) {
            fail("Empty message caused exception: " + e.getMessage());
        }
    }
}
