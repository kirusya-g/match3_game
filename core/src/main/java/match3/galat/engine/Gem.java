package match3.galat.engine;

/**
 * Drahokam na hracej doske s konkrétnym typom.
 */
public class Gem {

    private final GemType type;
    // Vytvorí drahokam so zadaným typom
    public Gem(GemType type) {
        this.type = type;
    }
    // Vráti typ drahokamu
    public GemType getType() {
        return type;
    }
}
