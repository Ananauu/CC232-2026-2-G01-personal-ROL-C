package g01.rolc;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;

/*
Runner de benchmarks del Rol C: campana principal, CS166 y microbenchmarks.
   Ejecuta 2 corridas de calentamiento y 5 repeticiones medidas reportando mediana e IQR.
*/
public final class BenchmarkRunner {

    private static final int WARMUP_RUNS = 2;
    private static final int MEASURED_RUNS = 5;
    private static final int FIXED_SEED = 42;
    private static final int[] SIZES = { 32, 128, 512, 2048, 4096 };
    private static final String[] REGIMES = { "normal", "estructurado", "adversarial" };

    public static void main(String[] args) throws IOException {
        String profile = "all";
        Path customOutput = null;

        for (int i = 0; i < args.length; i++) {
            if ("--profile".equals(args[i]) && i + 1 < args.length) {
                profile = args[++i].toLowerCase();
            } else if ("--output".equals(args[i]) && i + 1 < args.length) {
                customOutput = Path.of(args[++i]);
            }
        }

        Path rawDir = Path.of("results", "raw");
        Files.createDirectories(rawDir);

        switch (profile) {
            case "principal" -> {
                Path out = (customOutput != null) ? customOutput : rawDir.resolve("principal.csv");
                ensureParent(out);
                runPrincipalCampaign(out);
                System.out.println("BENCHMARK_OK: " + out);
            }
            case "cs166" -> {
                Path out = (customOutput != null) ? customOutput : rawDir.resolve("cs166.csv");
                ensureParent(out);
                runCs166Campaign(out);
                System.out.println("BENCHMARK_OK: " + out);
            }
            case "micro" -> {
                Path out = (customOutput != null) ? customOutput : rawDir.resolve("microbenchmarks.csv");
                ensureParent(out);
                runMicroBenchmarks(out);
                System.out.println("BENCHMARK_OK: " + out);
            }
            case "all" -> {
                runPrincipalCampaign(rawDir.resolve("principal.csv"));
                runCs166Campaign(rawDir.resolve("cs166.csv"));
                runMicroBenchmarks(rawDir.resolve("microbenchmarks.csv"));
                System.out.println("BENCHMARK_OK: principal.csv, cs166.csv y microbenchmarks.csv generados.");
            }
            default -> throw new IllegalArgumentException("Perfil desconocido: " + profile);
        }
    }

    private static void ensureParent(Path p) throws IOException {
        if (p.getParent() != null) {
            Files.createDirectories(p.getParent());
        }
    }

    private static void runPrincipalCampaign(Path outCsv) throws IOException {
        Planner planner = new Planner();
        String javaVer = System.getProperty("java.version");
        StringBuilder sb = new StringBuilder();
        sb.append("variant,size,regime,reachable,total_cost,expanded,discarded_obsolete,comparisons,max_frontier_width,median_time_us,iqr_time_us,seed,java_version,status\n");

        for (int size : SIZES) {
            for (String regime : REGIMES) {
                GraphCase gc = buildGraph(size, regime);
                TimedPlan lin = measurePlan(planner, gc, LinearFrontier::new);
                TimedPlan bin = measurePlan(planner, gc, PlanFrontier::new);
                verifyEquivalence(lin.result, bin.result, size, regime);

                appendRow(sb, "LinearFrontier", size, regime, lin, javaVer);
                appendRow(sb, "BinaryHeapFrontier", size, regime, bin, javaVer);
            }
        }
        Files.writeString(outCsv, sb.toString());
    }

    private static void runCs166Campaign(Path outCsv) throws IOException {
        Planner planner = new Planner();
        String javaVer = System.getProperty("java.version");
        StringBuilder sb = new StringBuilder();
        sb.append("variant,size,regime,reachable,total_cost,expanded,discarded_obsolete,comparisons,max_frontier_width,median_time_us,iqr_time_us,seed,java_version,status\n");

        for (int size : SIZES) {
            for (String regime : REGIMES) {
                GraphCase gc = buildGraph(size, regime);
                TimedPlan bin = measurePlan(planner, gc, PlanFrontier::new);
                TimedPlan pair = measurePlan(planner, gc, PairingHeapFrontier::new);
                verifyEquivalence(bin.result, pair.result, size, regime);

                appendRow(sb, "BinaryHeapFrontier", size, regime, bin, javaVer);
                appendRow(sb, "PairingHeapFrontier", size, regime, pair, javaVer);
            }
        }
        Files.writeString(outCsv, sb.toString());
    }

    private static void runMicroBenchmarks(Path outCsv) throws IOException {
        int n = 4096;
        String javaVer = System.getProperty("java.version");
        FrontierEntry[] entries = new FrontierEntry[n];
        State[] states = new State[n];
        for (int i = 0; i < n; i++) {
            states[i] = new State("S" + i, i % 2);
            entries[i] = new FrontierEntry(n - i, states[i], i);
        }

        TimedMicro heapify = measureMicro(() -> PlanFrontier.heapifyFrom(entries).comparisons());
        TimedMicro incAdd = measureMicro(() -> {
            PlanFrontier heap = new PlanFrontier();
            for (FrontierEntry e : entries) {
                heap.add(e);
            }
            return heap.comparisons();
        });
        TimedMicro hashOwn = measureMicro(() -> {
            ChainedHashMap<State, Boolean> map = new ChainedHashMap<>();
            for (State s : states) {
                map.put(s, Boolean.TRUE);
            }
            for (State s : states) {
                if (!map.containsKey(s)) {
                    throw new IllegalStateException("Fallo en ChainedHashMap");
                }
            }
            return map.comparisons();
        });
        TimedMicro avlOwn = measureMicro(() -> {
            AvlOrderedSet<State> set = new AvlOrderedSet<>();
            for (State s : states) {
                set.add(s);
            }
            for (State s : states) {
                if (!set.contains(s)) {
                    throw new IllegalStateException("Fallo en AvlOrderedSet");
                }
            }
            return set.comparisons();
        });

        StringBuilder sb = new StringBuilder();
        sb.append("benchmark,n,comparisons,median_time_us,iqr_time_us,seed,java_version,status\n");
        appendMicroRow(sb, "heapifyFrom_On", n, heapify, javaVer);
        appendMicroRow(sb, "incrementalAdd_Onlogn", n, incAdd, javaVer);
        appendMicroRow(sb, "ChainedHashSet_add_contains", n, hashOwn, javaVer);
        appendMicroRow(sb, "AvlOrderedSet_add_contains", n, avlOwn, javaVer);
        Files.writeString(outCsv, sb.toString());
    }

    private static TimedPlan measurePlan(Planner planner, GraphCase gc, Supplier<FrontierQueue> factory) {
        PlanResult last = null;
        for (int i = 0; i < WARMUP_RUNS; i++) {
            last = planner.publishPlan(gc.start, gc.goal, gc.adj, factory.get());
        }
        long[] times = new long[MEASURED_RUNS];
        for (int i = 0; i < MEASURED_RUNS; i++) {
            FrontierQueue q = factory.get();
            long t0 = System.nanoTime();
            PlanResult r = planner.publishPlan(gc.start, gc.goal, gc.adj, q);
            times[i] = (System.nanoTime() - t0) / 1000L;
            if (last != null && (r.totalCost != last.totalCost || r.comparisons != last.comparisons)) {
                throw new IllegalStateException("Conteo no determinista entre repeticiones.");
            }
            last = r;
        }
        Arrays.sort(times);
        long median = times[MEASURED_RUNS / 2];
        long iqr = times[3] - times[1];
        return new TimedPlan(last, median, iqr);
    }

    private static TimedMicro measureMicro(java.util.function.LongSupplier op) {
        long cmp = 0L;
        for (int i = 0; i < WARMUP_RUNS; i++) {
            cmp = op.getAsLong();
        }
        long[] times = new long[MEASURED_RUNS];
        for (int i = 0; i < MEASURED_RUNS; i++) {
            long t0 = System.nanoTime();
            cmp = op.getAsLong();
            times[i] = (System.nanoTime() - t0) / 1000L;
        }
        Arrays.sort(times);
        return new TimedMicro(cmp, times[MEASURED_RUNS / 2], times[3] - times[1]);
    }

    private static void verifyEquivalence(PlanResult a, PlanResult b, int size, String regime) {
        if (a.reachable != b.reachable
                || a.totalCost != b.totalCost
                || a.expandedNodes != b.expandedNodes
                || a.discardedObsolete != b.discardedObsolete) {
            throw new IllegalStateException(
                    "Desajuste de equivalencia en (" + size + ", " + regime + "): costo "
                            + a.totalCost + " vs " + b.totalCost
                            + ", expandidos " + a.expandedNodes + " vs " + b.expandedNodes);
        }
    }

    private static void appendRow(StringBuilder sb, String variant, int size, String regime, TimedPlan tp, String javaVer) {
        PlanResult r = tp.result;
        sb.append(variant).append(',')
                .append(size).append(',')
                .append(regime).append(',')
                .append(r.reachable).append(',')
                .append(r.totalCost).append(',')
                .append(r.expandedNodes).append(',')
                .append(r.discardedObsolete).append(',')
                .append(r.comparisons).append(',')
                .append(r.maxFrontierWidth).append(',')
                .append(tp.medianUs).append(',')
                .append(tp.iqrUs).append(',')
                .append(FIXED_SEED).append(',')
                .append(javaVer).append(",OK\n");
    }

    private static void appendMicroRow(StringBuilder sb, String name, int n, TimedMicro tm, String javaVer) {
        sb.append(name).append(',')
                .append(n).append(',')
                .append(tm.comparisons).append(',')
                .append(tm.medianUs).append(',')
                .append(tm.iqrUs).append(',')
                .append(FIXED_SEED).append(',')
                .append(javaVer).append(",OK\n");
    }

    private static final class TimedPlan {
        final PlanResult result;
        final long medianUs;
        final long iqrUs;

        TimedPlan(PlanResult result, long medianUs, long iqrUs) {
            this.result = result;
            this.medianUs = medianUs;
            this.iqrUs = iqrUs;
        }
    }

    private static final class TimedMicro {
        final long comparisons;
        final long medianUs;
        final long iqrUs;

        TimedMicro(long comparisons, long medianUs, long iqrUs) {
            this.comparisons = comparisons;
            this.medianUs = medianUs;
            this.iqrUs = iqrUs;
        }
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

    /*
    Genera los tres regimenes deterministicos: rejilla con llave (normal),
       corredor con atajos caros (estructurado) y embudo con relajaciones tardias (adversarial).
    */
    private static GraphCase buildGraph(int size, String regime) {
        return switch (regime) {
            case "normal" -> buildNormalGridWithKey(size);
            case "estructurado" -> buildStructuredCorridor(size);
            case "adversarial" -> buildAdversarialFunnel(size);
            default -> throw new IllegalArgumentException("Regimen desconocido: " + regime);
        };
    }

    private static GraphCase buildNormalGridWithKey(int size) {
        int cells = Math.max(4, size / 2);
        int cols = (int) Math.ceil(Math.sqrt(cells));
        int keyCell = cells / 2;
        int goalCell = cells - 1;

        Map<State, List<Transition>> adj = new HashMap<>();
        State[] inv0 = new State[cells];
        State[] inv1 = new State[cells];
        for (int i = 0; i < cells; i++) {
            inv0[i] = new State("C" + i, 0);
            inv1[i] = new State("C" + i, 1);
            adj.put(inv0[i], new ArrayList<>());
            adj.put(inv1[i], new ArrayList<>());
        }

        int edgeId = 0;
        for (int i = 0; i < cells; i++) {
            int r = i / cols;
            int c = i % cols;
            int[] neighbors = {
                    (c + 1 < cols && i + 1 < cells) ? i + 1 : -1,
                    (c > 0) ? i - 1 : -1,
                    (i + cols < cells) ? i + cols : -1,
                    (r > 0) ? i - cols : -1
            };
            for (int nb : neighbors) {
                if (nb < 0) {
                    continue;
                }
                int cost = 1 + ((r + c + nb) % 4);
                if (nb != goalCell) {
                    adj.get(inv0[i]).add(new Transition("n0_" + (edgeId++), inv0[i], inv0[nb], "MOVE", cost, 0));
                }
                int req = (nb == goalCell) ? 1 : 0;
                adj.get(inv1[i]).add(new Transition("n1_" + (edgeId++), inv1[i], inv1[nb],
                        (nb == goalCell) ? "OPEN_DOOR" : "MOVE", cost, req));
            }
        }
        adj.get(inv0[keyCell]).add(new Transition("key_" + (edgeId++), inv0[keyCell], inv1[keyCell], "TAKE_KEY", 1, 0));
        return new GraphCase(inv0[0], inv1[goalCell], adj);
    }

    private static GraphCase buildStructuredCorridor(int size) {
        int lanes = Math.max(4, (int) Math.round(Math.sqrt(size / 2.0)));
        int layers = Math.max(4, size / lanes);
        int total = lanes * layers;

        Map<State, List<Transition>> adj = new HashMap<>();
        State[] nodes = new State[total];
        for (int i = 0; i < total; i++) {
            nodes[i] = new State("L" + (i / lanes) + "_W" + (i % lanes), (i == total - 1) ? 1 : 0);
            adj.put(nodes[i], new ArrayList<>());
        }

        int edgeId = 0;
        for (int layer = 0; layer < layers; layer++) {
            int stepCost = (layer >= (3 * layers) / 4) ? 20 : 2;
            for (int w = 0; w < lanes; w++) {
                int u = layer * lanes + w;
                if (w + 1 < lanes) {
                    adj.get(nodes[u]).add(new Transition("sc_" + (edgeId++), nodes[u], nodes[u + 1], "SHIFT", 1, 0));
                }
                if (w > 0) {
                    adj.get(nodes[u]).add(new Transition("sc_" + (edgeId++), nodes[u], nodes[u - 1], "SHIFT", 1, 0));
                }
                if (layer + 1 < layers) {
                    int v = (layer + 1) * lanes + w;
                    adj.get(nodes[u]).add(new Transition("sc_" + (edgeId++), nodes[u], nodes[v], "FWD", stepCost + (w % 3), 0));
                }
                if (layer + 3 < layers) {
                    int jump = (layer + 3) * lanes + ((w + 1) % lanes);
                    adj.get(nodes[u]).add(new Transition("sc_" + (edgeId++), nodes[u], nodes[jump], "EXP_SHORTCUT", stepCost * 4 + 15, 0));
                }
            }
        }
        return new GraphCase(nodes[0], nodes[total - 1], adj);
    }

    private static GraphCase buildAdversarialFunnel(int size) {
        int chainLen = Math.max(6, size / 4);
        int funnelWidth = Math.max(8, size - chainLen - 2);
        Map<State, List<Transition>> adj = new HashMap<>();

        State start = new State("START", 0);
        State goal = new State("GOAL", 1);
        adj.put(start, new ArrayList<>());
        adj.put(goal, new ArrayList<>());

        State[] chain = new State[chainLen];
        for (int i = 0; i < chainLen; i++) {
            chain[i] = new State("CH" + i, 0);
            adj.put(chain[i], new ArrayList<>());
        }
        State[] funnel = new State[funnelWidth];
        for (int j = 0; j < funnelWidth; j++) {
            funnel[j] = new State("FN" + j, 0);
            adj.put(funnel[j], new ArrayList<>());
        }

        int edgeId = 0;
        adj.get(start).add(new Transition("a_" + (edgeId++), start, chain[0], "ENTER_CHAIN", 1, 0));
        for (int j = 0; j < funnelWidth; j++) {
            int highCost = 500 + (funnelWidth - j) * 2;
            adj.get(start).add(new Transition("a_" + (edgeId++), start, funnel[j], "EARLY_BAD", highCost, 0));
            adj.get(funnel[j]).add(new Transition("a_" + (edgeId++), funnel[j], goal, "TO_GOAL", 10 + (j % 5), 0));
        }

        int fanOut = Math.min(funnelWidth, 16);
        for (int i = 0; i < chainLen; i++) {
            if (i + 1 < chainLen) {
                adj.get(chain[i]).add(new Transition("a_" + (edgeId++), chain[i], chain[i + 1], "CHAIN_STEP", 1, 0));
            }
            for (int k = 0; k < fanOut; k++) {
                int target = (i * 7 + k) % funnelWidth;
                int improvedCost = Math.max(2, 400 - i * 3 - k);
                adj.get(chain[i]).add(new Transition("a_" + (edgeId++), chain[i], funnel[target], "RELAX", improvedCost, 0));
            }
        }
        return new GraphCase(start, goal, adj);
    }
}
