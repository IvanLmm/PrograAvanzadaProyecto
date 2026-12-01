package servicios;

import dao.EmpleadoDAO;
import modelo.Empleado;
import java.util.List;

/**
 * Servicio de empleados (tabla Empleados). El estado activo/inactivo se guarda en la base.
 */
public class EmpleadoServicio {

    private final EmpleadoDAO dao = new EmpleadoDAO();

    /** Guarda el empleado; la base de datos le asigna su Id. */
    public void agregar(Empleado empleado) {
        dao.crear(empleado);
    }

    /** Todos los empleados (activos e inactivos). */
    public List<Empleado> listar() {
        return dao.listar();
    }

    public List<Empleado> listarActivos() {
        return dao.listarActivos();
    }

    /** Baja lógica: deja al empleado inactivo. */
    public boolean eliminar(int id) {
        return dao.desactivar(id);
    }

    public Empleado buscar(int id) {
        return dao.buscarPorId(id);
    }

    public boolean actualizar(Empleado empleado) {
        return dao.actualizar(empleado);
    }

    /** Activa o desactiva al empleado. Devuelve true si quedó activo. */
    public boolean cambiarEstado(int id) {
        return dao.cambiarEstado(id);
    }
}
