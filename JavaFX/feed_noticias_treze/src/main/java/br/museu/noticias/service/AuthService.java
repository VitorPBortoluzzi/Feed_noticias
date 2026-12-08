package br.museu.noticias.service;

import br.museu.noticias.dao.UsuarioDAO;
import br.museu.noticias.dao.jdbc.UsuarioDAOJdbc;
import br.museu.noticias.model.Perfil;
import br.museu.noticias.model.Usuario;
import br.museu.noticias.util.SenhaUtil;
import br.museu.noticias.util.SessaoUsuario;

public class AuthService {

    private final UsuarioDAO usuarioDao;

    public AuthService() {
        this(new UsuarioDAOJdbc());
    }

    public AuthService(UsuarioDAO usuarioDao) {
        this.usuarioDao = usuarioDao;
    }

    /** Valida credenciais, abre a sessao e devolve o usuario. */
    public Usuario login(String email, String senha) {
        if (email == null || email.isBlank() || senha == null || senha.isEmpty()) {
            throw new NegocioException("Informe e-mail e senha.");
        }
        Usuario usuario = usuarioDao.buscarPorEmail(email).orElse(null);

        if (usuario == null || !SenhaUtil.verificar(senha, usuario.getSenhaHash())) {
            throw new NegocioException("E-mail ou senha inválidos.");
        }
        if (!usuario.isAtivo()) {
            throw new NegocioException("Usuário desativado. Procure o administrador.");
        }
        SessaoUsuario.getInstancia().iniciar(usuario);
        return usuario;
    }

    public void logout() {
        SessaoUsuario.getInstancia().encerrar();
    }

    /** Cadastro publico: SEMPRE cria LEITOR, qualquer que seja a tela. */
    public Usuario cadastrarLeitor(String nome, String email, String senha) {
        SenhaUtil.validar(senha);
        if (usuarioDao.existeEmail(email)) {
            throw new NegocioException("Já existe um usuário com este e-mail.");
        }
        Usuario novo = new Usuario(nome, email, SenhaUtil.hash(senha), Perfil.LEITOR);
        usuarioDao.salvar(novo);
        return novo;
    }

    /** Chamado no inicio do programa: cria o admin padrao se nao houver nenhum. */
    public void criarAdminInicialSeNecessario() {
        if (usuarioDao.contarPorPerfil(Perfil.ADMINISTRADOR) > 0) {
            return;
        }
        Usuario admin = new Usuario("Administrador", "admin@museu.com",
                SenhaUtil.hash("Museu@123"), Perfil.ADMINISTRADOR);
        usuarioDao.salvar(admin);
        System.out.println("Administrador inicial criado: admin@museu.com / Museu@123 (troque a senha!)");
    }
}