
package com.banksystem.service;

import com.banksystem.model.Nasabah;
import com.banksystem.model.Rekening;
import com.banksystem.model.Tabungan;
import com.banksystem.model.Giro;
import com.banksystem.model.Deposito;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

public class RekeningService {

    private List<Rekening> daftarRekening;
    private int nomorTerakhir;

    public RekeningService() {
        daftarRekening = new ArrayList<>();
        nomorTerakhir = 100001;
    }

    // Membuka rekening tabungan
    public Tabungan bukaTabungan(
            Nasabah nasabah,
            BigDecimal saldoAwal) {

        if (nasabah == null || saldoAwal == null ||
                saldoAwal.compareTo(BigDecimal.ZERO) < 0) {
            System.out.println("Data pembukaan rekening tidak valid!");
            return null;
        }

        String nomor = String.valueOf(nomorTerakhir);

        Tabungan rekening = new Tabungan(
                nomor,
                saldoAwal,
                nasabah
        );

        daftarRekening.add(rekening);
        nomorTerakhir++;

        System.out.println("Rekening tabungan berhasil dibuat!");
        System.out.println("Nomor rekening: " + nomor);

        return rekening;
    }

    // Membuka rekening giro
    public Giro bukaGiro(
            Nasabah nasabah,
            BigDecimal saldoAwal) {

        if (nasabah == null || saldoAwal == null ||
                saldoAwal.compareTo(BigDecimal.ZERO) < 0) {
            System.out.println("Data pembukaan rekening tidak valid!");
            return null;
        }

        String nomor = String.valueOf(nomorTerakhir);

        Giro rekening = new Giro(
                nomor,
                saldoAwal,
                nasabah
        );

        daftarRekening.add(rekening);
        nomorTerakhir++;

        System.out.println("Rekening giro berhasil dibuat!");
        System.out.println("Nomor rekening: " + nomor);

        return rekening;
    }

    // Membuka rekening deposito
    public Deposito bukaDeposito(
            Nasabah nasabah,
            BigDecimal saldoAwal,
            int tenorBulan) {

        if (nasabah == null || saldoAwal == null ||
                saldoAwal.compareTo(BigDecimal.ZERO) < 0) {
            System.out.println("Data pembukaan rekening tidak valid!");
            return null;
        }

        // Validasi tenor deposito
        if (tenorBulan <= 0) {
            System.out.println("Tenor deposito harus lebih dari 0 bulan!");
            return null;
        }

        String nomor = String.valueOf(nomorTerakhir);

        Deposito rekening = new Deposito(
                nomor,
                saldoAwal,
                nasabah,
                tenorBulan
        );

        daftarRekening.add(rekening);
        nomorTerakhir++;

        System.out.println("Rekening deposito berhasil dibuat!");
        System.out.println("Nomor rekening: " + nomor);

        return rekening;
    }

    // Mencari rekening berdasarkan nomor
    public Rekening cariRekening(String nomorRekening) {

        if (nomorRekening == null) {
            return null;
        }

        for (Rekening rekening : daftarRekening) {
            if (rekening.getNomorRekening().equals(nomorRekening)) {
                return rekening;
            }
        }

        return null;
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

        boolean ditemukan = false;

        for (Rekening rekening : daftarRekening) {

            if (rekening.getNasabah().getIdNasabah()
                    .equals(nasabah.getIdNasabah())) {

                rekening.tampilkanRekening();
                System.out.println("-------------------------");

                ditemukan = true;
            }
        }

        if (!ditemukan) {
            System.out.println("Nasabah belum memiliki rekening.");
        }
    }

    // Menghitung jumlah seluruh rekening
    public int getJumlahRekening() {
        return daftarRekening.size();
    }

    // Menghitung total saldo seluruh rekening
    public BigDecimal getTotalSaldo() {

        BigDecimal total = BigDecimal.ZERO;

        for (Rekening rekening : daftarRekening) {
            total = total.add(rekening.getSaldo());
        }

        return total;
    }
}
