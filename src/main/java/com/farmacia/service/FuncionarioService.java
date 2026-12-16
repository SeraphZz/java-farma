package com.farmacia.service;

import com.farmacia.dao.*;
import com.farmacia.model.*;
import com.farmacia.security.PasswordUtil;
import com.farmacia.security.Sessao;
import com.farmacia.util.Validacoes;

import java.sql.SQLException;
import java.util.List;

public class FuncionarioService extends BaseService {
    private final FuncionarioDao dao = new FuncionarioDao();
    private final UsuarioDao usuarioDao = new UsuarioDao();
    private final AuditoriaDao auditoriaDao = new AuditoriaDao();
    private final TurnoDao turnoDao = new TurnoDao();

    private void exigirGerenteOuDono() {
        if (!Sessao.estaLogado()) throw new ServiceException("Sessao expirada.");
        if (!Sessao.perfil().podeGerenciarFuncionarios()) {
            throw new ServiceException("Acesso negado: apenas gerentes e dono.");
        }
    }

    public List<Funcionario> listar() {
        exigirGerenteOuDono();
        return dao.listarTodos();
    }

    public Funcionario buscarPorId(int id) {
        exigirGerenteOuDono();
        return dao.buscarPorId(id);
    }

    public Funcionario buscarPorUsuarioLogado() {
        if (!Sessao.estaLogado()) throw new ServiceException("Sessao expirada.");
        return dao.buscarPorUsuarioId(Sessao.usuarioId());
    }

    public int cadastrar(Funcionario f, String senha) {
        exigirGerenteOuDono();
        validar(f, senha, true);
        return transacao(c -> {
            try {
                Usuario u = new Usuario();
                u.setNome(f.getNomeCompleto());
                u.setEmail(f.getEmail());
                u.setSenhaHash(PasswordUtil.hash(senha));
                u.setPerfil(Perfil.FUNCIONARIO);
                u.setAtivo(true);
                int usuarioId = usuarioDao.inserir(c, u);
                f.setUsuarioId(usuarioId);
                int id = dao.inserir(c, f);
                auditoriaDao.registrar(Sessao.usuarioId(), "CADASTRAR_FUNCIONARIO", "funcionario", id, f.getNomeCompleto());
                return id;
            } catch (SQLException e) {
                throw new ServiceException(mensagemAmigavel(e));
            }
        });
    }

    public void atualizar(Funcionario f) {
        exigirGerenteOuDono();
        validar(f, null, false);
        transacao(c -> {
            try {
                dao.atualizar(c, f);
                auditoriaDao.registrar(Sessao.usuarioId(), "ATUALIZAR_FUNCIONARIO", "funcionario", f.getId(), f.getNomeCompleto());
                return null;
            } catch (SQLException e) {
                throw new ServiceException(mensagemAmigavel(e));
            }
        });
    }

    public void definirStatus(int funcionarioId, String status) {
        exigirGerenteOuDono();
        Funcionario f = dao.buscarPorId(funcionarioId);
        if (f == null) throw new ServiceException("Funcionario nao encontrado.");
        dao.atualizarStatus(funcionarioId, status);
        usuarioDao.definirAtivo(f.getUsuarioId(), "ATIVO".equals(status));
        auditoriaDao.registrar(Sessao.usuarioId(), "ALTERAR_STATUS_FUNCIONARIO", "funcionario", funcionarioId, status);
    }

    private void validar(Funcionario f, String senha, boolean novo) {
        if (Validacoes.isBlank(f.getNomeCompleto())) throw new ServiceException("Nome completo e obrigatorio.");
        if (!Validacoes.cpfValido(f.getCpf())) throw new ServiceException("CPF invalido.");
        if (!Validacoes.emailValido(f.getEmail())) throw new ServiceException("E-mail invalido.");
        if (f.getDataAdmissao() == null) throw new ServiceException("Data de admissao e obrigatoria.");
        if (Validacoes.isBlank(f.getCargo())) throw new ServiceException("Cargo e obrigatorio.");
        if (novo && (senha == null || senha.length() < 6)) throw new ServiceException("Senha deve ter ao menos 6 caracteres.");
        String cpfDigitos = Validacoes.soDigitos(f.getCpf());
        if (dao.existeCpf(cpfDigitos, f.getId())) throw new ServiceException("Ja existe funcionario com este CPF.");
        if (dao.existeEmail(f.getEmail(), f.getId())) throw new ServiceException("Ja existe funcionario com este e-mail.");
        if (novo && usuarioDao.buscarPorEmail(f.getEmail()) != null) {
            throw new ServiceException("E-mail ja cadastrado no sistema.");
        }
        if (f.getTurnoId() != null && turnoDao.buscarPorId(f.getTurnoId()) == null) {
            throw new ServiceException("Turno informado nao existe.");
        }
        f.setCpf(cpfDigitos);
    }
}
