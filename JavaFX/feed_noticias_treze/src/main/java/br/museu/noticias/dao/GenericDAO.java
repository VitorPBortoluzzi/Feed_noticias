package br.museu.noticias.dao;

import br.museu.noticias.model.Entidade;

import java.util.List;
import java.util.Optional;

public interface GenericDAO<T extends Entidade> {

    /** INSERT. Preenche o id gerado no proprio objeto. */
    void salvar(T obj);

    /** UPDATE pelo id do objeto. */
    void atualizar(T obj);

    Optional<T> buscarPorId(int id);

    List<T> listar();
}