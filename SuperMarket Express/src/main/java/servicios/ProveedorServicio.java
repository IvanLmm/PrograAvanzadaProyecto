package servicios;

import dao.ProveedorDAO;
import modelo.Proveedor;
import java.util.List;

/**
 * Servicio de proveedores (tabla Proveedores).
 */
public class ProveedorServicio {

    private final ProveedorDAO dao = new ProveedorDAO();

    /** Guarda el proveedor; la base de datos le asigna su Id. */
    public void agregar(Proveedor proveedor) {
        dao.crear(proveedor);
    }

    public List<Proveedor> listar() {
        return dao.listar();
    }

    /** Busca proveedores cuyo nombre contenga el texto (sin distinguir mayúsculas). */
    public List<Proveedor> buscarPorNombre(String texto) {
        return dao.buscarPorNombre(texto);
    }

    public Proveedor buscar(int id) {
        return dao.buscarPorId(id);
    }

    public boolean actualizar(Proveedor proveedor) {
        return dao.actualizar(proveedor);
    }

    public boolean eliminar(int id) {
        return dao.eliminar(id);
    }
}
