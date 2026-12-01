package dao;

import modelo.Proveedor;
import util.DatosException;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/**
 * CRUD de la tabla Proveedores. "Eliminar" desactiva al proveedor (baja lógica).
 */
public class ProveedorDAO {

    private static final String SELECT_BASE =
            "SELECT IdProveedor, Nombre, Telefono, Correo, Direccion FROM Proveedores WHERE Activo = 1";

    public void crear(Proveedor proveedor) {
        String sql = "INSERT INTO Proveedores (Nombre, Telefono, Correo, Direccion) VALUES (?, ?, ?, ?)";
        try (PreparedStatement ps = Conexion.getConexion()
                .prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, proveedor.getNombre());
            ps.setString(2, Sql.texto(proveedor.getTelefono()));
            ps.setString(3, Sql.texto(proveedor.getCorreo()));
            ps.setString(4, Sql.texto(proveedor.getDireccion()));
            ps.executeUpdate();
            proveedor.setId(Sql.idGenerado(ps));
        } catch (SQLException e) {
            throw DatosException.desde("No se pudo guardar el proveedor", e);
        }
    }

    public List<Proveedor> listar() {
        return consultar(SELECT_BASE + " ORDER BY IdProveedor", null);
    }

    /** Proveedores cuyo nombre contiene el texto (sin distinguir mayúsculas). */
    public List<Proveedor> buscarPorNombre(String texto) {
        String filtro = "%" + (texto == null ? "" : texto.trim().toLowerCase()) + "%";
        return consultar(SELECT_BASE + " AND LOWER(Nombre) LIKE ? ORDER BY IdProveedor", filtro);
    }

    public Proveedor buscarPorId(int id) {
        try (PreparedStatement ps = Conexion.getConexion()
                .prepareStatement(SELECT_BASE + " AND IdProveedor = ?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapear(rs) : null;
            }
        } catch (SQLException e) {
            throw DatosException.desde("No se pudo leer el proveedor", e);
        }
    }

    public boolean actualizar(Proveedor proveedor) {
        String sql = "UPDATE Proveedores SET Nombre = ?, Telefono = ?, Correo = ?, Direccion = ? "
                + "WHERE IdProveedor = ? AND Activo = 1";
        try (PreparedStatement ps = Conexion.getConexion().prepareStatement(sql)) {
            ps.setString(1, proveedor.getNombre());
            ps.setString(2, Sql.texto(proveedor.getTelefono()));
            ps.setString(3, Sql.texto(proveedor.getCorreo()));
            ps.setString(4, Sql.texto(proveedor.getDireccion()));
            ps.setInt(5, proveedor.getId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw DatosException.desde("No se pudo actualizar el proveedor", e);
        }
    }

    public boolean eliminar(int id) {
        String sql = "UPDATE Proveedores SET Activo = 0 WHERE IdProveedor = ? AND Activo = 1";
        try (PreparedStatement ps = Conexion.getConexion().prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw DatosException.desde("No se pudo eliminar el proveedor", e);
        }
    }

    private List<Proveedor> consultar(String sql, String parametro) {
        List<Proveedor> lista = new ArrayList<>();
        try (PreparedStatement ps = Conexion.getConexion().prepareStatement(sql)) {
            if (parametro != null) {
                ps.setString(1, parametro);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(mapear(rs));
                }
            }
        } catch (SQLException e) {
            throw DatosException.desde("No se pudieron leer los proveedores", e);
        }
        return lista;
    }

    private Proveedor mapear(ResultSet rs) throws SQLException {
        return new Proveedor(rs.getInt("IdProveedor"), rs.getString("Nombre"),
                rs.getString("Telefono"), rs.getString("Correo"), rs.getString("Direccion"));
    }
}
