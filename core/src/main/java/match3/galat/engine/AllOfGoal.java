package match3.galat.engine;

import match3.galat.engine.Goal;
import match3.galat.engine.Match3Engine;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Zložený cieľ, ktorý je splnený iba vtedy, keď sú splnené VŠETKY čiastkové ciele.
 */

public class AllOfGoal implements Goal {
    private final List<Goal> goals;

    public AllOfGoal(List<Goal> goals) {
        this.goals = List.copyOf(goals);
    }

    public List<Goal> getGoals() {
        return goals;
    }

    @Override
    public boolean isSatisfied(Match3Engine engine) {
        return goals.stream().allMatch(g -> g.isSatisfied(engine));
    }

    @Override
    public String description() {
        return goals.stream().map(Goal::description).collect(Collectors.joining(" AND "));
    }

    @Override
    public String status(Match3Engine engine) {
        return goals.stream().map(g -> g.status(engine)).collect(Collectors.joining(" | "));
    }
}
