package g01.rolc;

import java.util.Objects;

/*
Estado del agente: posicion + inventario de llaves, ordenado primero por posicion y luego por inventario.
*/
public final class State implements Comparable<State> {
    public final String position;
    public final int inventory;

    public State(String position, int inventory) {
        if (position == null || position.isBlank()) {
            throw new IllegalArgumentException("La posicion del estado no puede ser vacia.");
        }
        if (inventory < 0) {
            throw new IllegalArgumentException("El inventario no puede ser negativo.");
        }
        this.position = position;
        this.inventory = inventory;
    }

    public String key() {
        return position + "|inv=" + inventory;
    }

    @Override
    public int compareTo(State other) {
        int cmp = this.position.compareTo(other.position);
        if (cmp != 0) {
            return cmp;
        }
        return Integer.compare(this.inventory, other.inventory);
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (!(obj instanceof State other)) {
            return false;
        }
        return this.inventory == other.inventory && this.position.equals(other.position);
    }

    @Override
    public int hashCode() {
        return Objects.hash(position, inventory);
    }

    @Override
    public String toString() {
        return key();
    }
}
