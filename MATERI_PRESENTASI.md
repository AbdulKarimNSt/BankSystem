# Materi Presentasi Proyek — BankSystem (Bank Karma)

Dokumen ini berisi rangkuman lengkap bahan presentasi PowerPoint (PPT) proyek **BankSystem (Bank Karma)**, mulai dari **Latar Belakang**, **Tujuan Program**, **Gambaran Fitur**, **Alur Kerja Sistem**, **Struktur Program**, **Empat Pilar OOP**, **Konsep Pendukung OOP**, hingga **Kesimpulan**. Setiap bagian dilengkapi dengan **poin ringkas untuk slide** dan **narasi lisan (*speaker notes*)**.

---

## Saran Urutan Slide PPT

1. Judul Proyek (*BankSystem / Bank Karma*)
2. Latar Belakang
3. Tujuan Program
4. Gambaran Fitur Sistem (Petugas Loket & Admin)
5. Alur Kerja Sistem (*System Workflow*)
6. Struktur Program (Arsitektur Berlapis)
7. Penerapan OOP: Diagram Hierarki Kelas (`Rekening`)
8. Pilar 1 — Encapsulation
9. Pilar 2 — Inheritance
10. Pilar 3 — Polymorphism
11. Pilar 4 — Abstraction
12. Konsep Pendukung OOP
13. Demo Singkat Aplikasi (Login → Transaksi Petugas → Pengawasan Admin)
14. Kesimpulan & Penutup

---

## 1. Latar Belakang

### Poin Ringkas untuk Slide
- **Kebutuhan Operasional Bank yang Terstruktur:** Pengelolaan data nasabah, rekening, dan transaksi harian rawan kesalahan jika dilakukan secara manual atau tidak terintegrasi.
- **Keragaman Produk Perbankan:** Setiap jenis rekening (**Tabungan**, **Giro**, dan **Deposito**) memiliki aturan bisnis berbeda (saldo minimum, limit transaksi, tenor, bunga, dan biaya administrasi).
- **Integritas Data & Keamanan Akses:** Perubahan saldo harus akurat dan konsisten agar tidak terjadi selisih data saat terjadi kegagalan sistem, serta memisahkan hak akses antara **Petugas Loket** dan **Admin**.
- **Implementasi Pemrograman Berorientasi Objek (OOP):** Diperlukan arsitektur kode yang modular, aman, dan mudah dikembangkan dengan menerapkan 4 pilar OOP yang terhubung ke antarmuka web (**Spring Boot + Thymeleaf**) dan database (**MySQL**).

## 2. Tujuan Program

### Poin Ringkas untuk Slide
1. **Menerapkan 4 Pilar OOP Secara Nyata:** Memodelkan entitas bank (`Nasabah`, `Rekening`, `Tabungan`, `Giro`, `Deposito`, `Transaksi`) agar kode modular, aman, dan mudah dirawat.
2. **Menyediakan Sistem Operasional Bank Berbasis Web & Konsol:** Mendukung aktivitas loket **Petugas** (kelola nasabah, buka rekening, setor, tarik, transfer, pencairan deposito, lapor admin) dan pengawasan **Admin** (kelola pengguna, pembekuan, tindak lanjut laporan petugas, ringkasan & ekspor laporan CSV).
3. **Menjaga Konsistensi & Keamanan Transaksi:** Memastikan perubahan saldo dan pencatatan riwayat transaksi berjalan atomik (*commit/rollback* lewat `UnitOfWork`) serta melindungi akun dengan hashing password (`BCrypt`).
4. **Menyajikan Informasi yang Jelas & Teraudit:** Menyediakan riwayat transaksi lengkap (termasuk pencatatan transaksi gagal) dan laporan keuangan yang mudah dipantau maupun dicetak.

## 3. Gambaran Fitur Sistem

### Poin Ringkas untuk Slide

#### A. Autentikasi & Kontrol Akses Berbasis Peran (*Role-Based Access*)
- Login dengan verifikasi password **BCrypt** dan sesi pengguna (`HttpSession`).
- Memisahkan antarmuka dan hak akses antara **Petugas Loket** dan **Administrator** (termasuk perlindungan akun admin utama `U001`).

#### B. Fitur Petugas Loket (Operasional Harian)
- **Manajemen Nasabah:** Tambah nasabah baru (ID otomatis), cari, lihat detail, ubah data, dan tutup/arsipkan nasabah.
- **Pembukaan Rekening:** Buka rekening **Tabungan**, **Giro**, atau **Deposito** (tenor bulan) untuk nasabah aktif; nomor rekening otomatis dari primary key database (`100000 + id`).
- **Layanan Transaksi:**
  - **Setor & Tarik Tunai** (Tabungan/Giro, sesuai aturan saldo minimum / limit transaksi).
  - **Transfer Antar Rekening** (dengan catatan opsional; Deposito tidak bisa transfer biasa).
  - **Pencairan Deposito** (menghitung pokok + bunga setelah jatuh tempo ke Tabungan/Giro aktif).
  - **Pemindahan Dana Beku** (memindahkan saldo rekening berstatus `DIBEKUKAN` ke rekening `AKTIF` lalu menutup rekening sumber).
- **Lapor ke Admin:** Mengirim laporan kendala/permintaan nasabah (dengan kategori & nasabah terkait) serta memantau statusnya.

#### C. Fitur Administrator (Pengawasan & Pelaporan)
- **Ringkasan & Dashboard Bank:** Memantau total saldo bank, saldo beku, jumlah rekening, status nasabah, dan transaksi gagal.
- **Kontrol Status Nasabah & Rekening:** Membekukan nasabah (beserta rekeningnya), mengaktifkan kembali, atau menghapus permanen nasabah yang sudah `DITUTUP`.
- **Proses Bunga & Administrasi:** Menjalankan perhitungan bunga bulanan dan pemotongan biaya administrasi pada rekening Tabungan/Giro aktif.
- **Kelola Laporan Petugas:** Meninjau laporan masuk, mengubah status (`Baru` → `Diproses` → `Selesai`), dan memberi catatan penyelesaian.
- **Laporan Detail & Ekspor:** Filter laporan per nasabah/rekening, cetak PDF/print, dan **Unduh CSV**.
- **Manajemen Pengguna:** Tambah, aktifkan/nonaktifkan, dan hapus akun Petugas/Admin.

#### D. Fitur Pendukung Bersama
- Riwayat seluruh transaksi (tercatat baik `BERHASIL` maupun `GAGAL` untuk audit), halaman **Tentang Kami**, serta dukungan mode **Web (`WebApplication`)** dan **Konsol (`LoginApp`)**.

## 4. Alur Kerja Sistem (*System Workflow*)

### Bagan Alur untuk Slide
```text
[1. Login (Username + Password BCrypt)]
                 │
        ┌────────┴────────┐
        ▼                 ▼
  [Role: PETUGAS]    [Role: ADMIN]
        │                 │
        ├─► Cari / Tambah Nasabah (status AKTIF)
        ├─► Buka Rekening (Tabungan / Giro / Deposito)
        ├─► Proses Transaksi (Setor / Tarik / Transfer / Cair / Pindah Dana)
        └─► Kirim Laporan Kendala ──────────► [Tinjau & Tindak Lanjuti Laporan]
                                             ├─► Bekukan / Aktifkan / Hapus Nasabah
                                             ├─► Proses Bunga & Administrasi
                                             └─► Ringkasan Bank & Ekspor CSV
        │                 │
        └────────┬────────┘
                 ▼
[Service Layer + Validasi OOP (Model)]
                 │
                 ▼
[UnitOfWork (Database Transaction Atomik)]
   ├─ Berhasil ─► Update Saldo/Status + Catat Riwayat (BERHASIL) ─► Commit MySQL
   └─ Gagal    ─► Rollback Perubahan Saldo + Catat Riwayat (GAGAL)
```

### Poin Langkah Alur Kerja
1. **Autentikasi:** Pengguna masuk lewat `/login`. Sistem mencocokkan password menggunakan **BCrypt** dan menyimpan peran (`ADMIN` / `PETUGAS`) pada sesi.
2. **Permintaan via Controller:** Controller Spring Boot menerima input dari halaman web (Thymeleaf), memeriksa hak akses peran (`WebAkses`), lalu meneruskan ke **Service Layer**.
3. **Validasi Aturan OOP di Model:** Service memanggil objek model (`Nasabah`, `Tabungan`, `Giro`, `Deposito`) untuk memvalidasi aturan bisnis (misalnya status `AKTIF`, saldo minimum, limit transaksi, atau jatuh tempo deposito).
4. **Eksekusi Atomik (`UnitOfWork` + JDBC Repository):**
   - Jika valid: perubahan saldo/status dan pencatatan riwayat transaksi dijalankan dalam **satu transaksi database** lalu di-`commit` ke MySQL.
   - Jika gagal: perubahan dibatalkan (`rollback`), memori dipulihkan, dan kejadian tetap dicatat sebagai transaksi berstatus **`GAGAL`** untuk kebutuhan audit.

## 5. Struktur Program (Arsitektur Berlapis)

### Bagan Struktur Paket untuk Slide
```text
BankSystem/
├── src/com/banksystem/
│   ├── WebApplication.java & LoginApp.java   (Entry point Web & Konsol)
│   ├── config/     -> AppConfig.java          (Konfigurasi bean Spring)
│   ├── web/        -> *Controller, SesiUser, WebAkses  (Lapisan Web/HTTP)
│   ├── view/       -> DashboardAdmin, DashboardPetugas (Lapisan Tampilan Konsol)
│   ├── service/    -> Auth, Nasabah, Rekening, Transaksi, Laporan*Service (Logika Bisnis)
│   ├── Interface/  -> Transaksiable, Bungaable          (Kontrak Perilaku)
│   ├── model/      -> Rekening, Tabungan, Giro, Deposito, Nasabah, Transaksi, User, LaporanPetugas
│   ├── repository/ -> *Repository + jdbc/Jdbc*Repository (Abstraksi & Query SQL)
│   ├── db/         -> DbConfig, UnitOfWork              (Koneksi & Transaksi Atomik)
│   └── util/       -> FormatUang                        (Helper format Rupiah)
└── src/main/resources/
    ├── templates/  -> Halaman Thymeleaf (login, dashboard, nasabah, rekening, transaksi, laporan)
    └── static/     -> style.css & gambar/
```

### Tabel Lapisan Arsitektur
| Lapisan | Paket | Peran Utama |
| :--- | :--- | :--- |
| **Presentation (Web & Konsol)** | `web`, `view`, `resources/templates` | Menerima input pengguna, validasi sesi/role (`WebAkses`), dan menampilkan UI (Thymeleaf / CLI). |
| **Business Logic** | `service` | Mengatur alur transaksi, validasi bisnis, perhitungan laporan, dan hashing password (`PasswordUtil`). |
| **Domain / OOP Core** | `model`, `Interface` | Merepresentasikan entitas bank dan aturan produk (`Rekening`, `Tabungan`, `Giro`, `Deposito`, `Nasabah`). |
| **Data Access** | `repository`, `repository.jdbc`, `db` | Memisahkan kontrak data (`*Repository`) dari query MySQL (`Jdbc*Repository`) dan mengelola transaksi atomik (`UnitOfWork`). |

## 6. Penerapan 4 Pilar OOP

### Diagram Hierarki Kelas (`Rekening`)
```text
  «interface» Transaksiable        «interface» Bungaable
     + setor(nominal)                 + hitungBunga()
     + tarik(nominal)
             ▲                                ▲
             └──────────────┬─────────────────┘
                            │ implements
                 «abstract» Rekening
                 - nomorRekening, saldo, status, nasabah
                 + setor(), kirimSaldo(), terimaSaldo()
                 + bekukan(), aktifkanRekening(), tutup()
                 # tarik() [abstract], hitungBunga() [abstract]
                            ▲
        ┌───────────────────┼───────────────────┐
        │                   │                   │
    Tabungan              Giro               Deposito
  - saldoMinimum      - limitTransaksi     - nominalDeposito, tenor
  + tarik()           + tarik()            + tarik() [ditolak]
  + hitungBunga()     + hitungBunga()      + setor() [ditolak]
                                           + hitungBunga(), cairkan()
```

---

### 6.1 Encapsulation (Enkapsulasi)

#### Poin Ringkas untuk Slide
- **Konsep:** Membungkus data dan perilaku dalam satu kelas, menyembunyikan atribut internal dengan `private`, dan mengontrol akses lewat *getter/setter* atau *method* bervalidasi.
- **Penerapan di BankSystem:**
  - `Rekening.java`: `saldo`, `status`, `nomorRekening`, `nasabah` bersifat `private`; perubahan saldo dijaga `setSaldo()`, `pastikanAktif()`, dan `tutup()` (wajib saldo `0`).
  - `Nasabah.java`: `email` divalidasi dengan regex `EMAIL_PATTERN`, `nama` dan `nik` tidak boleh kosong.
  - `User.java`: `password` selalu di-hash (`PasswordUtil.hash()`) saat dibuat atau diubah.
  - `Deposito.java`: validasi minimal deposito Rp1.000.000 dan tenor > 0 bulan.
  - `Transaksi.java` & `LaporanPetugas.java`: seluruh atribut `private` dengan validasi constructor dan akses melalui getter/setter.

#### Cuplikan Kode untuk Slide
```java
// Rekening.java
private BigDecimal saldo;
private StatusRekening status;

public void setSaldo(BigDecimal saldo) {
    if (saldo == null || saldo.compareTo(BigDecimal.ZERO) < 0) {
        throw new IllegalArgumentException("Saldo tidak valid!");
    }
    this.saldo = saldo;
}

public void tutup() {
    if (saldo.compareTo(BigDecimal.ZERO) != 0) {
        throw new IllegalStateException("Saldo harus 0 sebelum rekening ditutup!");
    }
    status = StatusRekening.DITUTUP;
}

### 6.2 Inheritance (Pewarisan)

#### Poin Ringkas untuk Slide
- **Konsep:** Kelas anak (*subclass*) mewarisi atribut dan *method* umum dari kelas induk (*superclass*) menggunakan `extends` untuk menghindari duplikasi kode.
- **Penerapan di BankSystem:**
  - **Superclass:** `Rekening` (menyimpan `nomorRekening`, `saldo`, `status`, `nasabah`, serta method `setor()`, `kirimSaldo()`, `terimaSaldo()`, `bekukan()`, `tutup()`).
  - **Subclass (`extends Rekening`):**
    1. `Tabungan` → menambah `saldoMinimum` (Rp50.000), `sukuBunga` (2%), `biayaAdministrasi`, dan `potongAdministrasi()`.
    2. `Giro` → menambah `limitTransaksi` (Rp50.000.000), `biayaAdministrasi`, dan `pembayaran()`.
    3. `Deposito` → menambah `nominalDeposito`, `tenor`, `tanggalJatuhTempo`, dan `cairkan()`.

#### Cuplikan Kode untuk Slide
```java
// Tabungan.java, Giro.java, Deposito.java mewarisi Rekening
public class Tabungan extends Rekening {
    private BigDecimal saldoMinimum;

    public Tabungan(String nomorRekening, BigDecimal saldoAwal, Nasabah nasabah) {
        super(nomorRekening, saldoAwal, nasabah);
        this.saldoMinimum = new BigDecimal("50000");
        this.sukuBunga = new BigDecimal("0.02");
        this.biayaAdministrasi = new BigDecimal("5000");
    }
}

### 6.3 Polymorphism (Polimorfisme)

#### Poin Ringkas untuk Slide
- **Konsep:** Satu nama *method* atau tipe referensi induk dapat memiliki banyak bentuk perilaku sesuai objek aslinya.
- **Penerapan di BankSystem:**
  1. **Method Overriding (*Runtime Polymorphism*):**
     - `tarik(nominal)` berbeda di tiap subclass:
       - `Tabungan`: cek `saldoMinimum` (Rp50.000).
       - `Giro`: cek `limitTransaksi` (Rp50.000.000).
       - `Deposito`: menolak penarikan biasa (`return false`).
     - `hitungBunga()`, `setor()`, `terimaSaldo()`, `bolehTransfer()`, `danaYangDipindahkan()`, dan `persiapkanPemindahan()` di-override sesuai karakter produk (`Deposito` menolak `setor()` biasa dan menyertakan bunga saat pemindahan dana beku).
     - `TransaksiService` cukup menerima parameter bertipe `Rekening`, lalu memanggil `rekening.tarik(nominal)`, `rekening.setor(nominal)`, dan `sumber.pindahkanDanaBekuKe(tujuan)`.
  2. **Method Overloading (*Compile-time Polymorphism*):**
     - `Deposito.cairkan()`, `cairkan(LocalDate)`, `cairkan(LocalDate, boolean)`.
     - `TransaksiService.transfer(...)` (dengan/tanpa catatan) & `cairkanDeposito(...)` (dengan/tanpa tanggal simulasi).
     - `Transaksi` memiliki 2 constructor (*overloading*) untuk transaksi baru vs pemuatan dari database.

#### Cuplikan Kode untuk Slide
```java
// Di Tabungan.java: cek saldoMinimum
// Di Giro.java: cek limitTransaksi
// Di Deposito.java: tolak tarik biasa
@Override
public boolean tarik(BigDecimal nominal) {
    System.out.println("Deposito tidak dapat ditarik melalui penarikan biasa!");
    return false;
}

// Di TransaksiService.java: dipanggil lewat tipe induk Rekening
boolean berhasil = rekening.tarik(nominal);


### 6.4 Abstraction (Abstraksi)

#### Poin Ringkas untuk Slide
- **Konsep:** Menyederhanakan kompleksitas sistem dengan mendefinisikan kontrak/kerangka perilaku tanpa memaparkan detail implementasinya.
- **Penerapan di BankSystem:**
  1. **Interface Perilaku (`Interface/`):**
     - `Transaksiable`: mendefinisikan kontrak `setor(BigDecimal)` dan `tarik(BigDecimal)`.
     - `Bungaable`: mendefinisikan kontrak `hitungBunga()`.
  2. **Abstract Class (`Rekening`):**
     - Mengimplementasikan `Transaksiable` & `Bungaable`, serta mendeklarasikan `abstract boolean tarik(...)` dan `abstract BigDecimal hitungBunga()` yang wajib diisi oleh subclass.
  3. **Abstraksi Lapisan Data (*Repository Pattern*):**
     - Interface `*Repository` (`RekeningRepository`, `NasabahRepository`, `TransaksiRepository`, `UserRepository`, `LaporanPetugasRepository`) memisahkan kontrak penyimpanan data dari implementasi query SQL di `Jdbc*Repository`.

#### Cuplikan Kode untuk Slide
```java
// Transaksiable.java & Bungaable.java
public interface Transaksiable {
    void setor(BigDecimal nominal);
    boolean tarik(BigDecimal nominal);
}

// Rekening.java
public abstract class Rekening implements Transaksiable, Bungaable {
    @Override
    public abstract boolean tarik(BigDecimal nominal);

    @Override
    public abstract BigDecimal hitungBunga();
}


## 7. Konsep Pendukung OOP yang Digunakan

### Poin Ringkas untuk Slide
1. **Relasi Antar Objek (*Association / Has-A Relationship*):**
   - Setiap objek `Rekening` menyimpan referensi ke objek `Nasabah` (`private Nasabah nasabah`), sehingga kepemilikan rekening dimodelkan secara alami (*Rekening memiliki Nasabah*).
2. ***Type-Safe Enum*:**
   - `StatusNasabah`, `StatusRekening` (`AKTIF`, `DIBEKUKAN`, `DITUTUP`), dan `KategoriLaporan` (lengkap dengan atribut `label` & method `dari()`).
   - Mencegah salah ketik status/kategori dan menjaga konsistensi nilai di seluruh sistem.
3. ***Constructor Validation & Static Factory Method*:**
   - Constructor pada `Nasabah`, `Rekening`, `Deposito`, dan `LaporanPetugas` langsung memvalidasi input saat objek dibuat.
   - *Static factory method* seperti `Nasabah.dariDatabase(...)`, `User.dariDatabase(...)`, `SesiUser.dari(...)`, dan `UnitOfWork.mulai()` memisahkan konstruksi objek dari database/sesi.
4. ***Dependency Injection & Loose Coupling* (`AppConfig`):**
   - Controller dan Service menerima dependensi (`*Repository`, `*Service`) melalui *constructor injection* yang dirangkai di `AppConfig` (`@Configuration`), sehingga mudah diuji baik dalam mode memori maupun database MySQL.
5. ***Design Pattern* (`Repository` & `Unit of Work`):**
   - **Repository Pattern:** memisahkan kontrak data (`*Repository`) dari query JDBC (`Jdbc*Repository`).
   - **Unit of Work (`UnitOfWork implements AutoCloseable`):** mendukung `try-with-resources` agar `commit` saldo dan riwayat berjalan atomik, serta otomatis `rollback()` jika gagal.
6. ***Exception Handling* & *Utility Class*:**
   - Validasi aturan bisnis memakai `IllegalArgumentException` dan `IllegalStateException`.
   - Kelas utilitas (`DbConfig`, `PasswordUtil`, `FormatUang`, `WebAkses`) menjaga fungsi pembantu tetap terpusat dan rapi.

### Narasi Lisan (*Speaker Notes*)
> *"Selain empat pilar utama OOP, proyek BankSystem juga menerapkan beberapa konsep pendukung agar arsitekturnya kuat dan siap pakai di lingkungan produksi.*
>
> *Pertama, relasi objek (*association*) antara `Rekening` dan `Nasabah`, serta penggunaan `enum` seperti `StatusRekening`, `StatusNasabah`, dan `KategoriLaporan` supaya status data selalu aman dan tidak bergantung pada teks bebas.*
>
> *Kedua, kami menerapkan validasi di constructor serta static factory method seperti `dariDatabase()` dan `UnitOfWork.mulai()` untuk memisahkan pembuatan objek baru dan pemuatan data dari MySQL.*
>
> *Ketiga, melalui `AppConfig`, seluruh service dan repository dihubungkan dengan **Dependency Injection**. Dipadukan dengan **Repository Pattern** dan **Unit of Work** yang mengimplementasikan `AutoCloseable`, sistem ini memiliki ketergantungan antar lapisan yang longgar dan menjamin setiap perubahan saldo bersifat atomik—berhasil bersama atau rollback otomatis bila terjadi error."*

---

## 8. Kesimpulan

### Poin Ringkas untuk Slide
- **OOP Terbukti Efektif untuk Sistem Perbankan:** Empat pilar OOP (**Encapsulation, Inheritance, Polymorphism, Abstraction**) membuat logika `Tabungan`, `Giro`, dan `Deposito` terstruktur, aman, serta mudah dikembangkan tanpa duplikasi kode.
- **Arsitektur Modular & Terintegrasi:** Pemisahan lapisan `model` – `service` – `repository` – `web/view` memungkinkan logika bisnis yang sama berjalan di aplikasi **Web (Spring Boot + Thymeleaf)** maupun **Konsol**, dengan penyimpanan persisten di **MySQL**.
- **Aman & Andal dalam Operasional:** Kontrol akses **Petugas vs Admin**, hashing password **BCrypt**, pencatatan transaksi gagal, dan transaksi atomik `UnitOfWork` menjaga keakuratan saldo serta jejak audit bank.
- **Pengembangan Selanjutnya:** Penambahan notifikasi *real-time*, penjadwalan bunga otomatis bulanan (*scheduler*), dan perluasan pengujian otomatis berbasis JUnit.

### Narasi Lisan (*Speaker Notes*)
> *"Sebagai kesimpulan, proyek **BankSystem (Bank Karma)** berhasil memodelkan sistem operasional perbankan secara utuh dengan berlandaskan empat pilar OOP dan konsep pendukungnya.*
>
> *Dengan **Encapsulation**, data nasabah, saldo, dan password terjaga keamanannya; dengan **Inheritance** dan **Abstraction**, seluruh jenis rekening memiliki struktur dan kontrak yang seragam; dan dengan **Polymorphism**, setiap jenis rekening—Tabungan, Giro, maupun Deposito—dapat menjalankan aturan transaksinya masing-masing secara fleksibel.*
>
> *Ditambah arsitektur berlapis yang terhubung ke antarmuka web Spring Boot, Thymeleaf, dan database MySQL lewat `UnitOfWork`, sistem ini tidak hanya memenuhi konsep akademis OOP, tetapi juga mampu menangani alur operasional nyata antara Petugas dan Admin secara aman, konsisten, dan teraudit. Sekian presentasi dari kami, terima kasih."*
