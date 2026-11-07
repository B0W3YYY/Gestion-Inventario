package com.cenfotec.inventario;

/**
 * Cola de prioridad de clientes hecha con nodos enlazados.
 * Se encola siempre al final (O(1)); al atender se busca el cliente con la
 * prioridad mas alta. Si hay empate, gana el que esta mas cerca del frente
 * (el que llego primero).
 */
public class ColaClientes {

    /** Nodo de la cola: un Cliente y la referencia al siguiente. */
    private static class NodoCliente {
        private Cliente cliente;
        private NodoCliente siguiente;

        /** Crea un nodo con el cliente dado. */
        NodoCliente(Cliente cliente) {
            this.cliente = cliente;
            this.siguiente = null;
        }
    }

    private NodoCliente frente;
    private NodoCliente fin;
    private int tamanio;

    /** Crea una cola vacia. */
    public ColaClientes() {
        frente = null;
        fin = null;
        tamanio = 0;
    }

    /** Indica si la cola no tiene clientes. */
    public boolean estaVacia() {
        return frente == null;
    }

    /** Retorna cuantos clientes hay en la cola. */
    public int getTamanio() {
        return tamanio;
    }

    /** Agrega un cliente al final de la cola. */
    public void encolar(Cliente cliente) {
        NodoCliente nuevo = new NodoCliente(cliente);
        if (estaVacia()) {
            frente = nuevo;
        } else {
            fin.siguiente = nuevo;
        }
        fin = nuevo;
        tamanio++;
    }

    /**
     * Busca el nodo ANTERIOR al cliente que se debe atender (null si ese cliente es el frente).
     * Solo cambia de candidato con prioridad estrictamente mayor, asi el empate lo gana el mas cercano al frente.
     */
    private NodoCliente buscarAnteriorAlMejor() {
        NodoCliente anteriorMejor = null;
        NodoCliente mejor = frente;
        NodoCliente anterior = frente;
        NodoCliente actual = frente.siguiente;
        while (actual != null) {
            if (actual.cliente.getPrioridad() > mejor.cliente.getPrioridad()) {
                mejor = actual;
                anteriorMejor = anterior;
            }
            anterior = actual;
            actual = actual.siguiente;
        }
        return anteriorMejor;
    }

    /** Retorna el siguiente cliente a atender sin sacarlo, o null si la cola esta vacia. */
    public Cliente verSiguiente() {
        if (estaVacia()) {
            return null;
        }
        NodoCliente anterior = buscarAnteriorAlMejor();
        return (anterior == null) ? frente.cliente : anterior.siguiente.cliente;
    }

    /** Saca de la cola al cliente de mayor prioridad y lo retorna, o null si la cola esta vacia. */
    public Cliente atenderSiguiente() {
        if (estaVacia()) {
            return null;
        }
        NodoCliente anterior = buscarAnteriorAlMejor();
        NodoCliente atendido;
        if (anterior == null) {
            atendido = frente;          // es el frente
            frente = frente.siguiente;
            if (frente == null) {
                fin = null;             // era el unico
            }
        } else {
            atendido = anterior.siguiente;
            anterior.siguiente = atendido.siguiente;
            if (atendido == fin) {
                fin = anterior;         // era el ultimo
            }
        }
        tamanio--;
        return atendido.cliente;
    }

    /** Imprime la cola en orden de llegada: posicion, nombre, tipo y articulos en el carrito. */
    public void imprimirCola() {
        if (estaVacia()) {
            System.out.println("La cola de clientes esta vacia.");
            return;
        }
        System.out.printf("%-4s %-25s %-10s %10s%n", "#", "Cliente", "Tipo", "Articulos");
        int posicion = 1;
        NodoCliente actual = frente;
        while (actual != null) {
            Cliente c = actual.cliente;
            System.out.printf("%-4s %-25s %-10s %10d%n", posicion + ".", ListaProductos.sinTildes(c.getNombre()),
                    c.getTipoCliente(), c.contarArticulos());
            actual = actual.siguiente;
            posicion++;
        }
    }
}
