package match3.galat.engine;

import java.util.List;
import java.util.Random;


/**
 * Výčet všetkých typov drahokamov s ich bodovou hodnotou a textúrou.
 */
public enum GemType {
    RUBY(10, "ruby.png"),
    AMBER(10, "amber.png"),
    CRYSTAL(10, "crystal.png"),
    AMETHYST(30, "amethyst.png"),
    SAPPHIRE(30, "sapphire.png"),
    EMERALD(30, "emerald.png"),
    DIAMOND(50, "diamond.png");

    private final int points;
    private final String textureFile;

    // Inicializuje typ drahokamu s bodmi a textúrou
    GemType(int points, String textureFile) {
        this.points = points;
        this.textureFile = textureFile;
    }

    // Vráti bodovú hodnotu drahokamu
    public int getPoints() {
        return points;
    }

    // Vráti názov súboru textúry
    public String getTextureFile() {
        return textureFile;
    }

    // Vráti náhodný typ drahokamu zo zoznamu povolených
    public static GemType randomOf(List<GemType> allowed, Random rnd) {
        return allowed.get(rnd.nextInt(allowed.size()));
    }
}
