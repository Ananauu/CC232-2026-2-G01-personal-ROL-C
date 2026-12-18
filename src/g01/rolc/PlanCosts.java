package g01.rolc;

/*
Registro de costos para S10 usando Map encadenado, Set hash y Set AVL propios.
   Invariante: bestCost guarda el menor costo >= 0 por estado y los tres indices mantienen la misma cardinalidad.
*/
public final class PlanCosts {
    private final ChainedHashMap<State, Long> bestCost = new ChainedHashMap<>();
    private final ChainedHashMap<State, Integer> updateFrequency = new ChainedHashMap<>();
    private final ChainedHashMap<State, Boolean> hashSeen = new ChainedHashMap<>();
    private final AvlOrderedSet<State> orderedSeen = new AvlOrderedSet<>();

    /*
    Actualiza bestCost solo si newCost mejora el costo previo; rechaza nulos y negativos sin mutar nada.
    */
    public boolean recordBest(State state, long newCost) {
        if (state == null) {
            throw new IllegalArgumentException("El estado no puede ser nulo.");
        }
        if (newCost < 0) {
            throw new IllegalArgumentException("El costo acumulado no puede ser negativo.");
        }
        hashSeen.put(state, Boolean.TRUE);
        orderedSeen.add(state);
        Integer prevFreq = updateFrequency.get(state);
        updateFrequency.put(state, (prevFreq == null) ? 1 : prevFreq + 1);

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
        Integer freq = updateFrequency.get(state);
        return (freq == null) ? 0 : freq;
    }

    public int uniqueHashCount() {
        return hashSeen.size();
    }

    public int uniqueOrderedCount() {
        return orderedSeen.size();
    }

    public long hashComparisons() {
        return hashSeen.comparisons();
    }

    public long orderedComparisons() {
        return orderedSeen.comparisons();
    }

    /*
    Revisa que bestCost, frecuencias, hashSeen y orderedSeen sigan sincronizados.
    */
    public void verifyInvariants() {
        bestCost.verifyInvariants();
        updateFrequency.verifyInvariants();
        hashSeen.verifyInvariants();
        orderedSeen.verifyInvariants();
        if (bestCost.size() != hashSeen.size() || hashSeen.size() != orderedSeen.size()) {
            throw new IllegalStateException("Desincronizacion entre bestCost, hashSeen y orderedSeen.");
        }
    }
}
