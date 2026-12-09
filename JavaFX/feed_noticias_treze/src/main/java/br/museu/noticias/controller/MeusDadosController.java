package br.museu.noticias.controller;

import br.museu.noticias.model.Usuario;
import br.museu.noticias.service.NegocioException;
import br.museu.noticias.service.UsuarioService;
import br.museu.noticias.util.SessaoUsuario;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.paint.ImagePattern;
import javafx.scene.shape.Circle;
import javafx.stage.FileChooser;

import java.io.File;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;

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
        mostrarFoto(logado);
        try {
            Path bio = arquivoBio(logado);
            if (Files.exists(bio)) {
                campoBio.setText(Files.readString(bio));
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private Path arquivoBio(Usuario u) {
        return Path.of("uploads", "bio_" + u.getId() + ".txt");
    }

    private void mostrarFoto(Usuario u) {
        File foto = new File("uploads/perfil_" + u.getId());
        if (foto.isFile()) {
            avatar.setFill(new ImagePattern(new Image(foto.toURI().toString())));
        }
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
            try {
                Files.createDirectories(Path.of("uploads"));
                Files.copy(escolhida.toPath(), Path.of("uploads", "perfil_" + u.getId()),
                        StandardCopyOption.REPLACE_EXISTING);
            } catch (IOException e) {
                throw new UncheckedIOException(e);
            }
            mostrarFoto(u);
        }, "Foto atualizada.");
    }

    @FXML
    private void salvarBio() {
        executar(() -> {
            if (campoBio.getText().length() > 500) {
                throw new NegocioException("A biografia deve ter no máximo 500 caracteres.");
            }
            try {
                Files.createDirectories(Path.of("uploads"));
                Files.writeString(arquivoBio(SessaoUsuario.getInstancia().exigirLogado()),
                        campoBio.getText());
            } catch (IOException e) {
                throw new UncheckedIOException(e);
            }
        }, "Biografia salva.");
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
