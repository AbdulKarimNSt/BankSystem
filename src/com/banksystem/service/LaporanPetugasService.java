package com.banksystem.service;

import com.banksystem.db.UnitOfWork;
import com.banksystem.model.KategoriLaporan;
import com.banksystem.model.LaporanPetugas;
import com.banksystem.repository.LaporanPetugasRepository;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

/**
 * Service laporan Petugas ke Admin. Semua perubahan ditulis ke database dalam
 * satu unit transaksi.
 */
public class LaporanPetugasService {

    private final LaporanPetugasRepository repo;
    private final NasabahService nasabahService;

    public LaporanPetugasService(
            LaporanPetugasRepository repo,
            NasabahService nasabahService) {

        this.repo = repo;
        this.nasabahService = nasabahService;
    }

    /** Petugas mengirim laporan baru. Status awal selalu BARU. */
    public LaporanPetugas buatLaporan(
            String petugasId,
            String nasabahId,
            String kategori,
            String judul,
            String isi) {

        KategoriLaporan kategoriNilai = KategoriLaporan.dari(kategori);
        if (kategoriNilai == null) {
            throw new IllegalArgumentException("Kategori laporan tidak valid!");
        }

        String nasabahBersih = nasabahId == null || nasabahId.isBlank()
                ? null : nasabahId.trim();

        if (nasabahBersih != null
                && nasabahService.cariNasabahById(nasabahBersih) == null) {
            throw new IllegalArgumentException(
                    "Nasabah yang dilaporkan tidak ditemukan!");
        }

        try (UnitOfWork uow = UnitOfWork.mulai()) {
            Connection conn = uow.getConnection();
            String idLaporan = repo.nextId(conn);
            LaporanPetugas laporan = new LaporanPetugas(
                    idLaporan, petugasId, nasabahBersih,
                    kategoriNilai, judul, isi
            );

            laporan.setId(repo.save(conn, laporan));
            uow.commit();
            return laporan;
        } catch (SQLException e) {
            throw new IllegalStateException(
                    "Gagal menyimpan laporan: " + e.getMessage(), e);
        }
    }

    /** Admin menindaklanjuti laporan dengan status DIPROSES atau SELESAI. */
    public LaporanPetugas tanganiLaporan(
            String idLaporan,
            String status,
            String catatanAdmin,
            String adminId) {

        if (!LaporanPetugas.STATUS_DIPROSES.equals(status)
                && !LaporanPetugas.STATUS_SELESAI.equals(status)) {
            throw new IllegalArgumentException(
                    "Status laporan hanya boleh DIPROSES atau SELESAI!");
        }

        String catatan = catatanAdmin == null ? "" : catatanAdmin.trim();

        try (UnitOfWork uow = UnitOfWork.mulai()) {
            Connection conn = uow.getConnection();
            LaporanPetugas laporan = repo.findById(conn, idLaporan);

            if (laporan == null) {
                throw new IllegalArgumentException("Laporan tidak ditemukan!");
            }
            if (laporan.isSelesai()) {
                throw new IllegalArgumentException(
                        "Laporan ini sudah selesai ditangani!");
            }

            repo.updateStatus(
                    conn, idLaporan, status, catatan, adminId);
            uow.commit();
            return repo.findById(conn, idLaporan);
        } catch (SQLException e) {
            throw new IllegalStateException(
                    "Gagal memperbarui laporan: " + e.getMessage(), e);
        }
    }

    public List<LaporanPetugas> getDaftarLaporan() {
        try (UnitOfWork uow = UnitOfWork.mulai()) {
            return repo.findAll(uow.getConnection());
        } catch (SQLException e) {
            throw new IllegalStateException(
                    "Gagal memuat laporan: " + e.getMessage(), e);
        }
    }

    public List<LaporanPetugas> getLaporanPetugas(String petugasId) {
        try (UnitOfWork uow = UnitOfWork.mulai()) {
            return repo.findByPetugas(uow.getConnection(), petugasId);
        } catch (SQLException e) {
            throw new IllegalStateException(
                    "Gagal memuat laporan: " + e.getMessage(), e);
        }
    }

    public LaporanPetugas getLaporan(String idLaporan) {
        try (UnitOfWork uow = UnitOfWork.mulai()) {
            return repo.findById(uow.getConnection(), idLaporan);
        } catch (SQLException e) {
            throw new IllegalStateException(
                    "Gagal memuat laporan: " + e.getMessage(), e);
        }
    }

    public List<LaporanPetugas> getLaporanTerbaru(int batas) {
        return getDaftarLaporan().stream().limit(batas).toList();
    }

    public List<LaporanPetugas> getLaporanPerluTindakan(int batas) {
        return getDaftarLaporan().stream()
                .filter(l -> !l.isSelesai())
                .limit(batas)
                .toList();
    }

    public long getJumlahBaru() {
        return getDaftarLaporan().stream()
                .filter(LaporanPetugas::isBaru)
                .count();
    }

    public long getJumlahDiproses() {
        return getDaftarLaporan().stream()
                .filter(LaporanPetugas::isDiproses)
                .count();
    }

    public long getJumlahSelesai() {
        return getDaftarLaporan().stream()
                .filter(LaporanPetugas::isSelesai)
                .count();
    }
}
