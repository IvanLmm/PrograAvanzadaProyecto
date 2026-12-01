package servicios;

import dao.CompraDAO;
import modelo.Compra;
import modelo.DetalleCompra;
import java.util.List;

/**
 * Servicio de compras (tablas Compras y DetalleCompra).
 */
public class ComprasServicio {

    private final CompraDAO dao = new CompraDAO();

    /**
     * Registra una compra completa: guarda la compra y sus líneas y aumenta las existencias,
     * todo en una sola transacción. Lanza DatosException si algo falla.
     */
    public Compra registrarCompra(int idProveedor, List<DetalleCompra> lineas) {
        return dao.registrar(idProveedor, lineas);
    }

    public List<Compra> listar() {
        return dao.listar();
    }

    public double calcularTotal() {
        return dao.totalComprado();
    }
}
