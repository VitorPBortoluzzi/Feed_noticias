package br.museu.noticias;

import br.museu.noticias.dao.jdbc.NoticiaDAOJdbc;
import br.museu.noticias.dao.jdbc.UsuarioDAOJdbc;
import br.museu.noticias.model.Noticia;
import br.museu.noticias.model.Perfil;
import br.museu.noticias.service.CategoriaService;
import br.museu.noticias.util.SenhaUtil;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;

/** Confere o ambiente sem alterar o banco. */
public class Diagnostico {

    private static int erros;

    public static void main(String[] args) {
        conferir("Java 21 ou superior", () -> Runtime.version().feature() >= 21);
        conferir("JavaFX disponivel", () -> {
            Class.forName("javafx.application.Application", false, Diagnostico.class.getClassLoader());
            return true;
        });
        conferir("config/db.properties", () -> recurso("/config/db.properties"));

        for (String tela : new String[]{"login", "cadastro", "feed", "noticia", "noticiaForm",
                "gestao", "categorias", "usuarios", "meusDados"}) {
            conferir("tela " + tela + ".fxml", () -> recurso("/view/" + tela + ".fxml"));
        }
        conferir("imagem images/slide1.jpg", () -> recurso("/images/slide1.jpg"));

        conferir("BCrypt", () -> SenhaUtil.verificar("Teste@123", SenhaUtil.hash("Teste@123")));
        conferir("banco: categorias", () -> !new CategoriaService().listarAtivas().isEmpty());
        conferir("banco: administrador",
                () -> new UsuarioDAOJdbc().contarPorPerfil(Perfil.ADMINISTRADOR) > 0);
        conferir("banco e capas das noticias", () -> {
            boolean completo = true;
            for (Noticia n : new NoticiaDAOJdbc().listarFeed(null, null)) {
                if (n.getImagemCapa() != null && !new File(n.getImagemCapa()).isFile()) {
                    System.out.println("   capa ausente: " + n.getTitulo() + " -> " + n.getImagemCapa());
                    completo = false;
                }
            }
            return completo;
        });
        conferir("pasta uploads gravavel", () -> {
            Files.createDirectories(Path.of("uploads"));
            return Files.isWritable(Path.of("uploads"));
        });

        System.out.println(erros == 0 ? "\nTUDO CERTO" : "\n" + erros + " problema(s) encontrado(s)");
    }

    private static boolean recurso(String caminho) {
        return Diagnostico.class.getResource(caminho) != null;
    }

    private interface Teste {
        boolean executar() throws Exception;
    }

    private static void conferir(String nome, Teste teste) {
        try {
            if (teste.executar()) {
                System.out.println("[OK]   " + nome);
                return;
            }
            System.out.println("[ERRO] " + nome);
        } catch (Throwable e) {
            System.out.println("[ERRO] " + nome + " -> " + e.getMessage()
                    + (e.getCause() == null ? "" : " | " + e.getCause().getMessage()));
        }
        erros++;
    }
}
