package br.museu.noticias.controller;

import br.museu.noticias.model.Categoria;
import br.museu.noticias.model.Noticia;
import br.museu.noticias.model.Usuario;
import br.museu.noticias.service.AuthService;
import br.museu.noticias.service.CategoriaService;
import br.museu.noticias.service.NoticiaService;
import br.museu.noticias.util.FotoUtil;
import br.museu.noticias.util.SessaoUsuario;
import br.museu.noticias.util.TelaUtil;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.paint.ImagePattern;
import javafx.scene.shape.Circle;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.util.Duration;
import javafx.util.StringConverter;

import java.io.File;
import java.io.IOException;
import java.nio.file.*;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class FeedController {

    private static final DateTimeFormatter DATA = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private final NoticiaService noticiaService = new NoticiaService();
    private final CategoriaService categoriaService = new CategoriaService();
    private final List<Noticia> destaques = new ArrayList<>();
    private Timeline relogio;
    private int atual;

    @FXML private Button botaoNova, botaoGerenciar, botaoCategorias, botaoUsuarios;
    @FXML private MenuButton menuUsuario;
    @FXML private Label rotuloPerfil, inicial;
    @FXML private Circle avatar;
    @FXML private ComboBox<Categoria> comboCategoria;
    @FXML private TextField campoBusca;
    @FXML private StackPane painelDestaque;
    @FXML private ListView<Noticia> listaNoticias;

    @FXML
    private void initialize() {
        Usuario logado = SessaoUsuario.getInstancia().exigirLogado();
        exibir(botaoNova, logado.podePublicar());
        exibir(botaoGerenciar, logado.podePublicar());
        exibir(botaoCategorias, logado.podeGerenciarCategorias());
        exibir(botaoUsuarios, logado.podeGerenciarUsuarios());
        mostrarUsuario(logado);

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

        listaNoticias.setPlaceholder(new Label("Nenhuma outra notícia."));
        listaNoticias.setCellFactory(l -> new ListCell<>() {
            @Override
            protected void updateItem(Noticia n, boolean vazio) {
                super.updateItem(n, vazio);
                setGraphic(vazio || n == null ? null : cartao(n, 140, 90));
                setPrefWidth(0);
            }
        });
        listaNoticias.setOnMouseClicked(e -> {
            Noticia n = listaNoticias.getSelectionModel().getSelectedItem();
            if (e.getClickCount() == 2 && n != null) {
                abrir(n);
            }
        });

        relogio = new Timeline(new KeyFrame(Duration.seconds(10), e -> {
            if (painelDestaque.getScene() == null) {
                relogio.stop();
            } else if (!destaques.isEmpty()) {
                atual = (atual + 1) % destaques.size();
                mostrarDestaque();
            }
        }));
        relogio.setCycleCount(Timeline.INDEFINITE);
        carregarCategorias();
        filtrar();
    }

    private void exibir(Node no, boolean visivel) {
        no.setVisible(visivel);
        no.setManaged(visivel);
    }

    private void carregarCategorias() {
        Categoria todas = new Categoria("Todas as categorias");   // id null = sem filtro
        comboCategoria.getItems().setAll(todas);
        comboCategoria.getItems().addAll(categoriaService.listarAtivas());
        comboCategoria.setValue(todas);
    }

    private void mostrarUsuario(Usuario u) {
        menuUsuario.setText(u.getNome());
        rotuloPerfil.setText(switch (u.getPerfil()) {
            case ADMINISTRADOR -> "ADM";
            case EDITOR -> "Editor";
            case LEITOR -> "Leitor";
        });
        Image foto = FotoUtil.carregar(u);
        if (foto != null) {
            inicial.setText("");
            avatar.setFill(new ImagePattern(foto));
        } else {
            inicial.setText(u.getNome().substring(0, 1).toUpperCase());
            avatar.setFill(Color.web("#dddddd"));
        }
    }

    /** Capa a esquerda; titulo, data e resumo a direita. */
    private HBox cartao(Noticia n, double largura, double altura) {
        StackPane capa = new StackPane(new Label("Sem imagem"));
        capa.setMinSize(largura, altura);
        capa.setMaxSize(largura, altura);
        capa.setStyle("-fx-background-color: #dddddd;");
        if (n.getImagemCapa() != null && new File(n.getImagemCapa()).isFile()) {
            ImageView imagem = new ImageView(new Image(new File(n.getImagemCapa()).toURI().toString(),
                    largura, altura, true, true));
            capa.getChildren().setAll(imagem);
        }
        Label titulo = new Label(n.getTitulo());
        titulo.setStyle("-fx-font-weight: bold; -fx-font-size: " + (altura > 100 ? 20 : 14) + "px;");
        Label data = new Label(n.getDataPublicacao() == null ? "" : n.getDataPublicacao().format(DATA));
        Label resumo = new Label(n.getResumo());
        resumo.setWrapText(true);
        VBox textos = new VBox(6, titulo, data, resumo);
        textos.setMinWidth(0);
        HBox.setHgrow(textos, Priority.ALWAYS);
        HBox linha = new HBox(15, capa, textos);
        linha.setAlignment(Pos.CENTER_LEFT);
        return linha;
    }

    private void mostrarDestaque() {
        Noticia n = destaques.get(atual);
        HBox linha = cartao(n, 300, 180);
        linha.setOnMouseClicked(e -> abrir(n));
        Label posicao = new Label("★ Destaque " + (atual + 1) + "/" + destaques.size());
        StackPane.setAlignment(posicao, Pos.BOTTOM_RIGHT);
        painelDestaque.getChildren().setAll(linha, posicao);
    }

    private void abrir(Noticia selecionada) {
        if (selecionada == null) {
            return;
        }
        try {
            Noticia completa = noticiaService.buscarParaLeitura(selecionada.getId());
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/view/noticia.fxml"));
            Stage janela = new Stage();
            janela.setScene(new Scene(loader.load(), 700, 550));
            NoticiaController controller = loader.getController();
            controller.carregar(completa);
            janela.setTitle(completa.getTitulo());
            janela.initOwner(listaNoticias.getScene().getWindow());
            janela.initModality(Modality.WINDOW_MODAL);
            janela.show();
        } catch (IOException | RuntimeException e) {
            e.printStackTrace();
            new Alert(Alert.AlertType.ERROR, "Não foi possível abrir a notícia.").showAndWait();
        }
    }

    @FXML
    private void novaNoticia() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/view/noticiaForm.fxml"));
            Stage janela = new Stage();
            janela.setScene(new Scene(loader.load(), 650, 600));
            janela.setTitle("Nova notícia");
            janela.initOwner(listaNoticias.getScene().getWindow());
            janela.initModality(Modality.WINDOW_MODAL);
            janela.showAndWait();
            filtrar();   // atualiza o feed ao fechar
        } catch (IOException | RuntimeException e) {
            e.printStackTrace();
            new Alert(Alert.AlertType.ERROR, "Não foi possível abrir o formulário.").showAndWait();
        }
    }

    @FXML
    private void gerenciar() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/view/gestao.fxml"));
            Stage janela = new Stage();
            janela.setScene(new Scene(loader.load(), 750, 500));
            janela.setTitle("Gestão de notícias");
            janela.initOwner(listaNoticias.getScene().getWindow());
            janela.initModality(Modality.WINDOW_MODAL);
            janela.showAndWait();
            filtrar();
        } catch (IOException | RuntimeException e) {
            e.printStackTrace();
            new Alert(Alert.AlertType.ERROR, "Não foi possível abrir a gestão.").showAndWait();
        }
    }

    @FXML
    private void categorias() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/view/categorias.fxml"));
            Stage janela = new Stage();
            janela.setScene(new Scene(loader.load(), 500, 450));
            janela.setTitle("Categorias");
            janela.initOwner(listaNoticias.getScene().getWindow());
            janela.initModality(Modality.WINDOW_MODAL);
            janela.showAndWait();
            carregarCategorias();
            filtrar();
        } catch (IOException | RuntimeException e) {
            e.printStackTrace();
            new Alert(Alert.AlertType.ERROR, "Não foi possível abrir as categorias.").showAndWait();
        }
    }

    @FXML
    private void usuarios() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/view/usuarios.fxml"));
            Stage janela = new Stage();
            janela.setScene(new Scene(loader.load(), 650, 550));
            janela.setTitle("Usuários");
            janela.initOwner(listaNoticias.getScene().getWindow());
            janela.initModality(Modality.WINDOW_MODAL);
            janela.showAndWait();
        } catch (IOException | RuntimeException e) {
            e.printStackTrace();
            new Alert(Alert.AlertType.ERROR, "Não foi possível abrir os usuários.").showAndWait();
        }
    }

    @FXML
    private void meusDados() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/view/meusDados.fxml"));
            Stage janela = new Stage();
            janela.setScene(new Scene(loader.load(), 700, 550));
            janela.setTitle("Meus dados");
            janela.initOwner(listaNoticias.getScene().getWindow());
            janela.initModality(Modality.WINDOW_MODAL);
            janela.showAndWait();
            Usuario logado = SessaoUsuario.getInstancia().exigirLogado();
            mostrarUsuario(logado);
        } catch (IOException | RuntimeException e) {
            e.printStackTrace();
            new Alert(Alert.AlertType.ERROR, "Não foi possível abrir seus dados.").showAndWait();
        }
    }

    @FXML
    private void filtrar() {
        Categoria c = comboCategoria.getValue();
        List<Noticia> todas = noticiaService.listarFeed(c == null ? null : c.getId(), campoBusca.getText());
        destaques.clear();
        destaques.addAll(todas.stream().filter(Noticia::isDestaque).toList());
        listaNoticias.getItems().setAll(todas.stream().filter(n -> !n.isDestaque()).toList());
        atual = 0;
        relogio.stop();
        exibir(painelDestaque, !destaques.isEmpty());
        if (!destaques.isEmpty()) {
            mostrarDestaque();
            relogio.playFromStart();
        }
    }

    @FXML
    private void limpar() {
        campoBusca.clear();
        comboCategoria.getSelectionModel().selectFirst();
        filtrar();
    }

    @FXML
    private void sair() {
        relogio.stop();
        new AuthService().logout();
        TelaUtil.trocar("login");
    }
}
