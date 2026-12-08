package br.museu.noticias;

import br.museu.noticias.util.ArquivoUtil;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;

public class TesteImagem extends Application {
    @Override
    public void start(Stage stage) {
        String uri = ArquivoUtil.uriDe("noticias/b5717c05-63fa-4350-aa85-1989f1b2ad2a.jpg");
        ImageView iv = new ImageView(new Image(uri, 400, 0, true, true));
        stage.setScene(new Scene(new StackPane(iv), 500, 400));
        stage.show();
    }
    public static void main(String[] args) { launch(args); }
}