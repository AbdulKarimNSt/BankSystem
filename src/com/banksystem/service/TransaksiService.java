package com.banksystem.service;

import com.banksystem.db.UnitOfWork;
import com.banksystem.model.Deposito;
import com.banksystem.model.Giro;
import com.banksystem.model.Rekening;
import com.banksystem.model.StatusRekening;
import com.banksystem.model.Tabungan;
import com.banksystem.model.Transaksi;
import com.banksystem.repository.RekeningRepository;
import com.banksystem.repository.TransaksiRepository;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.function.Function;
import java.util.function.Supplier;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Service transaksi. Setiap operasi yang mengubah saldo dan riwayat
 * dijalankan dalam satu UnitOfWork agar commit/rollback bersifat atomik.
 * Konstruktor tanpa repository tetap dipakai pengujian lama (in-memory).
 */
public class TransaksiService {

    // [OOP - Encapsulation] State internal dan dependensi service dibuat private.
    private static final Pattern NOMOR_REKENING = Pattern.compile("\\b\\d{6,}\\b");

    /**
     * ID petugas yang sedang melayani pada thread request ini. Service adalah
     * singleton Spring, sehingga identitas petugas disimpan per-thread dan
     * dibersihkan kembali setelah operasi selesai.
     */
    private static final ThreadLocal<String> USER_AKTIF = new ThreadLocal<>();

    private List<Transaksi> daftarTransaksi;
    private int nomorTransaksi;

    private final RekeningRepository rekeningRepo;
    private final TransaksiRepository transaksiRepo;
    private final Runnable pemulihRekening;
    private final Function<String, Rekening> pencariRekening;

    public TransaksiService() {
        this(null, null, null, null);
    }

    public TransaksiService(
            RekeningRepository rekeningRepo,
            TransaksiRepository transaksiRepo,
            Runnable pemulihRekening) {

        this(rekeningRepo, transaksiRepo, pemulihRekening, null);
    }

    public TransaksiService(
            RekeningRepository rekeningRepo,
            TransaksiRepository transaksiRepo,
            Runnable pemulihRekening,
            Function<String, Rekening> pencariRekening) {

        this.rekeningRepo = rekeningRepo;
        this.transaksiRepo = transaksiRepo;
        this.pemulihRekening = pemulihRekening;
        this.pencariRekening = pencariRekening;
        this.daftarTransaksi = new ArrayList<>();
        this.nomorTransaksi = 1;

        if (transaksiRepo != null) {
            muatUlang();
        }
    }

    private boolean dbMode() {
        return transaksiRepo != null && rekeningRepo != null;
    }

    /**
     * Menjalankan operasi transaksi dengan menandai petugas yang melayani.
     * Identitas disimpan per-thread agar aman meskipun service dipakai
     * bersamaan oleh banyak request.
     */
    private boolean denganUser(String userId, Supplier<Boolean> aksi) {

        String sebelumnya = USER_AKTIF.get();

        if (userId == null || userId.isBlank()) {
            USER_AKTIF.remove();
        } else {
            USER_AKTIF.set(userId);
        }

        try {
            return aksi.get();
        } finally {
            if (sebelumnya == null) {
                USER_AKTIF.remove();
            } else {
                USER_AKTIF.set(sebelumnya);
            }
        }
    }

    private static String userAktif() {
        return USER_AKTIF.get();
    }

    /** Memuat riwayat transaksi dari database. */
    public final void muatUlang() {

        if (transaksiRepo == null) {
            return;
        }

        try (UnitOfWork uow = UnitOfWork.mulai()) {
            daftarTransaksi = new ArrayList<>(
                    transaksiRepo.findAll(uow.getConnection())
            );
            uow.commit();
        } catch (SQLException e) {
            System.out.println(
                    "Peringatan: gagal memuat transaksi dari database: "
                            + e.getMessage()
            );
        }
    }

    private void pulihkan() {
        muatUlang();
        if (pemulihRekening != null) {
            pemulihRekening.run();
        }
    }

    // ---------------------------------------------------------------
    // Helpers pencatatan transaksi
    // ---------------------------------------------------------------

    private Transaksi catatTransaksiMemori(
            String jenis, BigDecimal nominal, String keterangan) {

        String id = String.format("TRX%04d", nomorTransaksi++);
        Transaksi transaksi = new Transaksi(id, jenis, nominal, keterangan);
        transaksi.setUserId(userAktif());
        daftarTransaksi.add(transaksi);
        return transaksi;
    }

    private void catatGagalMemori(
            String jenis, BigDecimal nominal, String keterangan, String alasan) {

        BigDecimal nominalDicatat =
                nominal == null ? BigDecimal.ZERO : nominal;

        Transaksi transaksi = catatTransaksiMemori(
                jenis,
                nominalDicatat,
                keterangan + " | GAGAL: " + alasan
        );
        transaksi.setStatus("GAGAL");
    }

    /** Menulis transaksi pada koneksi yang sama dengan perubahan saldo. */
    private Transaksi tulisTransaksi(
            Connection conn,
            String jenis,
            BigDecimal nominal,
            String keterangan) throws SQLException {

        Transaksi transaksi = new Transaksi(
                "TMP", jenis, nominal == null ? BigDecimal.ZERO : nominal,
                keterangan
        );
        transaksi.setUserId(userAktif());

        long id = transaksiRepo.save(conn, transaksi);
        if (id <= 0) {
            throw new SQLException("Primary key transaksi tidak dibuat!");
        }

        transaksi.setIdDatabase(id);
        String idText = String.format("TRX%04d", id);
        transaksi.setIdTransaksi(idText);
        transaksiRepo.updateIdTransaksi(conn, id, idText);

        daftarTransaksi.add(transaksi);
        return transaksi;
    }

    /** Mencatat transaksi gagal untuk keperluan audit. */
    private void catatGagal(
            String jenis, BigDecimal nominal, String keterangan, String alasan) {

        if (!dbMode()) {
            catatGagalMemori(jenis, nominal, keterangan, alasan);
            return;
        }

        try (UnitOfWork uow = UnitOfWork.mulai()) {
            Transaksi transaksi = new Transaksi(
                    "TMP",
                    jenis,
                    nominal == null ? BigDecimal.ZERO : nominal,
                    keterangan + " | GAGAL: " + alasan
            );
            transaksi.setStatus("GAGAL");
            transaksi.setUserId(userAktif());

            long id = transaksiRepo.save(uow.getConnection(), transaksi);
            transaksi.setIdDatabase(id);
            String idText = String.format("TRX%04d", id);
            transaksi.setIdTransaksi(idText);
            transaksiRepo.updateIdTransaksi(uow.getConnection(), id, idText);

            daftarTransaksi.add(transaksi);
            uow.commit();

        } catch (SQLException e) {
            System.out.println(
                    "Peringatan: gagal mencatat transaksi gagal: "
                            + e.getMessage()
            );
        }
    }

    /**
     * Mencatat percobaan transaksi yang ditolak karena PIN nasabah salah.
     * Dicatat sebagai transaksi GAGAL agar tetap dapat diaudit.
     */
    public void catatPenolakanPin(
            String jenis,
            Rekening rekening,
            BigDecimal nominal,
            String userId) {

        denganUser(userId, () -> {
            String keterangan = "PIN salah"
                    + (rekening == null
                            ? ""
                            : " untuk rekening " + rekening.getNomorRekening());
            catatGagal(jenis, nominal, keterangan, "PIN nasabah salah");
            return true;
        });
    }

    // ---------------------------------------------------------------
    // Operasi bank
    // ---------------------------------------------------------------

    /** Setoran tunai yang dicatat atas nama petugas pelayanan. */
    public boolean setor(Rekening rekening, BigDecimal nominal, String userId) {
        return denganUser(userId, () -> setor(rekening, nominal));
    }

    // [OOP - Polymorphism] Memanggil rekening.setor() pada tipe induk Rekening; perilaku menyesuaikan subclass saat runtime.
    // Setoran tunai
    public boolean setor(Rekening rekening, BigDecimal nominal) {

        if (rekening == null || nominal == null ||
                nominal.compareTo(BigDecimal.ZERO) <= 0) {
            System.out.println("Data setoran tidak valid!");
            catatGagal("SETORAN", nominal, "-", "data tidak valid");
            return false;
        }

        String keterangan =
                "Setoran ke rekening " + rekening.getNomorRekening();

        if (!dbMode()) {
            try {
                rekening.setor(nominal);
                catatTransaksiMemori("SETORAN", nominal, keterangan);
                return true;

            } catch (RuntimeException e) {
                System.out.println("Setoran gagal: " + e.getMessage());
                catatGagalMemori(
                        "SETORAN", nominal, keterangan, e.getMessage()
                );
                return false;
            }
        }

        try (UnitOfWork uow = UnitOfWork.mulai()) {
            rekening.setor(nominal);
            rekeningRepo.update(uow.getConnection(), rekening);
            tulisTransaksi(
                    uow.getConnection(), "SETORAN", nominal, keterangan
            );
            uow.commit();
            return true;

        } catch (RuntimeException | SQLException e) {
            System.out.println("Setoran gagal: " + e.getMessage());
            pulihkan();
            catatGagal("SETORAN", nominal, keterangan, e.getMessage());
            return false;
        }
    }

    /** Penarikan tunai yang dicatat atas nama petugas pelayanan. */
    public boolean tarik(Rekening rekening, BigDecimal nominal, String userId) {
        return denganUser(userId, () -> tarik(rekening, nominal));
    }

    // [OOP - Polymorphism] Memanggil rekening.tarik() pada tipe induk Rekening; tiap subclass (Tabungan/Giro/Deposito) menjalankan aturannya masing-masing.
    // Penarikan tunai
    public boolean tarik(Rekening rekening, BigDecimal nominal) {

        if (rekening == null || nominal == null ||
                nominal.compareTo(BigDecimal.ZERO) <= 0) {
            System.out.println("Data penarikan tidak valid!");
            catatGagal("PENARIKAN", nominal, "-", "data tidak valid");
            return false;
        }

        String keterangan =
                "Penarikan dari rekening " + rekening.getNomorRekening();

        if (!dbMode()) {
            try {
                boolean berhasil = rekening.tarik(nominal);

                if (!berhasil) {
                    catatGagalMemori(
                            "PENARIKAN", nominal, keterangan,
                            "penarikan ditolak rekening"
                    );
                    return false;
                }

                catatTransaksiMemori("PENARIKAN", nominal, keterangan);
                return true;

            } catch (RuntimeException e) {
                System.out.println("Penarikan gagal: " + e.getMessage());
                catatGagalMemori(
                        "PENARIKAN", nominal, keterangan, e.getMessage()
                );
                return false;
            }
        }

        try (UnitOfWork uow = UnitOfWork.mulai()) {
            boolean berhasil = rekening.tarik(nominal);

            if (!berhasil) {
                throw new IllegalStateException("penarikan ditolak rekening");
            }

            rekeningRepo.update(uow.getConnection(), rekening);
            tulisTransaksi(
                    uow.getConnection(), "PENARIKAN", nominal, keterangan
            );
            uow.commit();
            return true;

        } catch (RuntimeException | SQLException e) {
            System.out.println("Penarikan gagal: " + e.getMessage());
            pulihkan();
            catatGagal("PENARIKAN", nominal, keterangan, e.getMessage());
            return false;
        }
    }

    // [OOP - Polymorphism (Overloading)] Overloading method transfer() dengan dan tanpa parameter catatan.
    // Transfer antar rekening
    public boolean transfer(
            Rekening pengirim,
            Rekening penerima,
            BigDecimal nominal) {

        return transfer(pengirim, penerima, nominal, null);
    }

    // Transfer antar rekening dengan catatan tambahan pada riwayat transaksi
    public boolean transfer(
            Rekening pengirim,
            Rekening penerima,
            BigDecimal nominal,
            String catatan) {

        String keterangan = "-";

        if (pengirim != null && penerima != null) {
            keterangan = "Dari rekening " + pengirim.getNomorRekening()
                    + " ke rekening " + penerima.getNomorRekening();
        }
        keterangan = denganCatatan(keterangan, catatan);

        if (pengirim == null || penerima == null || nominal == null) {
            System.out.println("Data transfer tidak valid!");
            catatGagal("TRANSFER", nominal, keterangan, "data tidak valid");
            return false;
        }

        if (pengirim == penerima ||
                pengirim.getNomorRekening().equals(
                        penerima.getNomorRekening())) {
            System.out.println("Rekening tujuan tidak boleh sama!");
            catatGagal(
                    "TRANSFER", nominal, keterangan, "rekening tujuan sama"
            );
            return false;
        }

        if (nominal.compareTo(BigDecimal.ZERO) <= 0) {
            System.out.println("Nominal transfer harus lebih dari 0!");
            catatGagal(
                    "TRANSFER", nominal, keterangan, "nominal tidak valid"
            );
            return false;
        }

        // Deposito tidak boleh menjadi pengirim maupun penerima transfer biasa.
        if (pengirim instanceof Deposito) {
            System.out.println(
                    "Deposito tidak dapat melakukan transfer biasa!"
            );
            catatGagal(
                    "TRANSFER", nominal, keterangan, "pengirim deposito"
            );
            return false;
        }

        if (penerima instanceof Deposito) {
            System.out.println(
                    "Deposito tidak menerima transfer biasa!"
            );
            catatGagal(
                    "TRANSFER", nominal, keterangan, "penerima deposito"
            );
            return false;
        }

        if (!dbMode()) {
            try {
                pengirim.kirimSaldo(nominal);

                try {
                    penerima.terimaSaldo(nominal);
                } catch (RuntimeException e) {
                    pengirim.terimaSaldo(nominal);
                    throw e;
                }

                catatTransaksiMemori(
                        "TRANSFER KELUAR", nominal, keterangan
                );
                catatTransaksiMemori(
                        "TRANSFER MASUK", nominal, keterangan
                );

                System.out.println("Transfer berhasil!");
                return true;

            } catch (RuntimeException e) {
                System.out.println("Transfer gagal: " + e.getMessage());
                catatGagalMemori(
                        "TRANSFER", nominal, keterangan, e.getMessage()
                );
                return false;
            }
        }

        try (UnitOfWork uow = UnitOfWork.mulai()) {
            Connection conn = uow.getConnection();

            pengirim.kirimSaldo(nominal);
            penerima.terimaSaldo(nominal);

            rekeningRepo.update(conn, pengirim);
            rekeningRepo.update(conn, penerima);

            tulisTransaksi(conn, "TRANSFER KELUAR", nominal, keterangan);
            tulisTransaksi(conn, "TRANSFER MASUK", nominal, keterangan);

            uow.commit();
            System.out.println("Transfer berhasil!");
            return true;

        } catch (RuntimeException | SQLException e) {
            System.out.println("Transfer gagal: " + e.getMessage());
            pulihkan();
            catatGagal("TRANSFER", nominal, keterangan, e.getMessage());
            return false;
        }
    }

    /** Transfer yang dicatat atas nama petugas pelayanan. */
    public boolean transfer(
            Rekening pengirim,
            Rekening penerima,
            BigDecimal nominal,
            String catatan,
            String userId) {

        return denganUser(
                userId,
                () -> transfer(pengirim, penerima, nominal, catatan)
        );
    }

    /** Menambahkan catatan pengguna ke keterangan transaksi. */
    private String denganCatatan(String keterangan, String catatan) {
        if (catatan == null || catatan.isBlank()) {
            return keterangan;
        }
        String bersih = catatan.trim().replaceAll("\\s+", " ");
        return keterangan + " | Catatan: " + bersih;
    }

    // [OOP - Polymorphism (Overloading)] Overloading method cairkanDeposito() untuk tanggal sekarang dan tanggal simulasi.
    // Pencairan deposito menggunakan tanggal sebenarnya
    public boolean cairkanDeposito(
            Deposito deposito,
            Rekening penerima) {

        return cairkanDeposito(deposito, penerima, LocalDate.now());
    }

    // Pencairan deposito menggunakan tanggal simulasi
    public boolean cairkanDeposito(
            Deposito deposito,
            Rekening penerima,
            LocalDate tanggalPencairan) {

        String keterangan = "-";

        if (deposito != null && penerima != null) {
            keterangan = "Pencairan deposito rekening "
                    + deposito.getNomorRekening() + " ke rekening "
                    + penerima.getNomorRekening();
        }

        if (deposito == null || penerima == null ||
                tanggalPencairan == null) {
            System.out.println("Data pencairan tidak valid!");
            catatGagal(
                    "PENCAIRAN DEPOSITO", null, keterangan, "data tidak valid"
            );
            return false;
        }

        // Tujuan hanya boleh Tabungan atau Giro
        if (!(penerima instanceof Tabungan) &&
                !(penerima instanceof Giro)) {
            System.out.println("Rekening tujuan harus Tabungan atau Giro!");
            catatGagal(
                    "PENCAIRAN DEPOSITO", null, keterangan,
                    "jenis rekening tujuan"
            );
            return false;
        }

        // Rekening tujuan tidak boleh sama dengan deposito
        if (deposito == penerima ||
                deposito.getNomorRekening().equals(
                        penerima.getNomorRekening())) {
            System.out.println(
                    "Rekening tujuan tidak boleh sama dengan deposito!"
            );
            catatGagal(
                    "PENCAIRAN DEPOSITO", null, keterangan, "rekening sama"
            );
            return false;
        }

        // Rekening tujuan harus aktif
        if (penerima.getStatus() != StatusRekening.AKTIF) {
            System.out.println("Rekening tujuan tidak aktif!");
            catatGagal(
                    "PENCAIRAN DEPOSITO", null, keterangan, "tujuan tidak aktif"
            );
            return false;
        }

        // Deposito tidak boleh dicairkan dua kali
        if (deposito.isSudahDicairkan()) {
            System.out.println("Deposito sudah pernah dicairkan!");
            catatGagal(
                    "PENCAIRAN DEPOSITO", null, keterangan, "sudah dicairkan"
            );
            return false;
        }

        // Deposito beku/ditutup harus lewat menu Pemindahan Dana Beku
        if (deposito.getStatus() != StatusRekening.AKTIF) {
            System.out.println(
                    "Deposito berstatus " + deposito.getStatus()
                    + "! Gunakan menu Pemindahan Dana Beku."
            );
            catatGagal(
                    "PENCAIRAN DEPOSITO", null, keterangan,
                    "deposito " + deposito.getStatus()
            );
            return false;
        }

        // Periksa tanggal simulasi
        if (tanggalPencairan.isBefore(
                deposito.getTanggalJatuhTempo())) {
            System.out.println("Deposito belum jatuh tempo!");
            catatGagal(
                    "PENCAIRAN DEPOSITO", null, keterangan, "belum jatuh tempo"
            );
            return false;
        }

        BigDecimal pokok = deposito.getNominalDeposito();
        BigDecimal bunga = deposito.hitungBunga();
        BigDecimal hasilPencairan = deposito.hitungTotalPencairan();

        if (hasilPencairan.compareTo(BigDecimal.ZERO) <= 0) {
            System.out.println("Nominal pencairan tidak valid!");
            catatGagal(
                    "PENCAIRAN DEPOSITO", hasilPencairan, keterangan,
                    "nominal tidak valid"
            );
            return false;
        }

        if (!dbMode()) {
            try {
                penerima.terimaSaldo(hasilPencairan);
                hasilPencairan = deposito.cairkan(tanggalPencairan, false);

                if (hasilPencairan.compareTo(BigDecimal.ZERO) <= 0) {
                    penerima.kirimSaldo(
                            deposito.hitungTotalPencairan()
                    );
                    System.out.println("Pencairan deposito gagal!");
                    catatGagalMemori(
                            "PENCAIRAN DEPOSITO",
                            deposito.hitungTotalPencairan(),
                            keterangan, "pencairan deposito gagal"
                    );
                    return false;
                }

                catatTransaksiMemori(
                        "PENCAIRAN DEPOSITO",
                        hasilPencairan,
                        keterangan + " pada tanggal " + tanggalPencairan
                );
                tampilkanDetailPencairan(
                        pokok, bunga, hasilPencairan,
                        tanggalPencairan, penerima
                );
                return true;

            } catch (RuntimeException e) {
                System.out.println(
                        "Pencairan deposito gagal: " + e.getMessage()
                );
                catatGagalMemori(
                        "PENCAIRAN DEPOSITO", null, keterangan, e.getMessage()
                );
                return false;
            }
        }

        try (UnitOfWork uow = UnitOfWork.mulai()) {
            Connection conn = uow.getConnection();

            penerima.terimaSaldo(hasilPencairan);
            BigDecimal hasil = deposito.cairkan(tanggalPencairan, false);

            if (hasil.compareTo(BigDecimal.ZERO) <= 0) {
                throw new IllegalStateException("pencairan deposito gagal");
            }

            rekeningRepo.update(conn, penerima);
            rekeningRepo.update(conn, deposito);

            tulisTransaksi(
                    conn,
                    "PENCAIRAN DEPOSITO",
                    hasil,
                    keterangan + " pada tanggal " + tanggalPencairan
            );

            uow.commit();
            tampilkanDetailPencairan(
                    pokok, bunga, hasil, tanggalPencairan, penerima
            );
            return true;

        } catch (RuntimeException | SQLException e) {
            System.out.println("Pencairan deposito gagal: " + e.getMessage());
            pulihkan();
            catatGagal(
                    "PENCAIRAN DEPOSITO", null, keterangan, e.getMessage()
            );
            return false;
        }
    }

    /** Pencairan deposito yang dicatat atas nama petugas pelayanan. */
    public boolean cairkanDeposito(
            Deposito deposito,
            Rekening penerima,
            LocalDate tanggalPencairan,
            String userId) {

        return denganUser(
                userId,
                () -> cairkanDeposito(deposito, penerima, tanggalPencairan)
        );
    }

    private void tampilkanDetailPencairan(
            BigDecimal pokok, BigDecimal bunga, BigDecimal hasil,
            LocalDate tanggal, Rekening penerima) {

        System.out.println("\n================================");
        System.out.println("   PENCAIRAN DEPOSITO BERHASIL");
        System.out.println("================================");
        System.out.println("Pokok Deposito : Rp" + pokok);
        System.out.println("Bunga          : Rp" + bunga);
        System.out.println("Total Cair     : Rp" + hasil);
        System.out.println("Tanggal Cair   : " + tanggal);
        System.out.println("Rekening Tujuan: " + penerima.getNomorRekening());
        System.out.println("================================");
    }

    // [OOP - Polymorphism] Memanggil pindahkanDanaBekuKe() lewat tipe induk Rekening; Deposito otomatis menyertakan bunga.
    /**
     * Memindahkan seluruh dana rekening DIBEKUKAN ke rekening tujuan AKTIF.
     * Prosedur ini sengaja melewati pengecekan status AKTIF pada sumber,
     * tetapi wajib dicatat sebagai transaksi.
     */
    public boolean pindahkanDanaBeku(
            Rekening sumber, Rekening tujuan) {

        String keterangan = "-";

        if (sumber != null && tujuan != null) {
            keterangan = "Pemindahan dana beku dari rekening "
                    + sumber.getNomorRekening() + " ke rekening "
                    + tujuan.getNomorRekening();
        }

        if (sumber == null || tujuan == null) {
            System.out.println("Data pemindahan tidak valid!");
            catatGagal(
                    "PEMINDAHAN DANA BEKU", null, keterangan, "data tidak valid"
            );
            return false;
        }

        if (!sumber.isDibekukan()) {
            System.out.println("Rekening sumber tidak dalam kondisi DIBEKUKAN!");
            catatGagal(
                    "PEMINDAHAN DANA BEKU", null, keterangan, "sumber tidak beku"
            );
            return false;
        }

        if (tujuan.getStatus() != StatusRekening.AKTIF) {
            System.out.println("Rekening tujuan tidak aktif!");
            catatGagal(
                    "PEMINDAHAN DANA BEKU", null, keterangan, "tujuan tidak aktif"
            );
            return false;
        }

        if (!(tujuan instanceof Tabungan) && !(tujuan instanceof Giro)) {
            System.out.println("Rekening tujuan harus Tabungan atau Giro!");
            catatGagal(
                    "PEMINDAHAN DANA BEKU", null, keterangan, "jenis tujuan"
            );
            return false;
        }

        if (!dbMode()) {
            try {
                BigDecimal nominal = sumber.pindahkanDanaBekuKe(tujuan);
                catatTransaksiMemori(
                        "PEMINDAHAN DANA BEKU", nominal, keterangan
                );
                tampilkanDetailPemindahan(sumber, tujuan, nominal);
                return true;

            } catch (RuntimeException e) {
                System.out.println(
                        "Pemindahan dana beku gagal: " + e.getMessage()
                );
                catatGagalMemori(
                        "PEMINDAHAN DANA BEKU", null, keterangan, e.getMessage()
                );
                return false;
            }
        }

        try (UnitOfWork uow = UnitOfWork.mulai()) {
            Connection conn = uow.getConnection();

            BigDecimal nominal = sumber.pindahkanDanaBekuKe(tujuan);

            rekeningRepo.update(conn, sumber);
            rekeningRepo.update(conn, tujuan);
            tulisTransaksi(
                    conn, "PEMINDAHAN DANA BEKU", nominal, keterangan
            );

            uow.commit();
            tampilkanDetailPemindahan(sumber, tujuan, nominal);
            return true;

        } catch (RuntimeException | SQLException e) {
            System.out.println("Pemindahan dana beku gagal: " + e.getMessage());
            pulihkan();
            catatGagal(
                    "PEMINDAHAN DANA BEKU", null, keterangan, e.getMessage()
            );
            return false;
        }
    }

    /** Pemindahan dana beku yang dicatat atas nama petugas pelayanan. */
    public boolean pindahkanDanaBeku(
            Rekening sumber, Rekening tujuan, String userId) {

        return denganUser(
                userId,
                () -> pindahkanDanaBeku(sumber, tujuan)
        );
    }

    private void tampilkanDetailPemindahan(
            Rekening sumber, Rekening tujuan, BigDecimal nominal) {

        System.out.println("\n================================");
        System.out.println("  PEMINDAHAN DANA BEKU BERHASIL");
        System.out.println("================================");
        System.out.println("Rekening Sumber : " + sumber.getNomorRekening());
        System.out.println("Rekening Tujuan : " + tujuan.getNomorRekening());
        System.out.println("Nominal         : Rp" + nominal);
        System.out.println("Status Sumber   : " + sumber.getStatus());
        System.out.println("================================");
    }

    // Proses bunga dan biaya administrasi bulanan
    public boolean prosesBungaDanAdministrasi(Rekening rekening) {

        if (rekening == null ||
                rekening.getStatus() != StatusRekening.AKTIF) {
            System.out.println("Rekening tidak aktif!");
            return false;
        }

        if (!(rekening instanceof Tabungan) &&
                !(rekening instanceof Giro)) {
            System.out.println(
                    "Proses bunga hanya untuk Tabungan atau Giro!"
            );
            return false;
        }

        String namaRekening = rekening.getNomorRekening();

        if (!dbMode()) {
            try {
                BigDecimal bunga;
                BigDecimal biaya;

                if (rekening instanceof Tabungan) {
                    Tabungan tabungan = (Tabungan) rekening;
                    bunga = tabungan.aplikasikanBunga();
                    biaya = tabungan.getBiayaAdministrasi();

                    catatTransaksiMemori(
                            "BUNGA TABUNGAN", bunga,
                            "Bunga rekening " + namaRekening
                    );

                    if (tabungan.getSaldo().compareTo(biaya) >= 0) {
                        tabungan.potongAdministrasi();
                        catatTransaksiMemori(
                                "ADMINISTRASI", biaya,
                                "Biaya administrasi rekening " + namaRekening
                        );
                    }

                } else {
                    Giro giro = (Giro) rekening;
                    bunga = giro.aplikasikanBunga();
                    biaya = giro.getBiayaAdministrasi();

                    catatTransaksiMemori(
                            "BUNGA GIRO", bunga,
                            "Bunga rekening " + namaRekening
                    );

                    if (giro.getSaldo().compareTo(biaya) >= 0) {
                        giro.potongAdministrasi();
                        catatTransaksiMemori(
                                "ADMINISTRASI", biaya,
                                "Biaya administrasi rekening " + namaRekening
                        );
                    }
                }

                tampilkanDetailBunga(bunga, rekening.getSaldo());
                return true;

            } catch (RuntimeException e) {
                System.out.println("Proses bunga gagal: " + e.getMessage());
                return false;
            }
        }

        try (UnitOfWork uow = UnitOfWork.mulai()) {
            Connection conn = uow.getConnection();
            BigDecimal bunga;

            if (rekening instanceof Tabungan) {
                Tabungan tabungan = (Tabungan) rekening;
                bunga = tabungan.aplikasikanBunga();

                tulisTransaksi(
                        conn, "BUNGA TABUNGAN", bunga,
                        "Bunga rekening " + namaRekening
                );

                BigDecimal biaya = tabungan.getBiayaAdministrasi();
                if (tabungan.getSaldo().compareTo(biaya) >= 0) {
                    tabungan.potongAdministrasi();
                    tulisTransaksi(
                            conn, "ADMINISTRASI", biaya,
                            "Biaya administrasi rekening " + namaRekening
                    );
                }

            } else {
                Giro giro = (Giro) rekening;
                bunga = giro.aplikasikanBunga();

                tulisTransaksi(
                        conn, "BUNGA GIRO", bunga,
                        "Bunga rekening " + namaRekening
                );

                BigDecimal biaya = giro.getBiayaAdministrasi();
                if (giro.getSaldo().compareTo(biaya) >= 0) {
                    giro.potongAdministrasi();
                    tulisTransaksi(
                            conn, "ADMINISTRASI", biaya,
                            "Biaya administrasi rekening " + namaRekening
                    );
                }
            }

            rekeningRepo.update(conn, rekening);
            uow.commit();

            tampilkanDetailBunga(bunga, rekening.getSaldo());
            return true;

        } catch (RuntimeException | SQLException e) {
            System.out.println("Proses bunga gagal: " + e.getMessage());
            pulihkan();
            return false;
        }
    }

    /** Proses bunga/administrasi yang dicatat atas nama petugas pelayanan. */
    public boolean prosesBungaDanAdministrasi(
            Rekening rekening, String userId) {

        return denganUser(
                userId,
                () -> prosesBungaDanAdministrasi(rekening)
        );
    }

    private void tampilkanDetailBunga(BigDecimal bunga, BigDecimal saldo) {
        System.out.println("Bunga & administrasi berhasil diproses.");
        System.out.println("Bunga  : Rp" + bunga);
        System.out.println("Saldo  : Rp" + saldo);
    }

    // Menampilkan seluruh riwayat transaksi
    public void tampilkanSemuaTransaksi() {

        System.out.println("\n================================");
        System.out.println("        RIWAYAT TRANSAKSI");
        System.out.println("================================");

        if (daftarTransaksi.isEmpty()) {
            System.out.println("Belum ada transaksi.");
            return;
        }

        for (Transaksi transaksi : daftarTransaksi) {
            transaksi.tampilkanTransaksi();
            System.out.println("--------------------------------");
        }

        System.out.println("Total Transaksi: " + daftarTransaksi.size());
        System.out.println("================================");
    }

    // Mencari transaksi berdasarkan ID
    public Transaksi cariTransaksi(String id) {

        if (id == null) {
            return null;
        }

        for (Transaksi transaksi : daftarTransaksi) {
            if (transaksi.getIdTransaksi().equals(id.trim())) {
                return transaksi;
            }
        }

        return null;
    }

    /**
     * Transaksi BERHASIL terbaru dengan jenis tertentu. Dipakai controller
     * untuk menautkan bukti cetak setelah operasi transaksi selesai.
     */
    public Transaksi getTransaksiBerhasilTerakhir(String jenis) {

        for (int i = daftarTransaksi.size() - 1; i >= 0; i--) {
            Transaksi transaksi = daftarTransaksi.get(i);

            if ("BERHASIL".equals(transaksi.getStatus())
                    && (jenis == null
                        || jenis.equals(transaksi.getJenisTransaksi()))) {
                return transaksi;
            }
        }

        return null;
    }

    /** Riwayat transaksi untuk ditampilkan lapisan web (read-only). */
    public List<Transaksi> getDaftarTransaksi() {
        lengkapiNamaNasabah();
        return java.util.Collections.unmodifiableList(daftarTransaksi);
    }

    /**
     * Mengisi nama nasabah dari nomor rekening yang tercantum pada keterangan.
     * Data lama belum menyimpan relasi rekening, jadi nomor rekening menjadi
     * penghubung ke data nasabah saat ini.
     */
    private void lengkapiNamaNasabah() {
        if (pencariRekening == null) {
            return;
        }
        for (Transaksi transaksi : daftarTransaksi) {
            lengkapiNamaNasabah(transaksi);
        }
    }

    private void lengkapiNamaNasabah(Transaksi transaksi) {
        if (pencariRekening == null || transaksi == null) {
            return;
        }

        String keterangan = transaksi.getKeterangan();
        if (keterangan == null || keterangan.isBlank()) {
            transaksi.setNamaNasabah(null);
            transaksi.setRekeningTerkait(null);
            return;
        }

        Matcher matcher = NOMOR_REKENING.matcher(keterangan);
        Set<String> nomor = new LinkedHashSet<>();
        while (matcher.find()) {
            nomor.add(matcher.group());
        }

        if (nomor.isEmpty()) {
            transaksi.setNamaNasabah(null);
            transaksi.setRekeningTerkait(null);
            return;
        }

        List<String> nama = new ArrayList<>();
        for (String nomorRekening : nomor) {
            Rekening rekening = pencariRekening.apply(nomorRekening);
            if (rekening == null || rekening.getNasabah() == null) {
                continue;
            }
            String namaNasabah = rekening.getNasabah().getNama();
            if (namaNasabah != null && !namaNasabah.isBlank()
                    && !nama.contains(namaNasabah)) {
                nama.add(namaNasabah);
            }
        }

        transaksi.setRekeningTerkait(String.join(" -> ", nomor));
        transaksi.setNamaNasabah(nama.isEmpty()
                ? null
                : String.join(" -> ", nama));
    }

    // Menghitung jumlah transaksi
    public int getJumlahTransaksi() {
        return daftarTransaksi.size();
    }

    public int getJumlahTransaksiGagal() {

        int jumlah = 0;

        for (Transaksi transaksi : daftarTransaksi) {
            if ("GAGAL".equals(transaksi.getStatus())) {
                jumlah++;
            }
        }

        return jumlah;
    }

    // Total nominal transaksi (dapat menghitung transfer dua kali)
    public BigDecimal getTotalNominalTransaksi() {

        BigDecimal total = BigDecimal.ZERO;

        for (Transaksi transaksi : daftarTransaksi) {
            total = total.add(transaksi.getNominal());
        }

        return total;
    }

    // Total nominal berdasarkan jenis (hanya transaksi BERHASIL)
    public BigDecimal getTotalNominalBerdasarkanJenis(String jenis) {

        BigDecimal total = BigDecimal.ZERO;

        for (Transaksi transaksi : daftarTransaksi) {
            if ("BERHASIL".equals(transaksi.getStatus())
                    && transaksi.getJenisTransaksi().equalsIgnoreCase(jenis)) {
                total = total.add(transaksi.getNominal());
            }
        }

        return total;
    }

    // Menghitung transaksi berhasil berdasarkan jenis
    public int getJumlahTransaksiBerdasarkanJenis(String jenis) {

        int jumlah = 0;

        for (Transaksi transaksi : daftarTransaksi) {
            if ("BERHASIL".equals(transaksi.getStatus())
                    && transaksi.getJenisTransaksi().equalsIgnoreCase(jenis)) {
                jumlah++;
            }
        }

        return jumlah;
    }
}
