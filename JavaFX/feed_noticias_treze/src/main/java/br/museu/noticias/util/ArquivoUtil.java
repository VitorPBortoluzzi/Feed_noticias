package br.museu.noticias.util;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

public final class ArquivoUtil {

    private static final List<String> EXTENSOES_PERMITIDAS = List.of("jpg", "jpeg", "png", "gif");
    private static final long TAMANHO_MAXIMO = 5L * 1024 * 1024;   // 5 MB

    private ArquivoUtil() {
    }

    public static Path pastaBase() {
        String pasta = ConexaoFactory.getPropriedade("upload.pasta");
        return Path.of(pasta == null || pasta.isBlank() ? "uploads" : pasta).toAbsolutePath();
    }

    /** Copia a imagem para uploads/<subpasta>/ e devolve o caminho relativo. */
    public static String salvarImagem(Path origem, String subpasta) {
        if (origem == null || !Files.isRegularFile(origem)) {
            throw new IllegalArgumentException("Arquivo de imagem inválido.");
        }
        String extensao = extensaoDe(origem.getFileName().toString());
        if (!EXTENSOES_PERMITIDAS.contains(extensao)) {
            throw new IllegalArgumentException("Formato não suportado. Use JPG, PNG ou GIF.");
        }
        try {
            if (Files.size(origem) > TAMANHO_MAXIMO) {
                throw new IllegalArgumentException("A imagem deve ter no máximo 5 MB.");
            }
            Path pastaDestino = pastaBase().resolve(subpasta);
            Files.createDirectories(pastaDestino);

            String nome = UUID.randomUUID() + "." + extensao;
            Files.copy(origem, pastaDestino.resolve(nome), StandardCopyOption.REPLACE_EXISTING);
            return subpasta + "/" + nome;
        } catch (IOException e) {
            throw new IllegalStateException("Erro ao salvar a imagem: " + e.getMessage(), e);
        }
    }

    public static Path resolver(String caminhoRelativo) {
        return pastaBase().resolve(caminhoRelativo).normalize();
    }

    /** URI para o JavaFX (new Image(uri)). Null se o arquivo nao existir ou escapar de uploads/. */
    public static String uriDe(String caminhoRelativo) {
        if (caminhoRelativo == null || caminhoRelativo.isBlank()) {
            return null;
        }
        Path arquivo = resolver(caminhoRelativo);
        if (!arquivo.startsWith(pastaBase()) || !Files.isRegularFile(arquivo)) {
            return null;
        }
        return arquivo.toUri().toString();
    }

    private static String extensaoDe(String nomeArquivo) {
        int ponto = nomeArquivo.lastIndexOf('.');
        return ponto < 0 ? "" : nomeArquivo.substring(ponto + 1).toLowerCase(Locale.ROOT);
    }
}