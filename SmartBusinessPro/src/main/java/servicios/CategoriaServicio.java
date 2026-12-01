package servicios;

import dao.CategoriaDAO;
import modelo.Categoria;
import java.util.List;

/**
 * Servicio de categorías de productos (tabla Categorias).
 */
public class CategoriaServicio {

    private final CategoriaDAO dao = new CategoriaDAO();

    /** Guarda la categoría; la base de datos le asigna su Id. */
    public void agregar(Categoria categoria) {
        dao.crear(categoria);
    }

    public List<Categoria> listar() {
        return dao.listar();
    }

    public boolean existe(String nombre) {
        return dao.existePorNombre(nombre);
    }
}
