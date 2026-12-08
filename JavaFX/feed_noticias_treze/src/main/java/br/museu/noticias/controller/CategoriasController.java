package br.museu.noticias.controller;

import br.museu.noticias.model.Categoria;
import br.museu.noticias.service.CategoriaService;
import br.museu.noticias.service.NegocioException;
import javafx.fxml.FXML;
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
                setText(vazio || c == null ? null
                        : c.getNome() + (c.isAtiva() ? "" : " (inativa)"));
            }
        });
        lista.getSelectionModel().selectedItemProperty().addListener((obs, antiga, nova) -> {
            if (nova != null) {
                campoNome.setText(nova.getNome());
            }
        });
        atualizar();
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
