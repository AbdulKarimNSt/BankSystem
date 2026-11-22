
package com.banksystem;

import com.banksystem.model.Nasabah;
import com.banksystem.model.Tabungan;
import com.banksystem.service.TransaksiService;

import java.math.BigDecimal;

public class TestTransfer {

    public static void main(String[] args) {

        Nasabah nasabah1 = new Nasabah(
            "N001", "1234567890123456",
            "Andi Saputra", "Banda Aceh",
            "081234567890", "andi@gmail.com"
        );

        Nasabah nasabah2 = new Nasabah(
            "N002", "9876543210987654",
            "Budi Santoso", "Lhokseumawe",
            "081298765432", "budi@gmail.com"
        );

        Tabungan rekeningAndi = new Tabungan(
            "100001", new BigDecimal("2000000"), nasabah1
        );

        Tabungan rekeningBudi = new Tabungan(
            "100002", new BigDecimal("1000000"), nasabah2
        );

        TransaksiService transaksiService = new TransaksiService();

        System.out.println("=== PENGUJIAN TRANSFER ===");

        System.out.println("\nSaldo Awal Andi: Rp " +
            rekeningAndi.getSaldo());

        System.out.println("Saldo Awal Budi: Rp " +
            rekeningBudi.getSaldo());

        System.out.println("\n--- TRANSFER Rp500.000 ---");

        transaksiService.transfer(
            rekeningAndi,
            rekeningBudi,
            new BigDecimal("500000")
        );

        System.out.println("\n=== SALDO SETELAH TRANSFER ===");

        System.out.println("Saldo Andi: Rp " +
            rekeningAndi.getSaldo());

        System.out.println("Saldo Budi: Rp " +
            rekeningBudi.getSaldo());

        System.out.println("\n=== RIWAYAT TRANSAKSI ===");

        transaksiService.tampilkanSemuaTransaksi();
    }
}
