package vista;

import modelo.Cliente;
import modelo.Empleado;
import modelo.Producto;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

/**
 * Pantalla de ventas (Venta / Cliente / Empleado / Producto).
 */
public class PanelVentas extends JPanel {

    public JComboBox<Cliente> cmbCliente;
    public JComboBox<Empleado> cmbEmpleado;
    public JComboBox<Producto> cmbProducto;
    public JTextField txtFecha, txtPrecio, txtDisponible, txtCantidad;
    public JButton btnAgregarDetalle, btnQuitar, btnRegistrarVenta, btnCancelar;
    public JLabel lblTotal;
    public JTable tablaDetalle, tablaHistorial;
    public DefaultTableModel modeloDetalle, modeloHistorial;

    public PanelVentas() {
        initComponents();
    }

    private void initComponents() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JComponent titulo = Estilo.encabezado("Ventas", "Registre las ventas. Cada venta descuenta existencias y suma a los ingresos.");

        // ----- Formulario -----
        cmbCliente = new JComboBox<>();
        cmbEmpleado = new JComboBox<>();
        cmbProducto = new JComboBox<>();
        txtFecha = new JTextField(java.time.LocalDate.now().toString());
        txtFecha.setEditable(false);
        txtPrecio = new JTextField();
        txtPrecio.setEditable(false);
        txtDisponible = new JTextField();
        txtDisponible.setEditable(false);
        txtCantidad = new JTextField();
        btnAgregarDetalle = new JButton("Agregar al detalle");

        JPanel form = new JPanel(new GridLayout(4, 4, 10, 10));
        form.add(new JLabel("Cliente:")); form.add(cmbCliente);
        form.add(new JLabel("Empleado (vendedor):")); form.add(cmbEmpleado);
        form.add(new JLabel("Fecha:")); form.add(txtFecha);
        form.add(new JLabel("Producto:")); form.add(cmbProducto);
        form.add(new JLabel("Precio:")); form.add(txtPrecio);
        form.add(new JLabel("Disponible:")); form.add(txtDisponible);
        form.add(new JLabel("Cantidad:")); form.add(txtCantidad);
        JPanel bAgregar = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        bAgregar.add(btnAgregarDetalle);
        form.add(new JLabel()); form.add(bAgregar);

        // ----- Detalle -----
        modeloDetalle = new DefaultTableModel(
                new String[]{"Código", "Producto", "Cantidad", "Precio unit.", "Subtotal"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        tablaDetalle = new JTable(modeloDetalle);
        tablaDetalle.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tablaDetalle.setRowHeight(22);

        lblTotal = new JLabel("Total: 0.00");
        lblTotal.setFont(new Font("SansSerif", Font.BOLD, 18));
        btnQuitar = new JButton("Quitar seleccionado");
        btnRegistrarVenta = new JButton("Registrar venta");
        btnCancelar = new JButton("Cancelar");

        JPanel inferior = new JPanel(new BorderLayout());
        inferior.add(lblTotal, BorderLayout.WEST);
        JPanel botones = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 5));
        botones.add(btnQuitar); botones.add(btnRegistrarVenta); botones.add(btnCancelar);
        inferior.add(botones, BorderLayout.EAST);

        JPanel tabNueva = new JPanel(new BorderLayout(10, 10));
        tabNueva.setBorder(BorderFactory.createEmptyBorder(10, 0, 0, 0));
        tabNueva.add(form, BorderLayout.NORTH);
        tabNueva.add(new JScrollPane(tablaDetalle), BorderLayout.CENTER);
        tabNueva.add(inferior, BorderLayout.SOUTH);

        // ----- Historial -----
        modeloHistorial = new DefaultTableModel(
                new String[]{"ID", "Fecha", "Cliente", "Empleado", "Total"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        tablaHistorial = new JTable(modeloHistorial);
        tablaHistorial.setRowHeight(22);

        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Nueva venta", tabNueva);
        tabs.addTab("Historial de ventas", new JScrollPane(tablaHistorial));

        add(titulo, BorderLayout.NORTH);
        add(tabs, BorderLayout.CENTER);
    }

    // Solo para previsualizar el diseño (sin lógica). Para usar el sistema ejecute SmartBusinessPro.
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            JFrame f = new JFrame("PanelVentas");
            f.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            f.setContentPane(new PanelVentas());
            f.setSize(950, 650);
            f.setLocationRelativeTo(null);
            f.setVisible(true);
        });
    }
}
