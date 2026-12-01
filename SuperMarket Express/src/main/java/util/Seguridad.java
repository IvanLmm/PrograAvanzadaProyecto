package util;

import dao.UsuarioDAO;
import modelo.Usuario;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

/**
 * Validación de acceso contra la tabla Usuarios.
 * La contraseña se compara por su hash SHA-256; nunca se guarda en texto.
 */
public class Seguridad {

    private final UsuarioDAO usuarioDAO = new UsuarioDAO();

    /** Devuelve el usuario si las credenciales son correctas; si no, null. */
    public Usuario autenticar(String usuario, String clave) {
        if (usuario == null || clave == null) {
            return null;
        }
        return usuarioDAO.autenticar(usuario.trim(), hash(clave));
    }

    public boolean verificarAcceso(String usuario, String clave) {
        return autenticar(usuario, clave) != null;
    }

    public boolean validarUsuario(String usuario) {

        return usuario != null && !usuario.trim().isEmpty();
    }

    public boolean validarClave(String clave) {

        return clave != null && clave.length() >= 6;
    }

    /** SHA-256 de la contraseña (UTF-8). Es el mismo valor que guarda el script de la base. */
    public static byte[] hash(String clave) {
        try {
            return MessageDigest.getInstance("SHA-256").digest(clave.getBytes(StandardCharsets.UTF_8));
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 no disponible", e);
        }
    }
}
