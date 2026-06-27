package match3;

import com.badlogic.gdx.ApplicationAdapter;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.utils.ScreenUtils;

/**
 * Základná trieda aplikácie, ktorá sa používa ako vstupný bod pre všetky platformy.
 */
public class Match3Game extends ApplicationAdapter {
    private SpriteBatch batch;
    private Texture image;

    // Inicializuje grafické zdroje pri spustení aplikácie
    @Override
    public void create() {
        batch = new SpriteBatch();
        image = new Texture("libgdx.png");
    }

    // Vykreslí pozadie a obrázok každý snímok
    @Override
    public void render() {
        ScreenUtils.clear(0.15f, 0.15f, 0.2f, 1f);
        batch.begin();
        batch.draw(image, 140, 210);
        batch.end();
    }

    // Uvoľní grafické zdroje pri ukončení aplikácie
    @Override
    public void dispose() {
        batch.dispose();
        image.dispose();
    }
}
