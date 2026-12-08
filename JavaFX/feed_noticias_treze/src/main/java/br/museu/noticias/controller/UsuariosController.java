package br.museu.noticias.controller;

import br.museu.noticias.model.Perfil;
import br.museu.noticias.model.Usuario;
import br.museu.noticias.service.NegocioException;
import br.museu.noticias.service.UsuarioService;
import javafx.fxml.FXML;
import javafx.scene.control.*;

public class UsuariosController {

    private final UsuarioService service = new UsuarioService();

    @FXML
    private ListView<Usuario> lista;
    @FXML
    private TextField campoNome;
    @FXML
    private TextField campoEmail;
    @FXML
    private PasswordField campoSenha;
    @FXML
    private ComboBox<Perfil> comboPerfil;

    @FXML
    private void initialize() {
        comboPerfil.getItems().setAll(Perfil.values());
        lista.setCellFactory(l -> new ListCell<>() {
            @Override
            protected void updateItem(Usuario u, boolean vazio) {
                super.updateItem(u, vazio);
                setText(vazio || u == null ? null
                        : u.getNome() + " - " + u.getEmail() + " [" + u.getPerfil() + "]"
                        + (u.isAtivo() ? "" : " (inativo)"));
            }
        });
        lista.getSelectionModel().selectedItemProperty().addListener((obs, antigo, u) -> {
            if (u != null) {
                campoNome.setText(u.getNome());
                campoEmail.setText(u.getEmail());
                comboPerfil.setValue(u.getPerfil());
            }
        });
        atualizar();
    }

    @FXML
    private void atualizar() {
        lista.getSelectionModel().clearSelection();
        lista.getItems().setAll(service.listar());
        campoNome.clear();
        campoEmail.clear();
        campoSenha.clear();
        comboPerfil.setValue(Perfil.LEITOR);
    }

    @FXML
    private void criar() {
        executar(() -> service.criar(campoNome.getText(), campoEmail.getText().trim(),
                campoSenha.getText(), comboPerfil.getValue()));
    }

    @FXML
    private void salvar() {
        Usuario u = selecionado();
        if (u != null) {
            executar(() -> service.atualizarPorAdmin(u, campoNome.getText(),
                    campoEmail.getText(), comboPerfil.getValue()));
        }
    }

    @FXML
    private void alternar() {
        Usuario u = selecionado();
        if (u != null) {
            executar(() -> service.alterarAtivo(u, !u.isAtivo()));
        }
    }

    private Usuario selecionado() {
        Usuario u = lista.getSelectionModel().getSelectedItem();
        if (u == null) {
            new Alert(Alert.AlertType.WARNING, "Selecione um usuário.").showAndWait();
        }
        return u;
    }

    /** Em caso de erro, mantem o formulario preenchido para correcao. */
    private void executar(Runnable acao) {
        try {
            acao.run();
            atualizar();
        } catch (NegocioException | IllegalArgumentException e) {
            new Alert(Alert.AlertType.WARNING, e.getMessage()).showAndWait();
        } catch (RuntimeException e) {
            e.printStackTrace();
            new Alert(Alert.AlertType.ERROR, "Erro na operação. Veja o console.").showAndWait();
        }
    }
}
