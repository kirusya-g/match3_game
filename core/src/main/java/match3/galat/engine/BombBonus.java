package match3.galat.engine;

import com.badlogic.gdx.graphics.Color;

/*
 * BombBonus – zničí všetky drahokamy v oblasti 3x3.
 */

public class BombBonus extends Bonus{
    public BombBonus (GemType type) {
        super(type);
    }

    @Override
    public void activate(Board board, Pos center) {
        System.out.println("Bomb destroying 3x3 area at (" + center.r + "," + center.c + ")" );
        for (int dr = -1; dr <= 1; dr++) {
            for (int dc = -1; dc <= 1; dc++) {
                int r = center.r + dr;
                int c = center.c + dc;
                if(board.inBounds(r, c)) {
                     board.set(r, c, null);
                }
            }
        }
    }

    @Override
    public Color getColor() {
        return Color.RED;
    }


}
