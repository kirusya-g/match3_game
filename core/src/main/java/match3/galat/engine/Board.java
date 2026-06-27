package match3.galat.engine;

import java.util.List;
import java.util.Random;

/**
 Herná doska, ktorá uchováva mriežku drahokamov a poskytuje operácie nad ňou.
 */

public class Board {
    private final int rows;
    private final int cols;
    private final Gem[][] grid;

    // Inicializuje dosku so zadaným počtom riadkov a stĺpcov
    public Board(int rows, int cols) {
        this.rows = rows;
        this.cols = cols;
        this.grid = new Gem[rows][cols];
    }

    // Vráti počet riadkov
    public int rows() {
        return rows;
    }

    // Vráti počet stĺpcov
    public int cols() {
        return cols;
    }

    // Skontroluje či je pozícia v medziach dosky
    public boolean inBounds(int r, int c) {
        return r >= 0 && r < rows && c >= 0 && c < cols;
    }

    // Vráti drahokam na zadanej pozícii
    public Gem get(int r, int c) {
        return grid[r][c];
    }

    // Nastaví drahokam na zadanú pozíciu
    public void set(int r, int c, Gem gem) {
        grid[r][c] = gem;
    }

    // Skontroluje či sú dve pozície susedné
    public boolean areAdjacent(Pos a, Pos b) {
        int dr = Math.abs(a.r - b.r);
        int dc = Math.abs(a.c - b.c);
        return (dr + dc) == 1;
    }

    // Vymení drahokamy na dvoch pozíciách
    public void swap(Pos a, Pos b) {
        Gem tmp = grid[a.r][a.c];
        grid[a.r][a.c] = grid[b.r][b.c];
        grid[b.r][b.c] = tmp;
    }

    // Náhodne vyplní dosku bez počiatočných zhôd
    public void fillRandomNoInitialMatches(List<GemType> allowed, Random rnd) {
        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                grid[r][c] = new Gem(pickAvoidingImmediateMatch(r, c, allowed, rnd));
            }
        }
    }

    // Vyberie typ drahokamu ktorý nevytvorí okamžitú zhodu
    private GemType pickAvoidingImmediateMatch(int r, int c, List<GemType> allowed, Random rnd) {
        for (int tries = 0; tries < 50; tries++) {
            GemType candidate = GemType.randomOf(allowed, rnd);

            if (c >= 2) {
                Gem g1 = grid[r][c - 1];
                Gem g2 = grid[r][c - 2];
                if (g1 != null && g2 != null &&
                    g1.getType() == candidate && g2.getType() == candidate) {
                    continue;
                }
            }

            if (r >= 2) {
                Gem g1Vert = grid[r - 1][c];
                Gem g2Vert = grid[r - 2][c];
                if (g1Vert != null && g2Vert != null &&
                    g1Vert.getType() == candidate && g2Vert.getType() == candidate) {
                    continue;
                }
            }

            return candidate;
        }
        return GemType.randomOf(allowed, rnd);
    }
}
