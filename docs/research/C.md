# Notas de investigación y plan de pruebas - Rol C (H1)

## 1. Elección de extensión CS166: Pairing Heaps

Estuve revisando las 3 opciones que aparecen en el enunciado:

- *Pairing Heaps* (p. 9)
- *Persistent Data Structures* (p. 24)
- *Logical Data Structures* (p. 25)

Me quedo con **Pairing Heaps** para compararlo contra el baseline (**Binary Heap**). Tiene bastante sentido para este proyecto porque `PlanFrontier` y `PlanCosts` hacen varias inserciones y actualizaciones de prioridad dentro de `Planner`, y ahí es justo donde un heap autoajustable debería comportarse distinto a un heap binario clásico.

**Referencias iniciales que voy a usar:**

- Fredman, Sedgewick, Sleator y Tarjan (1986) - el paper original de *Pairing Heaps* (`Algorithmica`).
- Seth Pettie (2006) - análisis de cotas de *Pairing Heaps* (`FOCS` / `SIAM`).
- Apuntes de UC Berkeley CS188 - manejo de fronteras de búsqueda, empates y estados ya expandidos.
- Pat Morin (*Open Data Structures*) - para la base del `Binary Heap`.

## 2. Plan de pruebas para mis semanas (H1)

### `S02` - `ActionHistory`

- Probar que las acciones se guarden en orden y se puedan consultar bien.
- Casos borde: historial vacío, un solo elemento, y revisar que consultar el historial no modifique lo que ya estaba guardado.

### `S07` - `PlanFrontier`

- Probar `insert` y `extractMin` mezclados para asegurar que siempre salga el menor costo.
- Verificar `isEmpty()` y `size()` después de varias operaciones seguidas.

### `S10` - `PlanCosts`

- Revisar inicialización (origen en 0, resto en infinito / no visitado).
- Probar que solo actualice el costo cuando el camino nuevo es estrictamente mejor que el anterior.

### `S13` - `Planner`

- Correr el planificador completo en grafos pequeños donde ya sabemos la ruta óptima a mano.
- Casos borde: origen igual a destino, grafo desconectado (sin camino), y grafos con ciclos de peso positivo.

### Caso CS166 que me toca

- **Empates:** Meter varios nodos con el mismo costo en `PlanFrontier` y revisar que el desempate sea consistente y no rompa el heap.
- **Candidato obsoleto:** Cuando un nodo ya fue expandido o su costo mejoró en `PlanCosts`, asegurar que si queda una entrada vieja en la frontera se ignore o actualice bien, sin expandir el mismo nodo dos veces.
