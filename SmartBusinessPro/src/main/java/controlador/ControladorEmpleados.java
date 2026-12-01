package controlador;

import modelo.Empleado;
import servicios.EmpleadoServicio;
import util.Formato;
import util.Validador;
import vista.PanelEmpleados;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JOptionPane;

/**
 * Controlador de la pantalla de empleados.
 * @author HP1
 */
public class ControladorEmpleados implements ActionListener {

    private final PanelEmpleados vista;
    private final EmpleadoServicio empleadoServicio;

    public ControladorEmpleados(PanelEmpleados vista, EmpleadoServicio empleadoServicio) {
        this.vista = vista;
        this.empleadoServicio = empleadoServicio;
        inicializarEventos();
        listarEmpleados();
    }

    private void inicializarEventos() {
        this.vista.btnRegistrar.addActionListener(this);
        this.vista.btnModificar.addActionListener(this);
        this.vista.btnCambiarEstado.addActionListener(this);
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
        if (origen == vista.btnRegistrar) {
            registrarEmpleado();
        } else if (origen == vista.btnModificar) {
            modificarEmpleado();
        } else if (origen == vista.btnCambiarEstado) {
            activarDesactivarEmpleado();
        } else if (origen == vista.btnNuevo) {
            limpiar();
        } else if (origen == vista.btnBuscar || origen == vista.txtBuscar) {
            buscarEmpleado();
        } else if (origen == vista.btnVerTodo) {
            vista.txtBuscar.setText("");
            listarEmpleados();
        }
    }

    private void registrarEmpleado() {
        Empleado empleado = leerFormulario(0);
        if (empleado == null) {
            return;
        }
        empleadoServicio.agregar(empleado);
        JOptionPane.showMessageDialog(vista,
                "Empleado registrado.");

        listarEmpleados();
        limpiar();
    }

    private void modificarEmpleado() {
        int id = idSeleccionado();
        if (id < 0) {
            aviso("Seleccione de la tabla el empleado que desea modificar.");
            return;
        }
        Empleado empleado = leerFormulario(id);
        if (empleado == null) {
            return;
        }
        empleadoServicio.actualizar(empleado);
        JOptionPane.showMessageDialog(vista, "Empleado modificado correctamente.");
        listarEmpleados();
        limpiar();
    }

    private void activarDesactivarEmpleado() {
        int id = idSeleccionado();
        if (id < 0) {
            aviso("Seleccione de la tabla el empleado.");
            return;
        }
        boolean activo = empleadoServicio.cambiarEstado(id);
        JOptionPane.showMessageDialog(vista,
                activo ? "El empleado ha sido activado."
                       : "El empleado ha sido desactivado y ya no aparecerá al registrar ventas.");
        listarEmpleados();
        limpiar();
    }

    private void buscarEmpleado() {
        String filtro = vista.txtBuscar.getText().trim().toLowerCase();
        if (filtro.isEmpty()) {
            listarEmpleados();
            return;
        }
        List<Empleado> resultado = new ArrayList<>();
        for (Empleado emp : empleadoServicio.listar()) {
            if (emp.getNombre().toLowerCase().contains(filtro)
                    || emp.getIdentidad().toLowerCase().contains(filtro)
                    || emp.getCargo().toLowerCase().contains(filtro)) {
                resultado.add(emp);
            }
        }
        llenarTabla(resultado);
        if (resultado.isEmpty()) {
            JOptionPane.showMessageDialog(vista, "No se encontraron empleados.");
        }
    }

    /** Lee y valida el formulario. Devuelve null (y avisa) si hay algún dato incorrecto. */
    private Empleado leerFormulario(int id) {
        String identidad = vista.txtIdentidad.getText().trim();
        String nombre = vista.txtNombre.getText().trim();
        String telefono = vista.txtTelefono.getText().trim();
        String textoSalario = vista.txtSalario.getText().trim();

        if (Validador.campoVacio(identidad)) {
            aviso("La identidad es obligatoria.");
            return null;
        }
        if (!identidad.matches("[0-9-]+")) {
            aviso("La identidad solo puede contener números y guiones.");
            return null;
        }
        if (Validador.campoVacio(nombre)) {
            aviso("El nombre es obligatorio.");
            return null;
        }
        if (vista.cmbCargo.getSelectedIndex() <= 0) {
            aviso("Seleccione un cargo.");
            return null;
        }
        if (!telefono.isEmpty() && !Validador.validarTelefono(telefono)) {
            aviso("El teléfono debe tener entre 8 y 15 dígitos (solo números).");
            return null;
        }
        if (!Formato.decimalValido(textoSalario)
                || !Validador.validarPrecio(Formato.aDecimal(textoSalario))) {
            aviso("Ingrese un salario válido (número, use punto para los decimales).");
            return null;
        }
        for (Empleado otro : empleadoServicio.listar()) {
            if (otro.getId() != id && otro.getIdentidad().equals(identidad)) {
                aviso("Ya existe un empleado con esa identidad.");
                return null;
            }
        }
        return new Empleado(id, identidad, nombre, telefono,
                (String) vista.cmbCargo.getSelectedItem(), Formato.aDecimal(textoSalario));
    }

    private void limpiar() {
        vista.tabla.clearSelection();
        vista.txtIdentidad.setText("");
        vista.txtNombre.setText("");
        vista.txtTelefono.setText("");
        vista.txtSalario.setText("");
        vista.cmbCargo.setSelectedIndex(0);
        vista.txtIdentidad.requestFocus();
    }

    private void cargarSeleccion() {
        int id = idSeleccionado();
        if (id < 0) {
            return;
        }
        Empleado emp = empleadoServicio.buscar(id);
        if (emp == null) {
            return;
        }
        vista.txtIdentidad.setText(emp.getIdentidad());
        vista.txtNombre.setText(emp.getNombre());
        vista.txtTelefono.setText(emp.getTelefono());
        vista.txtSalario.setText(String.valueOf(emp.getSalario()));
        vista.cmbCargo.setSelectedItem(emp.getCargo());
    }

    public void listarEmpleados() {
        llenarTabla(empleadoServicio.listar());
    }

    private void llenarTabla(List<Empleado> empleados) {
        vista.modelo.setRowCount(0);
        for (Empleado emp : empleados) {
            vista.modelo.addRow(new Object[]{
                emp.getId(), emp.getIdentidad(), emp.getNombre(), emp.getTelefono(),
                emp.getCargo(), Formato.dinero(emp.getSalario()),
                emp.isActivo() ? "Activo" : "Inactivo"
            });
        }
    }

    /** Se llama cada vez que se muestra la pantalla. */
    public void refrescar() {
        if (vista.txtBuscar.getText().trim().isEmpty()) {
            listarEmpleados();
        } else {
            buscarEmpleado();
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
