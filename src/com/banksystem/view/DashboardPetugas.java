
package com.banksystem.view;

import com.banksystem.model.Nasabah;
import com.banksystem.model.Rekening;
import com.banksystem.model.Deposito;
import com.banksystem.model.Tabungan;
import com.banksystem.model.Giro;
import com.banksystem.model.User;
import com.banksystem.model.StatusRekening;

import com.banksystem.service.NasabahService;
import com.banksystem.service.RekeningService;
import com.banksystem.service.TransaksiService;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.Scanner;
import java.util.InputMismatchException;

public class DashboardPetugas {

    private Scanner input;
    private NasabahService nasabahService;
    private RekeningService rekeningService;
    private TransaksiService transaksiService;

    // =========================================
    // CONSTRUCTOR
    // =========================================
    public DashboardPetugas(
            NasabahService nasabahService,
            RekeningService rekeningService,
            TransaksiService transaksiService,
            User user,
            Scanner input) {

        if (user == null
                || !"PETUGAS".equals(user.getRole())
                || !"AKTIF".equals(user.getStatus())) {

            throw new SecurityException(
                    "Akses ditolak! Hanya Petugas aktif yang dapat membuka Dashboard Petugas."
            );
        }

        if (input == null) {
            throw new IllegalArgumentException("Scanner tidak boleh kosong!");
        }

        this.input = input;
        this.nasabahService = nasabahService;
        this.rekeningService = rekeningService;
        this.transaksiService = transaksiService;
    }

    // =========================================
    // MENU UTAMA PETUGAS
    // =========================================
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
            System.out.println("9. Tutup/Arsipkan Nasabah");
            System.out.println("10. Transfer Antar Rekening");
            System.out.println("11. Pencairan Deposito");
            System.out.println("12. Pemindahan Dana Beku");
            System.out.println("13. Proses Bunga & Administrasi");
            System.out.println("14. Logout");
            System.out.println("================================");
            System.out.print("Pilih menu: ");

            try {
                pilihan = input.nextInt();
                input.nextLine();
            } catch (InputMismatchException e) {
                input.nextLine();
                pilihan = 0;
            }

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
                    prosesPencairanDeposito();
                    break;

                case 12:
                    prosesPemindahanDanaBeku();
                    break;

                case 13:
                    prosesBungaAdministrasi();
                    break;

                case 14:
                    System.out.println("Petugas berhasil logout.");
                    break;

                default:
                    System.out.println("Pilihan tidak tersedia!");
            }

        } while (pilihan != 14);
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
    // MEMBUKA REKENING
    // =========================================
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

        try {
            int jenis = input.nextInt();

            System.out.print("Masukkan saldo awal: Rp");
            BigDecimal saldoAwal = input.nextBigDecimal();
            input.nextLine();

            if (saldoAwal.compareTo(BigDecimal.ZERO) <= 0) {
                System.out.println("Saldo awal harus lebih dari 0!");
                return;
            }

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
                    input.nextLine();
                    System.out.println("Jenis rekening tidak tersedia!");
                    return;
            }

            if (rekening != null) {
                System.out.println("\nRekening berhasil dibuka!");
                rekening.tampilkanRekening();
            }

        } catch (InputMismatchException e) {
            input.nextLine();
            System.out.println("Input harus berupa angka!");
        } catch (IllegalArgumentException | IllegalStateException e) {
            System.out.println("Gagal membuka rekening: " + e.getMessage());
        }
    }

    // =========================================
    // PROSES SETORAN
    // =========================================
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

        try {
            System.out.print("\nMasukkan nominal setoran: Rp");
            BigDecimal nominal = input.nextBigDecimal();
            input.nextLine();

            if (nominal.compareTo(BigDecimal.ZERO) <= 0) {
                System.out.println("Nominal setoran harus lebih dari 0!");
                return;
            }

            BigDecimal saldoSebelum = rekening.getSaldo();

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

        } catch (InputMismatchException e) {
            input.nextLine();
            System.out.println("Nominal harus berupa angka!");
        } catch (IllegalArgumentException | IllegalStateException e) {
            System.out.println("Setoran gagal: " + e.getMessage());
        }
    }

    // =========================================
    // PROSES PENARIKAN
    // =========================================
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

        try {
            System.out.print("\nMasukkan nominal penarikan: Rp");
            BigDecimal nominal = input.nextBigDecimal();
            input.nextLine();

            if (nominal.compareTo(BigDecimal.ZERO) <= 0) {
                System.out.println("Nominal penarikan harus lebih dari 0!");
                return;
            }

            BigDecimal saldoSebelum = rekening.getSaldo();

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

        } catch (InputMismatchException e) {
            input.nextLine();
            System.out.println("Nominal harus berupa angka!");
        } catch (IllegalArgumentException | IllegalStateException e) {
            System.out.println("Penarikan gagal: " + e.getMessage());
        }
    }

    // =========================================
    // PENCAIRAN DEPOSITO DENGAN SIMULASI TANGGAL
    // =========================================
    private void prosesPencairanDeposito() {

        System.out.println("\n================================");
        System.out.println("       PENCAIRAN DEPOSITO");
        System.out.println("================================");

        System.out.print("Nomor Rekening Deposito: ");
        String nomorDeposito = input.nextLine();

        Rekening rekening = rekeningService.cariRekening(nomorDeposito);

        if (rekening == null) {
            System.out.println("Rekening tidak ditemukan!");
            return;
        }

        if (!(rekening instanceof Deposito)) {
            System.out.println("Rekening ini bukan rekening deposito!");
            return;
        }

        Deposito deposito = (Deposito) rekening;

        if (deposito.isSudahDicairkan()) {
            System.out.println("Deposito ini sudah pernah dicairkan!");
            return;
        }

        System.out.println("\nInformasi Deposito:");
        deposito.tampilkanDeposito();

        // Input tanggal simulasi pencairan
        System.out.println("\nTanggal jatuh tempo: "
                + deposito.getTanggalJatuhTempo());

        System.out.println("Masukkan tanggal pencairan untuk simulasi.");
        System.out.println("Format tanggal: YYYY-MM-DD");

        System.out.print("Tanggal pencairan: ");

        LocalDate tanggalPencairan;

        try {
            tanggalPencairan = LocalDate.parse(input.nextLine());
        } catch (DateTimeParseException e) {
            System.out.println("Format tanggal tidak valid!");
            System.out.println("Contoh format: 2026-12-23");
            return;
        }

        // Validasi tanggal jatuh tempo
        if (tanggalPencairan.isBefore(
                deposito.getTanggalJatuhTempo())) {

            System.out.println("\nPencairan gagal!");
            System.out.println("Deposito belum jatuh tempo.");
            System.out.println("Tanggal jatuh tempo: "
                    + deposito.getTanggalJatuhTempo());
            return;
        }

        System.out.println("\nTanggal pencairan memenuhi syarat.");

        // Memasukkan rekening tujuan
        System.out.println("\n--- REKENING TUJUAN ---");

        System.out.print("Masukkan nomor rekening tujuan: ");
        String nomorTujuan = input.nextLine();

        Rekening penerima = rekeningService.cariRekening(nomorTujuan);

        if (penerima == null) {
            System.out.println("Rekening tujuan tidak ditemukan!");
            return;
        }

        if (penerima == deposito) {
            System.out.println(
                    "Rekening tujuan tidak boleh sama dengan rekening deposito!"
            );
            return;
        }

        if (!(penerima instanceof Tabungan)
                && !(penerima instanceof Giro)) {

            System.out.println(
                    "Rekening tujuan harus berupa Tabungan atau Giro!"
            );
            return;
        }

        if (penerima.getStatus() != StatusRekening.AKTIF) {
            System.out.println("Rekening tujuan tidak aktif!");
            return;
        }

        // Menghitung nominal pencairan
        BigDecimal pokok = deposito.getNominalDeposito();
        BigDecimal bunga = deposito.hitungBunga();
        BigDecimal total = pokok.add(bunga);

        System.out.println("\n================================");
        System.out.println("       RINCIAN PENCAIRAN");
        System.out.println("================================");
        System.out.println("Nama Nasabah     : "
                + deposito.getNasabah().getNama());
        System.out.println("Rekening Deposito: "
                + deposito.getNomorRekening());
        System.out.println("Rekening Tujuan  : "
                + penerima.getNomorRekening());
        System.out.println("Tanggal Cair     : " + tanggalPencairan);
        System.out.println("--------------------------------");
        System.out.println("Pokok Deposito   : Rp" + pokok);
        System.out.println("Bunga Deposito   : Rp" + bunga);
        System.out.println("--------------------------------");
        System.out.println("Total Pencairan  : Rp" + total);
        System.out.println("================================");

        System.out.print(
                "\nYakin ingin mencairkan deposito? (Y/T): "
        );

        String konfirmasi = input.nextLine();

        if (!konfirmasi.equalsIgnoreCase("Y")) {
            System.out.println("Pencairan deposito dibatalkan.");
            return;
        }

        try {

            BigDecimal saldoSebelum = penerima.getSaldo();

            // Mengirim tanggal simulasi ke TransaksiService
            boolean berhasil = transaksiService.cairkanDeposito(
                    deposito,
                    penerima,
                    tanggalPencairan
            );

            if (berhasil) {

                BigDecimal saldoSesudah = penerima.getSaldo();

                System.out.println("\n================================");
                System.out.println("       BUKTI PENCAIRAN");
                System.out.println("================================");
                System.out.println("Nama Nasabah     : "
                        + deposito.getNasabah().getNama());
                System.out.println("Rekening Deposito: "
                        + deposito.getNomorRekening());
                System.out.println("Rekening Tujuan  : "
                        + penerima.getNomorRekening());
                System.out.println("Tanggal Cair     : "
                        + tanggalPencairan);
                System.out.println("--------------------------------");
                System.out.println("Pokok Deposito   : Rp" + pokok);
                System.out.println("Bunga Deposito   : Rp" + bunga);
                System.out.println("--------------------------------");
                System.out.println("Total Pencairan  : Rp" + total);
                System.out.println("--------------------------------");
                System.out.println("Saldo Tujuan Sebelum: Rp"
                        + saldoSebelum);
                System.out.println("Saldo Tujuan Sesudah: Rp"
                        + saldoSesudah);
                System.out.println("--------------------------------");
                System.out.println("Status           : BERHASIL");
                System.out.println("Riwayat Transaksi: TERCATAT");
                System.out.println("================================");

            } else {
                System.out.println("Pencairan deposito gagal!");
            }

        } catch (IllegalArgumentException | IllegalStateException e) {
            System.out.println("Pencairan gagal: " + e.getMessage());
        }
    }

    // =========================================
    // TRANSFER ANTAR REKENING
    // =========================================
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
            System.out.println(
                    "Rekening pengirim dan penerima tidak boleh sama!"
            );
            return;
        }

        if (pengirim instanceof Deposito) {
            System.out.println(
                    "Deposito tidak dapat melakukan transfer biasa. "
                    + "Gunakan menu Pencairan Deposito."
            );
            return;
        }

        if (penerima instanceof Deposito) {
            System.out.println(
                    "Transfer ke rekening Deposito tidak diperbolehkan!"
            );
            return;
        }

        System.out.println("\n--- INFORMASI REKENING ---");
        System.out.println("Nama Pengirim     : "
                + pengirim.getNasabah().getNama());
        System.out.println("Rekening Pengirim : "
                + pengirim.getNomorRekening());
        System.out.println("Saldo Pengirim    : Rp" + pengirim.getSaldo());

        System.out.println("\nNama Penerima     : "
                + penerima.getNasabah().getNama());
        System.out.println("Rekening Penerima : "
                + penerima.getNomorRekening());
        System.out.println("Saldo Penerima    : Rp" + penerima.getSaldo());

        try {

            System.out.print("\nMasukkan Nominal Transfer: Rp");
            BigDecimal nominal = input.nextBigDecimal();
            input.nextLine();

            if (nominal.compareTo(BigDecimal.ZERO) <= 0) {
                System.out.println(
                        "Nominal transfer harus lebih dari 0!"
                );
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
                System.out.println("Saldo Pengirim Sebelum: Rp"
                        + saldoAwalPengirim);
                System.out.println("Saldo Pengirim Sesudah: Rp"
                        + pengirim.getSaldo());
                System.out.println("--------------------------------");
                System.out.println("Saldo Penerima Sebelum: Rp"
                        + saldoAwalPenerima);
                System.out.println("Saldo Penerima Sesudah: Rp"
                        + penerima.getSaldo());
                System.out.println("--------------------------------");
                System.out.println("Status: BERHASIL");
                System.out.println("================================");

            } else {
                System.out.println("Transfer gagal!");
            }

        } catch (InputMismatchException e) {
            input.nextLine();
            System.out.println("Nominal transfer harus berupa angka!");
        } catch (IllegalArgumentException | IllegalStateException e) {
            System.out.println("Transfer gagal: " + e.getMessage());
        }
    }

    // =========================================
    // PEMINDAHAN DANA BEKU
    // =========================================
    private void prosesPemindahanDanaBeku() {

        System.out.println("\n================================");
        System.out.println("     PEMINDAHAN DANA BEKU");
        System.out.println("================================");

        System.out.print("Nomor Rekening Sumber (DIBEKUKAN): ");
        String nomorSumber = input.nextLine();

        Rekening sumber = rekeningService.cariRekening(nomorSumber);

        if (sumber == null) {
            System.out.println("Rekening sumber tidak ditemukan!");
            return;
        }

        if (!sumber.isDibekukan()) {
            System.out.println("Rekening sumber tidak dalam kondisi DIBEKUKAN!");
            return;
        }

        sumber.tampilkanRekening();

        System.out.print("Nomor Rekening Tujuan (AKTIF): ");
        String nomorTujuan = input.nextLine();

        Rekening tujuan = rekeningService.cariRekening(nomorTujuan);

        if (tujuan == null) {
            System.out.println("Rekening tujuan tidak ditemukan!");
            return;
        }

        tujuan.tampilkanRekening();

        System.out.print("Yakin ingin memindahkan seluruh dana beku? (Y/T): ");
        String konfirmasi = input.nextLine();

        if (!konfirmasi.equalsIgnoreCase("Y")) {
            System.out.println("Pemindahan dibatalkan.");
            return;
        }

        transaksiService.pindahkanDanaBeku(sumber, tujuan);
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
    // RIWAYAT TRANSAKSI
    // =========================================
    private void riwayatTransaksi() {

        transaksiService.tampilkanSemuaTransaksi();
    }

    // =========================================
    // UBAH DATA NASABAH
    // =========================================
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

    // =========================================
    // TUTUP / ARSIPKAN DATA NASABAH
    // =========================================
    private void hapusNasabah() {

        System.out.println("\n=== TUTUP / ARSIPKAN DATA NASABAH ===");

        System.out.print("Masukkan NIK nasabah: ");
        String nik = input.nextLine();

        Nasabah nasabah = nasabahService.cariNasabah(nik);

        if (nasabah == null) {
            System.out.println("Nasabah tidak ditemukan!");
            return;
        }

        System.out.println("\nData nasabah yang akan ditutup:");
        nasabah.tampilkanData();
        rekeningService.tampilkanRekeningNasabah(nasabah);

        System.out.println(
                "Pastikan semua rekening sudah DITUTUP dengan saldo 0."
        );
        System.out.print("Keterangan penutupan: ");
        String keterangan = input.nextLine();

        System.out.print("Yakin ingin menutup/arsipkan? (Y/T): ");
        String konfirmasi = input.nextLine();

        if (konfirmasi.equalsIgnoreCase("Y")) {

            boolean berhasil = nasabahService.tutupNasabah(nik, keterangan);

            if (berhasil) {
                System.out.println("Nasabah berhasil ditutup dan diarsipkan!");
            } else {
                System.out.println("Gagal menutup nasabah!");
            }

        } else {
            System.out.println("Penghapusan dibatalkan.");
        }
    }
}
