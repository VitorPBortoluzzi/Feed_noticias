package br.museu.noticias.util;

import br.museu.noticias.dao.jdbc.UsuarioDAOJdbc;
import br.museu.noticias.util.ArquivoUtil;
import br.museu.noticias.util.SenhaUtil;

import java.nio.file.Files;
import java.nio.file.Path;

public class TesteUtil {
    public static void main(String[] args) {
        String hash = SenhaUtil.hash("Museu@123");
        System.out.println("Hash: " + hash + " (tamanho " + hash.length() + ")");
        System.out.println("Senha certa : " + SenhaUtil.verificar("Museu@123", hash));      // true
        System.out.println("Senha errada: " + SenhaUtil.verificar("outra", hash));           // false
        System.out.println("Hash invalido: " + SenhaUtil.verificar("x", "COLE_AQUI_O_HASH")); // false

        try {
            SenhaUtil.validar("123");
        } catch (IllegalArgumentException e) {
            System.out.println("Validacao OK: " + e.getMessage());
        }

        // O teste mais importante: o hash da carga bate com Museu@123?
        var admin = new UsuarioDAOJdbc().buscarPorEmail("admin@museu.com").orElseThrow();
        System.out.println("Admin confere: " + SenhaUtil.verificar("Museu@123", admin.getSenhaHash()));

        // Upload (opcional): coloque uma imagem em C:/temp/teste.jpg
        Path origem = Path.of("C:/Windows/Temp/teste.jpg");
        if (Files.exists(origem)) {
            String rel = ArquivoUtil.salvarImagem(origem, "noticias");
            System.out.println("Salvo como: " + rel);
            System.out.println("URI: " + ArquivoUtil.uriDe(rel));
            System.out.println("Escape ../ bloqueado: " + (ArquivoUtil.uriDe("../pom.xml") == null));
        } else {
            System.out.println("Teste de upload pulado (C:/temp/teste.jpg nao existe)");
        }
    }
}