package com.farmacia.dao;

import com.farmacia.model.ItemPedido;
import com.farmacia.model.Pedido;
import com.farmacia.model.Produto;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class PedidoDao extends BaseDao {

    public int inserir(Pedido pedido, List<ItemPedido> itens) {
        return transacao(c -> {
            try {
                String sql = "INSERT INTO pedidos (funcionario_id, cliente_nome, cliente_contato, valor_total, status, observacoes) VALUES (?,?,?,?,?,?)";
                int pedidoId;
                try (PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                    ps.setInt(1, pedido.getFuncionarioId());
                    ps.setString(2, pedido.getClienteNome());
                    ps.setString(3, pedido.getClienteContato());
                    ps.setBigDecimal(4, pedido.getValorTotal());
                    ps.setString(5, pedido.getStatus());
                    ps.setString(6, pedido.getObservacoes());
                    ps.executeUpdate();
                    try (ResultSet rs = ps.getGeneratedKeys()) { rs.next(); pedidoId = rs.getInt(1); }
                }
                String itemSql = "INSERT INTO itens_pedido (pedido_id, produto_id, quantidade, valor_unitario, subtotal) VALUES (?,?,?,?,?)";
                ProdutoDao produtoDao = new ProdutoDao();
                try (PreparedStatement ips = c.prepareStatement(itemSql)) {
                    for (ItemPedido it : itens) {
                        ips.setInt(1, pedidoId);
                        ips.setInt(2, it.getProdutoId());
                        ips.setInt(3, it.getQuantidade());
                        ips.setBigDecimal(4, it.getValorUnitario());
                        ips.setBigDecimal(5, it.getSubtotal());
                        ips.addBatch();
                        produtoDao.baixarEstoque(c, it.getProdutoId(), it.getQuantidade());
                    }
                    ips.executeBatch();
                }
                return pedidoId;
            } catch (SQLException e) {
                throw new DaoException("Erro ao inserir pedido: " + e.getMessage(), e);
            }
        });
    }

    public List<Pedido> listarTodos() {
        String sql = "SELECT p.*, f.nome_completo AS func_nome FROM pedidos p LEFT JOIN funcionarios f ON p.funcionario_id = f.id ORDER BY p.data_pedido DESC";
        return executar(c -> {
            List<Pedido> lista = new ArrayList<>();
            try (PreparedStatement ps = c.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
                while (rs.next()) lista.add(mapear(rs));
            } catch (SQLException e) { throw new DaoException("Erro: " + e.getMessage(), e); }
            return lista;
        });
    }

    public Pedido buscarPorId(int id) {
        String sql = "SELECT p.*, f.nome_completo AS func_nome FROM pedidos p LEFT JOIN funcionarios f ON p.funcionario_id = f.id WHERE p.id = ?";
        Pedido pedido = executar(c -> {
            try (PreparedStatement ps = c.prepareStatement(sql)) {
                ps.setInt(1, id);
                try (ResultSet rs = ps.executeQuery()) { if (rs.next()) return mapear(rs); }
            } catch (SQLException e) { throw new DaoException("Erro: " + e.getMessage(), e); }
            return null;
        });
        if (pedido != null) {
            pedido.setItens(listarItens(id));
        }
        return pedido;
    }

    public List<ItemPedido> listarItens(int pedidoId) {
        String sql = "SELECT i.*, pr.nome AS produto_nome FROM itens_pedido i LEFT JOIN produtos pr ON i.produto_id = pr.id WHERE i.pedido_id = ?";
        return executar(c -> {
            List<ItemPedido> lista = new ArrayList<>();
            try (PreparedStatement ps = c.prepareStatement(sql)) {
                ps.setInt(1, pedidoId);
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        ItemPedido it = new ItemPedido();
                        it.setId(rs.getInt("id"));
                        it.setPedidoId(rs.getInt("pedido_id"));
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
        executar(c -> {
            try (PreparedStatement ps = c.prepareStatement("UPDATE pedidos SET status=? WHERE id=?")) {
                ps.setString(1, status); ps.setInt(2, id); ps.executeUpdate();
            } catch (SQLException e) { throw new DaoException("Erro: " + e.getMessage(), e); }
            return null;
        });
    }

    public int countTotal() {
        return executar(c -> {
            try (PreparedStatement ps = c.prepareStatement("SELECT COUNT(*) FROM pedidos");
                 ResultSet rs = ps.executeQuery()) { rs.next(); return rs.getInt(1); }
            catch (SQLException e) { throw new DaoException("Erro: " + e.getMessage(), e); }
        });
    }

    public List<Pedido> listarRecentes(int limite) {
        String sql = "SELECT p.*, f.nome_completo AS func_nome FROM pedidos p LEFT JOIN funcionarios f ON p.funcionario_id = f.id ORDER BY p.data_pedido DESC LIMIT ?";
        return executar(c -> {
            List<Pedido> lista = new ArrayList<>();
            try (PreparedStatement ps = c.prepareStatement(sql)) {
                ps.setInt(1, limite);
                try (ResultSet rs = ps.executeQuery()) { while (rs.next()) lista.add(mapear(rs)); }
            } catch (SQLException e) { throw new DaoException("Erro: " + e.getMessage(), e); }
            return lista;
        });
    }

    private Pedido mapear(ResultSet rs) throws SQLException {
        Pedido p = new Pedido();
        p.setId(rs.getInt("id"));
        Timestamp ts = rs.getTimestamp("data_pedido");
        if (ts != null) p.setDataPedido(ts.toLocalDateTime());
        p.setFuncionarioId(rs.getInt("funcionario_id"));
        try { p.setFuncionarioNome(rs.getString("func_nome")); } catch (SQLException ignored) {}
        p.setClienteNome(rs.getString("cliente_nome"));
        p.setClienteContato(rs.getString("cliente_contato"));
        p.setValorTotal(rs.getBigDecimal("valor_total"));
        p.setStatus(rs.getString("status"));
        p.setObservacoes(rs.getString("observacoes"));
        return p;
    }
}
