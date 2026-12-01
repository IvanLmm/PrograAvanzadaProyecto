package dao;

import modelo.Usuario;
import util.DatosException;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * Tabla Usuarios. La contraseña nunca se guarda en texto: se guarda su hash SHA-256.
 */
public class UsuarioDAO {

    /** Devuelve el usuario si el nombre y el hash coinciden y está activo; si no, null. */
    public Usuario autenticar(String nombreUsuario, byte[] claveHash) {
        String sql = "SELECT IdUsuario, NombreUsuario, Rol FROM Usuarios "
                + "WHERE NombreUsuario = ? AND ClaveHash = ? AND Activo = 1";
        try (PreparedStatement ps = Conexion.getConexion().prepareStatement(sql)) {
            ps.setString(1, nombreUsuario);
            ps.setBytes(2, claveHash);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new Usuario(rs.getInt("IdUsuario"), rs.getString("NombreUsuario"),
                            "", rs.getString("Rol"));
                }
                return null;
            }
        } catch (SQLException e) {
            throw DatosException.desde("No se pudo validar el usuario", e);
        }
    }

    public void crear(Usuario usuario, byte[] claveHash) {
        String sql = "INSERT INTO Usuarios (NombreUsuario, ClaveHash, Rol) VALUES (?, ?, ?)";
        try (PreparedStatement ps = Conexion.getConexion()
                .prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, usuario.getUsuario());
            ps.setBytes(2, claveHash);
            ps.setString(3, usuario.getRol());
            ps.executeUpdate();
            usuario.setId(Sql.idGenerado(ps));
        } catch (SQLException e) {
            throw DatosException.desde("No se pudo guardar el usuario", e);
        }
    }
}
