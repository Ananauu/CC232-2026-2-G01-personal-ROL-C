package g01.rolc;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;

/*
Pruebas unitarias, de invariantes y de borde del Rol C (S02, S07, S10, S13, CS166 y EDGE).
*/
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
            throw new AssertionError("Fallo de asercion: " + msg);
        }
    }

    private static void assertThrows(Class<? extends Throwable> expected, Runnable action, String msg) {
        try {
            action.run();
        } catch (Throwable t) {
            if (expected.isInstance(t)) {
                return;
            }
            throw new AssertionError(msg + " (lanzo " + t.getClass().getSimpleName() + " en vez de "
                    + expected.getSimpleName() + ")");
        }
        throw new AssertionError(msg + " (no lanzo " + expected.getSimpleName() + ")");
    }

    private static void testS02() {
        ActionHistory.SLList sl = new ActionHistory.SLList();
        ActionHistory.DLList dl = new ActionHistory.DLList();

        /*
        Lista vacia e indices fuera de rango
        */
        sl.verifyInvariants();
        dl.verifyInvariants();
        assertThrows(IndexOutOfBoundsException.class, () -> sl.removeCheckpoint(0), "SLList vacia debe rechazar retiro");
        assertThrows(IndexOutOfBoundsException.class, () -> dl.removeCheckpoint(0), "DLList vacia debe rechazar retiro");
        assertThrows(NoSuchElementException.class, () -> dl.removeCheckpoint((ActionHistory.DLList.Node) null),
                "DLList debe rechazar nodo nulo");

        /*
        Singleton: retirar el unico elemento
        */
        sl.addLast("cp1");
        ActionHistory.DLList.Node only = dl.addLast("cp1");
        assertTrue("cp1".equals(sl.removeCheckpoint(0)), "SLList debe retirar unico elemento");
        assertTrue("cp1".equals(dl.removeCheckpoint(only)), "DLList debe retirar unico elemento");
        assertTrue(sl.isEmpty() && dl.isEmpty(), "Ambas listas deben quedar vacias");
        sl.verifyInvariants();
        dl.verifyInvariants();

        /*
        Evitar NullPointerException si se intenta retirar dos veces el mismo nodo
        */
        assertThrows(NoSuchElementException.class, () -> dl.removeCheckpoint(only),
                "DLList debe rechazar retiro repetido del mismo nodo");

        /*
        Retiro intermedio con referencia conocida y comparacion de orden
        */
        for (String cp : List.of("A", "B", "C", "D")) {
            sl.addLast(cp);
            dl.addLast(cp);
        }
        ActionHistory.DLList.Node mid = dl.getNode(2);
        assertTrue("C".equals(sl.removeCheckpoint(2)), "SLList debe retirar intermedio C");
        assertTrue("C".equals(dl.removeCheckpoint(mid)), "DLList debe retirar nodo conocido C en O(1)");
        assertTrue(sl.toList().equals(dl.toList()), "SLList y DLList deben conservar el mismo orden");
        assertTrue(sl.toList().equals(List.of("A", "B", "D")), "El orden restante debe ser [A, B, D]");
        assertThrows(IndexOutOfBoundsException.class, () -> sl.removeCheckpoint(3), "Indice fuera de rango en SLList");
        sl.verifyInvariants();
        dl.verifyInvariants();
        System.out.println("[S02] OK");
    }

    private static void testS07() {
        /*
        Frontera vacia y entradas nulas
        */
        PlanFrontier empty = new PlanFrontier();
        assertTrue(empty.peek() == null, "peek en frontera vacia debe devolver null");
        assertThrows(NoSuchElementException.class, empty::popCandidate, "popCandidate en vacia debe lanzar excepcion");
        assertThrows(IllegalArgumentException.class, () -> empty.add(null), "add(null) debe lanzar excepcion");
        assertThrows(IllegalArgumentException.class, () -> PlanFrontier.heapifyFrom(null),
                "heapifyFrom(null) debe lanzar excepcion");
        assertThrows(IllegalArgumentException.class,
                () -> PlanFrontier.heapifyFrom(new FrontierEntry[] { null }),
                "heapifyFrom con elemento nulo debe lanzar excepcion");

        State s1 = new State("A", 0);
        State s2 = new State("B", 0);
        State s3 = new State("C", 0);

        FrontierEntry[] batch = new FrontierEntry[] {
                new FrontierEntry(10, s2, 2),
                new FrontierEntry(10, s1, 1),
                new FrontierEntry(10, s1, 0),
                new FrontierEntry(5, s3, 3)
        };
        PlanFrontier heapify = PlanFrontier.heapifyFrom(batch);
        PlanFrontier incremental = new PlanFrontier();
        for (FrontierEntry e : batch) {
            incremental.add(e);
            incremental.verifyHeapProperty();
        }
        heapify.verifyHeapProperty();

        /*
        Mejora tardia con costo menor que los anteriores
        */
        FrontierEntry late = new FrontierEntry(3, s2, 4);
        heapify.add(late);
        incremental.add(late);
        heapify.verifyHeapProperty();
        incremental.verifyHeapProperty();

        List<FrontierEntry> extractedHeapify = new ArrayList<>();
        List<FrontierEntry> extractedInc = new ArrayList<>();
        while (!heapify.isEmpty()) {
            FrontierEntry a = heapify.popCandidate();
            FrontierEntry b = incremental.popCandidate();
            heapify.verifyHeapProperty();
            incremental.verifyHeapProperty();
            assertTrue(a.compareTo(b) == 0, "Heapify e inserciones deben extraer en identico orden total");
            extractedHeapify.add(a);
            extractedInc.add(b);
        }
        assertTrue(extractedHeapify.size() == 5 && extractedInc.size() == 5,
                "El multiconjunto extraido debe conservar los 5 elementos");
        assertTrue(extractedHeapify.get(0).cost == 3 && extractedHeapify.get(2).proposalId == 0
                && extractedHeapify.get(3).proposalId == 1,
                "El desempate por estado y numero de propuesta debe ser determinista");
        System.out.println("[S07] OK");
    }

    private static void testS10() {
        PlanCosts costs = new PlanCosts();
        State sWithoutKey = new State("N1", 0);
        State sWithKey = new State("N1", 1);
        State absent = new State("AUSENTE", 0);

        /*
        Consulta de ausente y entradas invalidas sin tocar el estado
        */
        assertTrue(!costs.containsState(absent), "Estado ausente no debe figurar");
        assertThrows(IllegalArgumentException.class, () -> costs.getBestCost(absent),
                "getBestCost de ausente debe lanzar excepcion");
        assertThrows(IllegalArgumentException.class, () -> costs.recordBest(null, 5),
                "Estado nulo debe ser rechazado");
        assertThrows(IllegalArgumentException.class, () -> costs.recordBest(sWithKey, -1),
                "Costo negativo debe ser rechazado");
        assertTrue(costs.uniqueHashCount() == 0 && costs.uniqueOrderedCount() == 0,
                "Entradas invalidas no deben mutar los indices");

        /*
        Actualizaciones: inicial, peor, igual y mejora
        */
        assertTrue(costs.recordBest(sWithKey, 20), "Primera insercion debe registrar");
        assertTrue(!costs.recordBest(sWithKey, 25), "Costo peor no debe actualizar");
        assertTrue(!costs.recordBest(sWithKey, 20), "Costo igual no debe actualizar");
        assertTrue(costs.recordBest(sWithKey, 12), "Costo mejor debe actualizar");
        assertTrue(costs.getBestCost(sWithKey) == 12, "Mejor costo debe ser 12");
        assertTrue(costs.getFrequency(sWithKey) == 4, "Frecuencia debe ser 4");

        /*
        Misma posicion con distinto inventario debe quedar separada
        */
        assertTrue(costs.recordBest(sWithoutKey, 30), "Misma posicion con distinto inventario es clave nueva");
        assertTrue(costs.getBestCost(sWithoutKey) == 30 && costs.getBestCost(sWithKey) == 12,
                "Ambos inventarios deben conservar sus costos independientes");
        assertTrue(costs.uniqueHashCount() == 2 && costs.uniqueOrderedCount() == 2,
                "Unicidad exacta en ChainedHashMap y AvlOrderedSet");
        costs.verifyInvariants();
        System.out.println("[S10] OK");
    }

    private static void testS13() {
        State start = new State("S", 0);
        State mid = new State("M", 0);
        State keyRoom = new State("K", 1);
        State goal = new State("G", 1);
        State goalNoKey = new State("G", 0);

        Map<State, List<Transition>> adj = new HashMap<>();
        adj.put(start, List.of(
                new Transition("t1", start, mid, "GO_M", 2, 0),
                new Transition("t2", start, keyRoom, "GET_KEY", 5, 0),
                new Transition("t_fake", start, goalNoKey, "GO_G_NO_KEY", 1, 0)));
        adj.put(mid, List.of(
                new Transition("t3", mid, keyRoom, "SHORTCUT_KEY", 1, 0)));
        adj.put(keyRoom, List.of(
                new Transition("t4", keyRoom, goal, "OPEN_DOOR", 4, 1)));

        Planner planner = new Planner();
        PlanResult binaryRes = planner.publishPlan(start, goal, adj, new PlanFrontier());
        assertTrue(binaryRes.reachable && binaryRes.totalCost == 7, "Costo optimo debe ser 7 (no aceptar G sin llave)");
        assertTrue(binaryRes.discardedObsolete >= 1, "Debe descartar al menos 1 entrada obsoleta");

        /*
        Intercalar mejora, candidato obsoleto y fallo invalido conservando la revision previa
        */
        PlanCosts ledger = new PlanCosts();
        PlanFrontier frontier = new PlanFrontier();
        assertTrue(ledger.recordBest(keyRoom, 5), "Alta inicial en ledger");
        frontier.add(new FrontierEntry(5, keyRoom, 1));
        assertTrue(ledger.recordBest(keyRoom, 3), "Mejora en ledger");
        frontier.add(new FrontierEntry(3, keyRoom, 2));
        assertThrows(IllegalArgumentException.class, () -> ledger.recordBest(keyRoom, -5),
                "Operacion invalida debe rechazarse");
        assertTrue(ledger.getBestCost(keyRoom) == 3 && ledger.uniqueHashCount() == 1 && frontier.size() == 2,
                "La fuente de verdad y la frontera deben conservar la revision anterior tras fallo");
        FrontierEntry valid = frontier.popCandidate();
        FrontierEntry obsolete = frontier.popCandidate();
        assertTrue(valid.cost == ledger.getBestCost(keyRoom) && obsolete.cost != ledger.getBestCost(keyRoom),
                "La entrada vigente coincide con ledger y la obsoleta queda identificada");
        ledger.verifyInvariants();

        /*
        Verificar que verifyPlanCost detecte suma inconsistente
        */
        List<Transition> hugePlan = List.of(
                new Transition("ov1", start, mid, "HUGE1", Integer.MAX_VALUE, 0),
                new Transition("ov2", mid, goal, "HUGE2", Integer.MAX_VALUE, 0));
        assertThrows(IllegalStateException.class,
                () -> Planner.verifyPlanCost(start, goal, hugePlan, 10L),
                "verifyPlanCost debe detectar suma distinta al costo esperado");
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

        /*
        Revisar propiedad de heap en PairingHeapFrontier con empates y consolidacion
        */
        PairingHeapFrontier ph = new PairingHeapFrontier();
        ph.add(new FrontierEntry(10, b, 2));
        ph.add(new FrontierEntry(10, a, 1));
        ph.add(new FrontierEntry(3, goal, 3));
        ph.add(new FrontierEntry(10, a, 0));
        ph.verifyHeapProperty();
        assertTrue(ph.poll().cost == 3, "PairingHeap debe extraer primero costo 3");
        ph.verifyHeapProperty();
        assertTrue(ph.poll().proposalId == 0, "Desempate en PairingHeap debe extraer propuesta #0");
        ph.verifyHeapProperty();

        Planner planner = new Planner();
        PlanResult bin = planner.publishPlan(start, goal, adj, new PlanFrontier());
        PlanResult pair = planner.publishPlan(start, goal, adj, new PairingHeapFrontier());

        assertTrue(bin.reachable && pair.reachable, "Ambos heaps deben alcanzar la meta");
        assertTrue(bin.totalCost == pair.totalCost && bin.totalCost == 7, "Costo optimo identico (7)");
        assertTrue(bin.expandedNodes == pair.expandedNodes, "Mismo numero de expansiones");
        assertTrue(bin.discardedObsolete == pair.discardedObsolete, "Mismo descarte de obsoletos");
        assertTrue(bin.steps.size() == pair.steps.size(), "Misma longitud de plan");
        System.out.println("[CS166] OK (Binary cmp=" + bin.comparisons + ", Pairing cmp=" + pair.comparisons + ")");
    }

    private static void testEdgeCases() {
        Planner planner = new Planner();

        /*
        Meta aislada sin camino
        */
        State s0 = new State("S0", 0);
        State s1 = new State("S1", 0);
        State isolatedGoal = new State("G_ISO", 0);
        Map<State, List<Transition>> adjUnreachable = new HashMap<>();
        adjUnreachable.put(s0, List.of(new Transition("u1", s0, s1, "STEP", 2, 0)));
        PlanResult unreach = planner.publishPlan(s0, isolatedGoal, adjUnreachable, new PairingHeapFrontier());
        assertTrue(!unreach.reachable && unreach.steps.isEmpty(), "Meta aislada no debe ser alcanzable");

        /*
        Inicio igual a meta
        */
        PlanResult trivial = planner.publishPlan(s0, s0, Map.of(), new PlanFrontier());
        assertTrue(trivial.reachable && trivial.totalCost == 0 && trivial.steps.isEmpty(),
                "Inicio igual a meta debe tener costo 0 y 0 pasos");

        /*
        Empate determinista: ambos heaps deben elegir la misma ruta (VIA_A antes que VIA_B)
        */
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
        assertTrue("tA".equals(tieBin.steps.get(0).id) && "tA".equals(tiePair.steps.get(0).id),
                "Desempate lexicografico debe elegir VIA_A en ambas fronteras");

        /*
        Ciclo de costo positivo
        */
        Map<State, List<Transition>> adjCycle = new HashMap<>();
        adjCycle.put(s0, List.of(new Transition("c1", s0, s1, "FORWARD", 2, 0)));
        adjCycle.put(s1, List.of(
                new Transition("c2", s1, s0, "BACK", 1, 0),
                new Transition("c3", s1, g, "EXIT", 4, 0)));
        PlanResult cycleRes = planner.publishPlan(s0, g, adjCycle, new PairingHeapFrontier());
        assertTrue(cycleRes.reachable && cycleRes.totalCost == 6, "Ciclo positivo debe terminar con costo 6");

        /*
        Puerta bloqueada sin llave
        */
        State gWithKey = new State("G", 1);
        Map<State, List<Transition>> adjLocked = new HashMap<>();
        adjLocked.put(s0, List.of(new Transition("lock", s0, gWithKey, "LOCKED_DOOR", 1, 1)));
        PlanResult lockedRes = planner.publishPlan(s0, gWithKey, adjLocked, new PlanFrontier());
        assertTrue(!lockedRes.reachable, "Puerta que exige llave no debe ser aplicable con inventario 0");

        System.out.println("[EDGE] OK");
    }
}
