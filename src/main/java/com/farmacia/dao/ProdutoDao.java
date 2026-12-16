package com.farmacia.dao;

import com.farmacia.model.Produto;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ProdutoDao extends BaseDao {

    public List<Produto> listarTodos() {
        String sql = "SELECT p.*, c.nome AS categoria_nome FROM produtos p LEFT JOIN categorias c ON p.categoria_id = c.id ORDER BY p.nome";
        return executar(c -> {
            List<Produto> lista = new ArrayList<>();
            try (PreparedStatement ps = c.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
                while (rs.next()) lista.add(mapear(rs));
            } catch (SQLException e) { throw new DaoException("Erro ao listar produtos: " + e.getMessage(), e); }
            return lista;
        });
    }

    public List<Produto> listarAtivos() {
        String sql = "SELECT p.*, c.nome AS categoria_nome FROM produtos p LEFT JOIN categorias c ON p.categoria_id = c.id WHERE p.status='ATIVO' ORDER BY p.nome";
        return executar(c -> {
            List<Produto> lista = new ArrayList<>();
            try (PreparedStatement ps = c.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
                while (rs.next()) lista.add(mapear(rs));
            } catch (SQLException e) { throw new DaoException("Erro: " + e.getMessage(), e); }
            return lista;
        });
    }

    public Produto buscarPorId(int id) {
        String sql = "SELECT p.*, c.nome AS categoria_nome FROM produtos p LEFT JOIN categorias c ON p.categoria_id = c.id WHERE p.id = ?";
        return executar(c -> {
            try (PreparedStatement ps = c.prepareStatement(sql)) {
                ps.setInt(1, id);
                try (ResultSet rs = ps.executeQuery()) { if (rs.next()) return mapear(rs); }
            } catch (SQLException e) { throw new DaoException("Erro ao buscar produto: " + e.getMessage(), e); }
            return null;
        });
    }

    public boolean existeCodigo(String codigo, Integer ignorarId) {
        String sql = "SELECT COUNT(*) FROM produtos WHERE codigo = ?" + (ignorarId != null ? " AND id <> ?" : "");
        return executar(c -> {
            try (PreparedStatement ps = c.prepareStatement(sql)) {
                ps.setString(1, codigo);
                if (ignorarId != null) ps.setInt(2, ignorarId);
                try (ResultSet rs = ps.executeQuery()) { rs.next(); return rs.getInt(1) > 0; }
            } catch (SQLException e) { throw new DaoException("Erro: " + e.getMessage(), e); }
        });
    }

    public int inserir(Produto p) {
        return executar(c -> {
            String sql = "INSERT INTO produtos (codigo, nome, descricao, categoria_id, codigo_barras, preco_custo, preco_venda, quantidade_estoque, estoque_minimo, data_validade, status) VALUES (?,?,?,?,?,?,?,?,?,?,?)";
            try (PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                preencher(ps, p);
                ps.executeUpdate();
                try (ResultSet rs = ps.getGeneratedKeys()) { if (rs.next()) return rs.getInt(1); }
            } catch (SQLException e) { throw new DaoException("Erro ao inserir produto: " + e.getMessage(), e); }
            return -1;
        });
    }

    public void atualizar(Produto p) {
        executar(c -> {
            String sql = "UPDATE produtos SET codigo=?, nome=?, descricao=?, categoria_id=?, codigo_barras=?, preco_custo=?, preco_venda=?, quantidade_estoque=?, estoque_minimo=?, data_validade=?, status=? WHERE id=?";
            try (PreparedStatement ps = c.prepareStatement(sql)) {
                int idx = preencher(ps, p);
                ps.setInt(idx, p.getId());
                ps.executeUpdate();
            } catch (SQLException e) { throw new DaoException("Erro ao atualizar produto: " + e.getMessage(), e); }
            return null;
        });
    }

    private int preencher(PreparedStatement ps, Produto p) throws SQLException {
        ps.setString(1, p.getCodigo());
        ps.setString(2, p.getNome());
        ps.setString(3, p.getDescricao());
        if (p.getCategoriaId() != null) ps.setInt(4, p.getCategoriaId()); else ps.setNull(4, Types.INTEGER);
        ps.setString(5, p.getCodigoBarras());
        ps.setBigDecimal(6, p.getPrecoCusto());
        ps.setBigDecimal(7, p.getPrecoVenda());
        ps.setInt(8, p.getQuantidadeEstoque());
        ps.setInt(9, p.getEstoqueMinimo());
        if (p.getDataValidade() != null) ps.setDate(10, Date.valueOf(p.getDataValidade())); else ps.setNull(10, Types.DATE);
        ps.setString(11, p.getStatus());
        return 12;
    }

    public void atualizarStatus(int id, String status) {
        executar(c -> {
            try (PreparedStatement ps = c.prepareStatement("UPDATE produtos SET status=? WHERE id=?")) {
                ps.setString(1, status); ps.setInt(2, id); ps.executeUpdate();
            } catch (SQLException e) { throw new DaoException("Erro: " + e.getMessage(), e); }
            return null;
        });
    }

    public int countAtivos() {
        return executar(c -> {
            try (PreparedStatement ps = c.prepareStatement("SELECT COUNT(*) FROM produtos WHERE status='ATIVO'");
                 ResultSet rs = ps.executeQuery()) { rs.next(); return rs.getInt(1); }
            catch (SQLException e) { throw new DaoException("Erro: " + e.getMessage(), e); }
        });
    }

    public List<Produto> listarEstoqueBaixo() {
        String sql = "SELECT p.*, c.nome AS categoria_nome FROM produtos p LEFT JOIN categorias c ON p.categoria_id = c.id WHERE p.status='ATIVO' AND p.quantidade_estoque <= p.estoque_minimo ORDER BY p.quantidade_estoque";
        return executar(c -> {
            List<Produto> lista = new ArrayList<>();
            try (PreparedStatement ps = c.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
                while (rs.next()) lista.add(mapear(rs));
            } catch (SQLException e) { throw new DaoException("Erro: " + e.getMessage(), e); }
            return lista;
        });
    }

    public List<Produto> listarProximosVencimento() {
        String sql = "SELECT p.*, c.nome AS categoria_nome FROM produtos p LEFT JOIN categorias c ON p.categoria_id = c.id WHERE p.status='ATIVO' AND p.data_validade IS NOT NULL AND p.data_validade <= DATE_ADD(CURDATE(), INTERVAL 30 DAY) ORDER BY p.data_validade";
        return executar(c -> {
            List<Produto> lista = new ArrayList<>();
            try (PreparedStatement ps = c.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
                while (rs.next()) lista.add(mapear(rs));
            } catch (SQLException e) { throw new DaoException("Erro: " + e.getMessage(), e); }
            return lista;
        });
    }

    public void baixarEstoque(Connection c, int produtoId, int quantidade) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement("UPDATE produtos SET quantidade_estoque = quantidade_estoque - ? WHERE id = ?")) {
            ps.setInt(1, quantidade);
            ps.setInt(2, produtoId);
            ps.executeUpdate();
        }
    }

    public void adicionarEstoque(Connection c, int produtoId, int quantidade) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement("UPDATE produtos SET quantidade_estoque = quantidade_estoque + ? WHERE id = ?")) {
            ps.setInt(1, quantidade);
            ps.setInt(2, produtoId);
            ps.executeUpdate();
        }
    }

    private Produto mapear(ResultSet rs) throws SQLException {
        Produto p = new Produto();
        p.setId(rs.getInt("id"));
        p.setCodigo(rs.getString("codigo"));
        p.setNome(rs.getString("nome"));
        p.setDescricao(rs.getString("descricao"));
        int cid = rs.getInt("categoria_id");
        if (!rs.wasNull()) p.setCategoriaId(cid);
        try { p.setCategoriaNome(rs.getString("categoria_nome")); } catch (SQLException ignored) {}
        p.setCodigoBarras(rs.getString("codigo_barras"));
        p.setPrecoCusto(rs.getBigDecimal("preco_custo"));
        p.setPrecoVenda(rs.getBigDecimal("preco_venda"));
        p.setQuantidadeEstoque(rs.getInt("quantidade_estoque"));
        p.setEstoqueMinimo(rs.getInt("estoque_minimo"));
        Date dv = rs.getDate("data_validade");
        if (dv != null) p.setDataValidade(dv.toLocalDate());
        p.setStatus(rs.getString("status"));
        return p;
    }
}
