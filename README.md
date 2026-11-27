# Bank System

Aplikasi sistem bank sederhana yang bisa dijalankan dalam dua mode: **website**
(**Spring Boot 4 + Thymeleaf**, alamat `http://localhost:8080`) dan **Java Console**
(versi lama). Keduanya memakai database permanen **MySQL/MariaDB** yang sama.

Nilai uang menggunakan `BigDecimal`, arsitekturnya dipisah menjadi layer `model`,
`service`, `repository`, `view` (console), dan `web` (controller + template), serta
memakai status rekening/nasabah untuk alur pembekuan dana dan penutupan.

## Daftar Isi

- [Ringkasan](#ringkasan)
- [Fitur](#fitur)
- [Akun Default](#akun-default)
- [Menyiapkan Database](#menyiapkan-database)
- [Struktur Proyek](#struktur-proyek)
- [Cara Kompilasi & Menjalankan](#cara-kompilasi--menjalankan)
  - [Versi Website](#versi-website)
- [Aturan Status & Pembekuan Dana](#aturan-status--pembekuan-dana)
- [Aturan Bisnis](#aturan-bisnis)
- [Pengujian](#pengujian)
- [Catatan Keamanan](#catatan-keamanan)

## Ringkasan

Program mensimulasikan operasional bank: pengelolaan nasabah, pembukaan rekening
(Tabungan, Giro, Deposito), transaksi setoran/penarikan/transfer, pencairan deposito
dengan tanggal simulasi, pemindahan dana beku, bunga & biaya administrasi, riwayat
transaksi (termasuk transaksi gagal), dan laporan bank. Akses dibedakan menjadi dua
role: **ADMIN** dan **PETUGAS**.

Data nasabah, rekening, transaksi, dan pengguna tersimpan di database sehingga tidak
lagi reset setiap aplikasi dijalankan. Operasi yang mengubah saldo sekaligus mencatat
riwayat dijalankan dalam satu transaksi database (`UnitOfWork`): semua berhasil bersamaan
atau semua dibatalkan.

## Fitur

### Admin
- Kelola data nasabah: tambah, cari, ubah, **bekukan**, aktifkan kembali,
  **tutup/arsipkan**, dan hapus permanen (hanya untuk nasabah `DITUTUP`).
- Kelola rekening: tampilkan semua, cari, rekening per nasabah, total saldo,
  dan proses bunga/administrasi.
- Lihat seluruh riwayat transaksi dan laporan keseluruhan bank.
- Kelola pengguna: tambah, ubah, ubah status, hapus.
- Akun admin utama (`U001`) dilindungi: tidak boleh diubah, dinonaktifkan, atau dihapus.

### Petugas
- Cari/tambah/tampilkan/ubah data nasabah.
- Tutup/arsipkan nasabah.
- Buka rekening Tabungan, Giro, atau Deposito.
- Proses setoran, penarikan, transfer antar rekening.
- Cairkan deposito dengan simulasi tanggal (`YYYY-MM-DD`).
- **Pindahkan dana beku** ke rekening Tabungan/Giro yang aktif.
- Proses bunga & biaya administrasi.
- Lihat riwayat transaksi.

### Rekening
- **Tabungan**: saldo minimum, bunga, biaya administrasi.
- **Giro**: limit transaksi, bunga, biaya administrasi, method pembayaran.
- **Deposito**: minimal pokok, tenor, bunga, jatuh tempo, pencairan,
  dan penolakan setoran/transfer biasa agar dana tidak hilang.

## Akun Default

| Username  | Password     | Role    | ID     |
|-----------|--------------|---------|--------|
| `admin`   | `admin123`   | ADMIN   | `U001` |
| `petugas` | `petugas123` | PETUGAS | `U002` |

Akun dibuat otomatis oleh aplikasi saat tabel `users` masih kosong. Password disimpan
sebagai hash **BCrypt** dengan salt unik per pengguna, bukan plaintext/SHA-256.
Saat dijalankan di console asli, input password di-mask; bila input dipipe, fallback
ke Scanner biasa. Username dibandingkan secara case-insensitive.

Pada versi website, login memakai **HTTP session** (cookie). Password tidak pernah
dikirim kembali ke browser dan hash BCrypt tidak ditampilkan di halaman pengguna.

## Menyiapkan Database

### 1. Pastikan MySQL/MariaDB berjalan

Contoh XAMPP di Windows:

```powershell
& 'C:\xampp\mysql\bin\mysql.exe' -u root -e "SELECT VERSION();"
```

### 2. Buat database dan tabel

Dari folder `BankSystem`:

```powershell
& 'C:\xampp\mysql\bin\mysql.exe' -u root -e "source database/schema.sql"
```

Schema membuat database `banksystem` dan empat tabel:

| Tabel       | Isi |
|-------------|-----|
| `users`     | Akun login, `password_hash` BCrypt, role, status |
| `nasabah`   | Data nasabah + status + tanggal/keterangan penutupan |
| `rekening`  | Tabungan/Giro/Deposito, saldo `DECIMAL(19,2)`, status, `version` |
| `transaksi` | Riwayat berhasil **dan** gagal, relasi sumber/tujuan, user |

### 3. Konfigurasi koneksi

File `config/db.properties`:

```properties
db.url=jdbc:mysql://localhost:3306/banksystem?useUnicode=true&characterEncoding=UTF-8&serverTimezone=Asia/Jakarta&allowPublicKeyRetrieval=true&useSSL=false
db.user=root
db.password=
db.driver=com.mysql.cj.jdbc.Driver
```

Nilai dapat ditimpa lewat system property tanpa mengubah file, misalnya:

```powershell
java -Ddb.url=jdbc:mysql://localhost:3306/banksystem -Ddb.user=root -Ddb.password=rahasia -cp "out;lib\*" com.banksystem.LoginApp
```

### 4. ID otomatis

- ID database (`BIGINT AUTO_INCREMENT`) menjadi sumber nomor rekening: `100000 + id`.
- ID transaksi diturunkan dari primary key: `TRX0001`, `TRX0002`, ...
- ID nasabah (`N001`, dll.) dan ID user (`U001`, dll.) tetap diinput manual, tetapi
  dibuat `UNIQUE` di database agar tidak duplikat.

## Struktur Proyek

```text
BankSystem/
├── README.md
├── .gitignore
├── pom.xml                          # Maven + Spring Boot 4.2.0
├── config/
│   └── db.properties                # URL/user/password MySQL (dipakai web & console)
├── database/
│   └── schema.sql                   # DDL MySQL/MariaDB
├── lib/                             # jar lokal untuk kompilasi tanpa Maven
│   ├── mysql-connector-j-8.4.0.jar
│   ├── jbcrypt-0.4.jar
│   └── h2-2.2.224.jar
├── src/com/banksystem/
│   ├── Main.java                    # demo objek dasar
│   ├── LoginApp.java                # entry point console + wiring repository/service
│   ├── WebApplication.java          # entry point website (Spring Boot)
│   ├── Test*.java                   # program pengujian manual
│   ├── config/
│   │   └── AppConfig.java           # bean DataSource + repository + service
│   ├── web/
│   │   ├── AuthController.java      # login, logout, session, dashboard
│   │   ├── WebAkses.java            # pemeriksaan login & role
│   │   ├── SesiUser.java            # data user di session (tanpa hash)
│   │   ├── NasabahController.java
│   │   ├── RekeningController.java
│   │   ├── TransaksiController.java
│   │   ├── LaporanController.java
│   │   └── UserController.java
│   ├── Interface/
│   │   ├── Bungaable.java           # kontrak hitungBunga()
│   │   └── Transaksiable.java       # kontrak setor() & tarik()
│   ├── db/
│   │   ├── DbConfig.java            # pembaca config + koneksi
│   │   └── UnitOfWork.java          # commit/rollback transaksi DB
│   ├── repository/
│   │   ├── NasabahRepository.java
│   │   ├── RekeningRepository.java
│   │   ├── TransaksiRepository.java
│   │   ├── UserRepository.java
│   │   └── jdbc/                    # implementasi JDBC MySQL
│   ├── model/
│   │   ├── Nasabah.java
│   │   ├── User.java
│   │   ├── Rekening.java            # abstract class
│   │   ├── Tabungan.java
│   │   ├── Giro.java
│   │   ├── Deposito.java
│   │   ├── Transaksi.java
│   │   ├── StatusRekening.java      # AKTIF / DIBEKUKAN / DITUTUP
│   │   └── StatusNasabah.java       # AKTIF / DIBEKUKAN / DITUTUP
│   ├── service/
│   │   ├── AuthService.java
│   │   ├── NasabahService.java
│   │   ├── RekeningService.java
│   │   ├── TransaksiService.java
│   │   ├── LaporanService.java
│   │   └── PasswordUtil.java        # BCrypt
│   └── view/
│       ├── DashboardAdmin.java
│       └── DashboardPetugas.java
├── src/main/resources/
│   ├── application.properties       # port 8080, Thymeleaf cache off
│   ├── static/css/style.css
│   └── templates/                   # login, dashboard, nasabah, rekening,
│       └── fragments/frag.html      #   transaksi, laporan, user
├── out/                             # hasil kompilasi javac (diabaikan git)
└── target/                          # hasil Maven (diabaikan git)
```

## Cara Kompilasi & Menjalankan

### Versi Website

Pastikan MySQL/XAMPP berjalan, lalu dari folder `BankSystem`:

```powershell
mvn clean package
java -jar target\BankSystem-1.0.0.jar
```

Atau tanpa build jar:

```powershell
mvn spring-boot:run
```

Buka browser di **http://localhost:8080/login** lalu login dengan
`admin / admin123` atau `petugas / petugas123`.

Halaman yang tersedia:

| URL | Isi |
|-----|-----|
| `/dashboard` | Beranda sesuai role |
| `/nasabah` | Tambah/ubah/detail, bekukan, aktifkan, tutup, hapus permanen |
| `/rekening` | Buka rekening, detail, setor, tarik, transfer, cair deposito, pindah dana beku, bunga |
| `/transaksi` | Riwayat transaksi berhasil dan gagal |
| `/laporan` | Ringkasan nasabah, rekening, saldo, dan transaksi |
| `/user` | Kelola pengguna (khusus ADMIN) |

> Semua perubahan lewat web langsung masuk ke MySQL dan tetap ada setelah aplikasi
> dimatikan/dinyalakan ulang. Console dan website memakai database yang sama.

### Opsi A — Maven (console)

```powershell
mvn clean compile
mvn exec:java '-Dexec.mainClass=com.banksystem.LoginApp'
```

> Di PowerShell, argumen `-Dexec.mainClass=...` perlu dibungkus tanda kutip.

Kompilasi + surefire:

```powershell
mvn clean test
```

Program `Test*.java` bukan JUnit, jadi `mvn test` tidak menjalankannya. Jalankan
satu per satu dengan exec plugin, misalnya:

```powershell
mvn exec:java '-Dexec.mainClass=com.banksystem.TestTransaksi'
mvn exec:java '-Dexec.mainClass=com.banksystem.TestLaporan'
```

### Opsi B — Tanpa Maven, console saja (jar di folder `lib`)

Source website butuh dependency Spring yang diunduh Maven, jadi untuk kompilasi
manual kita kecualikan folder `web`, `config`, dan `WebApplication.java`:

```powershell
$files = (Get-ChildItem -Recurse -Filter *.java src | Where-Object {
    $_.FullName -notmatch '\\web\\|\\config\\|WebApplication\.java'
}).FullName
javac -encoding UTF-8 -cp "lib\*" -d out $files
java -cp "out;lib\*" com.banksystem.LoginApp
```

Demo objek dasar (bukan aplikasi utama):

```powershell
java -cp "out;lib\*" com.banksystem.Main
```

Untuk menjalankan **website**, tetap gunakan Maven (Opsi A / Versi Website).

> Program pengujian `Test*.java` sengaja memakai konstruktor service tanpa repository,
> sehingga berjalan in-memory dan tidak mengubah data MySQL.

## Aturan Status & Pembekuan Dana

### Status Rekening

| Status | Arti | Transaksi biasa |
|--------|------|-----------------|
| `AKTIF` | Rekening normal | Diizinkan |
| `DIBEKUKAN` | Dana masih tercatat, transaksi nasabah dikunci | Ditolak |
| `DITUTUP` | Saldo sudah `0`, rekening tidak aktif lagi | Ditolak |

### Status Nasabah

| Status | Arti |
|--------|------|
| `AKTIF` | Nasabah normal |
| `DIBEKUKAN` | Nasabah sedang dalam proses pemindahan dana |
| `DITUTUP` | Nasabah diarsipkan, riwayat tetap tersimpan |

### Matriks Operasi

| Operasi | `AKTIF` | `DIBEKUKAN` | `DITUTUP` |
|---------|---------|-------------|-----------|
| Setor / tarik / transfer biasa | ✅ | ❌ | ❌ |
| Cairkan deposito biasa | ✅ | ❌ (lewat jalur beku) | ❌ |
| **Pindahkan dana beku** (admin/petugas) | ❌ | ✅ | ❌ |
| Tutup/arsipkan nasabah | ✅* | ✅* | ❌ |

\* Hanya jika semua rekening sudah `DITUTUP` dengan saldo `0`.

### Alur Penutupan Nasabah

1. Admin: `bekukanNasabah(nik)` — nasabah dan seluruh rekeningnya menjadi
   `DIBEKUKAN`. Dana masih utuh dan tetap dihitung dalam laporan sebagai "Saldo Beku".
2. Petugas: `pindahkanDanaBeku(sumber, tujuan)` — prosedur administratif yang
   sengaja melewati pengecekan `AKTIF` pada rekening sumber, tetapi wajib dicatat
   sebagai transaksi `PEMINDAHAN DANA BEKU`. Tujuan harus Tabungan/Giro yang `AKTIF`.
   Untuk Deposito, pokok **dan** bunga ikut dipindahkan.
3. Rekening sumber otomatis menjadi `DITUTUP` dengan saldo `0`.
4. Admin/Petugas: `tutupNasabah(nik, keterangan)` — nasabah menjadi `DITUTUP`,
   disimpan `tanggalDitutup` dan `keteranganPenutupan`.
5. `hapusNasabah()` (menu lama) kini berarti arsip, bukan `DELETE`.
   `hapusNasabahPermanen()` baru tersedia jika nasabah sudah `DITUTUP`.

### Kenapa Tidak Langsung Hapus Permanen

`Transaksi` menyimpan nomor rekening pada keterangan, bukan referensi nasabah.
Di database, `rekening.nasabah_id` memiliki foreign key ke `nasabah.id_nasabah`.
Menghapus nasabah sembarangan membuat rekening yatim atau gagal karena constraint.
Karena itu alur utama memakai arsip/status `DITUTUP` plus riwayat. Penghapusan permanen
terakhir menghapus rekening terkait dan nasabah dalam satu transaksi.

## Aturan Bisnis

- Nominal setoran, penarikan, dan transfer harus lebih dari `0`.
- Transfer tidak boleh ke rekening yang sama; saldo pengirim harus mencukupi.
- Data nasabah wajib memiliki ID, NIK, dan nama; email harus berformat
  `nama@domain.ekstensi` (contoh: `rahmat@gmail.com`).
- Rekening hanya bisa dibuka untuk nasabah `AKTIF`.
- **Tabungan**: saldo minimum `Rp50.000`, bunga `2%`/tahun (dibagi 12), biaya admin `Rp5.000`.
- **Giro**: limit transaksi `Rp50.000.000`, bunga `0,5%`/tahun (dibagi 12), biaya admin `Rp10.000`.
- **Deposito**: minimal `Rp1.000.000`, tenor lebih dari `0` bulan, bunga `6%`/tahun.
  Bunga = `pokok × 6% × tenor ÷ 12`. Penarikan biasa dan setoran/transfer ke deposito
  ditolak. Pencairan dilakukan setelah jatuh tempo ke rekening Tabungan atau Giro.
- Tanggal simulasi pencairan menggunakan format `YYYY-MM-DD`.
- Saat deposito dicairkan/dipindahkan, saldonya menjadi `0` agar laporan tidak
  menghitung pokok dua kali.
- Transaksi gagal tetap dicatat dengan status `GAGAL` dan tidak masuk hitungan
  "transaksi berhasil" pada laporan.
- Laporan menampilkan jumlah nasabah aktif/dibekukan/ditutup secara terpisah,
  penerimaan dan pengeluaran per jenis, serta saldo yang sedang dibekukan agar
  transfer masuk/keluar tidak dihitung dua kali.
- Setiap perubahan saldo + riwayat transaksi bersifat atomik. Jika salah satu gagal,
  `UnitOfWork` melakukan rollback dan cache aplikasi disamakan lagi dengan database.

## Pengujian

| Program | Yang diuji |
|---------|-----------|
| `TestRekening` | Pembukaan Tabungan, Giro, Deposito |
| `TestTransaksi` | Setoran & penarikan |
| `TestTransfer` | Transfer antar Tabungan |
| `TestDeposito` | Perhitungan bunga deposito |
| `TestPencairanDeposito` | Pencairan dengan tanggal simulasi, status akhir `DITUTUP` |
| `TestLaporan` | Laporan keseluruhan bank |

Contoh (tanpa Maven):

```powershell
java -cp "out;lib\*" com.banksystem.TestTransaksi
java -cp "out;lib\*" com.banksystem.TestPencairanDeposito
java -cp "out;lib\*" com.banksystem.TestLaporan
```

## Catatan Keamanan

- Password di-hash dengan **BCrypt** (`$2a$10$...`) dan salt unik per pengguna.
  Jangan pernah menyimpan password plaintext di database.
- `config/db.properties` berisi kredensial lokal. Untuk lingkungan lain, gunakan
  system property `-Ddb.user=... -Ddb.password=...` atau file konfigurasi yang
  tidak ikut di-commit.
- `System.console()` dipakai untuk masking password bila tersedia.
- Seluruh validasi penting (status, nominal, saldo, kepemilikan rekening) berada di
  layer service/model, bukan hanya di tampilan.
- Query JDBC memakai `PreparedStatement` untuk mencegah SQL injection.
