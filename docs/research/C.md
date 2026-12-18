# Investigacion avanzada CS166 - Rol C: Pairing Heaps

- **Fuente base:** Stanford CS166, *Suggested Project Topics*, Handout 09 (primavera de 2021, 13 de abril).
- **Codigo propio:** `src/g01/rolc/PairingHeapFrontier.java`
- **Pruebas:** `tests/g01/rolc/RolCTests.java` (`bash test.sh --case CS166`)
- **Resultados crudos:** `results/raw/cs166.csv` (`bash benchmark.sh --profile cs166`)

## 1. Analisis de las tres opciones de CS166

1. **Pairing Heaps (p. 9) — Seleccionada.**
   Es un heap multiario autoajustable basado en enlaces `child`/`nextSibling` que ejecuta `add` en $O(1)$ mediante una unica fusion (`meld`) y consolida los hijos de la raiz en `poll` usando dos pasadas (*two-pass pairing*). Se elige porque la frontera de `Planner` realiza inserciones frecuentes y mantiene candidatos obsoletos, lo que permite medir directamente su efecto en comparaciones frente al baseline `PlanFrontier` (Binary Heap) conservando exactamente el mismo contrato `FrontierQueue`.
2. **Persistent Data Structures (p. 24) — Descartada.**
   Permite versionar inventarios mediante bitacoras o nodos compartidos inmutables. En G01 el inventario obligatorio solo distingue dos estados binarios (sin llave `0` y con llave `1`), por lo que la persistencia estructural no impacta el cuello de botella dominante de la busqueda y añade complejidad de retencion de historial sin beneficio proporcional.
3. **Logical Data Structures (p. 25) — Descartada.**
   Representa permisos de puertas mediante DAGs booleanos (por ejemplo BDDs) reutilizables entre consultas. Con una sola llave obligatoria la condicion de puerta es una comparacion entera en $O(1)$ (`current.inventory >= requiredInventory`), por lo que no existe presion combinatoria de formulas booleanas que justifique esta estructura.

## 2. Referencias consultadas y secciones

- **Fredman, Sedgewick, Sleator y Tarjan (1986)**, *The Pairing Heap: A New Form of Self-Adjusting Heap*, Algorithmica 1(1): secciones 2 (definicion y operacion `meld`) y 3 (consolidacion *two-pass* en `delete-min` y analisis amortizado $O(\log n)$).
- **Seth Pettie (2006)**, *Towards a Final Analysis of Pairing Heaps*, Dagstuhl Seminar Proceedings 06091: secciones 1 y 2 (cotas amortizadas de `insert` $O(1)$, `delete-min` $O(\log n)$ y discusion de la complejidad de `decrease-key`).
- **UC Berkeley CS188**, *Introduction to Artificial Intelligence*, capitulo *Search*, seccion *Uniform-Cost Search*: gestion de frontera, terminacion al extraer la meta y descarte de estados ya expandidos.
- **Pat Morin (2013)**, *Open Data Structures (in Java)*, capitulo 10 (*Heaps*, seccion 10.1 `BinaryHeap`): baseline de heap binario en arreglo con `bubbleUp`, `trickleDown` y `heapify`.

## 3. Hipotesis, contrato, invariante y complejidad

- **Hipotesis:** En regimenes con fronteras anchas o muchas inserciones (`estructurado` y `adversarial`), `PairingHeapFrontier` reduce la cantidad total de comparaciones respecto a `PlanFrontier`, conservando exactamente el mismo costo optimo, numero de expansiones y descartes obsoletos.
- **Contrato (`FrontierQueue`):**
  - `add(entry)`: precondicion `entry != null`; poscondicion `size()` aumenta en 1 y `peek()` es el minimo global segun `FrontierEntry.compareTo`.
  - `poll()`: precondicion `size() > 0`; poscondicion devuelve y retira la raiz minima, `size()` disminuye en 1 y preserva la propiedad de heap.
  - Terminacion: `combineSiblings` recorre la lista finita de hijos en dos pasadas lineales sobre `nextSibling` sin recursion, por lo que siempre termina en tiempo proporcional al grado de la raiz.
- **Invariante estructural (verificada en `verifyHeapProperty()`):**
  - Si `n == 0`, `root == null`. Si `n > 0`, `root != null` y `root.nextSibling == null`.
  - Para todo nodo `u` y todo hijo `c` enlazado desde `u.child`, `u.entry.compareTo(c.entry) <= 0`.
  - La cantidad total de nodos alcanzables desde `root` es exactamente `n`.
- **Complejidad:**
  - `peek`: $O(1)$ peor caso.
  - `add`: $O(1)$ peor caso (una sola comparacion en `meld`).
  - `poll`: $O(\log n)$ amortizado (Fredman et al., 1986), $O(n)$ peor caso puntual si la raiz acumula $n - 1$ hijos antes de consolidar.
  - Espacio auxiliar de `combineSiblings`: $O(1)$ al reutilizar `nextSibling` como pila enlazada in-place; espacio total del heap $O(n)$ con 3 referencias por nodo.

## 4. Traza propia (empate, candidato obsoleto y two-pass pairing)

Sea el orden total `(costo, estado, proposalId)`. Insertamos secuencialmente en `PairingHeapFrontier`:
1. `add((10, B|0, #2))` -> `root = (10, B, #2)`.
2. `add((10, A|0, #1))` -> `meld`: `(10, A, #1) < (10, B, #2)` por posicion `A < B`; nueva `root = (10, A, #1)` con hijo `(10, B, #2)`.
3. `add((3, G|0, #3))` -> `meld`: `3 < 10`; nueva `root = (3, G, #3)` con hijo `(10, A, #1)`.
4. `add((10, A|0, #0))` -> `meld`: `3 < 10`; `(10, A, #0)` se antepone a `root.child`. Lista de hijos de `root`: `(10, A, #0) -> (10, A, #1)`.
5. `poll()` extrae `(3, G, #3)` y ejecuta `combineSiblings`:
   - Pasada 1 (izquierda a derecha): empareja `(10, A, #0)` y `(10, A, #1)`. Por `proposalId 0 < 1`, gana `(10, A, #0)` y `(10, A, #1)` pasa a ser su hijo.
   - Pasada 2 (derecha a izquierda): solo queda un arbol consolidado, que se convierte en `root = (10, A, #0)`.
6. Si durante la busqueda `(10, B, #2)` recibe luego una mejora `(3, B, #4)`, el candidato antiguo `(10, B, #2)` permanece en el heap y, al extraerse despues, `Planner` detecta `closed.containsKey(B)` o `current.cost != costs.getBestCost(B)` y lo descarta sin reexpandir `B`.

## 5. Resultados reproducibles y limitaciones

Extracto de `results/raw/cs166.csv` (`bash benchmark.sh --profile cs166`, semilla `42`, 2 warm-up + 5 repeticiones medidas):

| Tamano | Regimen | Ancho max | Comp. Binary | Comp. Pairing | Reduccion comp. | Mediana Binary (us) | Mediana Pairing (us) |
|---:|---|---:|---:|---:|---:|---:|---:|
| 32 | normal | 9 | 129 | 98 | 24.0% | 13 | 67 |
| 128 | estructurado | 94 | 2968 | 1891 | 36.3% | 450 | 216 |
| 512 | adversarial | 1287 | 12466 | 2787 | 77.6% | 972 | 1253 |
| 4096 | normal | 151 | 45147 | 35179 | 22.1% | 7561 | 5317 |
| 4096 | estructurado | 596 | 173374 | 124263 | 28.3% | 6656 | 7288 |
| 4096 | adversarial | 4003 | 43780 | 8674 | 80.2% | 1749 | 1754 |

- **Validacion:** En todas las configuraciones ambas fronteras producen exactamente el mismo `total_cost`, `expanded` y `discarded_obsolete` (`verifyEquivalence`).
- **Limitacion observada:** Aunque `PairingHeapFrontier` reduce comparaciones hasta en 80.2% en `adversarial` (`n = 4096`), su mediana de tiempo de reloj (`1754 us`) es practicamente igual a `BinaryHeapFrontier` (`1749 us`). Esto ocurre porque cada insercion crea un objeto `Node` en el heap de la JVM con peor localidad de cache que el arreglo contiguo `FrontierEntry[]` del heap binario, y porque la politica de entradas obsoletas retiene nodos en memoria hasta su extraccion.
