package com.farmacia.service;

import com.farmacia.dao.AuditoriaDao;
import com.farmacia.dao.FornecedorDao;
import com.farmacia.model.Fornecedor;
import com.farmacia.security.Sessao;
import com.farmacia.util.Validacoes;

import java.util.List;

public class FornecedorService {
    private final FornecedorDao dao = new FornecedorDao();
    private final AuditoriaDao auditoriaDao = new AuditoriaDao();

    private void exigirDono() {
        if (!Sessao.estaLogado()) throw new ServiceException("Sessao expirada.");
        if (!Sessao.perfil().podeGerenciarFornecedores()) {
            throw new ServiceException("Acesso negado: apenas o dono pode gerenciar fornecedores.");
        }
    }

    public List<Fornecedor> listar() {
        exigirDono();
        return dao.listarTodos();
    }

    public int cadastrar(Fornecedor f) {
        exigirDono();
        validar(f);
        if (dao.existeCnpj(f.getCnpj(), null)) throw new ServiceException("Ja existe fornecedor com este CNPJ.");
        int id = dao.inserir(f);
        auditoriaDao.registrar(Sessao.usuarioId(), "CADASTRAR_FORNECEDOR", "fornecedor", id, f.getRazaoSocial());
        return id;
    }

    public void atualizar(Fornecedor f) {
        exigirDono();
        validar(f);
        if (dao.existeCnpj(f.getCnpj(), f.getId())) throw new ServiceException("Ja existe fornecedor com este CNPJ.");
        dao.atualizar(f);
        auditoriaDao.registrar(Sessao.usuarioId(), "ATUALIZAR_FORNECEDOR", "fornecedor", f.getId(), f.getRazaoSocial());
    }

    private void validar(Fornecedor f) {
        if (Validacoes.isBlank(f.getRazaoSocial())) throw new ServiceException("Razao social e obrigatoria.");
        if (!Validacoes.isBlank(f.getEmail()) && !Validacoes.emailValido(f.getEmail())) throw new ServiceException("E-mail invalido.");
    }
}
