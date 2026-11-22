
package com.banksystem.service;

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

        System.out.println("Jumlah Rekening      : "
                + rekeningService.getJumlahRekening());

        System.out.println("Total Saldo Nasabah  : Rp"
                + rekeningService.getTotalSaldo());

        System.out.println("Jumlah Transaksi     : "
                + transaksiService.getJumlahTransaksi());

        System.out.println("Total Nominal Catatan: Rp"
                + transaksiService.getTotalNominalTransaksi());

        System.out.println("----------------------------------");
        System.out.println("RINCIAN JENIS TRANSAKSI");

        System.out.println("Setoran          : "
                + transaksiService.getJumlahTransaksiBerdasarkanJenis("SETORAN"));

        System.out.println("Penarikan        : "
                + transaksiService.getJumlahTransaksiBerdasarkanJenis("PENARIKAN"));

        System.out.println("Transfer Keluar  : "
                + transaksiService.getJumlahTransaksiBerdasarkanJenis("TRANSFER KELUAR"));

        System.out.println("Transfer Masuk   : "
                + transaksiService.getJumlahTransaksiBerdasarkanJenis("TRANSFER MASUK"));

        System.out.println("==================================");
    }
}
