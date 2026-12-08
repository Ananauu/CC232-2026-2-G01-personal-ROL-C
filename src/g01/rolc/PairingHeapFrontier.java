package g01.rolc;

import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;

public final class PairingHeapFrontier implements FrontierQueue {

    private static final class Node {
        final FrontierEntry entry;
        Node child;
        Node nextSibling;

        Node(FrontierEntry entry) {
            this.entry = entry;
        }
    }

    private Node root;
    private int n;
    private long comparisons;

    @Override
    public void add(FrontierEntry entry) {
        if (entry == null) {
            throw new IllegalArgumentException("No se puede insertar una entrada nula.");
        }
        Node node = new Node(entry);
        root = meld(root, node);
        n++;
    }

    @Override
    public FrontierEntry peek() {
        return (root == null) ? null : root.entry;
    }

    @Override
    public FrontierEntry poll() {
        if (root == null) {
            throw new NoSuchElementException("El Pairing Heap estÃ¡ vacÃ­o.");
        }
        FrontierEntry min = root.entry;
        root = combineSiblings(root.child);
        n--;
        return min;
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

    private Node meld(Node h1, Node h2) {
        if (h1 == null) return h2;
        if (h2 == null) return h1;
        comparisons++;
        if (h1.entry.compareTo(h2.entry) <= 0) {
            h2.nextSibling = h1.child;
            h1.child = h2;
            return h1;
        } else {
            h1.nextSibling = h2.child;
            h2.child = h1;
            return h2;
        }
    }

        private Node combineSiblings(Node firstSibling) {
        if (firstSibling == null) return null;

        List<Node> pairs = new ArrayList<>();
        Node cur = firstSibling;
        while (cur != null) {
            Node first = cur;
            Node second = cur.nextSibling;
            if (second == null) {
                first.nextSibling = null;
                pairs.add(first);
                break;
            }
            Node nextPair = second.nextSibling;
            first.nextSibling = null;
            second.nextSibling = null;
            pairs.add(meld(first, second));
            cur = nextPair;
        }

        Node acc = pairs.get(pairs.size() - 1);
        for (int i = pairs.size() - 2; i >= 0; i--) {
            acc = meld(pairs.get(i), acc);
        }
        return acc;
    }
}
