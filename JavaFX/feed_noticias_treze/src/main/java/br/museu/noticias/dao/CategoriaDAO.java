package br.museu.noticias.dao;

import br.museu.noticias.model.Categoria;

import java.util.List;
import java.util.Optional;

public interface CategoriaDAO extends GenericDAO<Categoria> {

    List<Categoria> listarAtivas();   // para ComboBox e filtro do feed

    Optional<Categoria> buscarPorNome(String nome);

    void alterarAtiva(int id, boolean ativa);
}