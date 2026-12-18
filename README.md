# CC232 - Proyecto G01 - Rol C: Planner y Fronteras

## Información general
- **Curso:** CC232 - Algoritmos y Estructuras de Datos (2026-2)
- **Grupo:** G01 - Motor de planificación para agentes en un mundo discreto
- **Rol:** C - Planner, fronteras y verificación de costos
- **Módulos propios:** `ActionHistory` (S02), `PlanFrontier` (S07), `PlanCosts` + `ChainedHashMap` + `AvlOrderedSet` (S10), `Planner` (S13)
- **Extensión CS166:** `PairingHeapFrontier` (*two-pass pairing* iterativo in-place) vs. `PlanFrontier` (Binary Heap)
- **Integrante:** *Rydell Jonel Mosquera Huayhua*
- **Repositorio integrado del equipo:** `https://github.com/Ananauu/CC232-2026-2-G01-integrado`

## Descripción
Desarrollo individual correspondiente al **Rol C** del proyecto final de CC232. El módulo implementa el historial de puntos de control (`SLList` y `DLList`), las fronteras de búsqueda propias (`LinearFrontier`, `PlanFrontier` y `PairingHeapFrontier`), el registro de costos como fuente de verdad con estructuras propias (`ChainedHashMap` y `AvlOrderedSet`) y el planificador con descarte de entradas obsoletas y verificación del costo óptimo.

## Alcance del Rol C
- **S02 (`ActionHistory`):** comparación de `SLList` (`head`/`tail`) y `DLList` (centinela `dummy`) para agregar y retirar puntos de control preservando orden e invariantes.
- **S07 (`PlanFrontier`):** frontera con min-heap binario en arreglo dinámico propio, desempate total, `heapifyFrom` $O(n)$ y verificación de propiedad min-heap.
- **S10 (`PlanCosts`, `ChainedHashMap`, `AvlOrderedSet`):** fuente de verdad con Map encadenado propio, Set hash propio y Set ordenado AVL propio, midiendo comparaciones y unicidad por estado `(posición, inventario)`.
- **S13 (`Planner`, `PlannerDemo`):** confirmación del plan óptimo con registro de costos como fuente de verdad, frontera derivada, descarte de candidatos obsoletos y revalidación paso a paso (`verifyPlanCost`).
- **CS166 (`PairingHeapFrontier`):** diseño, implementación y comparación experimental de **Pairing Heaps** frente a **Binary Heap** bajo cargas normales, estructuradas y adversariales.
- Pruebas unitarias, casos límite (`EDGE`) e integración con los módulos de los roles A y B.

## Tecnologías y herramientas
- Java 17 (`javac --release 17`)
- Git / GitHub

## Estructura del repositorio
- `src/g01/rolc/` - Código fuente del módulo (`S02, S07, S10, S13`, extensión CS166, `PlannerDemo` y `BenchmarkRunner`).
- `tests/g01/rolc/RolCTests.java` - Pruebas unitarias, de invariantes y de borde.
- `docs/research/C.md` - Investigación CS166 (3 opciones, contratos, invariante, complejidad, traza y resultados).
- `docs/evidencia/C.md` - Evidencia de las 13 semanas + CS166 y trazabilidad Git.
- `experiments/protocol.md` y `experiments/configuration.json` - Protocolo experimental y configuración congelada.
- `results/raw/` - Resultados CSV crudos (`principal.csv`, `cs166.csv`, `microbenchmarks.csv`).
- `CONTRIBUTIONS.md` - Registro de contribuciones individuales del Rol C.
- `DECLARACIONES.md` - Declaración de originalidad, uso de IA y material de clase adaptado.

## Enlaces a artefactos comunes (repositorio integrado)
- Manifiesto y procedencia de datos: `data/SOURCES.md`, `data/manifest.csv`, `data/SHA256SUMS.txt` en `https://github.com/Ananauu/CC232-2026-2-G01-integrado`
- Matriz grupal e informe técnico: `docs/Matriz_CC232.md`, `docs/Informe_Tecnico.md`

## Compilación y ejecución
```bash
bash run.sh
bash test.sh
bash test.sh --case S02
bash test.sh --case S07
bash test.sh --case S10
bash test.sh --case S13
bash test.sh --case CS166
bash test.sh --case EDGE
bash benchmark.sh
bash benchmark.sh --profile principal
bash benchmark.sh --profile cs166
bash benchmark.sh --profile micro
```

## Entregables
| Archivo | Descripción |
| :--- | :--- |
| `README.md` | Descripción, alcance, enlaces y ejecución del Rol C |
| `CONTRIBUTIONS.md` | Registro de contribuciones del Rol C y enlaces al integrado |
| `DECLARACIONES.md` | Declaraciones individuales y material adaptado |
| `docs/research/C.md` | Investigación CS166 (Pairing Heaps) |
| `docs/evidencia/C.md` | Matriz de evidencia (13 semanas + CS166) y trazabilidad Git |
| `experiments/protocol.md` / `configuration.json` | Protocolo experimental y configuración congelada |
| `run.sh` / `test.sh` / `benchmark.sh` | Demostración, pruebas y benchmarks reproducibles |
| `results/raw/` | Resultados CSV (`principal.csv`, `cs166.csv`, `microbenchmarks.csv`) |
