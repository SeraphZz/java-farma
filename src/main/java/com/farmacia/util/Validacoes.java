package com.farmacia.util;

public class Validacoes {
    private Validacoes() {}

    public static boolean isBlank(String s) {
        return s == null || s.trim().isEmpty();
    }

    public static boolean emailValido(String email) {
        return email != null && email.matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$");
    }

    public static String soDigitos(String s) {
        return s == null ? "" : s.replaceAll("\\D", "");
    }

    public static boolean cpfValido(String cpf) {
        String d = soDigitos(cpf);
        if (d.length() != 11 || d.chars().distinct().count() == 1) return false;
        int[] n = new int[11];
        for (int i = 0; i < 11; i++) n[i] = d.charAt(i) - '0';
        int s1 = 0;
        for (int i = 0; i < 9; i++) s1 += n[i] * (10 - i);
        int r1 = (s1 * 10) % 11;
        if (r1 == 10) r1 = 0;
        if (r1 != n[9]) return false;
        int s2 = 0;
        for (int i = 0; i < 10; i++) s2 += n[i] * (11 - i);
        int r2 = (s2 * 10) % 11;
        if (r2 == 10) r2 = 0;
        return r2 == n[10];
    }
}
