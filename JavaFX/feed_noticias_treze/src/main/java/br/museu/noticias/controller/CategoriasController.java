package br.museu.noticias.controller;

import br.museu.noticias.model.Categoria;
import br.museu.noticias.service.CategoriaService;
import br.museu.noticias.service.NegocioException;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.control.*;

public class CategoriasController {

    private final CategoriaService service = new CategoriaService();

    @FXML
    private ListView<Categoria> lista;
    @FXML
    private TextField campoNome;

    @FXML
    private void initialize() {
        lista.setCellFactory(l -> new ListCell<>() {
            @Override
            protected void updateItem(Categoria c, boolean vazio) {
                super.updateItem(c, vazio);
                setGraphic(vazio || c == null ? null : cartao(c));
                pintar(this);
            }

            @Override
            public void updateSelected(boolean selecionada) {
                super.updateSelected(selecionada);
                pintar(this);
            }
        });
        lista.getSelectionModel().selectedItemProperty().addListener((obs, antiga, nova) -> {
            if (nova != null) {
                campoNome.setText(nova.getNome());
            }
        });
        atualizar();
    }

    private void pintar(ListCell<Categoria> celula) {
        celula.setStyle(celula.isSelected() && !celula.isEmpty()
                ? "-fx-background-color: #ffe8a3; -fx-border-color: #8b0000; -fx-border-width: 3;"
                : "");
    }

    /** Quadro com a inicial a esquerda, nome no meio e estado a direita. */
    private HBox cartao(Categoria c) {
        Label inicial = new Label(c.getNome().substring(0, 1).toUpperCase());
        inicial.setMinSize(40, 40);
        inicial.setAlignment(Pos.CENTER);
        inicial.setStyle("-fx-background-color: #dddddd; -fx-text-fill: #222222; -fx-font-size: 18px;");

        Label nome = new Label(c.getNome());
        nome.setStyle("-fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: #222222;");

        Region espaco = new Region();
        HBox.setHgrow(espaco, Priority.ALWAYS);

        Label estado = new Label(c.isAtiva() ? "Ativa" : "Inativa");
        estado.setStyle("-fx-text-fill: " + (c.isAtiva() ? "#1b6e20" : "#8b0000") + ";");

        HBox linha = new HBox(12, inicial, nome, espaco, estado);
        linha.setAlignment(Pos.CENTER_LEFT);
        return linha;
    }

    private void atualizar() {
        lista.getItems().setAll(service.listarTodas());
        campoNome.clear();
    }

    @FXML
    private void adicionar() {
        executar(() -> service.criar(campoNome.getText()));
    }

    @FXML
    private void renomear() {
        Categoria c = selecionada();
        if (c != null) {
            executar(() -> service.renomear(c, campoNome.getText()));
        }
    }

    @FXML
    private void alternar() {
        Categoria c = selecionada();
        if (c != null) {
            executar(() -> service.alterarAtiva(c, !c.isAtiva()));
        }
    }

    private Categoria selecionada() {
        Categoria c = lista.getSelectionModel().getSelectedItem();
        if (c == null) {
            new Alert(Alert.AlertType.WARNING, "Selecione uma categoria.").showAndWait();
        }
        return c;
    }

    private void executar(Runnable acao) {
        try {
            acao.run();
        } catch (NegocioException | IllegalArgumentException e) {
            new Alert(Alert.AlertType.WARNING, e.getMessage()).showAndWait();
        } catch (RuntimeException e) {
            e.printStackTrace();
            new Alert(Alert.AlertType.ERROR, "Erro na operação. Veja o console.").showAndWait();
        }
        atualizar();
    }
}
