package servicios;

import dao.ProductoDAO;
import modelo.Producto;
import java.util.List;

/**
 * Servicio de inventario: trabaja con la tabla Productos a través de ProductoDAO.
 */
public class InventarioServicio {

    private final ProductoDAO dao = new ProductoDAO();

    /** Guarda el producto; la base de datos le asigna su Id. */
    public void agregar(Producto producto) {
        dao.crear(producto);
    }

    public List<Producto> listar() {
        return dao.listar();
    }

    /** Baja lógica: el producto deja de aparecer pero se conserva el historial. */
    public boolean eliminar(int id) {
        return dao.eliminar(id);
    }

    public Producto buscar(int id) {
        return dao.buscarPorId(id);
    }

    public boolean actualizar(Producto producto) {
        return dao.actualizar(producto);
    }
}
