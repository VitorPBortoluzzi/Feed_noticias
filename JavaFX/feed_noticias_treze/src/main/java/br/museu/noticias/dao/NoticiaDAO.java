package br.museu.noticias.dao;

import br.museu.noticias.model.Noticia;

import java.util.List;

public interface NoticiaDAO extends GenericDAO<Noticia> {

    /**
     * Feed: somente PUBLICADAS, destaques primeiro, depois da mais recente para a mais antiga.
     * @param categoriaId filtro opcional (null = todas)
     * @param palavraChave busca opcional em titulo/resumo/texto (null ou vazio = sem busca)
     */
    List<Noticia> listarFeed(Integer categoriaId, String palavraChave);

    /** Gestao do editor: todas as situacoes, so as dele. */
    List<Noticia> listarPorAutor(int idAutor);

    /** Grava situacao, destaque e data_publicacao conforme o estado atual do objeto. */
    void atualizarSituacao(Noticia noticia);
}