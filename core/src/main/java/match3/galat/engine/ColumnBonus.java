package match3.galat.engine;

import com.badlogic.gdx.graphics.Color;

/*
 * ColumnBonus – zničí celý stĺpec.
 */
public class ColumnBonus extends Bonus {

    public ColumnBonus(GemType type) {
        super(type);
    }

    @Override
    public Color getColor() {
        return Color.GREEN;
    }

    @Override
    public void activate(Board board, Pos center) {
        System.out.println("Column Bonus destrouing column " + center.c);
// Zničí všetky riadky v stĺpci center.c
        for (int r = 0; r < board.rows(); r++) {
            board.set(r, center.c, null);
        }
    }
}
