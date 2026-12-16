package com.farmacia.model;

public enum Perfil {
    FUNCIONARIO,
    GERENTE,
    DONO;

    public boolean podeGerenciarFuncionarios() {
        return this == GERENTE || this == DONO;
    }

    public boolean podeGerenciarProdutos() {
        return this == DONO;
    }

    public boolean podeGerenciarGerentes() {
        return this == DONO;
    }

    public boolean podeGerenciarFornecedores() {
        return this == DONO;
    }

    public boolean podeCadastrarPedidosCliente() {
        return true; // todos
    }
}
