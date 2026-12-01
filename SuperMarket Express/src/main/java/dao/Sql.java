package dao;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * Ayudantes comunes para los DAO.
 */
final class Sql {

    private Sql() {
    }

    /** Convierte un double a dinero con 2 decimales. */
    static BigDecimal dinero(double valor) {
        return BigDecimal.valueOf(valor).setScale(2, RoundingMode.HALF_UP);
    }

    /** Lee el Id que la base de datos generó en el último INSERT. */
    static int idGenerado(PreparedStatement ps) throws SQLException {
        try (ResultSet rs = ps.getGeneratedKeys()) {
            if (rs.next()) {
                return rs.getInt(1);
            }
        }
        throw new SQLException("La base de datos no devolvió el Id generado.");
    }

    /** Los textos opcionales se guardan como cadena vacía, nunca como NULL. */
    static String texto(String valor) {
        return valor == null ? "" : valor;
    }
}
