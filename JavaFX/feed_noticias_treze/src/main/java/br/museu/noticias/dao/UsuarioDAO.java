package br.museu.noticias.dao;

import br.museu.noticias.model.Perfil;
import br.museu.noticias.model.Usuario;

import java.util.Optional;

public interface UsuarioDAO extends GenericDAO<Usuario> {

    /** Usado no login: o Usuario retornado inclui o hash da senha. */
    Optional<Usuario> buscarPorEmail(String email);

    boolean existeEmail(String email);

    void alterarAtivo(int id, boolean ativo);

    /** Troca so o hash. O atualizar() nunca mexe na senha. */
    void atualizarSenha(int id, String novoHash);

    int contarPorPerfil(Perfil perfil);   // para criar o admin inicial

    /** Bytes da foto, ou Optional.empty() se o usuario nao tiver. */
    Optional<byte[]> buscarFoto(int id);

    /** Grava a foto; null remove. */
    void atualizarFoto(int id, byte[] foto);

    void atualizarBiografia(int id, String biografia);
}