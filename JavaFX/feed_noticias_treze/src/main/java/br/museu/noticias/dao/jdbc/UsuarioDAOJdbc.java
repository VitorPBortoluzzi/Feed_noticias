package br.museu.noticias.dao.jdbc;

import br.museu.noticias.dao.DaoException;
import br.museu.noticias.dao.UsuarioDAO;
import br.museu.noticias.model.Perfil;
import br.museu.noticias.model.Usuario;
import br.museu.noticias.util.ConexaoFactory;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class UsuarioDAOJdbc implements UsuarioDAO {

    // A foto NAO vem aqui (pesada); so um indicador de que existe.
    private static final String COLUNAS =
            "id, nome, email, senha_hash, perfil, ativo, data_cadastro, "
                    + "biografia, (foto IS NOT NULL) AS tem_foto";

    @Override
    public void salvar(Usuario u) {
        String sql = "INSERT INTO usuario (nome, email, senha_hash, perfil, ativo) VALUES (?, ?, ?, ?, ?)";
        try (Connection con = ConexaoFactory.getConexao();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, u.getNome());
            ps.setString(2, u.getEmail());
            ps.setString(3, u.getSenhaHash());
            ps.setString(4, u.getPerfil().name());
            ps.setBoolean(5, u.isAtivo());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    u.setId(keys.getInt(1));
                }
            }
        } catch (SQLException e) {
            throw new DaoException("Erro ao salvar usuário: " + e.getMessage(), e);
        }
    }

    @Override
    public void atualizar(Usuario u) {
        String sql = "UPDATE usuario SET nome = ?, email = ?, perfil = ?, ativo = ? WHERE id = ?";
        try (Connection con = ConexaoFactory.getConexao();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, u.getNome());
            ps.setString(2, u.getEmail());
            ps.setString(3, u.getPerfil().name());
            ps.setBoolean(4, u.isAtivo());
            ps.setInt(5, u.getId());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DaoException("Erro ao atualizar usuário: " + e.getMessage(), e);
        }
    }

    @Override
    public Optional<Usuario> buscarPorId(int id) {
        return buscarUm("SELECT " + COLUNAS + " FROM usuario WHERE id = ?", String.valueOf(id), true);
    }

    @Override
    public Optional<Usuario> buscarPorEmail(String email) {
        return buscarUm("SELECT " + COLUNAS + " FROM usuario WHERE email = ?",
                email == null ? "" : email.trim().toLowerCase(), false);
    }

    @Override
    public List<Usuario> listar() {
        String sql = "SELECT " + COLUNAS + " FROM usuario ORDER BY nome";
        List<Usuario> lista = new ArrayList<>();
        try (Connection con = ConexaoFactory.getConexao();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(mapear(rs));
            }
        } catch (SQLException e) {
            throw new DaoException("Erro ao listar usuários: " + e.getMessage(), e);
        }
        return lista;
    }

    @Override
    public boolean existeEmail(String email) {
        String sql = "SELECT 1 FROM usuario WHERE email = ?";
        try (Connection con = ConexaoFactory.getConexao();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, email == null ? "" : email.trim().toLowerCase());
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            throw new DaoException("Erro ao verificar e-mail: " + e.getMessage(), e);
        }
    }

    @Override
    public void alterarAtivo(int id, boolean ativo) {
        String sql = "UPDATE usuario SET ativo = ? WHERE id = ?";
        try (Connection con = ConexaoFactory.getConexao();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setBoolean(1, ativo);
            ps.setInt(2, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DaoException("Erro ao alterar situação do usuário: " + e.getMessage(), e);
        }
    }

    @Override
    public void atualizarSenha(int id, String novoHash) {
        String sql = "UPDATE usuario SET senha_hash = ? WHERE id = ?";
        try (Connection con = ConexaoFactory.getConexao();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, novoHash);
            ps.setInt(2, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DaoException("Erro ao atualizar senha: " + e.getMessage(), e);
        }
    }

    @Override
    public int contarPorPerfil(Perfil perfil) {
        String sql = "SELECT COUNT(*) FROM usuario WHERE perfil = ?";
        try (Connection con = ConexaoFactory.getConexao();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, perfil.name());
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        } catch (SQLException e) {
            throw new DaoException("Erro ao contar usuários: " + e.getMessage(), e);
        }
    }

    // ---------- foto e biografia ----------

    @Override
    public Optional<byte[]> buscarFoto(int id) {
        String sql = "SELECT foto FROM usuario WHERE id = ?";
        try (Connection con = ConexaoFactory.getConexao();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.ofNullable(rs.getBytes("foto")) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new DaoException("Erro ao buscar foto: " + e.getMessage(), e);
        }
    }

    @Override
    public void atualizarFoto(int id, byte[] foto) {
        String sql = "UPDATE usuario SET foto = ? WHERE id = ?";
        try (Connection con = ConexaoFactory.getConexao();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setBytes(1, foto);   // null grava NULL (remove a foto)
            ps.setInt(2, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DaoException("Erro ao atualizar foto: " + e.getMessage(), e);
        }
    }

    @Override
    public void atualizarBiografia(int id, String biografia) {
        String sql = "UPDATE usuario SET biografia = ? WHERE id = ?";
        try (Connection con = ConexaoFactory.getConexao();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, biografia);
            ps.setInt(2, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DaoException("Erro ao atualizar biografia: " + e.getMessage(), e);
        }
    }

    // ---------- auxiliares ----------

    private Optional<Usuario> buscarUm(String sql, String valor, boolean numerico) {
        try (Connection con = ConexaoFactory.getConexao();
             PreparedStatement ps = con.prepareStatement(sql)) {
            if (numerico) {
                ps.setInt(1, Integer.parseInt(valor));
            } else {
                ps.setString(1, valor);
            }
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(mapear(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new DaoException("Erro ao buscar usuário: " + e.getMessage(), e);
        }
    }

    private Usuario mapear(ResultSet rs) throws SQLException {
        Usuario u = new Usuario();
        u.setId(rs.getInt("id"));
        u.setNome(rs.getString("nome"));
        u.setEmail(rs.getString("email"));
        u.setSenhaHash(rs.getString("senha_hash"));
        u.setPerfil(Perfil.valueOf(rs.getString("perfil")));
        u.setAtivo(rs.getBoolean("ativo"));
        u.setBiografia(rs.getString("biografia"));
        u.setTemFoto(rs.getBoolean("tem_foto"));
        Timestamp ts = rs.getTimestamp("data_cadastro");
        if (ts != null) {
            u.setDataCadastro(ts.toLocalDateTime());
        }
        return u;
    }
}