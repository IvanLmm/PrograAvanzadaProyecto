package controlador;

import modelo.Cliente;
import modelo.DetalleVenta;
import modelo.Empleado;
import modelo.Producto;
import modelo.Venta;
import servicios.ClienteServicio;
import servicios.EmpleadoServicio;
import servicios.InventarioServicio;
import servicios.VentasServicio;
import util.DatosException;
import util.Formato;
import util.Validador;
import vista.PanelVentas;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import javax.swing.JOptionPane;

/**
 * Controlador de la pantalla de ventas.
 * @author HP1
 */
public class ControladorVentas implements ActionListener {

    /** Línea del detalle de la venta (producto + cantidad). */
    private static class ItemVenta {
        Producto producto;
        int cantidad;

        ItemVenta(Producto producto, int cantidad) {
            this.producto = producto;
            this.cantidad = cantidad;
        }

        double subtotal() {
            return producto.getPrecio() * cantidad;
        }
    }

    private final PanelVentas vista;
    private final VentasServicio ventasServicio;
    private final InventarioServicio inventario;
    private final ClienteServicio clientes;
    private final EmpleadoServicio empleados;
    private final List<ItemVenta> carrito = new ArrayList<>();

    public ControladorVentas(PanelVentas vista,
            VentasServicio ventasServicio,
            InventarioServicio inventario,
            ClienteServicio clientes,
            EmpleadoServicio empleados) {
        this.vista = vista;
        this.ventasServicio = ventasServicio;
        this.inventario = inventario;
        this.clientes = clientes;
        this.empleados = empleados;
        inicializarEventos();
        refrescar();
    }

    private void inicializarEventos() {
        this.vista.btnAgregarDetalle.addActionListener(this);
        this.vista.btnRegistrarVenta.addActionListener(this);
        this.vista.btnCancelar.addActionListener(this);
        this.vista.btnQuitar.addActionListener(this);
        this.vista.cmbProducto.setRenderer(Formato.rendererProducto());
        this.vista.cmbProducto.addActionListener(e -> mostrarDatosProducto());
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        Object origen = e.getSource();
        if (origen == vista.btnAgregarDetalle) {
            agregarProductoAlCarrito();
        } else if (origen == vista.btnRegistrarVenta) {
            procesarVenta();
        } else if (origen == vista.btnCancelar) {
            limpiarFormulario();
        } else if (origen == vista.btnQuitar) {
            quitarSeleccionado();
        }
    }

    private void agregarProductoAlCarrito() {
        Producto producto = (Producto) vista.cmbProducto.getSelectedItem();
        if (producto == null) {
            aviso("Seleccione un producto. Si no hay productos, regístrelos en Inventario.");
            return;
        }
        String textoCantidad = vista.txtCantidad.getText().trim();
        if (!Validador.validarEntero(textoCantidad) || Integer.parseInt(textoCantidad) <= 0) {
            aviso("La cantidad debe ser un número entero mayor que cero.");
            return;
        }
        int cantidad = Integer.parseInt(textoCantidad);
        ItemVenta existente = buscarEnCarrito(producto.getId());
        int yaEnCarrito = existente != null ? existente.cantidad : 0;

        if (yaEnCarrito + cantidad > producto.getExistencia()) {
            aviso("Existencia insuficiente. Disponible: "
                    + (producto.getExistencia() - yaEnCarrito));
            return;
        }
        if (existente != null) {
            existente.cantidad += cantidad;
        } else {
            carrito.add(new ItemVenta(producto, cantidad));
        }
        vista.txtCantidad.setText("");
        refrescarDetalle();
        mostrarDatosProducto();
        vista.txtCantidad.requestFocus();
    }

    private void quitarSeleccionado() {
        int fila = vista.tablaDetalle.getSelectedRow();
        if (fila < 0) {
            aviso("Seleccione del detalle el producto que desea quitar.");
            return;
        }
        carrito.remove(fila);
        refrescarDetalle();
        mostrarDatosProducto();
    }

    private void procesarVenta() {
        if (carrito.isEmpty()) {
            aviso("Agregue al menos un producto al detalle de la venta.");
            return;
        }
        Cliente cliente = (Cliente) vista.cmbCliente.getSelectedItem();
        if (cliente == null) {
            aviso("Seleccione un cliente. Si no hay clientes, regístrelos en Clientes.");
            return;
        }
        Empleado empleado = (Empleado) vista.cmbEmpleado.getSelectedItem();
        if (empleado == null) {
            aviso("Seleccione un empleado. Si no hay empleados activos, regístrelos en Empleados.");
            return;
        }

        List<DetalleVenta> lineas = new ArrayList<>();
        for (ItemVenta item : carrito) {
            lineas.add(new DetalleVenta(item.producto.getId(), item.cantidad));
        }

        // La base de datos guarda la venta, sus líneas y descuenta las existencias en una
        // sola transacción; si algo falla (por ejemplo, falta existencia) no se guarda nada.
        Venta venta;
        try {
            venta = ventasServicio.registrarVenta(cliente.getId(), empleado.getId(), lineas);
        } catch (DatosException ex) {
            aviso(ex.getMessage());
            refrescar();
            return;
        }

        JOptionPane.showMessageDialog(vista,
                "La venta ha sido registrada con éxito.\nTotal: " + Formato.dinero(venta.getTotal()));

        limpiarFormulario();
        refrescar();
    }

    private void limpiarFormulario() {
        carrito.clear();
        vista.txtCantidad.setText("");
        vista.txtFecha.setText(LocalDate.now().toString());
        refrescarDetalle();
        mostrarDatosProducto();
    }

    // ------------------------------------------------------------------ auxiliares

    private ItemVenta buscarEnCarrito(int idProducto) {
        for (ItemVenta item : carrito) {
            if (item.producto.getId() == idProducto) {
                return item;
            }
        }
        return null;
    }

    private void refrescarDetalle() {
        vista.modeloDetalle.setRowCount(0);
        double total = 0;
        for (ItemVenta item : carrito) {
            vista.modeloDetalle.addRow(new Object[]{
                item.producto.getCodigo(), item.producto.getNombre(), item.cantidad,
                Formato.dinero(item.producto.getPrecio()), Formato.dinero(item.subtotal())
            });
            total += item.subtotal();
        }
        vista.lblTotal.setText("Total: " + Formato.dinero(total));
    }

    private void mostrarDatosProducto() {
        Producto p = (Producto) vista.cmbProducto.getSelectedItem();
        if (p == null) {
            vista.txtPrecio.setText("");
            vista.txtDisponible.setText("");
            return;
        }
        ItemVenta enCarrito = buscarEnCarrito(p.getId());
        int disponible = p.getExistencia() - (enCarrito != null ? enCarrito.cantidad : 0);
        vista.txtPrecio.setText(Formato.dinero(p.getPrecio()));
        vista.txtDisponible.setText(String.valueOf(disponible));
    }

    /** Vuelve a enlazar el detalle con el inventario por si cambió algún producto. */
    private void sincronizarCarrito() {
        Iterator<ItemVenta> it = carrito.iterator();
        while (it.hasNext()) {
            ItemVenta item = it.next();
            Producto actual = inventario.buscar(item.producto.getId());
            if (actual == null) {
                it.remove();
                continue;
            }
            item.producto = actual;
            if (item.cantidad > actual.getExistencia()) {
                item.cantidad = actual.getExistencia();
            }
            if (item.cantidad <= 0) {
                it.remove();
            }
        }
    }

    private void cargarHistorial() {
        vista.modeloHistorial.setRowCount(0);
        List<Venta> lista = ventasServicio.listar();
        for (int i = lista.size() - 1; i >= 0; i--) {
            Venta v = lista.get(i);
            vista.modeloHistorial.addRow(new Object[]{
                v.getId(), v.getFecha(), v.getCliente(), v.getEmpleado(),
                Formato.dinero(v.getTotal())
            });
        }
    }

    /** Se llama cada vez que se muestra la pantalla. */
    public void refrescar() {
        sincronizarCarrito();
        Formato.recargarCombo(vista.cmbCliente, clientes.listar(), Cliente::getId);
        Formato.recargarCombo(vista.cmbEmpleado, empleados.listarActivos(), Empleado::getId);

        List<Producto> disponibles = new ArrayList<>();
        for (Producto p : inventario.listar()) {
            if (p.getExistencia() > 0) {
                disponibles.add(p);
            }
        }
        Formato.recargarCombo(vista.cmbProducto, disponibles, Producto::getId);

        vista.txtFecha.setText(LocalDate.now().toString());
        refrescarDetalle();
        mostrarDatosProducto();
        cargarHistorial();
    }


    private void aviso(String mensaje) {
        JOptionPane.showMessageDialog(vista, mensaje, "Datos incorrectos",
                JOptionPane.WARNING_MESSAGE);
    }
}
