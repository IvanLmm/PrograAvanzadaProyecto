package util;

import java.sql.SQLException;

/**
 * Error al trabajar con la base de datos. El mensaje está pensado para mostrarse al usuario.
 */
public class DatosException extends RuntimeException {

    public DatosException(String mensaje) {
        super(mensaje);
    }

    public DatosException(String mensaje, Throwable causa) {
        super(mensaje, causa);
    }

    /** Crea el error a partir de un SQLException, con un texto comprensible. */
    public static DatosException desde(String accion, SQLException e) {
        return new DatosException(accion + ": " + traducir(e), e);
    }

    private static String traducir(SQLException e) {
        int codigo = e.getErrorCode();
        String texto = e.getMessage() == null ? "" : e.getMessage();
        if (codigo == 2627 || codigo == 2601 || texto.contains("UNIQUE constraint")) {
            return "ya existe un registro con ese dato (valor duplicado).";
        }
        if (codigo == 547 || texto.contains("FOREIGN KEY constraint")
                || texto.contains("CHECK constraint")) {
            return "los datos no cumplen las reglas de la base de datos "
                    + "o están relacionados con otros registros.";
        }
        return texto;
    }
}
