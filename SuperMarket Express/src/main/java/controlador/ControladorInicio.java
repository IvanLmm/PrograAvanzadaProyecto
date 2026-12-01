package controlador;

import modelo.Producto;
import modelo.Usuario;
import modelo.Venta;
import servicios.ClienteServicio;
import servicios.EmpleadoServicio;
import servicios.FinanzasServicio;
import servicios.InventarioServicio;
import servicios.VentasServicio;
import util.Formato;
import vista.PanelInicio;
import java.awt.Color;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import javax.swing.UIManager;

/**
 * Controlador de la pantalla de inicio: calcula el resumen del negocio
 * y sugiere el siguiente paso.
 */
public class ControladorInicio {

    private final PanelInicio vista;
    private final Usuario usuario;
    private final InventarioServicio inventario;
    private final ClienteServicio clientes;
    private final EmpleadoServicio empleados;
    private final VentasServicio ventas;
    private final FinanzasServicio finanzas;
    private final Color colorNormal;

    public ControladorInicio(PanelInicio vista, Usuario usuario,
            InventarioServicio inventario, ClienteServicio clientes,
            EmpleadoServicio empleados, VentasServicio ventas,
            FinanzasServicio finanzas) {
        this.vista = vista;
        this.usuario = usuario;
        this.inventario = inventario;
        this.clientes = clientes;
        this.empleados = empleados;
        this.ventas = ventas;
        this.finanzas = finanzas;
        Color c = UIManager.getColor("Label.foreground");
        this.colorNormal = c != null ? c : Color.BLACK;
        refrescar();
    }

    /** Se llama cada vez que se muestra la pantalla. */
    public void refrescar() {
        LocalDate hoy = LocalDate.now();

        vista.lblBienvenida.setText("Bienvenido, " + usuario.getUsuario());
        String fecha = hoy.format(DateTimeFormatter.ofPattern(
                "EEEE d 'de' MMMM 'de' yyyy", Locale.forLanguageTag("es-HN")));
        vista.lblFecha.setText(Character.toUpperCase(fecha.charAt(0)) + fecha.substring(1)
                + "   |   Rol: " + usuario.getRol());

        int totalProductos = 0;
        int bajoStock = 0;
        for (Producto p : inventario.listar()) {
            totalProductos++;
            if (p.getExistencia() <= ControladorReportes.LIMITE_BAJO_STOCK) {
                bajoStock++;
            }
        }
        int empleadosActivos = empleados.listarActivos().size();

        double vendidoHoy = 0;
        for (Venta v : ventas.listar()) {
            if (hoy.toString().equals(v.getFecha())) {
                vendidoHoy += v.getTotal();
            }
        }
        double ganancia = finanzas.calcularGanancia();

        vista.lblProductos.setText(String.valueOf(totalProductos));
        vista.lblBajoStock.setText(String.valueOf(bajoStock));
        vista.lblBajoStock.setForeground(bajoStock > 0 ? Color.RED : colorNormal);
        vista.lblClientes.setText(String.valueOf(clientes.listar().size()));
        vista.lblEmpleados.setText(String.valueOf(empleadosActivos));
        vista.lblVentasHoy.setText(Formato.dinero(vendidoHoy));
        vista.lblIngresos.setText(Formato.dinero(finanzas.obtenerIngresos()));
        vista.lblGastos.setText(Formato.dinero(finanzas.obtenerGastos()));
        vista.lblGanancia.setText(Formato.dinero(ganancia));
        vista.lblGanancia.setForeground(ganancia < 0 ? Color.RED : colorNormal);

        vista.lblSugerencia.setText(sugerencia(totalProductos, empleadosActivos, bajoStock));
    }

    private String sugerencia(int productos, int empleadosActivos, int bajoStock) {
        if (productos == 0) {
            return "Siguiente paso: registre sus productos en Inventario.";
        }
        if (empleadosActivos == 0) {
            return "Siguiente paso: registre al menos un empleado activo en Empleados para poder vender.";
        }
        if (bajoStock > 0) {
            return "Atención: hay " + bajoStock + " producto(s) con bajo stock. Considere reponerlos en Compras.";
        }
        return "Todo en orden. Registre sus ventas en Ventas.";
    }
}
