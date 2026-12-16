package com.farmacia.service;

import com.farmacia.dao.AuditoriaDao;
import com.farmacia.dao.UsuarioDao;
import com.farmacia.model.Usuario;
import com.farmacia.security.PasswordUtil;
import com.farmacia.security.Sessao;

public class AuthService {
    private final UsuarioDao usuarioDao = new UsuarioDao();
    private final AuditoriaDao auditoriaDao = new AuditoriaDao();

    public Usuario login(String email, String senha) {
        if (email == null || email.trim().isEmpty() || senha == null || senha.isEmpty()) {
            throw new ServiceException("Informe e-mail e senha.");
        }
        Usuario u = usuarioDao.buscarPorEmail(email.trim());
        if (u == null) throw new ServiceException("E-mail ou senha invalidos.");
        if (!u.isAtivo()) throw new ServiceException("Usuario inativo. Procure a administracao.");
        if (!PasswordUtil.verificar(senha, u.getSenhaHash())) {
            throw new ServiceException("E-mail ou senha invalidos.");
        }
        Sessao.definir(u);
        auditoriaDao.registrar(u.getId(), "LOGIN", "usuario", u.getId(), "Login realizado");
        return u;
    }

    public void logout() {
        if (Sessao.estaLogado()) {
            auditoriaDao.registrar(Sessao.usuarioId(), "LOGOUT", "usuario", Sessao.usuarioId(), "Logout realizado");
        }
        Sessao.limpar();
    }
}
