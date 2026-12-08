package br.museu.noticias.controller;

import br.museu.noticias.model.Noticia;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;

import java.io.File;
import java.time.format.DateTimeFormatter;

public class NoticiaController {

    @FXML
    private Label rotuloTitulo;
    @FXML
    private Label rotuloDados;
    @FXML
    private ImageView imagemCapa;
    @FXML
    private Label rotuloTexto;

    public void carregar(Noticia noticia) {
        rotuloTitulo.setText(noticia.getTitulo());

        String dados = noticia.getCategoria().getNome() + " | " + noticia.getAutor().getNome();
        if (noticia.getDataPublicacao() != null) {
            dados += " | " + noticia.getDataPublicacao()
                    .format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"));
        }
        rotuloDados.setText(dados);
        rotuloTexto.setText(noticia.getTexto());

        // Sem capa (ou arquivo ausente), a imagem nao ocupa espaco
        File arquivo = noticia.getImagemCapa() == null ? null : new File(noticia.getImagemCapa());
        boolean temCapa = arquivo != null && arquivo.isFile();
        if (temCapa) {
            imagemCapa.setImage(new Image(arquivo.toURI().toString()));
        }
        imagemCapa.setVisible(temCapa);
        imagemCapa.setManaged(temCapa);
    }
}
