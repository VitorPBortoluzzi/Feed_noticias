package br.museu.noticias.util;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/**
 * Fabrica de conexoes JDBC. Le as credenciais do arquivo
 * config/db.properties (que fica fora do Git).
 */
public final class ConexaoFactory {

    private static final String ARQUIVO_CONFIG = "/config/db.properties";
    private static final Properties CONFIG = carregarConfig();

    // Classe utilitaria: ninguem deve instanciar
    private ConexaoFactory() {
    }

    private static Properties carregarConfig() {
        Properties props = new Properties();
        try (InputStream in = ConexaoFactory.class.getResourceAsStream(ARQUIVO_CONFIG)) {
            if (in == null) {
                throw new IllegalStateException(
                        "Arquivo " + ARQUIVO_CONFIG + " nao encontrado. "
                                + "Copie db.properties.example para db.properties e ajuste os valores.");
            }
            props.load(in);
        } catch (IOException e) {
            throw new IllegalStateException("Erro ao ler " + ARQUIVO_CONFIG, e);
        }
        return props;
    }

    /** Abre uma nova conexao. Quem chamar deve fechar (try-with-resources). */
    public static Connection getConexao() throws SQLException {
        return DriverManager.getConnection(
                CONFIG.getProperty("db.url"),
                CONFIG.getProperty("db.usuario"),
                CONFIG.getProperty("db.senha"));
    }

    /** Le qualquer propriedade do arquivo (usado depois para a pasta de uploads). */
    public static String getPropriedade(String chave) {
        return CONFIG.getProperty(chave);
    }
}