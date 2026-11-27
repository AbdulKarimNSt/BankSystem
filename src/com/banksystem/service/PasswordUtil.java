package com.banksystem.service;

import org.mindrot.jbcrypt.BCrypt;

/**
 * Util hashing password memakai BCrypt dengan salt unik per password.
 * Hash disimpan di kolom users.password_hash.
 */
public final class PasswordUtil {

    private static final int BCRYPT_ROUND = 10;

    private PasswordUtil() {
    }

    public static String hash(String password) {
        if (password == null || password.isEmpty()) {
            throw new IllegalArgumentException("Password tidak boleh kosong!");
        }
        return BCrypt.hashpw(password, BCrypt.gensalt(BCRYPT_ROUND));
    }

    public static boolean cocok(String password, String hashTersimpan) {
        if (password == null || hashTersimpan == null) {
            return false;
        }
        try {
            return BCrypt.checkpw(password, hashTersimpan);
        } catch (IllegalArgumentException e) {
            // Hash lama (SHA-256) tidak dikenali BCrypt
            return false;
        }
    }
}
