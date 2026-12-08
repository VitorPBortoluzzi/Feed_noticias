package br.museu.noticias.controller;

import br.museu.noticias.service.AuthService;
import br.museu.noticias.service.NegocioException;
import br.museu.noticias.util.TelaUtil;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;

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