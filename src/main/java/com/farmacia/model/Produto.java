package com.farmacia.model;

import java.math.BigDecimal;
import java.time.LocalDate;

public class Produto {
    private Integer id;
    private String codigo;
    private String nome;
    private String descricao;
    private Integer categoriaId;
    private String categoriaNome;
    private String codigoBarras;
    private BigDecimal precoCusto;
    private BigDecimal precoVenda;
    private int quantidadeEstoque;
    private int estoqueMinimo;
    private LocalDate dataValidade;
    private String status;

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }
    public String getCodigo() { return codigo; }
    public void setCodigo(String codigo) { this.codigo = codigo; }
    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }
    public String getDescricao() { return descricao; }
    public void setDescricao(String descricao) { this.descricao = descricao; }
    public Integer getCategoriaId() { return categoriaId; }
    public void setCategoriaId(Integer categoriaId) { this.categoriaId = categoriaId; }
    public String getCategoriaNome() { return categoriaNome; }
    public void setCategoriaNome(String categoriaNome) { this.categoriaNome = categoriaNome; }
    public String getCodigoBarras() { return codigoBarras; }
    public void setCodigoBarras(String codigoBarras) { this.codigoBarras = codigoBarras; }
    public BigDecimal getPrecoCusto() { return precoCusto; }
    public void setPrecoCusto(BigDecimal precoCusto) { this.precoCusto = precoCusto; }
    public BigDecimal getPrecoVenda() { return precoVenda; }
    public void setPrecoVenda(BigDecimal precoVenda) { this.precoVenda = precoVenda; }
    public int getQuantidadeEstoque() { return quantidadeEstoque; }
    public void setQuantidadeEstoque(int quantidadeEstoque) { this.quantidadeEstoque = quantidadeEstoque; }
    public int getEstoqueMinimo() { return estoqueMinimo; }
    public void setEstoqueMinimo(int estoqueMinimo) { this.estoqueMinimo = estoqueMinimo; }
    public LocalDate getDataValidade() { return dataValidade; }
    public void setDataValidade(LocalDate dataValidade) { this.dataValidade = dataValidade; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public boolean isEstoqueBaixo() { return quantidadeEstoque <= estoqueMinimo; }
    public boolean isProximoVencimento() {
        if (dataValidade == null) return false;
        LocalDate limite = LocalDate.now().plusDays(30);
        return !dataValidade.isAfter(limite);
    }
    @Override public String toString() { return nome; }
}
