package g01.rolc;

public final class FrontierEntry implements Comparable<FrontierEntry> {
    public final long cost;
    public final State state;
    public final long proposalId;

    public FrontierEntry(long cost, State state, long proposalId) {
        if (state == null) {
            throw new IllegalArgumentException("El estado del candidato no puede ser nulo.");
        }
        this.cost = cost;
        this.state = state;
        this.proposalId = proposalId;
    }

    @Override
    public int compareTo(FrontierEntry other) {
        int cmp = Long.compare(this.cost, other.cost);
        if (cmp != 0)
            return cmp;
        cmp = this.state.compareTo(other.state);
        if (cmp != 0)
            return cmp;
        return Long.compare(this.proposalId, other.proposalId);
    }

    @Override
    public String toString() {
        return "(" + cost + ", " + state.key() + ", #" + proposalId + ")";
    }
}
