package br.museu.noticias.controller;

import br.museu.noticias.service.AuthService;
import br.museu.noticias.service.NegocioException;
import br.museu.noticias.util.TelaUtil;
import javafx.animation.FadeTransition;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.StackPane;
import javafx.util.Duration;

import java.net.URL;
import java.util.ArrayList;
import java.util.List;

public class LoginController {

    private final AuthService authService = new AuthService();
    private final List<String> slides = new ArrayList<>();
    private int atual;

    @FXML
    private TextField campoEmail;
    @FXML
    private PasswordField campoSenha;
    @FXML
    private StackPane painelSlides;
    @FXML
    private Label rotuloSemImagem;

    @FXML
    private void initialize() {
        // Procura slide1.jpg ate slide10.jpg em resources/images
        for (int i = 1; i <= 10; i++) {
            URL url = getClass().getResource("/images/slide" + i + ".jpg");
            if (url != null) {
                slides.add(url.toExternalForm());
            }
        }
        if (slides.isEmpty()) {
            return;
        }
        rotuloSemImagem.setVisible(false);
        mostrarSlide();

        Timeline relogio = new Timeline();
        relogio.getKeyFrames().add(new KeyFrame(Duration.seconds(5), evento -> {
            if (painelSlides.getScene() == null) {
                relogio.stop();   // a tela de login ja foi fechada
                return;
            }
            atual = (atual + 1) % slides.size();
            mostrarSlide();
        }));
        relogio.setCycleCount(Timeline.INDEFINITE);
        relogio.play();
    }

    private void mostrarSlide() {
        painelSlides.setStyle("-fx-background-image: url('" + slides.get(atual) + "');"
                + "-fx-background-size: cover; -fx-background-position: center;");
        FadeTransition transicao = new FadeTransition(Duration.millis(800), painelSlides);
        transicao.setFromValue(0.3);
        transicao.setToValue(1);
        transicao.play();
    }

    @FXML
    private void entrar() {
        try {
            authService.login(campoEmail.getText().trim(), campoSenha.getText());
            TelaUtil.trocar("feed");
        } catch (NegocioException | IllegalArgumentException e) {
            mostrar(Alert.AlertType.WARNING, e.getMessage());
        } catch (RuntimeException e) {
            e.printStackTrace();
            mostrar(Alert.AlertType.ERROR, "Erro ao acessar o sistema. Veja o console.");
        }
    }

    @FXML
    private void abrirCadastro() {
        TelaUtil.trocar("cadastro");
    }

    @FXML
    private void abrirSobre() {
        mostrar(Alert.AlertType.INFORMATION, "O Museu Treze de Maio, em Santa Maria, é dedicado "
                + "à preservação e valorização da cultura afro-brasileira.");
    }

    @FXML
    private void abrirContato() {
        // Preencher com os dados oficiais do museu
        mostrar(Alert.AlertType.INFORMATION, "E-mail: (preencher)\nTelefone: (preencher)\nEndereço: (preencher)");
    }

    private void mostrar(Alert.AlertType tipo, String mensagem) {
        Alert alerta = new Alert(tipo, mensagem);
        alerta.setHeaderText(null);
        alerta.showAndWait();
    }
}
