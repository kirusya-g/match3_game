package match3.gdx;

import com.badlogic.gdx.Game;
import match3.gdx.Match3GdxGame;

/**
 * Hlavná trieda hry, ktorá inicializuje aplikáciu a spúšťa úvodnú obrazovku.
 */
public class Match3GdxGame extends Game {

    // Spustí hru a nastaví úvodnú menu obrazovku
    @Override
    public void create() {
        System.out.println("Game started");
        setScreen(new MenuScreen(this));
    }
}
