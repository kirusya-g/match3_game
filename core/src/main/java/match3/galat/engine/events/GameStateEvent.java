package match3.galat.engine.events;

import match3.galat.engine.GemType;
import java.util.Map;
/**
 * GameStateEvent – niesie aktuálny stav hry pri udalosti.
 */
public class GameStateEvent implements GameEvent {
    private final GameEventType type;
    private final int score;
    private final int movesLeft;
    private final Map<GemType, Integer> collected;
    private final boolean win;
    private final boolean lose;

    public GameStateEvent(GameEventType type, int score, int movesLeft, Map<GemType, Integer> collected, boolean win, boolean lose) {
        this.type = type;
        this.score = score;
        this.movesLeft = movesLeft;
        this.collected = collected;
        this.win = win;
        this.lose = lose;
    }

    @Override
    public GameEventType getType() {
        return null;
    }

    @Override
    public int getScoreValue() {
        return score;
    }

    @Override
    public int getMovesLeft() {
        return movesLeft;
    }

    @Override
    public Map<GemType, Integer> getCollectedGems() {
        return Map.of();
    }

    @Override
    public boolean isWin() {
        return false;
    }

    @Override
    public boolean isLose() {
        return false;
    }
}
