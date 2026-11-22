
package com.banksystem;

import java.util.Scanner;

import com.banksystem.model.User;
import com.banksystem.service.AuthService;
import com.banksystem.service.NasabahService;
import com.banksystem.service.RekeningService;
import com.banksystem.service.TransaksiService;
import com.banksystem.view.DashboardAdmin;
import com.banksystem.view.DashboardPetugas;

public class LoginApp {

    public static void main(String[] args) {

        Scanner input = new Scanner(System.in);

        // Inisialisasi service satu kali
        AuthService authService = new AuthService();
        NasabahService nasabahService = new NasabahService();
        RekeningService rekeningService = new RekeningService();
        TransaksiService transaksiService = new TransaksiService();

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

                    System.out.print("Password : ");
                    String password = input.nextLine();

                    // Proses login
                    User user = authService.login(username, password);

                    if (user != null) {

                        if (user.getRole().equals("ADMIN")) {

                            DashboardAdmin admin = new DashboardAdmin(
                                    nasabahService,
                                    rekeningService,
                                    transaksiService
                            );

                            admin.tampilkanMenu();

                        } else if (user.getRole().equals("PETUGAS")) {

                            DashboardPetugas petugas = new DashboardPetugas(
                                    nasabahService,
                                    rekeningService,
                                    transaksiService
                            );

                            petugas.tampilkanMenu();

                        } else {

                            System.out.println("Role tidak dikenali!");

                        }

                    } else {

                        System.out.println("Username atau password salah!");

                    }

                    break;

                case "2":

                    aplikasiBerjalan = false;
                    System.out.println("\nTerima kasih telah menggunakan BANK SYSTEM!");
                    break;

                default:

                    System.out.println("Pilihan tidak valid!");
                    break;
            }
        }

        input.close();
    }
}
