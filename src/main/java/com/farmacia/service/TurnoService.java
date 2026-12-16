package com.farmacia.service;

import com.farmacia.dao.FuncionarioDao;
import com.farmacia.dao.TurnoDao;
import com.farmacia.dao.AuditoriaDao;
import com.farmacia.model.Funcionario;
import com.farmacia.model.Turno;
import com.farmacia.security.Sessao;
import com.farmacia.util.Validacoes;

import java.util.List;

public class TurnoService {
    private final TurnoDao dao = new TurnoDao();
    private final FuncionarioDao funcionarioDao = new FuncionarioDao();
    private final AuditoriaDao auditoriaDao = new AuditoriaDao();

    private void exigirGerenteOuDono() {
        if (!Sessao.estaLogado()) throw new ServiceException("Sessao expirada.");
        if (!Sessao.perfil().podeGerenciarFuncionarios()) {
            throw new ServiceException("Acesso negado: apenas gerentes e dono.");
        }
    }

    public List<Turno> listar() {
        exigirGerenteOuDono();
        return dao.listarTodos();
    }

    public List<Funcionario> listarFuncionariosDoTurno(int turnoId) {
        exigirGerenteOuDono();
        return funcionarioDao.listarPorTurno(turnoId);
    }

    public int cadastrar(Turno t) {
        exigirGerenteOuDono();
        validar(t);
        if (dao.existeNome(t.getNome(), null)) throw new ServiceException("Ja existe turno com este nome.");
        int id = dao.inserir(t);
        auditoriaDao.registrar(Sessao.usuarioId(), "CADASTRAR_TURNO", "turno", id, t.getNome());
        return id;
    }

    public void atualizar(Turno t) {
        exigirGerenteOuDono();
        validar(t);
        if (dao.existeNome(t.getNome(), t.getId())) throw new ServiceException("Ja existe turno com este nome.");
        dao.atualizar(t);
        auditoriaDao.registrar(Sessao.usuarioId(), "ATUALIZAR_TURNO", "turno", t.getId(), t.getNome());
    }

    private void validar(Turno t) {
        if (Validacoes.isBlank(t.getNome())) throw new ServiceException("Nome do turno e obrigatorio.");
        if (t.getHoraInicio() == null || t.getHoraFim() == null) throw new ServiceException("Horarios sao obrigatorios.");
        if (!t.getHoraFim().isAfter(t.getHoraInicio())) throw new ServiceException("Horario de fim deve ser posterior ao inicio.");
        if (Validacoes.isBlank(t.getDiasSemana())) throw new ServiceException("Informe os dias da semana.");
    }
}
