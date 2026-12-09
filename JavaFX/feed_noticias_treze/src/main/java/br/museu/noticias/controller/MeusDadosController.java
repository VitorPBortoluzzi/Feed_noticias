package br.museu.noticias.controller;

import br.museu.noticias.model.Usuario;
import br.museu.noticias.service.NegocioException;
import br.museu.noticias.service.UsuarioService;
import br.museu.noticias.util.FotoUtil;
import br.museu.noticias.util.SessaoUsuario;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.paint.Color;
import javafx.scene.paint.ImagePattern;
import javafx.scene.shape.Circle;
import javafx.stage.FileChooser;

import java.io.File;

public class MeusDadosController {

    private final UsuarioService service = new UsuarioService();

    @FXML
    private Circle avatar;
    @FXML
    private Label rotuloNome;
    @FXML
    private TextArea campoBio;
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
        rotuloNome.setText(logado.getNome());
        campoBio.setText(logado.getBiografia() == null ? "" : logado.getBiografia());
        mostrarFoto(logado);
    }

    private void mostrarFoto(Usuario u) {
        Image foto = FotoUtil.carregar(u);
        avatar.setFill(foto != null ? new ImagePattern(foto) : Color.web("#dddddd"));
    }

    @FXML
    private void mudarFoto() {
        FileChooser seletor = new FileChooser();
        seletor.getExtensionFilters().add(
                new FileChooser.ExtensionFilter("Imagens", "*.png", "*.jpg", "*.jpeg"));
        File escolhida = seletor.showOpenDialog(campoNome.getScene().getWindow());
        if (escolhida == null) {
            return;
        }
        executar(() -> {
            Usuario u = SessaoUsuario.getInstancia().exigirLogado();
            service.alterarMinhaFoto(escolhida.toPath());
            FotoUtil.invalidar(u.getId());
            mostrarFoto(u);
        }, "Foto atualizada.");
    }

    @FXML
    private void removerFoto() {
        executar(() -> {
            Usuario u = SessaoUsuario.getInstancia().exigirLogado();
            service.removerMinhaFoto();
            FotoUtil.invalidar(u.getId());
            mostrarFoto(u);
        }, "Foto removida.");
    }

    @FXML
    private void salvarBio() {
        executar(() -> service.alterarMinhaBiografia(campoBio.getText()), "Biografia salva.");
    }

    @FXML
    private void salvarDados() {
        executar(() -> {
            service.atualizarMeusDados(campoNome.getText(), campoEmail.getText().trim());
            rotuloNome.setText(SessaoUsuario.getInstancia().exigirLogado().getNome());
        }, "Dados atualizados.");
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