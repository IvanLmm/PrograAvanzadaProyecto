package vista;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

/**
 * Pantalla de clientes (Cliente).
 */
public class PanelClientes extends JPanel {

    public JTextField txtNombre, txtTelefono, txtCorreo, txtDireccion, txtBuscar;
    public JButton btnNuevo, btnGuardar, btnEditar, btnEliminar, btnBuscar, btnVerTodo;
    public JTable tabla;
    public DefaultTableModel modelo;

    public PanelClientes() {
        initComponents();
    }

    private void initComponents() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JComponent titulo = Estilo.encabezado("Clientes", "Administre sus clientes. Se eligen al registrar una venta.");

        txtNombre = new JTextField();
        txtTelefono = new JTextField();
        txtCorreo = new JTextField();
        txtDireccion = new JTextField();

        JPanel form = new JPanel(new GridLayout(2, 4, 10, 10));
        form.add(new JLabel("Nombre completo:")); form.add(txtNombre);
        form.add(new JLabel("Teléfono:")); form.add(txtTelefono);
        form.add(new JLabel("Correo:")); form.add(txtCorreo);
        form.add(new JLabel("Dirección:")); form.add(txtDireccion);

        btnNuevo = new JButton("Nuevo");
        btnGuardar = new JButton("Guardar");
        btnEditar = new JButton("Editar");
        btnEliminar = new JButton("Eliminar");
        txtBuscar = new JTextField(15);
        btnBuscar = new JButton("Buscar");
        btnVerTodo = new JButton("Ver todo");

        JPanel botones = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        botones.add(btnNuevo); botones.add(btnGuardar);
        botones.add(btnEditar); botones.add(btnEliminar);
        botones.add(Box.createHorizontalStrut(30));
        botones.add(txtBuscar); botones.add(btnBuscar); botones.add(btnVerTodo);

        JPanel superior = new JPanel(new BorderLayout(10, 10));
        superior.add(titulo, BorderLayout.NORTH);
        superior.add(form, BorderLayout.CENTER);
        superior.add(botones, BorderLayout.SOUTH);

        modelo = new DefaultTableModel(
                new String[]{"ID", "Nombre", "Teléfono", "Correo", "Dirección"}, 0) {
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
            JFrame f = new JFrame("PanelClientes");
            f.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            f.setContentPane(new PanelClientes());
            f.setSize(950, 600);
            f.setLocationRelativeTo(null);
            f.setVisible(true);
        });
    }
}
