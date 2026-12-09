package br.museu.noticias.util;

import br.museu.noticias.model.Usuario;
import br.museu.noticias.service.UsuarioService;
import javafx.scene.image.Image;

import java.io.ByteArrayInputStream;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

/** Monta a Image da foto do usuario (lida do banco) e guarda em cache. */
public final class FotoUtil {

    private static final Map<Integer, Image> CACHE = new HashMap<>();
    private static final UsuarioService SERVICE = new UsuarioService();

    private FotoUtil() {
    }

    /** Devolve a foto, ou null se o usuario nao tem (use o avatar/inicial). */
    public static Image carregar(Usuario u) {
        if (u == null || u.getId() == null || !u.isTemFoto()) {
            return null;
        }
        Image cache = CACHE.get(u.getId());
        if (cache != null) {
            return cache;
        }
        Optional<byte[]> bytes = SERVICE.buscarFoto(u.getId());
        if (bytes.isEmpty()) {
            return null;
        }
        Image img = new Image(new ByteArrayInputStream(bytes.get()), 200, 200, true, true);
        if (img.isError()) {
            return null;
        }
        CACHE.put(u.getId(), img);
        return img;
    }

    /** Chame depois de trocar ou remover a foto. */
    public static void invalidar(int idUsuario) {
        CACHE.remove(idUsuario);
    }
}