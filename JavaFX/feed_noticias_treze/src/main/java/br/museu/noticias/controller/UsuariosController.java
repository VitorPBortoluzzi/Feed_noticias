package br.museu.noticias.controller;

import br.museu.noticias.model.Perfil;
import br.museu.noticias.model.Usuario;
import br.museu.noticias.service.NegocioException;
import br.museu.noticias.service.UsuarioService;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.image.Image;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.paint.ImagePattern;
import javafx.scene.shape.Circle;
import javafx.scene.control.*;

import java.io.File;

public class UsuariosController {

    private final UsuarioService service = new UsuarioService();

    @FXML
    private ListView<Usuario> lista;
    @FXML
    private CheckBox checkAtivos;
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
                setGraphic(vazio || u == null ? null : cartao(u));
                pintar(this);
            }

            @Override
            public void updateSelected(boolean selecionada) {
                super.updateSelected(selecionada);
                pintar(this);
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

    private void pintar(ListCell<Usuario> celula) {
        celula.setStyle(celula.isSelected() && !celula.isEmpty()
                ? "-fx-background-color: #ffe8a3; -fx-border-color: #8b0000; -fx-border-width: 3;"
                : "");
    }

    /** Foto ou inicial, nome e e-mail; perfil e estado a direita. */
    private HBox cartao(Usuario u) {
        Circle circulo = new Circle(20, Color.web("#dddddd"));
        Label inicial = new Label(u.getNome().substring(0, 1).toUpperCase());
        inicial.setStyle("-fx-text-fill: #222222; -fx-font-size: 16px;");
        File foto = new File("uploads/perfil_" + u.getId());
        if (foto.isFile()) {
            circulo.setFill(new ImagePattern(new Image(foto.toURI().toString())));
            inicial.setText("");
        }

        Label nome = new Label(u.getNome());
        nome.setStyle("-fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: #222222;");
        Label email = new Label(u.getEmail());
        email.setStyle("-fx-text-fill: #555555;");

        Region espaco = new Region();
        HBox.setHgrow(espaco, Priority.ALWAYS);

        Label perfil = new Label(String.valueOf(u.getPerfil()));
        perfil.setStyle("-fx-text-fill: #222222;");
        Label estado = new Label(u.isAtivo() ? "Ativo" : "Inativo");
        estado.setStyle("-fx-text-fill: " + (u.isAtivo() ? "#1b6e20" : "#8b0000") + ";");
        VBox direita = new VBox(2, perfil, estado);
        direita.setAlignment(Pos.CENTER_RIGHT);

        HBox linha = new HBox(12, new StackPane(circulo, inicial),
                new VBox(2, nome, email), espaco, direita);
        linha.setAlignment(Pos.CENTER_LEFT);
        return linha;
    }

    @FXML
    private void atualizar() {
        lista.getSelectionModel().clearSelection();
        lista.getItems().setAll(service.listar().stream()
                .filter(u -> !checkAtivos.isSelected() || u.isAtivo())
                .toList());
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
