
package com.banksystem;

import com.banksystem.model.Nasabah;
import com.banksystem.model.Rekening;
import com.banksystem.service.RekeningService;
import java.math.BigDecimal;

public class TestRekening {

    public static void main(String[] args) {

        RekeningService rekeningService = new RekeningService();

        Nasabah nasabah = new Nasabah(
            "N001",
            "1234567890123456",
            "Andi Saputra",
            "Banda Aceh",
            "081234567890",
            "andi@gmail.com"
        );

        System.out.println("=== MEMBUKA REKENING ===");

        rekeningService.bukaTabungan(
            nasabah, new BigDecimal("2000000")
        );

        rekeningService.bukaGiro(
            nasabah, new BigDecimal("5000000")
        );

        rekeningService.bukaDeposito(
            nasabah, new BigDecimal("10000000"), 3
        );

        System.out.println("\n=== DAFTAR REKENING NASABAH ===");

        rekeningService.tampilkanRekeningNasabah(nasabah);
    }
}
