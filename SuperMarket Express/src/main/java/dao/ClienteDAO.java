package dao;

import modelo.Cliente;
import util.DatosException;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/**
 * CRUD de la tabla Clientes. "Eliminar" desactiva al cliente (baja lógica)
 * para conservar el historial de ventas.
 */
public class ClienteDAO {

    private static final String SELECT_BASE =
            "SELECT IdCliente, Nombre, Telefono, Correo, Direccion FROM Clientes WHERE Activo = 1";

    public void crear(Cliente cliente) {
        String sql = "INSERT INTO Clientes (Nombre, Telefono, Correo, Direccion) VALUES (?, ?, ?, ?)";
        try (PreparedStatement ps = Conexion.getConexion()
                .prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, cliente.getNombre());
            ps.setString(2, Sql.texto(cliente.getTelefono()));
            ps.setString(3, Sql.texto(cliente.getCorreo()));
            ps.setString(4, Sql.texto(cliente.getDireccion()));
            ps.executeUpdate();
            cliente.setId(Sql.idGenerado(ps));
        } catch (SQLException e) {
            throw DatosException.desde("No se pudo guardar el cliente", e);
        }
    }

    public List<Cliente> listar() {
        List<Cliente> lista = new ArrayList<>();
        try (PreparedStatement ps = Conexion.getConexion()
                .prepareStatement(SELECT_BASE + " ORDER BY IdCliente");
                ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(mapear(rs));
            }
        } catch (SQLException e) {
            throw DatosException.desde("No se pudieron leer los clientes", e);
        }
        return lista;
    }

    public Cliente buscarPorId(int id) {
        try (PreparedStatement ps = Conexion.getConexion()
                .prepareStatement(SELECT_BASE + " AND IdCliente = ?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapear(rs) : null;
            }
        } catch (SQLException e) {
            throw DatosException.desde("No se pudo leer el cliente", e);
        }
    }

    public boolean actualizar(Cliente cliente) {
        String sql = "UPDATE Clientes SET Nombre = ?, Telefono = ?, Correo = ?, Direccion = ? "
                + "WHERE IdCliente = ? AND Activo = 1";
        try (PreparedStatement ps = Conexion.getConexion().prepareStatement(sql)) {
            ps.setString(1, cliente.getNombre());
            ps.setString(2, Sql.texto(cliente.getTelefono()));
            ps.setString(3, Sql.texto(cliente.getCorreo()));
            ps.setString(4, Sql.texto(cliente.getDireccion()));
            ps.setInt(5, cliente.getId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw DatosException.desde("No se pudo actualizar el cliente", e);
        }
    }

    public boolean eliminar(int id) {
        String sql = "UPDATE Clientes SET Activo = 0 WHERE IdCliente = ? AND Activo = 1";
        try (PreparedStatement ps = Conexion.getConexion().prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw DatosException.desde("No se pudo eliminar el cliente", e);
        }
    }

    private Cliente mapear(ResultSet rs) throws SQLException {
        return new Cliente(rs.getInt("IdCliente"), rs.getString("Nombre"),
                rs.getString("Telefono"), rs.getString("Correo"), rs.getString("Direccion"));
    }
}
