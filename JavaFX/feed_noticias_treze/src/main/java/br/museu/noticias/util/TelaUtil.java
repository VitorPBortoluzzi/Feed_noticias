package br.museu.noticias.util;

import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.Objects;

public final class TelaUtil {

    private static Stage palco;

    private TelaUtil() {
    }

    public static void iniciar(Stage stage) {
        palco = stage;
    }

    /** Carrega resources/view/<nome>.fxml na janela principal. */
    public static void trocar(String nome) {
        try {
            Parent raiz = FXMLLoader.load(Objects.requireNonNull(
                    TelaUtil.class.getResource("/view/" + nome + ".fxml"),
                    "Tela não encontrada: " + nome));
            if (palco.getScene() == null) {
                palco.setScene(new Scene(raiz, 1000, 650));
            } else {
                palco.getScene().setRoot(raiz);
            }
        } catch (IOException e) {
            throw new UncheckedIOException("Erro ao abrir a tela " + nome, e);
        }
    }
}
