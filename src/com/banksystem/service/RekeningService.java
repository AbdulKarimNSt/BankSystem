package com.banksystem.service;

import com.banksystem.db.UnitOfWork;
import com.banksystem.model.Deposito;
import com.banksystem.model.Giro;
import com.banksystem.model.Nasabah;
import com.banksystem.model.Rekening;
import com.banksystem.model.StatusRekening;
import com.banksystem.model.Tabungan;
import com.banksystem.repository.RekeningRepository;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;

/**
 * Service rekening. Saat repository disuntikkan, nomor rekening diambil dari
 * primary key database (100000 + id) dan setiap perubahan langsung tersimpan.
 */
public class RekeningService {

    private List<Rekening> daftarRekening;
    private int nomorTerakhir;

    private final Function<String, Nasabah> pencariNasabah;
    private final RekeningRepository repo;

    public RekeningService() {
        this(null, null);
    }

    public RekeningService(
            Function<String, Nasabah> pencariNasabah,
            RekeningRepository repo) {

        this.pencariNasabah = pencariNasabah;
        this.repo = repo;
        this.daftarRekening = new ArrayList<>();
        this.nomorTerakhir = 100001;

        if (repo != null) {
            muatUlang();
        }
    }

    private boolean dbMode() {
        return repo != null;
    }

    /** Memuat seluruh rekening dari database. */
    public final void muatUlang() {

        if (!dbMode() || pencariNasabah == null) {
            return;
        }

        try (UnitOfWork uow = UnitOfWork.mulai()) {
            List<Rekening> hasil = repo.findAll(
                    uow.getConnection(), pencariNasabah
            );

            // Perbarui objek yang sudah ada agar referensi yang dipegang
            // dashboard/service lain tidak menjadi stale setelah rollback.
            List<Rekening> baru = new ArrayList<>();
            for (Rekening rekeningDatabase : hasil) {
                Rekening lama = cariRekening(rekeningDatabase.getNomorRekening());
                if (lama != null) {
                    salinKe(lama, rekeningDatabase);
                    baru.add(lama);
                } else {
                    baru.add(rekeningDatabase);
                }
            }
            daftarRekening = baru;
            uow.commit();

            int terbesar = 100000;
            for (Rekening rekening : daftarRekening) {
                try {
                    int nomor = Integer.parseInt(rekening.getNomorRekening());
                    if (nomor > terbesar) {
                        terbesar = nomor;
                    }
                } catch (NumberFormatException ignored) {
                    // Nomor lama bukan angka diabaikan
                }
            }
            nomorTerakhir = terbesar + 1;

        } catch (SQLException e) {
            System.out.println(
                    "Peringatan: gagal memuat rekening dari database: "
                            + e.getMessage()
            );
        }
    }

    private boolean nasabahValid(Nasabah nasabah) {
        if (nasabah == null || !nasabah.isAktif()) {
            System.out.println(
                    "Nasabah tidak aktif! Nasabah harus AKTIF untuk membuka rekening."
            );
            return false;
        }
        return true;
    }

    /** Simpan rekening baru, baik ke database maupun ke memori. */
    private boolean simpanRekeningBaru(Rekening rekening) {

        if (!dbMode()) {
            daftarRekening.add(rekening);
            nomorTerakhir++;
            return true;
        }

        try (UnitOfWork uow = UnitOfWork.mulai()) {
            long id = repo.save(uow.getConnection(), rekening);
            if (id <= 0) {
                throw new SQLException("Primary key rekening tidak dibuat!");
            }

            rekening.setIdDatabase(id);
            String nomor = String.valueOf(100000 + id);
            rekening.setNomorRekening(nomor);
            repo.updateNomor(uow.getConnection(), id, nomor);

            daftarRekening.add(rekening);
            uow.commit();
            return true;

        } catch (SQLException e) {
            System.out.println("Gagal menyimpan rekening: " + e.getMessage());
            muatUlang();
            return false;
        }
    }

    // Membuka rekening tabungan
    public Tabungan bukaTabungan(
            Nasabah nasabah,
            BigDecimal saldoAwal) {

        if (!nasabahValid(nasabah) || saldoAwal == null ||
                saldoAwal.compareTo(BigDecimal.ZERO) < 0) {
            System.out.println("Data pembukaan rekening tidak valid!");
            return null;
        }

        Tabungan rekening = new Tabungan(
                String.valueOf(nomorTerakhir), saldoAwal, nasabah
        );

        if (!simpanRekeningBaru(rekening)) {
            return null;
        }

        System.out.println("Rekening tabungan berhasil dibuat!");
        System.out.println("Nomor rekening: " + rekening.getNomorRekening());

        return rekening;
    }

    // Membuka rekening giro
    public Giro bukaGiro(
            Nasabah nasabah,
            BigDecimal saldoAwal) {

        if (!nasabahValid(nasabah) || saldoAwal == null ||
                saldoAwal.compareTo(BigDecimal.ZERO) < 0) {
            System.out.println("Data pembukaan rekening tidak valid!");
            return null;
        }

        Giro rekening = new Giro(
                String.valueOf(nomorTerakhir), saldoAwal, nasabah
        );

        if (!simpanRekeningBaru(rekening)) {
            return null;
        }

        System.out.println("Rekening giro berhasil dibuat!");
        System.out.println("Nomor rekening: " + rekening.getNomorRekening());

        return rekening;
    }

    // Membuka rekening deposito
    public Deposito bukaDeposito(
            Nasabah nasabah,
            BigDecimal saldoAwal,
            int tenorBulan) {

        if (!nasabahValid(nasabah) || saldoAwal == null ||
                saldoAwal.compareTo(BigDecimal.ZERO) < 0) {
            System.out.println("Data pembukaan rekening tidak valid!");
            return null;
        }

        // Validasi tenor deposito
        if (tenorBulan <= 0) {
            System.out.println("Tenor deposito harus lebih dari 0 bulan!");
            return null;
        }

        Deposito rekening = new Deposito(
                String.valueOf(nomorTerakhir),
                saldoAwal,
                nasabah,
                tenorBulan
        );

        if (!simpanRekeningBaru(rekening)) {
            return null;
        }

        System.out.println("Rekening deposito berhasil dibuat!");
        System.out.println("Nomor rekening: " + rekening.getNomorRekening());

        return rekening;
    }

    // Mencari rekening berdasarkan nomor
    public Rekening cariRekening(String nomorRekening) {

        if (nomorRekening == null) {
            return null;
        }

        for (Rekening rekening : daftarRekening) {
            if (rekening.getNomorRekening().equals(nomorRekening.trim())) {
                return rekening;
            }
        }

        return null;
    }

    // Mencari seluruh rekening milik nasabah
    public List<Rekening> cariRekeningByNasabah(Nasabah nasabah) {

        List<Rekening> hasil = new ArrayList<>();

        if (nasabah == null) {
            return hasil;
        }

        for (Rekening rekening : daftarRekening) {
            if (rekening.getNasabah().getIdNasabah()
                    .equals(nasabah.getIdNasabah())) {
                hasil.add(rekening);
            }
        }

        return hasil;
    }

    /** Menyalin data database ke objek yang sudah dipakai aplikasi. */
    private void salinKe(Rekening target, Rekening sumber) {

        target.setIdDatabase(sumber.getIdDatabase());
        target.setNomorRekening(sumber.getNomorRekening());
        target.setSaldo(sumber.getSaldo());
        target.setStatus(sumber.getStatus());
        target.setTanggalPembukaan(sumber.getTanggalPembukaan());

        if (target instanceof Tabungan && sumber instanceof Tabungan) {
            Tabungan tTarget = (Tabungan) target;
            Tabungan tSumber = (Tabungan) sumber;
            tTarget.setSaldoMinimum(tSumber.getSaldoMinimum());
            tTarget.setSukuBunga(tSumber.getSukuBunga());
            tTarget.setBiayaAdministrasi(tSumber.getBiayaAdministrasi());

        } else if (target instanceof Giro && sumber instanceof Giro) {
            Giro gTarget = (Giro) target;
            Giro gSumber = (Giro) sumber;
            gTarget.setBiayaAdministrasi(gSumber.getBiayaAdministrasi());
            gTarget.setLimitTransaksi(gSumber.getLimitTransaksi());
            gTarget.setSukuBunga(gSumber.getSukuBunga());

        } else if (target instanceof Deposito && sumber instanceof Deposito) {
            Deposito dTarget = (Deposito) target;
            Deposito dSumber = (Deposito) sumber;
            dTarget.setTanggalJatuhTempo(dSumber.getTanggalJatuhTempo());
            dTarget.setSudahDicairkan(dSumber.isSudahDicairkan());
        }
    }

    // Menampilkan semua rekening
    public void tampilkanSemuaRekening() {

        if (daftarRekening.isEmpty()) {
            System.out.println("Belum ada rekening.");
            return;
        }

        for (Rekening rekening : daftarRekening) {
            rekening.tampilkanRekening();
            System.out.println("-------------------------");
        }
    }

    // Menampilkan rekening milik nasabah
    public void tampilkanRekeningNasabah(Nasabah nasabah) {

        if (nasabah == null) {
            System.out.println("Data nasabah tidak valid!");
            return;
        }

        List<Rekening> rekeningNasabah = cariRekeningByNasabah(nasabah);

        if (rekeningNasabah.isEmpty()) {
            System.out.println("Nasabah belum memiliki rekening.");
            return;
        }

        for (Rekening rekening : rekeningNasabah) {
            rekening.tampilkanRekening();
            System.out.println("-------------------------");
        }
    }

    /** Daftar rekening untuk ditampilkan lapisan web (read-only). */
    public List<Rekening> getDaftarRekening() {
        return java.util.Collections.unmodifiableList(daftarRekening);
    }

    // Menghitung jumlah seluruh rekening
    public int getJumlahRekening() {
        return daftarRekening.size();
    }

    // Total saldo seluruh rekening (rekening DITUTUP saldonya sudah 0)
    public BigDecimal getTotalSaldo() {

        BigDecimal total = BigDecimal.ZERO;

        for (Rekening rekening : daftarRekening) {
            total = total.add(rekening.getSaldo());
        }

        return total;
    }

    // Total dana yang sedang dibekukan
    public BigDecimal getTotalSaldoBeku() {

        BigDecimal total = BigDecimal.ZERO;

        for (Rekening rekening : daftarRekening) {
            if (rekening.getStatus() == StatusRekening.DIBEKUKAN) {
                total = total.add(rekening.getSaldo());
            }
        }

        return total;
    }
}
