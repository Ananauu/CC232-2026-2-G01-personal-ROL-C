package g01.rolc;

import java.util.NoSuchElementException;

/*
Extension CS166: Pairing Heap enlazado con consolidacion two-pass iterativa in-place.
   Invariante: todo padre es menor o igual que sus hijos en child/nextSibling y el conteo de nodos es n.
*/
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

    /*
    Saca la raiz minima (exige n > 0) y consolida sus hijos en dos pasadas.
    */
    @Override
    public FrontierEntry poll() {
        if (root == null) {
            throw new NoSuchElementException("El Pairing Heap esta vacio.");
        }
        FrontierEntry min = root.entry;
        Node children = root.child;
        root.child = null;
        root = combineSiblings(children);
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
        if (h1 == null) {
            return h2;
        }
        if (h2 == null) {
            return h1;
        }
        comparisons++;
        if (h1.entry.compareTo(h2.entry) <= 0) {
            h2.nextSibling = h1.child;
            h1.child = h2;
            h1.nextSibling = null;
            return h1;
        } else {
            h1.nextSibling = h2.child;
            h2.child = h1;
            h2.nextSibling = null;
            return h2;
        }
    }

    /*
    Dos pasadas iterativas en espacio O(1): empareja de izquierda a derecha apilando en nextSibling
       y luego fusiona de derecha a izquierda al desapilar.
    */
    private Node combineSiblings(Node firstSibling) {
        if (firstSibling == null) {
            return null;
        }
        if (firstSibling.nextSibling == null) {
            return firstSibling;
        }

        Node pairedStack = null;
        Node cur = firstSibling;
        while (cur != null) {
            Node first = cur;
            Node second = cur.nextSibling;
            if (second == null) {
                first.nextSibling = pairedStack;
                pairedStack = first;
                break;
            }
            Node nextPair = second.nextSibling;
            first.nextSibling = null;
            second.nextSibling = null;
            Node merged = meld(first, second);
            merged.nextSibling = pairedStack;
            pairedStack = merged;
            cur = nextPair;
        }

        Node acc = pairedStack;
        pairedStack = pairedStack.nextSibling;
        acc.nextSibling = null;
        while (pairedStack != null) {
            Node left = pairedStack;
            pairedStack = pairedStack.nextSibling;
            left.nextSibling = null;
            acc = meld(left, acc);
        }
        return acc;
    }

    /*
    Revisa orden padre <= hijos y cardinalidad exacta sin sumar a comparisons.
    */
    public void verifyHeapProperty() {
        if (n == 0) {
            if (root != null) {
                throw new IllegalStateException("PairingHeap vacio con root no nulo.");
            }
            return;
        }
        if (root == null || root.nextSibling != null) {
            throw new IllegalStateException("Raiz invalida en PairingHeap.");
        }
        int counted = verifySubtree(root);
        if (counted != n) {
            throw new IllegalStateException("Cardinalidad inconsistente en PairingHeap: " + counted + " vs " + n);
        }
    }

    private int verifySubtree(Node parent) {
        int count = 1;
        Node child = parent.child;
        while (child != null) {
            if (parent.entry.compareTo(child.entry) > 0) {
                throw new IllegalStateException(
                        "Propiedad de PairingHeap violada: padre " + parent.entry + " > hijo " + child.entry);
            }
            count += verifySubtree(child);
            child = child.nextSibling;
        }
        return count;
    }
}
