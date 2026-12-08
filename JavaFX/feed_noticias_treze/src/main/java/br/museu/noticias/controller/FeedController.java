package br.museu.noticias.controller;

import br.museu.noticias.model.Categoria;
import br.museu.noticias.model.Noticia;
import br.museu.noticias.model.Usuario;
import br.museu.noticias.service.AuthService;
import br.museu.noticias.service.CategoriaService;
import br.museu.noticias.service.NoticiaService;
import br.museu.noticias.util.SessaoUsuario;
import br.museu.noticias.util.TelaUtil;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.util.StringConverter;

import java.io.IOException;
import java.time.format.DateTimeFormatter;

public class FeedController {

    private static final DateTimeFormatter DATA = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private final NoticiaService noticiaService = new NoticiaService();
    private final CategoriaService categoriaService = new CategoriaService();

    @FXML
    private Button botaoNova;
    @FXML
    private Button botaoUsuarios;
    @FXML
    private Button botaoCategorias;
    @FXML
    private Button botaoGerenciar;
    @FXML
    private Label rotuloUsuario;
    @FXML
    private ComboBox<Categoria> comboCategoria;
    @FXML
    private TextField campoBusca;
    @FXML
    private ListView<Noticia> listaNoticias;

    @FXML
    private void initialize() {
        Usuario logado = SessaoUsuario.getInstancia().exigirLogado();
        rotuloUsuario.setText(logado.getNome() + " (" + logado.getPerfil() + ")");

        botaoNova.setVisible(logado.podePublicar());
        botaoNova.setManaged(logado.podePublicar());
        botaoUsuarios.setVisible(logado.podeGerenciarUsuarios());
        botaoUsuarios.setManaged(logado.podeGerenciarUsuarios());
        botaoCategorias.setVisible(logado.podeGerenciarCategorias());
        botaoCategorias.setManaged(logado.podeGerenciarCategorias());
        botaoGerenciar.setVisible(logado.podePublicar());
        botaoGerenciar.setManaged(logado.podePublicar());

        comboCategoria.setConverter(new StringConverter<>() {
            @Override
            public String toString(Categoria c) {
                return c == null ? "" : c.getNome();
            }

            @Override
            public Categoria fromString(String texto) {
                return null;   // combo nao editavel
            }
        });
        comboCategoria.getItems().setAll(categoriaService.listarAtivas());

        listaNoticias.setPlaceholder(new Label("Nenhuma notícia encontrada."));
        listaNoticias.setCellFactory(lista -> new ListCell<>() {
            @Override
            protected void updateItem(Noticia n, boolean vazio) {
                super.updateItem(n, vazio);
                if (vazio || n == null) {
                    setText(null);
                    return;
                }
                String data = n.getDataPublicacao() == null ? "" : n.getDataPublicacao().format(DATA);
                setText((n.isDestaque() ? "★ DESTAQUE  " : "") + n.getTitulo()
                        + "\n" + data + "\n" + n.getResumo());
                setWrapText(true);
                setPrefWidth(0);   // permite quebrar linhas longas
            }
        });
        listaNoticias.setOnMouseClicked(evento -> {
            if (evento.getClickCount() == 2) {
                abrirSelecionada();
            }
        });
        filtrar();
    }

    private void abrirSelecionada() {
        Noticia selecionada = listaNoticias.getSelectionModel().getSelectedItem();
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
            comboCategoria.setValue(null);
            comboCategoria.getItems().setAll(categoriaService.listarAtivas());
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
            janela.setScene(new Scene(loader.load(), 400, 400));
            janela.setTitle("Meus dados");
            janela.initOwner(listaNoticias.getScene().getWindow());
            janela.initModality(Modality.WINDOW_MODAL);
            janela.showAndWait();
            Usuario logado = SessaoUsuario.getInstancia().exigirLogado();
            rotuloUsuario.setText(logado.getNome() + " (" + logado.getPerfil() + ")");
        } catch (IOException | RuntimeException e) {
            e.printStackTrace();
            new Alert(Alert.AlertType.ERROR, "Não foi possível abrir seus dados.").showAndWait();
        }
    }

    @FXML
    private void filtrar() {
        Categoria categoria = comboCategoria.getValue();
        listaNoticias.getItems().setAll(noticiaService.listarFeed(
                categoria == null ? null : categoria.getId(), campoBusca.getText()));
    }

    @FXML
    private void limpar() {
        comboCategoria.setValue(null);
        campoBusca.clear();
        filtrar();
    }

    @FXML
    private void sair() {
        new AuthService().logout();
        TelaUtil.trocar("login");
    }
}
