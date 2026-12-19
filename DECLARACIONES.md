# Declaraciones de originalidad y uso de IA

## Declaración de originalidad
Declaro que los aportes atribuidos a mi persona corresponden a mi trabajo; he identificado las colaboraciones, las fuentes y el uso o no uso de IA; los datos y resultados tienen la procedencia indicada y puedo explicar y ejecutar mis contribuciones. Confirmo la versión evaluada mediante el SHA registrado en Moodle.

## Uso de IA
### H1
- **¿Se utilizó IA?:** No
- **Detalle (si aplica):**
    - Herramienta:
    - Fecha:
    - Propósito:
    - Consulta o resumen:
    - Parte afectada:
    - Verificación realizada:

### H2
- **¿Se utilizó IA?:** Sí
- **Detalle (si aplica):**
    - Herramienta: Asistente de programación en IDE (Antigravity)
    - Fecha: 07/12/2026
    - Propósito: Apoyo para implementar y complementar el Pairing Heap de CS166 (*two-pass pairing* iterativo) junto con la estructuración de los módulos de Rol C en Java 17 y sus pruebas.
    - Consulta o resumen: Consulta sobre el manejo de punteros `child`/`nextSibling` y casos borde de *two-pass pairing* sin recursión, además de la integración con `PlanCosts` y `Planner`.
    - Parte afectada: `src/g01/rolc/` (`State.java`, `Transition.java`, `PairingHeapFrontier.java`) y `tests/g01/rolc/RolCTests.java`.
    - Verificación realizada: Compilación local con `javac --release 17` y ejecución de `bash test.sh` (`PASS: ALL`).

### H3
- **¿Se utilizó IA?:** Sí
- **Detalle (si aplica):**
    - Herramienta: Asistente de programación en IDE (Antigravity)
    - Fecha: 17/12/2026
    - Propósito: Ampliación de benchmarks H3 (tamaños 2048/4096, `time_us`, `heapifyFrom` O(n) vs inserción O(n log n), `HashSet` vs `TreeSet`), pruebas de casos borde (`EDGE`)
    - Consulta o resumen: Generación de microbenchmarks y casos borde sobre `Planner`, `PlanFrontier` y `PairingHeapFrontier`.
    - Parte afectada: `src/g01/rolc/BenchmarkRunner.java`, `tests/g01/rolc/RolCTests.java`, `results/raw/*.csv`.
    - Verificación realizada: Compilación con `javac --release 17 -encoding UTF-8`, ejecución de `RolCTests` (`PASS: ALL`) y `BenchmarkRunner` (`BENCHMARK_OK`).

### H4
- **¿Se utilizó IA?:** Sí
- **Detalle (si aplica):**
    - Herramienta: Asistente de programación en IDE (Antigravity)
    - Fecha: 18/12/2026
    - Propósito: Auditoría de cumplimiento, reemplazo de colecciones `java.util` en el núcleo por estructuras propias (`ChainedHashMap`, `AvlOrderedSet`, consolidación *two-pass* in-place), ajuste de campañas a 18 filas con calentamiento/mediana/IQR, soporte `--seeds` y formato CSV de 6 columnas, y actualización documental.
    - Consulta o resumen: Revisión de invariantes, estructuras propias de S06/S08/S09/S10, protocolo experimental y sincronización de evidencias de Rol C.
    - Parte afectada: `src/g01/rolc/` (`ChainedHashMap.java`, `AvlOrderedSet.java`, `PairingHeapFrontier.java`, `LinearFrontier.java`, `PlanCosts.java`, `Planner.java`, `PlannerDemo.java`, `BenchmarkRunner.java`), `tests/g01/rolc/RolCTests.java`, `docs/research/C.md`, `docs/evidencia/C.md`, `experiments/protocol.md`, `results/`.
    - Verificación realizada: Compilación local con `javac --release 17 -encoding UTF-8`, ejecución de `bash run.sh`, `bash test.sh` (`PASS: ALL`) y `bash benchmark.sh` (`BENCHMARK_OK`).

### H4
- **¿Se utilizá IA?:** Sí
- **Detalle (si aplica):**
    - Herramienta: Asistente de programación en IDE Antigravity
    - Fecha: 18/12/2026
    - Propósito: Auditoría de cumplimiento del proyecto, reemplazo de colecciones de Java en el núcleo por estructuras propias, ajuste de benchmarks a 18 filas con calentamiento, mediana e IQR, y soporte de lectura de semillas y formato CSV de 6 columnas.
    - Parte afectada: `src/g01/rolc/ChainedHashMap.java`, `src/g01/rolc/AvlOrderedSet.java`, `src/g01/rolc/PairingHeapFrontier.java`, `src/g01/rolc/LinearFrontier.java`, `src/g01/rolc/PlanCosts.java`, `src/g01/rolc/Planner.java`, `src/g01/rolc/PlannerDemo.java`, `src/g01/rolc/BenchmarkRunner.java`, `src/g01/rolc/RolCTests.java`, `docs/research/C.md`, `docs/evidencia/C.md` y `experiments/protocol.md`.
    - Verificación realizada: Compilación local con `javac --release 17`, ejecución de `bash run.sh`, `bash test.sh` con `PASS: ALL` y `bash benchmark.sh`.


## Material de clase adaptado
Se adaptaron estructuras y patrones vistos en el curso:
- `semana02_listas`: diseño de `SLList` (`head`/`tail`) y `DLList` (centinela `dummy`) adaptado en `ActionHistory.java`.
- `semana06_avl`: árbol AVL con alturas almacenadas y rotaciones LL/RR/LR/RL adaptado en `AvlOrderedSet.java`.
- `semana07_heap`: `BinaryHeap` (`bubbleUp`, `trickleDown`, `heapify`) adaptado con comparador total en `PlanFrontier.java`.
- `semana08_hashing` y `semana09_rehashing`: tabla hash encadenada con capacidad $2^d$ y `rehash` por reinserción adaptado en `ChainedHashMap.java`.
- `semana10_map_set`: contrato de `Map`/`Set` y contraste hash vs. ordenado adaptado en `PlanCosts.java`.
- `semana13_integracion`: patrón de fuente de verdad + cola de prioridad derivada adaptado en `Planner.java`.
