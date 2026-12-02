package br.museu.noticias.dao;

import br.museu.noticias.model.Midia;

import java.util.List;

public interface MidiaDAO {

    void salvar(Midia midia);                    // exige idNoticia preenchido

    void excluir(int id);

    List<Midia> listarPorNoticia(int idNoticia); // ordenadas por tipo e ordem

    void excluirPorNoticia(int idNoticia);
}