package g01.rolc;

/*
Tabla hash encadenada con capacidad potencia de 2 (adaptada de semanas 8, 9 y 10).
   Invariante: cada clave aparece a lo sumo una vez en su bucket y n coincide con el total real.
*/
public final class ChainedHashMap<K, V> {

    private static final class Entry<K, V> {
        final K key;
        V value;
        Entry<K, V> next;

        Entry(K key, V value, Entry<K, V> next) {
            this.key = key;
            this.value = value;
            this.next = next;
        }
    }

    private Entry<K, V>[] buckets;
    private int n;
    private long comparisons;

    @SuppressWarnings("unchecked")
    public ChainedHashMap() {
        this.buckets = (Entry<K, V>[]) new Entry<?, ?>[16];
        this.n = 0;
        this.comparisons = 0L;
    }

    public int size() {
        return n;
    }

    public boolean isEmpty() {
        return n == 0;
    }

    public int capacity() {
        return buckets.length;
    }

    public long comparisons() {
        return comparisons;
    }

    public void resetComparisons() {
        comparisons = 0L;
    }

    /*
    Inserta o actualiza key -> value; no acepta claves nulas y hace rehash si n + 1 supera la capacidad.
    */
    public V put(K key, V value) {
        if (key == null) {
            throw new IllegalArgumentException("La clave no puede ser nula.");
        }
        int idx = indexFor(key, buckets.length);
        for (Entry<K, V> cur = buckets[idx]; cur != null; cur = cur.next) {
            comparisons++;
            if (cur.key.equals(key)) {
                V old = cur.value;
                cur.value = value;
                return old;
            }
        }
        if (shouldGrow(n + 1, buckets.length)) {
            rehash(buckets.length * 2);
            idx = indexFor(key, buckets.length);
        }
        buckets[idx] = new Entry<>(key, value, buckets[idx]);
        n++;
        return null;
    }

    public V get(K key) {
        if (key == null) {
            return null;
        }
        int idx = indexFor(key, buckets.length);
        for (Entry<K, V> cur = buckets[idx]; cur != null; cur = cur.next) {
            comparisons++;
            if (cur.key.equals(key)) {
                return cur.value;
            }
        }
        return null;
    }

    public V getOrDefault(K key, V defaultValue) {
        V val = get(key);
        return (val != null || containsKey(key)) ? val : defaultValue;
    }

    public boolean containsKey(K key) {
        if (key == null) {
            return false;
        }
        int idx = indexFor(key, buckets.length);
        for (Entry<K, V> cur = buckets[idx]; cur != null; cur = cur.next) {
            comparisons++;
            if (cur.key.equals(key)) {
                return true;
            }
        }
        return false;
    }

    public V remove(K key) {
        if (key == null) {
            return null;
        }
        int idx = indexFor(key, buckets.length);
        Entry<K, V> prev = null;
        Entry<K, V> cur = buckets[idx];
        while (cur != null) {
            comparisons++;
            if (cur.key.equals(key)) {
                if (prev == null) {
                    buckets[idx] = cur.next;
                } else {
                    prev.next = cur.next;
                }
                n--;
                return cur.value;
            }
            prev = cur;
            cur = cur.next;
        }
        return null;
    }

    private static boolean shouldGrow(int nextSize, int capacity) {
        return nextSize > capacity;
    }

    private static int indexFor(Object key, int capacity) {
        int h = key.hashCode();
        h ^= (h >>> 16);
        return h & (capacity - 1);
    }

    @SuppressWarnings("unchecked")
    private void rehash(int newCapacity) {
        Entry<K, V>[] nextBuckets = (Entry<K, V>[]) new Entry<?, ?>[newCapacity];
        for (Entry<K, V> head : buckets) {
            Entry<K, V> cur = head;
            while (cur != null) {
                Entry<K, V> next = cur.next;
                int idx = indexFor(cur.key, newCapacity);
                cur.next = nextBuckets[idx];
                nextBuckets[idx] = cur;
                cur = next;
            }
        }
        buckets = nextBuckets;
    }

    /*
    Revisa capacidad, ubicacion por bucket y conteo real sin tocar comparisons.
    */
    public void verifyInvariants() {
        if (buckets.length < 8 || (buckets.length & (buckets.length - 1)) != 0) {
            throw new IllegalStateException("La capacidad de la tabla hash debe ser potencia de 2.");
        }
        int counted = 0;
        for (int i = 0; i < buckets.length; i++) {
            for (Entry<K, V> cur = buckets[i]; cur != null; cur = cur.next) {
                if (indexFor(cur.key, buckets.length) != i) {
                    throw new IllegalStateException("Clave ubicada en bucket incorrecto: " + cur.key);
                }
                counted++;
            }
        }
        if (counted != n) {
            throw new IllegalStateException("Cardinalidad n (" + n + ") no coincide con elementos (" + counted + ").");
        }
    }
}
