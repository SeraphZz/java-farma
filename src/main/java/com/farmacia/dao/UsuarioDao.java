package com.farmacia.dao;

import com.farmacia.model.Perfil;
import com.farmacia.model.Usuario;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class UsuarioDao extends BaseDao {

    public Usuario buscarPorEmail(String email) {
        String sql = "SELECT id, nome, email, senha_hash, perfil, ativo, criado_em FROM usuarios WHERE email = ?";
        return executar(c -> {
            try (PreparedStatement ps = c.prepareStatement(sql)) {
                ps.setString(1, email);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) return mapear(rs);
                }
            } catch (SQLException e) {
                throw new DaoException("Erro ao buscar usuario: " + e.getMessage(), e);
            }
            return null;
        });
    }

    public Usuario buscarPorId(int id) {
        String sql = "SELECT id, nome, email, senha_hash, perfil, ativo, criado_em FROM usuarios WHERE id = ?";
        return executar(c -> {
            try (PreparedStatement ps = c.prepareStatement(sql)) {
                ps.setInt(1, id);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) return mapear(rs);
                }
            } catch (SQLException e) {
                throw new DaoException("Erro ao buscar usuario: " + e.getMessage(), e);
            }
            return null;
        });
    }

    public List<Usuario> listarTodos() {
        String sql = "SELECT id, nome, email, senha_hash, perfil, ativo, criado_em FROM usuarios ORDER BY nome";
        return executar(c -> {
            List<Usuario> lista = new ArrayList<>();
            try (PreparedStatement ps = c.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
                while (rs.next()) lista.add(mapear(rs));
            } catch (SQLException e) {
                throw new DaoException("Erro ao listar usuarios: " + e.getMessage(), e);
            }
            return lista;
        });
    }

    public int inserir(Connection c, Usuario u) throws SQLException {
        String sql = "INSERT INTO usuarios (nome, email, senha_hash, perfil, ativo) VALUES (?, ?, ?, ?, ?)";
        try (PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, u.getNome());
            ps.setString(2, u.getEmail());
            ps.setString(3, u.getSenhaHash());
            ps.setString(4, u.getPerfil().name());
            ps.setBoolean(5, u.isAtivo());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) return rs.getInt(1);
            }
        }
        throw new SQLException("Falha ao inserir usuario");
    }

    public void atualizarSenha(int usuarioId, String senhaHash) {
        executar(c -> {
            try (PreparedStatement ps = c.prepareStatement("UPDATE usuarios SET senha_hash = ? WHERE id = ?")) {
                ps.setString(1, senhaHash);
                ps.setInt(2, usuarioId);
                ps.executeUpdate();
            } catch (SQLException e) {
                throw new DaoException("Erro ao atualizar senha: " + e.getMessage(), e);
            }
            return null;
        });
    }

    public void definirAtivo(int usuarioId, boolean ativo) {
        executar(c -> {
            try (PreparedStatement ps = c.prepareStatement("UPDATE usuarios SET ativo = ? WHERE id = ?")) {
                ps.setBoolean(1, ativo);
                ps.setInt(2, usuarioId);
                ps.executeUpdate();
            } catch (SQLException e) {
                throw new DaoException("Erro ao atualizar status: " + e.getMessage(), e);
            }
            return null;
        });
    }

    public int inserir(Usuario u) {
        return executar(c -> {
            try { return inserir(c, u); }
            catch (SQLException e) { throw new DaoException("Erro ao inserir usuario: " + e.getMessage(), e); }
        });
    }

    private Usuario mapear(ResultSet rs) throws SQLException {
        Usuario u = new Usuario();
        u.setId(rs.getInt("id"));
        u.setNome(rs.getString("nome"));
        u.setEmail(rs.getString("email"));
        u.setSenhaHash(rs.getString("senha_hash"));
        u.setPerfil(Perfil.valueOf(rs.getString("perfil")));
        u.setAtivo(rs.getBoolean("ativo"));
        Timestamp ts = rs.getTimestamp("criado_em");
        if (ts != null) u.setCriadoEm(ts.toLocalDateTime());
        return u;
    }
}
