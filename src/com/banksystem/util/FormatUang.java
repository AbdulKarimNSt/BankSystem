package com.banksystem.util;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.NumberFormat;
import java.util.Locale;

/**
 * Format penulisan uang: Rp1.000.000.000 (titik sebagai pemisah ribuan).
 * Dipakai template Thymeleaf lewat bean Spring dan bisa dipanggil statis
 * dari lapisan service/console.
 */
public final class FormatUang {

    public FormatUang() {
    }

    /** Contoh: Rp1.000.000.000. */
    public String rupiah(Object nilai) {
        return rupiahStatic(nilai);
    }

    /** Versi statis untuk pemanggilan dari service/console. */
    public static String rupiahStatic(Object nilai) {
        return "Rp" + angkaStatic(nilai);
    }

    /** Contoh: 0.02 menjadi 2%, 0.005 menjadi 0,5%. */
    public String persen(Object nilai) {
        return persenStatic(nilai);
    }

    /** Versi statis untuk pemanggilan dari service/console. */
    public static String persenStatic(Object nilai) {
        BigDecimal rasio = keDesimal(nilai);

        if (rasio == null) {
            return "0%";
        }

        BigDecimal persen = rasio.multiply(new BigDecimal("100"));

        NumberFormat format = NumberFormat.getNumberInstance(Locale.GERMANY);
        format.setGroupingUsed(false);
        format.setMinimumFractionDigits(0);
        format.setMaximumFractionDigits(2);
        format.setRoundingMode(RoundingMode.HALF_UP);

        return format.format(persen) + "%";
    }

    /** Mengubah nilai menjadi BigDecimal, atau null bila tidak bisa dibaca. */
    private static BigDecimal keDesimal(Object nilai) {
        if (nilai == null) {
            return null;
        }
        if (nilai instanceof BigDecimal decimal) {
            return decimal;
        }
        if (nilai instanceof Number number) {
            return new BigDecimal(number.toString());
        }

        String teks = nilai.toString().trim();
        if (teks.isEmpty()) {
            return null;
        }

        try {
            return new BigDecimal(teks);
        } catch (NumberFormatException e) {
            return null;
        }
    }

    /** Contoh: 1.000.000.000 (tanpa prefix Rp). */
    public static String angkaStatic(Object nilai) {
        if (nilai == null) {
            return "0";
        }

        BigDecimal angka;
        if (nilai instanceof BigDecimal decimal) {
            angka = decimal;
        } else if (nilai instanceof Number number) {
            angka = new BigDecimal(number.toString());
        } else {
            String teks = nilai.toString().trim();
            if (teks.isEmpty()) {
                return "0";
            }
            try {
                angka = new BigDecimal(teks);
            } catch (NumberFormatException e) {
                return teks;
            }
        }

        NumberFormat format = NumberFormat.getNumberInstance(Locale.GERMANY);
        format.setGroupingUsed(true);
        format.setMinimumFractionDigits(0);
        format.setMaximumFractionDigits(0);
        format.setRoundingMode(RoundingMode.HALF_UP);
        return format.format(angka.setScale(0, RoundingMode.HALF_UP));
    }
}
