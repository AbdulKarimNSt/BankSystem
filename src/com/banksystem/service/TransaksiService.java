
package com.banksystem.service;

import com.banksystem.model.Rekening;
import com.banksystem.model.Transaksi;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

public class TransaksiService {

    private List<Transaksi> daftarTransaksi;
    private int nomorTransaksi;

    public TransaksiService() {
        daftarTransaksi = new ArrayList<>();
        nomorTransaksi = 1;
    }

    // Mencatat transaksi
    private void catatTransaksi(
            String jenis, BigDecimal nominal, String keterangan) {

        String id = String.format("TRX%04d", nomorTransaksi++);

        Transaksi transaksi = new Transaksi(
                id, jenis, nominal, keterangan
        );

        daftarTransaksi.add(transaksi);
    }

    // Setoran tunai
    public boolean setor(Rekening rekening, BigDecimal nominal) {

        if (rekening == null || nominal == null ||
                nominal.compareTo(BigDecimal.ZERO) <= 0) {

            System.out.println("Data setoran tidak valid!");
            return false;
        }

        try {
            rekening.setor(nominal);

            catatTransaksi(
                    "SETORAN",
                    nominal,
                    "Setoran ke rekening " + rekening.getNomorRekening()
            );

            return true;

        } catch (RuntimeException e) {
            System.out.println("Setoran gagal: " + e.getMessage());
            return false;
        }
    }

    // Penarikan tunai
    public boolean tarik(Rekening rekening, BigDecimal nominal) {

        if (rekening == null || nominal == null ||
                nominal.compareTo(BigDecimal.ZERO) <= 0) {

            System.out.println("Data penarikan tidak valid!");
            return false;
        }

        try {
            boolean berhasil = rekening.tarik(nominal);

            if (!berhasil) {
                return false;
            }

            catatTransaksi(
                    "PENARIKAN",
                    nominal,
                    "Penarikan dari rekening " + rekening.getNomorRekening()
            );

            return true;

        } catch (RuntimeException e) {
            System.out.println("Penarikan gagal: " + e.getMessage());
            return false;
        }
    }

    // Transfer antar rekening
    public boolean transfer(
            Rekening pengirim,
            Rekening penerima,
            BigDecimal nominal) {

        if (pengirim == null || penerima == null || nominal == null) {
            System.out.println("Data transfer tidak valid!");
            return false;
        }

        if (pengirim == penerima ||
                pengirim.getNomorRekening().equals(
                        penerima.getNomorRekening())) {

            System.out.println("Rekening tujuan tidak boleh sama!");
            return false;
        }

        if (nominal.compareTo(BigDecimal.ZERO) <= 0) {
            System.out.println("Nominal transfer harus lebih dari 0!");
            return false;
        }

        try {
            // Mengurangi saldo pengirim
            pengirim.kirimSaldo(nominal);

            try {
                // Menambahkan saldo penerima
                penerima.terimaSaldo(nominal);

            } catch (RuntimeException e) {
                // Mengembalikan saldo jika transfer gagal
                pengirim.terimaSaldo(nominal);
                throw e;
            }

            // Mencatat transaksi keluar
            catatTransaksi(
                    "TRANSFER KELUAR",
                    nominal,
                    "Dari rekening " + pengirim.getNomorRekening()
                            + " ke rekening " + penerima.getNomorRekening()
            );

            // Mencatat transaksi masuk
            catatTransaksi(
                    "TRANSFER MASUK",
                    nominal,
                    "Dari rekening " + pengirim.getNomorRekening()
                            + " ke rekening " + penerima.getNomorRekening()
            );

            System.out.println("Transfer berhasil!");
            return true;

        } catch (RuntimeException e) {
            System.out.println("Transfer gagal: " + e.getMessage());
            return false;
        }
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
            if (transaksi.getIdTransaksi().equals(id)) {
                return transaksi;
            }
        }

        return null;
    }

    // Menghitung jumlah seluruh transaksi
    public int getJumlahTransaksi() {
        return daftarTransaksi.size();
    }

    // Menghitung total nominal seluruh transaksi
    public BigDecimal getTotalNominalTransaksi() {

        BigDecimal total = BigDecimal.ZERO;

        for (Transaksi transaksi : daftarTransaksi) {
            total = total.add(transaksi.getNominal());
        }

        return total;
    }

    // Menghitung transaksi berdasarkan jenis
    public int getJumlahTransaksiBerdasarkanJenis(String jenis) {

        int jumlah = 0;

        for (Transaksi transaksi : daftarTransaksi) {
            if (transaksi.getJenisTransaksi().equalsIgnoreCase(jenis)) {
                jumlah++;
            }
        }

        return jumlah;
    }
}
