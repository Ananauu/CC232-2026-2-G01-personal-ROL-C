# Evidencia personal de Rol C (S02, S07, S10, S13 y CS166)

- **Repositorio personal oficial:** `https://github.com/Ananauu/CC232-2026-2-G01-personal-ROL-C`
- **Repositorio integrado del equipo:** `https://github.com/Ananauu/CC232-2026-2-G01-integrado` (la matriz completa de las 13 semanas con Rol A y Rol B se encuentra en `docs/Matriz_CC232.md`)
- **Semanas coordinadas por Rol C:** S02, S07, S10, S13 y extensión CS166 (`PairingHeapFrontier`).

## Matriz de trazabilidad de Rol C

| Semana | Concepto | Operación real | Código / Evidencia | Prueba / Comando | Traza o predicción propia | SHA referencia |
|---|---|---|---|---|---|---|
| **S02** | `SLList` (`head`/`tail`) y `DLList` (`dummy`) | `removeCheckpoint` | `src/g01/rolc/ActionHistory.java`, `tests/g01/rolc/RolCTests.java` | `bash test.sh --case S02` | Retirar único nodo y nodo intermedio `C` mantiene orden `[A, B, D]`, reciprocidad `prev`/`next` y rechaza doble retiro. | Personal `8eaa93b`, `55de9fb` |
| **S07** | Min-Heap binario propio y `heapify` | `popCandidate`, `heapifyFrom` | `src/g01/rolc/PlanFrontier.java`, `tests/g01/rolc/RolCTests.java` | `bash test.sh --case S07` | `heapifyFrom` ($O(n)$, `8168` comp.) e inserciones ($O(n \log n)$, `40974` comp.) extraen en idéntico orden total. | Personal `8eaa93b`, `55de9fb` |
| **S10** | Map encadenado, Set hash y Set AVL propios | `recordBest` | `src/g01/rolc/PlanCosts.java`, `ChainedHashMap.java`, `AvlOrderedSet.java` | `bash test.sh --case S10` | Costo peor (`25`) o igual (`20`) no reemplaza `20`; mejora (`12`) actualiza; `(N1,0)` y `(N1,1)` quedan separados. | Personal `8eaa93b`, `55de9fb` |
| **S13** | Fuente de verdad + frontera derivada + verificador | `publishPlan`, `verifyPlanCost` | `src/g01/rolc/Planner.java`, `tests/g01/rolc/RolCTests.java` | `bash test.sh --case S13` | Atajo de costo `3` vuelve obsoleto al candidato de costo `5`; fallo de entrada inválida conserva revisión previa; suma verificada = `7`. | Personal `8eaa93b`, `55de9fb` |
| **CS166** | Pairing Heap (*two-pass* iterativo in-place) | `add`, `peek`, `poll` | `src/g01/rolc/PairingHeapFrontier.java`, `tests/g01/rolc/RolCTests.java` | `bash test.sh --case CS166` | Reduce comparaciones frente a Binary Heap hasta 77.6% en `adversarial` (`n = 512`) y 10.5% en Moving AI, con igual costo y expansiones. | Personal `8eaa93b`, `55de9fb`, `df67781` |

## Resumen de resultados reproducibles (sincronizados con `results/` y `results/raw/`)

- **Campaña principal (`results/principal.csv` y `results/raw/principal.csv`, 18 filas, comando `bash benchmark.sh --profile principal --output results/principal.csv`):**
  - 3 tamaños obligatorios (`32, 128, 512`) x 3 regímenes (`normal, estructurado, adversarial`) x 2 variantes (`LinearFrontier` vs. `BinaryHeapFrontier`).
  - En `size = 512`: `normal` `15245` vs. `4630` comp.; `estructurado` `170143` vs. `16244` comp. (`10.5x` menos); `adversarial` `146366` vs. `12466` comp. (`11.7x` menos).
- **Campaña CS166 (`results/cs166.csv` y `results/raw/cs166.csv`, 18 filas, comando `bash benchmark.sh --profile cs166 --output results/cs166.csv`):**
  - En `size = 512`, `BinaryHeapFrontier` vs. `PairingHeapFrontier`: `estructurado` `16244` vs. `11109` comp. (`-31.6%`); `adversarial` `12466` vs. `2787` comp. (`-77.6%`).
- **Carga externa Moving AI (repositorio integrado `results/raw/external_movingai.csv`):**
  - En el repositorio del equipo (`maze512-1-0.map`, 512 celdas, validado con `ShortPathOracle`), las tres fronteras coinciden en costo óptimo `181` y `506` expandidos (`Linear` `1086`, `Binary` `1073`, `Pairing` `960` comparaciones).
- **Microbenchmarks (`results/raw/microbenchmarks.csv`, `n = 4096`, comando `bash benchmark.sh --profile micro`):**
  - `heapifyFrom_On`: `8168` comparaciones frente a `incrementalAdd_Onlogn`: `40974` comparaciones (`5.0x` menos).
  - `ChainedHashSet_add_contains`: `9899` comparaciones frente a `AvlOrderedSet_add_contains`: `96100` comparaciones (`9.7x` menos).
- **Entorno y casos borde:** compilado con `--release 17` (corrida local registrada en JVM `21.0.7`); tamaños exploratorios `2048, 4096` aislados en `--profile stress`; `bash test.sh --case EDGE` valida meta aislada, inicio igual a meta, empate determinista verificando ruta `tA`, ciclo positivo y puerta bloqueada sin llave (`PASS: EDGE`).
