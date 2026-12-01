package util;

import modelo.Producto;
import java.awt.Component;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Locale;
import java.util.function.ToIntFunction;
import javax.swing.DefaultListCellRenderer;
import javax.swing.JComboBox;
import javax.swing.JList;

/**
 * Utilidades de formato y conversión usadas por las pantallas y controladores.
 */
public class Formato {

    /** Da formato de dinero: 1,234.50 */
    public static String dinero(double valor) {
        return String.format(Locale.US, "%,.2f", valor);
    }

    /** Número decimal positivo con punto decimal (ej. 25 o 25.50). */
    public static boolean decimalValido(String texto) {
        return texto != null
                && texto.trim().matches("[0-9]+(\\.[0-9]+)?")
                && Validador.validarNumero(texto.trim());
    }

    public static double aDecimal(String texto) {
        return Double.parseDouble(texto.trim());
    }

    /** Fecha en formato AAAA-MM-DD. */
    public static boolean fechaValida(String texto) {
        try {
            LocalDate.parse(texto.trim());
            return true;
        } catch (DateTimeParseException | NullPointerException e) {
            return false;
        }
    }

    public static LocalDate aFecha(String texto) {
        return LocalDate.parse(texto.trim());
    }

    /** Convierte la fecha o devuelve 1970-01-01 si el texto no es válido. */
    public static LocalDate aFechaSegura(String texto) {
        try {
            return LocalDate.parse(texto.trim());
        } catch (DateTimeParseException | NullPointerException e) {
            return LocalDate.of(1970, 1, 1);
        }
    }

    /** Muestra "codigo - nombre" en los combos de productos. */
    public static DefaultListCellRenderer rendererProducto() {
        return new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value,
                    int index, boolean isSelected, boolean cellHasFocus) {
                super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                if (value instanceof Producto) {
                    Producto p = (Producto) value;
                    setText(p.getCodigo() + " - " + p.getNombre());
                }
                return this;
            }
        };
    }

    /** Recarga un combo conservando, si es posible, el elemento que estaba seleccionado. */
    public static <T> void recargarCombo(JComboBox<T> combo, List<T> items, ToIntFunction<T> idDe) {
        int indice = combo.getSelectedIndex();
        int idSeleccionado = indice >= 0 ? idDe.applyAsInt(combo.getItemAt(indice)) : -1;

        combo.removeAllItems();
        T aSeleccionar = null;
        for (T item : items) {
            combo.addItem(item);
            if (idDe.applyAsInt(item) == idSeleccionado) {
                aSeleccionar = item;
            }
        }
        if (aSeleccionar != null) {
            combo.setSelectedItem(aSeleccionar);
        } else if (combo.getItemCount() > 0) {
            combo.setSelectedIndex(0);
        }
    }

    /** Selecciona en el combo el elemento con ese id (si existe). */
    public static <T> void seleccionarPorId(JComboBox<T> combo, int id, ToIntFunction<T> idDe) {
        for (int i = 0; i < combo.getItemCount(); i++) {
            if (idDe.applyAsInt(combo.getItemAt(i)) == id) {
                combo.setSelectedIndex(i);
                return;
            }
        }
    }
}
