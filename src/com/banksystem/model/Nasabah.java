package com.banksystem.model;

import java.time.LocalDate;
import java.util.regex.Pattern;

public class Nasabah {

    // [OOP - Encapsulation] Data nasabah dibuat private agar integritasnya terjaga lewat constructor dan setter bervalidasi.
    private static final Pattern EMAIL_PATTERN =
            Pattern.compile("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$");

    private String idNasabah;
    private String nik;
    private String nama;
    private String alamat;
    private String noTelepon;
    private String email;
    private String pinHash;

    private StatusNasabah status;
    private LocalDate tanggalDitutup;
    private String keteranganPenutupan;

    public Nasabah(String idNasabah, String nik, String nama,
                   String alamat, String noTelepon, String email) {

        if (idNasabah == null || idNasabah.trim().isEmpty()) {
            throw new IllegalArgumentException("ID nasabah wajib diisi!");
        }

        if (nik == null || nik.trim().isEmpty()) {
            throw new IllegalArgumentException("NIK wajib diisi!");
        }

        if (nama == null || nama.trim().isEmpty()) {
            throw new IllegalArgumentException("Nama nasabah wajib diisi!");
        }

        this.idNasabah = idNasabah.trim();
        this.nik = nik.trim();
        this.nama = nama.trim();
        this.alamat = alamat;
        this.noTelepon = noTelepon;
        this.email = validasiEmail(email);
        this.status = StatusNasabah.AKTIF;
    }

    private static String validasiEmail(String email) {
        if (email == null || !EMAIL_PATTERN.matcher(email).matches()) {
            throw new IllegalArgumentException(
                    "Format email tidak valid! Contoh: nama@gmail.com"
            );
        }
        return email.trim();
    }

    /** Membuat objek dari baris database tanpa memvalidasi ulang format. */
    public static Nasabah dariDatabase(
            String idNasabah, String nik, String nama, String alamat,
            String noTelepon, String email, String pinHash, StatusNasabah status,
            LocalDate tanggalDitutup, String keteranganPenutupan) {

        Nasabah nasabah = new Nasabah(
                idNasabah, nik, nama, alamat, noTelepon, email
        );
        nasabah.pinHash = pinHash;
        nasabah.status = status;
        nasabah.tanggalDitutup = tanggalDitutup;
        nasabah.keteranganPenutupan = keteranganPenutupan;
        return nasabah;
    }

    // [OOP - Encapsulation] Getter/Setter untuk mengakses dan memvalidasi perubahan data nasabah.
    public String getIdNasabah() {
        return idNasabah;
    }

    public String getNik() {
        return nik;
    }

    public String getNama() {
        return nama;
    }

    public String getAlamat() {
        return alamat;
    }

    public String getNoTelepon() {
        return noTelepon;
    }

    public String getEmail() {
        return email;
    }

    public StatusNasabah getStatus() {
        return status;
    }

    public LocalDate getTanggalDitutup() {
        return tanggalDitutup;
    }

    public String getKeteranganPenutupan() {
        return keteranganPenutupan;
    }

    public boolean isAktif() {
        return status == StatusNasabah.AKTIF;
    }

    public boolean isDibekukan() {
        return status == StatusNasabah.DIBEKUKAN;
    }

    public boolean isDitutup() {
        return status == StatusNasabah.DITUTUP;
    }

    public String getPinHash() {
        return pinHash;
    }

    public void setPinHash(String pinHash) {
        this.pinHash = pinHash;
    }

    public boolean punyaPin() {
        return pinHash != null && !pinHash.isBlank();
    }

    public void setNama(String nama) {
        if (nama == null || nama.trim().isEmpty()) {
            throw new IllegalArgumentException("Nama nasabah wajib diisi!");
        }
        this.nama = nama.trim();
    }

    public void setAlamat(String alamat) {
        this.alamat = alamat;
    }

    public void setNoTelepon(String noTelepon) {
        this.noTelepon = noTelepon;
    }

    public void setEmail(String email) {
        this.email = validasiEmail(email);
    }

    public void setStatus(StatusNasabah status) {
        if (status == null) {
            throw new IllegalArgumentException("Status nasabah tidak valid!");
        }
        this.status = status;
    }

    public void setTanggalDitutup(LocalDate tanggalDitutup) {
        this.tanggalDitutup = tanggalDitutup;
    }

    public void setKeteranganPenutupan(String keteranganPenutupan) {
        this.keteranganPenutupan = keteranganPenutupan;
    }

    public void tampilkanData() {
        System.out.println("ID Nasabah : " + idNasabah);
        System.out.println("NIK        : " + nik);
        System.out.println("Nama       : " + nama);
        System.out.println("Alamat     : " + alamat);
        System.out.println("No Telepon : " + noTelepon);
        System.out.println("Email      : " + email);
        System.out.println("Status     : " + status);

        if (tanggalDitutup != null) {
            System.out.println("Tgl Tutup  : " + tanggalDitutup);
            System.out.println("Keterangan : " + keteranganPenutupan);
        }
    }
}
