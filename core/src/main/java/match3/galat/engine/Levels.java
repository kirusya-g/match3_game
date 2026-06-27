package match3.galat.engine;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

/**
 * Trieda pre generovanie herných úrovní s náhodne vygenerovanými parametrami.
 */

public class Levels {

    private final Random random = new Random();

    // Vygeneruje ľahkú úroveň s malou doskou a jednoduchými cieľmi
    public GameConfig easyLevel() {

        int rows = 5 + random.nextInt(2);
        int cols = 5 + random.nextInt(2);
        int maxMoves = 25 + random.nextInt(10);
        int targetScore = 300 + random.nextInt(5) * 100;

        Map<GemType, Integer> collectGoals = generateRandomCollectGoals(1, 2);
        List<GemType> allowedTypes = generateRandomAllowedTypesWithGoals(3, 4, collectGoals);

        Goal goal = new AllOfGoal(Arrays.asList(
            new ScoreGoal(targetScore),
            new CollectGoal(collectGoals)
        ));

        return new GameConfig(rows, cols, maxMoves, allowedTypes, goal);

    }

    // Vygeneruje strednú úroveň s väčšou doskou a náročnejšími cieľmi
    public GameConfig mediumLevel() {

        int rows = 6 + random.nextInt(2);
        int cols = 6 + random.nextInt(2);
        int maxMoves = 18 + random.nextInt(10);
        int targetScore = 600 + random.nextInt(6) * 100;

        Map<GemType, Integer> collectGoals = generateRandomCollectGoals(2, 3);
        List<GemType> allowedTypes = generateRandomAllowedTypesWithGoals(4, 5, collectGoals);


        Goal goal = new AllOfGoal(Arrays.asList(
            new ScoreGoal(targetScore),
            new CollectGoal(collectGoals)
        ));

        return new GameConfig(rows, cols, maxMoves, allowedTypes, goal);

    }

    // Vygeneruje ťažkú úroveň s veľkou doskou, obmedzenými ťahmi a vysokým skóre
    public GameConfig hardLevel() {
        int maxAttempts = 5;
        for (int attempt = 0; attempt < maxAttempts; attempt++) {
            System.out.println("Generating hard level, attempt " + (attempt + 1));

            int rows = 7 + random.nextInt(2);
            int cols = 7 + random.nextInt(2);
            int maxMoves = 12 + random.nextInt(8);
            int targetScore = 900 + random.nextInt(8) * 100;

            Map<GemType, Integer> collectGoals = generateRandomCollectGoals(3, 4);
            System.out.println("Collect goals: " + collectGoals);

            List<GemType> allowedTypes = generateRandomAllowedTypesWithGoals(5, 7, collectGoals);
            System.out.println("Allowed types: " + allowedTypes);

            // Kontrola, či allowedTypes obsahuje všetky ciele
            boolean allGoalsCovered = true;
            for (GemType goalType : collectGoals.keySet()) {
                if (!allowedTypes.contains(goalType)) {
                    allGoalsCovered = false;
                    System.out.println("Missing goal type: " + goalType);
                    break;
                }
            }

            if (allGoalsCovered && allowedTypes.size() >= 3) {
                Goal goal = new AllOfGoal(Arrays.asList(
                    new ScoreGoal(targetScore),
                    new CollectGoal(collectGoals)
                ));
                System.out.println("Hard level created successfully");
                return new GameConfig(rows, cols, maxMoves, allowedTypes, goal);
            }
            System.out.println("Attempt " + (attempt + 1) + " failed, retrying...");
        }
        // Fallback – ak sa nepodarí vygenerovať, vráti predvolený hard level
        System.out.println("All attempts failed, using default hard level");
        return hardLevelDefault();
    }

    private GameConfig hardLevelDefault() {
        List<GemType> allowedTypes = Arrays.asList(GemType.values());
        Map<GemType, Integer> collectGoals = Map.of(GemType.RUBY, 5, GemType.DIAMOND, 3);
        Goal goal = new AllOfGoal(Arrays.asList(
            new ScoreGoal(1000),
            new CollectGoal(collectGoals)
        ));
        return new GameConfig(8, 8, 20, allowedTypes, goal);
    }

    // Vygeneruje náhodné ciele zbierania drahokamov s počtom medzi min a max
    public Map<GemType, Integer> generateRandomCollectGoals(int min, int max) {
        EnumMap<GemType, Integer> goals = new EnumMap<>(GemType.class);

        int numGoals = min + random.nextInt(max - min + 1);

        List<GemType> allTypes = Arrays.asList(
            GemType.SAPPHIRE, GemType.RUBY, GemType.EMERALD, GemType.AMBER, GemType.DIAMOND, GemType.AMETHYST, GemType.CRYSTAL
        );
        for (int i = 0; i < numGoals; i++) {
            GemType type = allTypes.get(random.nextInt(allTypes.size()));

            int count = 3 + random.nextInt(10);
            goals.put(type, count);
        }
        return goals;
    }

    // Vygeneruje zoznam povolených typov drahokamov vrátane tých z cieľov
    private List<GemType> generateRandomAllowedTypesWithGoals(int min, int max, Map<GemType, Integer> goals) {
        EnumMap<GemType, Boolean> selected = new EnumMap<>(GemType.class);

        // Najprv pridáme všetky ciele
        for (GemType type : goals.keySet()) {
            selected.put(type, true);
        }

        // Určíme cieľový počet typov
        int targetSize = min + random.nextInt(max - min + 1);
        // Ak už máme viac typov než targetSize, zvýšime targetSize na aktuálny počet
        if (selected.size() > targetSize) {
            targetSize = selected.size();
        }

        List<GemType> allTypes = Arrays.asList(GemType.values());
        while (selected.size() < targetSize) {
            GemType type = allTypes.get(random.nextInt(allTypes.size()));
            selected.put(type, true);
        }

        List<GemType> result = new ArrayList<>(selected.keySet());
        result.sort((a, b) -> Integer.compare(a.getPoints(), b.getPoints()));
        return result;
    }

    // Vypíše informácie o úrovni do konzoly
    public static void printLevelInfo(GameConfig config) {
        System.out.println("===LEVEL===");
        System.out.printf("Field: " + config.rows + "x" + config.cols);
        System.out.printf("Moves: " + config.maxMoves);
        System.out.println("Goal: " + config.goal.description());
        System.out.println("Available stones: " + config.allowedTypes);
    }
}


