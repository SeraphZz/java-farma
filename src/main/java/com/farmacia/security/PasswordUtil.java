package com.farmacia.security;

import org.mindrot.jbcrypt.BCrypt;

public class PasswordUtil {
    private PasswordUtil() {}

    public static String hash(String senhaPlana) {
        return BCrypt.hashpw(senhaPlana, BCrypt.gensalt(12));
    }

    public static boolean verificar(String senhaPlana, String hash) {
        if (senhaPlana == null || hash == null) return false;
        try {
            return BCrypt.checkpw(senhaPlana, hash);
        } catch (IllegalArgumentException e) {
            return false;
        }
    }
}
