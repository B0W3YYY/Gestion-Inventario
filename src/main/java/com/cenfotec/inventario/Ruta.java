package com.cenfotec.inventario;

/**
 * Resultado de buscar el camino mas corto en el Grafo (algoritmo de Dijkstra):
 * las paradas en orden, desde el origen hasta el destino, y la distancia total.
 */
public class Ruta {

    private String[] paradas;
    private int distanciaTotal;

    /** Crea una ruta con las paradas (origen primero, destino al final) y su distancia total en km. */
    public Ruta(String[] paradas, int distanciaTotal) {
        this.paradas = paradas;
        this.distanciaTotal = distanciaTotal;
    }

    /** Retorna las paradas de la ruta en orden. */
    public String[] getParadas() {
        return paradas;
    }

    /** Retorna la distancia total de la ruta en km. */
    public int getDistanciaTotal() {
        return distanciaTotal;
    }

    /** Retorna la ruta en una linea, por ejemplo: "San Pedro -> Zapote -> Desamparados". */
    public String caminoComoTexto() {
        StringBuilder texto = new StringBuilder();
        for (int i = 0; i < paradas.length; i++) {
            texto.append(ListaProductos.sinTildes(paradas[i]));
            if (i < paradas.length - 1) {
                texto.append(" -> ");
            }
        }
        return texto.toString();
    }
}
