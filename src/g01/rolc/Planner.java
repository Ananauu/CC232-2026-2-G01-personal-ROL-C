package g01.rolc;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;

/*
Planificador de costo uniforme (S13): PlanCosts es la fuente de verdad y la frontera es una vista derivada.
   Descarta entradas obsoletas al extraer y solo confirma el plan tras revalidarlo paso a paso.
*/
public final class Planner {

    public PlanResult publishPlan(
            State start,
            State goal,
            Map<State, List<Transition>> adjacency,
            FrontierQueue frontier) {
        if (start == null || goal == null || adjacency == null || frontier == null) {
            throw new IllegalArgumentException("Argumentos nulos no permitidos en publishPlan.");
        }

        PlanCosts costs = new PlanCosts();
        ChainedHashMap<State, Transition> parentEdge = new ChainedHashMap<>();
        ChainedHashMap<State, Boolean> closed = new ChainedHashMap<>();

        long proposalSeq = 0L;
        costs.recordBest(start, 0L);
        frontier.add(new FrontierEntry(0L, start, proposalSeq++));

        int expanded = 0;
        int discardedObsolete = 0;
        int maxWidth = frontier.size();

        while (!frontier.isEmpty()) {
            maxWidth = Math.max(maxWidth, frontier.size());
            FrontierEntry current = frontier.poll();

            if (closed.containsKey(current.state) || current.cost != costs.getBestCost(current.state)) {
                discardedObsolete++;
                continue;
            }

            closed.put(current.state, Boolean.TRUE);
            expanded++;

            if (current.state.equals(goal)) {
                List<Transition> plan = reconstructPlan(start, goal, parentEdge);
                verifyPlanCost(start, goal, plan, current.cost);
                costs.verifyInvariants();
                return new PlanResult(
                        true,
                        current.cost,
                        expanded,
                        discardedObsolete,
                        frontier.comparisons(),
                        maxWidth,
                        plan);
            }

            List<Transition> edges = adjacency.getOrDefault(current.state, List.of());
            for (Transition edge : edges) {
                if (!edge.isApplicable(current.state)) {
                    continue;
                }
                long nextCost = Math.addExact(current.cost, edge.cost);
                if (costs.recordBest(edge.to, nextCost)) {
                    parentEdge.put(edge.to, edge);
                    frontier.add(new FrontierEntry(nextCost, edge.to, proposalSeq++));
                }
            }
        }

        costs.verifyInvariants();
        return new PlanResult(
                false,
                -1L,
                expanded,
                discardedObsolete,
                frontier.comparisons(),
                maxWidth,
                List.of());
    }

    private List<Transition> reconstructPlan(
            State start,
            State goal,
            ChainedHashMap<State, Transition> parentEdge) {
        List<Transition> reversed = new ArrayList<>();
        State cur = goal;
        while (!cur.equals(start)) {
            Transition edge = parentEdge.get(cur);
            if (edge == null) {
                throw new IllegalStateException("Cadena de predecesores rota en " + cur);
            }
            reversed.add(edge);
            cur = edge.from;
        }
        Collections.reverse(reversed);
        return reversed;
    }

    /*
    Revalida cada transicion desde start hasta goal y verifica que la suma coincida con expectedCost.
    */
    public static void verifyPlanCost(State start, State goal, List<Transition> plan, long expectedCost) {
        if (start == null || goal == null || plan == null) {
            throw new IllegalArgumentException("Argumentos nulos no permitidos en verifyPlanCost.");
        }
        State cur = start;
        long sum = 0L;
        for (Transition step : plan) {
            if (step == null || !step.isApplicable(cur)) {
                throw new IllegalStateException("Transicion invalida en verificacion: " + (step == null ? "null" : step.id));
            }
            sum = Math.addExact(sum, step.cost);
            cur = step.to;
        }
        if (!cur.equals(goal)) {
            throw new IllegalStateException("El plan verificado no termina en la meta: " + cur);
        }
        if (sum != expectedCost) {
            throw new IllegalStateException("Suma de costos (" + sum + ") != esperado (" + expectedCost + ").");
        }
    }
}
