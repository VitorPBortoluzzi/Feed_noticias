package br.museu.noticias.controller;

import br.museu.noticias.model.Categoria;
import br.museu.noticias.model.Noticia;
import br.museu.noticias.model.Situacao;
import br.museu.noticias.service.CategoriaService;
import br.museu.noticias.service.NegocioException;
import br.museu.noticias.service.NoticiaService;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.FileChooser;
import javafx.util.StringConverter;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.UUID;

public class NoticiaFormController {

    private final NoticiaService noticiaService = new NoticiaService();
    private File capa;
    private Noticia editando;   // null = noticia nova

    @FXML
    private TextField campoTitulo;
    @FXML
    private TextArea campoResumo;
    @FXML
    private TextArea campoTexto;
    @FXML
    private ComboBox<Categoria> comboCategoria;
    @FXML
    private ComboBox<Situacao> comboSituacao;
    @FXML
    private CheckBox checkDestaque;
    @FXML
    private Label rotuloCapa;

    @FXML
    private void initialize() {
        comboCategoria.setConverter(new StringConverter<>() {
            @Override
            public String toString(Categoria c) {
                return c == null ? "" : c.getNome();
            }

            @Override
            public Categoria fromString(String texto) {
                return null;
            }
        });
        comboCategoria.getItems().setAll(new CategoriaService().listarAtivas());
        comboSituacao.getItems().setAll(Situacao.values());
        comboSituacao.setValue(Situacao.RASCUNHO);
    }

    /** Preenche o formulario para edicao. */
    public void carregar(Noticia n) {
        editando = n;
        campoTitulo.setText(n.getTitulo());
        campoResumo.setText(n.getResumo());
        campoTexto.setText(n.getTexto());
        comboCategoria.getItems().stream()
                .filter(c -> c.getId().equals(n.getCategoria().getId()))
                .findFirst()
                .ifPresentOrElse(comboCategoria::setValue,
                        () -> comboCategoria.setValue(n.getCategoria()));
        comboSituacao.setValue(n.getSituacao());
        checkDestaque.setSelected(n.isDestaque());
        if (n.getImagemCapa() != null) {
            rotuloCapa.setText("Capa atual mantida");
        }
    }

    @FXML
    private void escolherCapa() {
        FileChooser seletor = new FileChooser();
        seletor.getExtensionFilters().add(
                new FileChooser.ExtensionFilter("Imagens", "*.png", "*.jpg", "*.jpeg"));
        File escolhida = seletor.showOpenDialog(campoTitulo.getScene().getWindow());
        if (escolhida != null) {
            capa = escolhida;
            rotuloCapa.setText(escolhida.getName());
        }
    }

    @FXML
    private void salvar() {
        try {
            Noticia noticia = editando == null ? new Noticia() : editando;
            noticia.setTitulo(campoTitulo.getText());
            noticia.setResumo(campoResumo.getText());
            noticia.setTexto(campoTexto.getText());
            noticia.setCategoria(comboCategoria.getValue());
            noticia.setSituacao(comboSituacao.getValue());
            if (checkDestaque.isSelected() && comboSituacao.getValue() != Situacao.PUBLICADA) {
                throw new NegocioException("Somente notícias publicadas podem ser destaque.");
            }
            noticia.setDestaque(checkDestaque.isSelected());
            if (capa != null) {
                noticia.setImagemCapa(copiar(capa));
            }
            noticiaService.salvar(noticia);
            fechar();
        } catch (NegocioException | IllegalArgumentException e) {
            new Alert(Alert.AlertType.WARNING, e.getMessage()).showAndWait();
        } catch (IOException | RuntimeException e) {
            e.printStackTrace();
            new Alert(Alert.AlertType.ERROR, "Erro ao salvar. Veja o console.").showAndWait();
        }
    }

    /** Copia a imagem para uploads/ com nome unico e devolve o caminho relativo. */
    private String copiar(File origem) throws IOException {
        String nome = origem.getName();
        String destino = "uploads/" + UUID.randomUUID() + nome.substring(nome.lastIndexOf('.'));
        Files.createDirectories(Path.of("uploads"));
        Files.copy(origem.toPath(), Path.of(destino));
        return destino;
    }

    @FXML
    private void inserirImagem() {
        FileChooser seletor = new FileChooser();
        seletor.getExtensionFilters().add(
                new FileChooser.ExtensionFilter("Imagens", "*.png", "*.jpg", "*.jpeg"));
        File imagem = seletor.showOpenDialog(campoTexto.getScene().getWindow());
        if (imagem == null) {
            return;
        }
        try {
            inserir("{{imagem:" + copiar(imagem) + "}}");
        } catch (IOException e) {
            new Alert(Alert.AlertType.ERROR, "Não foi possível copiar a imagem.").showAndWait();
        }
    }

    @FXML
    private void inserirVideo() {
        String url = perguntar("Endereço do vídeo (https://...)");
        if (url != null) {
            inserir("{{video:" + url + "}}");
        }
    }

    @FXML
    private void inserirLink() {
        String url = perguntar("Endereço do link (https://...)");
        if (url == null) {
            return;
        }
        String texto = perguntar("Texto que vai aparecer no link");
        if (texto != null) {
            inserir("{{link:" + url + "|" + texto.replace("}", "") + "}}");
        }
    }

    private String perguntar(String pergunta) {
        TextInputDialog dialogo = new TextInputDialog();
        dialogo.setHeaderText(pergunta);
        return dialogo.showAndWait().map(String::trim).filter(v -> !v.isEmpty()).orElse(null);
    }

    /** Escreve o marcador numa linha propria, onde esta o cursor. */
    private void inserir(String marcador) {
        campoTexto.insertText(campoTexto.getCaretPosition(), "\n" + marcador + "\n");
        campoTexto.requestFocus();
    }

    @FXML
    private void fechar() {
        campoTitulo.getScene().getWindow().hide();
    }
}
