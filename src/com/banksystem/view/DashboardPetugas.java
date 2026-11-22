
package com.banksystem.view;

import com.banksystem.model.Nasabah;
import com.banksystem.model.Rekening;
import com.banksystem.service.NasabahService;
import com.banksystem.service.RekeningService;
import com.banksystem.service.TransaksiService;

import java.math.BigDecimal;
import java.util.Scanner;

public class DashboardPetugas {

    private Scanner input;
    private NasabahService nasabahService;
    private RekeningService rekeningService;
    private TransaksiService transaksiService;

    public DashboardPetugas(
            NasabahService nasabahService,
            RekeningService rekeningService,
            TransaksiService transaksiService) {

        this.input = new Scanner(System.in);
        this.nasabahService = nasabahService;
        this.rekeningService = rekeningService;
        this.transaksiService = transaksiService;
    }

    // Menampilkan menu petugas
    public void tampilkanMenu() {

        int pilihan;

        do {
            System.out.println("\n================================");
            System.out.println("       DASHBOARD PETUGAS");
            System.out.println("================================");
            System.out.println("1. Cari Data Nasabah");
            System.out.println("2. Tambah Data Nasabah");
            System.out.println("3. Tampilkan Semua Nasabah");
            System.out.println("4. Buka Rekening");
            System.out.println("5. Proses Setoran");
            System.out.println("6. Proses Penarikan");
            System.out.println("7. Lihat Riwayat Transaksi");
            System.out.println("8. Ubah Data Nasabah");
            System.out.println("9. Hapus Data Nasabah");
            System.out.println("10. Transfer Antar Rekening");
            System.out.println("11. Logout");
            System.out.println("================================");
            System.out.print("Pilih menu: ");

            pilihan = input.nextInt();
            input.nextLine();

            switch (pilihan) {

                case 1:
                    cariNasabah();
                    break;

                case 2:
                    tambahNasabah();
                    break;

                case 3:
                    nasabahService.tampilkanSemuaNasabah();
                    break;

                case 4:
                    bukaRekening();
                    break;

                case 5:
                    prosesSetoran();
                    break;

                case 6:
                    prosesPenarikan();
                    break;

                case 7:
                    riwayatTransaksi();
                    break;

                case 8:
                    ubahNasabah();
                    break;

                case 9:
                    hapusNasabah();
                    break;

                case 10:
                    prosesTransfer();
                    break;

                case 11:
                    System.out.println("Petugas berhasil logout.");
                    break;

                default:
                    System.out.println("Pilihan tidak tersedia!");
            }

        } while (pilihan != 11);
    }

    // Menambahkan nasabah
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

    // Mencari nasabah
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

    // Membuka rekening
    private void bukaRekening() {

        System.out.println("\n=== PEMBUKAAN REKENING ===");

        System.out.print("Masukkan NIK nasabah: ");
        String nik = input.nextLine();

        Nasabah nasabah = nasabahService.cariNasabah(nik);

        if (nasabah == null) {
            System.out.println("Nasabah tidak ditemukan!");
            return;
        }

        System.out.println("\nData nasabah:");
        nasabah.tampilkanData();

        System.out.println("\nPILIH JENIS REKENING");
        System.out.println("1. Tabungan");
        System.out.println("2. Giro");
        System.out.println("3. Deposito");
        System.out.print("Pilihan: ");

        int jenis = input.nextInt();

        System.out.print("Masukkan saldo awal: Rp");
        BigDecimal saldoAwal = input.nextBigDecimal();
        input.nextLine();

        if (saldoAwal.compareTo(BigDecimal.ZERO) < 0) {
            System.out.println("Saldo awal tidak boleh negatif!");
            return;
        }

        try {

            Rekening rekening = null;

            switch (jenis) {

                case 1:
                    rekening = rekeningService.bukaTabungan(
                            nasabah, saldoAwal
                    );
                    break;

                case 2:
                    rekening = rekeningService.bukaGiro(
                            nasabah, saldoAwal
                    );
                    break;

                case 3:
                    System.out.print("Masukkan tenor deposito (bulan): ");
                    int tenor = input.nextInt();
                    input.nextLine();

                    rekening = rekeningService.bukaDeposito(
                            nasabah, saldoAwal, tenor
                    );
                    break;

                default:
                    System.out.println("Jenis rekening tidak tersedia!");
                    return;
            }

            if (rekening != null) {
                System.out.println("\nRekening berhasil dibuka!");
                rekening.tampilkanRekening();
            }

        } catch (IllegalArgumentException | IllegalStateException e) {
            System.out.println("Gagal membuka rekening: " + e.getMessage());
        }
    }

    // Memproses setoran
    private void prosesSetoran() {

        System.out.println("\n=== PROSES SETORAN ===");

        System.out.print("Masukkan nomor rekening: ");
        String nomor = input.nextLine();

        Rekening rekening = rekeningService.cariRekening(nomor);

        if (rekening == null) {
            System.out.println("Rekening tidak ditemukan!");
            return;
        }

        System.out.println("\nData rekening:");
        rekening.tampilkanRekening();

        System.out.print("\nMasukkan nominal setoran: Rp");
        BigDecimal nominal = input.nextBigDecimal();
        input.nextLine();

        if (nominal.compareTo(BigDecimal.ZERO) <= 0) {
            System.out.println("Nominal setoran harus lebih dari 0!");
            return;
        }

        BigDecimal saldoSebelum = rekening.getSaldo();

        try {
            boolean berhasil = transaksiService.setor(rekening, nominal);

            if (berhasil) {

                BigDecimal saldoSesudah = rekening.getSaldo();

                System.out.println("\n================================");
                System.out.println("         BUKTI SETORAN");
                System.out.println("================================");
                System.out.println("Nama Nasabah : "
                        + rekening.getNasabah().getNama());
                System.out.println("No Rekening  : "
                        + rekening.getNomorRekening());
                System.out.println("Saldo Awal   : Rp" + saldoSebelum);
                System.out.println("Nominal      : Rp" + nominal);
                System.out.println("Saldo Akhir  : Rp" + saldoSesudah);
                System.out.println("Status       : BERHASIL");
                System.out.println("================================");

            } else {
                System.out.println("Transaksi setoran gagal!");
            }

        } catch (IllegalArgumentException | IllegalStateException e) {
            System.out.println("Setoran gagal: " + e.getMessage());
        }
    }

    // Memproses penarikan
    private void prosesPenarikan() {

        System.out.println("\n=== PROSES PENARIKAN ===");

        System.out.print("Masukkan nomor rekening: ");
        String nomor = input.nextLine();

        Rekening rekening = rekeningService.cariRekening(nomor);

        if (rekening == null) {
            System.out.println("Rekening tidak ditemukan!");
            return;
        }

        System.out.println("\nData rekening:");
        rekening.tampilkanRekening();

        System.out.print("\nMasukkan nominal penarikan: Rp");
        BigDecimal nominal = input.nextBigDecimal();
        input.nextLine();

        if (nominal.compareTo(BigDecimal.ZERO) <= 0) {
            System.out.println("Nominal penarikan harus lebih dari 0!");
            return;
        }

        BigDecimal saldoSebelum = rekening.getSaldo();

        try {
            boolean berhasil = transaksiService.tarik(rekening, nominal);

            if (berhasil) {

                BigDecimal saldoSesudah = rekening.getSaldo();

                System.out.println("\n================================");
                System.out.println("       BUKTI PENARIKAN");
                System.out.println("================================");
                System.out.println("Nama Nasabah : "
                        + rekening.getNasabah().getNama());
                System.out.println("No Rekening  : "
                        + rekening.getNomorRekening());
                System.out.println("Saldo Awal   : Rp" + saldoSebelum);
                System.out.println("Nominal      : Rp" + nominal);
                System.out.println("Saldo Akhir  : Rp" + saldoSesudah);
                System.out.println("Status       : BERHASIL");
                System.out.println("================================");

            } else {
                System.out.println("Transaksi penarikan gagal!");
            }

        } catch (IllegalArgumentException | IllegalStateException e) {
            System.out.println("Penarikan gagal: " + e.getMessage());
        }
    }

    // Memproses transfer antar rekening
    private void prosesTransfer() {

        System.out.println("\n================================");
        System.out.println("       TRANSFER ANTAR REKENING");
        System.out.println("================================");

        System.out.print("Nomor Rekening Pengirim : ");
        String nomorPengirim = input.nextLine();

        Rekening pengirim = rekeningService.cariRekening(nomorPengirim);

        if (pengirim == null) {
            System.out.println("Rekening pengirim tidak ditemukan!");
            return;
        }

        System.out.print("Nomor Rekening Penerima : ");
        String nomorPenerima = input.nextLine();

        Rekening penerima = rekeningService.cariRekening(nomorPenerima);

        if (penerima == null) {
            System.out.println("Rekening penerima tidak ditemukan!");
            return;
        }

        if (pengirim == penerima) {
            System.out.println("Rekening pengirim dan penerima tidak boleh sama!");
            return;
        }

        System.out.println("\n--- INFORMASI REKENING ---");
        System.out.println("Nama Pengirim   : "
                + pengirim.getNasabah().getNama());
        System.out.println("Rekening Pengirim : "
                + pengirim.getNomorRekening());
        System.out.println("Saldo Pengirim  : Rp" + pengirim.getSaldo());

        System.out.println("\nNama Penerima   : "
                + penerima.getNasabah().getNama());
        System.out.println("Rekening Penerima : "
                + penerima.getNomorRekening());
        System.out.println("Saldo Penerima  : Rp" + penerima.getSaldo());

        System.out.print("\nMasukkan Nominal Transfer: Rp");

        try {

            BigDecimal nominal = input.nextBigDecimal();
            input.nextLine();

            if (nominal.compareTo(BigDecimal.ZERO) <= 0) {
                System.out.println("Nominal transfer harus lebih dari 0!");
                return;
            }

            BigDecimal saldoAwalPengirim = pengirim.getSaldo();
            BigDecimal saldoAwalPenerima = penerima.getSaldo();

            boolean berhasil = transaksiService.transfer(
                    pengirim, penerima, nominal
            );

            if (berhasil) {

                System.out.println("\n================================");
                System.out.println("          BUKTI TRANSFER");
                System.out.println("================================");
                System.out.println("Nama Pengirim    : "
                        + pengirim.getNasabah().getNama());
                System.out.println("Rekening Pengirim: "
                        + pengirim.getNomorRekening());
                System.out.println("--------------------------------");
                System.out.println("Nama Penerima    : "
                        + penerima.getNasabah().getNama());
                System.out.println("Rekening Penerima: "
                        + penerima.getNomorRekening());
                System.out.println("--------------------------------");
                System.out.println("Nominal Transfer : Rp" + nominal);
                System.out.println("--------------------------------");
                System.out.println("Saldo Pengirim Sebelum : Rp"
                        + saldoAwalPengirim);
                System.out.println("Saldo Pengirim Sesudah : Rp"
                        + pengirim.getSaldo());
                System.out.println("--------------------------------");
                System.out.println("Saldo Penerima Sebelum : Rp"
                        + saldoAwalPenerima);
                System.out.println("Saldo Penerima Sesudah : Rp"
                        + penerima.getSaldo());
                System.out.println("--------------------------------");
                System.out.println("Status : BERHASIL");
                System.out.println("================================");

            } else {
                System.out.println("Transfer gagal!");
            }

        } catch (java.util.InputMismatchException e) {
            input.nextLine();
            System.out.println("Nominal transfer harus berupa angka!");
        } catch (IllegalArgumentException | IllegalStateException e) {
            System.out.println("Transfer gagal: " + e.getMessage());
        }
    }

    // Menampilkan riwayat transaksi
    private void riwayatTransaksi() {
        transaksiService.tampilkanSemuaTransaksi();
    }

    // Mengubah data nasabah
    private void ubahNasabah() {

        System.out.println("\n=== UBAH DATA NASABAH ===");

        System.out.print("Masukkan NIK nasabah: ");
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

    // Menghapus data nasabah
    private void hapusNasabah() {

        System.out.println("\n=== HAPUS DATA NASABAH ===");

        System.out.print("Masukkan NIK nasabah: ");
        String nik = input.nextLine();

        Nasabah nasabah = nasabahService.cariNasabah(nik);

        if (nasabah == null) {
            System.out.println("Nasabah tidak ditemukan!");
            return;
        }

        System.out.println("\nData nasabah yang akan dihapus:");
        nasabah.tampilkanData();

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
}
