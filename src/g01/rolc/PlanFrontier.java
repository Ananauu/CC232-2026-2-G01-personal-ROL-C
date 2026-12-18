package g01.rolc;

import java.util.Arrays;
import java.util.NoSuchElementException;

/*
Frontera Min-Heap binario sobre arreglo propio para S07 (adaptado de semana07_heap).
   Invariante: 0 <= n <= a.length y cada padre es menor o igual que sus hijos segun FrontierEntry.compareTo.
*/
public final class PlanFrontier implements FrontierQueue {
    private FrontierEntry[] a;
    private int n;
    private long comparisons;

    public PlanFrontier() {
        this(16);
    }

    public PlanFrontier(int initialCapacity) {
        int cap = Math.max(4, initialCapacity);
        this.a = new FrontierEntry[cap];
        this.n = 0;
        this.comparisons = 0L;
    }

    /*
    Construye el heap en O(n) aplicando trickleDown desde el ultimo padre hasta la raiz.
    */
    public static PlanFrontier heapifyFrom(FrontierEntry[] items) {
        if (items == null) {
            throw new IllegalArgumentException("El arreglo de entrada para heapify no puede ser nulo.");
        }
        for (FrontierEntry item : items) {
            if (item == null) {
                throw new IllegalArgumentException("No se permiten entradas nulas en heapifyFrom.");
            }
        }
        PlanFrontier heap = new PlanFrontier(Math.max(4, items.length));
        System.arraycopy(items, 0, heap.a, 0, items.length);
        heap.n = items.length;
        for (int i = heap.n / 2 - 1; i >= 0; i--) {
            heap.trickleDown(i);
        }
        return heap;
    }

    @Override
    public void add(FrontierEntry entry) {
        if (entry == null) {
            throw new IllegalArgumentException("No se puede insertar una entrada nula.");
        }
        if (n == a.length) {
            resize();
        }
        a[n] = entry;
        bubbleUp(n);
        n++;
    }

    @Override
    public FrontierEntry peek() {
        if (n == 0) {
            return null;
        }
        return a[0];
    }

    @Override
    public FrontierEntry poll() {
        return popCandidate();
    }

    /*
    Extrae el minimo (exige n > 0), mueve el ultimo elemento a la raiz y restaura el heap.
    */
    public FrontierEntry popCandidate() {
        if (n == 0) {
            throw new NoSuchElementException("La frontera esta vacia.");
        }
        FrontierEntry min = a[0];
        n--;
        a[0] = a[n];
        a[n] = null;
        if (n > 0) {
            trickleDown(0);
        }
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

    private int compare(FrontierEntry x, FrontierEntry y) {
        comparisons++;
        return x.compareTo(y);
    }

    private void bubbleUp(int i) {
        int idx = i;
        while (idx > 0) {
            int p = (idx - 1) >>> 1;
            if (compare(a[idx], a[p]) < 0) {
                swap(idx, p);
                idx = p;
            } else {
                break;
            }
        }
    }

    private void trickleDown(int i) {
        int idx = i;
        while (true) {
            int left = (idx << 1) + 1;
            if (left >= n) {
                break;
            }
            int right = left + 1;
            int smallest = left;
            if (right < n && compare(a[right], a[left]) < 0) {
                smallest = right;
            }
            if (compare(a[smallest], a[idx]) < 0) {
                swap(idx, smallest);
                idx = smallest;
            } else {
                break;
            }
        }
    }

    private void swap(int i, int j) {
        FrontierEntry tmp = a[i];
        a[i] = a[j];
        a[j] = tmp;
    }

    private void resize() {
        a = Arrays.copyOf(a, a.length * 2);
    }

    /*
    Revisa padre <= hijos en todo el arreglo sin modificar el contador comparisons.
    */
    public void verifyHeapProperty() {
        for (int i = 0; i < n; i++) {
            int left = (i << 1) + 1;
            int right = left + 1;
            if (left < n && a[i].compareTo(a[left]) > 0) {
                throw new IllegalStateException("Propiedad min-heap violada con hijo izquierdo en " + i);
            }
            if (right < n && a[i].compareTo(a[right]) > 0) {
                throw new IllegalStateException("Propiedad min-heap violada con hijo derecho en " + i);
            }
        }
    }
}
