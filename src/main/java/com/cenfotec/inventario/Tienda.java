package com.cenfotec.inventario;

import java.util.Locale;

/**
 * Tienda: une las tres estructuras del proyecto.
 * El inventario es un ArbolProductos, los clientes esperan en una ColaClientes
 * y cada cliente compra con su carrito (una ListaProductos).
 *
 * Decision: el stock se descuenta del arbol en el momento de agregar al carrito.
 * Asi nunca se puede vender dos veces la misma unidad a clientes que estan en la cola.
 */
public class Tienda {

    private String nombre;
    private ArbolProductos inventario;
    private ColaClientes colaClientes;

    /** Crea una tienda con el inventario y la cola vacios. */
    public Tienda(String nombre) {
        this.nombre = nombre;
        this.inventario = new ArbolProductos();
        this.colaClientes = new ColaClientes();
    }

    /** Retorna el nombre de la tienda. */
    public String getNombre() {
        return nombre;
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

    /** Pone al cliente al final de la cola. */
    public void registrarCliente(Cliente cliente) {
        colaClientes.encolar(cliente);
    }

    /** Saca de la cola al siguiente cliente segun su prioridad; null si la cola esta vacia. */
    public Cliente atenderCliente() {
        return colaClientes.atenderSiguiente();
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
