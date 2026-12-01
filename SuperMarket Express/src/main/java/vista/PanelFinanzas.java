package vista;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

/**
 * Pantalla de finanzas (FinanzasServicio: ingresos, gastos y ganancia).
 */
public class PanelFinanzas extends JPanel {

    public JLabel lblIngresos, lblGastos, lblGanancia, lblTotalMostrado;
    public JTextField txtDesde, txtHasta;
    public JComboBox<String> cmbTipo;
    public JButton btnFiltrar, btnLimpiar, btnActualizar;
    public JTable tabla;
    public DefaultTableModel modelo;

    public PanelFinanzas() {
        initComponents();
    }

    private void initComponents() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JComponent titulo = Estilo.encabezado("Finanzas", "Resumen de ingresos (ventas), gastos (compras) y ganancia.");

        // ----- Resumen -----
        lblIngresos = crearValor();
        lblGastos = crearValor();
        lblGanancia = crearValor();
        JPanel resumen = new JPanel(new GridLayout(1, 3, 15, 0));
        resumen.add(crearTarjeta("Ingresos (ventas)", lblIngresos));
        resumen.add(crearTarjeta("Gastos (compras)", lblGastos));
        resumen.add(crearTarjeta("Ganancia", lblGanancia));

        // ----- Filtros -----
        txtDesde = new JTextField(9);
        txtDesde.setToolTipText("Formato AAAA-MM-DD (opcional)");
        txtHasta = new JTextField(9);
        txtHasta.setToolTipText("Formato AAAA-MM-DD (opcional)");
        cmbTipo = new JComboBox<>(new String[]{"Todos", "Ingreso", "Gasto"});
        btnFiltrar = new JButton("Filtrar");
        btnLimpiar = new JButton("Limpiar");
        btnActualizar = new JButton("Actualizar");

        JPanel filtros = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        filtros.add(new JLabel("Desde (AAAA-MM-DD):")); filtros.add(txtDesde);
        filtros.add(new JLabel("Hasta:")); filtros.add(txtHasta);
        filtros.add(new JLabel("Tipo:")); filtros.add(cmbTipo);
        filtros.add(btnFiltrar); filtros.add(btnLimpiar);
        filtros.add(Box.createHorizontalStrut(20));
        filtros.add(btnActualizar);

        JPanel centroSuperior = new JPanel(new BorderLayout(10, 10));
        centroSuperior.add(resumen, BorderLayout.CENTER);
        centroSuperior.add(filtros, BorderLayout.SOUTH);

        JPanel superior = new JPanel(new BorderLayout(10, 10));
        superior.add(titulo, BorderLayout.NORTH);
        superior.add(centroSuperior, BorderLayout.CENTER);

        modelo = new DefaultTableModel(
                new String[]{"Fecha", "Tipo", "Descripción", "Monto"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        tabla = new JTable(modelo);
        tabla.setRowHeight(22);

        lblTotalMostrado = new JLabel("Movimientos: 0");
        lblTotalMostrado.setFont(new Font("SansSerif", Font.BOLD, 13));

        add(superior, BorderLayout.NORTH);
        add(new JScrollPane(tabla), BorderLayout.CENTER);
        add(lblTotalMostrado, BorderLayout.SOUTH);
    }

    private JLabel crearValor() {
        JLabel l = new JLabel("0.00", SwingConstants.CENTER);
        l.setFont(new Font("SansSerif", Font.BOLD, 24));
        return l;
    }

    private JPanel crearTarjeta(String titulo, JLabel valor) {
        JLabel t = new JLabel(titulo, SwingConstants.CENTER);
        JPanel p = new JPanel(new BorderLayout(0, 8));
        p.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Color.GRAY),
                BorderFactory.createEmptyBorder(15, 15, 15, 15)));
        p.add(t, BorderLayout.NORTH);
        p.add(valor, BorderLayout.CENTER);
        return p;
    }

    // Solo para previsualizar el diseño (sin lógica). Para usar el sistema ejecute SmartBusinessPro.
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            JFrame f = new JFrame("PanelFinanzas");
            f.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            f.setContentPane(new PanelFinanzas());
            f.setSize(950, 600);
            f.setLocationRelativeTo(null);
            f.setVisible(true);
        });
    }
}
