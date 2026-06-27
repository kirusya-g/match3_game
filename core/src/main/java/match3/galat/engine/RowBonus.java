package match3.galat.engine;

import com.badlogic.gdx.graphics.Color;
/**
 * RowBonus – zničí celý riadok.
 */
public class RowBonus extends Bonus{

    public RowBonus(GemType type) {
        super(type);
    }

    @Override
    public Color getColor() {
        return Color.BLUE;
    }

    @Override
    public void  activate(Board board, Pos center) {
        System.out.println("Row Bonus destrouing row " + center.r);

        for (int c = 0; c < board.cols(); c++) {
            board.set(center.r, c, null);
        }
    }

}

