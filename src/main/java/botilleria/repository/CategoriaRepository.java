package botilleria.repository;

import botilleria.dao.CategoriaDAO;
import botilleria.model.Categoria;

import java.util.List;

public class CategoriaRepository {

    private final CategoriaDAO dao;

    public CategoriaRepository(CategoriaDAO dao) {
        this.dao = dao;
    }

    public List<Categoria> listar() {
        return dao.listar();
    }
}
