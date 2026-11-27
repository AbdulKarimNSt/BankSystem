package com.banksystem;

import com.banksystem.model.Nasabah;
import com.banksystem.model.Deposito;

import java.math.BigDecimal;

public class TestDeposito {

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
        System.out.println("    PENGUJIAN BUNGA DEPOSITO");
        System.out.println("================================");

        deposito.tampilkanDeposito();

        System.out.println("--------------------------------");

        BigDecimal bunga = deposito.hitungBunga();

        BigDecimal totalPencairan =
                deposito.getNominalDeposito().add(bunga);

        System.out.println("Nominal Awal   : Rp " +
                deposito.getNominalDeposito());

        System.out.println("Bunga          : Rp " +
                bunga);

        System.out.println("Total Pencairan: Rp " +
                totalPencairan);

        System.out.println("================================");
    }
}