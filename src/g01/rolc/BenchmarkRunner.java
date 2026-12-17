package g01.rolc;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public final class BenchmarkRunner {

    public static void main(String[] args) throws IOException {
        Path rawDir = Path.of("results", "raw");
        Files.createDirectories(rawDir);

        runPrincipalCampaign(rawDir.resolve("principal.csv"));
        runCs166Campaign(rawDir.resolve("cs166.csv"));
        runMicroBenchmarks(rawDir.resolve("microbenchmarks.csv"));
        System.out.println("BENCHMARK_OK: principal.csv, cs166.csv y microbenchmarks.csv generados.");
    }

    private static void runPrincipalCampaign(Path outCsv) throws IOException {
        int[] sizes = { 32, 128, 512, 2048, 4096 };
        String[] regimes = { "normal", "estructurado", "adversarial" };
        Planner planner = new Planner();

        StringBuilder sb = new StringBuilder();
        sb.append(
                "variant,size,regime,reachable,total_cost,expanded,discarded_obsolete,comparisons,max_frontier_width,time_us\n");

        for (int size : sizes) {
            for (String regime : regimes) {
                GraphCase gc = buildGraph(size, regime);
                long t0 = System.nanoTime();
                PlanResult lin = planner.publishPlan(gc.start, gc.goal, gc.adj, new LinearFrontier());
                long linUs = (System.nanoTime() - t0) / 1000L;

                long t1 = System.nanoTime();
                PlanResult bin = planner.publishPlan(gc.start, gc.goal, gc.adj, new PlanFrontier());
                long binUs = (System.nanoTime() - t1) / 1000L;

                verifyEquivalence(lin, bin, size, regime);
                appendRow(sb, "LinearFrontier", size, regime, lin, linUs);
                appendRow(sb, "BinaryHeapFrontier", size, regime, bin, binUs);
            }
        }
        Files.writeString(outCsv, sb.toString());
    }

    private static void runCs166Campaign(Path outCsv) throws IOException {
        int[] sizes = { 32, 128, 512, 2048, 4096 };
        String[] regimes = { "normal", "estructurado", "adversarial" };
        Planner planner = new Planner();

        StringBuilder sb = new StringBuilder();
        sb.append(
                "variant,size,regime,reachable,total_cost,expanded,discarded_obsolete,comparisons,max_frontier_width,time_us\n");

        for (int size : sizes) {
            for (String regime : regimes) {
                GraphCase gc = buildGraph(size, regime);
                long t0 = System.nanoTime();
                PlanResult bin = planner.publishPlan(gc.start, gc.goal, gc.adj, new PlanFrontier());
                long binUs = (System.nanoTime() - t0) / 1000L;

                long t1 = System.nanoTime();
                PlanResult pair = planner.publishPlan(gc.start, gc.goal, gc.adj, new PairingHeapFrontier());
                long pairUs = (System.nanoTime() - t1) / 1000L;

                verifyEquivalence(bin, pair, size, regime);
                appendRow(sb, "BinaryHeapFrontier", size, regime, bin, binUs);
                appendRow(sb, "PairingHeapFrontier", size, regime, pair, pairUs);
            }
        }
        Files.writeString(outCsv, sb.toString());
    }

    private static void runMicroBenchmarks(Path outCsv) throws IOException {
        int n = 4096;
        FrontierEntry[] entries = new FrontierEntry[n];
        State[] states = new State[n];
        for (int i = 0; i < n; i++) {
            states[i] = new State("S" + i, i % 3);
            entries[i] = new FrontierEntry(n - i, states[i], i);
        }

        long t0 = System.nanoTime();
        PlanFrontier heapified = PlanFrontier.heapifyFrom(entries);
        long heapifyUs = (System.nanoTime() - t0) / 1000L;

        long t1 = System.nanoTime();
        PlanFrontier incremental = new PlanFrontier();
        for (FrontierEntry e : entries) {
            incremental.add(e);
        }
        long incUs = (System.nanoTime() - t1) / 1000L;

        java.util.Set<State> hashSet = new java.util.HashSet<>();
        long t2 = System.nanoTime();
        for (State s : states) {
            hashSet.add(s);
        }
        for (State s : states) {
            hashSet.contains(s);
        }
        long hashUs = (System.nanoTime() - t2) / 1000L;

        java.util.Set<State> treeSet = new java.util.TreeSet<>();
        long t3 = System.nanoTime();
        for (State s : states) {
            treeSet.add(s);
        }
        for (State s : states) {
            treeSet.contains(s);
        }
        long treeUs = (System.nanoTime() - t3) / 1000L;

        StringBuilder sb = new StringBuilder();
        sb.append("benchmark,n,comparisons,time_us\n");
        sb.append("heapifyFrom_On,").append(n).append(',').append(heapified.comparisons()).append(',').append(heapifyUs)
                .append('\n');
        sb.append("incrementalAdd_Onlogn,").append(n).append(',').append(incremental.comparisons()).append(',')
                .append(incUs).append('\n');
        sb.append("HashSet_add_contains,").append(n).append(",0,").append(hashUs).append('\n');
        sb.append("TreeSet_add_contains,").append(n).append(",0,").append(treeUs).append('\n');
        Files.writeString(outCsv, sb.toString());
    }

    private static void verifyEquivalence(PlanResult a, PlanResult b, int size, String regime) {
        if (a.reachable != b.reachable || a.totalCost != b.totalCost || a.expandedNodes != b.expandedNodes) {
            throw new IllegalStateException(
                    "Desajuste de equivalencia en (" + size + ", " + regime + "): "
                            + a.totalCost + " vs " + b.totalCost);
        }
    }

    private static void appendRow(StringBuilder sb, String variant, int size, String regime, PlanResult r,
            long timeUs) {
        sb.append(variant).append(',')
                .append(size).append(',')
                .append(regime).append(',')
                .append(r.reachable).append(',')
                .append(r.totalCost).append(',')
                .append(r.expandedNodes).append(',')
                .append(r.discardedObsolete).append(',')
                .append(r.comparisons).append(',')
                .append(r.maxFrontierWidth).append(',')
                .append(timeUs).append('\n');
    }

    private static final class GraphCase {
        final State start;
        final State goal;
        final Map<State, List<Transition>> adj;

        GraphCase(State start, State goal, Map<State, List<Transition>> adj) {
            this.start = start;
            this.goal = goal;
            this.adj = adj;
        }
    }

    private static GraphCase buildGraph(int size, String regime) {
        Map<State, List<Transition>> adj = new HashMap<>();
        State[] nodes = new State[size];
        for (int i = 0; i < size; i++) {
            nodes[i] = new State("N" + i, (i == size - 1) ? 1 : 0);
            adj.put(nodes[i], new ArrayList<>());
        }

        int edgeId = 0;
        for (int i = 0; i < size - 1; i++) {
            int baseCost = "estructurado".equals(regime) ? (i > size / 2 ? 10 : 2) : 3;
            adj.get(nodes[i]).add(new Transition("e" + (edgeId++), nodes[i], nodes[i + 1], "STEP", baseCost, 0));

            if ("normal".equals(regime) && i + 2 < size) {
                adj.get(nodes[i]).add(new Transition("e" + (edgeId++), nodes[i], nodes[i + 2], "SKIP", 5, 0));
            } else if ("estructurado".equals(regime) && i + 4 < size) {
                adj.get(nodes[i]).add(new Transition("e" + (edgeId++), nodes[i], nodes[i + 4], "SHORTCUT", 25, 0));
            } else if ("adversarial".equals(regime)) {

                if (i + 3 < size) {
                    adj.get(nodes[i]).add(new Transition("e" + (edgeId++), nodes[i], nodes[i + 3], "BAD", 50, 0));
                }
                if (i + 2 < size) {
                    adj.get(nodes[i]).add(new Transition("e" + (edgeId++), nodes[i], nodes[i + 2], "BETTER", 4, 0));
                }
            }
        }
        return new GraphCase(nodes[0], nodes[size - 1], adj);
    }
}
