package br.museu.noticias;

import br.museu.noticias.dao.*;
import br.museu.noticias.dao.jdbc.*;
import br.museu.noticias.model.*;

public class TesteDao {
    public static void main(String[] args) {
        UsuarioDAO usuarioDao = new UsuarioDAOJdbc();
        CategoriaDAO categoriaDao = new CategoriaDAOJdbc();
        NoticiaDAO noticiaDao = new NoticiaDAOJdbc();

        // 1. Usuario
        Usuario admin = usuarioDao.buscarPorEmail("admin@museu.com").orElseThrow();
        System.out.println("Admin: " + admin + " | hash: " + admin.getSenhaHash());
        System.out.println("Admins no banco: " + usuarioDao.contarPorPerfil(Perfil.ADMINISTRADOR));

        // 2. Categoria
        System.out.println("Categorias ativas: " + categoriaDao.listarAtivas());

        // 3. Feed (esperado: 3 publicadas, a em destaque primeiro; rascunho NAO aparece)
        System.out.println("--- FEED ---");
        noticiaDao.listarFeed(null, null).forEach(n ->
                System.out.println((n.isDestaque() ? "[DESTAQUE] " : "") + n.getTitulo()
                        + " | " + n.getCategoria() + " | " + n.getDataPublicacao()));

        System.out.println("Feed categoria 5 (Oficinas): " + noticiaDao.listarFeed(5, null));
        System.out.println("Feed busca 'acervo': " + noticiaDao.listarFeed(null, "acervo"));

        // 4. Noticia completa (com midias)
        Noticia completa = noticiaDao.buscarPorId(1).orElseThrow();
        System.out.println("Midias da noticia 1: " + completa.getMidias());

        // 5. Inserir noticia nova com midia
        Noticia nova = new Noticia();
        nova.setTitulo("Noticia de teste do DAO");
        nova.setResumo("Resumo de teste");
        nova.setTexto("Texto com imagem {{imagem:1}}");
        nova.setCategoria(categoriaDao.buscarPorId(2).orElseThrow());
        nova.setAutor(usuarioDao.buscarPorEmail("editor@museu.com").orElseThrow());
        nova.adicionarMidia(new Midia(TipoMidia.IMAGEM, "noticias/teste.jpg", "Legenda", 1));
        noticiaDao.salvar(nova);
        System.out.println("Salva com id " + nova.getId() + " | situacao: " + nova.getSituacao());

        // 6. Publicar e conferir que entrou no feed
        nova.publicar();
        noticiaDao.atualizarSituacao(nova);
        System.out.println("Feed agora tem " + noticiaDao.listarFeed(null, null).size() + " (esperado: 4)");
    }
}