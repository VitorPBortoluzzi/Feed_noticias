package br.museu.noticias.dao.jdbc;

import br.museu.noticias.dao.DaoException;
import br.museu.noticias.dao.MidiaDAO;
import br.museu.noticias.model.Midia;
import br.museu.noticias.model.TipoMidia;
import br.museu.noticias.util.ConexaoFactory;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class MidiaDAOJdbc implements MidiaDAO {

    // ---------- API publica (abre a propria conexao) ----------

    @Override
    public void salvar(Midia midia) {
        try (Connection con = ConexaoFactory.getConexao()) {
            inserir(con, midia);
        } catch (SQLException e) {
            throw new DaoException("Erro ao salvar mídia: " + e.getMessage(), e);
        }
    }

    @Override
    public void excluir(int id) {
        String sql = "DELETE FROM noticia_midia WHERE id = ?";
        try (Connection con = ConexaoFactory.getConexao();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DaoException("Erro ao excluir mídia: " + e.getMessage(), e);
        }
    }

    @Override
    public List<Midia> listarPorNoticia(int idNoticia) {
        try (Connection con = ConexaoFactory.getConexao()) {
            return listarPorNoticia(con, idNoticia);
        } catch (SQLException e) {
            throw new DaoException("Erro ao listar mídias: " + e.getMessage(), e);
        }
    }

    @Override
    public void excluirPorNoticia(int idNoticia) {
        try (Connection con = ConexaoFactory.getConexao()) {
            excluirPorNoticia(con, idNoticia);
        } catch (SQLException e) {
            throw new DaoException("Erro ao excluir mídias: " + e.getMessage(), e);
        }
    }

    // ---------- versoes com Connection (para transacoes) ----------

    void inserir(Connection con, Midia m) throws SQLException {
        if (m.getIdNoticia() == null) {
            throw new IllegalArgumentException("A mídia precisa estar ligada a uma notícia.");
        }
        String sql = "INSERT INTO noticia_midia (id_noticia, tipo, caminho, legenda, ordem) "
                + "VALUES (?, ?, ?, ?, ?)";
        try (PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, m.getIdNoticia());
            ps.setString(2, m.getTipo().name());
            ps.setString(3, m.getCaminho());
            ps.setString(4, m.getLegenda());
            ps.setInt(5, m.getOrdem());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    m.setId(keys.getInt(1));
                }
            }
        }
    }

    List<Midia> listarPorNoticia(Connection con, int idNoticia) throws SQLException {
        String sql = "SELECT id, id_noticia, tipo, caminho, legenda, ordem "
                + "FROM noticia_midia WHERE id_noticia = ? ORDER BY tipo, ordem";
        List<Midia> lista = new ArrayList<>();
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idNoticia);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Midia m = new Midia(
                            TipoMidia.valueOf(rs.getString("tipo")),
                            rs.getString("caminho"),
                            rs.getString("legenda"),
                            rs.getInt("ordem"));
                    m.setId(rs.getInt("id"));
                    m.setIdNoticia(rs.getInt("id_noticia"));
                    lista.add(m);
                }
            }
        }
        return lista;
    }

    void excluirPorNoticia(Connection con, int idNoticia) throws SQLException {
        try (PreparedStatement ps = con.prepareStatement("DELETE FROM noticia_midia WHERE id_noticia = ?")) {
            ps.setInt(1, idNoticia);
            ps.executeUpdate();
        }
    }
}