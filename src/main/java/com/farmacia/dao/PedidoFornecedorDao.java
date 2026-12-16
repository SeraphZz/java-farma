package com.farmacia.dao;

import com.farmacia.model.ItemPedidoFornecedor;
import com.farmacia.model.PedidoFornecedor;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class PedidoFornecedorDao extends BaseDao {

    public int inserir(PedidoFornecedor pedido, List<ItemPedidoFornecedor> itens) {
        return transacao(c -> {
            try {
                String sql = "INSERT INTO pedidos_fornecedores (fornecedor_id, valor_total, status, observacoes) VALUES (?,?,?,?)";
                int id;
                try (PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                    ps.setInt(1, pedido.getFornecedorId());
                    ps.setBigDecimal(2, pedido.getValorTotal());
                    ps.setString(3, pedido.getStatus());
                    ps.setString(4, pedido.getObservacoes());
                    ps.executeUpdate();
                    try (ResultSet rs = ps.getGeneratedKeys()) { rs.next(); id = rs.getInt(1); }
                }
                String itemSql = "INSERT INTO itens_pedido_fornecedor (pedido_fornecedor_id, produto_id, quantidade, valor_unitario, subtotal) VALUES (?,?,?,?,?)";
                try (PreparedStatement ips = c.prepareStatement(itemSql)) {
                    for (ItemPedidoFornecedor it : itens) {
                        ips.setInt(1, id);
                        ips.setInt(2, it.getProdutoId());
                        ips.setInt(3, it.getQuantidade());
                        ips.setBigDecimal(4, it.getValorUnitario());
                        ips.setBigDecimal(5, it.getSubtotal());
                        ips.addBatch();
                    }
                    ips.executeBatch();
                }
                return id;
            } catch (SQLException e) {
                throw new DaoException("Erro ao inserir pedido de fornecedor: " + e.getMessage(), e);
            }
        });
    }

    public List<PedidoFornecedor> listarTodos() {
        String sql = "SELECT pf.*, f.razao_social AS forn_nome FROM pedidos_fornecedores pf LEFT JOIN fornecedores f ON pf.fornecedor_id = f.id ORDER BY pf.data_pedido DESC";
        return executar(c -> {
            List<PedidoFornecedor> lista = new ArrayList<>();
            try (PreparedStatement ps = c.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
                while (rs.next()) lista.add(mapear(rs));
            } catch (SQLException e) { throw new DaoException("Erro: " + e.getMessage(), e); }
            return lista;
        });
    }

    public PedidoFornecedor buscarPorId(int id) {
        String sql = "SELECT pf.*, f.razao_social AS forn_nome FROM pedidos_fornecedores pf LEFT JOIN fornecedores f ON pf.fornecedor_id = f.id WHERE pf.id = ?";
        PedidoFornecedor pf = executar(c -> {
            try (PreparedStatement ps = c.prepareStatement(sql)) {
                ps.setInt(1, id);
                try (ResultSet rs = ps.executeQuery()) { if (rs.next()) return mapear(rs); }
            } catch (SQLException e) { throw new DaoException("Erro: " + e.getMessage(), e); }
            return null;
        });
        if (pf != null) pf.setItens(listarItens(id));
        return pf;
    }

    public List<ItemPedidoFornecedor> listarItens(int pedidoId) {
        String sql = "SELECT i.*, pr.nome AS produto_nome FROM itens_pedido_fornecedor i LEFT JOIN produtos pr ON i.produto_id = pr.id WHERE i.pedido_fornecedor_id = ?";
        return executar(c -> {
            List<ItemPedidoFornecedor> lista = new ArrayList<>();
            try (PreparedStatement ps = c.prepareStatement(sql)) {
                ps.setInt(1, pedidoId);
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        ItemPedidoFornecedor it = new ItemPedidoFornecedor();
                        it.setId(rs.getInt("id"));
                        it.setPedidoFornecedorId(rs.getInt("pedido_fornecedor_id"));
                        it.setProdutoId(rs.getInt("produto_id"));
                        it.setProdutoNome(rs.getString("produto_nome"));
                        it.setQuantidade(rs.getInt("quantidade"));
                        it.setValorUnitario(rs.getBigDecimal("valor_unitario"));
                        it.setSubtotal(rs.getBigDecimal("subtotal"));
                        lista.add(it);
                    }
                }
            } catch (SQLException e) { throw new DaoException("Erro: " + e.getMessage(), e); }
            return lista;
        });
    }

    public void atualizarStatus(int id, String status) {
        transacao(c -> {
            try {
                String atual;
                try (PreparedStatement ps = c.prepareStatement("SELECT status FROM pedidos_fornecedores WHERE id = ? FOR UPDATE")) {
                    ps.setInt(1, id);
                    try (ResultSet rs = ps.executeQuery()) { rs.next(); atual = rs.getString(1); }
                }
                try (PreparedStatement ps = c.prepareStatement("UPDATE pedidos_fornecedores SET status=? WHERE id=?")) {
                    ps.setString(1, status); ps.setInt(2, id); ps.executeUpdate();
                }
                if ("RECEBIDO".equals(status) && !"RECEBIDO".equals(atual)) {
                    ProdutoDao produtoDao = new ProdutoDao();
                    for (ItemPedidoFornecedor it : listarItens(id)) {
                        produtoDao.adicionarEstoque(c, it.getProdutoId(), it.getQuantidade());
                    }
                }
                return null;
            } catch (SQLException e) {
                throw new DaoException("Erro ao atualizar status: " + e.getMessage(), e);
            }
        });
    }

    public int countTotal() {
        return executar(c -> {
            try (PreparedStatement ps = c.prepareStatement("SELECT COUNT(*) FROM pedidos_fornecedores");
                 ResultSet rs = ps.executeQuery()) { rs.next(); return rs.getInt(1); }
            catch (SQLException e) { throw new DaoException("Erro: " + e.getMessage(), e); }
        });
    }

    private PedidoFornecedor mapear(ResultSet rs) throws SQLException {
        PedidoFornecedor pf = new PedidoFornecedor();
        pf.setId(rs.getInt("id"));
        pf.setFornecedorId(rs.getInt("fornecedor_id"));
        try { pf.setFornecedorNome(rs.getString("forn_nome")); } catch (SQLException ignored) {}
        Timestamp ts = rs.getTimestamp("data_pedido");
        if (ts != null) pf.setDataPedido(ts.toLocalDateTime());
        pf.setValorTotal(rs.getBigDecimal("valor_total"));
        pf.setStatus(rs.getString("status"));
        pf.setObservacoes(rs.getString("observacoes"));
        return pf;
    }
}
