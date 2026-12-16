package com.farmacia.dao;

import java.sql.PreparedStatement;
import java.sql.SQLException;

public class AuditoriaDao extends BaseDao {

    public void registrar(Integer usuarioId, String acao, String entidade, Integer entidadeId, String descricao) {
        executar(c -> {
            String sql = "INSERT INTO auditoria (usuario_id, acao, entidade, entidade_id, descricao) VALUES (?,?,?,?,?)";
            try (PreparedStatement ps = c.prepareStatement(sql)) {
                if (usuarioId != null) ps.setInt(1, usuarioId); else ps.setNull(1, java.sql.Types.INTEGER);
                ps.setString(2, acao);
                ps.setString(3, entidade);
                if (entidadeId != null) ps.setInt(4, entidadeId); else ps.setNull(4, java.sql.Types.INTEGER);
                ps.setString(5, descricao);
                ps.executeUpdate();
            } catch (SQLException e) { throw new DaoException("Erro ao registrar auditoria: " + e.getMessage(), e); }
            return null;
        });
    }
}
