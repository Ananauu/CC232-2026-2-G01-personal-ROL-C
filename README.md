# CC232 - Proyecto G01 - Rol C: Planner y Fronteras

## Información general
- **Curso:** CC232 - Algoritmos y Estructuras de Datos
- **Grupo:** G01
- **Rol:** C - Planner, fronteras y verificación de costos
- **Módulos:** `ActionHistory` (S02), `PlanFrontier` (S07), `PlanCosts` (S10), `Planner` (S13)
- **Extensión CS166:** Pairing Heaps vs. Binary Heap
- **Integrante:** *Rydell Jonel Mosquera Huayhua*

## Descripción
Desarrollo individual correspondiente al **Rol C** del proyecto final de CC232. El módulo se encarga del historial de acciones, la gestión de la frontera de búsqueda con manejo de entradas obsoletas, el registro de costos como fuente de verdad y la confirmación del plan óptimo, incluyendo la comparación entre **Binary Heap** y **Pairing Heaps** (CS166).

## Alcance del Rol C
- **S02 (`ActionHistory`):** historial de acciones y deshacer/rehacer determinista.
- **S07 (`PlanFrontier`):** frontera con min-heap binario, desempate total, `heapify` y control de candidatos obsoletos.
- **S10 (`PlanCosts`):** registro de costos y verificador de costo óptimo del plan.
- **S13 (`Planner`):** confirmación del plan con registro de costos como fuente de verdad y frontera derivada.
- **CS166:** diseño, implementación y comparación de **Pairing Heaps** frente a **Binary Heap** bajo cargas normales, estructuradas y adversariales.
- Pruebas unitarias, casos límite e integración con los módulos de los roles A y B.

## Tecnologías y herramientas
- Java 17
- Git / GitHub

## Estructura del repositorio
- `src/` - Código fuente del módulo (`S02, S07, S10, S13` y extensión CS166).
- `tests/` - Pruebas unitarias y de borde.
- `docs/research/C.md` - Investigación y plan de pruebas de CS166 (Pairing Heaps).
- `docs/evidencia/C.md` - Evidencias de las semanas asignadas y trazabilidad Git.
- `CONTRIBUTIONS.md` - Registro de contribuciones individuales.
- `DECLARACIONES.md` - Declaración de originalidad y uso de IA.

## Compilación y ejecución
```bash
bash run.sh
bash test.sh
bash test.sh --case EDGE
bash benchmark.sh
```

## Entregables
| Archivo | Descripción |
| :--- | :--- |
| `README.md` | Descripción y alcance del Rol C |
| `CONTRIBUTIONS.md` | Registro de contribuciones |
| `DECLARACIONES.md` | Declaraciones individuales |
| `docs/research/C.md` | Investigación CS166 (Pairing Heaps) |
| `docs/evidencia/C.md` | Evidencia de módulos y trazabilidad Git |
| `run.sh` / `test.sh` / `benchmark.sh` | Compilación, pruebas y benchmarks H3 |
| `results/raw/` | Resultados CSV H3 (`principal.csv`, `cs166.csv`, `microbenchmarks.csv`) |
