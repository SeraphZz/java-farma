package com.farmacia.service;

import com.farmacia.dao.AuditoriaDao;
import com.farmacia.dao.CategoriaDao;
import com.farmacia.dao.ProdutoDao;
import com.farmacia.model.Produto;
import com.farmacia.security.Sessao;
import com.farmacia.util.Validacoes;

import java.math.BigDecimal;
import java.util.List;

public class ProdutoService {
    private final ProdutoDao dao = new ProdutoDao();
    private final CategoriaDao categoriaDao = new CategoriaDao();
    private final AuditoriaDao auditoriaDao = new AuditoriaDao();

    private void exigirDono() {
        if (!Sessao.estaLogado()) throw new ServiceException("Sessao expirada.");
        if (!Sessao.perfil().podeGerenciarProdutos()) {
            throw new ServiceException("Acesso negado: apenas o dono pode gerenciar produtos.");
        }
    }

    // Todos os perfis podem consultar produtos do estoque
    public List<Produto> listarParaConsulta() {
        if (!Sessao.estaLogado()) throw new ServiceException("Sessao expirada.");
        return dao.listarTodos();
    }

    public List<Produto> listarAtivos() {
        if (!Sessao.estaLogado()) throw new ServiceException("Sessao expirada.");
        return dao.listarAtivos();
    }

    public List<Produto> listarTodosAdmin() {
        exigirDono();
        return dao.listarTodos();
    }

    public Produto buscarPorId(int id) {
        if (!Sessao.estaLogado()) throw new ServiceException("Sessao expirada.");
        return dao.buscarPorId(id);
    }

    public List<Produto> listarEstoqueBaixo() {
        if (!Sessao.estaLogado()) throw new ServiceException("Sessao expirada.");
        return dao.listarEstoqueBaixo();
    }

    public List<Produto> listarProximosVencimento() {
        if (!Sessao.estaLogado()) throw new ServiceException("Sessao expirada.");
        return dao.listarProximosVencimento();
    }

    public int cadastrar(Produto p) {
        exigirDono();
        validar(p);
        if (dao.existeCodigo(p.getCodigo(), null)) throw new ServiceException("Ja existe produto com este codigo.");
        int id = dao.inserir(p);
        auditoriaDao.registrar(Sessao.usuarioId(), "CADASTRAR_PRODUTO", "produto", id, p.getNome());
        return id;
    }

    public void atualizar(Produto p) {
        exigirDono();
        validar(p);
        if (dao.existeCodigo(p.getCodigo(), p.getId())) throw new ServiceException("Ja existe produto com este codigo.");
        dao.atualizar(p);
        auditoriaDao.registrar(Sessao.usuarioId(), "ATUALIZAR_PRODUTO", "produto", p.getId(), p.getNome());
    }

    public void desativar(int id) {
        exigirDono();
        dao.atualizarStatus(id, "INATIVO");
        auditoriaDao.registrar(Sessao.usuarioId(), "DESATIVAR_PRODUTO", "produto", id, "INATIVO");
    }

    public void reativar(int id) {
        exigirDono();
        dao.atualizarStatus(id, "ATIVO");
        auditoriaDao.registrar(Sessao.usuarioId(), "REATIVAR_PRODUTO", "produto", id, "ATIVO");
    }

    private void validar(Produto p) {
        if (Validacoes.isBlank(p.getCodigo())) throw new ServiceException("Codigo e obrigatorio.");
        if (Validacoes.isBlank(p.getNome())) throw new ServiceException("Nome e obrigatorio.");
        if (p.getPrecoCusto() == null || p.getPrecoCusto().compareTo(BigDecimal.ZERO) < 0) throw new ServiceException("Preco de custo invalido.");
        if (p.getPrecoVenda() == null || p.getPrecoVenda().compareTo(BigDecimal.ZERO) < 0) throw new ServiceException("Preco de venda invalido.");
        if (p.getQuantidadeEstoque() < 0) throw new ServiceException("Estoque nao pode ser negativo.");
        if (p.getEstoqueMinimo() < 0) throw new ServiceException("Estoque minimo nao pode ser negativo.");
        if (p.getStatus() == null) p.setStatus("ATIVO");
    }
}
