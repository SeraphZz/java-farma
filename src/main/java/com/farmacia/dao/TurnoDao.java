package com.farmacia.dao;

import com.farmacia.model.Turno;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class TurnoDao extends BaseDao {

    public List<Turno> listarTodos() {
        String sql = "SELECT * FROM turnos ORDER BY nome";
        return executar(c -> {
            List<Turno> lista = new ArrayList<>();
            try (PreparedStatement ps = c.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
                while (rs.next()) lista.add(mapear(rs));
            } catch (SQLException e) { throw new DaoException("Erro ao listar turnos: " + e.getMessage(), e); }
            return lista;
        });
    }

    public Turno buscarPorId(int id) {
        String sql = "SELECT * FROM turnos WHERE id = ?";
        return executar(c -> {
            try (PreparedStatement ps = c.prepareStatement(sql)) {
                ps.setInt(1, id);
                try (ResultSet rs = ps.executeQuery()) { if (rs.next()) return mapear(rs); }
            } catch (SQLException e) { throw new DaoException("Erro ao buscar turno: " + e.getMessage(), e); }
            return null;
        });
    }

    public boolean existeNome(String nome, Integer ignorarId) {
        String sql = "SELECT COUNT(*) FROM turnos WHERE nome = ?" + (ignorarId != null ? " AND id <> ?" : "");
        return executar(c -> {
            try (PreparedStatement ps = c.prepareStatement(sql)) {
                ps.setString(1, nome);
                if (ignorarId != null) ps.setInt(2, ignorarId);
                try (ResultSet rs = ps.executeQuery()) { rs.next(); return rs.getInt(1) > 0; }
            } catch (SQLException e) { throw new DaoException("Erro: " + e.getMessage(), e); }
        });
    }

    public int inserir(Turno t) {
        return executar(c -> {
            String sql = "INSERT INTO turnos (nome, hora_inicio, hora_fim, dias_semana, ativo) VALUES (?,?,?,?,?)";
            try (PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                ps.setString(1, t.getNome());
                ps.setTime(2, Time.valueOf(t.getHoraInicio()));
                ps.setTime(3, Time.valueOf(t.getHoraFim()));
                ps.setString(4, t.getDiasSemana());
                ps.setBoolean(5, t.isAtivo());
                ps.executeUpdate();
                try (ResultSet rs = ps.getGeneratedKeys()) { if (rs.next()) return rs.getInt(1); }
            } catch (SQLException e) { throw new DaoException("Erro ao inserir turno: " + e.getMessage(), e); }
            return -1;
        });
    }

    public void atualizar(Turno t) {
        executar(c -> {
            String sql = "UPDATE turnos SET nome=?, hora_inicio=?, hora_fim=?, dias_semana=?, ativo=? WHERE id=?";
            try (PreparedStatement ps = c.prepareStatement(sql)) {
                ps.setString(1, t.getNome());
                ps.setTime(2, Time.valueOf(t.getHoraInicio()));
                ps.setTime(3, Time.valueOf(t.getHoraFim()));
                ps.setString(4, t.getDiasSemana());
                ps.setBoolean(5, t.isAtivo());
                ps.setInt(6, t.getId());
                ps.executeUpdate();
            } catch (SQLException e) { throw new DaoException("Erro ao atualizar turno: " + e.getMessage(), e); }
            return null;
        });
    }

    private Turno mapear(ResultSet rs) throws SQLException {
        Turno t = new Turno();
        t.setId(rs.getInt("id"));
        t.setNome(rs.getString("nome"));
        Time hi = rs.getTime("hora_inicio");
        if (hi != null) t.setHoraInicio(hi.toLocalTime());
        Time hf = rs.getTime("hora_fim");
        if (hf != null) t.setHoraFim(hf.toLocalTime());
        t.setDiasSemana(rs.getString("dias_semana"));
        t.setAtivo(rs.getBoolean("ativo"));
        return t;
    }
}
