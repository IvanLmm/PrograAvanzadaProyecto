package dao;

import modelo.Compra;
import modelo.DetalleCompra;
import util.DatosException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Tabla Compras y DetalleCompra. Una compra se registra completa en UNA transacción:
 * cabecera + líneas + aumento de existencias. Si algo falla, no se guarda nada.
 */
public class CompraDAO {

    private static final String SELECT_BASE =
            "SELECT co.IdCompra, co.Fecha, pr.Nombre AS Proveedor, co.Total "
            + "FROM Compras co INNER JOIN Proveedores pr ON pr.IdProveedor = co.IdProveedor";

    /** Registra la compra y devuelve la compra guardada (con su Id y total). */
    public Compra registrar(int idProveedor, List<DetalleCompra> lineas) {
        if (lineas == null || lineas.isEmpty()) {
            throw new DatosException("La compra no tiene productos.");
        }
        BigDecimal total = BigDecimal.ZERO;
        for (DetalleCompra d : lineas) {
            if (d.getCantidad() <= 0) {
                throw new DatosException("Las cantidades deben ser mayores que cero.");
            }
            if (d.getCosto() <= 0) {
                throw new DatosException("Los costos deben ser mayores que cero.");
            }
            total = total.add(Sql.dinero(d.getCosto()).multiply(BigDecimal.valueOf(d.getCantidad())));
        }

        Connection con = Conexion.getConexion();
        boolean autoCommitOriginal = true;
        try {
            autoCommitOriginal = con.getAutoCommit();
            con.setAutoCommit(false);

            try (PreparedStatement ps = con.prepareStatement(
                    "SELECT 1 FROM Proveedores WHERE IdProveedor = ? AND Activo = 1")) {
                ps.setInt(1, idProveedor);
                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next()) {
                        throw new DatosException("El proveedor no existe o está inactivo.");
                    }
                }
            }

            int idCompra;
            try (PreparedStatement ps = con.prepareStatement(
                    "INSERT INTO Compras (Fecha, IdProveedor, Total) VALUES (?, ?, ?)",
                    Statement.RETURN_GENERATED_KEYS)) {
                ps.setDate(1, java.sql.Date.valueOf(LocalDate.now()));
                ps.setInt(2, idProveedor);
                ps.setBigDecimal(3, total.setScale(2, RoundingMode.HALF_UP));
                ps.executeUpdate();
                idCompra = Sql.idGenerado(ps);
            }

            try (PreparedStatement detalle = con.prepareStatement(
                    "INSERT INTO DetalleCompra (IdCompra, IdProducto, Cantidad, CostoUnitario) "
                    + "VALUES (?, ?, ?, ?)");
                    PreparedStatement stock = con.prepareStatement(
                    "UPDATE Productos SET Existencia = Existencia + ? "
                    + "WHERE IdProducto = ? AND Activo = 1")) {
                for (DetalleCompra d : lineas) {
                    stock.setInt(1, d.getCantidad());
                    stock.setInt(2, d.getIdProducto());
                    if (stock.executeUpdate() == 0) {
                        throw new DatosException(
                                "Un producto de la compra ya no existe o está inactivo.");
                    }
                    detalle.setInt(1, idCompra);
                    detalle.setInt(2, d.getIdProducto());
                    detalle.setInt(3, d.getCantidad());
                    detalle.setBigDecimal(4, Sql.dinero(d.getCosto()));
                    detalle.executeUpdate();
                }
            }

            con.commit();
            return buscarPorId(idCompra);

        } catch (DatosException e) {
            deshacer(con);
            throw e;
        } catch (SQLException e) {
            deshacer(con);
            throw DatosException.desde("No se pudo registrar la compra", e);
        } finally {
            restaurar(con, autoCommitOriginal);
        }
    }

    public List<Compra> listar() {
        List<Compra> lista = new ArrayList<>();
        try (PreparedStatement ps = Conexion.getConexion()
                .prepareStatement(SELECT_BASE + " ORDER BY co.IdCompra");
                ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(mapear(rs));
            }
        } catch (SQLException e) {
            throw DatosException.desde("No se pudieron leer las compras", e);
        }
        return lista;
    }

    public Compra buscarPorId(int id) {
        try (PreparedStatement ps = Conexion.getConexion()
                .prepareStatement(SELECT_BASE + " WHERE co.IdCompra = ?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapear(rs) : null;
            }
        } catch (SQLException e) {
            throw DatosException.desde("No se pudo leer la compra", e);
        }
    }

    public double totalComprado() {
        try (PreparedStatement ps = Conexion.getConexion()
                .prepareStatement("SELECT COALESCE(SUM(Total), 0) FROM Compras");
                ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getDouble(1) : 0;
        } catch (SQLException e) {
            throw DatosException.desde("No se pudo calcular el total de compras", e);
        }
    }

    private Compra mapear(ResultSet rs) throws SQLException {
        return new Compra(rs.getInt("IdCompra"), rs.getDate("Fecha").toString(),
                rs.getString("Proveedor"), rs.getDouble("Total"));
    }

    private void deshacer(Connection con) {
        try {
            con.rollback();
        } catch (SQLException ignorada) {
            // la conexión se reabrirá en la próxima consulta
        }
    }

    private void restaurar(Connection con, boolean autoCommit) {
        try {
            con.setAutoCommit(autoCommit);
        } catch (SQLException ignorada) {
            // igual que arriba
        }
    }
}
