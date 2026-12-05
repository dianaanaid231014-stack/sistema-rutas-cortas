import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.PriorityQueue;
import java.util.Queue;
import java.util.Scanner;

/**
 * PROYECTO FINAL - Algoritmos y Estructura de Datos
 * GRUPO 5: Sistema de Rutas Cortas para Llegar a un Lugar
 *
 * Los lugares son NODOS y los caminos son ARISTAS de un grafo no dirigido.
 * Cada arista guarda dos pesos: distancia (metros) y tiempo (minutos).
 *
 * Estructuras usadas:
 *   - Lista de adyacencia: guarda el grafo (cada lugar conoce a sus vecinos).
 *   - Matriz de adyacencia: muestra el mapa en forma de tabla.
 *   - HashMap: busca el indice de un lugar por su nombre en O(1).
 *   - Cola de prioridad (PriorityQueue): para el algoritmo de Dijkstra.
 *   - Cola (Queue): para el recorrido en anchura BFS.
 */
public class RutasCortas {

    // ============================================================
    // 1. ARISTA: un camino desde un lugar hacia otro
    // ============================================================
    static class Arista {
        int destino;
        int distancia;   // metros
        int tiempo;      // minutos

        Arista(int destino, int distancia, int tiempo) {
            this.destino = destino;
            this.distancia = distancia;
            this.tiempo = tiempo;
        }

        int peso(boolean porTiempo) {
            return porTiempo ? tiempo : distancia;
        }
    }

    // ============================================================
    // 2. RUTA: resultado de un calculo de ruta
    // ============================================================
    static class Ruta {
        List<Integer> camino = new ArrayList<>();
        int distanciaTotal = 0;
        int tiempoTotal = 0;

        boolean existe() {
            return !camino.isEmpty();
        }
    }

    // ============================================================
    // 3. GRAFO
    // ============================================================
    static class Grafo {
        List<String> lugares = new ArrayList<>();                 // nombre de cada nodo
        Map<String, Integer> indice = new HashMap<>();            // nombre -> numero de nodo
        List<List<Arista>> adyacencia = new ArrayList<>();        // lista de adyacencia

        // ---------- Registrar lugares (nodos) ----------
        boolean registrarLugar(String nombre) {
            if (nombre == null || nombre.trim().isEmpty()) {
                System.out.println("   [Error] El nombre del lugar no puede estar vacio.");
                return false;
            }
            String clave = nombre.trim().toLowerCase();
            if (indice.containsKey(clave)) {
                System.out.println("   [Error] El lugar \"" + nombre.trim() + "\" ya esta registrado.");
                return false;
            }
            indice.put(clave, lugares.size());
            lugares.add(nombre.trim());
            adyacencia.add(new ArrayList<>());
            return true;
        }

        int buscar(String nombre) {
            if (nombre == null) return -1;
            Integer i = indice.get(nombre.trim().toLowerCase());
            return (i == null) ? -1 : i;
        }

        // ---------- Registrar conexiones (aristas) ----------
        boolean registrarConexion(String a, String b, int distancia, int tiempo) {
            int u = buscar(a), v = buscar(b);
            if (u == -1 || v == -1) {
                System.out.println("   [Error] Uno de los lugares no existe: " + a + " / " + b);
                return false;
            }
            if (u == v) {
                System.out.println("   [Error] Un lugar no puede conectarse consigo mismo.");
                return false;
            }
            if (distancia <= 0 || tiempo <= 0) {
                System.out.println("   [Error] La distancia y el tiempo deben ser mayores que cero.");
                return false;
            }
            // Si la conexion ya existe, se actualiza
            for (Arista e : adyacencia.get(u)) {
                if (e.destino == v) {
                    e.distancia = distancia;
                    e.tiempo = tiempo;
                    for (Arista r : adyacencia.get(v))
                        if (r.destino == u) { r.distancia = distancia; r.tiempo = tiempo; }
                    System.out.println("   [Aviso] La conexion ya existia: se actualizo.");
                    return true;
                }
            }
            adyacencia.get(u).add(new Arista(v, distancia, tiempo));   // grafo no dirigido:
            adyacencia.get(v).add(new Arista(u, distancia, tiempo));   // se agrega en ambos sentidos
            return true;
        }

        int cantidadConexiones() {
            int total = 0;
            for (List<Arista> l : adyacencia) total += l.size();
            return total / 2;
        }

        // ---------- Mostrar el mapa en forma textual ----------
        void mostrarListaAdyacencia() {
            System.out.println("Lista de adyacencia (lugar -> vecinos [metros, minutos]):");
            for (int i = 0; i < lugares.size(); i++) {
                StringBuilder sb = new StringBuilder();
                sb.append(String.format("  [%d] %-16s -> ", i, lugares.get(i)));
                if (adyacencia.get(i).isEmpty()) sb.append("(sin conexiones)");
                for (Arista e : adyacencia.get(i))
                    sb.append(lugares.get(e.destino)).append(" [").append(e.distancia)
                      .append(" m, ").append(e.tiempo).append(" min]  ");
                System.out.println(sb.toString().replaceAll("\\s+$", ""));
            }
        }

        int[][] matrizAdyacencia() {
            int n = lugares.size();
            int[][] m = new int[n][n];                 // 0 = no hay camino directo
            for (int i = 0; i < n; i++)
                for (Arista e : adyacencia.get(i)) m[i][e.destino] = e.distancia;
            return m;
        }

        void mostrarMatriz() {
            int[][] m = matrizAdyacencia();
            int n = lugares.size();
            System.out.println("Matriz de adyacencia (distancias en metros, - = sin camino directo):");
            StringBuilder cab = new StringBuilder("        ");
            for (int j = 0; j < n; j++) cab.append(String.format("%6s", "[" + j + "]"));
            System.out.println(cab);
            for (int i = 0; i < n; i++) {
                StringBuilder fila = new StringBuilder(String.format("   [%d]  ", i));
                for (int j = 0; j < n; j++)
                    fila.append(String.format("%6s", m[i][j] == 0 ? "-" : String.valueOf(m[i][j])));
                System.out.println(fila);
            }
        }

        // ---------- Dijkstra: ruta mas corta por distancia o por tiempo ----------
        Ruta dijkstra(int origen, int destino, boolean porTiempo) {
            int n = lugares.size();
            int[] costo = new int[n];
            int[] anterior = new int[n];
            boolean[] visitado = new boolean[n];
            Arrays.fill(costo, Integer.MAX_VALUE);
            Arrays.fill(anterior, -1);
            costo[origen] = 0;

            // Cada elemento de la cola es {nodo, costo acumulado}; sale primero el de menor costo
            PriorityQueue<int[]> cola = new PriorityQueue<>((x, y) -> Integer.compare(x[1], y[1]));
            cola.add(new int[]{origen, 0});

            while (!cola.isEmpty()) {
                int u = cola.poll()[0];
                if (visitado[u]) continue;
                visitado[u] = true;
                if (u == destino) break;                       // ya tenemos la ruta optima
                for (Arista e : adyacencia.get(u)) {
                    int nuevo = costo[u] + e.peso(porTiempo);
                    if (!visitado[e.destino] && nuevo < costo[e.destino]) {   // relajacion
                        costo[e.destino] = nuevo;
                        anterior[e.destino] = u;
                        cola.add(new int[]{e.destino, nuevo});
                    }
                }
            }
            return construirRuta(origen, destino, anterior, costo[destino] != Integer.MAX_VALUE);
        }

        // ---------- BFS: ruta con menos tramos (menos paradas) ----------
        Ruta bfs(int origen, int destino) {
            int n = lugares.size();
            int[] anterior = new int[n];
            boolean[] visitado = new boolean[n];
            Arrays.fill(anterior, -1);
            Queue<Integer> cola = new LinkedList<>();
            cola.add(origen);
            visitado[origen] = true;
            while (!cola.isEmpty()) {
                int u = cola.poll();
                if (u == destino) break;
                for (Arista e : adyacencia.get(u)) {
                    if (!visitado[e.destino]) {
                        visitado[e.destino] = true;
                        anterior[e.destino] = u;
                        cola.add(e.destino);
                    }
                }
            }
            return construirRuta(origen, destino, anterior, visitado[destino]);
        }

        // Reconstruye el camino siguiendo "anterior" desde el destino hasta el origen
        private Ruta construirRuta(int origen, int destino, int[] anterior, boolean alcanzado) {
            Ruta r = new Ruta();
            if (!alcanzado) return r;
            for (int v = destino; v != -1; v = anterior[v]) r.camino.add(v);
            Collections.reverse(r.camino);
            for (int i = 0; i + 1 < r.camino.size(); i++) {
                Arista e = arista(r.camino.get(i), r.camino.get(i + 1));
                r.distanciaTotal += e.distancia;
                r.tiempoTotal += e.tiempo;
            }
            return r;
        }

        Arista arista(int u, int v) {
            for (Arista e : adyacencia.get(u)) if (e.destino == v) return e;
            return null;
        }

        // ---------- Mostrar el recorrido recomendado ----------
        void mostrarRecorrido(String titulo, Ruta r) {
            if (!titulo.isEmpty()) System.out.println(titulo);
            if (!r.existe()) {
                System.out.println("   No existe una ruta entre esos lugares.");
                return;
            }
            if (r.camino.size() == 1) {
                System.out.println("   Ya estas en " + lugares.get(r.camino.get(0)) + ": no necesitas moverte.");
                return;
            }
            StringBuilder linea = new StringBuilder("   " + lugares.get(r.camino.get(0)));
            for (int i = 1; i < r.camino.size(); i++) linea.append(" -> ").append(lugares.get(r.camino.get(i)));
            System.out.println(linea);
            for (int i = 0; i + 1 < r.camino.size(); i++) {
                Arista e = arista(r.camino.get(i), r.camino.get(i + 1));
                System.out.printf("   Paso %d: %s -> %s (%d m, %d min)%n", i + 1,
                        lugares.get(r.camino.get(i)), lugares.get(r.camino.get(i + 1)), e.distancia, e.tiempo);
            }
            System.out.printf("   TOTAL: %d tramos | %d m | %d min%n",
                    r.camino.size() - 1, r.distanciaTotal, r.tiempoTotal);
        }

        // Calcula y muestra una ruta validando los lugares
        void calcularRuta(String a, String b, String criterio) {
            int u = buscar(a), v = buscar(b);
            System.out.println("\nRuta de " + a + " a " + b + " (criterio: " + criterio + ")");
            if (u == -1 || v == -1) {
                System.out.println("   [Error] Lugar no registrado: " + (u == -1 ? a : b));
                return;
            }
            Ruta r;
            if (criterio.equals("distancia")) r = dijkstra(u, v, false);
            else if (criterio.equals("tiempo")) r = dijkstra(u, v, true);
            else r = bfs(u, v);
            mostrarRecorrido("", r);
        }
    }

    // ============================================================
    // 4. DATOS DE EJEMPLO: un barrio con 10 lugares
    // ============================================================
    static Grafo mapaEjemplo() {
        Grafo g = new Grafo();
        String[] nombres = {"Casa", "Paradero", "Panaderia", "Mercado", "Plaza de Armas",
                            "Colegio", "Hospital", "Universidad", "Terminal", "Mirador"};
        for (String s : nombres) g.registrarLugar(s);

        // lugar A, lugar B, metros, minutos
        g.registrarConexion("Casa", "Panaderia", 200, 3);
        g.registrarConexion("Casa", "Paradero", 400, 5);
        g.registrarConexion("Panaderia", "Mercado", 350, 5);
        g.registrarConexion("Panaderia", "Plaza de Armas", 600, 8);
        g.registrarConexion("Paradero", "Plaza de Armas", 900, 4);     // en combi
        g.registrarConexion("Paradero", "Terminal", 1500, 6);          // en combi
        g.registrarConexion("Mercado", "Plaza de Armas", 300, 4);
        g.registrarConexion("Mercado", "Colegio", 500, 7);
        g.registrarConexion("Plaza de Armas", "Hospital", 450, 6);
        g.registrarConexion("Plaza de Armas", "Universidad", 1200, 15);
        g.registrarConexion("Colegio", "Hospital", 400, 5);
        g.registrarConexion("Colegio", "Universidad", 1100, 14);
        g.registrarConexion("Hospital", "Universidad", 700, 9);
        g.registrarConexion("Terminal", "Universidad", 800, 4);        // en combi
        // "Mirador" queda sin conexiones para probar el caso "sin ruta"
        return g;
    }

    // ============================================================
    // 5. PRUEBAS CON DIFERENTES RUTAS
    // ============================================================
    static void ejecutarPruebas(Grafo g) {
        System.out.println("\n================ PRUEBAS AUTOMATICAS ================");
        System.out.println("\n--- Prueba 1: Casa -> Universidad, ruta mas corta en distancia (Dijkstra)");
        g.calcularRuta("Casa", "Universidad", "distancia");
        System.out.println("\n--- Prueba 2: Casa -> Universidad, ruta mas rapida en tiempo (Dijkstra)");
        g.calcularRuta("Casa", "Universidad", "tiempo");
        System.out.println("\n--- Prueba 3: Casa -> Universidad, menos tramos (BFS)");
        g.calcularRuta("Casa", "Universidad", "tramos");
        System.out.println("\n--- Prueba 4: Paradero -> Colegio, distancia");
        g.calcularRuta("Paradero", "Colegio", "distancia");
        System.out.println("\n--- Prueba 5: Casa -> Mirador (lugar sin conexiones)");
        g.calcularRuta("Casa", "Mirador", "distancia");
        System.out.println("\n--- Prueba 6: Casa -> Aeropuerto (lugar no registrado)");
        g.calcularRuta("Casa", "Aeropuerto", "distancia");
        System.out.println("\n--- Prueba 7: Mercado -> Mercado (mismo origen y destino)");
        g.calcularRuta("Mercado", "Mercado", "distancia");
        System.out.println("\n--- Prueba 8: datos invalidos");
        g.registrarLugar("Casa");
        g.registrarLugar("   ");
        g.registrarConexion("Casa", "Mercado", -50, 2);
        g.registrarConexion("Casa", "Casa", 100, 1);
        System.out.println("\n=====================================================");
    }

    // ============================================================
    // 6. MENU PRINCIPAL
    // ============================================================
    static int leerEntero(Scanner sc, String mensaje) {
        while (true) {
            System.out.print(mensaje);
            String linea = sc.nextLine().trim();
            try {
                return Integer.parseInt(linea);
            } catch (NumberFormatException ex) {
                System.out.println("   [Error] Ingrese un numero entero.");
            }
        }
    }

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        Grafo g = mapaEjemplo();
        System.out.println("=====================================================");
        System.out.println("   SISTEMA DE RUTAS CORTAS - GRUPO 5");
        System.out.println("   Se cargo un mapa de ejemplo: " + g.lugares.size() + " lugares, "
                + g.cantidadConexiones() + " conexiones.");
        System.out.println("=====================================================");

        int op;
        do {
            System.out.println("\n----------------- MENU -----------------");
            System.out.println(" 1. Registrar lugar");
            System.out.println(" 2. Registrar conexion (distancia y tiempo)");
            System.out.println(" 3. Mostrar mapa (lista de adyacencia)");
            System.out.println(" 4. Mostrar mapa (matriz de adyacencia)");
            System.out.println(" 5. Calcular ruta mas corta (Dijkstra)");
            System.out.println(" 6. Calcular ruta con menos tramos (BFS)");
            System.out.println(" 7. Ejecutar pruebas con datos de ejemplo");
            System.out.println(" 0. Salir");
            op = leerEntero(sc, "Opcion: ");
            switch (op) {
                case 1: {
                    System.out.print("Nombre del lugar: ");
                    if (g.registrarLugar(sc.nextLine())) System.out.println("   Lugar registrado.");
                    break;
                }
                case 2: {
                    System.out.print("Lugar A: ");
                    String a = sc.nextLine();
                    System.out.print("Lugar B: ");
                    String b = sc.nextLine();
                    int d = leerEntero(sc, "Distancia (metros): ");
                    int t = leerEntero(sc, "Tiempo (minutos): ");
                    if (g.registrarConexion(a, b, d, t)) System.out.println("   Conexion registrada.");
                    break;
                }
                case 3: g.mostrarListaAdyacencia(); break;
                case 4: g.mostrarMatriz(); break;
                case 5: {
                    System.out.print("Origen: ");
                    String a = sc.nextLine();
                    System.out.print("Destino: ");
                    String b = sc.nextLine();
                    int c = leerEntero(sc, "Criterio (1 = distancia, 2 = tiempo): ");
                    g.calcularRuta(a, b, c == 2 ? "tiempo" : "distancia");
                    break;
                }
                case 6: {
                    System.out.print("Origen: ");
                    String a = sc.nextLine();
                    System.out.print("Destino: ");
                    String b = sc.nextLine();
                    g.calcularRuta(a, b, "tramos");
                    break;
                }
                case 7: ejecutarPruebas(mapaEjemplo()); break;
                case 0: System.out.println("Gracias por usar el sistema."); break;
                default: System.out.println("   [Error] Opcion no valida.");
            }
        } while (op != 0);
        sc.close();
    }
}
