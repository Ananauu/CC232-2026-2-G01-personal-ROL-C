package g01.rolc;

/*
Transicion dirigida entre estados con costo positivo e inventario requerido no negativo.
*/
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
            throw new IllegalArgumentException("El costo de una transicion debe ser entero positivo.");
        }
        if (requiredInventory < 0) {
            throw new IllegalArgumentException("El inventario requerido no puede ser negativo.");
        }
        this.id = (id == null) ? "" : id;
        this.from = from;
        this.to = to;
        this.action = (action == null || action.isBlank()) ? "MOVE" : action;
        this.cost = cost;
        this.requiredInventory = requiredInventory;
    }

    /*
    Comprueba si la transicion aplica desde current (mismo estado origen y llave suficiente).
    */
    public boolean isApplicable(State current) {
        return current != null && current.equals(from) && current.inventory >= requiredInventory;
    }
}
