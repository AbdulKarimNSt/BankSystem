
package com.banksystem.view;

import com.banksystem.model.Nasabah;
import com.banksystem.model.Rekening;
import com.banksystem.service.NasabahService;
import com.banksystem.service.RekeningService;
import com.banksystem.service.TransaksiService;

import java.math.BigDecimal;
import java.util.Scanner;

public class DashboardAdmin {

    private Scanner input;
    private NasabahService nasabahService;
    private RekeningService rekeningService;
    private TransaksiService transaksiService;

    public DashboardAdmin(
            NasabahService nasabahService,
            RekeningService rekeningService,
            TransaksiService transaksiService) {

        this.input = new Scanner(System.in);
        this.nasabahService = nasabahService;
        this.rekeningService = rekeningService;
        this.transaksiService = transaksiService;
    }

    // MENU UTAMA ADMIN
    public void tampilkanMenu() {

        int pilihan = 0;

        do {
            System.out.println("\n================================");
            System.out.println("         DASHBOARD ADMIN");
            System.out.println("================================");
            System.out.println("1. Kelola Data Nasabah");
            System.out.println("2. Kelola Rekening");
            System.out.println("3. Lihat Semua Transaksi");
            System.out.println("4. Lihat Laporan Bank");
            System.out.println("5. Kelola Pengguna");
            System.out.println("6. Logout");
            System.out.println("================================");
            System.out.print("Pilih menu: ");

            try {
                pilihan = Integer.parseInt(input.nextLine());

                switch (pilihan) {

                    case 1:
                        menuNasabah();
                        break;

                    case 2:
                        menuRekening();
                        break;

                    case 3:
                        transaksiService.tampilkanSemuaTransaksi();
                        break;

                    case 4:
                        tampilkanLaporan();
                        break;

                    case 5:
                        kelolaPengguna();
                        break;

                    case 6:
                        System.out.println("Admin berhasil logout.");
                        break;

                    default:
                        System.out.println("Pilihan tidak tersedia!");
                }

            } catch (NumberFormatException e) {
                System.out.println("Masukkan pilihan berupa angka!");
            }

        } while (pilihan != 6);
    }

    // =========================================
    // MENU KELOLA DATA NASABAH
    // =========================================
    private void menuNasabah() {

        int pilihan = 0;

        do {
            System.out.println("\n================================");
            System.out.println("       KELOLA DATA NASABAH");
            System.out.println("================================");
            System.out.println("1. Tambah Nasabah");
            System.out.println("2. Cari Nasabah");
            System.out.println("3. Tampilkan Semua Nasabah");
            System.out.println("4. Ubah Data Nasabah");
            System.out.println("5. Hapus Data Nasabah");
            System.out.println("6. Kembali");
            System.out.println("================================");
            System.out.print("Pilih menu: ");

            try {
                pilihan = Integer.parseInt(input.nextLine());

                switch (pilihan) {

                    case 1:
                        tambahNasabah();
                        break;

                    case 2:
                        cariNasabah();
                        break;

                    case 3:
                        nasabahService.tampilkanSemuaNasabah();
                        break;

                    case 4:
                        ubahNasabah();
                        break;

                    case 5:
                        hapusNasabah();
                        break;

                    case 6:
                        System.out.println("Kembali ke Dashboard Admin.");
                        break;

                    default:
                        System.out.println("Pilihan tidak tersedia!");
                }

            } catch (NumberFormatException e) {
                System.out.println("Masukkan pilihan berupa angka!");
            }

        } while (pilihan != 6);
    }

    // TAMBAH NASABAH
    private void tambahNasabah() {

        System.out.println("\n=== TAMBAH DATA NASABAH ===");

        System.out.print("ID Nasabah : ");
        String id = input.nextLine();

        System.out.print("NIK        : ");
        String nik = input.nextLine();

        System.out.print("Nama       : ");
        String nama = input.nextLine();

        System.out.print("Alamat     : ");
        String alamat = input.nextLine();

        System.out.print("No Telepon : ");
        String telepon = input.nextLine();

        System.out.print("Email      : ");
        String email = input.nextLine();

        Nasabah nasabah = new Nasabah(
                id, nik, nama, alamat, telepon, email
        );

        nasabahService.tambahNasabah(nasabah);
    }

    // CARI NASABAH
    private void cariNasabah() {

        System.out.println("\n=== CARI DATA NASABAH ===");

        System.out.print("Masukkan NIK: ");
        String nik = input.nextLine();

        Nasabah nasabah = nasabahService.cariNasabah(nik);

        if (nasabah != null) {
            System.out.println("\nData nasabah ditemukan:");
            nasabah.tampilkanData();
        } else {
            System.out.println("Nasabah tidak ditemukan!");
        }
    }

    // UBAH NASABAH
    private void ubahNasabah() {

        System.out.println("\n=== UBAH DATA NASABAH ===");

        System.out.print("Masukkan NIK: ");
        String nik = input.nextLine();

        Nasabah nasabah = nasabahService.cariNasabah(nik);

        if (nasabah == null) {
            System.out.println("Nasabah tidak ditemukan!");
            return;
        }

        System.out.println("\nData nasabah saat ini:");
        nasabah.tampilkanData();

        System.out.println("\nMasukkan data baru:");

        System.out.print("Nama Baru       : ");
        String nama = input.nextLine();

        System.out.print("Alamat Baru     : ");
        String alamat = input.nextLine();

        System.out.print("No Telepon Baru : ");
        String telepon = input.nextLine();

        System.out.print("Email Baru      : ");
        String email = input.nextLine();

        boolean berhasil = nasabahService.ubahNasabah(
                nik, nama, alamat, telepon, email
        );

        if (berhasil) {
            System.out.println("Data nasabah berhasil diubah!");
        } else {
            System.out.println("Gagal mengubah data nasabah!");
        }
    }

    // HAPUS NASABAH
    private void hapusNasabah() {

        System.out.println("\n=== HAPUS DATA NASABAH ===");

        System.out.print("Masukkan NIK: ");
        String nik = input.nextLine();

        Nasabah nasabah = nasabahService.cariNasabah(nik);

        if (nasabah == null) {
            System.out.println("Nasabah tidak ditemukan!");
            return;
        }

        System.out.println("\nData nasabah yang akan dihapus:");
        nasabah.tampilkanData();

        System.out.println(
                "PERINGATAN: Pastikan nasabah tidak memiliki rekening aktif."
        );

        System.out.print("Yakin ingin menghapus? (Y/T): ");
        String konfirmasi = input.nextLine();

        if (konfirmasi.equalsIgnoreCase("Y")) {

            boolean berhasil = nasabahService.hapusNasabah(nik);

            if (berhasil) {
                System.out.println("Nasabah berhasil dihapus!");
            } else {
                System.out.println("Gagal menghapus nasabah!");
            }

        } else {
            System.out.println("Penghapusan dibatalkan.");
        }
    }

    // =========================================
    // MENU KELOLA REKENING
    // =========================================
    private void menuRekening() {

        int pilihan = 0;

        do {
            System.out.println("\n================================");
            System.out.println("          KELOLA REKENING");
            System.out.println("================================");
            System.out.println("1. Tampilkan Semua Rekening");
            System.out.println("2. Cari Rekening");
            System.out.println("3. Tampilkan Rekening Nasabah");
            System.out.println("4. Lihat Total Saldo Bank");
            System.out.println("5. Kembali");
            System.out.println("================================");
            System.out.print("Pilih menu: ");

            try {
                pilihan = Integer.parseInt(input.nextLine());

                switch (pilihan) {

                    case 1:
                        rekeningService.tampilkanSemuaRekening();
                        break;

                    case 2:
                        cariRekening();
                        break;

                    case 3:
                        tampilkanRekeningNasabah();
                        break;

                    case 4:
                        System.out.println("\n=== TOTAL SALDO BANK ===");
                        System.out.println(
                                "Total Saldo: Rp"
                                + rekeningService.getTotalSaldo()
                        );
                        break;

                    case 5:
                        System.out.println("Kembali ke Dashboard Admin.");
                        break;

                    default:
                        System.out.println("Pilihan tidak tersedia!");
                }

            } catch (NumberFormatException e) {
                System.out.println("Masukkan pilihan berupa angka!");
            }

        } while (pilihan != 5);
    }

    // CARI REKENING
    private void cariRekening() {

        System.out.println("\n=== CARI REKENING ===");

        System.out.print("Nomor Rekening: ");
        String nomor = input.nextLine();

        Rekening rekening = rekeningService.cariRekening(nomor);

        if (rekening != null) {
            System.out.println("\nRekening ditemukan:");
            rekening.tampilkanRekening();
        } else {
            System.out.println("Rekening tidak ditemukan!");
        }
    }

    // REKENING BERDASARKAN NASABAH
    private void tampilkanRekeningNasabah() {

        System.out.println("\n=== REKENING MILIK NASABAH ===");

        System.out.print("Masukkan NIK Nasabah: ");
        String nik = input.nextLine();

        Nasabah nasabah = nasabahService.cariNasabah(nik);

        if (nasabah == null) {
            System.out.println("Nasabah tidak ditemukan!");
            return;
        }

        System.out.println("\nData Nasabah:");
        nasabah.tampilkanData();

        System.out.println("\nDaftar rekening nasabah:");
        rekeningService.tampilkanRekeningNasabah(nasabah);
    }

    // =========================================
    // LAPORAN BANK
    // =========================================
    private void tampilkanLaporan() {

        System.out.println("\n================================");
        System.out.println("          LAPORAN BANK");
        System.out.println("================================");

        System.out.println("\n--- DATA NASABAH ---");
        System.out.println("Jumlah Nasabah : "
                + nasabahService.getJumlahNasabah());

        System.out.println("\n--- DATA REKENING ---");
        System.out.println("Jumlah Rekening : "
                + rekeningService.getJumlahRekening());

        System.out.println("Total Saldo Bank : Rp"
                + rekeningService.getTotalSaldo());

        System.out.println("\n--- DATA TRANSAKSI ---");
        System.out.println("Jumlah Transaksi : "
                + transaksiService.getJumlahTransaksi());

        System.out.println("Total Nominal Transaksi : Rp"
                + transaksiService.getTotalNominalTransaksi());

        System.out.println("\n--- RINCIAN TRANSAKSI ---");

        System.out.println("Setoran : "
                + transaksiService.getJumlahTransaksiBerdasarkanJenis(
                        "SETORAN"));

        System.out.println("Penarikan : "
                + transaksiService.getJumlahTransaksiBerdasarkanJenis(
                        "PENARIKAN"));

        System.out.println("Transfer Keluar : "
                + transaksiService.getJumlahTransaksiBerdasarkanJenis(
                        "TRANSFER KELUAR"));

        System.out.println("Transfer Masuk : "
                + transaksiService.getJumlahTransaksiBerdasarkanJenis(
                        "TRANSFER MASUK"));

        System.out.println("================================");
    }

    // =========================================
    // KELOLA PENGGUNA
    // =========================================
    private void kelolaPengguna() {

        System.out.println("\n================================");
        System.out.println("          KELOLA PENGGUNA");
        System.out.println("================================");

        System.out.println("Akun prototype yang tersedia:");
        System.out.println("--------------------------------");
        System.out.println("1. Username : admin");
        System.out.println("   Role     : ADMIN");
        System.out.println("--------------------------------");
        System.out.println("2. Username : petugas");
        System.out.println("   Role     : PETUGAS");
        System.out.println("--------------------------------");

        System.out.println("Jumlah akun prototype: 2");
        System.out.println("\nCatatan:");
        System.out.println("Akun saat ini masih dikelola langsung");
        System.out.println("melalui AuthService.java.");
        System.out.println("Fitur tambah dan hapus pengguna");
        System.out.println("akan dibuat setelah sistem UserService tersedia.");

        System.out.println("================================");
    }
}
