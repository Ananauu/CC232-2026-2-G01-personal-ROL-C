package g01.rolc;

import java.util.Objects;

public final class State implements Comparable<State> {
    public final String position;
    public final int inventory;
    public final long proposalId;

    public State(String position, int inventory) {
        this(position, inventory, 0L);
    }

    public State(String position, int inventory, long proposalId) {
        if (position == null || position.isBlank()) {
            throw new IllegalArgumentException("La posicion del estado no puede ser vacia.");
        }
        if (inventory < 0) {
            throw new IllegalArgumentException("El inventario no puede ser negativo.");
        }
        this.position = position;
        this.inventory = inventory;
        this.proposalId = proposalId;
    }

    public String key() {
        return position + "|inv=" + inventory;
    }

    public State withProposalId(long newProposalId) {
        return new State(this.position, this.inventory, newProposalId);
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
        if (this == obj)
            return true;
        if (!(obj instanceof State other))
            return false;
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
