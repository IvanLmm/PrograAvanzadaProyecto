package vista;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

/**
 * Pantalla de empleados (Empleado).
 */
public class PanelEmpleados extends JPanel {

    public JTextField txtIdentidad, txtNombre, txtTelefono, txtSalario, txtBuscar;
    public JComboBox<String> cmbCargo;
    public JButton btnNuevo, btnRegistrar, btnModificar, btnCambiarEstado, btnBuscar, btnVerTodo;
    public JTable tabla;
    public DefaultTableModel modelo;

    public PanelEmpleados() {
        initComponents();
    }

    private void initComponents() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JComponent titulo = Estilo.encabezado("Empleados", "Administre al personal. Los empleados activos pueden figurar como vendedores en las ventas.");

        txtIdentidad = new JTextField();
        txtNombre = new JTextField();
        txtTelefono = new JTextField();
        txtSalario = new JTextField();
        cmbCargo = new JComboBox<>(new String[]{
            "Seleccione...", "Administrador", "Vendedor", "Bodeguero", "Contador"});

        JPanel form = new JPanel(new GridLayout(3, 4, 10, 10));
        form.add(new JLabel("Identidad:")); form.add(txtIdentidad);
        form.add(new JLabel("Nombre completo:")); form.add(txtNombre);
        form.add(new JLabel("Teléfono:")); form.add(txtTelefono);
        form.add(new JLabel("Cargo:")); form.add(cmbCargo);
        form.add(new JLabel("Salario:")); form.add(txtSalario);
        form.add(new JLabel()); form.add(new JLabel());

        btnNuevo = new JButton("Nuevo");
        btnRegistrar = new JButton("Registrar");
        btnModificar = new JButton("Modificar");
        btnCambiarEstado = new JButton("Activar / Desactivar");
        txtBuscar = new JTextField(15);
        btnBuscar = new JButton("Buscar");
        btnVerTodo = new JButton("Ver todo");

        JPanel botones = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        botones.add(btnNuevo); botones.add(btnRegistrar);
        botones.add(btnModificar); botones.add(btnCambiarEstado);
        botones.add(Box.createHorizontalStrut(30));
        botones.add(txtBuscar); botones.add(btnBuscar); botones.add(btnVerTodo);

        JPanel superior = new JPanel(new BorderLayout(10, 10));
        superior.add(titulo, BorderLayout.NORTH);
        superior.add(form, BorderLayout.CENTER);
        superior.add(botones, BorderLayout.SOUTH);

        modelo = new DefaultTableModel(
                new String[]{"ID", "Identidad", "Nombre", "Teléfono", "Cargo", "Salario", "Estado"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        tabla = new JTable(modelo);
        tabla.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabla.setRowHeight(22);

        add(superior, BorderLayout.NORTH);
        add(new JScrollPane(tabla), BorderLayout.CENTER);
    }

    // Solo para previsualizar el diseño (sin lógica). Para usar el sistema ejecute SmartBusinessPro.
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            JFrame f = new JFrame("PanelEmpleados");
            f.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            f.setContentPane(new PanelEmpleados());
            f.setSize(950, 600);
            f.setLocationRelativeTo(null);
            f.setVisible(true);
        });
    }
}
