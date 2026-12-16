package com.farmacia.service;

import com.farmacia.dao.AuditoriaDao;
import com.farmacia.security.Sessao;

public class AuditoriaService {
    private final AuditoriaDao dao = new AuditoriaDao();

    public void registrar(String acao, String entidade, Integer entidadeId, String descricao) {
        dao.registrar(Sessao.usuarioId(), acao, entidade, entidadeId, descricao);
    }
}
