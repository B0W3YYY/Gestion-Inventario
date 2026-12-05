package com.cenfotec.inventario;

/**
 * Cliente de la tienda. Tiene una prioridad (1 = basico, 2 = afiliado, 3 = premium)
 * que decide su turno en la cola, un carrito que es una ListaProductos y una ubicacion
 * de entrega, que es un vertice del mapa (Grafo) de la Tienda.
 */
public class Cliente {

    private String nombre;
    private String identificacion;
    private int prioridad;
    private ListaProductos carrito;
    private String ubicacion;

    /**
     * Crea un cliente con el carrito vacio.
     * Lanza IllegalArgumentException si el nombre o la ubicacion estan vacios
     * o si la prioridad no es 1, 2 o 3.
     */
    public Cliente(String nombre, String identificacion, int prioridad, String ubicacion) {
        if (nombre == null || nombre.trim().isEmpty()) {
            throw new IllegalArgumentException("El nombre del cliente no puede estar vacio.");
        }
        if (prioridad < 1 || prioridad > 3) {
            throw new IllegalArgumentException("La prioridad debe ser 1, 2 o 3.");
        }
        if (ubicacion == null || ubicacion.trim().isEmpty()) {
            throw new IllegalArgumentException("La ubicacion del cliente no puede estar vacia.");
        }
        this.nombre = nombre.trim();
        this.identificacion = identificacion;
        this.prioridad = prioridad;
        this.carrito = new ListaProductos();
        this.ubicacion = ubicacion.trim();
    }

    /** Retorna la ubicacion de entrega del cliente (nombre de un vertice del mapa). */
    public String getUbicacion() {
        return ubicacion;
    }

    /** Cambia la ubicacion (la Tienda la usa para guardar el nombre tal como esta en el mapa). */
    public void setUbicacion(String ubicacion) {
        this.ubicacion = ubicacion;
    }

    /** Retorna el nombre del cliente. */
    public String getNombre() {
        return nombre;
    }

    /** Retorna la identificacion (puede ser null o vacia). */
    public String getIdentificacion() {
        return identificacion;
    }

    /** Retorna la prioridad (1, 2 o 3). */
    public int getPrioridad() {
        return prioridad;
    }

    /** Retorna el carrito de compras del cliente. */
    public ListaProductos getCarrito() {
        return carrito;
    }

    /** Retorna el tipo de cliente segun su prioridad: Basico, Afiliado o Premium. */
    public String getTipoCliente() {
        if (prioridad == 3) {
            return "Premium";
        }
        if (prioridad == 2) {
            return "Afiliado";
        }
        return "Basico";
    }

    /**
     * Agrega al carrito una copia del producto del inventario con la cantidad comprada
     * (mismo precio y categoria). Si ya estaba en el carrito, suma la cantidad.
     * No toca el inventario: eso lo hace Tienda.
     */
    public void agregarAlCarrito(Producto productoDelInventario, int cantidad) {
        Producto enCarrito = carrito.buscarPorNombre(productoDelInventario.getNombre());
        if (enCarrito != null) {
            enCarrito.setCantidad(enCarrito.getCantidad() + cantidad);
            return;
        }
        Producto copia = new Producto(productoDelInventario.getNombre(), productoDelInventario.getPrecio(),
                productoDelInventario.getCategoria(), productoDelInventario.getFechaVencimiento(), cantidad);
        carrito.insertarAlFinal(copia);
    }

    /** Retorna el total a pagar del carrito (suma de precio x cantidad). */
    public double calcularTotalCarrito() {
        return carrito.calcularCostoTotal();
    }

    /** Retorna cuantas unidades hay en el carrito. */
    public long contarArticulos() {
        return carrito.contarUnidades();
    }
}
