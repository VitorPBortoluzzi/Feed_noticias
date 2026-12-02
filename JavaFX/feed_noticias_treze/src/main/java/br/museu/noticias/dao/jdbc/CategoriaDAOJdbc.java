package br.museu.noticias.dao.jdbc;

import br.museu.noticias.dao.CategoriaDAO;
import br.museu.noticias.dao.DaoException;
import br.museu.noticias.model.Categoria;
import br.museu.noticias.util.ConexaoFactory;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class CategoriaDAOJdbc implements CategoriaDAO {

    @Override
    public void salvar(Categoria c) {
        String sql = "INSERT INTO categoria (nome, ativa) VALUES (?, ?)";
        try (Connection con = ConexaoFactory.getConexao();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, c.getNome());
            ps.setBoolean(2, c.isAtiva());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    c.setId(keys.getInt(1));
                }
            }
        } catch (SQLException e) {
            throw new DaoException("Erro ao salvar categoria: " + e.getMessage(), e);
        }
    }

    @Override
    public void atualizar(Categoria c) {
        String sql = "UPDATE categoria SET nome = ?, ativa = ? WHERE id = ?";
        try (Connection con = ConexaoFactory.getConexao();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, c.getNome());
            ps.setBoolean(2, c.isAtiva());
            ps.setInt(3, c.getId());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DaoException("Erro ao atualizar categoria: " + e.getMessage(), e);
        }
    }

    @Override
    public Optional<Categoria> buscarPorId(int id) {
        String sql = "SELECT id, nome, ativa FROM categoria WHERE id = ?";
        try (Connection con = ConexaoFactory.getConexao();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(mapear(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new DaoException("Erro ao buscar categoria: " + e.getMessage(), e);
        }
    }

    @Override
    public Optional<Categoria> buscarPorNome(String nome) {
        String sql = "SELECT id, nome, ativa FROM categoria WHERE nome = ?";
        try (Connection con = ConexaoFactory.getConexao();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, nome == null ? "" : nome.trim());
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(mapear(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new DaoException("Erro ao buscar categoria: " + e.getMessage(), e);
        }
    }

    @Override
    public List<Categoria> listar() {
        return consultarLista("SELECT id, nome, ativa FROM categoria ORDER BY nome");
    }

    @Override
    public List<Categoria> listarAtivas() {
        return consultarLista("SELECT id, nome, ativa FROM categoria WHERE ativa = TRUE ORDER BY nome");
    }

    @Override
    public void alterarAtiva(int id, boolean ativa) {
        String sql = "UPDATE categoria SET ativa = ? WHERE id = ?";
        try (Connection con = ConexaoFactory.getConexao();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setBoolean(1, ativa);
            ps.setInt(2, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DaoException("Erro ao alterar categoria: " + e.getMessage(), e);
        }
    }

    private List<Categoria> consultarLista(String sql) {
        List<Categoria> lista = new ArrayList<>();
        try (Connection con = ConexaoFactory.getConexao();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(mapear(rs));
            }
        } catch (SQLException e) {
            throw new DaoException("Erro ao listar categorias: " + e.getMessage(), e);
        }
        return lista;
    }

    private Categoria mapear(ResultSet rs) throws SQLException {
        return new Categoria(rs.getInt("id"), rs.getString("nome"), rs.getBoolean("ativa"));
    }
}