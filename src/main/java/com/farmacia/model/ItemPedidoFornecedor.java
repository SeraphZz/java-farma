package com.farmacia.model;

import java.math.BigDecimal;

public class ItemPedidoFornecedor {
    private Integer id;
    private Integer pedidoFornecedorId;
    private Integer produtoId;
    private String produtoNome;
    private int quantidade;
    private BigDecimal valorUnitario;
    private BigDecimal subtotal;

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }
    public Integer getPedidoFornecedorId() { return pedidoFornecedorId; }
    public void setPedidoFornecedorId(Integer pedidoFornecedorId) { this.pedidoFornecedorId = pedidoFornecedorId; }
    public Integer getProdutoId() { return produtoId; }
    public void setProdutoId(Integer produtoId) { this.produtoId = produtoId; }
    public String getProdutoNome() { return produtoNome; }
    public void setProdutoNome(String produtoNome) { this.produtoNome = produtoNome; }
    public int getQuantidade() { return quantidade; }
    public void setQuantidade(int quantidade) { this.quantidade = quantidade; }
    public BigDecimal getValorUnitario() { return valorUnitario; }
    public void setValorUnitario(BigDecimal valorUnitario) { this.valorUnitario = valorUnitario; }
    public BigDecimal getSubtotal() { return subtotal; }
    public void setSubtotal(BigDecimal subtotal) { this.subtotal = subtotal; }
}
