package com.cenfotec.inventario;

import java.util.Locale;

/**
 * Arbol binario de busqueda que guarda el inventario de la tienda.
 * Cada nodo guarda un Producto y la llave es el nombre normalizado
 * (sin mayusculas, tildes ni espacios de mas), asi "Leche" y "leche" son la misma llave.
 * A la izquierda van los nombres menores y a la derecha los mayores.
 */
public class ArbolProductos {

    /** Nodo del arbol: un Producto y sus dos hijos. */
    private static class NodoArbol {
        private Producto producto;
        private NodoArbol izquierdo;
        private NodoArbol derecho;

        /** Crea un nodo hoja con el producto dado. */
        NodoArbol(Producto producto) {
            this.producto = producto;
            this.izquierdo = null;
            this.derecho = null;
        }
    }

    private NodoArbol raiz;

    /** Crea un arbol vacio. */
    public ArbolProductos() {
        this.raiz = null;
    }

    /** Indica si el arbol no tiene productos. */
    public boolean estaVacio() {
        return raiz == null;
    }

    /** Compara dos nombres usando su version normalizada (negativo, 0 o positivo). */
    private static int comparar(String a, String b) {
        return ListaProductos.normalizar(a).compareTo(ListaProductos.normalizar(b));
    }

    /** Inserta un producto. Retorna false si ya existe un producto con ese nombre. */
    public boolean insertar(Producto producto) {
        if (buscar(producto.getNombre()) != null) {
            return false;
        }
        raiz = insertarRecursivo(raiz, producto);
        return true;
    }

    private NodoArbol insertarRecursivo(NodoArbol nodo, Producto producto) {
        if (nodo == null) {
            return new NodoArbol(producto);
        }
        if (comparar(producto.getNombre(), nodo.producto.getNombre()) < 0) {
            nodo.izquierdo = insertarRecursivo(nodo.izquierdo, producto);
        } else {
            nodo.derecho = insertarRecursivo(nodo.derecho, producto);
        }
        return nodo;
    }

    /** Busca un producto por nombre (sin importar mayusculas ni tildes). Retorna null si no existe. */
    public Producto buscar(String nombre) {
        return buscarRecursivo(raiz, nombre);
    }

    private Producto buscarRecursivo(NodoArbol nodo, String nombre) {
        if (nodo == null) {
            return null;
        }
        int resultado = comparar(nombre, nodo.producto.getNombre());
        if (resultado == 0) {
            return nodo.producto;
        }
        if (resultado < 0) {
            return buscarRecursivo(nodo.izquierdo, nombre);
        }
        return buscarRecursivo(nodo.derecho, nombre);
    }

    /** Cuenta cuantos productos hay en el arbol. */
    public int contarProductos() {
        return contarRecursivo(raiz);
    }

    private int contarRecursivo(NodoArbol nodo) {
        if (nodo == null) {
            return 0;
        }
        return 1 + contarRecursivo(nodo.izquierdo) + contarRecursivo(nodo.derecho);
    }

    /**
     * Retorna el producto que ocupa la posicion dada en orden alfabetico
     * (1 = el primero), o null si no existe. Usa el mismo numero que imprimirInOrden().
     */
    public Producto obtenerEnPosicion(int posicion) {
        if (posicion < 1 || posicion > contarProductos()) {
            return null;
        }
        return obtenerRecursivo(raiz, posicion);
    }

    private Producto obtenerRecursivo(NodoArbol nodo, int posicion) {
        int izquierda = contarRecursivo(nodo.izquierdo);
        if (posicion <= izquierda) {
            return obtenerRecursivo(nodo.izquierdo, posicion);
        }
        if (posicion == izquierda + 1) {
            return nodo.producto;
        }
        return obtenerRecursivo(nodo.derecho, posicion - izquierda - 1);
    }

    /** Imprime el inventario en orden alfabetico: numero, nombre, precio y cantidad disponible. */
    public void imprimirInOrden() {
        if (estaVacio()) {
            System.out.println("El inventario esta vacio.");
            return;
        }
        System.out.printf("%-4s %-32s %14s %10s%n", "#", "Producto", "Precio", "Disponible");
        imprimirRecursivo(raiz, 1);
    }

    /** Recorre izquierdo - nodo - derecho. Recibe el numero a usar y retorna el siguiente numero libre. */
    private int imprimirRecursivo(NodoArbol nodo, int numero) {
        if (nodo == null) {
            return numero;
        }
        numero = imprimirRecursivo(nodo.izquierdo, numero);
        Producto p = nodo.producto;
        System.out.printf(Locale.US, "%-4s %-32s %,14.2f %10d%n", numero + ".",
                ListaProductos.sinTildes(p.getNombre()), p.getPrecio(), p.getCantidad());
        return imprimirRecursivo(nodo.derecho, numero + 1);
    }

    /** Elimina un producto por nombre. Retorna true si se encontro y elimino. */
    public boolean eliminar(String nombre) {
        if (buscar(nombre) == null) {
            return false;
        }
        raiz = eliminarRecursivo(raiz, nombre);
        return true;
    }

    /** Casos: hoja (se quita), un hijo (el hijo sube) y dos hijos (se reemplaza por el sucesor in-orden). */
    private NodoArbol eliminarRecursivo(NodoArbol nodo, String nombre) {
        if (nodo == null) {
            return null;
        }
        int resultado = comparar(nombre, nodo.producto.getNombre());
        if (resultado < 0) {
            nodo.izquierdo = eliminarRecursivo(nodo.izquierdo, nombre);
        } else if (resultado > 0) {
            nodo.derecho = eliminarRecursivo(nodo.derecho, nombre);
        } else {
            if (nodo.izquierdo == null) {
                return nodo.derecho; // hoja o solo hijo derecho
            }
            if (nodo.derecho == null) {
                return nodo.izquierdo; // solo hijo izquierdo
            }
            // Dos hijos: el sucesor es el menor del subarbol derecho.
            NodoArbol sucesor = nodo.derecho;
            while (sucesor.izquierdo != null) {
                sucesor = sucesor.izquierdo;
            }
            nodo.producto = sucesor.producto;
            nodo.derecho = eliminarRecursivo(nodo.derecho, sucesor.producto.getNombre());
        }
        return nodo;
    }
}
