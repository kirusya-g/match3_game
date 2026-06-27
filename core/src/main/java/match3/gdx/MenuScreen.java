package match3.gdx;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.utils.viewport.ScreenViewport;
import match3.galat.engine.GameConfig;
import match3.galat.engine.LevelFactory;
import match3.galat.engine.memento.GameSnapshot;
import match3.galat.utils.AutoSaveManager;
/**
 * MenuScreen – hlavné menu hry.
 * Umožňuje výber obtiažnosti (easy, medium, hard) a načítanie autosave.
 */
public class MenuScreen implements Screen {
    private Match3GdxGame game;
    private Stage stage;
    private BitmapFont font;
    private SpriteBatch batch;
    private final LevelFactory levelFactory = new LevelFactory();

    public MenuScreen(Match3GdxGame game) {
        this.game = game;
        this.batch = new SpriteBatch();
        this.font = new BitmapFont();
        this.font.getData().setScale(1.5f);
        this.stage = new Stage(new ScreenViewport());
        Gdx.input.setInputProcessor(stage);
        createUI();
    }
    /**
     * Vytvorí užívateľské rozhranie (tlačidlá).
     */
    private void createUI() {
        Table table = new Table();
        table.setFillParent(true);
        stage.addActor(table);

        Label titleLabel = new Label("MATCH 3 GAME", new Label.LabelStyle(font, Color.WHITE));
        table.add(titleLabel).padBottom(40).row();

        TextButton easyButton = createButton("EASY");
        TextButton mediumButton = createButton("MEDIUM");
        TextButton hardButton = createButton("HARD");
        TextButton loadButton = createButton("LOAD AUTOSAVE");

        table.add(easyButton).width(200).height(60).pad(10).row();
        table.add(mediumButton).width(200).height(60).pad(10).row();
        table.add(hardButton).width(200).height(60).pad(10).row();
        table.add(loadButton).width(200).height(60).pad(10).row();
// Spustí ľahkú úroveň
        easyButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                GameConfig config = levelFactory.createLevel("easy");
                game.setScreen(new Match3Screen(game, config));
            }
        });
// Spustí strednú úroveň
        mediumButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                GameConfig config = levelFactory.createLevel("medium");
                game.setScreen(new Match3Screen(game, config));
            }
        });
        // Spustí ťažkú úroveň
        hardButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                GameConfig config = levelFactory.createLevel("hard");
                game.setScreen(new Match3Screen(game, config));
            }
        });
// Načíta automaticky uloženú hru
        loadButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                GameSnapshot snapshot = AutoSaveManager.loadSnapshot();
                if (snapshot == null) {
                    System.out.println("No autosave found");
                    return;
                }
                GameConfig tempConfig = levelFactory.createLevel("easy");
                Match3Screen screen = new Match3Screen(game, tempConfig);
                screen.getEngine().restoreFromSnapshot(snapshot);
                game.setScreen(screen);
                System.out.println("Autosave loaded successfully");
            }
        });
    }
    /**
     * Vytvorí tlačidlo s textom.
     */

    private TextButton createButton(String text) {
        TextButton.TextButtonStyle style = new TextButton.TextButtonStyle();
        style.fontColor = Color.WHITE;
        style.font = font;
        return new TextButton(text, style);
    }

    @Override
    public void show() {}

    @Override
    public void render(float delta) {
        Gdx.gl.glClearColor(0.1f, 0.1f, 0.2f, 1);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);
        stage.act(delta);
        stage.draw();
    }

    @Override
    public void resize(int width, int height) {
        stage.getViewport().update(width, height, true);
    }

    @Override
    public void pause() {}
    @Override
    public void resume() {}
    @Override
    public void hide() {}

    @Override
    public void dispose() {
        stage.dispose();
        font.dispose();
        batch.dispose();
    }
}
