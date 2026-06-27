package match3.galat.utils;

import java.util.logging.Logger;
import java.util.logging.FileHandler;
import java.util.logging.SimpleFormatter;
import java.util.logging.Level;
/**
 * GameLogger – logovanie hry do konzoly a súboru game.log.
 */
public class GameLogger {
    public static final Logger logger = Logger.getLogger("Match3Game");

    static {
        try {
           FileHandler fh = new FileHandler("game.log", true);
           fh.setFormatter(new SimpleFormatter());
           logger.addHandler(fh);
           logger.setLevel(Level.ALL);
        } catch (Exception e) {
            System.err.println("GameLogger init failed: " + e.getMessage());
        }
    }

    public static void info(String msg) {
        logger.info(msg);
    }
    public static void warning(String msg) {
        logger.warning(msg);
    }
    public static void debug(String msg) {
        logger.fine(msg);
    }
    public static void error(String msg) {
        logger.severe(msg);
    }
}
