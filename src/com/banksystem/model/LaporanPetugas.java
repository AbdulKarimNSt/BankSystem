package com.banksystem.model;

import java.time.LocalDateTime;

/**
 * Laporan yang dibuat Petugas untuk diteruskan ke Admin, misalnya ketika
 * nasabah ingin membekukan rekening atau mengalami kendala lain.
 */
public class LaporanPetugas {

    public static final String STATUS_BARU = "BARU";
    public static final String STATUS_DIPROSES = "DIPROSES";
    public static final String STATUS_SELESAI = "SELESAI";

    // [OOP - Encapsulation] Atribut laporan dibuat private dan divalidasi di constructor.
    private long id;
    private String idLaporan;
    private String petugasId;
    private String petugasNama;
    private String nasabahId;
    private String nasabahNama;
    private String kategori;
    private String judul;
    private String isi;
    private String status;
    private String catatanAdmin;
    private String ditanganiOleh;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    /** Laporan baru dari Petugas. Status awal selalu BARU. */
    public LaporanPetugas(
            String idLaporan,
            String petugasId,
            String nasabahId,
            KategoriLaporan kategori,
            String judul,
            String isi) {

        if (idLaporan == null || idLaporan.isBlank()) {
            throw new IllegalArgumentException("ID laporan wajib diisi!");
        }
        if (petugasId == null || petugasId.isBlank()) {
            throw new IllegalArgumentException("Petugas pembuat laporan wajib diisi!");
        }
        if (kategori == null) {
            throw new IllegalArgumentException("Kategori laporan wajib dipilih!");
        }
        if (judul == null || judul.isBlank()) {
            throw new IllegalArgumentException("Judul laporan wajib diisi!");
        }
        if (judul.trim().length() > 150) {
            throw new IllegalArgumentException("Judul laporan maksimal 150 karakter!");
        }
        if (isi == null || isi.isBlank()) {
            throw new IllegalArgumentException("Uraian laporan wajib diisi!");
        }

        this.idLaporan = idLaporan.trim();
        this.petugasId = petugasId.trim();
        this.nasabahId = nasabahId == null || nasabahId.isBlank()
                ? null : nasabahId.trim();
        this.kategori = kategori.name();
        this.judul = judul.trim();
        this.isi = isi.trim();
        this.status = STATUS_BARU;
    }

    /** Membuat objek dari baris database. */
    public static LaporanPetugas dariDatabase(
            long id,
            String idLaporan,
            String petugasId,
            String petugasNama,
            String nasabahId,
            String nasabahNama,
            String kategori,
            String judul,
            String isi,
            String status,
            String catatanAdmin,
            String ditanganiOleh,
            LocalDateTime createdAt,
            LocalDateTime updatedAt) {

        LaporanPetugas laporan = new LaporanPetugas(
                idLaporan, petugasId, nasabahId,
                KategoriLaporan.dari(kategori), judul, isi
        );
        laporan.id = id;
        laporan.petugasNama = petugasNama;
        laporan.nasabahNama = nasabahNama;
        laporan.status = status;
        laporan.catatanAdmin = catatanAdmin;
        laporan.ditanganiOleh = ditanganiOleh;
        laporan.createdAt = createdAt;
        laporan.updatedAt = updatedAt;
        return laporan;
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public String getIdLaporan() {
        return idLaporan;
    }

    public String getPetugasId() {
        return petugasId;
    }

    public String getPetugasNama() {
        return petugasNama == null || petugasNama.isBlank() ? petugasId : petugasNama;
    }

    public String getNasabahId() {
        return nasabahId;
    }

    public String getNasabahNama() {
        return nasabahNama;
    }

    public String getKategori() {
        return kategori;
    }

    public String getKategoriLabel() {
        KategoriLaporan nilai = KategoriLaporan.dari(kategori);
        return nilai == null ? kategori : nilai.getLabel();
    }

    public String getJudul() {
        return judul;
    }

    public String getIsi() {
        return isi;
    }

    public String getStatus() {
        return status;
    }

    public String getStatusLabel() {
        if (STATUS_DIPROSES.equals(status)) {
            return "Diproses";
        }
        if (STATUS_SELESAI.equals(status)) {
            return "Selesai";
        }
        return "Baru";
    }

    public String getStatusBadgeClass() {
        if (STATUS_DIPROSES.equals(status)) {
            return "badge-diproses";
        }
        if (STATUS_SELESAI.equals(status)) {
            return "badge-selesai";
        }
        return "badge-baru";
    }

    public boolean isBaru() {
        return STATUS_BARU.equals(status);
    }

    public boolean isDiproses() {
        return STATUS_DIPROSES.equals(status);
    }

    public boolean isSelesai() {
        return STATUS_SELESAI.equals(status);
    }

    public String getCatatanAdmin() {
        return catatanAdmin;
    }

    public String getDitanganiOleh() {
        return ditanganiOleh;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public void setCatatanAdmin(String catatanAdmin) {
        this.catatanAdmin = catatanAdmin;
    }

    public void setDitanganiOleh(String ditanganiOleh) {
        this.ditanganiOleh = ditanganiOleh;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }
}
