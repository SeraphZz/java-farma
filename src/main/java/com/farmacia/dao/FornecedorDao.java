package com.farmacia.dao;

import com.farmacia.model.Fornecedor;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class FornecedorDao extends BaseDao {
    public List<Fornecedor> listarTodos() {
        String sql = "SELECT * FROM fornecedores ORDER BY razao_social";
        return executar(c -> {
            List<Fornecedor> lista = new ArrayList<>();
            try (PreparedStatement ps = c.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
                while (rs.next()) lista.add(mapear(rs));
            } catch (SQLException e) { throw new DaoException("Erro: " + e.getMessage(), e); }
            return lista;
        });
    }

    public Fornecedor buscarPorId(int id) {
        return executar(c -> {
            try (PreparedStatement ps = c.prepareStatement("SELECT * FROM fornecedores WHERE id=?")) {
                ps.setInt(1, id);
                try (ResultSet rs = ps.executeQuery()) { if (rs.next()) return mapear(rs); }
            } catch (SQLException e) { throw new DaoException("Erro: " + e.getMessage(), e); }
            return null;
        });
    }

    public boolean existeCnpj(String cnpj, Integer ignorarId) {
        if (cnpj == null || cnpj.trim().isEmpty()) return false;
        String sql = "SELECT COUNT(*) FROM fornecedores WHERE cnpj = ?" + (ignorarId != null ? " AND id <> ?" : "");
        return executar(c -> {
            try (PreparedStatement ps = c.prepareStatement(sql)) {
                ps.setString(1, cnpj);
                if (ignorarId != null) ps.setInt(2, ignorarId);
                try (ResultSet rs = ps.executeQuery()) { rs.next(); return rs.getInt(1) > 0; }
            } catch (SQLException e) { throw new DaoException("Erro: " + e.getMessage(), e); }
        });
    }

    public int inserir(Fornecedor f) {
        return executar(c -> {
            String sql = "INSERT INTO fornecedores (razao_social, nome_fantasia, cnpj, telefone, email, endereco, ativo) VALUES (?,?,?,?,?,?,?)";
            try (PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                ps.setString(1, f.getRazaoSocial());
                ps.setString(2, f.getNomeFantasia());
                ps.setString(3, f.getCnpj());
                ps.setString(4, f.getTelefone());
                ps.setString(5, f.getEmail());
                ps.setString(6, f.getEndereco());
                ps.setBoolean(7, f.isAtivo());
                ps.executeUpdate();
                try (ResultSet rs = ps.getGeneratedKeys()) { if (rs.next()) return rs.getInt(1); }
            } catch (SQLException e) { throw new DaoException("Erro ao inserir fornecedor: " + e.getMessage(), e); }
            return -1;
        });
    }

    public void atualizar(Fornecedor f) {
        executar(c -> {
            String sql = "UPDATE fornecedores SET razao_social=?, nome_fantasia=?, cnpj=?, telefone=?, email=?, endereco=?, ativo=? WHERE id=?";
            try (PreparedStatement ps = c.prepareStatement(sql)) {
                ps.setString(1, f.getRazaoSocial());
                ps.setString(2, f.getNomeFantasia());
                ps.setString(3, f.getCnpj());
                ps.setString(4, f.getTelefone());
                ps.setString(5, f.getEmail());
                ps.setString(6, f.getEndereco());
                ps.setBoolean(7, f.isAtivo());
                ps.setInt(8, f.getId());
                ps.executeUpdate();
            } catch (SQLException e) { throw new DaoException("Erro: " + e.getMessage(), e); }
            return null;
        });
    }

    private Fornecedor mapear(ResultSet rs) throws SQLException {
        Fornecedor f = new Fornecedor();
        f.setId(rs.getInt("id"));
        f.setRazaoSocial(rs.getString("razao_social"));
        f.setNomeFantasia(rs.getString("nome_fantasia"));
        f.setCnpj(rs.getString("cnpj"));
        f.setTelefone(rs.getString("telefone"));
        f.setEmail(rs.getString("email"));
        f.setEndereco(rs.getString("endereco"));
        f.setAtivo(rs.getBoolean("ativo"));
        return f;
    }
}
