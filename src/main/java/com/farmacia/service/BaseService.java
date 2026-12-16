package com.farmacia.service;

import com.farmacia.dao.DaoException;
import com.farmacia.config.DatabaseConfig;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.function.Function;

public abstract class BaseService {
    protected <T> T transacao(Function<Connection, T> acao) {
        Connection c = null;
        try {
            c = DatabaseConfig.getConnection();
            c.setAutoCommit(false);
            T r = acao.apply(c);
            c.commit();
            return r;
        } catch (ServiceException e) {
            if (c != null) try { c.rollback(); } catch (SQLException ignored) {}
            throw e;
        } catch (DaoException e) {
            if (c != null) try { c.rollback(); } catch (SQLException ignored) {}
            throw new ServiceException(mensagemAmigavel(e));
        } catch (Exception e) {
            if (c != null) try { c.rollback(); } catch (SQLException ignored) {}
            throw new ServiceException(mensagemAmigavel(e));
        } finally {
            if (c != null) try { c.close(); } catch (SQLException ignored) {}
        }
    }

    protected String mensagemAmigavel(Exception e) {
        String m = e.getMessage();
        if (m == null) return "Nao foi possivel concluir a operacao.";
        if (m.contains("Duplicate entry")) return "Registro duplicado.";
        if (m.contains("foreign key")) return "Registro possui vinculos e nao pode ser alterado.";
        return "Nao foi possivel concluir a operacao.";
    }
}
