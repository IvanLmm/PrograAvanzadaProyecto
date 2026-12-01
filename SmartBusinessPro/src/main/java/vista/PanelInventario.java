package vista;

import modelo.Categoria;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

/**
 * Pantalla de inventario (Producto / Categoria).
 */
public class PanelInventario extends JPanel {

    public JTextField txtCodigo, txtNombre, txtPrecio, txtExistencia, txtBuscar;
    public JComboBox<Categoria> cmbCategoria;
    public JButton btnNuevo, btnAgregar, btnActualizar, btnEliminar;
    public JButton btnNuevaCategoria, btnBuscar, btnVerTodo;
    public JTable tabla;
    public DefaultTableModel modelo;

    public PanelInventario() {
        initComponents();
    }

    private void initComponents() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JComponent titulo = Estilo.encabezado("Inventario", "Registre y administre sus productos: precios, categorías y existencias.");

        txtCodigo = new JTextField();
        txtNombre = new JTextField();
        txtPrecio = new JTextField();
        txtExistencia = new JTextField();
        cmbCategoria = new JComboBox<>();
        btnNuevaCategoria = new JButton("+");
        btnNuevaCategoria.setToolTipText("Agregar una nueva categoría");

        JPanel panelCategoria = new JPanel(new BorderLayout(5, 0));
        panelCategoria.add(cmbCategoria, BorderLayout.CENTER);
        panelCategoria.add(btnNuevaCategoria, BorderLayout.EAST);

        JPanel form = new JPanel(new GridLayout(3, 4, 10, 10));
        form.add(new JLabel("Código:")); form.add(txtCodigo);
        form.add(new JLabel("Nombre:")); form.add(txtNombre);
        form.add(new JLabel("Categoría:")); form.add(panelCategoria);
        form.add(new JLabel("Precio de venta:")); form.add(txtPrecio);
        form.add(new JLabel("Existencia:")); form.add(txtExistencia);
        form.add(new JLabel()); form.add(new JLabel());

        btnNuevo = new JButton("Nuevo");
        btnAgregar = new JButton("Agregar");
        btnActualizar = new JButton("Actualizar");
        btnEliminar = new JButton("Eliminar");
        txtBuscar = new JTextField(15);
        btnBuscar = new JButton("Buscar");
        btnVerTodo = new JButton("Ver todo");

        JPanel botones = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        botones.add(btnNuevo); botones.add(btnAgregar);
        botones.add(btnActualizar); botones.add(btnEliminar);
        botones.add(Box.createHorizontalStrut(30));
        botones.add(txtBuscar); botones.add(btnBuscar); botones.add(btnVerTodo);

        JPanel superior = new JPanel(new BorderLayout(10, 10));
        superior.add(titulo, BorderLayout.NORTH);
        superior.add(form, BorderLayout.CENTER);
        superior.add(botones, BorderLayout.SOUTH);

        modelo = new DefaultTableModel(
                new String[]{"ID", "Código", "Nombre", "Categoría", "Precio", "Existencia"}, 0) {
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
            JFrame f = new JFrame("PanelInventario");
            f.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            f.setContentPane(new PanelInventario());
            f.setSize(950, 600);
            f.setLocationRelativeTo(null);
            f.setVisible(true);
        });
    }
}
