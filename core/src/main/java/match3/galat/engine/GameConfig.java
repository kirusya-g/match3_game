package match3.galat.engine;

import java.util.List;

/**
 * Konfigurácia hry obsahujúca všetky parametre potrebné na spustenie úrovne.
 */
public class GameConfig {
    public final int rows;
    public final int cols;
    public final int maxMoves;
    public final List<GemType> allowedTypes;
    public final Goal goal;

    // Inicializuje konfiguráciu hry so všetkými parametrami
    public GameConfig(int rows, int cols, int maxMoves, List<GemType> allowedTypes, Goal goal) {
        this.rows = rows;
        this.cols = cols;
        this.maxMoves = maxMoves;
        this.allowedTypes = allowedTypes;
        this.goal = goal;
    }
}
