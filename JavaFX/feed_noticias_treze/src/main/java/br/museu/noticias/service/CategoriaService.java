package br.museu.noticias.service;

import br.museu.noticias.dao.CategoriaDAO;
import br.museu.noticias.dao.jdbc.CategoriaDAOJdbc;
import br.museu.noticias.model.Categoria;
import br.museu.noticias.model.Usuario;
import br.museu.noticias.util.SessaoUsuario;

import java.util.List;

public class CategoriaService {

    private final CategoriaDAO categoriaDao;

    public CategoriaService() {
        this(new CategoriaDAOJdbc());
    }

    public CategoriaService(CategoriaDAO categoriaDao) {
        this.categoriaDao = categoriaDao;
    }

    // Leitura: livre (o feed usa para o filtro)
    public List<Categoria> listarAtivas() {
        return categoriaDao.listarAtivas();
    }

    // Gestao: somente admin
    public List<Categoria> listarTodas() {
        exigirAdmin();
        return categoriaDao.listar();
    }

    public Categoria criar(String nome) {
        exigirAdmin();
        Categoria nova = new Categoria(nome);   // valida o nome
        if (categoriaDao.buscarPorNome(nova.getNome()).isPresent()) {
            throw new NegocioException("Já existe uma categoria com este nome.");
        }
        categoriaDao.salvar(nova);
        return nova;
    }

    public void renomear(Categoria categoria, String novoNome) {
        exigirAdmin();
        String antigo = categoria.getNome();
        categoria.setNome(novoNome);   // valida
        categoriaDao.buscarPorNome(categoria.getNome()).ifPresent(existente -> {
            if (!existente.getId().equals(categoria.getId())) {
                categoria.setNome(antigo);   // desfaz a alteracao no objeto
                throw new NegocioException("Já existe uma categoria com este nome.");
            }
        });
        categoriaDao.atualizar(categoria);
    }

    public void alterarAtiva(Categoria categoria, boolean ativa) {
        exigirAdmin();
        categoriaDao.alterarAtiva(categoria.getId(), ativa);
        categoria.setAtiva(ativa);
    }

    private void exigirAdmin() {
        Usuario logado = SessaoUsuario.getInstancia().exigirLogado();
        if (!logado.podeGerenciarCategorias()) {
            throw new NegocioException("Apenas administradores podem gerenciar categorias.");
        }
    }
}