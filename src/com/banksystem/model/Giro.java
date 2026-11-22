
package com.banksystem.model;

import java.math.BigDecimal;
import java.math.RoundingMode;

public class Giro extends Rekening {

    private BigDecimal biayaAdministrasi;
    private BigDecimal limitTransaksi;
    private BigDecimal sukuBunga;

    // Constructor
    public Giro(String nomorRekening, BigDecimal saldoAwal,
                Nasabah nasabah) {

        super(nomorRekening, saldoAwal, nasabah);

        this.biayaAdministrasi = new BigDecimal("10000");
        this.limitTransaksi = new BigDecimal("50000000");
        this.sukuBunga = new BigDecimal("0.005");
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

    // Method tarik tunai
    @Override
    public boolean tarik(BigDecimal nominal) {

        if (nominal == null ||
            nominal.compareTo(BigDecimal.ZERO) <= 0) {

            System.out.println("Nominal penarikan tidak valid!");
            return false;
        }

        if (!getStatus().equals("AKTIF")) {

            System.out.println("Rekening tidak aktif!");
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

    // Method potong administrasi
    public void potongAdministrasi() {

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
