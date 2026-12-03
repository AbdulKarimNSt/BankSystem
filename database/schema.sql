-- ============================================
-- BankSystem - Schema MySQL / MariaDB
-- ============================================

CREATE DATABASE IF NOT EXISTS banksystem
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE banksystem;

-- --------------------------------------------
-- Pengguna / akun login
-- --------------------------------------------
CREATE TABLE IF NOT EXISTS users (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    id_user VARCHAR(20) NOT NULL UNIQUE,
    username VARCHAR(50) NOT NULL UNIQUE,
    password_hash VARCHAR(100) NOT NULL,
    role VARCHAR(20) NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'AKTIF',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT chk_user_role CHECK (role IN ('ADMIN', 'PETUGAS')),
    CONSTRAINT chk_user_status CHECK (status IN ('AKTIF', 'NONAKTIF'))
) ENGINE=InnoDB;

-- --------------------------------------------
-- Nasabah
-- --------------------------------------------
CREATE TABLE IF NOT EXISTS nasabah (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    id_nasabah VARCHAR(50) NOT NULL UNIQUE,
    nik VARCHAR(50) NOT NULL UNIQUE,
    nama VARCHAR(100) NOT NULL,
    alamat VARCHAR(255),
    no_telepon VARCHAR(30),
    email VARCHAR(100) NOT NULL,
    pin_hash VARCHAR(100) NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'AKTIF',
    tanggal_ditutup DATE NULL,
    keterangan_penutupan TEXT NULL,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT chk_nasabah_status CHECK (status IN ('AKTIF', 'DIBEKUKAN', 'DITUTUP'))
) ENGINE=InnoDB;

-- --------------------------------------------
-- Rekening (Tabungan / Giro / Deposito)
-- --------------------------------------------
CREATE TABLE IF NOT EXISTS rekening (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    nomor_rekening VARCHAR(20) NOT NULL UNIQUE,
    nasabah_id VARCHAR(50) NOT NULL,
    tipe VARCHAR(20) NOT NULL,
    saldo DECIMAL(19,2) NOT NULL DEFAULT 0,
    status VARCHAR(20) NOT NULL DEFAULT 'AKTIF',
    tanggal_pembukaan DATE NOT NULL,
    -- kolom khusus jenis rekening (nullable)
    saldo_minimum DECIMAL(19,2) NULL,
    suku_bunga DECIMAL(12,6) NULL,
    biaya_administrasi DECIMAL(19,2) NULL,
    limit_transaksi DECIMAL(19,2) NULL,
    nominal_deposito DECIMAL(19,2) NULL,
    tenor INT NULL,
    tanggal_jatuh_tempo DATE NULL,
    sudah_dicairkan BOOLEAN NOT NULL DEFAULT FALSE,
    version INT NOT NULL DEFAULT 0,
    CONSTRAINT fk_rekening_nasabah
        FOREIGN KEY (nasabah_id) REFERENCES nasabah(id_nasabah),
    CONSTRAINT chk_rekening_tipe CHECK (tipe IN ('TABUNGAN', 'GIRO', 'DEPOSITO')),
    CONSTRAINT chk_rekening_status CHECK (status IN ('AKTIF', 'DIBEKUKAN', 'DITUTUP')),
    CONSTRAINT chk_rekening_saldo CHECK (saldo >= 0)
) ENGINE=InnoDB;

-- --------------------------------------------
-- Riwayat transaksi (termasuk transaksi GAGAL)
-- --------------------------------------------
CREATE TABLE IF NOT EXISTS transaksi (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    id_transaksi VARCHAR(20) NOT NULL UNIQUE,
    jenis VARCHAR(40) NOT NULL,
    nominal DECIMAL(19,2) NOT NULL DEFAULT 0,
    tanggal DATETIME NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'BERHASIL',
    keterangan TEXT,
    rekening_sumber VARCHAR(20) NULL,
    rekening_tujuan VARCHAR(20) NULL,
    user_id VARCHAR(20) NULL,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT chk_transaksi_status CHECK (status IN ('BERHASIL', 'GAGAL'))
) ENGINE=InnoDB;

-- --------------------------------------------
-- Laporan Petugas ke Admin
-- --------------------------------------------
CREATE TABLE IF NOT EXISTS laporan_petugas (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    id_laporan VARCHAR(20) NOT NULL UNIQUE,
    petugas_id VARCHAR(20) NOT NULL,
    nasabah_id VARCHAR(50) NULL,
    kategori VARCHAR(40) NOT NULL,
    judul VARCHAR(150) NOT NULL,
    isi TEXT NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'BARU',
    catatan_admin TEXT NULL,
    ditangani_oleh VARCHAR(20) NULL,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NULL,
    CONSTRAINT chk_laporan_status CHECK (status IN ('BARU', 'DIPROSES', 'SELESAI'))
) ENGINE=InnoDB;

-- --------------------------------------------
-- Index penunjang laporan
-- --------------------------------------------
CREATE INDEX idx_rekening_nasabah ON rekening(nasabah_id);
CREATE INDEX idx_rekening_status ON rekening(status);
CREATE INDEX idx_transaksi_jenis_status ON transaksi(jenis, status);
CREATE INDEX idx_transaksi_tanggal ON transaksi(tanggal);
CREATE INDEX idx_laporan_petugas_status ON laporan_petugas(status);
CREATE INDEX idx_laporan_petugas_waktu ON laporan_petugas(created_at);

-- Akun default (admin/petugas) dibuat otomatis oleh aplikasi
-- menggunakan hash BCrypt saat tabel users masih kosong.
