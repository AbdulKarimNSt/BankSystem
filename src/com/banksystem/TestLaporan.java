
package com.banksystem;

import com.banksystem.model.Nasabah;
import com.banksystem.model.Rekening;
import com.banksystem.service.NasabahService;
import com.banksystem.service.RekeningService;
import com.banksystem.service.TransaksiService;
import com.banksystem.service.LaporanService;

import java.math.BigDecimal;

public class TestLaporan {

    public static void main(String[] args) {

        NasabahService nasabahService = new NasabahService();
        RekeningService rekeningService = new RekeningService();
        TransaksiService transaksiService = new TransaksiService();

        // Membuat data nasabah
        Nasabah nasabah = new Nasabah(
                "NSB001",
                "1234567890123456",
                "Andi Saputra",
                "Jl. Merdeka",
                "08123456789",
                "andi@gmail.com"
        );

        nasabahService.tambahNasabah(nasabah);

        // Membuat rekening tabungan
        rekeningService.bukaTabungan(
                nasabah,
                new BigDecimal("2000000")
        );

        // Mengambil rekening yang baru dibuat
        Rekening rekening = rekeningService.cariRekening("100001");

        // Melakukan transaksi
        transaksiService.setor(
                rekening,
                new BigDecimal("500000")
        );

        transaksiService.tarik(
                rekening,
                new BigDecimal("200000")
        );

        // Membuat laporan
        LaporanService laporanService = new LaporanService(
                nasabahService,
                rekeningService,
                transaksiService
        );

        laporanService.tampilkanLaporanBank();
    }
}
