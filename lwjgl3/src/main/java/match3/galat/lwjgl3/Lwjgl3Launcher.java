package match3.galat.lwjgl3;

import com.badlogic.gdx.backends.lwjgl3.Lwjgl3Application;
import com.badlogic.gdx.backends.lwjgl3.Lwjgl3ApplicationConfiguration;
import match3.gdx.Match3GdxGame;

/**
 * Vstupný bod aplikácie pre desktop platformu pomocou LWJGL3 backendu.
 */
public class Lwjgl3Launcher {
    static {
        System.out.println(System.getProperty("java.version"));
    }
    // Nakonfiguruje a spustí desktopovú aplikáciu s oknom 800x600
    public static void main(String[] args) {

        Lwjgl3ApplicationConfiguration config = new Lwjgl3ApplicationConfiguration();
        config.setTitle("Match3");
        config.setWindowedMode(800, 600);
        config.useVsync(true);
        config.setForegroundFPS(60);

        new Lwjgl3Application(new Match3GdxGame(), config);
    }
}
