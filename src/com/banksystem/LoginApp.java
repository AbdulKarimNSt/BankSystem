package com.banksystem;

import java.io.Console;
import java.util.Scanner;

import com.banksystem.model.User;
import com.banksystem.repository.NasabahRepository;
import com.banksystem.repository.RekeningRepository;
import com.banksystem.repository.TransaksiRepository;
import com.banksystem.repository.UserRepository;
import com.banksystem.repository.jdbc.JdbcNasabahRepository;
import com.banksystem.repository.jdbc.JdbcRekeningRepository;
import com.banksystem.repository.jdbc.JdbcTransaksiRepository;
import com.banksystem.repository.jdbc.JdbcUserRepository;
import com.banksystem.service.AuthService;
import com.banksystem.service.NasabahService;
import com.banksystem.service.RekeningService;
import com.banksystem.service.TransaksiService;
import com.banksystem.view.DashboardAdmin;
import com.banksystem.view.DashboardPetugas;

public class LoginApp {

    public static void main(String[] args) {

        // Satu Scanner dipakai bersama agar input tidak termakan
        Scanner input = new Scanner(System.in);

        // Inisialisasi repository database satu kali
        NasabahRepository nasabahRepo = new JdbcNasabahRepository();
        RekeningRepository rekeningRepo = new JdbcRekeningRepository();
        TransaksiRepository transaksiRepo = new JdbcTransaksiRepository();
        UserRepository userRepo = new JdbcUserRepository();

        // Inisialisasi service satu kali, semuanya tersambung ke database
        AuthService authService = new AuthService(userRepo);
        NasabahService nasabahService =
                new NasabahService(nasabahRepo, rekeningRepo);
        RekeningService rekeningService = new RekeningService(
                nasabahService::cariNasabahById, rekeningRepo
        );
        nasabahService.setRekeningService(rekeningService);
        TransaksiService transaksiService = new TransaksiService(
                rekeningRepo, transaksiRepo, rekeningService::muatUlang,
                rekeningService::cariRekening
        );

        boolean aplikasiBerjalan = true;

        while (aplikasiBerjalan) {

            System.out.println("\n================================");
            System.out.println("         BANK SYSTEM LOGIN");
            System.out.println("================================");
            System.out.println("1. Login");
            System.out.println("2. Keluar");
            System.out.println("================================");
            System.out.print("Pilih menu: ");

            String pilihan = input.nextLine();

            switch (pilihan) {

                case "1":

                    System.out.println("\n================================");
                    System.out.println("         LOGIN PENGGUNA");
                    System.out.println("================================");

                    System.out.print("Username : ");
                    String username = input.nextLine();

                    String password = bacaPassword(input);

                    // Proses login
                    User user = authService.login(username, password);

                    if (user != null) {

                        if (user.getRole().equals("ADMIN")) {

                            DashboardAdmin admin = new DashboardAdmin(
                                    nasabahService,
                                    rekeningService,
                                    transaksiService,
                                    authService,
                                    user,
                                    input
                            );

                            admin.tampilkanMenu();

                        } else if (user.getRole().equals("PETUGAS")) {

                            DashboardPetugas petugas = new DashboardPetugas(
                                    nasabahService,
                                    rekeningService,
                                    transaksiService,
                                    user,
                                    input
                            );

                            petugas.tampilkanMenu();

                        } else {

                            System.out.println("Role tidak dikenali!");

                        }

                    } else {

                        System.out.println(
                                "Username atau password salah!"
                        );

                    }

                    break;

                case "2":

                    aplikasiBerjalan = false;

                    System.out.println(
                            "\nTerima kasih telah menggunakan BANK SYSTEM!"
                    );

                    break;

                default:

                    System.out.println("Pilihan tidak valid!");

                    break;
            }
        }

        input.close();
    }

    /**
     * Masking password bila dijalankan di console asli.
     * Jika input dipipe (Console = null), fallback ke Scanner biasa.
     */
    private static String bacaPassword(Scanner input) {

        Console console = System.console();

        if (console != null) {
            char[] chars = console.readPassword("Password : ");
            return new String(chars);
        }

        System.out.print("Password : ");
        return input.nextLine();
    }
}
