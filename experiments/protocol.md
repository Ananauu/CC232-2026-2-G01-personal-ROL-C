# Protocolo experimental - Rol C (H1)

Responsable: Rol C (Fronteras, protocolo experimental e investigación CS166)
Semanas que coordino: S02 (`ActionHistory`), S07 (`PlanFrontier`), S10 (`PlanCosts`), S13 (`Planner`)

## 1. Pregunta principal y subpreguntas
- **Pregunta principal:** ¿Vale la pena cambiar el `Binary Heap` por un `Pairing Heap` en `PlanFrontier` cuando `Planner` tiene que procesar grafos con bastantes actualizaciones de costo?
- **Subpregunta 1:** ¿A partir de qué tamaño de entrada (`N`) o densidad de aristas se nota una diferencia real en tiempo y comparaciones entre `BinaryHeap` y `PairingHeap`?
- **Subpregunta 2:** ¿Qué pasa cuando hay muchos empates en `PlanCosts` o nodos obsoletos que se quedan en la frontera? ¿Afecta la memoria o el orden en que salen los nodos?

## 2. Hipótesis
- **Hipótesis principal:** Si conectamos bien `ActionHistory`, `PlanFrontier`, `PlanCosts` y `Planner`, el planificador debería mantener el comportamiento esperado de $O((V + E)\log V)$ usando el `Binary Heap` base, sin romper los invariantes.
- **Hipótesis CS166:** Como `Pairing Heap` tiene inserción en $O(1)$ y `decreaseKey` amortizado mejor que $O(\log n)$ en la práctica, debería reducir el tiempo de `Planner` en escenarios con muchas relajaciones, dando exactamente el mismo costo óptimo que el `Binary Heap`.

## 3. Variables y métricas
- **Variables independientes:**
  - Estructura de la frontera: `BinaryHeap` (baseline) vs. `PairingHeap` (CS166).
  - Tamaño del grafo (`N`): probaremos desde casos chicos (`100`, `1000`) hasta medianos/grandes (`10000`, `50000`).
  - Proporción de relajaciones / empates / nodos obsoletos.
  - Semilla aleatoria (`seed`).
- **Variables dependientes (lo que vamos a medir):**
  - Tiempo total de `Planner` y tiempo de las operaciones de frontera (`insert`, `extractMin`, `decreaseKey`) en ms/ns.
  - Cantidad de comparaciones o enlaces realizados.
  - Memoria aproximada usada por la frontera (sobre todo cuando quedan entradas obsoletas).
  - Verificación de que el costo final y la ruta en `ActionHistory` coincidan con el baseline.

## 4. Semillas y criterios
- **Semillas fijas:** `42`, `101`, `314`, `1337`, `2026`.
- **Corridas:** 2 corridas de calentamiento (warm-up) para que el JIT de Java estabilice y luego 5 corridas medidas por cada configuración.
- **Criterios de aceptación:** Todos los tests de `S02`, `S07`, `S10`, `S13` y el caso de empates/obsoletos deben pasar al 100% antes de tomar tiempos. El costo óptimo tiene que ser idéntico al baseline.
- **Criterios de exclusión:** Si alguna corrida sale con un pico raro por culpa del Garbage Collector o porque había algo pesado corriendo en la PC, se descarta y se anota el motivo en `docs/evidencia/C.md`.
