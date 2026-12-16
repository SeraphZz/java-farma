package com.farmacia.dao;

import com.farmacia.model.Categoria;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class CategoriaDao extends BaseDao {
    public List<Categoria> listarTodos() {
        String sql = "SELECT * FROM categorias ORDER BY nome";
        return executar(c -> {
            List<Categoria> lista = new ArrayList<>();
            try (PreparedStatement ps = c.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Categoria cat = new Categoria();
                    cat.setId(rs.getInt("id"));
                    cat.setNome(rs.getString("nome"));
                    cat.setDescricao(rs.getString("descricao"));
                    lista.add(cat);
                }
            } catch (SQLException e) { throw new DaoException("Erro: " + e.getMessage(), e); }
            return lista;
        });
    }

    public int inserir(Categoria cat) {
        return executar(c -> {
            try (PreparedStatement ps = c.prepareStatement("INSERT INTO categorias (nome, descricao) VALUES (?,?)", Statement.RETURN_GENERATED_KEYS)) {
                ps.setString(1, cat.getNome());
                ps.setString(2, cat.getDescricao());
                ps.executeUpdate();
                try (ResultSet rs = ps.getGeneratedKeys()) { if (rs.next()) return rs.getInt(1); }
            } catch (SQLException e) { throw new DaoException("Erro ao inserir categoria: " + e.getMessage(), e); }
            return -1;
        });
    }
}
