package match3.gdx;

import com.badlogic.gdx.Input;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.InputAdapter;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.Rectangle;
import match3.galat.engine.*;
import match3.galat.engine.exceptions.InvalidSwapException;
import match3.galat.utils.AutoSaveManager;
import match3.galat.utils.GameLogger;
import match3.galat.utils.Result;

import java.util.EnumMap;
/**
 * Match3Screen – hlavná herná obrazovka.
 * Vykresľuje dosku, spracúva vstupy (kliknutia, klávesy), zobrazuje skóre a ťahy.
 */
public class Match3Screen implements Screen {
    private static final int TILE = 64;
    private static final int GAP = 6;

    private Match3Engine engine;
    private Match3GdxGame game;
    private SpriteBatch batch;
    private ShapeRenderer shapes;
    private BitmapFont font;
    private AutoSaveManager autoSaveManager;
    private Texture bombTexture;
    private Texture rowBonusTexture;
    private Texture columnBonusTexture;
    private Rectangle shuffleButtonBounds;

    private final EnumMap<GemType, Texture> textures = new EnumMap<>(GemType.class);

    private Pos selected;
    private int offsetX;
    private int offsetY;

    public Match3Screen() {
        Levels levels = new Levels();
        this.engine = new Match3Engine(levels.mediumLevel());
    }

    public Match3Screen(Match3GdxGame game, GameConfig config) {
        this.game = game;
        this.engine = new Match3Engine(config);
    }

    @Override
    public void show() {
        System.out.println("Match3Screen show() started");
        batch = new SpriteBatch();
        shapes = new ShapeRenderer();
        font = new BitmapFont();

        loadTexturesWithFallback();
        loadBonusTextures();
        recalcOffsets();

        // Tlačidlo SHUFFLE – obdĺžnik v ľavom hornom rohu
        shuffleButtonBounds = new Rectangle(20, Gdx.graphics.getHeight() - 80, 120, 40);

        engine.addListener(event -> {
            System.out.println("Observer: " + event.getType() +
                " Score: " + event.getScoreValue() +
                " Moves: " + event.getMovesLeft());
        });

        autoSaveManager = new AutoSaveManager(engine, 15);
        autoSaveManager.start();

        Gdx.input.setInputProcessor(new InputAdapter() {
            @Override
            public boolean touchDown(int screenX, int screenY, int pointer, int button) {
                int worldY = Gdx.graphics.getHeight() - screenY;

                // Klik na tlačidlo SHUFFLE
                if (shuffleButtonBounds != null && shuffleButtonBounds.contains(screenX, worldY)) {
                    engine.shuffleBoard();
                    selected = null;
                    return true;
                }

                Pos p = screenToCell(screenX, worldY);
                if (p == null) return false;

                if (selected == null) {
                    selected = p;
                } else {
                    try {
                        Result<Boolean> result = engine.trySwap(selected, p);
                        if (result.isFailure()) {
                            System.out.println("Swap info: " + result.getErrorMessage());
                        }
                    } catch (InvalidSwapException e) {
                        System.out.println("Swap error: " + e.getMessage());
                    } finally {
                        selected = null;
                    }
                }
                return true;
            }
        });

        shuffleButtonBounds = new Rectangle(20, 60, 120, 40);
    }
    /**
     * Načíta textúry pre bonusy.
     */
    private void loadBonusTextures() {
        bombTexture = loadTexture("bomb.png");
        rowBonusTexture = loadTexture("horizontalbomb.png");
        columnBonusTexture = loadTexture("vertikalbomb.png");
    }
    /**
     * Načíta textúru zo súboru.
     */

    private Texture loadTexture(String fileName) {
        if (Gdx.files.internal(fileName).exists()) {
            return new Texture(fileName);
        } else {
            return null;
        }
    }
    /**
     * Prepočíta posun dosky podľa veľkosti okna.
     */
    private void recalcOffsets() {
        int w = engine.getBoard().cols() * TILE + (engine.getBoard().cols() - 1) * GAP;
        int h = engine.getBoard().rows() * TILE + (engine.getBoard().rows() - 1) * GAP;
        offsetX = Math.max(20, (Gdx.graphics.getWidth() - w) / 2);
        offsetY = Math.max(20, (Gdx.graphics.getHeight() - h) / 2 - 40);
    }
    /**
     * Prevedie obrazovkové súradnice na pozíciu v doske.
     */

    private Pos screenToCell(int x, int y) {
        int cols = engine.getBoard().cols();
        int rows = engine.getBoard().rows();
        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                int px = offsetX + c * (TILE + GAP);
                int py = offsetY + r * (TILE + GAP);
                if (x >= px && x < px + TILE && y >= py && y < py + TILE) {
                    return new Pos(r, c);
                }
            }
        }
        return null;
    }

    @Override
    public void render(float delta) {
        Gdx.gl.glClearColor(0.08f, 0.08f, 0.10f, 1f);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        Board b = engine.getBoard();
        batch.begin();

        for (int r = 0; r < b.rows(); r++) {
            for (int c = 0; c < b.cols(); c++) {
                Gem g = b.get(r, c);
                if (g == null) continue;

                int x = offsetX + c * (TILE + GAP);
                int y = offsetY + r * (TILE + GAP);
                Texture t = null;

                if (g instanceof BombBonus) {
                    t = bombTexture;
                } else if (g instanceof RowBonus) {
                    t = rowBonusTexture;
                } else if (g instanceof ColumnBonus) {
                    t = columnBonusTexture;
                } else {
                    t = textures.get(g.getType());
                }

                if (t != null) {
                    batch.draw(t, x, y, TILE, TILE);
                } else {
                    Pixmap pm = new Pixmap(TILE, TILE, Pixmap.Format.RGBA8888);
                    Color color;
                    if (g instanceof BombBonus) {
                        color = Color.RED;
                    } else if (g instanceof RowBonus) {
                        color = Color.BLUE;
                    } else if (g instanceof ColumnBonus) {
                        color = Color.GREEN;
                    } else {
                        color = colorFor(g.getType());
                    }
                    pm.setColor(color);
                    pm.fillRectangle(0, 0, TILE, TILE);
                    pm.setColor(Color.BLACK);
                    pm.drawRectangle(0, 0, TILE, TILE);
                    Texture fallback = new Texture(pm);
                    batch.draw(fallback, x, y, TILE, TILE);
                    fallback.dispose();
                    pm.dispose();
                }
            }
        }

        font.draw(batch, "Steps " + engine.getMovesLeft(), 20, Gdx.graphics.getHeight() - 20);
        font.draw(batch, engine.getGoal().status(engine), 20, Gdx.graphics.getHeight() - 45);
        if (engine.isWin()) {
            font.draw(batch, "YOU WIN!", 20, Gdx.graphics.getHeight() - 75);
        } else if (engine.isLose()) {
            font.draw(batch, "YOU LOSE!", 20, Gdx.graphics.getHeight() - 75);
        }
        batch.end();

        // Vykreslenie tlačidla SHUFFLE
        float mouseX = Gdx.input.getX();
        float mouseY = Gdx.graphics.getHeight() - Gdx.input.getY();
        shapes.begin(ShapeRenderer.ShapeType.Filled);
        if (shuffleButtonBounds != null) {
            if (shuffleButtonBounds.contains(mouseX, mouseY)) {
                shapes.setColor(Color.LIGHT_GRAY);
            } else {
                shapes.setColor(Color.DARK_GRAY);
            }
            shapes.rect(shuffleButtonBounds.x, shuffleButtonBounds.y, shuffleButtonBounds.width, shuffleButtonBounds.height);
        }
        shapes.end();

        if (shuffleButtonBounds != null) {
            batch.begin();
            font.draw(batch, "SHUFFLE", shuffleButtonBounds.x + 20, shuffleButtonBounds.y + 25);
            batch.end();
        }

        if (selected != null) {
            int x = offsetX + selected.c * (TILE + GAP);
            int y = offsetY + selected.r * (TILE + GAP);
            shapes.begin(ShapeRenderer.ShapeType.Line);
            shapes.setColor(Color.GOLD);
            shapes.rect(x - 2, y - 2, TILE + 4, TILE + 4);
            shapes.end();
        }

        if (Gdx.input.isKeyJustPressed(Input.Keys.U)) {
            engine.undo();
        }
        if (Gdx.input.isKeyJustPressed(Input.Keys.R)) {
            engine.shuffleBoard();
            selected = null;
            GameLogger.info("Board shuffled by R key");
        }
        if (Gdx.input.isKeyPressed(Input.Keys.ESCAPE)) {
            game.setScreen(new MenuScreen(game));
        }
    }
    /**
     * Načíta textúry drahokamov alebo vytvorí fallback.
     */
    private void loadTexturesWithFallback() {
        for (GemType type : GemType.values()) {
            String file = type.getTextureFile();
            if (Gdx.files.internal(file).exists()) {
                textures.put(type, new Texture(file));
            } else {
                textures.put(type, makeFallbackTexture(type));
            }
        }
    }
    /**
     * Vytvorí fallback textúru (farebný obdĺžnik).
     */
    private Texture makeFallbackTexture(GemType type) {
        Pixmap pm = new Pixmap(64, 64, Pixmap.Format.RGBA8888);
        pm.setColor(colorFor(type));
        pm.fillRectangle(0, 0, 64, 64);
        pm.setColor(Color.BLACK);
        pm.drawRectangle(0, 0, 64, 64);
        Texture t = new Texture(pm);
        pm.dispose();
        return t;
    }
    /**
     * Vráti farbu pre daný typ drahokamu.
     */
    private Color colorFor(GemType t) {
        if (t == GemType.RUBY) return Color.RED;
        if (t == GemType.AMBER) return Color.ORANGE;
        if (t == GemType.CRYSTAL) return Color.LIGHT_GRAY;
        if (t == GemType.AMETHYST) return Color.PURPLE;
        if (t == GemType.SAPPHIRE) return Color.BLUE;
        if (t == GemType.EMERALD) return Color.GREEN;
        if (t == GemType.DIAMOND) return Color.WHITE;
        return Color.GRAY;
    }

    @Override
    public void resize(int width, int height) {
        recalcOffsets();
        if (shuffleButtonBounds != null) {
            shuffleButtonBounds.setPosition(20, Gdx.graphics.getHeight() - 80);
            shuffleButtonBounds.setPosition(20, 60);
        }
    }

    @Override public void pause() {}
    @Override public void resume() {}
    @Override public void hide() {}

    @Override
    public void dispose() {
        batch.dispose();
        shapes.dispose();
        font.dispose();
        for (Texture t : textures.values()) t.dispose();
        if (bombTexture != null) bombTexture.dispose();
        if (rowBonusTexture != null) rowBonusTexture.dispose();
        if (columnBonusTexture != null) columnBonusTexture.dispose();
        if (autoSaveManager != null) autoSaveManager.stop();
    }

    public Match3Engine getEngine() {
        return engine;
    }
}
