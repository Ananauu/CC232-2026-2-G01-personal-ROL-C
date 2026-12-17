package g01.rolc;

import java.util.Collections;
import java.util.List;

public final class PlanResult {
    public final boolean reachable;
    public final long totalCost;
    public final int expandedNodes;
    public final int discardedObsolete;
    public final long comparisons;
    public final int maxFrontierWidth;
    public final List<Transition> steps;

    public PlanResult(
            boolean reachable,
            long totalCost,
            int expandedNodes,
            int discardedObsolete,
            long comparisons,
            int maxFrontierWidth,
            List<Transition> steps) {
        this.reachable = reachable;
        this.totalCost = totalCost;
        this.expandedNodes = expandedNodes;
        this.discardedObsolete = discardedObsolete;
        this.comparisons = comparisons;
        this.maxFrontierWidth = maxFrontierWidth;
        this.steps = (steps == null) ? List.of() : Collections.unmodifiableList(steps);
    }
}
