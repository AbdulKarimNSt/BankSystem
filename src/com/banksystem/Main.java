
package com.banksystem;

import com.banksystem.model.Nasabah;
import com.banksystem.model.Tabungan;
import com.banksystem.model.Giro;
import com.banksystem.model.Deposito;
import com.banksystem.model.Transaksi;

import java.math.BigDecimal;

public class Main {

    public static void main(String[] args) {

        // =================================
        // 1. MEMBUAT DATA NASABAH
        // =================================

        Nasabah nasabah = new Nasabah(
            "N001",
            "1173001234567890",
            "Abdul Karim",
            "Langsa",
            "081234567890",
            "karim@gmail.com"
        );

        System.out.println("==================================");
        System.out.println("       BANK SYSTEM");
        System.out.println("==================================");

        System.out.println("\n=== DATA NASABAH ===");
        nasabah.tampilkanData();


        // =================================
        // 2. MEMBUAT REKENING TABUNGAN
        // =================================

        Tabungan tabungan = new Tabungan(
            "100001",
            new BigDecimal("500000"),
            nasabah
        );

        System.out.println("\n=== REKENING TABUNGAN ===");
        tabungan.tampilkanRekening();

        System.out.println("\n--- TRANSAKSI TABUNGAN ---");

        tabungan.setor(new BigDecimal("200000"));
        tabungan.tarik(new BigDecimal("100000"));

        System.out.println("Saldo Tabungan : Rp " + tabungan.getSaldo());
        System.out.println("Bunga Tabungan : Rp " + tabungan.hitungBunga());


        // =================================
        // 3. MEMBUAT REKENING GIRO
        // =================================

        Giro giro = new Giro(
            "200001",
            new BigDecimal("5000000"),
            nasabah
        );

        System.out.println("\n=== REKENING GIRO ===");
        giro.tampilkanRekening();

        System.out.println("\n--- TRANSAKSI GIRO ---");

        giro.setor(new BigDecimal("1000000"));
        giro.pembayaran(new BigDecimal("500000"));

        System.out.println("Saldo Giro : Rp " + giro.getSaldo());
        System.out.println("Bunga Giro : Rp " + giro.hitungBunga());


        // =================================
        // 4. MEMBUAT REKENING DEPOSITO
        // =================================

        Deposito deposito = new Deposito(
            "300001",
            new BigDecimal("10000000"),
            nasabah,
            3
        );

        System.out.println("\n=== REKENING DEPOSITO ===");
        deposito.tampilkanDeposito();


        // =================================
        // 5. MEMBUAT RIWAYAT TRANSAKSI
        // =================================

        Transaksi transaksi = new Transaksi(
            "TRX001",
            "SETOR TUNAI",
            new BigDecimal("200000"),
            "Setoran ke rekening tabungan"
        );

        System.out.println("\n=== RIWAYAT TRANSAKSI ===");
        transaksi.tampilkanTransaksi();


        // =================================
        // 6. SELESAI
        // =================================

        System.out.println("\n==================================");
        System.out.println("   PROGRAM BANK SYSTEM SELESAI");
        System.out.println("==================================");
    }
}
