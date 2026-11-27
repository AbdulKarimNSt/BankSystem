
package com.banksystem.model;

import java.math.BigDecimal;
import java.math.RoundingMode;

public class Tabungan extends Rekening {

    private BigDecimal saldoMinimum;
    private BigDecimal sukuBunga;
    private BigDecimal biayaAdministrasi;

    // Constructor
    public Tabungan(String nomorRekening, BigDecimal saldoAwal,
                    Nasabah nasabah) {

        super(nomorRekening, saldoAwal, nasabah);

        this.saldoMinimum = new BigDecimal("50000");
        this.sukuBunga = new BigDecimal("0.02");
        this.biayaAdministrasi = new BigDecimal("5000");

    }

    // Getter
    public BigDecimal getSaldoMinimum() {
        return saldoMinimum;
    }

    public BigDecimal getSukuBunga() {
        return sukuBunga;
    }

    public BigDecimal getBiayaAdministrasi() {
        return biayaAdministrasi;
    }

    // Dipakai saat memuat data dari database
    public void setSaldoMinimum(BigDecimal saldoMinimum) {
        if (saldoMinimum != null) {
            this.saldoMinimum = saldoMinimum;
        }
    }

    public void setSukuBunga(BigDecimal sukuBunga) {
        if (sukuBunga != null) {
            this.sukuBunga = sukuBunga;
        }
    }

    public void setBiayaAdministrasi(BigDecimal biayaAdministrasi) {
        if (biayaAdministrasi != null) {
            this.biayaAdministrasi = biayaAdministrasi;
        }
    }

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

        BigDecimal saldoSetelahTarik =
            getSaldo().subtract(nominal);

        if (saldoSetelahTarik.compareTo(saldoMinimum) < 0) {

            System.out.println("Saldo tidak mencukupi!");
            System.out.println("Saldo minimum harus Rp " + saldoMinimum);
            return false;
        }

        kurangiSaldo(nominal);

        System.out.println("Penarikan berhasil!");
        return true;
    }

    // Method menghitung bunga
    @Override
    public BigDecimal hitungBunga() {

        return getSaldo()
            .multiply(sukuBunga)
            .divide(new BigDecimal("12"), 2, RoundingMode.HALF_UP);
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

    // Method biaya administrasi
    public void potongAdministrasi() {

        if (getStatus() != StatusRekening.AKTIF) {
            throw new IllegalStateException(
                    "Rekening " + getStatus() + " tidak dapat diproses!"
            );
        }

        if (getSaldo().compareTo(biayaAdministrasi) >= 0) {

            kurangiSaldo(biayaAdministrasi);

            System.out.println(
                "Biaya administrasi berhasil dipotong!"
            );

        } else {

            System.out.println(
                "Saldo tidak cukup untuk biaya administrasi!"
            );
        }
    }

}
