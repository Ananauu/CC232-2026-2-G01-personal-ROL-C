package g01.rolc;

import java.util.Arrays;
import java.util.NoSuchElementException;

/*
Frontera lineal de referencia sobre arreglo propio para comparar contra el min-heap binario.
*/
public final class LinearFrontier implements FrontierQueue {
    private FrontierEntry[] items;
    private int n;
    private long comparisons;

    public LinearFrontier() {
        this(16);
    }

    public LinearFrontier(int initialCapacity) {
        this.items = new FrontierEntry[Math.max(4, initialCapacity)];
        this.n = 0;
        this.comparisons = 0L;
    }

    @Override
    public void add(FrontierEntry entry) {
        if (entry == null) {
            throw new IllegalArgumentException("No se puede insertar una entrada nula.");
        }
        if (n == items.length) {
            items = Arrays.copyOf(items, items.length * 2);
        }
        items[n++] = entry;
    }

    @Override
    public FrontierEntry peek() {
        if (n == 0) {
            return null;
        }
        return items[findMinIndex()];
    }

    @Override
    public FrontierEntry poll() {
        if (n == 0) {
            throw new NoSuchElementException("La frontera lineal esta vacia.");
        }
        int minIdx = findMinIndex();
        FrontierEntry min = items[minIdx];
        n--;
        if (minIdx != n) {
            items[minIdx] = items[n];
        }
        items[n] = null;
        return min;
    }

    private int findMinIndex() {
        int bestIdx = 0;
        FrontierEntry best = items[0];
        for (int i = 1; i < n; i++) {
            comparisons++;
            FrontierEntry cur = items[i];
            if (cur.compareTo(best) < 0) {
                best = cur;
                bestIdx = i;
            }
        }
        return bestIdx;
    }

    @Override
    public int size() {
        return n;
    }

    @Override
    public boolean isEmpty() {
        return n == 0;
    }

    @Override
    public long comparisons() {
        return comparisons;
    }

    @Override
    public void resetComparisons() {
        comparisons = 0L;
    }
}
