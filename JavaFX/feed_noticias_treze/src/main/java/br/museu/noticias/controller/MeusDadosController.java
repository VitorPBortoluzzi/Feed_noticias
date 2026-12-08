package br.museu.noticias.controller;

import br.museu.noticias.model.Usuario;
import br.museu.noticias.service.NegocioException;
import br.museu.noticias.service.UsuarioService;
import br.museu.noticias.util.SessaoUsuario;
import javafx.fxml.FXML;
import javafx.scene.control.*;

public class MeusDadosController {
    private final UsuarioService service = new UsuarioService();

    @FXML
    private TextField campoNome;
    @FXML
    private TextField campoEmail;
    @FXML
    private PasswordField campoSenhaAtual;
    @FXML
    private PasswordField campoNovaSenha;

    @FXML
    private void initialize() {
        Usuario logado = SessaoUsuario.getInstancia().exigirLogado();
        campoNome.setText(logado.getNome());
        campoEmail.setText(logado.getEmail());
    }

    @FXML
    private void salvarDados() {
        executar(() -> service.atualizarMeusDados(campoNome.getText(), campoEmail.getText().trim()),
                "Dados atualizados.");
    }

    @FXML
    private void alterarSenha() {
        executar(() -> {
            service.alterarMinhaSenha(campoSenhaAtual.getText(), campoNovaSenha.getText());
            campoSenhaAtual.clear();
            campoNovaSenha.clear();
        }, "Senha alterada.");
    }

    private void executar(Runnable acao, String sucesso) {
        try {
            acao.run();
            new Alert(Alert.AlertType.INFORMATION, sucesso).showAndWait();
        } catch (NegocioException | IllegalArgumentException e) {
            new Alert(Alert.AlertType.WARNING, e.getMessage()).showAndWait();
        } catch (RuntimeException e) {
            e.printStackTrace();
            new Alert(Alert.AlertType.ERROR, "Erro ao salvar. Veja o console.").showAndWait();
        }
    }
}