package util;

import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;

/**
 * Muestra un mensaje cuando ocurre un error que ninguna pantalla capturó
 * (por ejemplo, si se pierde la conexión con SQL Server).
 */
public final class ManejadorErrores {

    private static boolean mostrando = false;

    private ManejadorErrores() {
    }

    public static void instalar() {
        Thread.setDefaultUncaughtExceptionHandler((hilo, error) -> {
            error.printStackTrace();
            mostrar(error);
        });
    }

    private static void mostrar(Throwable error) {
        Runnable tarea = () -> {
            if (mostrando) {
                return;
            }
            mostrando = true;
            try {
                String mensaje = (error instanceof DatosException)
                        ? error.getMessage()
                        : "Ocurrió un error inesperado:\n" + error;
                JOptionPane.showMessageDialog(null, mensaje, "Error", JOptionPane.ERROR_MESSAGE);
            } finally {
                mostrando = false;
            }
        };
        if (SwingUtilities.isEventDispatchThread()) {
            tarea.run();
        } else {
            SwingUtilities.invokeLater(tarea);
        }
    }
}
