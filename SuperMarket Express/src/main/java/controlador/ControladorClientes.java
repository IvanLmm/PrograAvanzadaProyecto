package controlador;

import modelo.Cliente;
import servicios.ClienteServicio;
import util.Validador;
import vista.PanelClientes;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JOptionPane;

/**
 * Controlador de la pantalla de clientes.
 * @author HP1
 */
public class ControladorClientes implements ActionListener {

    private final PanelClientes vista;
    private final ClienteServicio clienteServicio;

    public ControladorClientes(PanelClientes vista, ClienteServicio clienteServicio) {
        this.vista = vista;
        this.clienteServicio = clienteServicio;
        inicializarEventos();
        listarClientes();
    }

    private void inicializarEventos() {
        this.vista.btnGuardar.addActionListener(this);
        this.vista.btnEditar.addActionListener(this);
        this.vista.btnEliminar.addActionListener(this);
        this.vista.btnNuevo.addActionListener(this);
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
        if (origen == vista.btnGuardar) {
            guardarCliente();
        } else if (origen == vista.btnEditar) {
            editarCliente();
        } else if (origen == vista.btnEliminar) {
            eliminarCliente();
        } else if (origen == vista.btnNuevo) {
            limpiar();
        } else if (origen == vista.btnBuscar || origen == vista.txtBuscar) {
            buscarCliente();
        } else if (origen == vista.btnVerTodo) {
            vista.txtBuscar.setText("");
            listarClientes();
        }
    }

    private void guardarCliente() {
        Cliente cliente = leerFormulario(0);
        if (cliente == null) {
            return;
        }
        clienteServicio.agregar(cliente);
        JOptionPane.showMessageDialog(vista,
                "Cliente guardado correctamente.");
        listarClientes();
        limpiar();
    }

    private void editarCliente() {
        int id = idSeleccionado();
        if (id < 0) {
            aviso("Seleccione de la tabla el cliente que desea editar.");
            return;
        }
        Cliente cliente = leerFormulario(id);
        if (cliente == null) {
            return;
        }
        clienteServicio.actualizar(cliente);
        JOptionPane.showMessageDialog(vista, "Cliente actualizado correctamente.");
        listarClientes();
        limpiar();
    }

    private void eliminarCliente() {
        int id = idSeleccionado();
        if (id < 0) {
            aviso("Seleccione de la tabla el cliente que desea eliminar.");
            return;
        }
        Cliente cliente = clienteServicio.buscar(id);
        String nombre = cliente != null ? cliente.getNombre() : "";
        int opcion = JOptionPane.showConfirmDialog(vista,
                "¿Desea eliminar al cliente \"" + nombre + "\"?",
                "Confirmar eliminación", JOptionPane.YES_NO_OPTION);
        if (opcion != JOptionPane.YES_OPTION) {
            return;
        }
        clienteServicio.eliminar(id);
        listarClientes();
        limpiar();
    }

    private void buscarCliente() {
        String filtro = vista.txtBuscar.getText().trim().toLowerCase();
        if (filtro.isEmpty()) {
            listarClientes();
            return;
        }
        List<Cliente> resultado = new ArrayList<>();
        for (Cliente c : clienteServicio.listar()) {
            if (c.getNombre().toLowerCase().contains(filtro)
                    || c.getTelefono().toLowerCase().contains(filtro)
                    || c.getCorreo().toLowerCase().contains(filtro)) {
                resultado.add(c);
            }
        }
        llenarTabla(resultado);
        if (resultado.isEmpty()) {
            JOptionPane.showMessageDialog(vista, "No se encontraron clientes.");
        }
    }

    /** Lee y valida el formulario. Devuelve null (y avisa) si hay algún dato incorrecto. */
    private Cliente leerFormulario(int id) {
        String nombre = vista.txtNombre.getText().trim();
        String telefono = vista.txtTelefono.getText().trim();
        String correo = vista.txtCorreo.getText().trim();
        String direccion = vista.txtDireccion.getText().trim();

        if (Validador.campoVacio(nombre)) {
            aviso("El nombre es obligatorio.");
            return null;
        }
        if (!telefono.isEmpty() && !Validador.validarTelefono(telefono)) {
            aviso("El teléfono debe tener entre 8 y 15 dígitos (solo números).");
            return null;
        }
        if (!correo.isEmpty() && !Validador.validarCorreo(correo)) {
            aviso("El correo electrónico no es válido.");
            return null;
        }
        return new Cliente(id, nombre, telefono, correo, direccion);
    }

    private void limpiar() {
        vista.tabla.clearSelection();
        vista.txtNombre.setText("");
        vista.txtTelefono.setText("");
        vista.txtCorreo.setText("");
        vista.txtDireccion.setText("");
        vista.txtNombre.requestFocus();
    }

    private void cargarSeleccion() {
        int id = idSeleccionado();
        if (id < 0) {
            return;
        }
        Cliente c = clienteServicio.buscar(id);
        if (c == null) {
            return;
        }
        vista.txtNombre.setText(c.getNombre());
        vista.txtTelefono.setText(c.getTelefono());
        vista.txtCorreo.setText(c.getCorreo());
        vista.txtDireccion.setText(c.getDireccion());
    }

    public void listarClientes() {
        llenarTabla(clienteServicio.listar());
    }

    private void llenarTabla(List<Cliente> clientes) {
        vista.modelo.setRowCount(0);
        for (Cliente c : clientes) {
            vista.modelo.addRow(new Object[]{
                c.getId(), c.getNombre(), c.getTelefono(), c.getCorreo(), c.getDireccion()
            });
        }
    }

    /** Se llama cada vez que se muestra la pantalla. */
    public void refrescar() {
        if (vista.txtBuscar.getText().trim().isEmpty()) {
            listarClientes();
        } else {
            buscarCliente();
        }
    }

    private int idSeleccionado() {
        int fila = vista.tabla.getSelectedRow();
        if (fila < 0) {
            return -1;
        }
        return (Integer) vista.modelo.getValueAt(fila, 0);
    }

    private void aviso(String mensaje) {
        JOptionPane.showMessageDialog(vista, mensaje, "Datos incorrectos",
                JOptionPane.WARNING_MESSAGE);
    }
}
