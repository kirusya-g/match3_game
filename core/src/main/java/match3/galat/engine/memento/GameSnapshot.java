package match3.galat.engine.memento;

import match3.galat.engine.Board;
import match3.galat.engine.Gem;
import match3.galat.engine.GemType;

import java.io.Serializable;
import java.util.Map;
import java.util.EnumMap;
/**
 * GameSnapshot – snímok stavu hry (autosave).
 */
public class GameSnapshot implements Serializable {
    private static final long serialVersionUID = 1L;

    private final GemType [][] boardTypes;
    private final int score;
    private final int movesLeft;
    private final Map<GemType, Integer> collected;

    public GameSnapshot(Board board, int score, int movesLeft, Map<GemType, Integer> collected) {
        this.boardTypes = new GemType[board.rows()][board.cols()];
        for (int r = 0; r < board.rows(); r++){
            for (int c = 0; c < board.cols(); c++){
                Gem g = board.get(r, c);
                boardTypes[r][c] = g != null ? g.getType() : null;
            }
        }
        this.score = score;
        this.movesLeft = movesLeft;
        this.collected = collected;
    }

    public GemType[][] getBoardTypes() {
        return boardTypes;
    }

    public int getScore() {
        return score;
    }
    public int getMovesLeft() {
        return movesLeft;
    }
    public Map<GemType, Integer> getCollected() {
        return collected;
    }
}
