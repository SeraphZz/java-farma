package com.farmacia.dao;

import com.farmacia.model.Funcionario;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class FuncionarioDao extends BaseDao {

    public List<Funcionario> listarTodos() {
        String sql = "SELECT f.*, t.nome AS turno_nome FROM funcionarios f LEFT JOIN turnos t ON f.turno_id = t.id ORDER BY f.nome_completo";
        return executar(c -> {
            List<Funcionario> lista = new ArrayList<>();
            try (PreparedStatement ps = c.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
                while (rs.next()) lista.add(mapear(rs));
            } catch (SQLException e) { throw new DaoException("Erro ao listar funcionarios: " + e.getMessage(), e); }
            return lista;
        });
    }

    public Funcionario buscarPorId(int id) {
        String sql = "SELECT f.*, t.nome AS turno_nome FROM funcionarios f LEFT JOIN turnos t ON f.turno_id = t.id WHERE f.id = ?";
        return executar(c -> {
            try (PreparedStatement ps = c.prepareStatement(sql)) {
                ps.setInt(1, id);
                try (ResultSet rs = ps.executeQuery()) { if (rs.next()) return mapear(rs); }
            } catch (SQLException e) { throw new DaoException("Erro ao buscar funcionario: " + e.getMessage(), e); }
            return null;
        });
    }

    public Funcionario buscarPorUsuarioId(int usuarioId) {
        String sql = "SELECT f.*, t.nome AS turno_nome FROM funcionarios f LEFT JOIN turnos t ON f.turno_id = t.id WHERE f.usuario_id = ?";
        return executar(c -> {
            try (PreparedStatement ps = c.prepareStatement(sql)) {
                ps.setInt(1, usuarioId);
                try (ResultSet rs = ps.executeQuery()) { if (rs.next()) return mapear(rs); }
            } catch (SQLException e) { throw new DaoException("Erro ao buscar funcionario: " + e.getMessage(), e); }
            return null;
        });
    }

    public boolean existeCpf(String cpf, Integer ignorarId) {
        String sql = "SELECT COUNT(*) FROM funcionarios WHERE cpf = ?" + (ignorarId != null ? " AND id <> ?" : "");
        return executar(c -> {
            try (PreparedStatement ps = c.prepareStatement(sql)) {
                ps.setString(1, cpf);
                if (ignorarId != null) ps.setInt(2, ignorarId);
                try (ResultSet rs = ps.executeQuery()) { rs.next(); return rs.getInt(1) > 0; }
            } catch (SQLException e) { throw new DaoException("Erro ao verificar CPF: " + e.getMessage(), e); }
        });
    }

    public boolean existeEmail(String email, Integer ignorarId) {
        String sql = "SELECT COUNT(*) FROM funcionarios WHERE email = ?" + (ignorarId != null ? " AND id <> ?" : "");
        return executar(c -> {
            try (PreparedStatement ps = c.prepareStatement(sql)) {
                ps.setString(1, email);
                if (ignorarId != null) ps.setInt(2, ignorarId);
                try (ResultSet rs = ps.executeQuery()) { rs.next(); return rs.getInt(1) > 0; }
            } catch (SQLException e) { throw new DaoException("Erro ao verificar email: " + e.getMessage(), e); }
        });
    }

    public int inserir(Connection c, Funcionario f) throws SQLException {
        String sql = "INSERT INTO funcionarios (usuario_id, nome_completo, cpf, telefone, email, data_admissao, cargo, turno_id, status) VALUES (?,?,?,?,?,?,?,?,?)";
        try (PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, f.getUsuarioId());
            ps.setString(2, f.getNomeCompleto());
            ps.setString(3, f.getCpf());
            ps.setString(4, f.getTelefone());
            ps.setString(5, f.getEmail());
            ps.setDate(6, Date.valueOf(f.getDataAdmissao()));
            ps.setString(7, f.getCargo());
            if (f.getTurnoId() != null) ps.setInt(8, f.getTurnoId()); else ps.setNull(8, Types.INTEGER);
            ps.setString(9, f.getStatus());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) { if (rs.next()) return rs.getInt(1); }
        }
        throw new SQLException("Falha ao inserir funcionario");
    }

    public void atualizar(Connection c, Funcionario f) throws SQLException {
        String sql = "UPDATE funcionarios SET nome_completo=?, cpf=?, telefone=?, email=?, data_admissao=?, cargo=?, turno_id=?, status=? WHERE id=?";
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, f.getNomeCompleto());
            ps.setString(2, f.getCpf());
            ps.setString(3, f.getTelefone());
            ps.setString(4, f.getEmail());
            ps.setDate(5, Date.valueOf(f.getDataAdmissao()));
            ps.setString(6, f.getCargo());
            if (f.getTurnoId() != null) ps.setInt(7, f.getTurnoId()); else ps.setNull(7, Types.INTEGER);
            ps.setString(8, f.getStatus());
            ps.setInt(9, f.getId());
            ps.executeUpdate();
        }
    }

    public void atualizarStatus(int id, String status) {
        executar(c -> {
            try (PreparedStatement ps = c.prepareStatement("UPDATE funcionarios SET status=? WHERE id=?")) {
                ps.setString(1, status); ps.setInt(2, id); ps.executeUpdate();
            } catch (SQLException e) { throw new DaoException("Erro ao atualizar status: " + e.getMessage(), e); }
            return null;
        });
    }

    public int countAtivos() {
        return executar(c -> {
            try (PreparedStatement ps = c.prepareStatement("SELECT COUNT(*) FROM funcionarios WHERE status='ATIVO'");
                 ResultSet rs = ps.executeQuery()) { rs.next(); return rs.getInt(1); }
            catch (SQLException e) { throw new DaoException("Erro: " + e.getMessage(), e); }
        });
    }

    public List<Funcionario> listarPorTurno(int turnoId) {
        String sql = "SELECT f.*, t.nome AS turno_nome FROM funcionarios f LEFT JOIN turnos t ON f.turno_id = t.id WHERE f.turno_id = ? ORDER BY f.nome_completo";
        return executar(c -> {
            List<Funcionario> lista = new ArrayList<>();
            try (PreparedStatement ps = c.prepareStatement(sql)) {
                ps.setInt(1, turnoId);
                try (ResultSet rs = ps.executeQuery()) { while (rs.next()) lista.add(mapear(rs)); }
            } catch (SQLException e) { throw new DaoException("Erro: " + e.getMessage(), e); }
            return lista;
        });
    }

    private Funcionario mapear(ResultSet rs) throws SQLException {
        Funcionario f = new Funcionario();
        f.setId(rs.getInt("id"));
        f.setUsuarioId(rs.getInt("usuario_id"));
        f.setNomeCompleto(rs.getString("nome_completo"));
        f.setCpf(rs.getString("cpf"));
        f.setTelefone(rs.getString("telefone"));
        f.setEmail(rs.getString("email"));
        Date d = rs.getDate("data_admissao");
        if (d != null) f.setDataAdmissao(d.toLocalDate());
        f.setCargo(rs.getString("cargo"));
        int tid = rs.getInt("turno_id");
        if (!rs.wasNull()) f.setTurnoId(tid);
        try { f.setTurnoNome(rs.getString("turno_nome")); } catch (SQLException ignored) {}
        f.setStatus(rs.getString("status"));
        Timestamp ts = rs.getTimestamp("criado_em");
        if (ts != null) f.setCriadoEm(ts.toLocalDateTime());
        return f;
    }
}
