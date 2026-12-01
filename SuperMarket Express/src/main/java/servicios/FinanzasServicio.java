package servicios;

import dao.CompraDAO;
import dao.VentaDAO;

/**
 * Servicio de finanzas. Los totales se calculan desde las ventas (ingresos) y las
 * compras (gastos) guardadas en la base de datos, así siempre coinciden con el detalle.
 */
public class FinanzasServicio {

    private final VentaDAO ventas = new VentaDAO();
    private final CompraDAO compras = new CompraDAO();

    public double obtenerIngresos() {
        return ventas.totalVendido();
    }

    public double obtenerGastos() {
        return compras.totalComprado();
    }

    public double calcularGanancia() {
        return obtenerIngresos() - obtenerGastos();
    }
}
