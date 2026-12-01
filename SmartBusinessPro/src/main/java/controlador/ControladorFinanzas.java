package controlador;

import modelo.Compra;
import modelo.Venta;
import servicios.ComprasServicio;
import servicios.FinanzasServicio;
import servicios.VentasServicio;
import util.Formato;
import vista.PanelFinanzas;
import java.awt.Color;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import javax.swing.JOptionPane;
import javax.swing.UIManager;

/**
 * Controlador de la pantalla de finanzas.
 * Los totales salen de FinanzasServicio; la tabla muestra las ventas (ingresos)
 * y las compras (gastos) registradas.
 */
public class ControladorFinanzas implements ActionListener {

    /** Un movimiento de la tabla (una venta o una compra). */
    private static class Movimiento {
        final LocalDate fecha;
        final String fechaTexto;
        final boolean ingreso;
        final String descripcion;
        final double monto;

        Movimiento(String fechaTexto, boolean ingreso, String descripcion, double monto) {
            this.fechaTexto = fechaTexto;
            this.fecha = Formato.aFechaSegura(fechaTexto);
            this.ingreso = ingreso;
            this.descripcion = descripcion;
            this.monto = monto;
        }
    }

    private final PanelFinanzas vista;
    private final FinanzasServicio finanzas;
    private final VentasServicio ventas;
    private final ComprasServicio compras;
    private final Color colorNormal;

    public ControladorFinanzas(PanelFinanzas vista, FinanzasServicio finanzas,
            VentasServicio ventas, ComprasServicio compras) {
        this.vista = vista;
        this.finanzas = finanzas;
        this.ventas = ventas;
        this.compras = compras;
        Color c = UIManager.getColor("Label.foreground");
        this.colorNormal = c != null ? c : Color.BLACK;
        inicializarEventos();
        refrescar();
    }

    private void inicializarEventos() {
        this.vista.btnFiltrar.addActionListener(this);
        this.vista.btnLimpiar.addActionListener(this);
        this.vista.btnActualizar.addActionListener(this);
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        Object origen = e.getSource();
        if (origen == vista.btnFiltrar) {
            aplicarFiltro(true);
        } else if (origen == vista.btnLimpiar) {
            vista.txtDesde.setText("");
            vista.txtHasta.setText("");
            vista.cmbTipo.setSelectedIndex(0);
            aplicarFiltro(true);
        } else if (origen == vista.btnActualizar) {
            refrescar();
        }
    }

    private void actualizarResumen() {
        double ganancia = finanzas.calcularGanancia();
        vista.lblIngresos.setText(Formato.dinero(finanzas.obtenerIngresos()));
        vista.lblGastos.setText(Formato.dinero(finanzas.obtenerGastos()));
        vista.lblGanancia.setText(Formato.dinero(ganancia));
        vista.lblGanancia.setForeground(ganancia < 0 ? Color.RED : colorNormal);
    }

    /** Llena la tabla según los filtros. Si mostrarErrores es false, fechas inválidas se ignoran. */
    private void aplicarFiltro(boolean mostrarErrores) {
        String textoDesde = vista.txtDesde.getText().trim();
        String textoHasta = vista.txtHasta.getText().trim();
        LocalDate desde = null;
        LocalDate hasta = null;

        if (!textoDesde.isEmpty()) {
            if (Formato.fechaValida(textoDesde)) {
                desde = Formato.aFecha(textoDesde);
            } else if (mostrarErrores) {
                fechaInvalida();
                return;
            }
        }
        if (!textoHasta.isEmpty()) {
            if (Formato.fechaValida(textoHasta)) {
                hasta = Formato.aFecha(textoHasta);
            } else if (mostrarErrores) {
                fechaInvalida();
                return;
            }
        }
        if (desde != null && hasta != null && desde.isAfter(hasta)) {
            if (mostrarErrores) {
                JOptionPane.showMessageDialog(vista,
                        "La fecha \"Desde\" no puede ser posterior a \"Hasta\".",
                        "Fechas incorrectas", JOptionPane.WARNING_MESSAGE);
                return;
            }
            desde = null;
            hasta = null;
        }

        String tipo = (String) vista.cmbTipo.getSelectedItem();
        List<Movimiento> movimientos = new ArrayList<>();
        for (Venta v : ventas.listar()) {
            movimientos.add(new Movimiento(v.getFecha(), true,
                    "Venta #" + v.getId() + " - " + v.getCliente(), v.getTotal()));
        }
        for (Compra c : compras.listar()) {
            movimientos.add(new Movimiento(c.getFecha(), false,
                    "Compra #" + c.getId() + " - " + c.getProveedor(), c.getTotal()));
        }
        movimientos.sort(Comparator.comparing((Movimiento m) -> m.fecha).reversed());

        vista.modelo.setRowCount(0);
        int cantidad = 0;
        double sumaIngresos = 0;
        double sumaGastos = 0;
        for (Movimiento m : movimientos) {
            if ("Ingreso".equals(tipo) && !m.ingreso) {
                continue;
            }
            if ("Gasto".equals(tipo) && m.ingreso) {
                continue;
            }
            if (desde != null && m.fecha.isBefore(desde)) {
                continue;
            }
            if (hasta != null && m.fecha.isAfter(hasta)) {
                continue;
            }
            vista.modelo.addRow(new Object[]{
                m.fechaTexto, m.ingreso ? "Ingreso" : "Gasto", m.descripcion,
                Formato.dinero(m.monto)
            });
            cantidad++;
            if (m.ingreso) {
                sumaIngresos += m.monto;
            } else {
                sumaGastos += m.monto;
            }
        }
        vista.lblTotalMostrado.setText("Movimientos mostrados: " + cantidad
                + "   |   Ingresos: " + Formato.dinero(sumaIngresos)
                + "   |   Gastos: " + Formato.dinero(sumaGastos));
    }

    private void fechaInvalida() {
        JOptionPane.showMessageDialog(vista,
                "Fecha inválida. Use el formato AAAA-MM-DD (por ejemplo 2026-11-26).",
                "Fecha incorrecta", JOptionPane.WARNING_MESSAGE);
    }

    /** Se llama cada vez que se muestra la pantalla. */
    public void refrescar() {
        actualizarResumen();
        aplicarFiltro(false);
    }
}
