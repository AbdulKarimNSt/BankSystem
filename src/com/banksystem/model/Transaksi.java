package com.banksystem.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class Transaksi {

    private long idDatabase;
    private String idTransaksi;
    private String jenisTransaksi;
    private BigDecimal nominal;
    private LocalDateTime tanggalTransaksi;
    private String status;
    private String keterangan;

    public Transaksi(String idTransaksi, String jenisTransaksi,
                     BigDecimal nominal, String keterangan) {

        this.idTransaksi = idTransaksi;
        this.jenisTransaksi = jenisTransaksi;
        this.nominal = nominal;
        this.tanggalTransaksi = LocalDateTime.now();
        this.status = "BERHASIL";
        this.keterangan = keterangan;
    }

    /** Constructor untuk data yang dimuat dari database. */
    public Transaksi(long idDatabase, String idTransaksi, String jenisTransaksi,
                     BigDecimal nominal, LocalDateTime tanggalTransaksi,
                     String status, String keterangan) {

        this.idDatabase = idDatabase;
        this.idTransaksi = idTransaksi;
        this.jenisTransaksi = jenisTransaksi;
        this.nominal = nominal;
        this.tanggalTransaksi = tanggalTransaksi;
        this.status = status;
        this.keterangan = keterangan;
    }

    public long getIdDatabase() {
        return idDatabase;
    }

    public void setIdDatabase(long idDatabase) {
        this.idDatabase = idDatabase;
    }

    public void setIdTransaksi(String idTransaksi) {
        this.idTransaksi = idTransaksi;
    }

    public String getIdTransaksi() {
        return idTransaksi;
    }

    public String getJenisTransaksi() {
        return jenisTransaksi;
    }

    public BigDecimal getNominal() {
        return nominal;
    }

    public LocalDateTime getTanggalTransaksi() {
        return tanggalTransaksi;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getKeterangan() {
        return keterangan;
    }

    public void tampilkanTransaksi() {

        DateTimeFormatter format =
            DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm:ss");

        System.out.println("ID Transaksi : " + idTransaksi);
        System.out.println("Jenis        : " + jenisTransaksi);
        System.out.println("Nominal      : Rp " + nominal);
        System.out.println("Tanggal      : " + tanggalTransaksi.format(format));
        System.out.println("Status       : " + status);
        System.out.println("Keterangan   : " + keterangan);
    }
}