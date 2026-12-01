package dao;

import modelo.Producto;
import util.DatosException;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/**
 * CRUD de la tabla Productos. "Eliminar" desactiva el producto (baja lógica)
 * para no perder el historial de ventas y compras.
 */
public class ProductoDAO {

    private static final String SELECT_BASE =
            "SELECT p.IdProducto, p.Codigo, p.Nombre, c.Nombre AS Categoria, p.Precio, p.Existencia "
            + "FROM Productos p INNER JOIN Categorias c ON c.IdCategoria = p.IdCategoria "
            + "WHERE p.Activo = 1";

    public void crear(Producto producto) {
        String sql = "INSERT INTO Productos (Codigo, Nombre, IdCategoria, Precio, Existencia) "
                + "VALUES (?, ?, (SELECT IdCategoria FROM Categorias WHERE Nombre = ?), ?, ?)";
        try (PreparedStatement ps = Conexion.getConexion()
                .prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, producto.getCodigo());
            ps.setString(2, producto.getNombre());
            ps.setString(3, producto.getCategoria());
            ps.setBigDecimal(4, Sql.dinero(producto.getPrecio()));
            ps.setInt(5, producto.getExistencia());
            ps.executeUpdate();
            producto.setId(Sql.idGenerado(ps));
        } catch (SQLException e) {
            throw DatosException.desde("No se pudo guardar el producto", e);
        }
    }

    public List<Producto> listar() {
        List<Producto> lista = new ArrayList<>();
        try (PreparedStatement ps = Conexion.getConexion()
                .prepareStatement(SELECT_BASE + " ORDER BY p.IdProducto");
                ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(mapear(rs));
            }
        } catch (SQLException e) {
            throw DatosException.desde("No se pudieron leer los productos", e);
        }
        return lista;
    }

    public Producto buscarPorId(int id) {
        try (PreparedStatement ps = Conexion.getConexion()
                .prepareStatement(SELECT_BASE + " AND p.IdProducto = ?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapear(rs) : null;
            }
        } catch (SQLException e) {
            throw DatosException.desde("No se pudo leer el producto", e);
        }
    }

    public boolean actualizar(Producto producto) {
        String sql = "UPDATE Productos SET Codigo = ?, Nombre = ?, "
                + "IdCategoria = (SELECT IdCategoria FROM Categorias WHERE Nombre = ?), "
                + "Precio = ?, Existencia = ? WHERE IdProducto = ? AND Activo = 1";
        try (PreparedStatement ps = Conexion.getConexion().prepareStatement(sql)) {
            ps.setString(1, producto.getCodigo());
            ps.setString(2, producto.getNombre());
            ps.setString(3, producto.getCategoria());
            ps.setBigDecimal(4, Sql.dinero(producto.getPrecio()));
            ps.setInt(5, producto.getExistencia());
            ps.setInt(6, producto.getId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw DatosException.desde("No se pudo actualizar el producto", e);
        }
    }

    public boolean eliminar(int id) {
        String sql = "UPDATE Productos SET Activo = 0 WHERE IdProducto = ? AND Activo = 1";
        try (PreparedStatement ps = Conexion.getConexion().prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw DatosException.desde("No se pudo eliminar el producto", e);
        }
    }

    private Producto mapear(ResultSet rs) throws SQLException {
        return new Producto(rs.getInt("IdProducto"), rs.getString("Codigo"),
                rs.getString("Nombre"), rs.getString("Categoria"),
                rs.getDouble("Precio"), rs.getInt("Existencia"));
    }
}
