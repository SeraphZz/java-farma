package com.farmacia.security;

import com.farmacia.model.Perfil;
import com.farmacia.model.Usuario;

/**
 * Sessao do usuario autenticado (single-user desktop app).
 */
public class Sessao {
    private static Usuario usuarioAtual;

    private Sessao() {}

    public static void definir(Usuario u) { usuarioAtual = u; }
    public static Usuario getUsuario() { return usuarioAtual; }
    public static boolean estaLogado() { return usuarioAtual != null; }
    public static void limpar() { usuarioAtual = null; }
    public static Perfil perfil() { return usuarioAtual == null ? null : usuarioAtual.getPerfil(); }
    public static Integer usuarioId() { return usuarioAtual == null ? null : usuarioAtual.getId(); }
}
