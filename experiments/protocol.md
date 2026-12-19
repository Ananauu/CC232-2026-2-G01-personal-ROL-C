# Protocolo experimental - Rol C (G01)

- Responsable: Rol C (Fronteras, verificacion de costos, protocolo experimental e investigacion CS166)
- Semanas que coordino: S02 (`ActionHistory`), S07 (`PlanFrontier`), S10 (`PlanCosts`), S13 (`Planner`)
- Configuracion congelada: `experiments/configuration.json`
- Datos y manifiesto comun (repositorio integrado): `https://github.com/Ananauu/CC232-2026-2-G01-integrado` (`data/SOURCES.md`, `data/manifest.csv`, `data/SHA256SUMS.txt`)

## 1. Preguntas e hipotesis (alineadas con G01)

- **Pregunta principal:** En que cargas una frontera con min-heap binario (`PlanFrontier`) reduce comparaciones de prioridad y latencia frente al escaneo lineal (`LinearFrontier`), conservando el orden de expansion, el costo optimo y la politica de descarte de entradas obsoletas?
- **Subpregunta 1:** Cuando aumenta el costo de los estados repetidos y candidatos obsoletos?
- **Subpregunta 2:** Que cambia al concentrar los costos cerca de la meta (regimen `estructurado`)?
- **Hipotesis principal:** El min-heap binario reduce las comparaciones por extraccion de $O(n)$ a $O(\log n)$ a medida que crece el ancho de la frontera (`max_frontier_width`). Con el mismo comparador total (`FrontierEntry.compareTo`) y politica de obsolescencia, ambas variantes deben producir exactamente el mismo costo optimo, numero de expansiones y descartes.
- **Pregunta y hipotesis CS166:** Un `PairingHeapFrontier` enlazado (con `add`, `peek`, `poll` e iteracion *two-pass* in-place, sin `decrease-key` y usando la misma politica de entradas obsoletas) reduce comparaciones frente a `PlanFrontier` en cargas con fronteras anchas o abundantes inserciones, conservando exactamente el mismo plan y costo optimo. El tiempo de reloj se reporta como metrica descriptiva porque la localidad de cache favorece al arreglo contiguo del heap binario.

## 2. Diseno experimental, variables y regimenes

- **Comparacion principal (`results/principal.csv` y `results/raw/principal.csv`, 18 filas):** `LinearFrontier` (baseline) vs. `BinaryHeapFrontier` (`PlanFrontier`).
- **Segunda decision CS166 (`results/cs166.csv` y `results/raw/cs166.csv`, 18 filas):** `BinaryHeapFrontier` (baseline) vs. `PairingHeapFrontier`.
- **Soporte de semillas y datasets:** `BenchmarkRunner` acepta `--seeds <archivo>`, `--profile <principal|cs166|external|micro|stress|all>` y `--output <archivo>`. Si existen `data/seeds.csv` o `data/synthetic/` (en el repositorio integrado), lee los datasets congelados del manifiesto; en ejecucion autonoma (repositorio personal), ejecuta los 3 tamanos obligatorios (`32, 128, 512`) con semillas emparejadas.
- **Tamanos obligatorios:** `32`, `128`, `512` estados (`normal`, `estructurado`, `adversarial`).
- **Tamanos exploratorios aislados:** `2048`, `4096` estados disponibles mediante `bash benchmark.sh --profile stress`.
- **Carga externa:** ejecutada en el repositorio integrado sobre Moving AI (`maze512-1-0.map`, `results/raw/external_movingai.csv`).
- **Microbenchmarks (`n = 4096`):** `heapifyFrom` $O(n)$ vs. inserciones sucesivas $O(n \log n)$ en `PlanFrontier`, y `ChainedHashMap` (Set hash propio) vs. `AvlOrderedSet` (Set ordenado AVL propio).
- **Entorno Java:** todo el codigo compila con `javac --release 17 -encoding UTF-8`. Las corridas locales registran `java_version = 21.0.7` y son reproducibles de forma identica en JDK 17.
- **Variables dependientes:** alcanzabilidad, `total_cost`, `expanded`, `discarded_obsolete`, `comparisons` (metrica primaria), `max_frontier_width`, `median_time_us` e `iqr_time_us` (descriptivas).

## 3. Repeticiones, validacion y criterios de aceptacion

- **Conteos deterministas:** 1 corrida basta para conteos exactos; ademas, `BenchmarkRunner` comprueba que `total_cost`, `expanded`, `discarded_obsolete` y `comparisons` sean identicos entre las 5 repeticiones medidas y entre variantes comparadas (`verifyEquivalence`).
- **Tiempo de reloj (opcional y descriptivo):** 2 corridas de calentamiento de JVM (`WARMUP_RUNS = 2`) seguidas de 5 repeticiones medidas (`MEASURED_RUNS = 5`), reportando mediana (`median_time_us`) y rango intercuartilico (`iqr_time_us`), excluyendo escritura de archivos CSV.
- **Aceptacion:** `bash test.sh` debe terminar en `PASS: ALL` antes de medir, y `Planner.verifyPlanCost` debe validar cada plan publicado.
- **Registro de cambios al protocolo:**
  - `2026-12-02` (H1): borrador inicial con tamanos tentativos y mencion generica a `decreaseKey`.
  - `2026-12-17` (H3): adopcion de tamanos `32, 128, 512` (obligatorios) y `2048, 4096` (exploratorios), y eliminacion de `decreaseKey` en favor de politica de entradas obsoletas segun el enunciado G01.
  - `2026-12-18` (H4): incorporacion de calentamiento JVM, 5 repeticiones con mediana/IQR, topologias de frontera creciente y metadatos en los CSV crudos.
