package dao;

import modelo.DetalleVenta;
import modelo.Venta;
import util.DatosException;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Tabla Ventas y DetalleVenta. Una venta se registra completa en UNA transacción:
 * cabecera + líneas + descuento de existencias. Si algo falla, no se guarda nada.
 */
public class VentaDAO {

    private static final String SELECT_BASE =
            "SELECT v.IdVenta, v.Fecha, cl.Nombre AS Cliente, e.Nombre AS Empleado, v.Total "
            + "FROM Ventas v "
            + "INNER JOIN Clientes cl ON cl.IdCliente = v.IdCliente "
            + "INNER JOIN Empleados e ON e.IdEmpleado = v.IdEmpleado";

    /** Registra la venta y devuelve la venta guardada (con su Id y total). */
    public Venta registrar(int idCliente, int idEmpleado, List<DetalleVenta> lineas) {
        if (lineas == null || lineas.isEmpty()) {
            throw new DatosException("La venta no tiene productos.");
        }
        // Se suman las cantidades si un producto viene repetido
        Map<Integer, Integer> cantidades = new LinkedHashMap<>();
        for (DetalleVenta d : lineas) {
            if (d.getCantidad() <= 0) {
                throw new DatosException("Las cantidades deben ser mayores que cero.");
            }
            cantidades.merge(d.getIdProducto(), d.getCantidad(), Integer::sum);
        }

        Connection con = Conexion.getConexion();
        boolean autoCommitOriginal = true;
        try {
            autoCommitOriginal = con.getAutoCommit();
            con.setAutoCommit(false);

            exigir(con, "SELECT 1 FROM Clientes WHERE IdCliente = ? AND Activo = 1",
                    idCliente, "El cliente no existe o está inactivo.");
            exigir(con, "SELECT 1 FROM Empleados WHERE IdEmpleado = ? AND Activo = 1",
                    idEmpleado, "El empleado no existe o está inactivo.");

            // Precio actual de cada producto y total de la venta
            Map<Integer, BigDecimal> precios = new LinkedHashMap<>();
            BigDecimal total = BigDecimal.ZERO;
            try (PreparedStatement ps = con.prepareStatement(
                    "SELECT Precio FROM Productos WHERE IdProducto = ? AND Activo = 1")) {
                for (Map.Entry<Integer, Integer> linea : cantidades.entrySet()) {
                    ps.setInt(1, linea.getKey());
                    try (ResultSet rs = ps.executeQuery()) {
                        if (!rs.next()) {
                            throw new DatosException(
                                    "Un producto de la venta ya no existe o está inactivo.");
                        }
                        BigDecimal precio = rs.getBigDecimal(1);
                        precios.put(linea.getKey(), precio);
                        total = total.add(precio.multiply(BigDecimal.valueOf(linea.getValue())));
                    }
                }
            }

            // Cabecera
            int idVenta;
            try (PreparedStatement ps = con.prepareStatement(
                    "INSERT INTO Ventas (Fecha, IdCliente, IdEmpleado, Total) VALUES (?, ?, ?, ?)",
                    Statement.RETURN_GENERATED_KEYS)) {
                ps.setDate(1, java.sql.Date.valueOf(LocalDate.now()));
                ps.setInt(2, idCliente);
                ps.setInt(3, idEmpleado);
                ps.setBigDecimal(4, total.setScale(2, java.math.RoundingMode.HALF_UP));
                ps.executeUpdate();
                idVenta = Sql.idGenerado(ps);
            }

            // Líneas + descuento de existencias (el UPDATE solo funciona si alcanza el stock)
            try (PreparedStatement detalle = con.prepareStatement(
                    "INSERT INTO DetalleVenta (IdVenta, IdProducto, Cantidad, PrecioUnitario) "
                    + "VALUES (?, ?, ?, ?)");
                    PreparedStatement stock = con.prepareStatement(
                    "UPDATE Productos SET Existencia = Existencia - ? "
                    + "WHERE IdProducto = ? AND Activo = 1 AND Existencia >= ?")) {
                for (Map.Entry<Integer, Integer> linea : cantidades.entrySet()) {
                    int idProducto = linea.getKey();
                    int cantidad = linea.getValue();

                    stock.setInt(1, cantidad);
                    stock.setInt(2, idProducto);
                    stock.setInt(3, cantidad);
                    if (stock.executeUpdate() == 0) {
                        throw new DatosException("Existencia insuficiente de \""
                                + nombreProducto(con, idProducto) + "\" para completar la venta.");
                    }

                    detalle.setInt(1, idVenta);
                    detalle.setInt(2, idProducto);
                    detalle.setInt(3, cantidad);
                    detalle.setBigDecimal(4, precios.get(idProducto));
                    detalle.executeUpdate();
                }
            }

            con.commit();
            return buscarPorId(idVenta);

        } catch (DatosException e) {
            deshacer(con);
            throw e;
        } catch (SQLException e) {
            deshacer(con);
            throw DatosException.desde("No se pudo registrar la venta", e);
        } finally {
            restaurar(con, autoCommitOriginal);
        }
    }

    public List<Venta> listar() {
        List<Venta> lista = new ArrayList<>();
        try (PreparedStatement ps = Conexion.getConexion()
                .prepareStatement(SELECT_BASE + " ORDER BY v.IdVenta");
                ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(mapear(rs));
            }
        } catch (SQLException e) {
            throw DatosException.desde("No se pudieron leer las ventas", e);
        }
        return lista;
    }

    public Venta buscarPorId(int id) {
        try (PreparedStatement ps = Conexion.getConexion()
                .prepareStatement(SELECT_BASE + " WHERE v.IdVenta = ?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapear(rs) : null;
            }
        } catch (SQLException e) {
            throw DatosException.desde("No se pudo leer la venta", e);
        }
    }

    public double totalVendido() {
        try (PreparedStatement ps = Conexion.getConexion()
                .prepareStatement("SELECT COALESCE(SUM(Total), 0) FROM Ventas");
                ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getDouble(1) : 0;
        } catch (SQLException e) {
            throw DatosException.desde("No se pudo calcular el total de ventas", e);
        }
    }

    // ------------------------------------------------------------------ auxiliares

    private Venta mapear(ResultSet rs) throws SQLException {
        return new Venta(rs.getInt("IdVenta"), rs.getDate("Fecha").toString(),
                rs.getString("Cliente"), rs.getString("Empleado"), rs.getDouble("Total"));
    }

    private void exigir(Connection con, String sql, int id, String mensaje) throws SQLException {
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    throw new DatosException(mensaje);
                }
            }
        }
    }

    private String nombreProducto(Connection con, int idProducto) throws SQLException {
        try (PreparedStatement ps = con.prepareStatement(
                "SELECT Nombre FROM Productos WHERE IdProducto = ?")) {
            ps.setInt(1, idProducto);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getString(1) : "producto " + idProducto;
            }
        }
    }

    private void deshacer(Connection con) {
        try {
            con.rollback();
        } catch (SQLException ignorada) {
            // si falla el rollback la conexión ya está rota; se reabrirá en la próxima consulta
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
