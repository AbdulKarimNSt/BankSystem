package com.banksystem.service;

import com.banksystem.db.UnitOfWork;
import com.banksystem.model.Nasabah;
import com.banksystem.model.Rekening;
import com.banksystem.model.StatusNasabah;
import com.banksystem.model.StatusRekening;
import com.banksystem.repository.NasabahRepository;
import com.banksystem.repository.RekeningRepository;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Service nasabah. Jika repository disuntikkan, seluruh perubahan ditulis ke
 * database. Konstruktor tanpa repository tetap dipakai oleh pengujian lama
 * sehingga perilaku in-memory tidak berubah.
 */
public class NasabahService {

    private static final Pattern ID_NASABAH = Pattern.compile("^N(\\d+)$");

    private List<Nasabah> daftarNasabah;
    private RekeningService rekeningService;

    private final NasabahRepository nasabahRepo;
    private final RekeningRepository rekeningRepo;

    public NasabahService() {
        this(null, null);
    }

    /** Konstruktor lama untuk pengujian in-memory. */
    public NasabahService(RekeningService rekeningService) {
        this(null, null);
        this.rekeningService = rekeningService;
    }

    public NasabahService(
            NasabahRepository nasabahRepo,
            RekeningRepository rekeningRepo) {

        this.nasabahRepo = nasabahRepo;
        this.rekeningRepo = rekeningRepo;
        this.daftarNasabah = new ArrayList<>();

        if (nasabahRepo != null) {
            muatUlang();
        }
    }

    public void setRekeningService(RekeningService rekeningService) {
        this.rekeningService = rekeningService;
    }

    private boolean dbMode() {
        return nasabahRepo != null;
    }

    /** Memuat ulang data nasabah dari database. */
    public final void muatUlang() {

        if (!dbMode()) {
            return;
        }

        try (UnitOfWork uow = UnitOfWork.mulai()) {
            List<Nasabah> hasil = nasabahRepo.findAll(uow.getConnection());
            List<Nasabah> baru = new ArrayList<>();

            for (Nasabah dariDatabase : hasil) {
                Nasabah lama = cariNasabahById(dariDatabase.getIdNasabah());
                if (lama != null) {
                    salinKe(lama, dariDatabase);
                    baru.add(lama);
                } else {
                    baru.add(dariDatabase);
                }
            }
            daftarNasabah = baru;
            uow.commit();
        } catch (SQLException e) {
            System.out.println(
                    "Peringatan: gagal memuat nasabah dari database: "
                            + e.getMessage()
            );
        }
    }

    private void pulihkan() {
        muatUlang();
        if (rekeningService != null) {
            rekeningService.muatUlang();
        }
    }

    /**
     * Membuat ID nasabah berikutnya dengan format N0001, N0002, dan seterusnya.
     * Nomor diambil dari ID terbesar yang sudah ada supaya tidak menimpa data.
     */
    public String generateIdNasabah() {
        muatUlang();

        int terbesar = 0;
        for (Nasabah nasabah : daftarNasabah) {
            String id = nasabah.getIdNasabah();
            if (id == null) {
                continue;
            }
            Matcher matcher = ID_NASABAH.matcher(id.trim());
            if (!matcher.matches()) {
                continue;
            }
            try {
                terbesar = Math.max(terbesar, Integer.parseInt(matcher.group(1)));
            } catch (NumberFormatException e) {
                // ID di luar rentang int diabaikan; pencarian tetap berlanjut.
            }
        }

        String idBaru;
        do {
            idBaru = String.format("N%04d", ++terbesar);
        } while (cariNasabahById(idBaru) != null);
        return idBaru;
    }

    // Menambahkan nasabah
    public boolean tambahNasabah(Nasabah nasabah) {

        if (nasabah == null) {
            return false;
        }

        if (dbMode()) {
            try (UnitOfWork uow = UnitOfWork.mulai()) {
                Connection conn = uow.getConnection();

                if (nasabahRepo.existsByNik(conn, nasabah.getNik())) {
                    System.out.println("NIK sudah terdaftar!");
                    return false;
                }

                if (nasabahRepo.existsById(conn, nasabah.getIdNasabah())) {
                    System.out.println("ID nasabah sudah terdaftar!");
                    return false;
                }

                nasabahRepo.save(conn, nasabah);
                daftarNasabah.add(nasabah);
                uow.commit();

                System.out.println("Nasabah berhasil ditambahkan!");
                return true;

            } catch (SQLException e) {
                System.out.println(
                        "Gagal menambah nasabah: " + e.getMessage()
                );
                pulihkan();
                return false;
            }
        }

        // Memeriksa NIK agar tidak duplikat
        for (Nasabah data : daftarNasabah) {
            if (data.getNik().equals(nasabah.getNik())) {
                System.out.println("NIK sudah terdaftar!");
                return false;
            }
        }

        // Memeriksa ID nasabah agar tidak duplikat
        for (Nasabah data : daftarNasabah) {
            if (data.getIdNasabah().equals(nasabah.getIdNasabah())) {
                System.out.println("ID nasabah sudah terdaftar!");
                return false;
            }
        }

        daftarNasabah.add(nasabah);
        System.out.println("Nasabah berhasil ditambahkan!");

        return true;
    }

    // Menampilkan semua nasabah
    public void tampilkanSemuaNasabah() {

        if (daftarNasabah.isEmpty()) {
            System.out.println("Belum ada data nasabah.");
            return;
        }

        for (Nasabah nasabah : daftarNasabah) {
            nasabah.tampilkanData();
            System.out.println("-------------------------");
        }
    }

    // Mencari nasabah berdasarkan NIK
    public Nasabah cariNasabah(String nik) {

        if (nik == null || nik.trim().isEmpty()) {
            return null;
        }

        for (Nasabah nasabah : daftarNasabah) {
            if (nasabah.getNik().equals(nik.trim())) {
                return nasabah;
            }
        }

        return null;
    }

    /** Dipakai RekeningService untuk mencari pemilik rekening. */
    public Nasabah cariNasabahById(String idNasabah) {

        if (idNasabah == null || idNasabah.trim().isEmpty()) {
            return null;
        }

        for (Nasabah nasabah : daftarNasabah) {
            if (nasabah.getIdNasabah().equals(idNasabah.trim())) {
                return nasabah;
            }
        }

        return null;
    }

    /** Menyalin data database ke objek nasabah yang sudah dipakai aplikasi. */
    private void salinKe(Nasabah target, Nasabah sumber) {
        target.setNama(sumber.getNama());
        target.setAlamat(sumber.getAlamat());
        target.setNoTelepon(sumber.getNoTelepon());
        target.setEmail(sumber.getEmail());
        target.setPinHash(sumber.getPinHash());
        target.setStatus(sumber.getStatus());
        target.setTanggalDitutup(sumber.getTanggalDitutup());
        target.setKeteranganPenutupan(sumber.getKeteranganPenutupan());
    }

    // ---------------------------------------------------------------
    // PIN nasabah
    // ---------------------------------------------------------------

    /** Apakah nasabah sudah memiliki PIN tersimpan. */
    public boolean punyaPin(String idNasabah) {
        Nasabah nasabah = cariNasabahById(idNasabah);
        return nasabah != null && nasabah.punyaPin();
    }

    /** Memasang PIN pertama kali untuk nasabah yang belum memiliki PIN. */
    public boolean pasangPin(String idNasabah, String pin) {
        Nasabah nasabah = cariNasabahById(idNasabah);

        if (nasabah == null || nasabah.isDitutup()) {
            return false;
        }

        if (nasabah.punyaPin() || !PinUtil.valid(pin)) {
            return false;
        }

        return simpanPin(nasabah, PinUtil.hash(pin));
    }

    /** Mengubah PIN; PIN lama wajib benar agar tidak bisa diganti sepihak. */
    public boolean ubahPin(String idNasabah, String pinLama, String pinBaru) {
        Nasabah nasabah = cariNasabahById(idNasabah);

        if (nasabah == null || nasabah.isDitutup()) {
            return false;
        }

        if (!PinUtil.valid(pinBaru) || !verifikasiPin(idNasabah, pinLama)) {
            return false;
        }

        return simpanPin(nasabah, PinUtil.hash(pinBaru));
    }

    /** Memverifikasi PIN nasabah dengan hash tersimpan. */
    public boolean verifikasiPin(String idNasabah, String pin) {
        Nasabah nasabah = cariNasabahById(idNasabah);

        if (nasabah == null || !nasabah.punyaPin()) {
            return false;
        }

        return PinUtil.cocok(pin, nasabah.getPinHash());
    }

    /** Menyimpan hash PIN baru ke database (atau memori saat mode pengujian). */
    private boolean simpanPin(Nasabah nasabah, String hashPin) {

        if (!dbMode()) {
            nasabah.setPinHash(hashPin);
            return true;
        }

        try (UnitOfWork uow = UnitOfWork.mulai()) {
            nasabah.setPinHash(hashPin);
            nasabahRepo.update(uow.getConnection(), nasabah);
            uow.commit();
            return true;

        } catch (SQLException e) {
            System.out.println("Gagal menyimpan PIN: " + e.getMessage());
            pulihkan();
            return false;
        }
    }

    // Mengubah data nasabah
    public boolean ubahNasabah(
        String nik,
        String nama,
        String alamat,
        String telepon,
        String email
    ) {

        Nasabah nasabah = cariNasabah(nik);

        if (nasabah == null) {
            System.out.println("Nasabah tidak ditemukan!");
            return false;
        }

        if (nasabah.isDitutup()) {
            System.out.println("Nasabah sudah DITUTUP dan tidak dapat diubah!");
            return false;
        }

        try {
            nasabah.setNama(nama);
            nasabah.setEmail(email);
        } catch (IllegalArgumentException e) {
            System.out.println(e.getMessage());
            return false;
        }

        nasabah.setAlamat(alamat);
        nasabah.setNoTelepon(telepon);

        if (dbMode()) {
            try (UnitOfWork uow = UnitOfWork.mulai()) {
                nasabahRepo.update(uow.getConnection(), nasabah);
                uow.commit();
                return true;
            } catch (SQLException e) {
                System.out.println(
                        "Gagal mengubah nasabah: " + e.getMessage()
                );
                pulihkan();
                return false;
            }
        }

        return true;
    }

    // Membekukan nasabah dan seluruh rekeningnya
    public boolean bekukanNasabah(String nik) {

        Nasabah nasabah = cariNasabah(nik);

        if (nasabah == null) {
            System.out.println("Nasabah tidak ditemukan!");
            return false;
        }

        if (nasabah.isDitutup()) {
            System.out.println("Nasabah sudah DITUTUP!");
            return false;
        }

        if (nasabah.isDibekukan()) {
            System.out.println("Nasabah sudah DIBEKUKAN!");
            return false;
        }

        if (dbMode()) {
            try (UnitOfWork uow = UnitOfWork.mulai()) {
                Connection conn = uow.getConnection();

                nasabah.setStatus(StatusNasabah.DIBEKUKAN);
                nasabahRepo.update(conn, nasabah);

                if (rekeningService != null) {
                    for (Rekening rekening
                            : rekeningService.cariRekeningByNasabah(nasabah)) {
                        if (!rekening.isDitutup()) {
                            rekening.bekukan();
                            rekeningRepo.update(conn, rekening);
                        }
                    }
                }

                uow.commit();
                System.out.println(
                        "Nasabah dan seluruh rekeningnya berhasil DIBEKUKAN."
                );
                return true;

            } catch (RuntimeException | SQLException e) {
                System.out.println("Gagal membekukan nasabah: " + e.getMessage());
                pulihkan();
                return false;
            }
        }

        nasabah.setStatus(StatusNasabah.DIBEKUKAN);

        if (rekeningService != null) {
            for (Rekening rekening : rekeningService.cariRekeningByNasabah(nasabah)) {
                if (!rekening.isDitutup()) {
                    rekening.bekukan();
                }
            }
        }

        System.out.println("Nasabah dan seluruh rekeningnya berhasil DIBEKUKAN.");
        return true;
    }

    // Membatalkan pembekuan nasabah
    public boolean aktifkanNasabah(String nik) {

        Nasabah nasabah = cariNasabah(nik);

        if (nasabah == null || !nasabah.isDibekukan()) {
            System.out.println("Nasabah tidak dalam kondisi DIBEKUKAN!");
            return false;
        }

        if (dbMode()) {
            try (UnitOfWork uow = UnitOfWork.mulai()) {
                Connection conn = uow.getConnection();

                nasabah.setStatus(StatusNasabah.AKTIF);
                nasabahRepo.update(conn, nasabah);

                if (rekeningService != null) {
                    for (Rekening rekening
                            : rekeningService.cariRekeningByNasabah(nasabah)) {
                        if (rekening.isDibekukan()) {
                            rekening.aktifkanRekening();
                            rekeningRepo.update(conn, rekening);
                        }
                    }
                }

                uow.commit();
                System.out.println(
                        "Nasabah dan rekeningnya berhasil diaktifkan kembali."
                );
                return true;

            } catch (RuntimeException | SQLException e) {
                System.out.println(
                        "Gagal mengaktifkan nasabah: " + e.getMessage()
                );
                pulihkan();
                return false;
            }
        }

        nasabah.setStatus(StatusNasabah.AKTIF);

        if (rekeningService != null) {
            for (Rekening rekening : rekeningService.cariRekeningByNasabah(nasabah)) {
                if (rekening.isDibekukan()) {
                    rekening.aktifkanRekening();
                }
            }
        }

        System.out.println("Nasabah dan rekeningnya berhasil diaktifkan kembali.");
        return true;
    }

    /**
     * Menutup/mengarsipkan nasabah. Dana tidak boleh tercecer:
     * semua rekening wajib DITUTUP dengan saldo 0.
     */
    public boolean tutupNasabah(String nik, String keterangan) {

        Nasabah nasabah = cariNasabah(nik);

        if (nasabah == null) {
            System.out.println("Nasabah tidak ditemukan!");
            return false;
        }

        if (nasabah.isDitutup()) {
            System.out.println("Nasabah sudah DITUTUP!");
            return false;
        }

        if (rekeningService != null) {
            List<Rekening> rekeningList =
                    rekeningService.cariRekeningByNasabah(nasabah);

            for (Rekening rekening : rekeningList) {
                if (rekening.getStatus() != StatusRekening.DITUTUP
                        || rekening.getSaldo().compareTo(BigDecimal.ZERO) != 0) {
                    System.out.println(
                            "Rekening " + rekening.getNomorRekening()
                            + " masih " + rekening.getStatus()
                            + " dengan saldo Rp" + rekening.getSaldo()
                            + ". Pindahkan dana beku dan tutup semua rekening dulu!"
                    );
                    return false;
                }
            }
        }

        nasabah.setStatus(StatusNasabah.DITUTUP);
        nasabah.setTanggalDitutup(LocalDate.now());
        nasabah.setKeteranganPenutupan(keterangan);

        if (dbMode()) {
            try (UnitOfWork uow = UnitOfWork.mulai()) {
                nasabahRepo.update(uow.getConnection(), nasabah);
                uow.commit();
            } catch (SQLException e) {
                System.out.println(
                        "Gagal menutup nasabah: " + e.getMessage()
                );
                pulihkan();
                return false;
            }
        }

        System.out.println("Nasabah berhasil DITUTUP dan diarsipkan.");
        return true;
    }

    /**
     * Alias untuk menu lama "Hapus Data Nasabah".
     * Sekarang bersifat arsip (soft delete), bukan remove permanen.
     */
    public boolean hapusNasabah(String nik) {
        return tutupNasabah(nik, "Diariskan melalui menu hapus nasabah.");
    }

    // Hapus permanen hanya jika nasabah sudah DITUTUP
    public boolean hapusNasabahPermanen(String nik) {

        Nasabah nasabah = cariNasabah(nik);

        if (nasabah == null) {
            return false;
        }

        if (!nasabah.isDitutup()) {
            System.out.println(
                    "Hanya nasabah DITUTUP yang boleh dihapus permanen!"
            );
            return false;
        }

        if (dbMode()) {
            try (UnitOfWork uow = UnitOfWork.mulai()) {
                if (rekeningRepo != null) {
                    rekeningRepo.deleteByNasabah(
                            uow.getConnection(), nasabah.getIdNasabah()
                    );
                }
                nasabahRepo.deletePermanen(
                        uow.getConnection(), nasabah.getIdNasabah()
                );
                daftarNasabah.remove(nasabah);
                uow.commit();
            } catch (SQLException e) {
                System.out.println(
                        "Gagal menghapus nasabah permanen: " + e.getMessage()
                );
                pulihkan();
                return false;
            }
        } else {
            daftarNasabah.remove(nasabah);
        }

        System.out.println("Data nasabah dihapus permanen.");
        return true;
    }

    /** Daftar nasabah untuk ditampilkan lapisan web (read-only). */
    public List<Nasabah> getDaftarNasabah() {
        return java.util.Collections.unmodifiableList(daftarNasabah);
    }

    // Menghitung jumlah nasabah
    public int getJumlahNasabah() {
        return daftarNasabah.size();
    }

    public int getJumlahNasabahAktif() {
        int jumlah = 0;
        for (Nasabah nasabah : daftarNasabah) {
            if (nasabah.getStatus() == StatusNasabah.AKTIF) {
                jumlah++;
            }
        }
        return jumlah;
    }

    public int getJumlahNasabahBeku() {
        int jumlah = 0;
        for (Nasabah nasabah : daftarNasabah) {
            if (nasabah.getStatus() == StatusNasabah.DIBEKUKAN) {
                jumlah++;
            }
        }
        return jumlah;
    }

    public int getJumlahNasabahDitutup() {
        int jumlah = 0;
        for (Nasabah nasabah : daftarNasabah) {
            if (nasabah.getStatus() == StatusNasabah.DITUTUP) {
                jumlah++;
            }
        }
        return jumlah;
    }
}
