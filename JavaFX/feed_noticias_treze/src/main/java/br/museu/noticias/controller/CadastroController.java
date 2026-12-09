package br.museu.noticias.controller;

import br.museu.noticias.service.AuthService;
import br.museu.noticias.service.NegocioException;
import br.museu.noticias.util.TelaUtil;
import javafx.animation.FadeTransition;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.fxml.FXML;
import javafx.scene.layout.Region;
import javafx.util.Duration;
import javafx.scene.control.Alert;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;

import java.net.URL;
import java.util.ArrayList;
import java.util.List;

public class CadastroController {

    private final AuthService authService = new AuthService();

    @FXML
    private TextField campoNome;
    @FXML
    private TextField campoEmail;
    @FXML
    private PasswordField campoSenha;
    @FXML
    private PasswordField campoConfirmacao;

    @FXML
    private Region fundo;

    private final List<String> slides = new ArrayList<>();
    private int atual;

    @FXML
    private void initialize() {
        for (int i = 1; i <= 10; i++) {
            URL url = getClass().getResource("/images/slide" + i + ".jpg");
            if (url != null) {
                slides.add(url.toExternalForm());
            }
        }
        if (slides.isEmpty()) {
            return;
        }
        mostrarSlide();

        Timeline relogio = new Timeline();
        // 12 segundos por imagem (no login sao 5)
        relogio.getKeyFrames().add(new KeyFrame(Duration.seconds(12), evento -> {
            if (fundo.getScene() == null) {
                relogio.stop();
                return;
            }
            atual = (atual + 1) % slides.size();
            mostrarSlide();
        }));
        relogio.setCycleCount(Timeline.INDEFINITE);
        relogio.play();
    }

    private void mostrarSlide() {
        fundo.setStyle("-fx-background-image: url('" + slides.get(atual) + "');"
                + "-fx-background-size: cover; -fx-background-position: center;");
        FadeTransition transicao = new FadeTransition(Duration.seconds(2), fundo);
        transicao.setFromValue(0.2);
        transicao.setToValue(0.6);
        transicao.play();
    }

    @FXML
    private void cadastrar() {
        if (!campoSenha.getText().equals(campoConfirmacao.getText())) {
            mostrar(Alert.AlertType.WARNING, "As senhas não conferem.");
            return;
        }
        try {
            authService.cadastrarLeitor(campoNome.getText().trim(),
                    campoEmail.getText().trim(), campoSenha.getText());
            mostrar(Alert.AlertType.INFORMATION, "Conta criada! Faça o login.");
            voltar();
        } catch (NegocioException | IllegalArgumentException e) {
            mostrar(Alert.AlertType.WARNING, e.getMessage());
        } catch (RuntimeException e) {
            e.printStackTrace();
            mostrar(Alert.AlertType.ERROR, "Erro ao cadastrar. Veja o console.");
        }
    }

    @FXML
    private void voltar() {
        TelaUtil.trocar("login");
    }

    private void mostrar(Alert.AlertType tipo, String mensagem) {
        Alert alerta = new Alert(tipo, mensagem);
        alerta.setHeaderText(null);
        alerta.showAndWait();
    }
}
