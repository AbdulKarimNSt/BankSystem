package com.banksystem.model;

public class Nasabah {

    private String idNasabah;
    private String nik;
    private String nama;
    private String alamat;
    private String noTelepon;
    private String email;

    public Nasabah(String idNasabah, String nik, String nama,
                   String alamat, String noTelepon, String email) {

        this.idNasabah = idNasabah;
        this.nik = nik;
        this.nama = nama;
        this.alamat = alamat;
        this.noTelepon = noTelepon;
        this.email = email;
    }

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

    public void setNama(String nama) {
        this.nama = nama;
    }

    public void setAlamat(String alamat) {
        this.alamat = alamat;
    }

    public void setNoTelepon(String noTelepon) {
        this.noTelepon = noTelepon;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public void tampilkanData() {
        System.out.println("ID Nasabah : " + idNasabah);
        System.out.println("NIK        : " + nik);
        System.out.println("Nama       : " + nama);
        System.out.println("Alamat     : " + alamat);
        System.out.println("No Telepon : " + noTelepon);
        System.out.println("Email      : " + email);
    }
}