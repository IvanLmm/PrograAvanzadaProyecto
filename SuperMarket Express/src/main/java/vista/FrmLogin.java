package vista;

import modelo.Usuario;
import util.DatosException;
import util.Seguridad;
import javax.swing.*;
import java.awt.*;

/**
 * Pantalla de inicio de sesión (Usuario / Seguridad).
 */
public class FrmLogin extends JFrame {

    public JTextField txtUsuario;
    public JPasswordField txtClave;
    public JButton btnIngresar, btnSalir;

    private final Seguridad seguridad = new Seguridad();

    public FrmLogin() {
        initComponents();
    }

    private void initComponents() {
        setTitle("SuperMarket Express - Inicio de sesión");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(400, 300);
        setLocationRelativeTo(null);
        setResizable(false);

        JLabel lblTitulo = new JLabel("SuperMarket Express", SwingConstants.CENTER);
        lblTitulo.setFont(new Font("SansSerif", Font.BOLD, 24));
        JLabel lblSub = new JLabel("Iniciar sesión", SwingConstants.CENTER);
        JPanel encabezado = new JPanel(new GridLayout(2, 1, 0, 4));
        encabezado.setBorder(BorderFactory.createEmptyBorder(20, 0, 5, 0));
        encabezado.add(lblTitulo);
        encabezado.add(lblSub);

        txtUsuario = new JTextField(15);
        txtClave = new JPasswordField(15);

        JPanel form = new JPanel(new GridBagLayout());
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(8, 8, 8, 8);
        g.anchor = GridBagConstraints.WEST;

        g.gridx = 0; g.gridy = 0; form.add(new JLabel("Usuario:"), g);
        g.gridx = 1; form.add(txtUsuario, g);
        g.gridx = 0; g.gridy = 1; form.add(new JLabel("Contraseña:"), g);
        g.gridx = 1; form.add(txtClave, g);

        btnIngresar = new JButton("Ingresar");
        btnSalir = new JButton("Salir");
        JPanel botones = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 10));
        botones.add(btnIngresar);
        botones.add(btnSalir);

        add(encabezado, BorderLayout.NORTH);
        add(form, BorderLayout.CENTER);
        add(botones, BorderLayout.SOUTH);

        getRootPane().setDefaultButton(btnIngresar);
        btnIngresar.addActionListener(e -> ingresar());
        btnSalir.addActionListener(e -> System.exit(0));
    }

    private void ingresar() {
        String usuario = txtUsuario.getText().trim();
        String clave = new String(txtClave.getPassword());

        if (!seguridad.validarUsuario(usuario)) {
            JOptionPane.showMessageDialog(this, "Ingrese su usuario.",
                    "Datos incompletos", JOptionPane.WARNING_MESSAGE);
            txtUsuario.requestFocus();
            return;
        }
        if (!seguridad.validarClave(clave)) {
            JOptionPane.showMessageDialog(this,
                    "La contraseña debe tener al menos 6 caracteres.",
                    "Datos incompletos", JOptionPane.WARNING_MESSAGE);
            txtClave.requestFocus();
            return;
        }
        Usuario sesion;
        try {
            sesion = seguridad.autenticar(usuario, clave);
        } catch (DatosException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(),
                    "No se pudo validar el acceso", JOptionPane.ERROR_MESSAGE);
            return;
        }
        if (sesion == null) {
            JOptionPane.showMessageDialog(this, "Usuario o contraseña incorrectos.",
                    "Acceso denegado", JOptionPane.ERROR_MESSAGE);
            txtClave.setText("");
            txtClave.requestFocus();
            return;
        }

        FrmPrincipal principal = new FrmPrincipal(sesion);
        principal.setLocationRelativeTo(null);
        principal.setVisible(true);
        dispose();
    }

    // Solo para previsualizar esta pantalla. El programa se inicia desde SmartBusinessPro.
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new FrmLogin().setVisible(true));
    }
}
