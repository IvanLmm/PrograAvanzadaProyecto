package controlador;

import modelo.Compra;
import modelo.Producto;
import modelo.Venta;
import servicios.ComprasServicio;
import servicios.FinanzasServicio;
import servicios.InventarioServicio;
import servicios.ReportesServicio;
import servicios.VentasServicio;
import util.Formato;
import util.GeneradorReportes;
import vista.PanelReportes;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.print.PrinterException;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JFileChooser;
import javax.swing.JOptionPane;
import javax.swing.filechooser.FileNameExtensionFilter;

/**
 * Controlador de la pantalla de reportes.
 */
public class ControladorReportes implements ActionListener {

    public static final int LIMITE_BAJO_STOCK = 5;

    private final PanelReportes vista;
    private final ReportesServicio reportesServicio;
    private final VentasServicio ventasServicio;
    private final ComprasServicio comprasServicio;
    private final InventarioServicio inventarioServicio;
    private final FinanzasServicio finanzasServicio;
    private final GeneradorReportes generador;

    // Último reporte generado (para exportarlo)
    private String ultimoTitulo;
    private List<String> ultimosDatos;
    private String ultimoPie = "";

    public ControladorReportes(PanelReportes vista,
            ReportesServicio reportesServicio,
            VentasServicio ventasServicio,
            ComprasServicio comprasServicio,
            InventarioServicio inventarioServicio,
            FinanzasServicio finanzasServicio,
            GeneradorReportes generador) {
        this.vista = vista;
        this.reportesServicio = reportesServicio;
        this.ventasServicio = ventasServicio;
        this.comprasServicio = comprasServicio;
        this.inventarioServicio = inventarioServicio;
        this.finanzasServicio = finanzasServicio;
        this.generador = generador;
        inicializarEventos();
    }

    private void inicializarEventos() {
        this.vista.btnGenerar.addActionListener(this);
        this.vista.btnExportar.addActionListener(this);
        this.vista.btnImprimir.addActionListener(this);
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        Object origen = e.getSource();
        if (origen == vista.btnGenerar) {
            generarReporte();
        } else if (origen == vista.btnExportar) {
            exportarReporte();
        } else if (origen == vista.btnImprimir) {
            imprimirReporte();
        }
    }

    private void generarReporte() {
        LocalDate desde = null;
        LocalDate hasta = null;
        String textoDesde = vista.txtDesde.getText().trim();
        String textoHasta = vista.txtHasta.getText().trim();

        if (!textoDesde.isEmpty()) {
            if (!Formato.fechaValida(textoDesde)) {
                fechaInvalida();
                return;
            }
            desde = Formato.aFecha(textoDesde);
        }
        if (!textoHasta.isEmpty()) {
            if (!Formato.fechaValida(textoHasta)) {
                fechaInvalida();
                return;
            }
            hasta = Formato.aFecha(textoHasta);
        }
        if (desde != null && hasta != null && desde.isAfter(hasta)) {
            JOptionPane.showMessageDialog(vista,
                    "La fecha \"Desde\" no puede ser posterior a \"Hasta\".",
                    "Fechas incorrectas", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String tipo = (String) vista.cmbReporte.getSelectedItem();
        List<String> datos = new ArrayList<>();
        String titulo = tipo;
        String pie = "";

        if (PanelReportes.TIPOS[0].equals(tipo)) {            // Ventas por período
            double total = 0;
            for (Venta v : ventasServicio.listar()) {
                if (!enRango(v.getFecha(), desde, hasta)) {
                    continue;
                }
                datos.add("#" + v.getId() + " | " + v.getFecha()
                        + " | Cliente: " + v.getCliente()
                        + " | Empleado: " + v.getEmpleado()
                        + " | Total: " + Formato.dinero(v.getTotal()));
                total += v.getTotal();
            }
            titulo = tipo + descripcionRango(desde, hasta);
            pie = "TOTAL VENDIDO: " + Formato.dinero(total);

        } else if (PanelReportes.TIPOS[1].equals(tipo)) {     // Compras por período
            double total = 0;
            for (Compra c : comprasServicio.listar()) {
                if (!enRango(c.getFecha(), desde, hasta)) {
                    continue;
                }
                datos.add("#" + c.getId() + " | " + c.getFecha()
                        + " | Proveedor: " + c.getProveedor()
                        + " | Total: " + Formato.dinero(c.getTotal()));
                total += c.getTotal();
            }
            titulo = tipo + descripcionRango(desde, hasta);
            pie = "TOTAL COMPRADO: " + Formato.dinero(total);

        } else if (PanelReportes.TIPOS[2].equals(tipo)) {     // Inventario actual
            double valor = 0;
            for (Producto p : inventarioServicio.listar()) {
                datos.add(lineaProducto(p));
                valor += p.getPrecio() * p.getExistencia();
            }
            pie = "VALOR DEL INVENTARIO (a precio de venta): " + Formato.dinero(valor);

        } else if (PanelReportes.TIPOS[3].equals(tipo)) {     // Bajo stock
            for (Producto p : inventarioServicio.listar()) {
                if (p.getExistencia() <= LIMITE_BAJO_STOCK) {
                    datos.add(lineaProducto(p));
                }
            }
            titulo = tipo + " (" + LIMITE_BAJO_STOCK + " unidades o menos)";

        } else {                                              // Estado financiero
            datos.add("Ingresos (ventas): " + Formato.dinero(finanzasServicio.obtenerIngresos()));
            datos.add("Gastos (compras): " + Formato.dinero(finanzasServicio.obtenerGastos()));
            datos.add("Ganancia: " + Formato.dinero(finanzasServicio.calcularGanancia()));
        }

        ultimoTitulo = titulo;
        ultimosDatos = datos;
        ultimoPie = pie;

        String texto = reportesServicio.generarReporte(titulo, datos);
        if (!pie.isEmpty()) {
            texto += "\n----------------------------\n" + pie + "\n";
        }
        vista.txtResultado.setText(texto);
        vista.txtResultado.setCaretPosition(0);
    }

    private void exportarReporte() {
        if (ultimosDatos == null) {
            JOptionPane.showMessageDialog(vista, "Primero genere un reporte.");
            return;
        }
        JFileChooser selector = new JFileChooser();
        selector.setDialogTitle("Guardar reporte");
        selector.setFileFilter(new FileNameExtensionFilter("Archivo de texto (*.txt)", "txt"));
        selector.setSelectedFile(new File("reporte.txt"));
        if (selector.showSaveDialog(vista) != JFileChooser.APPROVE_OPTION) {
            return;
        }
        File archivo = selector.getSelectedFile();
        if (!archivo.getName().toLowerCase().endsWith(".txt")) {
            archivo = new File(archivo.getPath() + ".txt");
        }
        if (archivo.exists()) {
            int opcion = JOptionPane.showConfirmDialog(vista,
                    "El archivo ya existe. ¿Desea reemplazarlo?",
                    "Confirmar", JOptionPane.YES_NO_OPTION);
            if (opcion != JOptionPane.YES_OPTION) {
                return;
            }
        }

        generador.guardarReporte(ultimoTitulo, ultimosDatos, archivo.getPath());

        if (!archivo.exists()) {
            JOptionPane.showMessageDialog(vista, "No se pudo guardar el reporte.",
                    "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        if (!ultimoPie.isEmpty()) {
            try (FileWriter escritor = new FileWriter(archivo, true)) {
                escritor.write("\n" + ultimoPie + "\n");
            } catch (IOException ex) {
                JOptionPane.showMessageDialog(vista,
                        "El reporte se guardó, pero no se pudo agregar el total: " + ex.getMessage(),
                        "Aviso", JOptionPane.WARNING_MESSAGE);
                return;
            }
        }
        JOptionPane.showMessageDialog(vista, "Reporte guardado en:\n" + archivo.getPath());
    }

    private void imprimirReporte() {
        if (ultimosDatos == null) {
            JOptionPane.showMessageDialog(vista, "Primero genere un reporte.");
            return;
        }
        try {
            vista.txtResultado.print();
        } catch (PrinterException ex) {
            JOptionPane.showMessageDialog(vista, "No se pudo imprimir: " + ex.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    // ------------------------------------------------------------------ auxiliares

    private String lineaProducto(Producto p) {
        return p.getCodigo() + " | " + p.getNombre() + " | " + p.getCategoria()
                + " | Precio: " + Formato.dinero(p.getPrecio())
                + " | Existencia: " + p.getExistencia();
    }

    private boolean enRango(String fechaTexto, LocalDate desde, LocalDate hasta) {
        LocalDate f = Formato.aFechaSegura(fechaTexto);
        if (desde != null && f.isBefore(desde)) {
            return false;
        }
        return hasta == null || !f.isAfter(hasta);
    }

    private String descripcionRango(LocalDate desde, LocalDate hasta) {
        if (desde == null && hasta == null) {
            return "";
        }
        return " (" + (desde != null ? "desde " + desde : "")
                + (desde != null && hasta != null ? " " : "")
                + (hasta != null ? "hasta " + hasta : "") + ")";
    }

    private void fechaInvalida() {
        JOptionPane.showMessageDialog(vista,
                "Fecha inválida. Use el formato AAAA-MM-DD (por ejemplo 2026-11-26).",
                "Fecha incorrecta", JOptionPane.WARNING_MESSAGE);
    }
}
