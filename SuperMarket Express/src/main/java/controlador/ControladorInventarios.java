package controlador;

import modelo.Categoria;
import modelo.Producto;
import servicios.CategoriaServicio;
import servicios.InventarioServicio;
import util.Formato;
import util.GeneradorCodigo;
import util.Validador;
import vista.PanelInventario;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;

/**
 * Controlador de la pantalla de inventario.
 * @author HP1
 */
public class ControladorInventarios implements ActionListener {

    private final PanelInventario vista;
    private final InventarioServicio inventario;
    private final CategoriaServicio categorias;

    public ControladorInventarios(PanelInventario vista,
            InventarioServicio inventario, CategoriaServicio categorias) {
        this.vista = vista;
        this.inventario = inventario;
        this.categorias = categorias;
        inicializarEventos();
        cargarCategorias();
        nuevoProducto();
        cargarTablaInventario();
    }

    private void inicializarEventos() {
        this.vista.btnAgregar.addActionListener(this);
        this.vista.btnActualizar.addActionListener(this);
        this.vista.btnEliminar.addActionListener(this);
        this.vista.btnNuevo.addActionListener(this);
        this.vista.btnNuevaCategoria.addActionListener(this);
        this.vista.btnBuscar.addActionListener(this);
        this.vista.txtBuscar.addActionListener(this);
        this.vista.btnVerTodo.addActionListener(this);
        this.vista.tabla.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                cargarSeleccion();
            }
        });
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        Object origen = e.getSource();
        if (origen == vista.btnAgregar) {
            agregarProducto();
        } else if (origen == vista.btnActualizar) {
            actualizarProducto();
        } else if (origen == vista.btnEliminar) {
            eliminarProducto();
        } else if (origen == vista.btnNuevo) {
            nuevoProducto();
        } else if (origen == vista.btnNuevaCategoria) {
            nuevaCategoria();
        } else if (origen == vista.btnBuscar || origen == vista.txtBuscar) {
            buscarProducto();
        } else if (origen == vista.btnVerTodo) {
            vista.txtBuscar.setText("");
            cargarTablaInventario();
        }
    }

    // ------------------------------------------------------------------ acciones

    private void agregarProducto() {
        Producto producto = leerFormulario(0);
        if (producto == null) {
            return;
        }
        inventario.agregar(producto);
        JOptionPane.showMessageDialog(vista,
                "El producto ha sido agregado al inventario.");

        cargarTablaInventario();
        nuevoProducto();
    }

    private void actualizarProducto() {
        int id = idSeleccionado();
        if (id < 0) {
            aviso("Seleccione de la tabla el producto que desea actualizar.");
            return;
        }
        Producto producto = leerFormulario(id);
        if (producto == null) {
            return;
        }
        inventario.actualizar(producto);
        JOptionPane.showMessageDialog(vista, "El producto ha sido actualizado.");

        cargarTablaInventario();
        nuevoProducto();
    }

    private void eliminarProducto() {
        int id = idSeleccionado();
        if (id < 0) {
            aviso("Seleccione de la tabla el producto que desea eliminar.");
            return;
        }
        Producto producto = inventario.buscar(id);
        String nombre = producto != null ? producto.getNombre() : "";
        int opcion = JOptionPane.showConfirmDialog(vista,
                "¿Desea eliminar el producto \"" + nombre + "\"?",
                "Confirmar eliminación", JOptionPane.YES_NO_OPTION);
        if (opcion != JOptionPane.YES_OPTION) {
            return;
        }
        inventario.eliminar(id);
        cargarTablaInventario();
        nuevoProducto();
    }

    private void buscarProducto() {
        String filtro = vista.txtBuscar.getText().trim().toLowerCase();
        if (filtro.isEmpty()) {
            cargarTablaInventario();
            return;
        }
        List<Producto> resultado = new ArrayList<>();
        for (Producto p : inventario.listar()) {
            if (p.getCodigo().toLowerCase().contains(filtro)
                    || p.getNombre().toLowerCase().contains(filtro)
                    || p.getCategoria().toLowerCase().contains(filtro)) {
                resultado.add(p);
            }
        }
        llenarTabla(resultado);
        if (resultado.isEmpty()) {
            JOptionPane.showMessageDialog(vista, "No se encontraron productos.");
        }
    }

    private void nuevaCategoria() {
        JTextField txtNombre = new JTextField(15);
        JTextField txtDescripcion = new JTextField(15);
        JPanel panel = new JPanel(new GridLayout(2, 2, 5, 5));
        panel.add(new JLabel("Nombre:"));
        panel.add(txtNombre);
        panel.add(new JLabel("Descripción:"));
        panel.add(txtDescripcion);

        int opcion = JOptionPane.showConfirmDialog(vista, panel, "Nueva categoría",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (opcion != JOptionPane.OK_OPTION) {
            return;
        }
        String nombre = txtNombre.getText().trim();
        if (Validador.campoVacio(nombre)) {
            aviso("El nombre de la categoría es obligatorio.");
            return;
        }
        if (categorias.existe(nombre)) {
            aviso("Ya existe una categoría con ese nombre.");
            return;
        }
        Categoria nueva = new Categoria(0, nombre,
                txtDescripcion.getText().trim());
        categorias.agregar(nueva);
        cargarCategorias();
        Formato.seleccionarPorId(vista.cmbCategoria, nueva.getId(), Categoria::getId);
    }

    // ------------------------------------------------------------------ formulario

    /** Lee y valida el formulario. Devuelve null (y avisa) si hay algún dato incorrecto. */
    private Producto leerFormulario(int id) {
        String codigo = vista.txtCodigo.getText().trim();
        String nombre = vista.txtNombre.getText().trim();
        String textoPrecio = vista.txtPrecio.getText().trim();
        String textoExistencia = vista.txtExistencia.getText().trim();
        Categoria categoria = (Categoria) vista.cmbCategoria.getSelectedItem();

        if (Validador.campoVacio(codigo)) {
            aviso("El código es obligatorio.");
            return null;
        }
        if (Validador.campoVacio(nombre)) {
            aviso("El nombre es obligatorio.");
            return null;
        }
        if (categoria == null) {
            aviso("Seleccione una categoría.");
            return null;
        }
        if (!Formato.decimalValido(textoPrecio)
                || !Validador.validarPrecio(Formato.aDecimal(textoPrecio))) {
            aviso("Ingrese un precio válido (número, use punto para los decimales).");
            return null;
        }
        if (!Validador.validarEntero(textoExistencia)
                || Integer.parseInt(textoExistencia) < 0) {
            aviso("La existencia debe ser un número entero mayor o igual a cero.");
            return null;
        }
        for (Producto otro : inventario.listar()) {
            if (otro.getId() != id && otro.getCodigo().equalsIgnoreCase(codigo)) {
                aviso("Ya existe un producto con el código " + codigo + ".");
                return null;
            }
        }
        return new Producto(id, codigo, nombre, categoria.getNombre(),
                Formato.aDecimal(textoPrecio), Integer.parseInt(textoExistencia));
    }

    private void nuevoProducto() {
        vista.tabla.clearSelection();
        vista.txtCodigo.setText(generarCodigoUnico());
        vista.txtNombre.setText("");
        vista.txtPrecio.setText("");
        vista.txtExistencia.setText("");
        if (vista.cmbCategoria.getItemCount() > 0) {
            vista.cmbCategoria.setSelectedIndex(0);
        }
        vista.txtNombre.requestFocus();
    }

    private void cargarSeleccion() {
        int id = idSeleccionado();
        if (id < 0) {
            return;
        }
        Producto p = inventario.buscar(id);
        if (p == null) {
            return;
        }
        vista.txtCodigo.setText(p.getCodigo());
        vista.txtNombre.setText(p.getNombre());
        vista.txtPrecio.setText(String.valueOf(p.getPrecio()));
        vista.txtExistencia.setText(String.valueOf(p.getExistencia()));
        for (int i = 0; i < vista.cmbCategoria.getItemCount(); i++) {
            if (vista.cmbCategoria.getItemAt(i).getNombre().equalsIgnoreCase(p.getCategoria())) {
                vista.cmbCategoria.setSelectedIndex(i);
                break;
            }
        }
    }

    // ------------------------------------------------------------------ datos

    public void cargarTablaInventario() {
        llenarTabla(inventario.listar());
    }

    private void llenarTabla(List<Producto> productos) {
        vista.modelo.setRowCount(0);
        for (Producto p : productos) {
            vista.modelo.addRow(new Object[]{
                p.getId(), p.getCodigo(), p.getNombre(), p.getCategoria(),
                Formato.dinero(p.getPrecio()), p.getExistencia()
            });
        }
    }

    private void cargarCategorias() {
        Formato.recargarCombo(vista.cmbCategoria, categorias.listar(), Categoria::getId);
    }

    /** Se llama cada vez que se muestra la pantalla. */
    public void refrescar() {
        cargarCategorias();
        if (vista.txtBuscar.getText().trim().isEmpty()) {
            cargarTablaInventario();
        } else {
            buscarProducto();
        }
    }

    private int idSeleccionado() {
        int fila = vista.tabla.getSelectedRow();
        if (fila < 0) {
            return -1;
        }
        return (Integer) vista.modelo.getValueAt(fila, 0);
    }

    private int siguienteId() {
        int max = 0;
        for (Producto p : inventario.listar()) {
            max = Math.max(max, p.getId());
        }
        return max + 1;
    }

    private String generarCodigoUnico() {
        for (int intento = 0; intento < 100; intento++) {
            String codigo = GeneradorCodigo.generarCodigoProducto();
            boolean existe = false;
            for (Producto p : inventario.listar()) {
                if (p.getCodigo().equalsIgnoreCase(codigo)) {
                    existe = true;
                    break;
                }
            }
            if (!existe) {
                return codigo;
            }
        }
        return GeneradorCodigo.generarCodigo("PRO") + "-" + siguienteId();
    }

    private void aviso(String mensaje) {
        JOptionPane.showMessageDialog(vista, mensaje, "Datos incorrectos",
                JOptionPane.WARNING_MESSAGE);
    }
}
