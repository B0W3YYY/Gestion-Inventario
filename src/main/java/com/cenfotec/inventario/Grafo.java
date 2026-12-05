package com.cenfotec.inventario;

/**
 * Grafo ponderado y no dirigido que representa el mapa de entregas.
 * Los vertices son ubicaciones (por ejemplo "San Pedro") y cada arista une dos
 * ubicaciones con un peso: la distancia en kilometros entre ellas.
 *
 * Se guarda como LISTA DE ADYACENCIA hecha a mano con nodos enlazados:
 *  - Los vertices forman una lista enlazada simple (primerVertice -> siguiente -> ...).
 *  - Cada vertice tiene su propia lista enlazada de aristas (sus vecinos).
 * Como el grafo es no dirigido, al conectar A con B se guarda la arista dos veces:
 * una en la lista de A (hacia B) y otra en la lista de B (hacia A), con el mismo peso.
 *
 * Para buscar el camino mas corto se usa el algoritmo de Dijkstra (metodo buscarRuta).
 */
public class Grafo {

    /** Nodo de la lista de vertices: una ubicacion, su lista de aristas y el siguiente vertice. */
    private static class Vertice {
        private String nombre;
        private int indice;             // posicion 0, 1, 2... se usa en los arreglos de Dijkstra
        private Arista primeraArista;   // cabeza de la lista de vecinos
        private int cantidadAristas;
        private Vertice siguiente;

        /** Crea un vertice sin vecinos. */
        Vertice(String nombre, int indice) {
            this.nombre = nombre;
            this.indice = indice;
            this.primeraArista = null;
            this.cantidadAristas = 0;
            this.siguiente = null;
        }
    }

    /** Nodo de la lista de aristas de un vertice: el vecino (destino), la distancia y la siguiente arista. */
    private static class Arista {
        private Vertice destino;
        private int distancia;
        private Arista siguiente;

        /** Crea una arista hacia el destino con la distancia dada. */
        Arista(Vertice destino, int distancia) {
            this.destino = destino;
            this.distancia = distancia;
            this.siguiente = null;
        }
    }

    /** Valor que representa "todavia no se conoce un camino" en Dijkstra. */
    private static final int INFINITO = Integer.MAX_VALUE;

    private Vertice primerVertice;
    private Vertice ultimoVertice;
    private int cantidadVertices;
    private int cantidadAristas;

    /** Crea un grafo vacio. */
    public Grafo() {
        primerVertice = null;
        ultimoVertice = null;
        cantidadVertices = 0;
        cantidadAristas = 0;
    }

    /** Retorna cuantas ubicaciones (vertices) tiene el mapa. */
    public int getCantidadVertices() {
        return cantidadVertices;
    }

    /** Retorna cuantas conexiones (aristas no dirigidas) tiene el mapa. */
    public int getCantidadAristas() {
        return cantidadAristas;
    }

    /** Indica si el grafo no tiene ubicaciones. */
    public boolean estaVacio() {
        return primerVertice == null;
    }

    // ------------------------------------------------------------------
    // Vertices
    // ------------------------------------------------------------------

    /**
     * Busca un vertice por nombre (sin importar mayusculas, tildes ni espacios de mas).
     * Retorna null si no existe. Recorre la lista de vertices: O(V).
     */
    private Vertice buscarVertice(String nombre) {
        if (nombre == null) {
            return null;
        }
        String buscado = ListaProductos.normalizar(nombre);
        Vertice actual = primerVertice;
        while (actual != null) {
            if (ListaProductos.normalizar(actual.nombre).equals(buscado)) {
                return actual;
            }
            actual = actual.siguiente;
        }
        return null;
    }

    /** Indica si existe una ubicacion con ese nombre. */
    public boolean existeVertice(String nombre) {
        return buscarVertice(nombre) != null;
    }

    /**
     * Retorna el nombre tal como quedo guardado en el mapa (con sus mayusculas originales),
     * o null si la ubicacion no existe. Sirve para que "san pedro" se muestre como "San Pedro".
     */
    public String obtenerNombreGuardado(String nombre) {
        Vertice v = buscarVertice(nombre);
        return (v == null) ? null : v.nombre;
    }

    /**
     * Agrega una ubicacion al final de la lista de vertices.
     * Retorna false si ya existia (no se duplica).
     * Lanza IllegalArgumentException si el nombre esta vacio.
     */
    public boolean agregarVertice(String nombre) {
        if (nombre == null || nombre.trim().isEmpty()) {
            throw new IllegalArgumentException("El nombre de la ubicacion no puede estar vacio.");
        }
        if (existeVertice(nombre)) {
            return false;
        }
        Vertice nuevo = new Vertice(nombre.trim(), cantidadVertices);
        if (estaVacio()) {
            primerVertice = nuevo;
        } else {
            ultimoVertice.siguiente = nuevo;
        }
        ultimoVertice = nuevo;
        cantidadVertices++;
        return true;
    }

    /** Retorna cuantas conexiones tiene una ubicacion (0 si esta aislada o no existe). */
    public int contarConexiones(String nombre) {
        Vertice v = buscarVertice(nombre);
        return (v == null) ? 0 : v.cantidadAristas;
    }

    /** Retorna los nombres de todas las ubicaciones en orden de insercion. */
    public String[] obtenerNombresVertices() {
        String[] nombres = new String[cantidadVertices];
        Vertice actual = primerVertice;
        while (actual != null) {
            nombres[actual.indice] = actual.nombre;
            actual = actual.siguiente;
        }
        return nombres;
    }

    // ------------------------------------------------------------------
    // Aristas
    // ------------------------------------------------------------------

    /** Busca en la lista de vecinos de "origen" la arista que llega a "destino"; null si no hay. */
    private Arista buscarArista(Vertice origen, Vertice destino) {
        Arista actual = origen.primeraArista;
        while (actual != null) {
            if (actual.destino == destino) {
                return actual;
            }
            actual = actual.siguiente;
        }
        return null;
    }

    /** Inserta una arista al inicio de la lista de vecinos del vertice (O(1)). */
    private void enlazarArista(Vertice origen, Vertice destino, int distancia) {
        Arista nueva = new Arista(destino, distancia);
        nueva.siguiente = origen.primeraArista;
        origen.primeraArista = nueva;
        origen.cantidadAristas++;
    }

    /** Indica si existe una conexion directa entre las dos ubicaciones. */
    public boolean existeArista(String nombreA, String nombreB) {
        Vertice a = buscarVertice(nombreA);
        Vertice b = buscarVertice(nombreB);
        return a != null && b != null && buscarArista(a, b) != null;
    }

    /**
     * Conecta dos ubicaciones existentes con la distancia dada, en ambos sentidos.
     * Retorna false si ya estaban conectadas (los pesos son estaticos: no se cambian).
     * Lanza IllegalArgumentException si alguna ubicacion no existe, si son la misma
     * ubicacion o si la distancia no es mayor que 0.
     */
    public boolean agregarArista(String nombreA, String nombreB, int distancia) {
        Vertice a = buscarVertice(nombreA);
        Vertice b = buscarVertice(nombreB);
        if (a == null || b == null) {
            throw new IllegalArgumentException("Las dos ubicaciones deben existir en el mapa.");
        }
        if (a == b) {
            throw new IllegalArgumentException("No se puede conectar una ubicacion consigo misma.");
        }
        if (distancia <= 0) {
            throw new IllegalArgumentException("La distancia debe ser mayor que 0.");
        }
        if (buscarArista(a, b) != null) {
            return false;
        }
        // No dirigido: se guarda en las dos listas con el mismo peso.
        enlazarArista(a, b, distancia);
        enlazarArista(b, a, distancia);
        cantidadAristas++;
        return true;
    }

    // ------------------------------------------------------------------
    // Dijkstra
    // ------------------------------------------------------------------

    /**
     * Calcula el camino mas corto entre dos ubicaciones con el algoritmo de Dijkstra.
     * Retorna una Ruta con las paradas y la distancia total, o null si no existe camino
     * (alguna ubicacion no esta en el mapa o estan desconectadas).
     *
     * Idea del algoritmo:
     *  1. distancia[origen] = 0 y todas las demas = INFINITO.
     *  2. Se elige el vertice NO visitado con la menor distancia conocida y se marca visitado
     *     (esa distancia ya es definitiva).
     *  3. Se "relajan" sus aristas: si llegar a un vecino pasando por el vertice actual es mas
     *     corto que lo conocido, se actualiza la distancia del vecino y se anota de donde vino
     *     (arreglo anterior).
     *  4. Se repite hasta visitar el destino o hasta que no quede ningun vertice alcanzable.
     *  5. El camino se reconstruye desde el destino siguiendo "anterior" hasta el origen.
     *
     * Version con arreglos (sin cola de prioridad): O(V^2), suficiente para un mapa de ciudad.
     * Funciona porque todas las distancias son positivas.
     */
    public Ruta buscarRuta(String nombreOrigen, String nombreDestino) {
        Vertice origen = buscarVertice(nombreOrigen);
        Vertice destino = buscarVertice(nombreDestino);
        if (origen == null || destino == null) {
            return null;
        }

        // Arreglo para pasar de indice a vertice (la lista enlazada no tiene acceso directo).
        Vertice[] porIndice = new Vertice[cantidadVertices];
        Vertice recorrido = primerVertice;
        while (recorrido != null) {
            porIndice[recorrido.indice] = recorrido;
            recorrido = recorrido.siguiente;
        }

        int[] distancia = new int[cantidadVertices];
        int[] anterior = new int[cantidadVertices];      // -1 = no tiene anterior
        boolean[] visitado = new boolean[cantidadVertices];
        for (int i = 0; i < cantidadVertices; i++) {
            distancia[i] = INFINITO;
            anterior[i] = -1;
            visitado[i] = false;
        }
        distancia[origen.indice] = 0;

        for (int paso = 0; paso < cantidadVertices; paso++) {
            // 2. Vertice no visitado con la menor distancia.
            int actual = -1;
            for (int i = 0; i < cantidadVertices; i++) {
                if (!visitado[i] && distancia[i] != INFINITO
                        && (actual == -1 || distancia[i] < distancia[actual])) {
                    actual = i;
                }
            }
            if (actual == -1) {
                break; // lo que queda no es alcanzable desde el origen
            }
            visitado[actual] = true;
            if (actual == destino.indice) {
                break; // ya se conoce la distancia definitiva al destino
            }
            // 3. Relajacion de las aristas del vertice actual.
            Arista arista = porIndice[actual].primeraArista;
            while (arista != null) {
                int vecino = arista.destino.indice;
                int nuevaDistancia = distancia[actual] + arista.distancia;
                if (!visitado[vecino] && nuevaDistancia < distancia[vecino]) {
                    distancia[vecino] = nuevaDistancia;
                    anterior[vecino] = actual;
                }
                arista = arista.siguiente;
            }
        }

        if (distancia[destino.indice] == INFINITO) {
            return null; // desconectados
        }

        // 5. Reconstruir el camino: se cuentan las paradas y se llenan de atras hacia adelante.
        int paradas = 0;
        for (int v = destino.indice; v != -1; v = anterior[v]) {
            paradas++;
        }
        String[] camino = new String[paradas];
        int posicion = paradas - 1;
        for (int v = destino.indice; v != -1; v = anterior[v]) {
            camino[posicion] = porIndice[v].nombre;
            posicion--;
        }
        return new Ruta(camino, distancia[destino.indice]);
    }

    /** Indica si existe algun camino entre las dos ubicaciones. */
    public boolean estanConectados(String nombreA, String nombreB) {
        return buscarRuta(nombreA, nombreB) != null;
    }

    // ------------------------------------------------------------------
    // Impresion
    // ------------------------------------------------------------------

    /** Imprime el mapa como lista de adyacencia: cada ubicacion con sus vecinos y distancias. */
    public void imprimirMapa() {
        if (estaVacio()) {
            System.out.println("El mapa no tiene ubicaciones.");
            return;
        }
        System.out.println("Ubicaciones: " + cantidadVertices + "  |  Conexiones: " + cantidadAristas);
        Vertice actual = primerVertice;
        int numero = 1;
        while (actual != null) {
            StringBuilder linea = new StringBuilder();
            linea.append(String.format("%2d. %-18s -> ", numero, ListaProductos.sinTildes(actual.nombre)));
            if (actual.primeraArista == null) {
                linea.append("(sin conexiones)");
            } else {
                Arista arista = actual.primeraArista;
                while (arista != null) {
                    linea.append(ListaProductos.sinTildes(arista.destino.nombre))
                            .append(" (").append(arista.distancia).append(" km)");
                    if (arista.siguiente != null) {
                        linea.append(", ");
                    }
                    arista = arista.siguiente;
                }
            }
            System.out.println(linea);
            actual = actual.siguiente;
            numero++;
        }
    }
}
