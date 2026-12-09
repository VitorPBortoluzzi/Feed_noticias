package br.museu.noticias.controller;

import br.museu.noticias.model.Noticia;
import br.museu.noticias.model.Situacao;
import br.museu.noticias.service.NegocioException;
import br.museu.noticias.service.NoticiaService;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.File;
import java.io.IOException;
import java.util.function.Consumer;

public class GestaoController {

    private final NoticiaService service = new NoticiaService();

    @FXML
    private ListView<Noticia> lista;
    private ContextMenu menu;

    @FXML
    private void initialize() {
        lista.setCellFactory(l -> {
            ListCell<Noticia> celula = new ListCell<>() {
                @Override
                protected void updateItem(Noticia n, boolean vazio) {
                    super.updateItem(n, vazio);
                    setGraphic(vazio || n == null ? null : cartao(n));
                    pintar(this);
                }

                @Override
                public void updateSelected(boolean selecionada) {
                    super.updateSelected(selecionada);
                    pintar(this);
                }
            };
            celula.setOnMouseClicked(e -> {
                if (!celula.isEmpty()) {
                    abrirMenu(celula, e.getScreenX(), e.getScreenY());
                }
            });
            return celula;
        });
        atualizar();
    }

    /** Borda grossa e fundo colorido na noticia selecionada. */
    private void pintar(ListCell<Noticia> celula) {
        celula.setStyle(celula.isSelected() && !celula.isEmpty()
                ? "-fx-background-color: #ffe8a3; -fx-border-color: #8b0000; -fx-border-width: 3;"
                : "");
    }

    /** Capa a esquerda e titulo a direita. */
    private HBox cartao(Noticia n) {
        StackPane capa = new StackPane(new Label("Sem imagem"));
        capa.setMinSize(100, 65);
        capa.setMaxSize(100, 65);
        capa.setStyle("-fx-background-color: #dddddd;");
        if (n.getImagemCapa() != null && new File(n.getImagemCapa()).isFile()) {
            capa.getChildren().setAll(new ImageView(
                    new Image(new File(n.getImagemCapa()).toURI().toString(), 100, 65, true, true)));
        }
        Label titulo = new Label(n.getTitulo());
        titulo.setStyle("-fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: #222222;");
        HBox linha = new HBox(12, capa, titulo);
        linha.setAlignment(Pos.CENTER_LEFT);
        return linha;
    }

    private void abrirMenu(ListCell<Noticia> celula, double x, double y) {
        if (menu != null) {
            menu.hide();
        }
        Noticia n = celula.getItem();
        MenuItem situacao = new MenuItem("Situação: " + n.getSituacao()
                + (n.isDestaque() ? " ★ destaque" : ""));
        situacao.setDisable(true);   // apenas informativo
        MenuItem publicar = opcao("Publicar", this::publicar);
        publicar.setDisable(n.getSituacao() == Situacao.PUBLICADA);

        MenuItem arquivar = opcao("Arquivar", this::arquivar);
        arquivar.setDisable(n.getSituacao() == Situacao.ARQUIVADA);

        MenuItem rascunho = opcao("Voltar para rascunho", this::rascunho);
        rascunho.setDisable(n.getSituacao() == Situacao.RASCUNHO);

        // Só publicadas podem ser destacadas; remover continua sempre possível
        MenuItem destaque = opcao(n.isDestaque() ? "Remover destaque" : "Destacar", this::destacar);
        destaque.setDisable(!n.isDestaque() && !n.isPublicada());

        menu = new ContextMenu(situacao, new SeparatorMenuItem(),
                opcao("Editar", this::editar), publicar, arquivar, rascunho, destaque);
        menu.setAutoHide(true);
        menu.show(celula, x, y);
    }

    private MenuItem opcao(String texto, Runnable acao) {
        MenuItem item = new MenuItem(texto);
        item.setOnAction(e -> acao.run());
        return item;
    }

    private void atualizar() {
        lista.getItems().setAll(service.listarParaGestao());
    }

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

    private void publicar() {
        executar(service::publicar);
    }

    private void arquivar() {
        executar(service::arquivar);
    }

    private void rascunho() {
        executar(service::voltarParaRascunho);
    }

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
