package g01.rolc;

import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;

public final class LinearFrontier implements FrontierQueue {
    private final List<FrontierEntry> items = new ArrayList<>();
    private long comparisons = 0L;

    @Override
    public void add(FrontierEntry entry) {
        if (entry == null) {
            throw new IllegalArgumentException("No se puede insertar una entrada nula.");
        }
        items.add(entry);
    }

    @Override
    public FrontierEntry peek() {
        if (items.isEmpty()) {
            return null;
        }
        return items.get(findMinIndex());
    }

    @Override
    public FrontierEntry poll() {
        if (items.isEmpty()) {
            throw new NoSuchElementException("La frontera lineal está vacía.");
        }
        int minIdx = findMinIndex();
        int lastIdx = items.size() - 1;
        FrontierEntry min = items.get(minIdx);
        if (minIdx != lastIdx) {
            items.set(minIdx, items.get(lastIdx));
        }
        items.remove(lastIdx);
        return min;
    }

    private int findMinIndex() {
        int bestIdx = 0;
        FrontierEntry best = items.get(0);
        for (int i = 1; i < items.size(); i++) {
            comparisons++;
            FrontierEntry cur = items.get(i);
            if (cur.compareTo(best) < 0) {
                best = cur;
                bestIdx = i;
            }
        }
        return bestIdx;
    }

    @Override
    public int size() {
        return items.size();
    }

    @Override
    public boolean isEmpty() {
        return items.isEmpty();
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
