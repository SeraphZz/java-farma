package com.farmacia.dao;

import com.farmacia.config.DatabaseConfig;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.function.Function;

public class BaseDao {
    protected <T> T executar(Function<Connection, T> acao) {
        try (Connection c = DatabaseConfig.getConnection()) {
            return acao.apply(c);
        } catch (SQLException e) {
            throw new DaoException("Erro de banco de dados: " + e.getMessage(), e);
        }
    }

    protected <T> T transacao(Function<Connection, T> acao) {
        Connection c = null;
        try {
            c = DatabaseConfig.getConnection();
            c.setAutoCommit(false);
            T r = acao.apply(c);
            c.commit();
            return r;
        } catch (Exception e) {
            if (c != null) try { c.rollback(); } catch (SQLException ignored) {}
            if (e instanceof DaoException) throw (DaoException) e;
            throw new DaoException("Erro na transacao: " + e.getMessage(), e);
        } finally {
            if (c != null) try { c.close(); } catch (SQLException ignored) {}
        }
    }
}
