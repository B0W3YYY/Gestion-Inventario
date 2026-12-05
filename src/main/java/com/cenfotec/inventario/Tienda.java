package com.cenfotec.inventario;

import java.util.Locale;

/**
 * Tienda: une las cuatro estructuras del proyecto.
 * El inventario es un ArbolProductos, los clientes esperan en una ColaClientes,
 * cada cliente compra con su carrito (una ListaProductos) y las entregas se calculan
 * sobre un mapa (Grafo ponderado no dirigido) donde la Tienda y los Clientes son vertices.
 *
 * Decision: el stock se descuenta del arbol en el momento de agregar al carrito.
 * Asi nunca se puede vender dos veces la misma unidad a clientes que estan en la cola.
 */
public class Tienda {

    private String nombre;
    private String ubicacion;
    private ArbolProductos inventario;
    private ColaClientes colaClientes;
    private Grafo mapa;

    /**
     * Crea una tienda con el inventario y la cola vacios. Su ubicacion se agrega
     * como primer vertice del mapa de entregas.
     */
    public Tienda(String nombre, String ubicacion) {
        this.nombre = nombre;
        this.ubicacion = ubicacion.trim();
        this.inventario = new ArbolProductos();
        this.colaClientes = new ColaClientes();
        this.mapa = new Grafo();
        this.mapa.agregarVertice(this.ubicacion);
    }

    /** Retorna el nombre de la tienda. */
    public String getNombre() {
        return nombre;
    }

    /** Retorna la ubicacion de la tienda (vertice del mapa desde donde salen las entregas). */
    public String getUbicacion() {
        return ubicacion;
    }

    /** Retorna el mapa de entregas (grafo de ubicaciones). */
    public Grafo getMapa() {
        return mapa;
    }

    /** Retorna el inventario (arbol de productos). */
    public ArbolProductos getInventario() {
        return inventario;
    }

    /** Retorna la cola de clientes. */
    public ColaClientes getColaClientes() {
        return colaClientes;
    }

    /** Agrega un producto al inventario. Retorna false si el nombre ya existe. */
    public boolean agregarProductoInventario(Producto producto) {
        return inventario.insertar(producto);
    }

    /** Busca un producto del inventario por nombre; null si no existe. */
    public Producto buscarProducto(String nombreProducto) {
        return inventario.buscar(nombreProducto);
    }

    /**
     * Pone al cliente al final de la cola y agrega su ubicacion al mapa como vertice
     * (si todavia no existia). Retorna true si la ubicacion era nueva en el mapa:
     * en ese caso queda sin conexiones hasta que se le agregue una arista.
     */
    public boolean registrarCliente(Cliente cliente) {
        boolean ubicacionNueva = mapa.agregarVertice(cliente.getUbicacion());
        // Se guarda el nombre como quedo en el mapa ("san pedro" -> "San Pedro").
        cliente.setUbicacion(mapa.obtenerNombreGuardado(cliente.getUbicacion()));
        colaClientes.encolar(cliente);
        return ubicacionNueva;
    }

    /**
     * Indica si se puede entregar al cliente: su ubicacion debe estar conectada
     * (por algun camino) con la ubicacion de la tienda.
     */
    public boolean puedeEntregarA(Cliente cliente) {
        return mapa.estanConectados(ubicacion, cliente.getUbicacion());
    }

    /** Retorna el siguiente cliente que se atenderia, sin sacarlo de la cola; null si esta vacia. */
    public Cliente verSiguienteCliente() {
        return colaClientes.verSiguiente();
    }

    /**
     * Saca de la cola al siguiente cliente segun su prioridad, solo si su ubicacion esta
     * conectada con la tienda. Retorna null si la cola esta vacia o si el cliente no se
     * puede atender (en ese caso sigue en la cola).
     */
    public Cliente atenderCliente() {
        Cliente siguiente = colaClientes.verSiguiente();
        if (siguiente == null || !puedeEntregarA(siguiente)) {
            return null;
        }
        return colaClientes.atenderSiguiente();
    }

    /** Calcula con Dijkstra la ruta mas corta desde la tienda hasta el cliente; null si no hay camino. */
    public Ruta calcularRutaEntrega(Cliente cliente) {
        return mapa.buscarRuta(ubicacion, cliente.getUbicacion());
    }

    /** Imprime la ruta de entrega mas corta (Dijkstra) y su distancia, debajo de la factura. */
    public void imprimirRutaEntrega(Cliente cliente) {
        Ruta ruta = calcularRutaEntrega(cliente);
        System.out.println("  ENTREGA A DOMICILIO (camino mas corto - Dijkstra)");
        System.out.println("  Destino:   " + ListaProductos.sinTildes(cliente.getUbicacion()));
        if (ruta == null) {
            System.out.println("  No hay camino entre la tienda y la ubicacion del cliente.");
        } else {
            System.out.println("  Ruta:      " + ruta.caminoComoTexto());
            System.out.println("  Distancia: " + ruta.getDistanciaTotal() + " km");
        }
        System.out.println("==============================================================");
    }

    /**
     * Pasa unidades del inventario al carrito del cliente y las descuenta del arbol.
     * Retorna un mensaje con lo que paso. Rechaza cantidades menores a 1,
     * productos agotados y cantidades mayores a lo disponible.
     */
    public String agregarAlCarrito(Cliente cliente, Producto productoDelInventario, int cantidad) {
        if (productoDelInventario == null) {
            return "El producto no existe en el inventario.";
        }
        int disponible = productoDelInventario.getCantidad();
        if (disponible == 0) {
            return "Producto agotado.";
        }
        if (cantidad < 1) {
            return "La cantidad debe ser al menos 1.";
        }
        if (cantidad > disponible) {
            return "Solo hay " + disponible + " disponibles. No se agrego.";
        }
        productoDelInventario.setCantidad(disponible - cantidad);
        cliente.agregarAlCarrito(productoDelInventario, cantidad);
        return "Agregado al carrito: " + cantidad + " x " + ListaProductos.sinTildes(productoDelInventario.getNombre())
                + " (quedan " + productoDelInventario.getCantidad() + ").";
    }

    /** Imprime la factura del cliente: una linea por producto con su subtotal y el total acumulado. */
    public void imprimirFactura(Cliente cliente) {
        String linea = "==============================================================";
        System.out.println(linea);
        System.out.println("  FACTURA - " + ListaProductos.sinTildes(nombre));
        System.out.println("  Cliente: " + ListaProductos.sinTildes(cliente.getNombre())
                + "  (" + cliente.getTipoCliente() + ")");
        System.out.println(linea);
        ListaProductos carrito = cliente.getCarrito();
        if (carrito.estaVacia()) {
            System.out.println("  El carrito esta vacio: no hay nada que cobrar.");
        } else {
            System.out.printf("%-28s %6s %12s %13s%n", "Producto", "Cant.", "P. unitario", "Subtotal");
            double total = 0.0;
            Nodo actual = carrito.getCabeza();
            while (actual != null) {
                Producto p = actual.getProducto();
                double subtotal = p.calcularCostoTotal();
                total += subtotal;
                System.out.printf(Locale.US, "%-28s %6d %,12.2f %,13.2f%n", ListaProductos.sinTildes(p.getNombre()),
                        p.getCantidad(), p.getPrecio(), subtotal);
                actual = actual.getSiguiente();
            }
            System.out.println("--------------------------------------------------------------");
            System.out.printf(Locale.US, "%-48s %,13.2f%n", "TOTAL (colones)", total);
        }
        System.out.println(linea);
    }
}
