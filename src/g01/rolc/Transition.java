package g01.rolc;

public final class Transition {
    public final String id;
    public final State from;
    public final State to;
    public final String action;
    public final int cost;
    public final int requiredInventory;

    public Transition(String id, State from, State to, String action, int cost, int requiredInventory) {
        if (from == null || to == null) {
            throw new IllegalArgumentException("Los estados origen y destino son obligatorios.");
        }
        if (cost <= 0) {
            throw new IllegalArgumentException("El costo de una transiciÃ³n debe ser entero positivo.");
        }
        this.id = (id == null) ? "" : id;
        this.from = from;
        this.to = to;
        this.action = (action == null || action.isBlank()) ? "MOVE" : action;
        this.cost = cost;
        this.requiredInventory = requiredInventory;
    }

    public boolean isApplicable(State current) {
        return current.equals(from) && current.inventory >= requiredInventory;
    }
}
