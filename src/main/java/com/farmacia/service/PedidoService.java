package com.farmacia.service;

import com.farmacia.dao.AuditoriaDao;
import com.farmacia.dao.PedidoDao;
import com.farmacia.dao.ProdutoDao;
import com.farmacia.model.ItemPedido;
import com.farmacia.model.Pedido;
import com.farmacia.model.Produto;
import com.farmacia.security.Sessao;
import com.farmacia.util.Validacoes;

import java.math.BigDecimal;
import java.util.List;

public class PedidoService {
    private final PedidoDao dao = new PedidoDao();
    private final ProdutoDao produtoDao = new ProdutoDao();
    private final AuditoriaDao auditoriaDao = new AuditoriaDao();

    private void exigirLogado() {
        if (!Sessao.estaLogado()) throw new ServiceException("Sessao expirada.");
    }

    public List<Pedido> listarTodos() {
        exigirLogado();
        return dao.listarTodos();
    }

    public Pedido buscarPorId(int id) {
        exigirLogado();
        return dao.buscarPorId(id);
    }

    public List<Pedido> listarRecentes(int limite) {
        exigirLogado();
        return dao.listarRecentes(limite);
    }

    public int cadastrar(Pedido pedido, List<ItemPedido> itens) {
        exigirLogado();
        if (itens == null || itens.isEmpty()) throw new ServiceException("Adicione ao menos um produto ao pedido.");
        BigDecimal total = BigDecimal.ZERO;
        for (ItemPedido it : itens) {
            if (it.getQuantidade() <= 0) throw new ServiceException("Quantidade invalida para o produto.");
            Produto p = produtoDao.buscarPorId(it.getProdutoId());
            if (p == null) throw new ServiceException("Produto nao encontrado.");
            if (!"ATIVO".equals(p.getStatus())) throw new ServiceException("Produto inativo: " + p.getNome());
            if (p.getQuantidadeEstoque() < it.getQuantidade()) {
                throw new ServiceException("Estoque insuficiente para: " + p.getNome() + " (disponivel: " + p.getQuantidadeEstoque() + ")");
            }
            it.setValorUnitario(p.getPrecoVenda());
            it.setSubtotal(p.getPrecoVenda().multiply(BigDecimal.valueOf(it.getQuantidade())));
            total = total.add(it.getSubtotal());
        }
        pedido.setValorTotal(total);
        if (pedido.getStatus() == null) pedido.setStatus("PENDENTE");
        if (pedido.getFuncionarioId() == null) {
            throw new ServiceException("Funcionario responsavel nao identificado.");
        }
        int id = dao.inserir(pedido, itens);
        auditoriaDao.registrar(Sessao.usuarioId(), "CADASTRAR_PEDIDO", "pedido", id, "Total: " + total);
        return id;
    }

    public void atualizarStatus(int pedidoId, String status) {
        exigirLogado();
        dao.atualizarStatus(pedidoId, status);
        auditoriaDao.registrar(Sessao.usuarioId(), "ALTERAR_STATUS_PEDIDO", "pedido", pedidoId, status);
    }
}
