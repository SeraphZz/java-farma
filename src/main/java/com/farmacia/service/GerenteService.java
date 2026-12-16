package com.farmacia.service;

import com.farmacia.dao.*;
import com.farmacia.model.*;
import com.farmacia.security.PasswordUtil;
import com.farmacia.security.Sessao;
import com.farmacia.util.Validacoes;

import java.sql.SQLException;
import java.util.List;

public class GerenteService extends BaseService {
    private final GerenteDao dao = new GerenteDao();
    private final UsuarioDao usuarioDao = new UsuarioDao();
    private final AuditoriaDao auditoriaDao = new AuditoriaDao();

    private void exigirDono() {
        if (!Sessao.estaLogado()) throw new ServiceException("Sessao expirada.");
        if (!Sessao.perfil().podeGerenciarGerentes()) {
            throw new ServiceException("Acesso negado: apenas o dono pode gerenciar gerentes.");
        }
    }

    public List<Gerente> listar() {
        exigirDono();
        return dao.listarTodos();
    }

    public Gerente buscarPorId(int id) {
        exigirDono();
        return dao.buscarPorId(id);
    }

    public int cadastrar(Gerente g, String senha) {
        exigirDono();
        validar(g, senha, true);
        return transacao(c -> {
            try {
                Usuario u = new Usuario();
                u.setNome(g.getNomeCompleto());
                u.setEmail(g.getEmail());
                u.setSenhaHash(PasswordUtil.hash(senha));
                u.setPerfil(Perfil.GERENTE);
                u.setAtivo(true);
                int usuarioId = usuarioDao.inserir(c, u);
                g.setUsuarioId(usuarioId);
                int id = dao.inserir(c, g);
                auditoriaDao.registrar(Sessao.usuarioId(), "CADASTRAR_GERENTE", "gerente", id, g.getNomeCompleto());
                return id;
            } catch (SQLException e) {
                throw new ServiceException(mensagemAmigavel(e));
            }
        });
    }

    public void atualizar(Gerente g) {
        exigirDono();
        validar(g, null, false);
        transacao(c -> {
            try {
                dao.atualizar(c, g);
                auditoriaDao.registrar(Sessao.usuarioId(), "ATUALIZAR_GERENTE", "gerente", g.getId(), g.getNomeCompleto());
                return null;
            } catch (SQLException e) {
                throw new ServiceException(mensagemAmigavel(e));
            }
        });
    }

    private void validar(Gerente g, String senha, boolean novo) {
        if (Validacoes.isBlank(g.getNomeCompleto())) throw new ServiceException("Nome completo e obrigatorio.");
        if (!Validacoes.cpfValido(g.getCpf())) throw new ServiceException("CPF invalido.");
        if (!Validacoes.emailValido(g.getEmail())) throw new ServiceException("E-mail invalido.");
        if (g.getDataAdmissao() == null) throw new ServiceException("Data de admissao e obrigatoria.");
        if (novo && (senha == null || senha.length() < 6)) throw new ServiceException("Senha deve ter ao menos 6 caracteres.");
        String cpfDigitos = Validacoes.soDigitos(g.getCpf());
        if (dao.existeCpf(cpfDigitos, g.getId())) throw new ServiceException("Ja existe gerente com este CPF.");
        if (dao.existeEmail(g.getEmail(), g.getId())) throw new ServiceException("Ja existe gerente com este e-mail.");
        if (novo && usuarioDao.buscarPorEmail(g.getEmail()) != null) {
            throw new ServiceException("E-mail ja cadastrado no sistema.");
        }
        g.setCpf(cpfDigitos);
    }
}
