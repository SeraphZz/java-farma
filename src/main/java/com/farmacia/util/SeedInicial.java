package com.farmacia.util;

import com.farmacia.config.DatabaseConfig;
import com.farmacia.security.PasswordUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

/**
 * Cria o usuario dono inicial, caso ainda nao exista.
 * Executado manualmente uma vez (ver README).
 */
public class SeedInicial {
    public static void main(String[] args) {
        String nome = "Administrador";
        String email = "dono@farmacia.com";
        String senha = "dono123";
        try (Connection c = DatabaseConfig.getConnection()) {
            try (PreparedStatement check = c.prepareStatement("SELECT COUNT(*) FROM usuarios WHERE email = ?")) {
                check.setString(1, email);
                try (ResultSet rs = check.executeQuery()) {
                    rs.next();
                    if (rs.getInt(1) > 0) {
                        System.out.println("Usuario dono ja existe: " + email);
                        return;
                    }
                }
            }
            String hash = PasswordUtil.hash(senha);
            try (PreparedStatement ps = c.prepareStatement(
                    "INSERT INTO usuarios (nome, email, senha_hash, perfil, ativo) VALUES (?,?,?,?,1)")) {
                ps.setString(1, nome);
                ps.setString(2, email);
                ps.setString(3, hash);
                ps.setString(4, "DONO");
                ps.executeUpdate();
            }
            System.out.println("Usuario dono criado com sucesso!");
            System.out.println("E-mail: " + email);
            System.out.println("Senha: " + senha);
        } catch (Exception e) {
            System.err.println("Erro ao criar usuario dono: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
