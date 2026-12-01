package vista;

import javax.swing.*;
import java.awt.*;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Pantalla de inicio: resumen del negocio y acceso rápido a cada módulo.
 */
public class PanelInicio extends JPanel {

    /** Módulos del sistema: nombre y para qué sirve (en el orden del menú). */
    public static final String[][] MODULOS = {
        {"Inventario", "Productos, categorías, precios y existencias. Es la base para comprar y vender."},
        {"Ventas", "Venda varios productos a un cliente. Descuenta existencias y suma a los ingresos."},
        {"Compras", "Compre a sus proveedores. Aumenta las existencias y suma a los gastos."},
        {"Clientes", "Datos de sus clientes. Se eligen al registrar una venta."},
        {"Empleados", "Personal y cargos. Los empleados activos pueden figurar como vendedores."},
        {"Finanzas", "Ingresos, gastos y ganancia, con el detalle de cada movimiento."},
        {"Reportes", "Genere, exporte e imprima reportes de ventas, compras, inventario y finanzas."}
    };

    public JLabel lblBienvenida, lblFecha, lblSugerencia;
    public JLabel lblProductos, lblBajoStock, lblClientes, lblEmpleados;
    public JLabel lblVentasHoy, lblIngresos, lblGastos, lblGanancia;
    public final Map<String, JButton> btnModulos = new LinkedHashMap<>();

    public PanelInicio() {
        initComponents();
    }

    private void initComponents() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        // ----- Encabezado -----
        lblBienvenida = new JLabel("Bienvenido");
        lblBienvenida.setFont(new Font("SansSerif", Font.BOLD, 24));
        lblFecha = new JLabel(" ");
        lblFecha.setForeground(Color.GRAY);
        lblSugerencia = new JLabel(" ");
        lblSugerencia.setFont(new Font("SansSerif", Font.BOLD, 13));

        JPanel encabezado = new JPanel(new GridLayout(3, 1, 0, 3));
        encabezado.add(lblBienvenida);
        encabezado.add(lblFecha);
        encabezado.add(lblSugerencia);

        // ----- Resumen -----
        lblProductos = crearValor();
        lblBajoStock = crearValor();
        lblClientes = crearValor();
        lblEmpleados = crearValor();
        lblVentasHoy = crearValor();
        lblIngresos = crearValor();
        lblGastos = crearValor();
        lblGanancia = crearValor();

        JPanel resumen = new JPanel(new GridLayout(2, 4, 12, 12));
        resumen.add(crearTarjeta("Productos registrados", lblProductos));
        resumen.add(crearTarjeta("Con bajo stock", lblBajoStock));
        resumen.add(crearTarjeta("Clientes", lblClientes));
        resumen.add(crearTarjeta("Empleados activos", lblEmpleados));
        resumen.add(crearTarjeta("Vendido hoy", lblVentasHoy));
        resumen.add(crearTarjeta("Ingresos (total)", lblIngresos));
        resumen.add(crearTarjeta("Gastos (total)", lblGastos));
        resumen.add(crearTarjeta("Ganancia", lblGanancia));
        resumen.setBorder(BorderFactory.createTitledBorder("Resumen del negocio"));

        // ----- Módulos -----
        JPanel modulos = new JPanel(new GridLayout(0, 4, 12, 12));
        for (String[] m : MODULOS) {
            modulos.add(crearTarjetaModulo(m[0], m[1]));
        }
        JPanel envolturaModulos = new JPanel(new BorderLayout());
        envolturaModulos.setBorder(BorderFactory.createTitledBorder("Módulos del sistema"));
        envolturaModulos.add(modulos, BorderLayout.CENTER);

        JLabel lblFlujo = new JLabel("<html><div style='width:700px'><b>Flujo recomendado:</b> registre sus "
                + "productos en Inventario, sus clientes y empleados, reponga con Compras, venda en Ventas "
                + "y revise el resultado en Finanzas y Reportes.</div></html>");
        lblFlujo.setBorder(BorderFactory.createEmptyBorder(6, 6, 0, 6));
        envolturaModulos.add(lblFlujo, BorderLayout.SOUTH);

        JPanel centro = new PanelDesplazable();
        centro.setLayout(new BoxLayout(centro, BoxLayout.Y_AXIS));
        resumen.setAlignmentX(Component.LEFT_ALIGNMENT);
        envolturaModulos.setAlignmentX(Component.LEFT_ALIGNMENT);
        centro.add(resumen);
        centro.add(Box.createVerticalStrut(12));
        centro.add(envolturaModulos);

        JScrollPane scroll = new JScrollPane(centro);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.getVerticalScrollBar().setUnitIncrement(16);

        add(encabezado, BorderLayout.NORTH);
        add(scroll, BorderLayout.CENTER);
    }

    /** Panel que se ajusta al ancho de la ventana (solo desplaza en vertical). */
    private static class PanelDesplazable extends JPanel implements Scrollable {
        @Override public Dimension getPreferredScrollableViewportSize() { return getPreferredSize(); }
        @Override public int getScrollableUnitIncrement(Rectangle r, int orientation, int direction) { return 16; }
        @Override public int getScrollableBlockIncrement(Rectangle r, int orientation, int direction) { return r.height; }
        @Override public boolean getScrollableTracksViewportWidth() { return true; }
        @Override public boolean getScrollableTracksViewportHeight() { return false; }
    }

    private JLabel crearValor() {
        JLabel l = new JLabel("0", SwingConstants.CENTER);
        l.setFont(new Font("SansSerif", Font.BOLD, 22));
        return l;
    }

    private JPanel crearTarjeta(String titulo, JLabel valor) {
        JPanel p = new JPanel(new BorderLayout(0, 6));
        p.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Color.LIGHT_GRAY),
                BorderFactory.createEmptyBorder(10, 10, 10, 10)));
        p.add(new JLabel(titulo, SwingConstants.CENTER), BorderLayout.NORTH);
        p.add(valor, BorderLayout.CENTER);
        return p;
    }

    private JPanel crearTarjetaModulo(String nombre, String descripcion) {
        JLabel lblNombre = new JLabel(nombre);
        lblNombre.setFont(new Font("SansSerif", Font.BOLD, 15));

        JLabel lblDescripcion = new JLabel("<html><div style='width:150px'>" + descripcion + "</div></html>");
        lblDescripcion.setVerticalAlignment(SwingConstants.TOP);

        JButton btn = new JButton("Abrir");
        btnModulos.put(nombre, btn);
        JPanel pie = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        pie.add(btn);

        JPanel p = new JPanel(new BorderLayout(0, 8));
        p.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Color.LIGHT_GRAY),
                BorderFactory.createEmptyBorder(10, 10, 10, 10)));
        p.add(lblNombre, BorderLayout.NORTH);
        p.add(lblDescripcion, BorderLayout.CENTER);
        p.add(pie, BorderLayout.SOUTH);
        return p;
    }

    // Solo para previsualizar el diseño (sin lógica). Para usar el sistema ejecute SmartBusinessPro.
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            JFrame f = new JFrame("PanelInicio");
            f.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            f.setContentPane(new PanelInicio());
            f.setSize(1000, 650);
            f.setLocationRelativeTo(null);
            f.setVisible(true);
        });
    }
}
