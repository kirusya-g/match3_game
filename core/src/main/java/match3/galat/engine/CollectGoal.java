package match3.galat.engine;

import java.util.EnumMap;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Cieľ, ktorý vyžaduje zozbierať určitý počet drahokamov každého typu.
 */

public class CollectGoal implements Goal {
    private final EnumMap<GemType, Integer> required = new EnumMap<>(GemType.class);

    // Inicializuje cieľ s požadovaným počtom drahokamov pre každý typ
    public CollectGoal(Map<GemType, Integer> required) {
        this.required.putAll(required);
    }

    // Vráti mapu požadovaných drahokamov
    public EnumMap<GemType, Integer> getRequired() {
        return required;
    }

    // Skontroluje či bol zozbieraný dostatočný počet každého typu
    @Override
    public boolean isSatisfied(Match3Engine engine) {
        for (Map.Entry<GemType, Integer> e : required.entrySet()) {
            if (engine.getCollectedCount(e.getKey()) < e.getValue()) return false;
        }
        return true;
    }

    // Vráti textový popis cieľa
    @Override
    public String description() {
        return "Collect: " + required.entrySet().stream()
            .map(e -> e.getKey().name() + " x" + e.getValue())
            .collect(Collectors.joining(", "));
    }

    // Vráti aktuálny stav plnenia cieľa
    @Override
    public String status(Match3Engine engine) {
        return required.entrySet().stream()
            .map(e -> e.getKey().name() + " " + engine.getCollectedCount(e.getKey()) + "/" + e.getValue())
            .collect(Collectors.joining(", "));
    }
}
