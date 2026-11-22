
package com.banksystem.model;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

public class Deposito extends Rekening {

    private BigDecimal nominalDeposito;
    private BigDecimal sukuBunga;
    private int tenor;
    private LocalDate tanggalJatuhTempo;
    private boolean sudahDicairkan;

    // Constructor
    public Deposito(String nomorRekening, BigDecimal nominalDeposito,
                    Nasabah nasabah, int tenor) {

        super(nomorRekening, nominalDeposito, nasabah);

        if (nominalDeposito.compareTo(new BigDecimal("1000000")) < 0) {
            throw new IllegalArgumentException(
                "Minimal deposito adalah Rp1.000.000!"
            );
        }

        if (tenor <= 0) {
            throw new IllegalArgumentException(
                "Tenor harus lebih dari 0 bulan!"
            );
        }

        this.nominalDeposito = nominalDeposito;
        this.sukuBunga = new BigDecimal("0.06");
        this.tenor = tenor;
        this.tanggalJatuhTempo = LocalDate.now().plusMonths(tenor);
        this.sudahDicairkan = false;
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

    // Menghitung bunga deposito
    @Override
    public BigDecimal hitungBunga() {

        return nominalDeposito
            .multiply(sukuBunga)
            .multiply(new BigDecimal(tenor))
            .divide(new BigDecimal("12"), 2, RoundingMode.HALF_UP);
    }

    // Penarikan biasa tidak diperbolehkan
    @Override
    public boolean tarik(BigDecimal nominal) {

        System.out.println(
            "Deposito tidak dapat ditarik melalui penarikan biasa!"
        );

        return false;
    }

    // Pencairan deposito
    public BigDecimal cairkan() {

        if (sudahDicairkan) {
            System.out.println("Deposito sudah pernah dicairkan!");
            return BigDecimal.ZERO;
        }

        if (LocalDate.now().isBefore(tanggalJatuhTempo)) {
            System.out.println("Deposito belum jatuh tempo!");
            return BigDecimal.ZERO;
        }

        BigDecimal totalBunga = hitungBunga();

        BigDecimal totalPencairan =
            nominalDeposito.add(totalBunga);

        sudahDicairkan = true;
        nonaktifkanRekening();

        System.out.println("Deposito berhasil dicairkan!");
        System.out.println("Nominal awal : Rp " + nominalDeposito);
        System.out.println("Bunga        : Rp " + totalBunga);
        System.out.println("Total cair   : Rp " + totalPencairan);

        return totalPencairan;
    }

    // Menampilkan informasi deposito
    public void tampilkanDeposito() {

        tampilkanRekening();

        System.out.println("Nominal Deposito : Rp " + nominalDeposito);
        System.out.println("Tenor            : " + tenor + " bulan");
        System.out.println("Bunga            : " + (sukuBunga.multiply(
            new BigDecimal("100"))) + "% per tahun");
        System.out.println("Jatuh Tempo      : " + tanggalJatuhTempo);
        System.out.println("Bunga Deposito   : Rp " + hitungBunga());
    }
}
