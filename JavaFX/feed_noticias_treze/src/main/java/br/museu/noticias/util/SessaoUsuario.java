package br.museu.noticias.util;

import br.museu.noticias.model.Usuario;

/** Guarda o usuario logado enquanto o programa esta aberto (singleton). */
public final class SessaoUsuario {

    private static final SessaoUsuario INSTANCIA = new SessaoUsuario();

    private Usuario usuarioLogado;

    private SessaoUsuario() {
    }

    public static SessaoUsuario getInstancia() {
        return INSTANCIA;
    }

    public void iniciar(Usuario usuario) {
        this.usuarioLogado = usuario;
    }

    public void encerrar() {
        this.usuarioLogado = null;
    }

    public boolean isLogado() {
        return usuarioLogado != null;
    }

    public Usuario getUsuario() {
        return usuarioLogado;
    }

    public Usuario exigirLogado() {
        if (usuarioLogado == null) {
            throw new IllegalStateException("Nenhum usuário logado.");
        }
        return usuarioLogado;
    }
}