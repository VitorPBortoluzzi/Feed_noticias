package br.museu.noticias.service;

import br.museu.noticias.dao.NoticiaDAO;
import br.museu.noticias.dao.jdbc.NoticiaDAOJdbc;
import br.museu.noticias.model.Noticia;
import br.museu.noticias.model.Perfil;
import br.museu.noticias.model.Situacao;
import br.museu.noticias.model.Usuario;
import br.museu.noticias.util.SessaoUsuario;

import java.util.List;

public class NoticiaService {

    private final NoticiaDAO noticiaDao;

    public NoticiaService() {
        this(new NoticiaDAOJdbc());
    }

    public NoticiaService(NoticiaDAO noticiaDao) {
        this.noticiaDao = noticiaDao;
    }

    // ---------- Leitura: qualquer usuario logado ----------

    /** Feed: somente publicadas. Os filtros podem ser null. */
    public List<Noticia> listarFeed(Integer categoriaId, String palavraChave) {
        SessaoUsuario.getInstancia().exigirLogado();
        return noticiaDao.listarFeed(categoriaId, palavraChave);
    }

    /** Nao publicadas so aparecem para o autor ou o administrador. */
    public Noticia buscarParaLeitura(int id) {
        Usuario logado = SessaoUsuario.getInstancia().exigirLogado();
        Noticia noticia = noticiaDao.buscarPorId(id)
                .orElseThrow(() -> new NegocioException("Notícia não encontrada."));
        if (!noticia.isPublicada() && !podeAlterar(logado, noticia)) {
            throw new NegocioException("Notícia não disponível.");
        }
        return noticia;
    }

    // ---------- Gestao ----------

    /** Administrador ve todas; editor ve somente as proprias. */
    public List<Noticia> listarParaGestao() {
        Usuario logado = exigirEditor();
        if (logado.getPerfil() == Perfil.ADMINISTRADOR) {
            return noticiaDao.listar();
        }
        return noticiaDao.listarPorAutor(logado.getId());
    }

    /** Cria (id null) ou atualiza. */
    public void salvar(Noticia noticia) {
        Usuario logado = exigirEditor();
        boolean nova = noticia.getId() == null;
        if (nova) {
            noticia.setAutor(logado);
        } else {
            exigirPermissao(noticia);
        }
        validar(noticia);

        if (noticia.getSituacao() == Situacao.PUBLICADA) {
            noticia.publicar();      // registra a data na primeira vez
        } else if (noticia.getSituacao() == Situacao.ARQUIVADA) {
            noticia.arquivar();      // remove o destaque
        }

        if (nova) {
            noticiaDao.salvar(noticia);
        } else {
            noticiaDao.atualizar(noticia);
            noticiaDao.atualizarSituacao(noticia);
        }
    }

    public void publicar(Noticia noticia) {
        exigirPermissao(noticia);
        validar(noticia);
        noticia.publicar();
        noticiaDao.atualizarSituacao(noticia);
    }

    public void arquivar(Noticia noticia) {
        exigirPermissao(noticia);
        noticia.arquivar();
        noticiaDao.atualizarSituacao(noticia);
    }

    public void voltarParaRascunho(Noticia noticia) {
        exigirPermissao(noticia);
        noticia.voltarParaRascunho();
        noticiaDao.atualizarSituacao(noticia);
    }

    public void alterarDestaque(Noticia noticia, boolean destaque) {
        exigirPermissao(noticia);
        if (destaque && !noticia.isPublicada()) {
            throw new NegocioException("Somente notícias publicadas podem ser destaque.");
        }
        noticia.setDestaque(destaque);
        noticiaDao.atualizarSituacao(noticia);
    }

    // ---------- auxiliares ----------

    private Usuario exigirEditor() {
        Usuario logado = SessaoUsuario.getInstancia().exigirLogado();
        if (!logado.podePublicar()) {
            throw new NegocioException("Apenas a equipe do museu pode gerenciar notícias.");
        }
        return logado;
    }

    private boolean podeAlterar(Usuario usuario, Noticia noticia) {
        return usuario.podePublicar()
                && (usuario.getPerfil() == Perfil.ADMINISTRADOR
                || usuario.getId().equals(noticia.getAutor().getId()));
    }

    private void exigirPermissao(Noticia noticia) {
        if (!podeAlterar(exigirEditor(), noticia)) {
            throw new NegocioException("Você só pode alterar as suas próprias notícias.");
        }
    }

    /** O construtor vazio permite campos nulos, entao confere antes de gravar. */
    private void validar(Noticia noticia) {
        if (noticia.getTitulo() == null || noticia.getResumo() == null
                || noticia.getTexto() == null || noticia.getCategoria() == null) {
            throw new NegocioException("Preencha título, resumo, texto e categoria.");
        }
    }
}
