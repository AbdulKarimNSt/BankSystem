
package com.banksystem;

import com.banksystem.model.Nasabah;
import com.banksystem.model.Deposito;

import java.math.BigDecimal;
import java.time.LocalDate;

public class TestPencairanDeposito {

    public static void main(String[] args) {

        Nasabah nasabah = new Nasabah(
            "001",
            "123456",
            "Karim",
            "Langsa",
            "08123456789",
            "karim@gmail.com"
        );

        Deposito deposito = new Deposito(
            "100003",
            new BigDecimal("1000000000"),
            nasabah,
            4
        );

        System.out.println("================================");
        System.out.println("    PENGUJIAN PENCAIRAN DEPOSITO");
        System.out.println("================================");

        deposito.tampilkanDeposito();

        // Simulasi tanggal setelah jatuh tempo
        LocalDate tanggalUji =
            deposito.getTanggalJatuhTempo().plusDays(1);

        System.out.println("\nTanggal Pengujian: " + tanggalUji);

        BigDecimal total = deposito.cairkan(tanggalUji);

        System.out.println("\n================================");
        System.out.println("       HASIL PENCAIRAN");
        System.out.println("================================");
        System.out.println("Total Pencairan : Rp " + total);
        System.out.println("Status Rekening : " + deposito.getStatus());
        System.out.println("Sudah Dicairkan : " + deposito.isSudahDicairkan());
        System.out.println("================================");
    }
}
