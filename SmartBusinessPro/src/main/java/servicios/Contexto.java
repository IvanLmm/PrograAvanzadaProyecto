package servicios;

import util.GeneradorReportes;

/**
 * Instancias únicas de los servicios, compartidas por todas las pantallas.
 * Así los datos se conservan mientras el programa esté abierto,
 * incluso si se cierra sesión y se vuelve a entrar.
 */
public final class Contexto {

    public static final InventarioServicio inventario = new InventarioServicio();
    public static final CategoriaServicio categorias = new CategoriaServicio();
    public static final ClienteServicio clientes = new ClienteServicio();
    public static final EmpleadoServicio empleados = new EmpleadoServicio();
    public static final ProveedorServicio proveedores = new ProveedorServicio();
    public static final VentasServicio ventas = new VentasServicio();
    public static final ComprasServicio compras = new ComprasServicio();
    public static final FinanzasServicio finanzas = new FinanzasServicio();
    public static final ReportesServicio reportes = new ReportesServicio();
    public static final GeneradorReportes generadorReportes = new GeneradorReportes();

    private Contexto() {
    }
}
