package vista;

import modelo.Producto;
import modelo.Proveedor;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

/**
 * Pantalla de compras (Compra / Proveedor / Producto).
 */
public class PanelCompras extends JPanel {

    public JTextField txtBuscarProveedor, txtFecha, txtCosto, txtCantidad, txtExistencia;
    public JComboBox<Proveedor> cmbProveedor;
    public JComboBox<Producto> cmbProducto;
    public JButton btnBuscarProveedor, btnNuevoProveedor;
    public JButton btnAgregarDetalle, btnQuitar, btnRegistrarCompra, btnCancelar;
    public JLabel lblTotal;
    public JTable tablaDetalle, tablaHistorial;
    public DefaultTableModel modeloDetalle, modeloHistorial;

    public PanelCompras() {
        initComponents();
    }

    private void initComponents() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JComponent titulo = Estilo.encabezado("Compras", "Registre compras a proveedores. Cada compra aumenta las existencias y suma a los gastos.");

        // ----- Formulario -----
        txtBuscarProveedor = new JTextField();
        btnBuscarProveedor = new JButton("Buscar");
        cmbProveedor = new JComboBox<>();
        btnNuevoProveedor = new JButton("+ Nuevo");
        cmbProducto = new JComboBox<>();
        txtFecha = new JTextField(java.time.LocalDate.now().toString());
        txtFecha.setEditable(false);
        txtCosto = new JTextField();
        txtCantidad = new JTextField();
        txtExistencia = new JTextField();
        txtExistencia.setEditable(false);
        btnAgregarDetalle = new JButton("Agregar al detalle");

        JPanel botonesProveedor = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 0));
        botonesProveedor.add(btnBuscarProveedor);
        botonesProveedor.add(btnNuevoProveedor);
        JPanel panelBuscar = new JPanel(new BorderLayout(5, 0));
        panelBuscar.add(txtBuscarProveedor, BorderLayout.CENTER);
        panelBuscar.add(botonesProveedor, BorderLayout.EAST);

        JPanel form = new JPanel(new GridLayout(4, 4, 10, 10));
        form.add(new JLabel("Buscar proveedor:")); form.add(panelBuscar);
        form.add(new JLabel("Proveedor:")); form.add(cmbProveedor);
        form.add(new JLabel("Fecha:")); form.add(txtFecha);
        form.add(new JLabel("Producto:")); form.add(cmbProducto);
        form.add(new JLabel("Costo unitario:")); form.add(txtCosto);
        form.add(new JLabel("Existencia actual:")); form.add(txtExistencia);
        form.add(new JLabel("Cantidad:")); form.add(txtCantidad);
        JPanel bAgregar = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        bAgregar.add(btnAgregarDetalle);
        form.add(new JLabel()); form.add(bAgregar);

        // ----- Detalle -----
        modeloDetalle = new DefaultTableModel(
                new String[]{"Código", "Producto", "Cantidad", "Costo unit.", "Subtotal"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        tablaDetalle = new JTable(modeloDetalle);
        tablaDetalle.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tablaDetalle.setRowHeight(22);

        lblTotal = new JLabel("Total: 0.00");
        lblTotal.setFont(new Font("SansSerif", Font.BOLD, 18));
        btnQuitar = new JButton("Quitar seleccionado");
        btnRegistrarCompra = new JButton("Registrar compra");
        btnCancelar = new JButton("Cancelar");

        JPanel inferior = new JPanel(new BorderLayout());
        inferior.add(lblTotal, BorderLayout.WEST);
        JPanel botones = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 5));
        botones.add(btnQuitar); botones.add(btnRegistrarCompra); botones.add(btnCancelar);
        inferior.add(botones, BorderLayout.EAST);

        JPanel tabNueva = new JPanel(new BorderLayout(10, 10));
        tabNueva.setBorder(BorderFactory.createEmptyBorder(10, 0, 0, 0));
        tabNueva.add(form, BorderLayout.NORTH);
        tabNueva.add(new JScrollPane(tablaDetalle), BorderLayout.CENTER);
        tabNueva.add(inferior, BorderLayout.SOUTH);

        // ----- Historial -----
        modeloHistorial = new DefaultTableModel(
                new String[]{"ID", "Fecha", "Proveedor", "Total"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        tablaHistorial = new JTable(modeloHistorial);
        tablaHistorial.setRowHeight(22);

        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Nueva compra", tabNueva);
        tabs.addTab("Historial de compras", new JScrollPane(tablaHistorial));

        add(titulo, BorderLayout.NORTH);
        add(tabs, BorderLayout.CENTER);
    }

    // Solo para previsualizar el diseño (sin lógica). Para usar el sistema ejecute SmartBusinessPro.
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            JFrame f = new JFrame("PanelCompras");
            f.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            f.setContentPane(new PanelCompras());
            f.setSize(950, 650);
            f.setLocationRelativeTo(null);
            f.setVisible(true);
        });
    }
}
