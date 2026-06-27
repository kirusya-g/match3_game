package match3.galat.engine;

import org.junit.Before;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Method;
import java.util.*;
/**
 * Match3EngineReflectionTest – testy privátnych metód Match3Engine pomocou reflexie.
 * Overuje, že metódy ako getTargetStore, getTargetCountForType, resolveCascades,
 * removeAndScore, applyGravity a refillTop fungujú bez chýb.
 */
public class Match3EngineReflectionTest {
    private Match3Engine engine;
    private Method getTargetStoreMethod;
    private Method getTargetCountForTypeMethod;
    private Method resolveCascadesMethod;
    private Method removeAndScoreMethod;
    private Method applyGravityMethod;
    private Method refillTopMethod;

    @Before
    public void setUp() throws Exception {
        GameConfig config = new GameConfig(6, 6, 20,
            Arrays.asList(GemType.RUBY, GemType.AMBER),
            new ScoreGoal(500));
        engine = new Match3Engine(config);

        // Získanie private metód cez reflexiu
        getTargetStoreMethod = Match3Engine.class.getDeclaredMethod("getTargetStore");
        getTargetStoreMethod.setAccessible(true);

        getTargetCountForTypeMethod = Match3Engine.class.getDeclaredMethod("getTargetCountForType", GemType.class);
        getTargetCountForTypeMethod.setAccessible(true);

        resolveCascadesMethod = Match3Engine.class.getDeclaredMethod("resolveCascades");
        resolveCascadesMethod.setAccessible(true);

        removeAndScoreMethod = Match3Engine.class.getDeclaredMethod("removeAndScore", Set.class);
        removeAndScoreMethod.setAccessible(true);

        applyGravityMethod = Match3Engine.class.getDeclaredMethod("applyGravity");
        applyGravityMethod.setAccessible(true);

        refillTopMethod = Match3Engine.class.getDeclaredMethod("refillTop");
        refillTopMethod.setAccessible(true);
    }

    @Test
    public void testGetTargetStoreReflection() throws Exception {
        int target = (int) getTargetStoreMethod.invoke(engine);
        assertEquals(500, target);
    }

    @Test
    public void testGetTargetCountForTypeReflection() throws Exception {
        // Pre ScoreGoal nemá CollectGoal, malo by vrátiť -1
        int count = (int) getTargetCountForTypeMethod.invoke(engine, GemType.RUBY);
        assertEquals(-1, count);
    }

    @Test
    public void testResolveCascadesDoesNotCrash() throws Exception {
        resolveCascadesMethod.invoke(engine);
        // žiadna výnimka = test prejde
    }

    @Test
    public void testRemoveAndScoreWithEmptySet() throws Exception {
        Set<Pos> emptySet = new HashSet<>();
        removeAndScoreMethod.invoke(engine, emptySet);
        // žiadna výnimka = test prejde
    }

    @Test
    public void testApplyGravityDoesNotCrash() throws Exception {
        applyGravityMethod.invoke(engine);
    }

    @Test
    public void testRefillTopDoesNotCrash() throws Exception {
        refillTopMethod.invoke(engine);
    }
}
