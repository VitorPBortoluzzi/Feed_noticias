package br.museu.noticias;

import br.museu.noticias.model.Categoria;
import br.museu.noticias.model.Noticia;
import br.museu.noticias.service.AuthService;
import br.museu.noticias.service.CategoriaService;
import br.museu.noticias.service.NegocioException;
import br.museu.noticias.service.NoticiaService;

import java.util.List;

public class TesteService {

    public static void main(String[] args) {
        AuthService auth = new AuthService();
        CategoriaService categorias = new CategoriaService();
        NoticiaService noticias = new NoticiaService();
        long marca = System.currentTimeMillis();   // evita dados repetidos

        auth.criarAdminInicialSeNecessario();

        // 1. Senha errada deve ser recusada
        esperarErro("senha errada", () -> auth.login("admin@museu.com", "senhaErrada1!"));

        // 2. Login do administrador
        auth.login("admin@museu.com", "Museu@123");
        System.out.println("OK: login do administrador");

        // 3. Criar e publicar uma noticia
        List<Categoria> ativas = categorias.listarAtivas();
        conferir(!ativas.isEmpty(), "ha categorias ativas");

        Noticia noticia = new Noticia();
        noticia.setTitulo("Teste " + marca);
        noticia.setResumo("Resumo de teste");
        noticia.setTexto("Texto de teste");
        noticia.setCategoria(ativas.get(0));
        noticias.salvar(noticia);
        conferir(noticia.getId() != null, "noticia salva com id");
        conferir(noticias.listarFeed(null, "Teste " + marca).isEmpty(), "rascunho fora do feed");

        noticias.publicar(noticia);
        conferir(noticias.listarFeed(null, "Teste " + marca).size() == 1, "publicada aparece no feed");

        // 4. Arquivar (tambem limpa o feed do teste)
        noticias.arquivar(noticia);
        conferir(noticias.listarFeed(null, "Teste " + marca).isEmpty(), "arquivada sai do feed");
        auth.logout();

        // 5. Leitor nao pode gerenciar categorias
        String email = "leitor" + marca + "@teste.com";
        auth.cadastrarLeitor("Leitor Teste", email, "Teste@123");
        auth.login(email, "Teste@123");
        esperarErro("leitor criando categoria", () -> categorias.criar("Proibida " + marca));
        auth.logout();

        System.out.println("\nTODOS OS TESTES PASSARAM");
    }

    private static void conferir(boolean condicao, String descricao) {
        if (!condicao) {
            throw new IllegalStateException("FALHOU: " + descricao);
        }
        System.out.println("OK: " + descricao);
    }

    private static void esperarErro(String descricao, Runnable acao) {
        try {
            acao.run();
        } catch (NegocioException e) {
            System.out.println("OK: " + descricao + " recusado (" + e.getMessage() + ")");
            return;
        }
        throw new IllegalStateException("FALHOU: " + descricao + " deveria ser recusado");
    }
}
