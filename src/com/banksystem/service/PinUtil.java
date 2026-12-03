package com.banksystem.service;

import java.util.regex.Pattern;

/**
 * Util PIN nasabah. PIN wajib tepat 6 digit angka dan disimpan sebagai hash
 * BCrypt pada kolom nasabah.pin_hash, sehingga PIN asli tidak pernah disimpan.
 */
public final class PinUtil {

    private static final Pattern PIN = Pattern.compile("^\\d{6}$");

    private PinUtil() {
    }

    public static boolean valid(String pin) {
        return pin != null && PIN.matcher(pin.trim()).matches();
    }

    public static String hash(String pin) {
        if (!valid(pin)) {
            throw new IllegalArgumentException("PIN harus 6 digit angka!");
        }
        return PasswordUtil.hash(pin.trim());
    }

    public static boolean cocok(String pin, String hashTersimpan) {
        if (!valid(pin) || hashTersimpan == null || hashTersimpan.isBlank()) {
            return false;
        }
        return PasswordUtil.cocok(pin.trim(), hashTersimpan);
    }
}
