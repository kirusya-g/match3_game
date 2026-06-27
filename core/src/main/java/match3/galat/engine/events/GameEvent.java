package match3.galat.engine.events;

import match3.galat.engine.GemType;
import java.util.Map;
/**
 * GameEvent – rozhranie pre herné udalosti (zmena skóre, ťahov, koniec hry).
 */
public interface GameEvent {
    GameEventType getType();
    int getScoreValue();
    int getMovesLeft();
    Map<GemType, Integer> getCollectedGems();
    boolean isWin();
    boolean isLose();
}
