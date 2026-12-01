package vista;

import javax.swing.*;
import java.awt.*;

/**
 * Pantalla de reportes (ReportesServicio + Ventas/Compras/Inventario).
 */
public class PanelReportes extends JPanel {

    public JComboBox<String> cmbReporte;
    public JTextField txtDesde, txtHasta;
    public JButton btnGenerar, btnExportar, btnImprimir;
    public JTextArea txtResultado;

    public static final String[] TIPOS = {
        "Ventas por período",
        "Compras por período",
        "Inventario actual",
        "Productos con bajo stock",
        "Estado financiero"
    };

    public PanelReportes() {
        initComponents();
    }

    private void initComponents() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JComponent titulo = Estilo.encabezado("Reportes", "Genere reportes de ventas, compras, inventario y estado financiero.");

        cmbReporte = new JComboBox<>(TIPOS);
        txtDesde = new JTextField(9);
        txtDesde.setToolTipText("Formato AAAA-MM-DD (opcional, solo ventas y compras)");
        txtHasta = new JTextField(9);
        txtHasta.setToolTipText("Formato AAAA-MM-DD (opcional, solo ventas y compras)");
        btnGenerar = new JButton("Generar");

        JPanel filtros = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        filtros.add(new JLabel("Reporte:")); filtros.add(cmbReporte);
        filtros.add(new JLabel("Desde (AAAA-MM-DD):")); filtros.add(txtDesde);
        filtros.add(new JLabel("Hasta:")); filtros.add(txtHasta);
        filtros.add(btnGenerar);

        JPanel superior = new JPanel(new BorderLayout(10, 10));
        superior.add(titulo, BorderLayout.NORTH);
        superior.add(filtros, BorderLayout.CENTER);

        txtResultado = new JTextArea();
        txtResultado.setEditable(false);
        txtResultado.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 13));
        txtResultado.setMargin(new Insets(8, 8, 8, 8));

        btnExportar = new JButton("Exportar a TXT");
        btnImprimir = new JButton("Imprimir");
        JPanel inferior = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 5));
        inferior.add(btnExportar);
        inferior.add(btnImprimir);

        add(superior, BorderLayout.NORTH);
        add(new JScrollPane(txtResultado), BorderLayout.CENTER);
        add(inferior, BorderLayout.SOUTH);
    }

    // Solo para previsualizar el diseño (sin lógica). Para usar el sistema ejecute SmartBusinessPro.
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            JFrame f = new JFrame("PanelReportes");
            f.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            f.setContentPane(new PanelReportes());
            f.setSize(950, 600);
            f.setLocationRelativeTo(null);
            f.setVisible(true);
        });
    }
}
