package br.museu.noticias;

import br.museu.noticias.service.AuthService;
import br.museu.noticias.util.TelaUtil;
import javafx.application.Application;
import javafx.scene.control.Alert;
import javafx.stage.Stage;

public class App extends Application {

    @Override
    public void start(Stage stage) {
        TelaUtil.iniciar(stage);
        TelaUtil.trocar("login");
        stage.setTitle("Museu Treze de Maio");
        stage.show();

        try {
            new AuthService().criarAdminInicialSeNecessario();
        } catch (RuntimeException e) {
            e.printStackTrace();
            new Alert(Alert.AlertType.ERROR,
                    "Não foi possível acessar o banco. Verifique o MySQL e o db.properties.")
                    .showAndWait();
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}