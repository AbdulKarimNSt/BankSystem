
package com.banksystem.view;

import com.banksystem.model.Nasabah;
import com.banksystem.model.Rekening;
import com.banksystem.model.User;

import com.banksystem.service.NasabahService;
import com.banksystem.service.RekeningService;
import com.banksystem.service.TransaksiService;
import com.banksystem.service.LaporanService;
import com.banksystem.service.AuthService;

import java.util.Scanner;

public class DashboardAdmin {

    private Scanner input;
    private NasabahService nasabahService;
    private RekeningService rekeningService;
    private TransaksiService transaksiService;
    private LaporanService laporanService;
    private AuthService authService;

    // Constructor
    public DashboardAdmin(
            NasabahService nasabahService,
            RekeningService rekeningService,
            TransaksiService transaksiService,
            AuthService authService,
            User user,
            Scanner input) {

        // Validasi hak akses Admin
        if (user == null
                || !"ADMIN".equals(user.getRole())
                || !"AKTIF".equals(user.getStatus())) {

            throw new SecurityException(
                    "Akses ditolak! Hanya Admin aktif yang dapat membuka Dashboard Admin."
            );
        }

        if (input == null) {
            throw new IllegalArgumentException("Scanner tidak boleh kosong!");
        }

        this.input = input;
        this.nasabahService = nasabahService;
        this.rekeningService = rekeningService;
        this.transaksiService = transaksiService;
        this.authService = authService;

        this.laporanService = new LaporanService(
                nasabahService,
                rekeningService,
                transaksiService
        );
    }

    // =========================================
    // MENU UTAMA ADMIN
    // =========================================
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
            System.out.println("5. Bekukan Nasabah");
            System.out.println("6. Aktifkan Kembali Nasabah");
            System.out.println("7. Tutup/Arsipkan Nasabah");
            System.out.println("8. Hapus Permanen Nasabah");
            System.out.println("9. Kembali");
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
                        bekukanNasabah();
                        break;

                    case 6:
                        aktifkanNasabah();
                        break;

                    case 7:
                        tutupNasabah();
                        break;

                    case 8:
                        hapusPermanenNasabah();
                        break;

                    case 9:
                        System.out.println("Kembali ke Dashboard Admin.");
                        break;

                    default:
                        System.out.println("Pilihan tidak tersedia!");
                }

            } catch (NumberFormatException e) {
                System.out.println("Masukkan pilihan berupa angka!");
            }

        } while (pilihan != 9);
    }

    // =========================================
    // TAMBAH NASABAH
    // =========================================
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

        try {
            Nasabah nasabah = new Nasabah(
                    id, nik, nama, alamat, telepon, email
            );

            nasabahService.tambahNasabah(nasabah);

        } catch (IllegalArgumentException e) {
            System.out.println("Gagal menambah nasabah: " + e.getMessage());
        }
    }

    // =========================================
    // CARI NASABAH
    // =========================================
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

    // =========================================
    // UBAH NASABAH
    // =========================================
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

    // =========================================
    // BEKUKAN NASABAH
    // =========================================
    private void bekukanNasabah() {

        System.out.println("\n=== BEKUKAN NASABAH ===");

        System.out.print("Masukkan NIK: ");
        String nik = input.nextLine();

        Nasabah nasabah = nasabahService.cariNasabah(nik);

        if (nasabah == null) {
            System.out.println("Nasabah tidak ditemukan!");
            return;
        }

        nasabah.tampilkanData();
        rekeningService.tampilkanRekeningNasabah(nasabah);

        System.out.println(
                "Pembekuan mengunci transaksi, tetapi dana masih dapat dipindahkan."
        );
        System.out.print("Yakin ingin membekukan? (Y/T): ");

        if (input.nextLine().equalsIgnoreCase("Y")) {
            nasabahService.bekukanNasabah(nik);
        } else {
            System.out.println("Pembekuan dibatalkan.");
        }
    }

    // =========================================
    // AKTIFKAN KEMBALI NASABAH
    // =========================================
    private void aktifkanNasabah() {

        System.out.println("\n=== AKTIFKAN KEMBALI NASABAH ===");

        System.out.print("Masukkan NIK: ");
        String nik = input.nextLine();

        nasabahService.aktifkanNasabah(nik);
    }

    // =========================================
    // TUTUP / ARSIPKAN NASABAH
    // =========================================
    private void tutupNasabah() {

        System.out.println("\n=== TUTUP / ARSIPKAN NASABAH ===");

        System.out.print("Masukkan NIK: ");
        String nik = input.nextLine();

        Nasabah nasabah = nasabahService.cariNasabah(nik);

        if (nasabah == null) {
            System.out.println("Nasabah tidak ditemukan!");
            return;
        }

        nasabah.tampilkanData();
        rekeningService.tampilkanRekeningNasabah(nasabah);

        System.out.println(
                "Pastikan semua rekening sudah DITUTUP dengan saldo 0."
        );
        System.out.print("Keterangan penutupan: ");
        String keterangan = input.nextLine();

        System.out.print("Yakin ingin menutup nasabah? (Y/T): ");

        if (input.nextLine().equalsIgnoreCase("Y")) {
            nasabahService.tutupNasabah(nik, keterangan);
        } else {
            System.out.println("Penutupan dibatalkan.");
        }
    }

    // =========================================
    // HAPUS PERMANEN NASABAH
    // =========================================
    private void hapusPermanenNasabah() {

        System.out.println("\n=== HAPUS PERMANEN NASABAH ===");

        System.out.print("Masukkan NIK: ");
        String nik = input.nextLine();

        Nasabah nasabah = nasabahService.cariNasabah(nik);

        if (nasabah == null) {
            System.out.println("Nasabah tidak ditemukan!");
            return;
        }

        nasabah.tampilkanData();

        System.out.println(
                "PERINGATAN: hanya nasabah DITUTUP yang dapat dihapus permanen."
        );
        System.out.print("Yakin ingin menghapus permanen? (Y/T): ");

        if (input.nextLine().equalsIgnoreCase("Y")) {
            nasabahService.hapusNasabahPermanen(nik);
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
            System.out.println("5. Proses Bunga & Administrasi");
            System.out.println("6. Kembali");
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
                        prosesBungaAdministrasi();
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

    // =========================================
    // CARI REKENING
    // =========================================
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

    // =========================================
    // REKENING BERDASARKAN NASABAH
    // =========================================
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
    // PROSES BUNGA & ADMINISTRASI
    // =========================================
    private void prosesBungaAdministrasi() {

        System.out.println("\n=== PROSES BUNGA & ADMINISTRASI ===");

        System.out.print("Nomor Rekening: ");
        String nomor = input.nextLine();

        Rekening rekening = rekeningService.cariRekening(nomor);

        if (rekening == null) {
            System.out.println("Rekening tidak ditemukan!");
            return;
        }

        rekening.tampilkanRekening();
        transaksiService.prosesBungaDanAdministrasi(rekening);
    }

    // =========================================
    // LAPORAN BANK
    // =========================================
    private void tampilkanLaporan() {

        laporanService.tampilkanLaporanBank();
    }

    // =========================================
    // MENU KELOLA PENGGUNA
    // =========================================
    private void kelolaPengguna() {

        int pilihan = 0;

        do {
            System.out.println("\n================================");
            System.out.println("          KELOLA PENGGUNA");
            System.out.println("================================");
            System.out.println("1. Tampilkan Semua Pengguna");
            System.out.println("2. Tambah Pengguna");
            System.out.println("3. Cari Pengguna");
            System.out.println("4. Ubah Data Pengguna");
            System.out.println("5. Ubah Status Pengguna");
            System.out.println("6. Hapus Pengguna");
            System.out.println("7. Kembali");
            System.out.println("================================");
            System.out.print("Pilih menu: ");

            try {
                pilihan = Integer.parseInt(input.nextLine());

                switch (pilihan) {

                    case 1:
                        authService.tampilkanSemuaUser();
                        break;

                    case 2:
                        tambahPengguna();
                        break;

                    case 3:
                        cariPengguna();
                        break;

                    case 4:
                        ubahPengguna();
                        break;

                    case 5:
                        ubahStatusPengguna();
                        break;

                    case 6:
                        hapusPengguna();
                        break;

                    case 7:
                        System.out.println("Kembali ke Dashboard Admin.");
                        break;

                    default:
                        System.out.println("Pilihan tidak tersedia!");
                }

            } catch (NumberFormatException e) {
                System.out.println("Masukkan pilihan berupa angka!");
            }

        } while (pilihan != 7);
    }

    // =========================================
    // TAMBAH PENGGUNA
    // =========================================
    private void tambahPengguna() {

        System.out.println("\n=== TAMBAH PENGGUNA ===");

        System.out.print("Username : ");
        String username = input.nextLine();

        System.out.print("Password : ");
        String password = input.nextLine();

        System.out.println("Pilihan Role:");
        System.out.println("1. ADMIN");
        System.out.println("2. PETUGAS");
        System.out.print("Pilih Role: ");

        String pilihanRole = input.nextLine();
        String role;

        if (pilihanRole.equals("1")) {
            role = "ADMIN";
        } else if (pilihanRole.equals("2")) {
            role = "PETUGAS";
        } else {
            System.out.println("Pilihan role tidak valid!");
            return;
        }

        authService.tambahUser(username, password, role);
    }

    // =========================================
    // CARI PENGGUNA
    // =========================================
    private void cariPengguna() {

        System.out.println("\n=== CARI PENGGUNA ===");

        System.out.print("Masukkan Username: ");
        String username = input.nextLine();

        User user = authService.cariUser(username);

        if (user != null) {
            System.out.println("\nPengguna ditemukan:");
            user.tampilkanUser();
        } else {
            System.out.println("Pengguna tidak ditemukan!");
        }
    }

    // =========================================
    // UBAH DATA PENGGUNA
    // =========================================
    private void ubahPengguna() {

        System.out.println("\n=== UBAH DATA PENGGUNA ===");

        System.out.print("Username Lama: ");
        String usernameLama = input.nextLine();

        User user = authService.cariUser(usernameLama);

        if (user == null) {
            System.out.println("Pengguna tidak ditemukan!");
            return;
        }

        System.out.println("\nData pengguna saat ini:");
        user.tampilkanUser();

        System.out.print("Username Baru: ");
        String usernameBaru = input.nextLine();

        System.out.print("Password Baru: ");
        String passwordBaru = input.nextLine();

        System.out.println("Pilihan Role:");
        System.out.println("1. ADMIN");
        System.out.println("2. PETUGAS");
        System.out.print("Pilih Role Baru: ");

        String pilihanRole = input.nextLine();
        String roleBaru;

        if (pilihanRole.equals("1")) {
            roleBaru = "ADMIN";
        } else if (pilihanRole.equals("2")) {
            roleBaru = "PETUGAS";
        } else {
            System.out.println("Pilihan role tidak valid!");
            return;
        }

        authService.ubahUser(
                usernameLama,
                usernameBaru,
                passwordBaru,
                roleBaru
        );
    }

    // =========================================
    // UBAH STATUS PENGGUNA
    // =========================================
    private void ubahStatusPengguna() {

        System.out.println("\n=== UBAH STATUS PENGGUNA ===");

        System.out.print("Masukkan Username: ");
        String username = input.nextLine();

        User user = authService.cariUser(username);

        if (user == null) {
            System.out.println("Pengguna tidak ditemukan!");
            return;
        }

        user.tampilkanUser();

        System.out.println("Pilihan Status:");
        System.out.println("1. AKTIF");
        System.out.println("2. NONAKTIF");
        System.out.print("Pilih Status: ");

        String pilihan = input.nextLine();
        String status;

        if (pilihan.equals("1")) {
            status = "AKTIF";
        } else if (pilihan.equals("2")) {
            status = "NONAKTIF";
        } else {
            System.out.println("Pilihan status tidak valid!");
            return;
        }

        authService.ubahStatusUser(username, status);
    }

    // =========================================
    // HAPUS PENGGUNA
    // =========================================
    private void hapusPengguna() {

        System.out.println("\n=== HAPUS PENGGUNA ===");

        System.out.print("Masukkan Username: ");
        String username = input.nextLine();

        User user = authService.cariUser(username);

        if (user == null) {
            System.out.println("Pengguna tidak ditemukan!");
            return;
        }

        user.tampilkanUser();

        System.out.print("Yakin ingin menghapus? (Y/T): ");
        String konfirmasi = input.nextLine();

        if (konfirmasi.equalsIgnoreCase("Y")) {
            authService.hapusUser(username);
        } else {
            System.out.println("Penghapusan dibatalkan.");
        }
    }
}
