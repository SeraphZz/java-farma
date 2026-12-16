package com.farmacia.dao;

import com.farmacia.model.Gerente;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class GerenteDao extends BaseDao {

    public List<Gerente> listarTodos() {
        String sql = "SELECT * FROM gerentes ORDER BY nome_completo";
        return executar(c -> {
            List<Gerente> lista = new ArrayList<>();
            try (PreparedStatement ps = c.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
                while (rs.next()) lista.add(mapear(rs));
            } catch (SQLException e) { throw new DaoException("Erro ao listar gerentes: " + e.getMessage(), e); }
            return lista;
        });
    }

    public Gerente buscarPorId(int id) {
        String sql = "SELECT * FROM gerentes WHERE id = ?";
        return executar(c -> {
            try (PreparedStatement ps = c.prepareStatement(sql)) {
                ps.setInt(1, id);
                try (ResultSet rs = ps.executeQuery()) { if (rs.next()) return mapear(rs); }
            } catch (SQLException e) { throw new DaoException("Erro ao buscar gerente: " + e.getMessage(), e); }
            return null;
        });
    }

    public boolean existeCpf(String cpf, Integer ignorarId) {
        String sql = "SELECT COUNT(*) FROM gerentes WHERE cpf = ?" + (ignorarId != null ? " AND id <> ?" : "");
        return executar(c -> {
            try (PreparedStatement ps = c.prepareStatement(sql)) {
                ps.setString(1, cpf);
                if (ignorarId != null) ps.setInt(2, ignorarId);
                try (ResultSet rs = ps.executeQuery()) { rs.next(); return rs.getInt(1) > 0; }
            } catch (SQLException e) { throw new DaoException("Erro: " + e.getMessage(), e); }
        });
    }

    public boolean existeEmail(String email, Integer ignorarId) {
        String sql = "SELECT COUNT(*) FROM gerentes WHERE email = ?" + (ignorarId != null ? " AND id <> ?" : "");
        return executar(c -> {
            try (PreparedStatement ps = c.prepareStatement(sql)) {
                ps.setString(1, email);
                if (ignorarId != null) ps.setInt(2, ignorarId);
                try (ResultSet rs = ps.executeQuery()) { rs.next(); return rs.getInt(1) > 0; }
            } catch (SQLException e) { throw new DaoException("Erro: " + e.getMessage(), e); }
        });
    }

    public int inserir(Connection c, Gerente g) throws SQLException {
        String sql = "INSERT INTO gerentes (usuario_id, nome_completo, cpf, telefone, email, data_admissao, status) VALUES (?,?,?,?,?,?,?)";
        try (PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, g.getUsuarioId());
            ps.setString(2, g.getNomeCompleto());
            ps.setString(3, g.getCpf());
            ps.setString(4, g.getTelefone());
            ps.setString(5, g.getEmail());
            ps.setDate(6, Date.valueOf(g.getDataAdmissao()));
            ps.setString(7, g.getStatus());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) { if (rs.next()) return rs.getInt(1); }
        }
        throw new SQLException("Falha ao inserir gerente");
    }

    public void atualizar(Connection c, Gerente g) throws SQLException {
        String sql = "UPDATE gerentes SET nome_completo=?, cpf=?, telefone=?, email=?, data_admissao=?, status=? WHERE id=?";
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, g.getNomeCompleto());
            ps.setString(2, g.getCpf());
            ps.setString(3, g.getTelefone());
            ps.setString(4, g.getEmail());
            ps.setDate(5, Date.valueOf(g.getDataAdmissao()));
            ps.setString(6, g.getStatus());
            ps.setInt(7, g.getId());
            ps.executeUpdate();
        }
    }

    private Gerente mapear(ResultSet rs) throws SQLException {
        Gerente g = new Gerente();
        g.setId(rs.getInt("id"));
        g.setUsuarioId(rs.getInt("usuario_id"));
        g.setNomeCompleto(rs.getString("nome_completo"));
        g.setCpf(rs.getString("cpf"));
        g.setTelefone(rs.getString("telefone"));
        g.setEmail(rs.getString("email"));
        Date d = rs.getDate("data_admissao");
        if (d != null) g.setDataAdmissao(d.toLocalDate());
        g.setStatus(rs.getString("status"));
        return g;
    }
}
