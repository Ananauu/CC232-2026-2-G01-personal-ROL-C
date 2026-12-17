# Evidencia personal - Rol C

## Avance H1

- Redacté el protocolo inicial en `experiments/protocol.md` (preguntas, hipótesis, variables, semillas y criterios).
- Confirmé **Pairing Heaps** como extensión CS166 frente a `Binary Heap` en `docs/research/C.md`, junto con las referencias base y el plan de pruebas para `S02`, `S07`, `S10`, `S13` + el caso de empates y obsoletos.
- Las corridas y mediciones reales quedan pendientes para H2/H3 cuando ya esté implementado el código.

## Evidencia H2 - Módulos Implementados (Rol C)

| Semana / Extensión | Concepto | Operación real | Código (`src/` y `tests/`) | Comando de prueba | Traza / Predicción breve | SHA |
|---|---|---|---|---|---|---|
| **S02** | `SLList` y `DLList` con centinela `dummy` | `removeCheckpoint` | `ActionHistory.java`, `RolCTests.java` | `bash test.sh --case S02` | Retirar único elemento y nodo intermedio `C` mantiene el mismo orden y cardinalidad en ambas listas. | `<SHA_H2>` |
| **S07** | Min-Heap binario en arreglo propio | `popCandidate`, `heapifyFrom` | `PlanFrontier.java`, `RolCTests.java` | `bash test.sh --case S07` | `heapifyFrom` e inserciones sucesivas con mejora tardía extraen en idéntico orden determinista. | `<SHA_H2>` |
| **S10** | `Map` como fuente de verdad y `Set` hash/ordenado | `recordBest` | `PlanCosts.java`, `RolCTests.java` | `bash test.sh --case S10` | Un costo peor (`25`) no sobrescribe `20`; una mejora (`12`) sí actualiza y conserva frecuencia `3`. | `<SHA_H2>` |
| **S13** | Integración frontera + fuente de verdad + verificador | `publishPlan`, `verifyPlanCost` | `Planner.java`, `RolCTests.java` | `bash test.sh --case S13` | El atajo de costo `3` vuelve obsoleto al candidato de costo `5`; el verificador valida suma `7`. | `<SHA_H2>` |
| **CS166** | Pairing Heap (*two-pass pairing* iterativo) | `add`, `peek`, `poll` | `PairingHeapFrontier.java`, `RolCTests.java` | `bash test.sh --case CS166` | Binary Heap y Pairing Heap obtienen el mismo costo (`7`), expansiones y descartes obsoletos. | `<SHA_H2>` |

## Evidencia H3 - Benchmarks y Casos Borde (Rol C)

- **Benchmarks (`BenchmarkRunner.java`, `LinearFrontier.java`, `benchmark.sh`):** Ejecución en tamaños `32, 128, 512, 2048, 4096` bajo regímenes `normal`, `estructurado` y `adversarial`, exportando `results/raw/principal.csv` y `results/raw/cs166.csv` con `time_us`.
- **Microbenchmarks (`results/raw/microbenchmarks.csv`):** Contraste directo para `n = 4096` de `heapifyFrom` O(n) (`8168` comparaciones, `97` us) frente a inserciones O(n log n) (`40974` comparaciones, `271` us), y `HashSet` (`639` us) frente a `TreeSet` (`2914` us).
- **Casos borde (`bash test.sh --case EDGE`):** Validación en `RolCTests.java` de meta inalcanzable, inicio igual a meta, empates deterministas y ciclos de costo positivo (`PASS: ALL`).
