package com.banksystem.service;

import com.banksystem.util.FormatUang;

import java.math.BigDecimal;

public class LaporanService {

    private NasabahService nasabahService;
    private RekeningService rekeningService;
    private TransaksiService transaksiService;

    public LaporanService(
            NasabahService nasabahService,
            RekeningService rekeningService,
            TransaksiService transaksiService) {

        this.nasabahService = nasabahService;
        this.rekeningService = rekeningService;
        this.transaksiService = transaksiService;
    }

    // Menampilkan laporan keseluruhan bank
    public void tampilkanLaporanBank() {

        System.out.println("==================================");
        System.out.println("       LAPORAN KESELURUHAN BANK");
        System.out.println("==================================");

        System.out.println("Jumlah Nasabah       : "
                + nasabahService.getJumlahNasabah());
        System.out.println("  - Aktif            : "
                + nasabahService.getJumlahNasabahAktif());
        System.out.println("  - Dibekukan        : "
                + nasabahService.getJumlahNasabahBeku());
        System.out.println("  - Ditutup          : "
                + nasabahService.getJumlahNasabahDitutup());

        System.out.println("Jumlah Rekening      : "
                + rekeningService.getJumlahRekening());

        System.out.println("Total Saldo Nasabah  : "
                + FormatUang.rupiahStatic(rekeningService.getTotalSaldo()));

        System.out.println("Total Saldo Beku     : "
                + FormatUang.rupiahStatic(rekeningService.getTotalSaldoBeku()));

        System.out.println("Jumlah Transaksi     : "
                + transaksiService.getJumlahTransaksi());

        System.out.println("Jumlah Transaksi Gagal: "
                + transaksiService.getJumlahTransaksiGagal());

        System.out.println("----------------------------------");
        System.out.println("RINCIAN JENIS TRANSAKSI (BERHASIL)");

        tampilkanBaris("Setoran", "SETORAN");
        tampilkanBaris("Penarikan", "PENARIKAN");
        tampilkanBaris("Transfer Keluar", "TRANSFER KELUAR");
        tampilkanBaris("Transfer Masuk", "TRANSFER MASUK");
        tampilkanBaris("Pencairan Deposito", "PENCAIRAN DEPOSITO");
        tampilkanBaris("Pemindahan Dana Beku", "PEMINDAHAN DANA BEKU");
        tampilkanBaris("Bunga Tabungan", "BUNGA TABUNGAN");
        tampilkanBaris("Bunga Giro", "BUNGA GIRO");
        tampilkanBaris("Administrasi", "ADMINISTRASI");

        BigDecimal penerimaan =
                transaksiService.getTotalNominalBerdasarkanJenis("SETORAN")
                .add(transaksiService.getTotalNominalBerdasarkanJenis("TRANSFER MASUK"))
                .add(transaksiService.getTotalNominalBerdasarkanJenis("PENCAIRAN DEPOSITO"))
                .add(transaksiService.getTotalNominalBerdasarkanJenis("PEMINDAHAN DANA BEKU"))
                .add(transaksiService.getTotalNominalBerdasarkanJenis("BUNGA TABUNGAN"))
                .add(transaksiService.getTotalNominalBerdasarkanJenis("BUNGA GIRO"));

        BigDecimal pengeluaran =
                transaksiService.getTotalNominalBerdasarkanJenis("PENARIKAN")
                .add(transaksiService.getTotalNominalBerdasarkanJenis("TRANSFER KELUAR"))
                .add(transaksiService.getTotalNominalBerdasarkanJenis("ADMINISTRASI"));

        System.out.println("----------------------------------");
        System.out.println("Total Nominal Penerimaan: "
                + FormatUang.rupiahStatic(penerimaan));
        System.out.println("Total Nominal Pengeluaran: "
                + FormatUang.rupiahStatic(pengeluaran));
        System.out.println("==================================");
    }

    private void tampilkanBaris(String label, String jenis) {
        System.out.println(label + " : "
                + transaksiService.getJumlahTransaksiBerdasarkanJenis(jenis)
                + " (" + FormatUang.rupiahStatic(
                        transaksiService.getTotalNominalBerdasarkanJenis(jenis))
                + ")");
    }
}
