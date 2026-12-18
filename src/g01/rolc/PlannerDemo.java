package g01.rolc;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/*
Demostracion por consola del modulo Rol C con llave, puerta y las tres fronteras.
*/
public final class PlannerDemo {

    public static void main(String[] args) {
        State start = new State("S", 0);
        State hall = new State("H", 0);
        State keyRoom = new State("K", 1);
        State goal = new State("G", 1);

        Map<State, List<Transition>> adj = new HashMap<>();
        adj.put(start, List.of(
                new Transition("t1", start, hall, "MOVE_H", 2, 0),
                new Transition("t2", start, keyRoom, "DIRECT_KEY", 6, 0)));
        adj.put(hall, List.of(
                new Transition("t3", hall, keyRoom, "TAKE_KEY", 1, 0)));
        adj.put(keyRoom, List.of(
                new Transition("t4", keyRoom, goal, "OPEN_DOOR", 4, 1)));

        Planner planner = new Planner();
        PlanResult lin = planner.publishPlan(start, goal, adj, new LinearFrontier());
        PlanResult bin = planner.publishPlan(start, goal, adj, new PlanFrontier());
        PlanResult pair = planner.publishPlan(start, goal, adj, new PairingHeapFrontier());

        System.out.println("=== Demo Rol C: Planificacion con llave y puerta ===");
        System.out.println("Inicio: " + start + " -> Meta: " + goal);
        printSummary("LinearFrontier     ", lin);
        printSummary("BinaryHeapFrontier ", bin);
        printSummary("PairingHeapFrontier", pair);

        System.out.println("Plan optimo verificado:");
        long acc = 0L;
        for (int i = 0; i < bin.steps.size(); i++) {
            Transition t = bin.steps.get(i);
            acc += t.cost;
            System.out.println("  Paso " + (i + 1) + ": " + t.from + " --(" + t.action + ", costo=" + t.cost
                    + ")--> " + t.to + " [acum=" + acc + "]");
        }
    }

    private static void printSummary(String name, PlanResult r) {
        System.out.println(name + " | alcanzable=" + r.reachable
                + " | costo=" + r.totalCost
                + " | expandidos=" + r.expandedNodes
                + " | obsoletos=" + r.discardedObsolete
                + " | comparaciones=" + r.comparisons
                + " | ancho_max=" + r.maxFrontierWidth);
    }
}
