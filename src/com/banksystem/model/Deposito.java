package com.banksystem.model;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;

// [OOP - Inheritance] Subclass Deposito mewarisi atribut dan perilaku dasar dari superclass Rekening.
public class Deposito extends Rekening {

    // [OOP - Encapsulation] Atribut khusus Deposito dibuat private dan divalidasi (minimal nominal & tenor).
    public static final BigDecimal MINIMAL_DEPOSITO =
            new BigDecimal("1000000");
    public static final BigDecimal SUKU_BUNGA_DEFAULT =
            new BigDecimal("0.06");

    private BigDecimal nominalDeposito;
    private BigDecimal sukuBunga;
    private int tenor;
    private LocalDate tanggalJatuhTempo;
    private boolean sudahDicairkan;

    // Constructor
    public Deposito(String nomorRekening, BigDecimal nominalDeposito,
            Nasabah nasabah, int tenor) {

        super(nomorRekening, validasiNominal(nominalDeposito), nasabah);

        this.nominalDeposito = nominalDeposito;
        this.sukuBunga = SUKU_BUNGA_DEFAULT;
        this.tenor = validasiTenor(tenor);
        this.tanggalJatuhTempo = LocalDate.now().plusMonths(this.tenor);
        this.sudahDicairkan = false;
    }

    private static BigDecimal validasiNominal(BigDecimal nominal) {
        if (nominal == null || nominal.compareTo(MINIMAL_DEPOSITO) < 0) {
            throw new IllegalArgumentException(
                    "Minimal deposito adalah Rp1.000.000!");
        }
        return nominal;
    }

    private static int validasiTenor(int tenor) {
        if (tenor <= 0) {
            throw new IllegalArgumentException(
                    "Tenor harus lebih dari 0 bulan!");
        }
        return tenor;
    }

    // Getter
    public BigDecimal getNominalDeposito() {
        return nominalDeposito;
    }

    public BigDecimal getSukuBunga() {
        return sukuBunga;
    }

    public int getTenor() {
        return tenor;
    }

    public LocalDate getTanggalJatuhTempo() {
        return tanggalJatuhTempo;
    }

    public boolean isSudahDicairkan() {
        return sudahDicairkan;
    }

    // Dipakai saat memuat data dari database
    public void setSudahDicairkan(boolean sudahDicairkan) {
        this.sudahDicairkan = sudahDicairkan;
    }

    public void setTanggalJatuhTempo(LocalDate tanggalJatuhTempo) {
        if (tanggalJatuhTempo != null) {
            this.tanggalJatuhTempo = tanggalJatuhTempo;
        }
    }

    // [OOP - Polymorphism (Overriding)] Meng-override Rekening.setor() agar Deposito menolak setoran biasa.
    // Deposito tidak menerima setoran biasa agar dana tidak "hilang" saat cair
    @Override
    public void setor(BigDecimal nominal) {
        throw new IllegalStateException(
                "Deposito tidak menerima setoran biasa!");
    }

    // [OOP - Polymorphism (Overriding)] Meng-override Rekening.terimaSaldo() agar Deposito menolak transfer masuk biasa.
    // Deposito tidak menerima transfer biasa
    @Override
    public void terimaSaldo(BigDecimal nominal) {
        throw new IllegalStateException(
                "Deposito tidak menerima transfer biasa!");
    }

    // [OOP - Polymorphism (Overriding)] Meng-override Rekening.bolehTransfer() agar Deposito tidak bisa transfer keluar.
    // Deposito tidak dapat melakukan transfer biasa
    @Override
    protected boolean bolehTransfer() {
        return false;
    }

    // [OOP - Polymorphism (Overriding)] Meng-override Rekening.hitungBunga() berdasarkan nominalDeposito, sukuBunga, dan tenor.
    // Menghitung bunga deposito
    @Override
    public BigDecimal hitungBunga() {

        return nominalDeposito
                .multiply(sukuBunga)
                .multiply(new BigDecimal(tenor))
                .divide(new BigDecimal("12"), 2, RoundingMode.HALF_UP);
    }

    // Total yang dibayarkan saat pencairan/pemindahan dana beku
    public BigDecimal hitungTotalPencairan() {
        return nominalDeposito.add(hitungBunga());
    }

    // [OOP - Polymorphism (Overriding)] Meng-override Rekening.tarik() karena Deposito tidak mendukung penarikan biasa.
    // Penarikan biasa tidak diperbolehkan
    @Override
    public boolean tarik(BigDecimal nominal) {

        System.out.println(
                "Deposito tidak dapat ditarik melalui penarikan biasa!");

        return false;
    }

    // [OOP - Polymorphism (Overriding)] Meng-override hook Rekening agar pemindahan dana beku menyertakan bunga.
    // Saat dana beku dipindahkan, bunga ikut serta dan deposito ditutup
    @Override
    protected BigDecimal danaYangDipindahkan() {
        return hitungTotalPencairan();
    }

    @Override
    protected void persiapkanPemindahan() {
        sudahDicairkan = true;
        kosongkanSaldo();
    }

    // [OOP - Polymorphism (Overloading)] Overloading method cairkan() dengan variasi parameter tanggal dan opsi detail.
    // Pencairan deposito menggunakan tanggal sebenarnya
    public BigDecimal cairkan() {
        return cairkan(LocalDate.now(), true);
    }

    // Pencairan deposito dengan tanggal pengujian
    public BigDecimal cairkan(LocalDate tanggalPencairan) {
        return cairkan(tanggalPencairan, true);
    }

    /**
     * @param tampilkanDetail false dipakai service agar tidak mencetak dua kali
     */
    public BigDecimal cairkan(LocalDate tanggalPencairan,
            boolean tampilkanDetail) {

        if (tanggalPencairan == null) {
            throw new IllegalArgumentException(
                    "Tanggal pencairan tidak boleh kosong!");
        }

        if (getStatus() != StatusRekening.AKTIF) {
            throw new IllegalStateException(
                    "Deposito " + getStatus()
                            + " tidak dapat dicairkan lewat pencairan biasa!");
        }

        if (sudahDicairkan) {
            System.out.println("Deposito sudah pernah dicairkan!");
            return BigDecimal.ZERO;
        }

        if (tanggalPencairan.isBefore(tanggalJatuhTempo)) {
            System.out.println("Deposito belum jatuh tempo!");
            return BigDecimal.ZERO;
        }

        BigDecimal totalPencairan = hitungTotalPencairan();

        sudahDicairkan = true;
        kosongkanSaldo();
        tutup();

        if (tampilkanDetail) {
            System.out.println("Deposito berhasil dicairkan!");
            System.out.println("Nominal awal : Rp " + nominalDeposito);
            System.out.println("Bunga        : Rp " + hitungBunga());
            System.out.println("Total cair   : Rp " + totalPencairan);
        }

        return totalPencairan;
    }

    // Menampilkan informasi deposito
    public void tampilkanDeposito() {

        tampilkanRekening();

        System.out.println("Nominal Deposito : Rp " + nominalDeposito);
        System.out.println("Tenor            : " + tenor + " bulan");
        System.out.println("Bunga            : " +
                sukuBunga.multiply(new BigDecimal("100")) +
                "% per tahun");
        System.out.println("Jatuh Tempo      : " + tanggalJatuhTempo);
        System.out.println("Bunga Deposito   : Rp " + hitungBunga());
    }
}
