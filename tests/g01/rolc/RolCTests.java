package g01.rolc;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public final class RolCTests {

    public static void main(String[] args) {
        String selected = "ALL";
        for (int i = 0; i < args.length; i++) {
            if ("--case".equals(args[i]) && i + 1 < args.length) {
                selected = args[i + 1].toUpperCase();
            }
        }

        switch (selected) {
            case "S02" -> testS02();
            case "S07" -> testS07();
            case "S10" -> testS10();
            case "S13" -> testS13();
            case "CS166" -> testCS166();
            case "EDGE" -> testEdgeCases();
            case "ALL" -> {
                testS02();
                testS07();
                testS10();
                testS13();
                testCS166();
                testEdgeCases();
            }
            default -> throw new IllegalArgumentException("Caso desconocido: " + selected);
        }
        System.out.println("PASS: " + selected);
    }

    private static void assertTrue(boolean cond, String msg) {
        if (!cond) {
            throw new AssertionError("Fallo de aserción: " + msg);
        }
    }

    private static void testS02() {
        ActionHistory.SLList sl = new ActionHistory.SLList();
        ActionHistory.DLList dl = new ActionHistory.DLList();

        sl.addLast("cp1");
        dl.addLast("cp1");
        assertTrue("cp1".equals(sl.removeCheckpoint(0)), "SLList debe retirar unico elemento");
        assertTrue("cp1".equals(dl.removeCheckpoint(0)), "DLList debe retirar unico elemento");
        sl.verifyInvariants();
        dl.verifyInvariants();

        for (String cp : List.of("A", "B", "C", "D")) {
            sl.addLast(cp);
            dl.addLast(cp);
        }
        ActionHistory.DLList.Node mid = dl.getNode(2);
        assertTrue("C".equals(sl.removeCheckpoint(2)), "SLList debe retirar intermedio C");
        assertTrue("C".equals(dl.removeCheckpoint(mid)), "DLList debe retirar nodo conocido C en O(1)");
        assertTrue(sl.toList().equals(dl.toList()), "SLList y DLList deben conservar el mismo orden");
        sl.verifyInvariants();
        dl.verifyInvariants();
        System.out.println("[S02] OK");
    }

    private static void testS07() {
        State s1 = new State("A", 0);
        State s2 = new State("B", 0);
        State s3 = new State("C", 0);

        FrontierEntry[] batch = new FrontierEntry[] {
                new FrontierEntry(10, s2, 2),
                new FrontierEntry(10, s1, 1),
                new FrontierEntry(5, s3, 3)
        };
        PlanFrontier heapify = PlanFrontier.heapifyFrom(batch);
        PlanFrontier incremental = new PlanFrontier();
        for (FrontierEntry e : batch) {
            incremental.add(e);
        }
        heapify.verifyHeapProperty();
        incremental.verifyHeapProperty();

        heapify.add(new FrontierEntry(3, s2, 4));
        incremental.add(new FrontierEntry(3, s2, 4));

        while (!heapify.isEmpty()) {
            FrontierEntry a = heapify.popCandidate();
            FrontierEntry b = incremental.popCandidate();
            assertTrue(a.compareTo(b) == 0, "Heapify e inserciones deben extraer en el mismo orden");
        }
        System.out.println("[S07] OK");
    }

    private static void testS10() {
        PlanCosts costs = new PlanCosts();
        State s = new State("N1", 1);

        assertTrue(costs.recordBest(s, 20), "Primera insercion debe registrar");
        assertTrue(!costs.recordBest(s, 25), "Costo peor no debe actualizar");
        assertTrue(costs.recordBest(s, 12), "Costo mejor debe actualizar");
        assertTrue(costs.getBestCost(s) == 12, "Mejor costo debe ser 12");
        assertTrue(costs.getFrequency(s) == 3, "Frecuencia debe ser 3");
        assertTrue(costs.uniqueHashCount() == 1 && costs.uniqueOrderedCount() == 1, "Unicidad en ambos Set");
        System.out.println("[S10] OK");
    }

    private static void testS13() {
        State start = new State("S", 0);
        State mid = new State("M", 0);
        State keyRoom = new State("K", 1);
        State goal = new State("G", 1);

        Map<State, List<Transition>> adj = new HashMap<>();
        adj.put(start, List.of(
                new Transition("t1", start, mid, "GO_M", 2, 0),
                new Transition("t2", start, keyRoom, "GET_KEY", 5, 0)));
        adj.put(mid, List.of(
                new Transition("t3", mid, keyRoom, "SHORTCUT_KEY", 1, 0)));
        adj.put(keyRoom, List.of(
                new Transition("t4", keyRoom, goal, "OPEN_DOOR", 4, 1)));

        Planner planner = new Planner();
        PlanResult binaryRes = planner.publishPlan(start, goal, adj, new PlanFrontier());
        assertTrue(binaryRes.reachable && binaryRes.totalCost == 7, "Costo optimo debe ser 7");
        assertTrue(binaryRes.discardedObsolete >= 1, "Debe descartar al menos 1 entrada obsoleta");
        System.out.println("[S13] OK");
    }

    private static void testCS166() {
        State start = new State("S", 0);
        State a = new State("A", 0);
        State b = new State("B", 0);
        State goal = new State("G", 0);

        Map<State, List<Transition>> adj = new HashMap<>();
        adj.put(start, List.of(
                new Transition("e1", start, a, "TO_A", 1, 0),
                new Transition("e2", start, b, "TO_B", 10, 0)));
        adj.put(a, List.of(
                new Transition("e3", a, b, "IMPROVE_B", 2, 0)));
        adj.put(b, List.of(
                new Transition("e4", b, goal, "TO_G", 4, 0)));

        Planner planner = new Planner();
        PlanResult bin = planner.publishPlan(start, goal, adj, new PlanFrontier());
        PlanResult pair = planner.publishPlan(start, goal, adj, new PairingHeapFrontier());

        assertTrue(bin.reachable && pair.reachable, "Ambos heaps deben alcanzar la meta");
        assertTrue(bin.totalCost == pair.totalCost && bin.totalCost == 7, "Costo optimo identico (7)");
        assertTrue(bin.expandedNodes == pair.expandedNodes, "Mismo numero de expansiones");
        assertTrue(bin.discardedObsolete == pair.discardedObsolete, "Mismo descarte de obsoletos");
        System.out.println("[CS166] OK (Binary cmp=" + bin.comparisons + ", Pairing cmp=" + pair.comparisons + ")");
    }

    private static void testEdgeCases() {
        Planner planner = new Planner();

        State s0 = new State("S0", 0);
        State s1 = new State("S1", 0);
        State isolatedGoal = new State("G_ISO", 0);
        Map<State, List<Transition>> adjUnreachable = new HashMap<>();
        adjUnreachable.put(s0, List.of(new Transition("u1", s0, s1, "STEP", 2, 0)));
        PlanResult unreach = planner.publishPlan(s0, isolatedGoal, adjUnreachable, new PairingHeapFrontier());
        assertTrue(!unreach.reachable, "Meta aislada no debe ser alcanzable");

        PlanResult trivial = planner.publishPlan(s0, s0, Map.of(), new PlanFrontier());
        assertTrue(trivial.reachable && trivial.totalCost == 0 && trivial.steps.isEmpty(),
                "Inicio igual a meta debe tener costo 0 y 0 pasos");

        State a = new State("A", 0);
        State b = new State("B", 0);
        State g = new State("G", 0);
        Map<State, List<Transition>> adjTie = new HashMap<>();
        adjTie.put(s0, List.of(
                new Transition("tB", s0, b, "VIA_B", 3, 0),
                new Transition("tA", s0, a, "VIA_A", 3, 0)));
        adjTie.put(a, List.of(new Transition("tAG", a, g, "TO_G", 2, 0)));
        adjTie.put(b, List.of(new Transition("tBG", b, g, "TO_G", 2, 0)));
        PlanResult tieBin = planner.publishPlan(s0, g, adjTie, new PlanFrontier());
        PlanResult tiePair = planner.publishPlan(s0, g, adjTie, new PairingHeapFrontier());
        assertTrue(tieBin.totalCost == 5 && tiePair.totalCost == 5, "Empate debe resolver costo 5");

        Map<State, List<Transition>> adjCycle = new HashMap<>();
        adjCycle.put(s0, List.of(new Transition("c1", s0, s1, "FORWARD", 2, 0)));
        adjCycle.put(s1, List.of(
                new Transition("c2", s1, s0, "BACK", 1, 0),
                new Transition("c3", s1, g, "EXIT", 4, 0)));
        PlanResult cycleRes = planner.publishPlan(s0, g, adjCycle, new PairingHeapFrontier());
        assertTrue(cycleRes.reachable && cycleRes.totalCost == 6, "Ciclo positivo debe terminar con costo 6");

        System.out.println("[EDGE] OK");
    }
}
