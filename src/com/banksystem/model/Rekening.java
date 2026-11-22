package com.banksystem.model;

import com.banksystem.Interface.Transaksiable;
import com.banksystem.Interface.Bungaable;

import java.math.BigDecimal;
import java.time.LocalDate;

public abstract class Rekening implements Transaksiable, Bungaable {

    private String nomorRekening;
    private BigDecimal saldo;
    private String status;
    private LocalDate tanggalPembukaan;
    private Nasabah nasabah;

    public Rekening(String nomorRekening, BigDecimal saldoAwal,
                    Nasabah nasabah) {

        if (saldoAwal == null || saldoAwal.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Saldo awal tidak valid!");
        }

        this.nomorRekening = nomorRekening;
        this.saldo = saldoAwal;
        this.nasabah = nasabah;
        this.status = "AKTIF";
        this.tanggalPembukaan = LocalDate.now();
    }

    public String getNomorRekening() {
        return nomorRekening;
    }

    public BigDecimal getSaldo() {
        return saldo;
    }

    public String getStatus() {
        return status;
    }

    public LocalDate getTanggalPembukaan() {
        return tanggalPembukaan;
    }

    public Nasabah getNasabah() {
        return nasabah;
    }

    @Override
    public void setor(BigDecimal nominal) {

        if (nominal == null || nominal.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Nominal setoran harus lebih dari 0!");
        }

        if (!status.equals("AKTIF")) {
            throw new IllegalStateException("Rekening tidak aktif!");
        }

        saldo = saldo.add(nominal);

        System.out.println("Setoran berhasil!");
    }

    protected void tambahSaldo(BigDecimal nominal) {
        saldo = saldo.add(nominal);
    }

    protected void kurangiSaldo(BigDecimal nominal) {
        saldo = saldo.subtract(nominal);
    }

    public void kirimSaldo(BigDecimal nominal) {

    if (nominal == null ||
        nominal.compareTo(BigDecimal.ZERO) <= 0) {
        throw new IllegalArgumentException("Nominal transfer tidak valid!");
    }

    if (!status.equals("AKTIF")) {
        throw new IllegalStateException("Rekening pengirim tidak aktif!");
    }

    if (saldo.compareTo(nominal) < 0) {
        throw new IllegalArgumentException("Saldo tidak mencukupi!");
    }

    kurangiSaldo(nominal);
    }

    public void terimaSaldo(BigDecimal nominal) {

    if (nominal == null ||
        nominal.compareTo(BigDecimal.ZERO) <= 0) {
        throw new IllegalArgumentException("Nominal transfer tidak valid!");
    }

    if (!status.equals("AKTIF")) {
        throw new IllegalStateException("Rekening penerima tidak aktif!");
    }

    tambahSaldo(nominal);
    }


    public void aktifkanRekening() {
        status = "AKTIF";
    }

    public void nonaktifkanRekening() {
        status = "NONAKTIF";
    }

    @Override
    public abstract boolean tarik(BigDecimal nominal);

    @Override
    public abstract BigDecimal hitungBunga();

    public void tampilkanRekening() {

        System.out.println("Nomor Rekening : " + nomorRekening);
        System.out.println("Nama Nasabah   : " + nasabah.getNama());
        System.out.println("Saldo          : Rp " + saldo);
        System.out.println("Status         : " + status);
        System.out.println("Tanggal Buka   : " + tanggalPembukaan);
    }
}