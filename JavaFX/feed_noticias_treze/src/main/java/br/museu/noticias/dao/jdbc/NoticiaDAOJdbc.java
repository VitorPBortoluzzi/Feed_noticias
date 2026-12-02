package br.museu.noticias.dao.jdbc;

import br.museu.noticias.dao.DaoException;
import br.museu.noticias.dao.NoticiaDAO;
import br.museu.noticias.model.*;
import br.museu.noticias.util.ConexaoFactory;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class NoticiaDAOJdbc implements NoticiaDAO {

    private static final String SELECT_BASE =
            "SELECT n.id, n.titulo, n.resumo, n.imagem_capa, "
                    + "n.id_categoria, c.nome AS categoria_nome, c.ativa AS categoria_ativa, "
                    + "n.id_autor, u.nome AS autor_nome, u.email AS autor_email, u.perfil AS autor_perfil, "
                    + "n.situacao, n.destaque, n.data_criacao, n.data_publicacao";

    private static final String FROM_JOIN =
            " FROM noticia n "
                    + "JOIN categoria c ON c.id = n.id_categoria "
                    + "JOIN usuario u ON u.id = n.id_autor ";

    private final MidiaDAOJdbc midiaDao = new MidiaDAOJdbc();

    // ---------- INSERT / UPDATE (com midias, em transacao) ----------

    @Override
    public void salvar(Noticia n) {
        String sql = "INSERT INTO noticia (titulo, resumo, texto, imagem_capa, id_categoria, id_autor, "
                + "situacao, destaque, data_publicacao) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection con = ConexaoFactory.getConexao()) {
            con.setAutoCommit(false);
            try {
                try (PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                    ps.setString(1, n.getTitulo());
                    ps.setString(2, n.getResumo());
                    ps.setString(3, n.getTexto());
                    ps.setString(4, n.getImagemCapa());
                    ps.setInt(5, n.getCategoria().getId());
                    ps.setInt(6, n.getAutor().getId());
                    ps.setString(7, n.getSituacao().name());
                    ps.setBoolean(8, n.isDestaque());
                    ps.setTimestamp(9, paraTimestamp(n.getDataPublicacao()));
                    ps.executeUpdate();
                    try (ResultSet keys = ps.getGeneratedKeys()) {
                        if (keys.next()) {
                            n.setId(keys.getInt(1));
                        }
                    }
                }
                for (Midia m : n.getMidias()) {
                    m.setIdNoticia(n.getId());
                    midiaDao.inserir(con, m);
                }
                con.commit();
            } catch (SQLException | RuntimeException e) {
                con.rollback();
                throw e;
            }
        } catch (SQLException e) {
            throw new DaoException("Erro ao salvar notícia: " + e.getMessage(), e);
        }
    }

    @Override
    public void atualizar(Noticia n) {
        String sql = "UPDATE noticia SET titulo = ?, resumo = ?, texto = ?, imagem_capa = ?, "
                + "id_categoria = ?, situacao = ?, destaque = ?, data_publicacao = ? WHERE id = ?";
        try (Connection con = ConexaoFactory.getConexao()) {
            con.setAutoCommit(false);
            try {
                try (PreparedStatement ps = con.prepareStatement(sql)) {
                    ps.setString(1, n.getTitulo());
                    ps.setString(2, n.getResumo());
                    ps.setString(3, n.getTexto());
                    ps.setString(4, n.getImagemCapa());
                    ps.setInt(5, n.getCategoria().getId());
                    ps.setString(6, n.getSituacao().name());
                    ps.setBoolean(7, n.isDestaque());
                    ps.setTimestamp(8, paraTimestamp(n.getDataPublicacao()));
                    ps.setInt(9, n.getId());
                    ps.executeUpdate();
                }
                // estrategia simples: apaga e regrava as midias
                midiaDao.excluirPorNoticia(con, n.getId());
                for (Midia m : n.getMidias()) {
                    m.setIdNoticia(n.getId());
                    midiaDao.inserir(con, m);
                }
                con.commit();
            } catch (SQLException | RuntimeException e) {
                con.rollback();
                throw e;
            }
        } catch (SQLException e) {
            throw new DaoException("Erro ao atualizar notícia: " + e.getMessage(), e);
        }
    }

    @Override
    public void atualizarSituacao(Noticia n) {
        String sql = "UPDATE noticia SET situacao = ?, destaque = ?, data_publicacao = ? WHERE id = ?";
        try (Connection con = ConexaoFactory.getConexao();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, n.getSituacao().name());
            ps.setBoolean(2, n.isDestaque());
            ps.setTimestamp(3, paraTimestamp(n.getDataPublicacao()));
            ps.setInt(4, n.getId());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DaoException("Erro ao alterar situação da notícia: " + e.getMessage(), e);
        }
    }

    // ---------- CONSULTAS ----------

    /** Notícia completa: com texto e mídias. */
    @Override
    public Optional<Noticia> buscarPorId(int id) {
        String sql = SELECT_BASE + ", n.texto" + FROM_JOIN + "WHERE n.id = ?";
        try (Connection con = ConexaoFactory.getConexao();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return Optional.empty();
                }
                Noticia n = mapear(rs, true);
                for (Midia m : midiaDao.listarPorNoticia(con, n.getId())) {
                    n.adicionarMidia(m);
                }
                return Optional.of(n);
            }
        } catch (SQLException e) {
            throw new DaoException("Erro ao buscar notícia: " + e.getMessage(), e);
        }
    }

    @Override
    public List<Noticia> listar() {
        String sql = SELECT_BASE + FROM_JOIN + "ORDER BY n.data_criacao DESC";
        return consultarLista(sql, List.of());
    }

    @Override
    public List<Noticia> listarPorAutor(int idAutor) {
        String sql = SELECT_BASE + FROM_JOIN + "WHERE n.id_autor = ? ORDER BY n.data_criacao DESC";
        return consultarLista(sql, List.of(idAutor));
    }

    @Override
    public List<Noticia> listarFeed(Integer categoriaId, String palavraChave) {
        // O SQL e montado so com trechos FIXOS; todo valor do usuario entra via "?".
        StringBuilder sql = new StringBuilder(SELECT_BASE + FROM_JOIN)
                .append("WHERE n.situacao = 'PUBLICADA' ");
        List<Object> params = new ArrayList<>();

        if (categoriaId != null) {
            sql.append("AND n.id_categoria = ? ");
            params.add(categoriaId);
        }
        if (palavraChave != null && !palavraChave.isBlank()) {
            sql.append("AND (n.titulo LIKE ? OR n.resumo LIKE ? OR n.texto LIKE ?) ");
            String padrao = "%" + palavraChave.trim() + "%";
            params.add(padrao);
            params.add(padrao);
            params.add(padrao);
        }
        sql.append("ORDER BY n.destaque DESC, n.data_publicacao DESC");

        return consultarLista(sql.toString(), params);
    }

    // ---------- auxiliares ----------

    private List<Noticia> consultarLista(String sql, List<Object> params) {
        List<Noticia> lista = new ArrayList<>();
        try (Connection con = ConexaoFactory.getConexao();
             PreparedStatement ps = con.prepareStatement(sql)) {
            for (int i = 0; i < params.size(); i++) {
                ps.setObject(i + 1, params.get(i));
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(mapear(rs, false));
                }
            }
        } catch (SQLException e) {
            throw new DaoException("Erro ao listar notícias: " + e.getMessage(), e);
        }
        return lista;
    }

    private Noticia mapear(ResultSet rs, boolean comTexto) throws SQLException {
        Noticia n = new Noticia();
        n.setId(rs.getInt("id"));
        n.setTitulo(rs.getString("titulo"));
        n.setResumo(rs.getString("resumo"));
        if (comTexto) {
            n.setTexto(rs.getString("texto"));
        }
        n.setImagemCapa(rs.getString("imagem_capa"));

        n.setCategoria(new Categoria(
                rs.getInt("id_categoria"),
                rs.getString("categoria_nome"),
                rs.getBoolean("categoria_ativa")));

        Usuario autor = new Usuario();   // sem hash de senha: nao e necessario aqui
        autor.setId(rs.getInt("id_autor"));
        autor.setNome(rs.getString("autor_nome"));
        autor.setEmail(rs.getString("autor_email"));
        autor.setPerfil(Perfil.valueOf(rs.getString("autor_perfil")));
        n.setAutor(autor);

        n.setSituacao(Situacao.valueOf(rs.getString("situacao")));
        n.setDestaque(rs.getBoolean("destaque"));
        n.setDataCriacao(paraLocalDateTime(rs.getTimestamp("data_criacao")));
        n.setDataPublicacao(paraLocalDateTime(rs.getTimestamp("data_publicacao")));
        return n;
    }

    private static Timestamp paraTimestamp(LocalDateTime data) {
        return data == null ? null : Timestamp.valueOf(data);
    }

    private static LocalDateTime paraLocalDateTime(Timestamp ts) {
        return ts == null ? null : ts.toLocalDateTime();
    }
}