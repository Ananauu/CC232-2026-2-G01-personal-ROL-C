package g01.rolc;

import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;

/*
Historial de puntos de control para S02 (SLList y DLList adaptadas de semana02_listas).
*/
public final class ActionHistory {

    /*
    Lista simple con head y tail; si n == 0 ambos son null y si n > 0 termina en tail.next == null.
    */
    public static final class SLList {
        private static final class Node {
            final String checkpoint;
            Node next;

            Node(String checkpoint) {
                this.checkpoint = checkpoint;
            }
        }

        private Node head;
        private Node tail;
        private int n;

        public int size() {
            return n;
        }

        public boolean isEmpty() {
            return n == 0;
        }

        public void addLast(String checkpoint) {
            if (checkpoint == null) {
                throw new IllegalArgumentException("El punto de control no puede ser nulo.");
            }
            Node u = new Node(checkpoint);
            if (n == 0) {
                head = u;
                tail = u;
            } else {
                tail.next = u;
                tail = u;
            }
            n++;
        }

        /*
        Retira el nodo en index manteniendo head, tail y n consistentes.
        */
        public String removeCheckpoint(int index) {
            if (index < 0 || index >= n) {
                throw new IndexOutOfBoundsException("Indice fuera de rango: " + index);
            }
            String removed;
            if (index == 0) {
                removed = head.checkpoint;
                head = head.next;
                if (n == 1) {
                    tail = null;
                }
            } else {
                Node prev = head;
                for (int k = 0; k < index - 1; k++) {
                    prev = prev.next;
                }
                Node target = prev.next;
                removed = target.checkpoint;
                prev.next = target.next;
                if (target == tail) {
                    tail = prev;
                }
            }
            n--;
            return removed;
        }

        public List<String> toList() {
            List<String> out = new ArrayList<>(n);
            Node cur = head;
            while (cur != null) {
                out.add(cur.checkpoint);
                cur = cur.next;
            }
            return out;
        }

        public void verifyInvariants() {
            if (n == 0) {
                if (head != null || tail != null) {
                    throw new IllegalStateException("SLList vacia con head o tail no nulos.");
                }
                return;
            }
            int count = 0;
            Node cur = head;
            Node last = null;
            while (cur != null && count <= n) {
                last = cur;
                cur = cur.next;
                count++;
            }
            if (count != n || last != tail || tail.next != null) {
                throw new IllegalStateException("Invariante de SLList violada.");
            }
        }
    }

    /*
    Lista doble circular con centinela dummy; todo nodo mantiene reciprocidad prev/next.
    */
    public static final class DLList {
        public static final class Node {
            public final String checkpoint;
            Node prev;
            Node next;

            Node(String checkpoint) {
                this.checkpoint = checkpoint;
            }
        }

        private final Node dummy;
        private int n;

        public DLList() {
            this.dummy = new Node(null);
            this.dummy.prev = this.dummy;
            this.dummy.next = this.dummy;
            this.n = 0;
        }

        public int size() {
            return n;
        }

        public boolean isEmpty() {
            return n == 0;
        }

        public Node addLast(String checkpoint) {
            if (checkpoint == null) {
                throw new IllegalArgumentException("El punto de control no puede ser nulo.");
            }
            Node u = new Node(checkpoint);
            Node w = dummy;
            u.prev = w.prev;
            u.next = w;
            w.prev.next = u;
            w.prev = u;
            n++;
            return u;
        }

        public Node getNode(int index) {
            if (index < 0 || index >= n) {
                throw new IndexOutOfBoundsException("Indice fuera de rango: " + index);
            }
            Node p;
            if (index < n / 2) {
                p = dummy.next;
                for (int k = 0; k < index; k++) {
                    p = p.next;
                }
            } else {
                p = dummy;
                for (int k = n; k > index; k--) {
                    p = p.prev;
                }
            }
            return p;
        }

        /*
        Retira en O(1) un nodo activo ya localizado y desconecta sus enlaces para evitar doble retiro.
        */
        public String removeCheckpoint(Node target) {
            if (target == null || target == dummy || n == 0 || target.prev == null || target.next == null) {
                throw new NoSuchElementException("Nodo invalido o ya retirado.");
            }
            target.prev.next = target.next;
            target.next.prev = target.prev;
            target.prev = null;
            target.next = null;
            n--;
            return target.checkpoint;
        }

        public String removeCheckpoint(int index) {
            return removeCheckpoint(getNode(index));
        }

        public List<String> toList() {
            List<String> out = new ArrayList<>(n);
            Node cur = dummy.next;
            while (cur != dummy) {
                out.add(cur.checkpoint);
                cur = cur.next;
            }
            return out;
        }

        public void verifyInvariants() {
            if (dummy.next.prev != dummy || dummy.prev.next != dummy) {
                throw new IllegalStateException("Centinela dummy roto en DLList.");
            }
            int count = 0;
            Node cur = dummy.next;
            while (cur != dummy && count <= n) {
                if (cur.next.prev != cur || cur.prev.next != cur) {
                    throw new IllegalStateException("Reciprocidad rota en DLList.");
                }
                cur = cur.next;
                count++;
            }
            if (count != n) {
                throw new IllegalStateException("Cardinalidad n no coincide en DLList.");
            }
        }
    }
}
