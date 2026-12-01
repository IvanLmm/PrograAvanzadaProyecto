package dao;

import modelo.Empleado;
import util.DatosException;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/**
 * CRUD de la tabla Empleados. El campo Activo guarda el estado activar/desactivar.
 */
public class EmpleadoDAO {

    private static final String SELECT_BASE =
            "SELECT IdEmpleado, Identidad, Nombre, Telefono, Cargo, Salario, Activo FROM Empleados";

    public void crear(Empleado empleado) {
        String sql = "INSERT INTO Empleados (Identidad, Nombre, Telefono, Cargo, Salario) "
                + "VALUES (?, ?, ?, ?, ?)";
        try (PreparedStatement ps = Conexion.getConexion()
                .prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, empleado.getIdentidad());
            ps.setString(2, empleado.getNombre());
            ps.setString(3, Sql.texto(empleado.getTelefono()));
            ps.setString(4, empleado.getCargo());
            ps.setBigDecimal(5, Sql.dinero(empleado.getSalario()));
            ps.executeUpdate();
            empleado.setId(Sql.idGenerado(ps));
        } catch (SQLException e) {
            throw DatosException.desde("No se pudo guardar el empleado", e);
        }
    }

    /** Todos los empleados, activos e inactivos. */
    public List<Empleado> listar() {
        return consultar(SELECT_BASE + " ORDER BY IdEmpleado");
    }

    public List<Empleado> listarActivos() {
        return consultar(SELECT_BASE + " WHERE Activo = 1 ORDER BY IdEmpleado");
    }

    public Empleado buscarPorId(int id) {
        try (PreparedStatement ps = Conexion.getConexion()
                .prepareStatement(SELECT_BASE + " WHERE IdEmpleado = ?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapear(rs) : null;
            }
        } catch (SQLException e) {
            throw DatosException.desde("No se pudo leer el empleado", e);
        }
    }

    public boolean actualizar(Empleado empleado) {
        String sql = "UPDATE Empleados SET Identidad = ?, Nombre = ?, Telefono = ?, "
                + "Cargo = ?, Salario = ? WHERE IdEmpleado = ?";
        try (PreparedStatement ps = Conexion.getConexion().prepareStatement(sql)) {
            ps.setString(1, empleado.getIdentidad());
            ps.setString(2, empleado.getNombre());
            ps.setString(3, Sql.texto(empleado.getTelefono()));
            ps.setString(4, empleado.getCargo());
            ps.setBigDecimal(5, Sql.dinero(empleado.getSalario()));
            ps.setInt(6, empleado.getId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw DatosException.desde("No se pudo actualizar el empleado", e);
        }
    }

    /** Baja lógica: deja al empleado inactivo. */
    public boolean desactivar(int id) {
        String sql = "UPDATE Empleados SET Activo = 0 WHERE IdEmpleado = ?";
        try (PreparedStatement ps = Conexion.getConexion().prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw DatosException.desde("No se pudo desactivar al empleado", e);
        }
    }

    /** Alterna activo/inactivo y devuelve el estado en que quedó (true = activo). */
    public boolean cambiarEstado(int id) {
        String sql = "UPDATE Empleados SET Activo = CASE WHEN Activo = 1 THEN 0 ELSE 1 END "
                + "WHERE IdEmpleado = ?";
        try (PreparedStatement ps = Conexion.getConexion().prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw DatosException.desde("No se pudo cambiar el estado del empleado", e);
        }
        Empleado actual = buscarPorId(id);
        return actual != null && actual.isActivo();
    }

    private List<Empleado> consultar(String sql) {
        List<Empleado> lista = new ArrayList<>();
        try (PreparedStatement ps = Conexion.getConexion().prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(mapear(rs));
            }
        } catch (SQLException e) {
            throw DatosException.desde("No se pudieron leer los empleados", e);
        }
        return lista;
    }

    private Empleado mapear(ResultSet rs) throws SQLException {
        Empleado e = new Empleado(rs.getInt("IdEmpleado"), rs.getString("Identidad"),
                rs.getString("Nombre"), rs.getString("Telefono"),
                rs.getString("Cargo"), rs.getDouble("Salario"));
        e.setActivo(rs.getBoolean("Activo"));
        return e;
    }
}
