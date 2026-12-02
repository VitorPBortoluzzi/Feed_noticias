package br.museu.noticias;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;

public class App extends Application {

    @Override
    public void start(Stage stage) {
        StackPane raiz = new StackPane(new Label("Museu Treze de Maio - Módulo de Notícias"));
        stage.setScene(new Scene(raiz, 800, 500));
        stage.setTitle("Museu Treze de Maio");
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}