package g01.rolc;

/*
Conjunto ordenado con arbol AVL (adaptado de semanas 6 y 10 para comparar en S10).
   Invariante: orden BST estricto, alturas al dia y factor de balance entre -1 y 1 en cada nodo.
*/
public final class AvlOrderedSet<T extends Comparable<T>> {

    private static final class Node<T> {
        final T key;
        Node<T> left;
        Node<T> right;
        int height;

        Node(T key) {
            this.key = key;
            this.height = 1;
        }
    }

    private Node<T> root;
    private int n;
    private long comparisons;

    public int size() {
        return n;
    }

    public boolean isEmpty() {
        return n == 0;
    }

    public long comparisons() {
        return comparisons;
    }

    public void resetComparisons() {
        comparisons = 0L;
    }

    /*
    Inserta key si no estaba y rebalancea el camino de vuelta.
    */
    public boolean add(T key) {
        if (key == null) {
            throw new IllegalArgumentException("No se puede insertar una clave nula en AvlOrderedSet.");
        }
        int before = n;
        root = insert(root, key);
        return n > before;
    }

    public boolean contains(T key) {
        if (key == null) {
            return false;
        }
        Node<T> cur = root;
        while (cur != null) {
            comparisons++;
            int cmp = key.compareTo(cur.key);
            if (cmp == 0) {
                return true;
            }
            cur = (cmp < 0) ? cur.left : cur.right;
        }
        return false;
    }

    private Node<T> insert(Node<T> node, T key) {
        if (node == null) {
            n++;
            return new Node<>(key);
        }
        comparisons++;
        int cmp = key.compareTo(node.key);
        if (cmp < 0) {
            node.left = insert(node.left, key);
        } else if (cmp > 0) {
            node.right = insert(node.right, key);
        } else {
            return node;
        }
        updateHeight(node);
        return rebalance(node);
    }

    private int height(Node<T> node) {
        return (node == null) ? 0 : node.height;
    }

    private void updateHeight(Node<T> node) {
        node.height = 1 + Math.max(height(node.left), height(node.right));
    }

    private int balanceFactor(Node<T> node) {
        return height(node.left) - height(node.right);
    }

    private Node<T> rebalance(Node<T> node) {
        int bf = balanceFactor(node);
        if (bf > 1) {
            if (balanceFactor(node.left) < 0) {
                node.left = rotateLeft(node.left);
            }
            return rotateRight(node);
        }
        if (bf < -1) {
            if (balanceFactor(node.right) > 0) {
                node.right = rotateRight(node.right);
            }
            return rotateLeft(node);
        }
        return node;
    }

    private Node<T> rotateRight(Node<T> y) {
        Node<T> x = y.left;
        Node<T> t2 = x.right;
        x.right = y;
        y.left = t2;
        updateHeight(y);
        updateHeight(x);
        return x;
    }

    private Node<T> rotateLeft(Node<T> x) {
        Node<T> y = x.right;
        Node<T> t2 = y.left;
        y.left = x;
        x.right = t2;
        updateHeight(x);
        updateHeight(y);
        return y;
    }

    /*
    Revisa orden BST, alturas recomputadas, balance y total de nodos.
    */
    public void verifyInvariants() {
        int[] counted = new int[] { 0 };
        verifyNode(root, null, null, counted);
        if (counted[0] != n) {
            throw new IllegalStateException("Cardinalidad AVL inconsistente: " + counted[0] + " vs " + n);
        }
    }

    private int verifyNode(Node<T> node, T min, T max, int[] counted) {
        if (node == null) {
            return 0;
        }
        if (min != null && node.key.compareTo(min) <= 0) {
            throw new IllegalStateException("Orden BST violado (limite inferior) en " + node.key);
        }
        if (max != null && node.key.compareTo(max) >= 0) {
            throw new IllegalStateException("Orden BST violado (limite superior) en " + node.key);
        }
        counted[0]++;
        int hl = verifyNode(node.left, min, node.key, counted);
        int hr = verifyNode(node.right, node.key, max, counted);
        int expectedH = 1 + Math.max(hl, hr);
        if (node.height != expectedH) {
            throw new IllegalStateException("Altura almacenada invalida en " + node.key);
        }
        if (Math.abs(hl - hr) > 1) {
            throw new IllegalStateException("Factor de balance fuera de [-1, 1] en " + node.key);
        }
        return expectedH;
    }
}
