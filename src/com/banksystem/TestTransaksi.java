
package com.banksystem;

import com.banksystem.model.Nasabah;
import com.banksystem.model.Tabungan;
import com.banksystem.service.TransaksiService;

import java.math.BigDecimal;

public class TestTransaksi {

    public static void main(String[] args) {

        Nasabah nasabah = new Nasabah(
            "N001",
            "1234567890123456",
            "Andi Saputra",
            "Banda Aceh",
            "081234567890",
            "andi@gmail.com"
        );

        Tabungan rekening = new Tabungan(
            "100001",
            new BigDecimal("2000000"),
            nasabah
        );

        TransaksiService transaksiService = new TransaksiService();

        System.out.println("=== PENGUJIAN TRANSAKSI ===");

        System.out.println("\nSaldo Awal: Rp " + rekening.getSaldo());

        System.out.println("\n--- SETORAN ---");
        transaksiService.setor(
            rekening, new BigDecimal("500000")
        );

        System.out.println("Saldo Setelah Setoran: Rp " + rekening.getSaldo());

        System.out.println("\n--- PENARIKAN ---");
        transaksiService.tarik(
            rekening, new BigDecimal("300000")
        );

        System.out.println("Saldo Setelah Penarikan: Rp " + rekening.getSaldo());

        System.out.println("\n=== RIWAYAT TRANSAKSI ===");
        transaksiService.tampilkanSemuaTransaksi();
    }
}
