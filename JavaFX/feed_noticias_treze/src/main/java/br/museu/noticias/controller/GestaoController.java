package br.museu.noticias.controller;

import br.museu.noticias.model.Noticia;
import br.museu.noticias.service.NegocioException;
import br.museu.noticias.service.NoticiaService;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.IOException;
import java.util.function.Consumer;

public class GestaoController {

    private final NoticiaService service = new NoticiaService();

    @FXML
    private ListView<Noticia> lista;

    @FXML
    private void initialize() {
        lista.setCellFactory(l -> new ListCell<>() {
            @Override
            protected void updateItem(Noticia n, boolean vazio) {
                super.updateItem(n, vazio);
                setText(vazio || n == null ? null
                        : "[" + n.getSituacao() + "] " + (n.isDestaque() ? "★ " : "") + n.getTitulo());
            }
        });
        atualizar();
    }

    private void atualizar() {
        lista.getItems().setAll(service.listarParaGestao());
    }

    @FXML
    private void editar() {
        executar(noticia -> {
            try {
                FXMLLoader loader = new FXMLLoader(getClass().getResource("/view/noticiaForm.fxml"));
                Stage janela = new Stage();
                janela.setScene(new Scene(loader.load(), 650, 600));
                NoticiaFormController form = loader.getController();
                form.carregar(noticia);
                janela.setTitle("Editar notícia");
                janela.initOwner(lista.getScene().getWindow());
                janela.initModality(Modality.WINDOW_MODAL);
                janela.showAndWait();
            } catch (IOException e) {
                throw new IllegalStateException("Erro ao abrir o formulário.", e);
            }
        });
    }

    @FXML
    private void publicar() {
        executar(service::publicar);
    }

    @FXML
    private void arquivar() {
        executar(service::arquivar);
    }

    @FXML
    private void rascunho() {
        executar(service::voltarParaRascunho);
    }

    @FXML
    private void destacar() {
        executar(n -> service.alterarDestaque(n, !n.isDestaque()));
    }

    /** Busca a noticia completa, executa a acao e recarrega a lista. */
    private void executar(Consumer<Noticia> acao) {
        Noticia selecionada = lista.getSelectionModel().getSelectedItem();
        if (selecionada == null) {
            new Alert(Alert.AlertType.WARNING, "Selecione uma notícia.").showAndWait();
            return;
        }
        try {
            acao.accept(service.buscarParaLeitura(selecionada.getId()));
        } catch (NegocioException | IllegalArgumentException e) {
            new Alert(Alert.AlertType.WARNING, e.getMessage()).showAndWait();
        } catch (RuntimeException e) {
            e.printStackTrace();
            new Alert(Alert.AlertType.ERROR, "Erro na operação. Veja o console.").showAndWait();
        }
        atualizar();
    }
}
