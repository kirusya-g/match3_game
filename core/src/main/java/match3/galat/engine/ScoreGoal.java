package match3.galat.engine;

/**
 * Cieľ, ktorý je splnený keď hráč dosiahne požadované skóre.
 */
public class ScoreGoal implements Goal {
    private final int target;

    // Inicializuje cieľ s požadovaným skóre
    public ScoreGoal(int target) {
        this.target = target;
    }

    // Vráti cieľové skóre
    public int getTarget() {
        return target;
    }

    // Skontroluje či hráč dosiahol požadované skóre
    @Override
    public boolean isSatisfied(Match3Engine engine) {
        return engine.getScore() >= target;
    }

    // Vráti textový popis cieľa
    @Override
    public String description() {
        return "Score >= " + target;
    }

    // Vráti aktuálny stav skóre voči cieľu
    @Override
    public String status(Match3Engine engine) {
        return "Score: " + engine.getScore() + "/" + target;
    }
}
