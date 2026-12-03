
package com.banksystem.model;

import java.math.BigDecimal;
import java.math.RoundingMode;

// [OOP - Inheritance] Subclass Giro mewarisi atribut dan perilaku dasar dari superclass Rekening.
public class Giro extends Rekening {

    /** Nilai awal produk Giro, juga dipakai halaman buka rekening. */
    public static final BigDecimal BIAYA_ADMINISTRASI_DEFAULT =
            new BigDecimal("10000");
    public static final BigDecimal LIMIT_TRANSAKSI_DEFAULT =
            new BigDecimal("50000000");
    public static final BigDecimal SUKU_BUNGA_DEFAULT =
            new BigDecimal("0.005");

    // [OOP - Encapsulation] Atribut khusus Giro dibuat private dengan akses melalui getter/setter.
    private BigDecimal biayaAdministrasi;
    private BigDecimal limitTransaksi;
    private BigDecimal sukuBunga;

    // Constructor
    public Giro(String nomorRekening, BigDecimal saldoAwal,
                Nasabah nasabah) {

        super(nomorRekening, saldoAwal, nasabah);

        this.biayaAdministrasi = BIAYA_ADMINISTRASI_DEFAULT;
        this.limitTransaksi = LIMIT_TRANSAKSI_DEFAULT;
        this.sukuBunga = SUKU_BUNGA_DEFAULT;
    }

    // Getter
    public BigDecimal getBiayaAdministrasi() {
        return biayaAdministrasi;
    }

    public BigDecimal getLimitTransaksi() {
        return limitTransaksi;
    }

    public BigDecimal getSukuBunga() {
        return sukuBunga;
    }

    // Dipakai saat memuat data dari database
    public void setBiayaAdministrasi(BigDecimal biayaAdministrasi) {
        if (biayaAdministrasi != null) {
            this.biayaAdministrasi = biayaAdministrasi;
        }
    }

    public void setLimitTransaksi(BigDecimal limitTransaksi) {
        if (limitTransaksi != null) {
            this.limitTransaksi = limitTransaksi;
        }
    }

    public void setSukuBunga(BigDecimal sukuBunga) {
        if (sukuBunga != null) {
            this.sukuBunga = sukuBunga;
        }
    }

    // [OOP - Polymorphism (Overriding)] Meng-override Rekening.tarik() dengan aturan limit transaksi Giro.
    // Method tarik tunai
    @Override
    public boolean tarik(BigDecimal nominal) {

        if (nominal == null ||
            nominal.compareTo(BigDecimal.ZERO) <= 0) {

            System.out.println("Nominal penarikan tidak valid!");
            return false;
        }

        if (getStatus() != StatusRekening.AKTIF) {

            System.out.println("Rekening " + getStatus() + " tidak dapat bertransaksi!");
            return false;
        }

        if (nominal.compareTo(limitTransaksi) > 0) {

            System.out.println("Penarikan melebihi limit transaksi!");
            return false;
        }

        if (nominal.compareTo(getSaldo()) > 0) {

            System.out.println("Saldo tidak mencukupi!");
            return false;
        }

        kurangiSaldo(nominal);

        System.out.println("Penarikan Giro berhasil!");
        return true;
    }

    // [OOP - Polymorphism (Overriding)] Meng-override Rekening.hitungBunga() dengan rumus bunga Giro.
    // Method menghitung bunga
    @Override
    public BigDecimal hitungBunga() {

        return getSaldo()
            .multiply(sukuBunga)
            .divide(new BigDecimal("12"), 2, RoundingMode.HALF_UP);
    }

    // Method pembayaran
    public boolean pembayaran(BigDecimal nominal) {

        System.out.println("Memproses pembayaran Giro...");

        return tarik(nominal);
    }

    // Menambahkan bunga ke saldo
    public BigDecimal aplikasikanBunga() {

        if (getStatus() != StatusRekening.AKTIF) {
            throw new IllegalStateException(
                    "Rekening " + getStatus() + " tidak dapat diproses!"
            );
        }

        BigDecimal bunga = hitungBunga();
        tambahSaldo(bunga);
        return bunga;
    }

    // Method potong administrasi
    public void potongAdministrasi() {

        if (getStatus() != StatusRekening.AKTIF) {
            throw new IllegalStateException(
                    "Rekening " + getStatus() + " tidak dapat diproses!"
            );
        }

        if (getSaldo().compareTo(biayaAdministrasi) >= 0) {

            kurangiSaldo(biayaAdministrasi);

            System.out.println(
                "Biaya administrasi Giro berhasil dipotong!"
            );

        } else {

            System.out.println(
                "Saldo tidak cukup untuk biaya administrasi!"
            );
        }
    }
}
