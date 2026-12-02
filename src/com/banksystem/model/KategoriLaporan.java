package com.banksystem.model;

/** Kategori laporan yang dapat dikirim Petugas ke Admin. */
public enum KategoriLaporan {

    PEMBEKUAN_REKENING("Pembekuan rekening"),
    PENUTUPAN_REKENING("Penutupan rekening"),
    KENDALA_TRANSAKSI("Kendala transaksi"),
    PERUBAHAN_DATA("Perubahan data nasabah"),
    LAINNYA("Masalah lainnya");

    private final String label;

    KategoriLaporan(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }

    public static KategoriLaporan dari(String nilai) {
        if (nilai == null || nilai.isBlank()) {
            return null;
        }
        try {
            return valueOf(nilai.trim().toUpperCase());
        } catch (IllegalArgumentException e) {
            return null;
        }
    }
}
