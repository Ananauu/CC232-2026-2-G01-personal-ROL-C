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
    - Herramienta: Antigravity - Gemini 4 Neon
    - Fecha: 17/12/2026
    - Propósito: Ampliación de benchmarks H3 (tamaños 2048/4096, `time_us`, `heapifyFrom` O(n) vs inserción O(n log n), `HashSet` vs `TreeSet`), pruebas de casos borde (`EDGE`)
    - Consulta o resumen: Generación de microbenchmarks y casos borde sobre `Planner`, `PlanFrontier` y `PairingHeapFrontier`.
    - Parte afectada: `src/g01/rolc/BenchmarkRunner.java`, `tests/g01/rolc/RolCTests.java`, `results/raw/*.csv`.
    - Verificación realizada: Compilación con `javac --release 17 -encoding UTF-8`, ejecución de `RolCTests` (`PASS: ALL`) y `BenchmarkRunner` (`BENCHMARK_OK`).

## Material de clase adaptado
Se adaptaron estructuras y patrones vistos en el curso:
- `semana02_listas`: diseño de `SLList` (`head`/`tail`) y `DLList` (centinela `dummy`) adaptado en `ActionHistory.java`.
- `semana07_heap`: `BinaryHeap` (`bubbleUp`, `trickleDown`, `heapify`) adaptado con comparador total en `PlanFrontier.java`.
- `semana10_map_set`: uso de `Map`/`Set` adaptado en `PlanCosts.java`.
- `semana13_integracion`: patrón de cola de prioridad + conjunto de cerrados adaptado en `Planner.java`.
