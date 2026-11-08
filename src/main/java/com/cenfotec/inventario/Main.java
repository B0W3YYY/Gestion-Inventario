package com.cenfotec.inventario;

import javax.swing.SwingUtilities;
import java.awt.GraphicsEnvironment;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.io.File;
import java.nio.charset.Charset;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.Locale;
import java.util.Scanner;
import java.util.concurrent.CountDownLatch;
import java.util.function.Function;

/**
 * Clase principal del programa. Contiene la rutina main() y el menu() de consola
 * de la Tienda (Avance 2): inventario en un arbol, clientes en una cola de prioridad
 * y compra con el carrito (ListaProductos) de cada cliente.
 * El menu del avance 1 (lista enlazada e interfaz grafica) se conserva como
 * opcion secundaria en menuAvance1(). Las reglas de los datos estan en ReglasProducto, compartidas
 * con la interfaz grafica.
 * La consola muestra todo sin tildes, porque algunas consolas no las muestran bien.
 */
public class Main {

    private static Scanner scanner;

    /** Lista del avance 1: se crea una sola vez para que sus productos se conserven al volver a la opcion 7. */
    private static final ListaProductos listaAvance1 = new ListaProductos();

    /** Punto de entrada: crea la Tienda, ofrece cargar datos de ejemplo y abre el menu. */
    public static void main(String[] args) {
        // 1. Lector de consola (con la codificacion correcta para las tildes).
        scanner = new Scanner(System.in, codificacionEntrada());
        // 2. La tienda: inventario (arbol) + cola de clientes.
        Tienda tienda = new Tienda("Super Cenfotec");
        // 3. Datos de ejemplo opcionales para probar rapido.
        if (preguntarSiNo("Desea cargar 10 productos de ejemplo? (s/n)")) {
            cargarDatosDemo(tienda);
            System.out.println("Se cargaron " + tienda.getInventario().contarProductos() + " productos de ejemplo.");
        }
        // 4. Menu principal de la tienda.
        menu(tienda);
    }

    // ------------------------------------------------------------------
    // Menu de la tienda (Avance 2)
    // ------------------------------------------------------------------

    /** Menu principal de la tienda; se repite hasta que el usuario elige 0. */
    private static void menu(Tienda tienda) {
        int opcion;
        do {
            System.out.println();
            System.out.println("==========================================");
            System.out.println("   " + tienda.getNombre() + " - Menu principal");
            System.out.println("==========================================");
            System.out.println("Productos en inventario: " + tienda.getInventario().contarProductos()
                    + "  |  Clientes en cola: " + tienda.getColaClientes().getTamanio());
            System.out.println("1. Agregar producto al inventario");
            System.out.println("2. Ver inventario (orden alfabetico)");
            System.out.println("3. Buscar producto");
            System.out.println("4. Registrar cliente y llenar su carrito");
            System.out.println("5. Ver cola de clientes");
            System.out.println("6. Atender siguiente cliente (imprime factura)");
            System.out.println("7. Menu del avance 1 (lista enlazada / interfaz grafica)");
            System.out.println("0. Salir");
            opcion = leerEntero("Seleccione una opcion", 0, 7);
            System.out.println("------------------------------------------");
            switch (opcion) {
                case 1:
                    agregarProductoTienda(tienda);
                    break;
                case 2:
                    System.out.println("--- Inventario ---");
                    tienda.getInventario().imprimirInOrden();
                    break;
                case 3:
                    buscarProductoTienda(tienda);
                    break;
                case 4:
                    registrarCliente(tienda);
                    break;
                case 5:
                    System.out.println("--- Cola de clientes (orden de llegada) ---");
                    tienda.getColaClientes().imprimirCola();
                    break;
                case 6:
                    atenderCliente(tienda);
                    break;
                case 7:
                    menuAvance1(listaAvance1);
                    break;
                case 0:
                    System.out.println("Gracias por usar el sistema. Hasta luego!");
                    break;
            }
        } while (opcion != 0);
    }

    /** Pide los datos de un producto (con las reglas de ReglasProducto) y lo agrega al arbol. */
    private static void agregarProductoTienda(Tienda tienda) {
        System.out.println("--- Agregar producto al inventario ---");
        int categoria = elegirOpcion("Categoria", ReglasProducto.CATEGORIAS, -1);
        String tipo = ReglasProducto.TIPOS[categoria][elegirOpcion("Tipo de producto", ReglasProducto.TIPOS[categoria], -1)];
        String nombre = null;
        while (nombre == null) {
            System.out.print("Detalle del nombre, va despues de \"" + paraConsola(tipo) + "\" (Enter si no tiene): ");
            try {
                // Se pasa una lista vacia: el nombre repetido lo revisa el arbol al insertar.
                nombre = ReglasProducto.armarNombre(tipo, leerTexto(), new ListaProductos(), null);
                Producto existente = tienda.buscarProducto(nombre);
                if (existente != null) {
                    System.out.println("Ya existe \"" + paraConsola(existente.getNombre()) + "\" en el inventario.");
                    nombre = null;
                }
            } catch (IllegalArgumentException e) {
                System.out.println(paraConsola(e.getMessage()));
            }
        }
        double precio = 0;
        boolean listo = false;
        while (!listo) {
            System.out.print("Precio unitario en colones (ej. 1500.50): ");
            try {
                precio = ReglasProducto.convertirPrecio(leerTexto());
                listo = true;
            } catch (IllegalArgumentException e) {
                System.out.println(paraConsola(e.getMessage()));
            }
        }
        int cantidad = 0;
        listo = false;
        while (!listo) {
            System.out.print("Cantidad disponible: ");
            try {
                cantidad = ReglasProducto.convertirCantidad(leerTexto());
                listo = true;
            } catch (IllegalArgumentException e) {
                System.out.println(paraConsola(e.getMessage()));
            }
        }
        LocalDate fecha = null;
        listo = false;
        while (!listo) {
            System.out.print("Fecha de vencimiento dd/mm/aaaa (Enter si no vence): ");
            try {
                fecha = ReglasProducto.convertirFecha(leerTexto());
                listo = true;
            } catch (IllegalArgumentException e) {
                System.out.println(paraConsola(e.getMessage()));
            }
        }
        Producto producto = new Producto(nombre, precio, ReglasProducto.CATEGORIAS[categoria], fecha, cantidad);
        if (tienda.agregarProductoInventario(producto)) {
            System.out.println("Producto agregado: " + producto);
        } else {
            System.out.println("No se agrego: ya existe un producto con ese nombre.");
        }
    }

    /** Busca un producto del arbol por nombre. */
    private static void buscarProductoTienda(Tienda tienda) {
        System.out.println("--- Buscar producto ---");
        if (tienda.getInventario().estaVacio()) {
            System.out.println("El inventario esta vacio.");
            return;
        }
        String nombre = leerNoVacio("Nombre del producto");
        Producto producto = tienda.buscarProducto(nombre);
        if (producto == null) {
            System.out.println("No se encontro \"" + paraConsola(nombre) + "\". Use la opcion 2 para ver los nombres.");
        } else {
            System.out.println("Encontrado: " + producto);
        }
    }

    /** Registra un cliente: pide nombre y prioridad, llena su carrito y lo pone en la cola. */
    private static void registrarCliente(Tienda tienda) {
        System.out.println("--- Registrar cliente ---");
        if (tienda.getInventario().estaVacio()) {
            System.out.println("El inventario esta vacio: agregue productos antes de registrar clientes.");
            return;
        }
        String nombre = leerNoVacio("Nombre del cliente");
        System.out.print("Identificacion (Enter si no tiene): ");
        String identificacion = leerTexto();
        System.out.println("Tipo de cliente:");
        System.out.println("  1. Basico");
        System.out.println("  2. Afiliado");
        System.out.println("  3. Premium (se atiende primero)");
        int prioridad = leerEntero("Prioridad", 1, 3);
        Cliente cliente = new Cliente(nombre, identificacion, prioridad);

        llenarCarrito(tienda, cliente);
        if (cliente.getCarrito().estaVacia()) {
            System.out.println("El carrito quedo vacio: el cliente no se agrego a la cola.");
            return;
        }
        tienda.registrarCliente(cliente);
        System.out.printf(Locale.US, "Cliente \"%s\" (%s) agregado a la cola. Total del carrito: %,.2f colones.%n",
                paraConsola(cliente.getNombre()), cliente.getTipoCliente(), cliente.calcularTotalCarrito());
    }

    /** Sub-ciclo para comprar: elige producto por numero o nombre y la cantidad, hasta que el usuario termine. */
    private static void llenarCarrito(Tienda tienda, Cliente cliente) {
        ArbolProductos inventario = tienda.getInventario();
        boolean seguir = true;
        while (seguir) {
            System.out.println();
            System.out.println("--- Inventario disponible ---");
            inventario.imprimirInOrden();
            System.out.print("Numero o nombre del producto (0 o Enter para terminar): ");
            String texto = leerTexto();
            if (texto.isEmpty() || texto.equals("0")) {
                seguir = false;
            } else {
                Producto producto;
                if (esNumero(texto)) {
                    // Mas de 9 digitos no cabe en un int y no puede ser una posicion valida.
                    producto = (texto.length() > 9) ? null : inventario.obtenerEnPosicion(Integer.parseInt(texto));
                } else {
                    producto = inventario.buscar(texto);
                }
                if (producto == null) {
                    System.out.println("No existe ese producto. Intente de nuevo.");
                } else if (producto.getCantidad() == 0) {
                    System.out.println("Producto agotado.");
                } else {
                    int cantidad = leerEntero("Cantidad (disponible " + producto.getCantidad() + ", 0 para cancelar)",
                            0, ReglasProducto.CANTIDAD_MAXIMA);
                    if (cantidad > 0) {
                        System.out.println(tienda.agregarAlCarrito(cliente, producto, cantidad));
                    }
                }
            }
        }
    }

    /** Atiende al siguiente cliente segun su prioridad e imprime su factura. */
    private static void atenderCliente(Tienda tienda) {
        System.out.println("--- Atender cliente ---");
        Cliente cliente = tienda.atenderCliente();
        if (cliente == null) {
            System.out.println("Cola vacia: no hay clientes por atender.");
            return;
        }
        tienda.imprimirFactura(cliente);
        System.out.println("Cliente atendido. Quedan " + tienda.getColaClientes().getTamanio() + " en la cola.");
    }

    /** Carga 10 productos de ejemplo para probar el programa rapidamente. */
    private static void cargarDatosDemo(Tienda tienda) {
        tienda.agregarProductoInventario(new Producto("Leche entera 1 L", 950, "Lácteos", LocalDate.of(2026, 12, 20), 30));
        tienda.agregarProductoInventario(new Producto("Arroz blanco 2 kg", 2100, "Granos", null, 40));
        tienda.agregarProductoInventario(new Producto("Café molido 500 g", 3800, "Bebidas", null, 15));
        tienda.agregarProductoInventario(new Producto("Pan cuadrado", 1450, "Panadería", LocalDate.of(2026, 11, 15), 12));
        tienda.agregarProductoInventario(new Producto("Frijoles negros 1 kg", 1600, "Granos", null, 25));
        tienda.agregarProductoInventario(new Producto("Atún en agua", 1150, "Enlatados", LocalDate.of(2028, 3, 1), 50));
        tienda.agregarProductoInventario(new Producto("Queso fresco", 2900, "Lácteos", LocalDate.of(2026, 11, 25), 10));
        tienda.agregarProductoInventario(new Producto("Banano", 150, "Frutas y verduras", null, 100));
        tienda.agregarProductoInventario(new Producto("Detergente 1 kg", 2750, "Limpieza", null, 20));
        tienda.agregarProductoInventario(new Producto("Jugo de naranja", 1300, "Bebidas", LocalDate.of(2027, 1, 10), 0));
    }

    /** Lee un numero entero entre min y max; repite la pregunta mientras la entrada no sea valida. */
    private static int leerEntero(String pregunta, int min, int max) {
        while (true) {
            System.out.print(pregunta + ": ");
            String texto = leerTexto();
            if (esNumero(texto)) {
                try {
                    int numero = Integer.parseInt(texto);
                    if (numero >= min && numero <= max) {
                        return numero;
                    }
                } catch (NumberFormatException e) {
                    // numero demasiado grande: cae al mensaje de abajo
                }
            }
            System.out.println("Entrada invalida. Escriba un numero del " + min + " al " + max + ".");
        }
    }

    /** Lee un texto que no puede quedar vacio. */
    private static String leerNoVacio(String pregunta) {
        while (true) {
            System.out.print(pregunta + ": ");
            String texto = leerTexto();
            if (!texto.isEmpty()) {
                return texto;
            }
            System.out.println("Este dato no puede quedar vacio.");
        }
    }

    /** Pregunta s/n hasta recibir una respuesta valida. */
    private static boolean preguntarSiNo(String pregunta) {
        while (true) {
            System.out.print(pregunta + ": ");
            String texto = leerTexto();
            if (texto.equalsIgnoreCase("s")) {
                return true;
            }
            if (texto.equalsIgnoreCase("n")) {
                return false;
            }
            System.out.println("Responda s (si) o n (no).");
        }
    }

    /** Indica si el texto tiene solo digitos (y al menos uno). */
    private static boolean esNumero(String texto) {
        if (texto.isEmpty()) {
            return false;
        }
        for (int i = 0; i < texto.length(); i++) {
            if (!Character.isDigit(texto.charAt(i))) {
                return false;
            }
        }
        return true;
    }

    // ------------------------------------------------------------------
    // Menu del avance 1 (lista enlazada), se conserva como opcion secundaria
    // ------------------------------------------------------------------

    /**
     * Codificacion en la que llega lo que escribe el usuario. En la consola de Windows el texto
     * llega en la codificacion de la consola (ej. cp437 o cp850), no en UTF-8: sin esto
     * "orgánico año" se guardaria como "org?nico a?o". Java 25 o superior la informa en
     * stdin.encoding; si es igual a native.encoding la entrada no viene de una consola (ej. la de
     * un IDE) y se usa la codificacion por defecto, igual que en versiones anteriores de Java.
     */
    private static Charset codificacionEntrada() {
        String consola = System.getProperty("stdin.encoding");
        if (consola != null && !consola.equalsIgnoreCase(System.getProperty("native.encoding"))
                && Charset.isSupported(consola)) {
            return Charset.forName(consola);
        }
        return Charset.defaultCharset();
    }

    /** Ciclo del menu del avance 1 (lista enlazada); al salir se vuelve al menu de la tienda. */
    private static void menuAvance1(ListaProductos lista) {
        int opcion;
        do {
            System.out.println();
            System.out.println("===== Gestion de Inventarios =====");
            System.out.println("Productos en la lista: " + lista.getTamanio() + "\n");
            System.out.println("1. Insertar producto al inicio");
            System.out.println("2. Insertar producto al final");
            System.out.println("3. Modificar producto");
            System.out.println("4. Agregar imagen a un producto");
            System.out.println("5. Eliminar producto");
            System.out.println("6. Listar productos");
            System.out.println("7. Buscar producto por nombre");
            System.out.println("8. Reporte de costos");
            System.out.println("9. Abrir interfaz grafica");
            System.out.println("0. Volver al menu de la tienda");
            opcion = leerValor("Seleccione una opcion", null, texto -> convertirNumero(texto, 0, 9));

            switch (opcion) {
                case 1:
                    insertarProducto(lista, true);
                    break;
                case 2:
                    insertarProducto(lista, false);
                    break;
                case 3:
                    modificarProducto(lista);
                    break;
                case 4:
                    agregarImagen(lista);
                    break;
                case 5:
                    eliminarProducto(lista);
                    break;
                case 6:
                    System.out.println("--- Lista de productos ---");
                    lista.imprimirProductos();
                    break;
                case 7:
                    buscarProducto(lista);
                    break;
                case 8:
                    lista.imprimirReporteCostos();
                    break;
                case 9:
                    abrirInterfazGrafica(lista);
                    break;
                case 0:
                    System.out.println("Volviendo al menu de la tienda...");
                    break;
            }
        } while (opcion != 0);
    }

    /** Pide los datos de un producto nuevo y lo inserta al inicio o al final de la lista. */
    private static void insertarProducto(ListaProductos lista, boolean alInicio) {
        System.out.println(alInicio ? "--- Insertar producto al inicio ---" : "--- Insertar producto al final ---");
        int categoria = elegirOpcion("Categoria", ReglasProducto.CATEGORIAS, -1);
        String tipo = ReglasProducto.TIPOS[categoria][elegirOpcion("Tipo de producto", ReglasProducto.TIPOS[categoria], -1)];
        String nombre = leerValor("Detalle del nombre, va despues de \"" + paraConsola(tipo)
                + "\" (ej. entera 1 L; Enter si no tiene)", null, texto -> ReglasProducto.armarNombre(tipo, texto, lista, null));
        double precio = leerValor("Precio unitario en colones (ej. 1500.50)", null, ReglasProducto::convertirPrecio);
        int cantidad = leerValor("Cantidad", null, ReglasProducto::convertirCantidad);
        LocalDate fecha = leerValor("Fecha de vencimiento dd/mm/aaaa (Enter si no vence)", null, ReglasProducto::convertirFecha);

        Producto producto = new Producto(nombre, precio, ReglasProducto.CATEGORIAS[categoria], fecha, cantidad);
        if (alInicio) {
            lista.insertarAlInicio(producto);
        } else {
            lista.insertarAlFinal(producto);
        }
        System.out.println("Producto agregado " + (alInicio ? "al inicio" : "al final") + " de la lista: " + producto);
    }

    /** Elige un producto y cambia sus datos; Enter conserva el valor actual de cada dato. */
    private static void modificarProducto(ListaProductos lista) {
        System.out.println("--- Modificar producto ---");
        Producto producto = elegirProducto(lista);
        if (producto == null) {
            return;
        }
        System.out.println("Datos actuales: " + producto);
        System.out.println("Presione Enter para conservar el valor que aparece entre [ ].");

        // El nombre es tipo + detalle (ej. "Leche entera"): se separa para poder cambiar cada parte.
        String[] partes = producto.getNombre().split(" ", 2);
        int categoriaActual = Arrays.asList(ReglasProducto.CATEGORIAS).indexOf(producto.getCategoria());
        int categoria = elegirOpcion("Categoria", ReglasProducto.CATEGORIAS, categoriaActual);
        String[] tipos = ReglasProducto.TIPOS[categoria];
        // Si cambia la categoria, el tipo actual ya no aplica y hay que elegir uno nuevo.
        int tipoActual = (categoria == categoriaActual) ? Arrays.asList(tipos).indexOf(partes[0]) : -1;
        String tipo = tipos[elegirOpcion("Tipo de producto", tipos, tipoActual)];
        String nombre = leerValor("Detalle del nombre (N/A = sin detalle)", partes.length > 1 ? partes[1] : "N/A",
                texto -> ReglasProducto.armarNombre(tipo, texto, lista, producto));
        double precio = leerValor("Precio unitario en colones",
                String.format(Locale.US, "%.2f", producto.getPrecio()), ReglasProducto::convertirPrecio);
        int cantidad = leerValor("Cantidad", String.valueOf(producto.getCantidad()), ReglasProducto::convertirCantidad);
        LocalDate vence = producto.getFechaVencimiento();
        LocalDate fecha = leerValor("Fecha de vencimiento dd/mm/aaaa (N/A = no vence)",
                vence == null ? "N/A" : vence.format(ReglasProducto.FORMATO_FECHA), ReglasProducto::convertirFecha);

        lista.modificarProducto(producto.getNombre(), nombre, precio, ReglasProducto.CATEGORIAS[categoria], fecha, cantidad);
        System.out.println("Producto actualizado correctamente: " + producto);
    }

    /** Muestra las imagenes de la carpeta "imagenes" del proyecto y agrega la elegida al producto. */
    private static void agregarImagen(ListaProductos lista) {
        System.out.println("--- Agregar imagen a un producto ---");
        Producto producto = elegirProducto(lista);
        if (producto == null) {
            return;
        }
        File carpeta = ReglasProducto.carpetaImagenes();
        File[] imagenes = carpeta.listFiles(ReglasProducto::esArchivoDeImagen);
        if (imagenes == null || imagenes.length == 0) {
            System.out.println("No hay imagenes .jpg o .png en la carpeta \"" + paraConsola(carpeta.getPath())
                    + "\". Copie ahi la imagen y vuelva a intentarlo.");
            return;
        }
        Arrays.sort(imagenes);
        System.out.println("Imagenes de la carpeta \"" + ReglasProducto.CARPETA_IMAGENES + "\":");
        // En columnas, para que muchas imagenes no llenen la pantalla (ej. 65 imagenes = 22 filas de 3).
        String[] opciones = new String[imagenes.length];
        int ancho = 0;
        for (int i = 0; i < imagenes.length; i++) {
            opciones[i] = String.format("%3d. %s", i + 1, paraConsola(imagenes[i].getName()));
            ancho = Math.max(ancho, opciones[i].length());
        }
        int columnas = Math.max(1, Math.min(3, 78 / (ancho + 2)));
        for (int i = 0; i < opciones.length; i++) {
            boolean finDeFila = (i + 1) % columnas == 0 || i == opciones.length - 1;
            System.out.print(finDeFila ? "  " + opciones[i] + "\n" : String.format("  %-" + ancho + "s", opciones[i]));
        }
        int numero = leerValor("Numero de la imagen (0 para cancelar)", null,
                texto -> convertirNumero(texto, 0, imagenes.length));
        if (numero == 0) {
            return;
        }
        try {
            String ruta = ReglasProducto.convertirRutaImagen(imagenes[numero - 1], producto);
            lista.agregarImagenAProducto(producto.getNombre(), ruta);
            System.out.println("Imagen agregada correctamente: " + paraConsola(ruta));
        } catch (IllegalArgumentException e) {
            System.out.println(paraConsola(e.getMessage()));
        }
    }

    /** Elige un producto, pide confirmacion y lo elimina de la lista. */
    private static void eliminarProducto(ListaProductos lista) {
        System.out.println("--- Eliminar producto ---");
        Producto producto = elegirProducto(lista);
        if (producto == null) {
            return;
        }
        String nombre = paraConsola(producto.getNombre());
        boolean confirmado = leerValor("Esta seguro de que desea eliminar \"" + nombre + "\"? (s/n)",
                null, Main::convertirSiNo);
        if (!confirmado) {
            System.out.println("No se elimino el producto.");
            return;
        }
        lista.eliminarProducto(producto.getNombre());
        System.out.println("Producto \"" + nombre + "\" eliminado correctamente.");
    }

    /** Busca un producto con buscarPorNombre (no importan tildes, mayusculas ni espacios de mas). */
    private static void buscarProducto(ListaProductos lista) {
        System.out.println("--- Buscar producto ---");
        if (lista.estaVacia()) {
            System.out.println("La lista de productos esta vacia.");
            return;
        }
        String nombre = leerValor("Nombre completo del producto", null, texto -> {
            if (texto.isEmpty()) {
                throw new IllegalArgumentException("Escriba el nombre.");
            }
            return texto;
        });
        Producto producto = lista.buscarPorNombre(nombre);
        if (producto == null) {
            System.out.println("No se encontro ningun producto llamado \"" + paraConsola(nombre)
                    + "\". Use la opcion 6 para ver los nombres.");
        } else {
            System.out.println("Encontrado: " + producto);
        }
    }

    /**
     * Abre la interfaz grafica con la misma lista. La consola espera hasta que se cierre
     * la ventana, asi nunca se usan las dos a la vez; al cerrarla se vuelve a este menu.
     */
    private static void abrirInterfazGrafica(ListaProductos lista) {
        if (GraphicsEnvironment.isHeadless()) {
            System.out.println("Este equipo no tiene pantalla grafica; use el menu de consola.");
            return;
        }
        System.out.println("Abriendo la interfaz grafica. Cierrela para volver a este menu.");
        CountDownLatch ventanaCerrada = new CountDownLatch(1);
        // Swing pide crear las ventanas en su propio hilo (Event Dispatch Thread).
        SwingUtilities.invokeLater(() -> {
            Estilo.aplicarTema();
            VentanaPrincipal ventana = new VentanaPrincipal(lista);
            ventana.addWindowListener(new WindowAdapter() {
                @Override
                public void windowClosed(WindowEvent e) {
                    ventanaCerrada.countDown(); // avisa a la consola que puede continuar
                }
            });
            ventana.setVisible(true);
        });
        try {
            ventanaCerrada.await();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        System.out.println("Interfaz grafica cerrada. Productos en la lista: " + lista.getTamanio());
    }

    // ------------------------------------------------------------------
    // Lectura de datos
    // ------------------------------------------------------------------

    /** Muestra la lista numerada y retorna el producto elegido, o null si esta vacia o se cancela con 0. */
    private static Producto elegirProducto(ListaProductos lista) {
        if (lista.estaVacia()) {
            System.out.println("La lista de productos esta vacia.");
            return null;
        }
        lista.imprimirProductos();
        int posicion = leerValor("Numero del producto (0 para cancelar)", null,
                texto -> convertirNumero(texto, 0, lista.getTamanio()));
        return lista.obtenerProducto(posicion); // la posicion 0 no existe: retorna null (cancelar)
    }

    /**
     * Muestra las opciones numeradas y retorna el indice elegido (0 = la primera).
     * Si actual es un indice valido (al modificar), Enter conserva esa opcion.
     */
    private static int elegirOpcion(String titulo, String[] opciones, int actual) {
        System.out.println(titulo + ":");
        for (int i = 0; i < opciones.length; i++) {
            System.out.println("  " + (i + 1) + ". " + paraConsola(opciones[i]) + (i == actual ? "  (actual)" : ""));
        }
        String textoActual = (actual >= 0) ? String.valueOf(actual + 1) : null;
        return leerValor("Numero de la opcion", textoActual, texto -> convertirNumero(texto, 1, opciones.length)) - 1;
    }

    /**
     * Pregunta un dato hasta que sea valido. convertir revisa el texto y lo transforma, o lanza
     * IllegalArgumentException con el mensaje para el usuario. Al modificar, textoActual es el
     * valor que ya tenia el producto: si el usuario solo presiona Enter, se usa ese valor
     * (el original; en pantalla se muestra sin tildes).
     */
    private static <T> T leerValor(String pregunta, String textoActual, Function<String, T> convertir) {
        System.out.print(pregunta + (textoActual != null ? " [" + paraConsola(textoActual) + "]" : "") + ": ");
        while (true) {
            String texto = leerTexto();
            if (texto.isEmpty() && textoActual != null) {
                texto = textoActual; // Enter = conservar el valor actual
            }
            try {
                return convertir.apply(texto);
            } catch (IllegalArgumentException e) {
                System.out.print(paraConsola(e.getMessage()) + " Intente de nuevo: ");
            }
        }
    }

    /** Lee una linea de texto y le quita los espacios al inicio y al final. */
    private static String leerTexto() {
        // Si la entrada se termina (Ctrl+Z / Ctrl+D) se sale en orden,
        // en vez de caerse con una NoSuchElementException.
        if (!scanner.hasNextLine()) {
            System.out.println();
            System.out.println("No hay mas datos de entrada. Saliendo del sistema...");
            System.exit(0);
        }
        // PowerShell agrega una marca invisible (BOM) al inicio cuando se le pasan datos
        // al programa con una tuberia (|); sin quitarla, la primera respuesta se tomaria como invalida.
        return scanner.nextLine().replace("﻿", "").trim();
    }

    /** Convierte el texto en un numero entero entre min y max (o lanza el error para volver a preguntar). */
    private static int convertirNumero(String texto, int min, int max) {
        int numero;
        try {
            numero = Integer.parseInt(texto);
        } catch (NumberFormatException e) {
            numero = min - 1; // no es un numero: se trata como fuera de rango
        }
        if (numero < min || numero > max) {
            throw new IllegalArgumentException("Escriba un numero del " + min + " al " + max + ".");
        }
        return numero;
    }

    /** Convierte "s" en true y "n" en false (sin importar mayusculas). */
    private static boolean convertirSiNo(String texto) {
        if (texto.equalsIgnoreCase("s")) {
            return true;
        }
        if (texto.equalsIgnoreCase("n")) {
            return false;
        }
        throw new IllegalArgumentException("Responda s (si) o n (no).");
    }

    /**
     * Prepara un texto que no se escribio aqui (nombres de productos, archivos y mensajes
     * de ReglasProducto, que tambien usa la ventana) para la consola: sin tildes y con
     * comillas normales en vez de « ».
     */
    private static String paraConsola(String texto) {
        return ListaProductos.sinTildes(texto).replace('«', '"').replace('»', '"');
    }
}
