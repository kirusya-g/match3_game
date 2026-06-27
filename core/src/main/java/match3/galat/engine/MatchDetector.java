package match3.galat.engine;

import java.util.AbstractMap;
import java.util.HashSet;
import java.util.Set;

/**
 * Detektor zhôd, ktorý hľadá trojice a dlhšie sekvencie rovnakých drahokamov.
 */
public class MatchDetector {

    public Set<Pos> findAllMatches(Board b) {
        Set<Pos> res = new HashSet<>();

        // horizontálne
        for (int r = 0; r < b.rows(); r++) {
            int run = 1;
            for (int c = 1; c < b.cols(); c++) {
                if (sameType(b.get(r, c), b.get(r, c - 1))) {
                    run++;
                } else {
                    if (run >= 3) {
                        for (int i = 0; i < run; i++) {
                            res.add(new Pos(r, c - 1 - i));
                        }
                    }
                    run = 1;
                }
            }
            if (run >= 3) {
                for (int i = 0; i < run; i++) {
                    res.add(new Pos(r, b.cols() - 1 - i));
                }
            }
        }

        // vertikálne
        for (int c = 0; c < b.cols(); c++) {
            int run = 1;
            for (int r = 1; r < b.rows(); r++) {
                if (sameType(b.get(r, c), b.get(r - 1, c))) {
                    run++;
                } else {
                    if (run >= 3) {
                        for (int i = 0; i < run; i++) {
                            res.add(new Pos(r - 1 - i, c));
                        }
                    }
                    run = 1;
                }
            }
            if (run >= 3) {
                for (int i = 0; i < run; i++) {
                    res.add(new Pos(b.rows() - 1 - i, c));
                }
            }
        }
        return res;
    }

//Nájde pozíciu bonusu (4 alebo viac rovnakých drahokamov v rade)
public AbstractMap.SimpleEntry<Pos, String> findBonusPosition(Board board) {
    System.out.println("findBonusPosition called");

    // horizontálne
    for (int row = 0; row < board.rows(); row++) {
        int cnt = 1;
        for (int col = 1; col < board.cols(); col++) {
            Gem current = board.get(row, col);
            Gem previous = board.get(row, col - 1);

            // IGNORUJEME BONUSY – počítame len obyčajné drahokamy
            boolean bothAreNormalGems = (current != null && previous != null &&
                !(current instanceof Bonus) && !(previous instanceof Bonus));

            if (bothAreNormalGems && sameType(current, previous)) {
                cnt++;
            } else {
                if (cnt >= 4) {
                    if (cnt >= 5) {
                        return new AbstractMap.SimpleEntry<>(new Pos(row, col - 2), "BOMB");
                    } else {
                        return new AbstractMap.SimpleEntry<>(new Pos(row, col - 2), "ROW");
                    }
                }
                cnt = 1;
            }
        }
        if (cnt >= 4) {
            if (cnt >= 5) {
                return new AbstractMap.SimpleEntry<>(new Pos(row, board.cols() - 2), "BOMB");
            } else {
                return new AbstractMap.SimpleEntry<>(new Pos(row, board.cols() - 2), "ROW");
            }
        }
    }

    // vertikálne
    for (int col = 0; col < board.cols(); col++) {
        int cnt = 1;
        for (int row = 1; row < board.rows(); row++) {
            Gem current = board.get(row, col);
            Gem previous = board.get(row - 1, col);

            boolean bothAreNormalGems = (current != null && previous != null &&
                !(current instanceof Bonus) && !(previous instanceof Bonus));

            if (bothAreNormalGems && sameType(current, previous)) {
                cnt++;
            } else {
                if (cnt >= 4) {
                    if (cnt >= 5) {
                        return new AbstractMap.SimpleEntry<>(new Pos(row - 2, col), "BOMB");
                    } else {
                        return new AbstractMap.SimpleEntry<>(new Pos(row - 2, col), "COLUMN");
                    }
                }
                cnt = 1;
            }
        }
        if (cnt >= 4) {
            if (cnt >= 5) {
                return new AbstractMap.SimpleEntry<>(new Pos(board.rows() - 2, col), "BOMB");
            } else {
                return new AbstractMap.SimpleEntry<>(new Pos(board.rows() - 2, col), "COLUMN");
            }
        }
    }
    return null;
}

    private boolean sameType(Gem a, Gem b) {
        if (a == null || b == null) return false;
        if (a instanceof Bonus || b instanceof Bonus) return false;
        return a.getType() == b.getType();
    }

//Nájde L-tvarovaný bonus
    public Pos findLShapedBonus(Board board) {
        for (int r = 0; r < board.rows(); r++) {
            for (int c = 0; c < board.cols(); c++) {
                Gem center = board.get(r, c);
                if (center == null) continue;

                if (c >= 2 && r >= 2) {
                    if (sameType(board.get(r, c - 1), center) &&
                        sameType(board.get(r, c - 2), center) &&
                        sameType(board.get(r - 1, c), center) &&
                        sameType(board.get(r - 2, c), center)) {
                        return new Pos(r, c);
                    }
                }

                if (c >= 2 && r + 2 < board.rows()) {
                    if (sameType(board.get(r, c - 1), center) &&
                        sameType(board.get(r, c - 2), center) &&
                        sameType(board.get(r + 1, c), center) &&
                        sameType(board.get(r + 2, c), center)) {
                        return new Pos(r, c);
                    }
                }
                if (c + 2 < board.cols() && r >= 2) {
                    if (sameType(board.get(r, c + 1), center) &&
                        sameType(board.get(r, c + 2), center) &&
                        sameType(board.get(r + 1, c), center) &&
                        sameType(board.get(r + 2, c), center)) {
                        return new Pos(r, c);
                    }
                }

                if (c + 2 < board.cols() && r + 2 < board.rows()) {
                    if (sameType(board.get(r, c + 1), center) &&
                        sameType(board.get(r, c + 2), center) &&
                        sameType(board.get(r + 1, c), center) &&
                        sameType(board.get(r + 2, c), center)) {
                        return new Pos(r, c);
                    }
                }
            }
        }
        return null;
    }

}
