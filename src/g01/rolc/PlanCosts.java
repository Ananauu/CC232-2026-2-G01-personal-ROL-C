package g01.rolc;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;

public final class PlanCosts {
    private final Map<State, Long> bestCost = new HashMap<>();
    private final Map<State, Integer> updateFrequency = new HashMap<>();
    private final Set<State> hashSeen = new HashSet<>();
    private final TreeSet<State> orderedSeen = new TreeSet<>();

        public boolean recordBest(State state, long newCost) {
        if (state == null) {
            throw new IllegalArgumentException("El estado no puede ser nulo.");
        }
        if (newCost < 0) {
            throw new IllegalArgumentException("El costo acumulado no puede ser negativo.");
        }
        hashSeen.add(state);
        orderedSeen.add(state);
        updateFrequency.put(state, updateFrequency.getOrDefault(state, 0) + 1);

        Long current = bestCost.get(state);
        if (current == null || newCost < current) {
            bestCost.put(state, newCost);
            return true;
        }
        return false;
    }

    public boolean containsState(State state) {
        return bestCost.containsKey(state);
    }

    public long getBestCost(State state) {
        Long cost = bestCost.get(state);
        if (cost == null) {
            throw new IllegalArgumentException("Estado no registrado: " + state);
        }
        return cost;
    }

    public int getFrequency(State state) {
        return updateFrequency.getOrDefault(state, 0);
    }

    public int uniqueHashCount() {
        return hashSeen.size();
    }

    public int uniqueOrderedCount() {
        return orderedSeen.size();
    }
}
