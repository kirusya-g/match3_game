package match3.galat.engine;

import match3.galat.utils.GameLogger;
import match3.galat.engine.Bonus;
import match3.galat.engine.BombBonus;
import java.lang.reflect.Constructor;

/**
 * LevelFactory – vytvára úrovne a objekty pomocou reflexie.
 */
public class LevelFactory {
    private final Levels levels = new Levels();
    /**
     * Vytvorí úroveň podľa obtiažnosti (easy, medium, hard).
     */
    public GameConfig createLevel(String difficulty) {
        System.out.println("Creating level: " + difficulty);
        GameConfig config = null;
        switch (difficulty.toLowerCase()) {
            case "easy":
                config = levels.easyLevel();
                break;
            case "medium":
                config = levels.mediumLevel();
                break;
            case "hard":
                config = levels.hardLevel();
                break;
            default:
                throw new IllegalArgumentException("Invalid difficulty: " + difficulty);
        }
        if (config == null) {
            System.out.println("ERROR: config is null for " + difficulty);
        } else {
            System.out.println("Created level: " + difficulty + " -> " + config.rows + "x" + config.cols);
        }
        return config;
    }
    /**
     * Vytvorí Goal pomocou reflexie.
     */
    public Goal createGoalByReflection(String className, Integer targetScore){
        try{
            Class<?> clazz = Class.forName(className);
            if (className.contains("ScoreGoal") && targetScore != null){
                Constructor<?> constructor = clazz.getConstructor(Integer.class);
                constructor.setAccessible(true);
                return (Goal) constructor.newInstance(targetScore);
            }
            Constructor<?> constructor = clazz.getDeclaredConstructor();
            constructor.setAccessible(true);
            return (Goal) constructor.newInstance();
        } catch (Exception e) {
            GameLogger.error("Reflection goal creation failed for " + className + ": " + e.getMessage());
            return null;
        }
    }
    /**
     * Vytvorí Bonus pomocou reflexie.
     */
    public Bonus createBonusByReflection(String bonusClassName, GemType type){
        try{
            Class<?> clazz = Class.forName(bonusClassName);
            Constructor<?> constructor = clazz.getDeclaredConstructor(GemType.class);
            constructor.setAccessible(true);
            return (Bonus) constructor.newInstance(type);
        } catch (Exception e) {
            GameLogger.error("Reflection failed for: " + bonusClassName + ": " + e.getMessage());
            return new BombBonus(type);
        }
    }
}
