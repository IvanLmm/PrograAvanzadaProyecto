package vista;

import javax.swing.*;
import java.awt.*;

/**
 * Pequeños ayudantes de diseño compartidos por las pantallas.
 */
final class Estilo {

    private Estilo() {
    }

    /** Título grande con una línea de descripción debajo. */
    static JPanel encabezado(String titulo, String descripcion) {
        JLabel lblTitulo = new JLabel(titulo);
        lblTitulo.setFont(new Font("SansSerif", Font.BOLD, 22));
        JLabel lblDescripcion = new JLabel(descripcion);
        lblDescripcion.setForeground(Color.GRAY);

        JPanel p = new JPanel(new GridLayout(2, 1, 0, 2));
        p.add(lblTitulo);
        p.add(lblDescripcion);
        return p;
    }
}
