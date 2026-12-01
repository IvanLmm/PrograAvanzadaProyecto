package servicios;

import dao.ClienteDAO;
import modelo.Cliente;
import java.util.List;

/**
 * Servicio de clientes (tabla Clientes).
 */
public class ClienteServicio {

    private final ClienteDAO dao = new ClienteDAO();

    /** Guarda el cliente; la base de datos le asigna su Id. */
    public void agregar(Cliente cliente) {
        dao.crear(cliente);
    }

    public List<Cliente> listar() {
        return dao.listar();
    }

    /** Baja lógica: el cliente deja de aparecer pero se conservan sus ventas. */
    public boolean eliminar(int id) {
        return dao.eliminar(id);
    }

    public Cliente buscar(int id) {
        return dao.buscarPorId(id);
    }

    public boolean actualizar(Cliente cliente) {
        return dao.actualizar(cliente);
    }
}
