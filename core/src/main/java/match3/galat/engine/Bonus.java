package match3.galat.engine;

/*
 * Bonus – základ pre všetky bonusy (bomba, riadok, stĺpec).
 */
public abstract class Bonus extends Gem {
    public Bonus(GemType type) {
        super(type);

    }
    /**
     * Aktivuje bonus – zničí drahokamy podľa typu bonusu.
     */
    public abstract void activate(Board board, Pos center);

        public abstract com.badlogic.gdx.graphics.Color getColor();
}
