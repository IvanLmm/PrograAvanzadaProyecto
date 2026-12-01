package dao;

import modelo.Categoria;
import util.DatosException;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/**
 * CRUD de la tabla Categorias.
 */
public class CategoriaDAO {

    public void crear(Categoria categoria) {
        String sql = "INSERT INTO Categorias (Nombre, Descripcion) VALUES (?, ?)";
        try (PreparedStatement ps = Conexion.getConexion()
                .prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, categoria.getNombre());
            ps.setString(2, Sql.texto(categoria.getDescripcion()));
            ps.executeUpdate();
            categoria.setId(Sql.idGenerado(ps));
        } catch (SQLException e) {
            throw DatosException.desde("No se pudo guardar la categoría", e);
        }
    }

    public List<Categoria> listar() {
        String sql = "SELECT IdCategoria, Nombre, Descripcion FROM Categorias ORDER BY IdCategoria";
        List<Categoria> lista = new ArrayList<>();
        try (PreparedStatement ps = Conexion.getConexion().prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(new Categoria(rs.getInt("IdCategoria"),
                        rs.getString("Nombre"), rs.getString("Descripcion")));
            }
        } catch (SQLException e) {
            throw DatosException.desde("No se pudieron leer las categorías", e);
        }
        return lista;
    }

    public boolean existePorNombre(String nombre) {
        String sql = "SELECT 1 FROM Categorias WHERE LOWER(Nombre) = LOWER(?)";
        try (PreparedStatement ps = Conexion.getConexion().prepareStatement(sql)) {
            ps.setString(1, nombre.trim());
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            throw DatosException.desde("No se pudo consultar la categoría", e);
        }
    }
}
