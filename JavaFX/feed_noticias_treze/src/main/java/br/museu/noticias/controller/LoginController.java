package br.museu.noticias.controller;

import br.museu.noticias.service.AuthService;
import br.museu.noticias.service.NegocioException;
import br.museu.noticias.util.TelaUtil;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;

public class LoginController {

    private final AuthService authService = new AuthService();

    @FXML
    private TextField campoEmail;

    @FXML
    private PasswordField campoSenha;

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

    private void mostrar(Alert.AlertType tipo, String mensagem) {
        Alert alerta = new Alert(tipo, mensagem);
        alerta.setHeaderText(null);
        alerta.showAndWait();
    }
}
