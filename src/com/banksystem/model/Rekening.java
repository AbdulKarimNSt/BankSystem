package com.banksystem.model;

import com.banksystem.Interface.Transaksiable;
import com.banksystem.Interface.Bungaable;

import java.math.BigDecimal;
import java.time.LocalDate;

// [OOP - Abstraction] Abstract class sebagai kerangka dasar rekening yang mengimplementasikan interface Transaksiable dan Bungaable.
public abstract class Rekening implements Transaksiable, Bungaable {

    // [OOP - Encapsulation] Atribut rekening dibuat private agar hanya bisa diakses/diubah melalui method terkontrol.
    private long idDatabase;
    private String nomorRekening;
    private BigDecimal saldo;
    private StatusRekening status;
    private LocalDate tanggalPembukaan;
    private Nasabah nasabah;

    public Rekening(String nomorRekening, BigDecimal saldoAwal,
                    Nasabah nasabah) {

        if (nomorRekening == null || nomorRekening.trim().isEmpty()) {
            throw new IllegalArgumentException("Nomor rekening tidak valid!");
        }

        if (saldoAwal == null || saldoAwal.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Saldo awal tidak valid!");
        }

        if (nasabah == null) {
            throw new IllegalArgumentException("Data nasabah tidak boleh kosong!");
        }

        this.nomorRekening = nomorRekening;
        this.saldo = saldoAwal;
        this.nasabah = nasabah;
        this.status = StatusRekening.AKTIF;
        this.tanggalPembukaan = LocalDate.now();
    }

    // [OOP - Encapsulation] Getter untuk membaca atribut private dengan aman.
    // Getter
    public String getNomorRekening() {
        return nomorRekening;
    }

    /** Jenis rekening untuk ditampilkan lapisan web. */
    public String getJenis() {
        if (this instanceof Tabungan) {
            return "TABUNGAN";
        }
        if (this instanceof Giro) {
            return "GIRO";
        }
        if (this instanceof Deposito) {
            return "DEPOSITO";
        }
        return "REKENING";
    }

    public BigDecimal getSaldo() {
        return saldo;
    }

    public StatusRekening getStatus() {
        return status;
    }

    public LocalDate getTanggalPembukaan() {
        return tanggalPembukaan;
    }

    public Nasabah getNasabah() {
        return nasabah;
    }

    public long getIdDatabase() {
        return idDatabase;
    }

    // Dipakai lapisan database setelah primary key dibuat MySQL
    public void setIdDatabase(long idDatabase) {
        this.idDatabase = idDatabase;
    }

    // [OOP - Encapsulation] Setter dengan validasi agar nilai saldo, nomor, dan status tetap valid.
    public void setNomorRekening(String nomorRekening) {
        if (nomorRekening == null || nomorRekening.trim().isEmpty()) {
            throw new IllegalArgumentException("Nomor rekening tidak valid!");
        }
        this.nomorRekening = nomorRekening;
    }

    public void setSaldo(BigDecimal saldo) {
        if (saldo == null || saldo.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Saldo tidak valid!");
        }
        this.saldo = saldo;
    }

    public void setStatus(StatusRekening status) {
        if (status == null) {
            throw new IllegalArgumentException("Status rekening tidak valid!");
        }
        this.status = status;
    }

    public void setTanggalPembukaan(LocalDate tanggalPembukaan) {
        if (tanggalPembukaan != null) {
            this.tanggalPembukaan = tanggalPembukaan;
        }
    }

    public boolean isAktif() {
        return status == StatusRekening.AKTIF;
    }

    public boolean isDibekukan() {
        return status == StatusRekening.DIBEKUKAN;
    }

    public boolean isDitutup() {
        return status == StatusRekening.DITUTUP;
    }

    // [OOP - Encapsulation] Penjagaan status internal sebelum transaksi dijalankan.
    // Penjagaan status untuk transaksi biasa
    protected void pastikanAktif() {
        if (status != StatusRekening.AKTIF) {
            throw new IllegalStateException(
                    "Rekening " + status + " tidak dapat bertransaksi!"
            );
        }
    }

    // [OOP - Polymorphism (Overriding)] Implementasi default Transaksiable.setor(); dapat di-override subclass (mis. Deposito).
    // Proses setoran
    @Override
    public void setor(BigDecimal nominal) {

        if (nominal == null || nominal.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException(
                    "Nominal setoran harus lebih dari 0!"
            );
        }

        pastikanAktif();

        saldo = saldo.add(nominal);

        System.out.println("Setoran berhasil!");
    }

    // Menambahkan saldo
    protected void tambahSaldo(BigDecimal nominal) {
        saldo = saldo.add(nominal);
    }

    // Mengurangi saldo
    protected void kurangiSaldo(BigDecimal nominal) {
        saldo = saldo.subtract(nominal);
    }

    protected void kosongkanSaldo() {
        saldo = BigDecimal.ZERO;
    }

    // Pemeriksaan izin transfer biasa
    protected boolean bolehTransfer() {
        return true;
    }

    // Proses transfer keluar
    public void kirimSaldo(BigDecimal nominal) {

        if (nominal == null ||
            nominal.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException(
                    "Nominal transfer tidak valid!"
            );
        }

        pastikanAktif();

        if (!bolehTransfer()) {
            throw new IllegalStateException(
                    "Jenis rekening ini tidak dapat melakukan transfer biasa!"
            );
        }

        if (saldo.compareTo(nominal) < 0) {
            throw new IllegalArgumentException("Saldo tidak mencukupi!");
        }

        kurangiSaldo(nominal);
    }

    // Proses transfer masuk
    public void terimaSaldo(BigDecimal nominal) {

        if (nominal == null ||
            nominal.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException(
                    "Nominal transfer tidak valid!"
            );
        }

        pastikanAktif();

        tambahSaldo(nominal);
    }

    // [OOP - Polymorphism (Overriding)] Hook method yang dapat di-override subclass (mis. Deposito menyertakan bunga).
    // Nominal yang dipindahkan saat rekening dibekukan.
    // Deposito meng-override ini agar bunga ikut ikut dipindahkan.
    protected BigDecimal danaYangDipindahkan() {
        return saldo;
    }

    // Persiapan sebelum dana dipindahkan.
    // Subclass boleh meng-override untuk menandai kondisi khusus.
    protected void persiapkanPemindahan() {
        kosongkanSaldo();
    }

    /**
     * Prosedur administratif: memindahkan seluruh dana rekening yang DIBEKUKAN
     * ke rekening tujuan yang AKTIF. Sengaja melewati pengecekan AKTIF pada
     * rekening sumber, tetapi hanya boleh dipanggil lewat service.
     */
    public BigDecimal pindahkanDanaBekuKe(Rekening tujuan) {

        if (status != StatusRekening.DIBEKUKAN) {
            throw new IllegalStateException(
                    "Hanya rekening DIBEKUKAN yang dapat dipindahkan!"
            );
        }

        if (tujuan == null) {
            throw new IllegalArgumentException("Rekening tujuan tidak valid!");
        }

        if (tujuan == this ||
            nomorRekening.equals(tujuan.getNomorRekening())) {
            throw new IllegalArgumentException(
                    "Rekening tujuan tidak boleh sama!"
            );
        }

        if (tujuan.status != StatusRekening.AKTIF) {
            throw new IllegalStateException("Rekening tujuan tidak aktif!");
        }

        BigDecimal nominal = danaYangDipindahkan();

        if (nominal.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalStateException(
                    "Tidak ada dana yang dapat dipindahkan!"
            );
        }

        persiapkanPemindahan();
        tujuan.tambahSaldo(nominal);
        tutup();

        return nominal;
    }

    // [OOP - Encapsulation] Perubahan status rekening dijaga aturan bisnis (tidak bisa ubah jika DITUTUP, tutup wajib saldo 0).
    // Mengaktifkan kembali rekening yang dibekukan
    public void aktifkanRekening() {
        if (status == StatusRekening.DITUTUP) {
            throw new IllegalStateException(
                    "Rekening yang sudah DITUTUP tidak dapat diaktifkan!"
            );
        }
        status = StatusRekening.AKTIF;
    }

    // Membekukan rekening
    public void bekukan() {
        if (status == StatusRekening.DITUTUP) {
            throw new IllegalStateException(
                    "Rekening yang sudah DITUTUP tidak dapat dibekukan!"
            );
        }
        status = StatusRekening.DIBEKUKAN;
    }

    // Menutup rekening. Saldo wajib nol.
    public void tutup() {
        if (status == StatusRekening.DITUTUP) {
            return;
        }

        if (saldo.compareTo(BigDecimal.ZERO) != 0) {
            throw new IllegalStateException(
                    "Saldo harus 0 sebelum rekening ditutup!"
            );
        }

        status = StatusRekening.DITUTUP;
    }

    // [OOP - Abstraction & Polymorphism] Method abstract yang wajib di-override oleh tiap subclass (Tabungan, Giro, Deposito).
    @Override
    public abstract boolean tarik(BigDecimal nominal);

    @Override
    public abstract BigDecimal hitungBunga();

    // Menampilkan informasi rekening
    public void tampilkanRekening() {

        System.out.println("Nomor Rekening : " + nomorRekening);
        System.out.println("Nama Nasabah   : " + nasabah.getNama());
        System.out.println("Saldo          : Rp " + saldo);
        System.out.println("Status         : " + status);
        System.out.println("Tanggal Buka   : " + tanggalPembukaan);
    }
}
