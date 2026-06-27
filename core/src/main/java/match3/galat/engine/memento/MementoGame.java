package match3.galat.engine.memento;

import match3.galat.engine.Board;
import match3.galat.engine.Gem;
import match3.galat.engine.GemType;

import java.util.EnumMap;
import java.util.Map;
//MementoGame – ukladá kompletný stav hry pre funkciu undo.
public class MementoGame {
    private final Gem [][] boardSnapshot;
    private final int score;
    private final int movesLeft;
    private final Map<GemType, Integer> collected;

    public MementoGame(Board board, int score, int movesLeft, Map<GemType, Integer> collected) {
        this.boardSnapshot = new Gem[board.rows()][board.cols()];

        for (int r = 0; r < board.rows(); r++) {
            for (int c = 0; c < board.cols(); c++) {
                Gem g = board.get(r, c);
                if (g != null) {
                    this.boardSnapshot[r][c] = new Gem(g.getType());
                } else {
                    this.boardSnapshot[r][c] = null;
                }
            }
        }
        this.score = score;
        this.movesLeft = movesLeft;
        this.collected = new EnumMap<>(collected);
    }
    //Vráti uloženú kópiu dosky
    public Gem[][] getBoardSnapshot() {
        return boardSnapshot;
    }
    //Vráti uložené skóre
    public int getScore() {
        return score;
    }
    //Vráti uložený počet ťahov
    public int getMovesLeft() {
        return movesLeft;
    }
    //Vráti uloženú mapu zozbieraných drahokamov
    public Map<GemType, Integer> getCollected() {
        return collected;
    }
}
