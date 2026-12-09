package br.museu.noticias.controller;

import br.museu.noticias.model.Noticia;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Hyperlink;
import javafx.scene.layout.VBox;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;

import java.awt.Desktop;
import java.io.File;
import java.io.IOException;
import java.net.URI;
import java.time.format.DateTimeFormatter;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class NoticiaController {

    private static final Pattern MARCADOR = Pattern.compile("\\{\\{(imagem|video|link):([^}]+)}}");

    @FXML
    private Label rotuloTitulo;
    @FXML
    private Label rotuloDados;
    @FXML
    private ImageView imagemCapa;
    @FXML
    private VBox conteudo;

    public void carregar(Noticia noticia) {
        rotuloTitulo.setText(noticia.getTitulo());

        String dados = noticia.getCategoria().getNome() + " | " + noticia.getAutor().getNome();
        if (noticia.getDataPublicacao() != null) {
            dados += " | " + noticia.getDataPublicacao()
                    .format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"));
        }
        rotuloDados.setText(dados);
        montarTexto(noticia.getTexto());

        // Sem capa (ou arquivo ausente), a imagem nao ocupa espaco
        File arquivo = noticia.getImagemCapa() == null ? null : new File(noticia.getImagemCapa());
        boolean temCapa = arquivo != null && arquivo.isFile();
        if (temCapa) {
            imagemCapa.setImage(new Image(arquivo.toURI().toString()));
        }
        imagemCapa.setVisible(temCapa);
        imagemCapa.setManaged(temCapa);
    }

    /** Divide o texto nos marcadores e monta paragrafos, imagens e links. */
    private void montarTexto(String texto) {
        conteudo.getChildren().clear();
        Matcher m = MARCADOR.matcher(texto);
        int inicio = 0;
        while (m.find()) {
            paragrafo(texto.substring(inicio, m.start()));
            String tipo = m.group(1);
            String valor = m.group(2);
            if (tipo.equals("imagem")) {
                imagem(valor);
            } else {
                String[] partes = valor.split("\\|", 2);
                String rotulo = partes.length > 1 ? partes[1]
                        : (tipo.equals("video") ? "▶ Assistir ao vídeo" : partes[0]);
                link(partes[0], rotulo);
            }
            inicio = m.end();
        }
        paragrafo(texto.substring(inicio));
    }

    private void paragrafo(String trecho) {
        if (!trecho.isBlank()) {
            Label rotulo = new Label(trecho.strip());
            rotulo.setWrapText(true);
            conteudo.getChildren().add(rotulo);
        }
    }

    private void imagem(String caminho) {
        File arquivo = new File(caminho);
        if (!arquivo.isFile()) {
            paragrafo("[imagem não encontrada]");
            return;
        }
        ImageView view = new ImageView(new Image(arquivo.toURI().toString()));
        view.setFitWidth(600);
        view.setPreserveRatio(true);
        conteudo.getChildren().add(view);
    }

    private void link(String endereco, String rotulo) {
        Hyperlink link = new Hyperlink(rotulo);
        link.setOnAction(e -> abrirNoNavegador(endereco));
        conteudo.getChildren().add(link);
    }

    /** Aceita somente enderecos da web. */
    private void abrirNoNavegador(String endereco) {
        try {
            if (!endereco.startsWith("https://") && !endereco.startsWith("http://")) {
                throw new IllegalArgumentException("Endereço inválido");
            }
            Desktop.getDesktop().browse(URI.create(endereco));
        } catch (IOException | RuntimeException e) {
            new Alert(Alert.AlertType.WARNING, "Não foi possível abrir o link.").showAndWait();
        }
    }
}
