package match3.galat.engine;

import java.util.Objects;

/**
 * Pozícia bunky na hracej doske definovaná riadkom a stĺpcom.
 */
public class Pos {
    public final int r;
    public final int c;

    // Vytvorí pozíciu so zadaným riadkom a stĺpcom
    public Pos(int r, int c) {
        this.r = r;
        this.c = c;
    }

    // Porovná dve pozície podľa riadku a stĺpca
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Pos)) return false;
        Pos pos = (Pos) o;
        return r == pos.r && c == pos.c;
    }

    // Vráti hash kód pozície
    @Override
    public int hashCode() {
        return Objects.hash(r, c);
    }
}
