package vista;

import controlador.ControladorClientes;
import controlador.ControladorCompras;
import controlador.ControladorEmpleados;
import controlador.ControladorFinanzas;
import controlador.ControladorInicio;
import controlador.ControladorInventarios;
import controlador.ControladorReportes;
import controlador.ControladorVentas;
import modelo.Usuario;
import servicios.Contexto;
import javax.swing.*;
import java.awt.*;
import java.util.HashMap;
import java.util.Map;

/**
 * Ventana principal: menú lateral y paneles de cada módulo.
 */
public class FrmPrincipal extends JFrame {

    private final CardLayout cardLayout = new CardLayout();
    private final JPanel contenedor = new JPanel(cardLayout);
    private final Map<String, Runnable> actualizadores = new HashMap<>();
    private final Map<String, JToggleButton> botonesMenu = new HashMap<>();
    private final ButtonGroup grupoMenu = new ButtonGroup();
    private final Usuario usuario;

    public FrmPrincipal(Usuario usuario) {
        this.usuario = usuario;
        initComponents();
    }

    private void initComponents() {
        setTitle("SuperMarket Express");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1200, 720);
        setLocationRelativeTo(null);

        // ----- Menú superior -----
        JMenuBar barra = new JMenuBar();
        JMenu mnuSistema = new JMenu("Sistema");
        JMenuItem itemCerrarSesion = new JMenuItem("Cerrar sesión");
        JMenuItem itemSalir = new JMenuItem("Salir");
        itemCerrarSesion.addActionListener(e -> cerrarSesion());
        itemSalir.addActionListener(e -> System.exit(0));
        mnuSistema.add(itemCerrarSesion);
        mnuSistema.addSeparator();
        mnuSistema.add(itemSalir);
        barra.add(mnuSistema);
        setJMenuBar(barra);

        // ----- Paneles + controladores -----
        PanelInicio pInicio = new PanelInicio();
        ControladorInicio cInicio = new ControladorInicio(pInicio, usuario, Contexto.inventario,
                Contexto.clientes, Contexto.empleados, Contexto.ventas, Contexto.finanzas);
        registrar("Inicio", pInicio, cInicio::refrescar);
        for (Map.Entry<String, JButton> acceso : pInicio.btnModulos.entrySet()) {
            acceso.getValue().addActionListener(e -> mostrar(acceso.getKey()));
        }

        PanelInventario pInventario = new PanelInventario();
        ControladorInventarios cInventario = new ControladorInventarios(
                pInventario, Contexto.inventario, Contexto.categorias);
        registrar("Inventario", pInventario, cInventario::refrescar);

        PanelVentas pVentas = new PanelVentas();
        ControladorVentas cVentas = new ControladorVentas(pVentas, Contexto.ventas,
                Contexto.inventario, Contexto.clientes, Contexto.empleados);
        registrar("Ventas", pVentas, cVentas::refrescar);

        PanelCompras pCompras = new PanelCompras();
        ControladorCompras cCompras = new ControladorCompras(pCompras, Contexto.compras,
                Contexto.inventario, Contexto.proveedores);
        registrar("Compras", pCompras, cCompras::refrescar);

        PanelClientes pClientes = new PanelClientes();
        ControladorClientes cClientes = new ControladorClientes(pClientes, Contexto.clientes);
        registrar("Clientes", pClientes, cClientes::refrescar);

        PanelEmpleados pEmpleados = new PanelEmpleados();
        ControladorEmpleados cEmpleados = new ControladorEmpleados(pEmpleados, Contexto.empleados);
        registrar("Empleados", pEmpleados, cEmpleados::refrescar);

        PanelFinanzas pFinanzas = new PanelFinanzas();
        ControladorFinanzas cFinanzas = new ControladorFinanzas(pFinanzas, Contexto.finanzas,
                Contexto.ventas, Contexto.compras);
        registrar("Finanzas", pFinanzas, cFinanzas::refrescar);

        PanelReportes pReportes = new PanelReportes();
        new ControladorReportes(pReportes, Contexto.reportes, Contexto.ventas, Contexto.compras,
                Contexto.inventario, Contexto.finanzas, Contexto.generadorReportes);
        registrar("Reportes", pReportes, null);

        // ----- Menú lateral -----
        JPanel lateral = new JPanel(new GridLayout(0, 1, 0, 4));
        lateral.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        agregarOpcion(lateral, "Inicio");
        lateral.add(crearTituloMenu("OPERACIÓN"));
        agregarOpcion(lateral, "Inventario");
        agregarOpcion(lateral, "Ventas");
        agregarOpcion(lateral, "Compras");
        lateral.add(crearTituloMenu("REGISTROS"));
        agregarOpcion(lateral, "Clientes");
        agregarOpcion(lateral, "Empleados");
        lateral.add(crearTituloMenu("ANÁLISIS"));
        agregarOpcion(lateral, "Finanzas");
        agregarOpcion(lateral, "Reportes");

        JPanel lateralWrap = new JPanel(new BorderLayout());
        lateralWrap.setPreferredSize(new Dimension(190, 0));
        lateralWrap.setBorder(BorderFactory.createMatteBorder(0, 0, 0, 1, Color.LIGHT_GRAY));
        lateralWrap.add(lateral, BorderLayout.NORTH);

        // ----- Barra de estado -----
        JLabel lblEstado = new JLabel("  Usuario: " + usuario.getUsuario()
                + "   |   Rol: " + usuario.getRol());
        lblEstado.setBorder(BorderFactory.createEmptyBorder(4, 0, 4, 0));

        add(lateralWrap, BorderLayout.WEST);
        add(contenedor, BorderLayout.CENTER);
        add(lblEstado, BorderLayout.SOUTH);

        mostrar("Inicio");
    }

    private void registrar(String nombre, JPanel panel, Runnable actualizador) {
        contenedor.add(panel, nombre);
        if (actualizador != null) {
            actualizadores.put(nombre, actualizador);
        }
    }

    private void agregarOpcion(JPanel lateral, String nombre) {
        JToggleButton btn = new JToggleButton(nombre);
        btn.setFocusPainted(false);
        btn.addActionListener(e -> mostrar(nombre));
        grupoMenu.add(btn);
        botonesMenu.put(nombre, btn);
        lateral.add(btn);
    }

    private JLabel crearTituloMenu(String texto) {
        JLabel l = new JLabel(texto);
        l.setFont(new Font("SansSerif", Font.BOLD, 11));
        l.setForeground(Color.GRAY);
        l.setBorder(BorderFactory.createEmptyBorder(8, 4, 0, 0));
        l.setVerticalAlignment(SwingConstants.BOTTOM);
        return l;
    }

    /** Muestra el módulo, actualiza sus datos y resalta su opción en el menú. */
    private void mostrar(String nombre) {
        Runnable actualizador = actualizadores.get(nombre);
        if (actualizador != null) {
            actualizador.run();
        }
        cardLayout.show(contenedor, nombre);
        JToggleButton boton = botonesMenu.get(nombre);
        if (boton != null) {
            boton.setSelected(true);
        }
    }

    private void cerrarSesion() {
        int opcion = JOptionPane.showConfirmDialog(this, "¿Desea cerrar la sesión?",
                "Cerrar sesión", JOptionPane.YES_NO_OPTION);
        if (opcion != JOptionPane.YES_OPTION) {
            return;
        }
        FrmLogin login = new FrmLogin();
        login.setLocationRelativeTo(null);
        login.setVisible(true);
        dispose();
    }

    // Solo para previsualizar. El programa se inicia desde SmartBusinessPro.
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() ->
                new FrmPrincipal(new Usuario(1, "admin", "", "Administrador")).setVisible(true));
    }
}
