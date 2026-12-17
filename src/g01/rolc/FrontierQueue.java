package g01.rolc;

public interface FrontierQueue {
    void add(FrontierEntry entry);

    FrontierEntry peek();

    FrontierEntry poll();

    int size();

    boolean isEmpty();

    long comparisons();

    void resetComparisons();
}
