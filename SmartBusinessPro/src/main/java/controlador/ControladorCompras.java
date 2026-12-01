package controlador;

import modelo.Compra;
import modelo.DetalleCompra;
import modelo.Producto;
import modelo.Proveedor;
import servicios.ComprasServicio;
import servicios.InventarioServicio;
import servicios.ProveedorServicio;
import util.DatosException;
import util.Formato;
import util.Validador;
import vista.PanelCompras;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;

/**
 * Controlador de la pantalla de compras.
 * @author HP1
 */
public class ControladorCompras implements ActionListener {

    /** Línea del detalle de la compra (producto + cantidad + costo). */
    private static class ItemCompra {
        final Producto producto;
        final int cantidad;
        final double costo;

        ItemCompra(Producto producto, int cantidad, double costo) {
            this.producto = producto;
            this.cantidad = cantidad;
            this.costo = costo;
        }

        double subtotal() {
            return costo * cantidad;
        }
    }

    private final PanelCompras vista;
    private final ComprasServicio comprasServicio;
    private final InventarioServicio inventario;
    private final ProveedorServicio proveedores;
    private final List<ItemCompra> carrito = new ArrayList<>();

    public ControladorCompras(PanelCompras vista,
            ComprasServicio comprasServicio,
            InventarioServicio inventario,
            ProveedorServicio proveedores) {
        this.vista = vista;
        this.comprasServicio = comprasServicio;
        this.inventario = inventario;
        this.proveedores = proveedores;
        inicializarEventos();
        refrescar();
    }

    private void inicializarEventos() {
        this.vista.btnRegistrarCompra.addActionListener(this);
        this.vista.btnBuscarProveedor.addActionListener(this);
        this.vista.txtBuscarProveedor.addActionListener(this);
        this.vista.btnNuevoProveedor.addActionListener(this);
        this.vista.btnAgregarDetalle.addActionListener(this);
        this.vista.btnQuitar.addActionListener(this);
        this.vista.btnCancelar.addActionListener(this);
        this.vista.cmbProducto.setRenderer(Formato.rendererProducto());
        this.vista.cmbProducto.addActionListener(e -> mostrarDatosProducto());
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        Object origen = e.getSource();
        if (origen == vista.btnRegistrarCompra) {
            registrarCompra();
        } else if (origen == vista.btnBuscarProveedor || origen == vista.txtBuscarProveedor) {
            buscarProveedor();
        } else if (origen == vista.btnNuevoProveedor) {
            nuevoProveedor();
        } else if (origen == vista.btnAgregarDetalle) {
            agregarAlDetalle();
        } else if (origen == vista.btnQuitar) {
            quitarSeleccionado();
        } else if (origen == vista.btnCancelar) {
            limpiarFormulario();
        }
    }

    private void agregarAlDetalle() {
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
        String textoCosto = vista.txtCosto.getText().trim();
        if (!Formato.decimalValido(textoCosto) || Formato.aDecimal(textoCosto) <= 0) {
            aviso("El costo unitario debe ser un número mayor que cero (use punto para decimales).");
            return;
        }
        carrito.add(new ItemCompra(producto, Integer.parseInt(textoCantidad),
                Formato.aDecimal(textoCosto)));
        vista.txtCantidad.setText("");
        vista.txtCosto.setText("");
        refrescarDetalle();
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
    }

    private void registrarCompra() {
        if (carrito.isEmpty()) {
            aviso("Agregue al menos un producto al detalle de la compra.");
            return;
        }
        Proveedor proveedor = (Proveedor) vista.cmbProveedor.getSelectedItem();
        if (proveedor == null) {
            aviso("Seleccione un proveedor o registre uno nuevo con el botón \"+ Nuevo\".");
            return;
        }

        List<DetalleCompra> lineas = new ArrayList<>();
        for (ItemCompra item : carrito) {
            lineas.add(new DetalleCompra(item.producto.getId(), item.cantidad, item.costo));
        }

        // La base de datos guarda la compra, sus líneas y aumenta las existencias en una
        // sola transacción; si algo falla no se guarda nada.
        Compra compra;
        try {
            compra = comprasServicio.registrarCompra(proveedor.getId(), lineas);
        } catch (DatosException ex) {
            aviso(ex.getMessage());
            refrescar();
            return;
        }

        JOptionPane.showMessageDialog(vista,
                "La compra ha sido registrada y el inventario ha sido actualizado.\nTotal: "
                + Formato.dinero(compra.getTotal()));

        limpiarFormulario();
        refrescar();
    }

    private void buscarProveedor() {
        String texto = vista.txtBuscarProveedor.getText().trim();
        List<Proveedor> resultado = proveedores.buscarPorNombre(texto);
        if (resultado.isEmpty()) {
            aviso("No se encontraron proveedores con ese nombre.");
            return;
        }
        Formato.recargarCombo(vista.cmbProveedor, resultado, Proveedor::getId);
    }

    private void nuevoProveedor() {
        JTextField txtNombre = new JTextField(18);
        JTextField txtTelefono = new JTextField(18);
        JTextField txtCorreo = new JTextField(18);
        JTextField txtDireccion = new JTextField(18);
        JPanel panel = new JPanel(new GridLayout(4, 2, 5, 5));
        panel.add(new JLabel("Nombre:"));
        panel.add(txtNombre);
        panel.add(new JLabel("Teléfono:"));
        panel.add(txtTelefono);
        panel.add(new JLabel("Correo:"));
        panel.add(txtCorreo);
        panel.add(new JLabel("Dirección:"));
        panel.add(txtDireccion);

        int opcion = JOptionPane.showConfirmDialog(vista, panel, "Nuevo proveedor",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (opcion != JOptionPane.OK_OPTION) {
            return;
        }
        String nombre = txtNombre.getText().trim();
        String telefono = txtTelefono.getText().trim();
        String correo = txtCorreo.getText().trim();
        if (Validador.campoVacio(nombre)) {
            aviso("El nombre del proveedor es obligatorio.");
            return;
        }
        if (!telefono.isEmpty() && !Validador.validarTelefono(telefono)) {
            aviso("El teléfono debe tener entre 8 y 15 dígitos (solo números).");
            return;
        }
        if (!correo.isEmpty() && !Validador.validarCorreo(correo)) {
            aviso("El correo electrónico no es válido.");
            return;
        }
        Proveedor nuevo = new Proveedor(0, nombre, telefono,
                correo, txtDireccion.getText().trim());
        proveedores.agregar(nuevo);
        vista.txtBuscarProveedor.setText("");
        Formato.recargarCombo(vista.cmbProveedor, proveedores.listar(), Proveedor::getId);
        Formato.seleccionarPorId(vista.cmbProveedor, nuevo.getId(), Proveedor::getId);
    }

    private void limpiarFormulario() {
        carrito.clear();
        vista.txtCantidad.setText("");
        vista.txtCosto.setText("");
        vista.txtFecha.setText(LocalDate.now().toString());
        refrescarDetalle();
    }

    // ------------------------------------------------------------------ auxiliares

    private void refrescarDetalle() {
        vista.modeloDetalle.setRowCount(0);
        double total = 0;
        for (ItemCompra item : carrito) {
            vista.modeloDetalle.addRow(new Object[]{
                item.producto.getCodigo(), item.producto.getNombre(), item.cantidad,
                Formato.dinero(item.costo), Formato.dinero(item.subtotal())
            });
            total += item.subtotal();
        }
        vista.lblTotal.setText("Total: " + Formato.dinero(total));
    }

    private void mostrarDatosProducto() {
        Producto p = (Producto) vista.cmbProducto.getSelectedItem();
        vista.txtExistencia.setText(p == null ? "" : String.valueOf(p.getExistencia()));
    }

    private void cargarHistorial() {
        vista.modeloHistorial.setRowCount(0);
        List<Compra> lista = comprasServicio.listar();
        for (int i = lista.size() - 1; i >= 0; i--) {
            Compra c = lista.get(i);
            vista.modeloHistorial.addRow(new Object[]{
                c.getId(), c.getFecha(), c.getProveedor(), Formato.dinero(c.getTotal())
            });
        }
    }

    /** Se llama cada vez que se muestra la pantalla. */
    public void refrescar() {
        String filtro = vista.txtBuscarProveedor.getText().trim();
        List<Proveedor> lista = filtro.isEmpty() ? proveedores.listar()
                : proveedores.buscarPorNombre(filtro);
        Formato.recargarCombo(vista.cmbProveedor, lista, Proveedor::getId);
        Formato.recargarCombo(vista.cmbProducto, inventario.listar(), Producto::getId);

        vista.txtFecha.setText(LocalDate.now().toString());
        mostrarDatosProducto();
        cargarHistorial();
    }


    private void aviso(String mensaje) {
        JOptionPane.showMessageDialog(vista, mensaje, "Datos incorrectos",
                JOptionPane.WARNING_MESSAGE);
    }
}
