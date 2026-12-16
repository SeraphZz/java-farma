package com.farmacia.service;

import com.farmacia.dao.AuditoriaDao;
import com.farmacia.dao.FornecedorDao;
import com.farmacia.dao.PedidoFornecedorDao;
import com.farmacia.dao.ProdutoDao;
import com.farmacia.model.ItemPedidoFornecedor;
import com.farmacia.model.PedidoFornecedor;
import com.farmacia.model.Produto;
import com.farmacia.security.Sessao;

import java.math.BigDecimal;
import java.util.List;

public class PedidoFornecedorService {
    private final PedidoFornecedorDao dao = new PedidoFornecedorDao();
    private final FornecedorDao fornecedorDao = new FornecedorDao();
    private final ProdutoDao produtoDao = new ProdutoDao();
    private final AuditoriaDao auditoriaDao = new AuditoriaDao();

    private void exigirDono() {
        if (!Sessao.estaLogado()) throw new ServiceException("Sessao expirada.");
        if (!Sessao.perfil().podeGerenciarFornecedores()) {
            throw new ServiceException("Acesso negado: apenas o dono pode gerenciar pedidos de fornecedores.");
        }
    }

    public List<PedidoFornecedor> listarTodos() {
        exigirDono();
        return dao.listarTodos();
    }

    public PedidoFornecedor buscarPorId(int id) {
        exigirDono();
        return dao.buscarPorId(id);
    }

    public int cadastrar(PedidoFornecedor pedido, List<ItemPedidoFornecedor> itens) {
        exigirDono();
        if (pedido.getFornecedorId() == null || fornecedorDao.buscarPorId(pedido.getFornecedorId()) == null) {
            throw new ServiceException("Fornecedor invalido.");
        }
        if (itens == null || itens.isEmpty()) throw new ServiceException("Adicione ao menos um produto ao pedido.");
        BigDecimal total = BigDecimal.ZERO;
        for (ItemPedidoFornecedor it : itens) {
            if (it.getQuantidade() <= 0) throw new ServiceException("Quantidade invalida.");
            Produto p = produtoDao.buscarPorId(it.getProdutoId());
            if (p == null) throw new ServiceException("Produto nao encontrado.");
            if (it.getValorUnitario() == null) it.setValorUnitario(p.getPrecoCusto());
            it.setSubtotal(it.getValorUnitario().multiply(BigDecimal.valueOf(it.getQuantidade())));
            total = total.add(it.getSubtotal());
        }
        pedido.setValorTotal(total);
        if (pedido.getStatus() == null) pedido.setStatus("PENDENTE");
        int id = dao.inserir(pedido, itens);
        auditoriaDao.registrar(Sessao.usuarioId(), "CADASTRAR_PEDIDO_FORNECEDOR", "pedido_fornecedor", id, "Total: " + total);
        return id;
    }

    public void atualizarStatus(int id, String status) {
        exigirDono();
        dao.atualizarStatus(id, status);
        auditoriaDao.registrar(Sessao.usuarioId(), "ALTERAR_STATUS_PEDIDO_FORNECEDOR", "pedido_fornecedor", id, status);
    }
}
