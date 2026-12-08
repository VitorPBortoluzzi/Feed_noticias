package br.museu.noticias.service;

import br.museu.noticias.dao.UsuarioDAO;
import br.museu.noticias.dao.jdbc.UsuarioDAOJdbc;
import br.museu.noticias.model.Perfil;
import br.museu.noticias.model.Usuario;
import br.museu.noticias.util.SenhaUtil;
import br.museu.noticias.util.SessaoUsuario;

import java.util.List;

public class UsuarioService {

    private final UsuarioDAO usuarioDao;

    public UsuarioService() {
        this(new UsuarioDAOJdbc());
    }

    public UsuarioService(UsuarioDAO usuarioDao) {
        this.usuarioDao = usuarioDao;
    }

    // ---------- Somente administrador ----------

    public List<Usuario> listar() {
        exigirAdmin();
        return usuarioDao.listar();
    }

    /** Admin cria usuario com qualquer perfil. */
    public Usuario criar(String nome, String email, String senha, Perfil perfil) {
        exigirAdmin();
        SenhaUtil.validar(senha);
        if (usuarioDao.existeEmail(email)) {
            throw new NegocioException("Já existe um usuário com este e-mail.");
        }
        Usuario novo = new Usuario(nome, email, SenhaUtil.hash(senha), perfil);
        usuarioDao.salvar(novo);
        return novo;
    }

    /** Admin altera nome, e-mail e perfil de qualquer usuario. */
    public void atualizarPorAdmin(Usuario usuario, String nome, String email, Perfil perfil) {
        exigirAdmin();
        Usuario logado = SessaoUsuario.getInstancia().exigirLogado();

        if (logado.getId().equals(usuario.getId()) && perfil != Perfil.ADMINISTRADOR) {
            throw new NegocioException("Você não pode remover o seu próprio perfil de administrador.");
        }
        validarEmailDisponivel(usuario, email);
        usuario.setNome(nome);
        usuario.setEmail(email);
        usuario.setPerfil(perfil);
        usuarioDao.atualizar(usuario);
    }

    public void alterarAtivo(Usuario alvo, boolean ativo) {
        exigirAdmin();
        Usuario logado = SessaoUsuario.getInstancia().exigirLogado();
        if (logado.getId().equals(alvo.getId()) && !ativo) {
            throw new NegocioException("Você não pode desativar a própria conta.");
        }
        usuarioDao.alterarAtivo(alvo.getId(), ativo);
        alvo.setAtivo(ativo);
    }

    // ---------- Qualquer usuario logado (so os proprios dados) ----------

    /** Edita nome e e-mail do usuario logado. Perfil nunca muda por aqui. */
    public void atualizarMeusDados(String nome, String email) {
        Usuario logado = SessaoUsuario.getInstancia().exigirLogado();
        validarEmailDisponivel(logado, email);
        logado.setNome(nome);
        logado.setEmail(email);
        usuarioDao.atualizar(logado);   // o UPDATE grava o perfil atual, que nao foi alterado
    }

    public void alterarMinhaSenha(String senhaAtual, String novaSenha) {
        Usuario logado = SessaoUsuario.getInstancia().exigirLogado();
        if (!SenhaUtil.verificar(senhaAtual, logado.getSenhaHash())) {
            throw new NegocioException("A senha atual está incorreta.");
        }
        SenhaUtil.validar(novaSenha);
        String novoHash = SenhaUtil.hash(novaSenha);
        usuarioDao.atualizarSenha(logado.getId(), novoHash);
        logado.setSenhaHash(novoHash);
    }

    // ---------- auxiliares ----------

    private void exigirAdmin() {
        Usuario logado = SessaoUsuario.getInstancia().exigirLogado();
        if (!logado.podeGerenciarUsuarios()) {
            throw new NegocioException("Apenas administradores podem executar esta ação.");
        }
    }

    /** Garante que o e-mail novo nao pertence a OUTRO usuario. */
    private void validarEmailDisponivel(Usuario usuario, String novoEmail) {
        if (novoEmail == null) {
            throw new IllegalArgumentException("E-mail inválido.");
        }
        String normalizado = novoEmail.trim().toLowerCase();
        boolean mudou = !normalizado.equals(usuario.getEmail());
        if (mudou && usuarioDao.existeEmail(normalizado)) {
            throw new NegocioException("Já existe um usuário com este e-mail.");
        }
    }
}