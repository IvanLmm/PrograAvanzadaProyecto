package servicios;

import dao.VentaDAO;
import modelo.DetalleVenta;
import modelo.Venta;
import java.util.List;

/**
 * Servicio de ventas (tablas Ventas y DetalleVenta).
 */
public class VentasServicio {

    private final VentaDAO dao = new VentaDAO();

    /**
     * Registra una venta completa: guarda la venta y sus líneas y descuenta las existencias,
     * todo en una sola transacción. Lanza DatosException (por ejemplo, si falta existencia).
     */
    public Venta registrarVenta(int idCliente, int idEmpleado, List<DetalleVenta> lineas) {
        return dao.registrar(idCliente, idEmpleado, lineas);
    }

    public List<Venta> listar() {
        return dao.listar();
    }

    public double calcularTotal() {
        return dao.totalVendido();
    }
}
