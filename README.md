# Sistema de Rutas Cortas para Llegar a un Lugar

Proyecto final del curso **Algoritmos y Estructura de Datos** (UTP) – Grupo 5.

Aplicación en Java que representa un barrio como un **grafo no dirigido** (lugares = nodos, caminos = aristas) y calcula el mejor recorrido entre dos lugares según tres criterios:

| Criterio | Algoritmo | Estructura |
|---|---|---|
| Menor distancia (metros) | Dijkstra | Cola de prioridad |
| Menor tiempo (minutos) | Dijkstra | Cola de prioridad |
| Menos tramos | BFS | Cola FIFO |

![Mapa del barrio como grafo](docs/mapa.png)

## Funcionalidades

1. Registrar lugares (valida nombres vacíos o repetidos).
2. Registrar conexiones con distancia y tiempo (valida valores positivos y lugares existentes).
3. Mostrar el mapa como lista de adyacencia.
4. Mostrar el mapa como matriz de adyacencia.
5. Calcular la ruta más corta o más rápida (Dijkstra).
6. Calcular la ruta con menos tramos (BFS).
7. Ejecutar 8 pruebas automáticas con datos de ejemplo.

## Cómo ejecutarlo

Requiere Java (JDK 8 o superior).

```bash
javac RutasCortas.java
java RutasCortas
```

Se carga un mapa de ejemplo de 10 lugares y 14 conexiones. Escribe `7` en el menú para ver todas las pruebas.

## Resultado principal

La ruta más corta no siempre es la más rápida. De **Casa** a **Universidad**:

- Menor distancia: Casa → Panaderia → Plaza de Armas → Hospital → Universidad: **1950 m, 26 min**
- Menor tiempo: Casa → Paradero → Terminal → Universidad: **2700 m, 15 min**

![Dos rutas de Casa a Universidad](docs/rutas_casa_universidad.png)

## Estructuras de datos

- **Lista de adyacencia**: almacena el grafo.
- **Matriz de adyacencia**: muestra el mapa en forma de tabla.
- **HashMap**: busca un lugar por su nombre en O(1).
- **PriorityQueue**: Dijkstra, O((V + E) log V).
- **Queue (FIFO)**: BFS, O(V + E).

## Diagrama de funcionamiento

![Diagrama de flujo](docs/diagrama_flujo.png)

## Integrantes – Grupo 5

- Chuquizuta Valqui, Tatiana Anabel
- Contreras Alarcón, Jorge Luis
- Cusacani Tarapa, Mariluz Diana
- De la Cruz Quispe, Kael Jerson
