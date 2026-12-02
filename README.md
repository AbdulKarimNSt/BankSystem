# Bank Karma

Sistem operasional bank untuk **staf** (bukan untuk nasabah). Dipakai oleh dua role:
**ADMIN** (mengawasi dan mengatur) dan **PETUGAS** (mengerjakan transaksi di loket).

Bisa dijalankan sebagai **website** (**Spring Boot 4 + Thymeleaf**, `http://localhost:8080`)
atau **Java Console** (versi lama). Keduanya memakai database **MySQL/MariaDB** yang sama.

Proyek ini dibuat untuk menerapkan **4 pilar OOP** (abstraction, inheritance,
polymorphism, encapsulation) dengan Java. Nilai uang memakai `BigDecimal`. Arsitekturnya
dipisah menjadi layer `model`, `service`, `repository`, `view` (console), dan `web`
(controller + template).

> **Catatan status.** Dokumen ini memuat fitur yang **sudah ada** dan yang **direncanakan**.
> Item bertanda **(rencana)** belum ada di kode. Nama folder `BankSystem` dan package
> `com.banksystem` tidak diubah agar tidak merusak build, hanya nama tampilan yang
> menjadi **Bank Karma**.

## Daftar Isi

- [Ringkasan](#ringkasan)
- [Peran dan Hak Akses](#peran-dan-hak-akses)
- [Fitur](#fitur)
- [Penerapan 4 Pilar OOP](#penerapan-4-pilar-oop)
- [Desain Antarmuka](#desain-antarmuka)
- [Akun Default](#akun-default)
- [Menyiapkan Database](#menyiapkan-database)
- [Struktur Proyek](#struktur-proyek)
- [Cara Kompilasi & Menjalankan](#cara-kompilasi--menjalankan)
- [Aturan Status & Pembekuan Dana](#aturan-status--pembekuan-dana)
- [Aturan Bisnis](#aturan-bisnis)
- [Audit Log](#audit-log-rencana)
- [Proteksi Akses di Sisi Server](#proteksi-akses-di-sisi-server)
- [Pengujian](#pengujian)
- [Catatan Keamanan](#catatan-keamanan)

## Ringkasan

Bank Karma mensimulasikan operasional bank: pengelolaan nasabah, pembukaan rekening
(Tabungan, Giro, Deposito), setoran, penarikan, transfer, pencairan deposito dengan
tanggal simulasi, pemindahan dana beku, bunga dan biaya administrasi, riwayat transaksi
(termasuk yang gagal), dan laporan bank.

Prinsip pembagian kerja:

> **Admin mengawasi dan mengatur. Petugas mengerjakan transaksi.**
> Admin tidak menyentuh uang nasabah secara langsung (tidak ada setor, tarik, transfer,
> pencairan, atau pemindahan dana beku di sisi Admin).

Data tersimpan di database sehingga tidak reset saat aplikasi dimatikan. Operasi yang
mengubah saldo sekaligus mencatat riwayat berjalan dalam satu transaksi database
(`UnitOfWork`): semua berhasil bersamaan atau semua dibatalkan.

## Peran dan Hak Akses

| Fitur | Admin | Petugas |
|-------|:-----:|:-------:|
| Tambah, cari, tampilkan nasabah | ✅ | ✅ |
| Ubah data nasabah | ✅ | ✅ (NIK maksimal 3 kali) |
| Koreksi NIK setelah batas 3 kali | ✅ (wajib alasan, tercatat) | ❌ |
| Bekukan dan aktifkan kembali nasabah | ✅ | ❌ |
| Tutup/arsipkan nasabah | ✅ | ✅ |
| Hapus permanen nasabah (`DITUTUP`) | ✅ | ❌ |
| Buka rekening (Tabungan, Giro, Deposito) | ❌ | ✅ |
| Setor, tarik, transfer | ❌ | ✅ |
| Cairkan deposito | ❌ | ✅ |
| Pindahkan dana beku | ❌ | ✅ |
| Atur bunga, biaya admin, saldo minimum, limit | ✅ | ❌ |
| Jalankan proses bunga dan biaya administrasi | ✅ | ❌ |
| Lihat riwayat transaksi | ✅ (semua) | ✅ |
| Laporan keseluruhan bank | ✅ | ❌ |
| Kelola pengguna | ✅ | ❌ |
| Lihat audit log | ✅ | ❌ |

Alasan desain:

- **Pemisahan tugas pada penutupan nasabah.** Satu orang tidak boleh membekukan sekaligus
  memindahkan dana. Admin membekukan, Petugas memindahkan dana.
- **Pengecualian bunga.** Proses bunga dan biaya administrasi mengubah saldo, tetapi
  dijalankan Admin sebagai proses sistem. Transaksinya bertipe `BUNGA` atau `ADMINISTRASI`
  dengan pelaku "Admin (proses sistem)", jadi tidak melanggar aturan bahwa transaksi
  nasabah dikerjakan Petugas.
- Akun admin utama (`U001`) dilindungi: tidak boleh diubah, dinonaktifkan, atau dihapus.

## Fitur

### Admin
- Kelola data nasabah: tambah, cari, ubah, **bekukan**, aktifkan kembali,
  **tutup/arsipkan**, dan hapus permanen (hanya untuk nasabah `DITUTUP`).
- **Koreksi NIK** sebagai pengecualian setelah batas 3 kali, wajib mengisi alasan **(rencana)**.
- Kelola rekening: tampilkan semua, cari, rekening per nasabah, total saldo.
- **Pengaturan bunga** dan parameter rekening (bunga, biaya admin, saldo minimum, limit) **(rencana)**.
- **Jalankan proses bunga dan biaya administrasi**.
- Lihat seluruh riwayat transaksi dan laporan keseluruhan bank.
- Kelola pengguna: tambah, ubah, ubah status, hapus.
- Lihat **audit log** **(rencana)**.

### Petugas
- Cari, tambah, tampilkan, dan ubah data nasabah (**NIK maksimal 3 kali seumur hidup nasabah**).
- Tutup/arsipkan nasabah.
- Buka rekening Tabungan, Giro, atau Deposito.
- Proses setoran, penarikan, dan transfer antar rekening.
- Cairkan deposito dengan simulasi tanggal (`YYYY-MM-DD`).
- **Pindahkan dana beku** ke rekening Tabungan/Giro yang aktif.
- Lihat riwayat transaksi.

### Rekening
- **Tabungan**: saldo minimum, bunga, biaya administrasi.
- **Giro**: limit transaksi, bunga, biaya administrasi, method pembayaran.
- **Deposito**: minimal pokok, tenor, bunga, jatuh tempo, pencairan, dan penolakan
  setoran/transfer biasa agar dana tidak hilang.

## Penerapan 4 Pilar OOP

| Pilar | Penerapan di Bank Karma |
|-------|-------------------------|
| **Abstraction** | `Rekening` adalah abstract class yang mendefinisikan kerangka rekening. Interface `Bungaable` (kontrak `hitungBunga()`) dan `Transaksiable` (kontrak `setor()` dan `tarik()`) memisahkan *apa yang dilakukan* dari *bagaimana caranya*. |
| **Inheritance** | `Tabungan`, `Giro`, dan `Deposito` mewarisi `Rekening` sehingga atribut umum (nomor, saldo, status, pemilik) tidak ditulis ulang. |
| **Polymorphism** | `hitungBunga()`, `tarik()`, dan `setor()` berperilaku berbeda per jenis rekening (Deposito menolak setoran biasa, Giro memakai limit, Tabungan menjaga saldo minimum), tetapi dipanggil lewat tipe `Rekening` yang sama di service. |
| **Encapsulation** | Field model bersifat `private`, diakses lewat getter, dan perubahan saldo hanya lewat method yang memvalidasi (nominal, status, saldo). Saldo memakai `BigDecimal`. Validasi penting ada di service/model, bukan hanya di tampilan. |

> **Usulan (belum diputuskan):** menjadikan `User` sebagai induk dengan turunan `Admin`
> dan `Petugas`, supaya inheritance dan polymorphism juga terlihat di sisi pengguna
> (misalnya `getHakAkses()` yang berbeda per role). Saat ini role berupa nilai pada `User`.

## Desain Antarmuka

Acuan gaya: aplikasi perbankan seluler (BYOND by BSI), **diadaptasi untuk desktop** karena
penggunanya staf yang bekerja di komputer dan banyak membaca tabel lebar.

### Prinsip

1. **Layout desktop**: sidebar kiri untuk navigasi, header di atas, konten di kanan.
2. **Ciri khas yang dipinjam dari acuan**: ikon menu bulat berlabel, kartu rekening dengan
   nomor yang bisa disalin, saldo yang bisa disembunyikan (ikon mata), lencana status kecil,
   dan ikon lonceng notifikasi.
3. **Hindari tampilan generik buatan AI**:
   - **Gradasi paling banyak satu**, hanya di header Petugas (lihat bawah). Admin tanpa gradasi.
   - **Kotak/kartu seperlunya.** Kartu hanya untuk dua hal: kartu rekening dan ringkasan
     angka utama. Selebihnya memakai garis pemisah tipis dan ruang kosong, bukan kotak
     dengan bayangan di setiap bagian.
   - Tabel tanpa bingkai per sel: cukup garis horizontal tipis dan baris ber-hover.
   - Satu keluarga ikon yang konsisten (garis), bukan emoji.
   - Satu font sans-serif untuk seluruh aplikasi, dengan angka bertabel (`tabular-nums`)
     agar kolom nominal rapi.

### Palet Petugas (suasana cerah, dari gambar pertama)

| Nama | Hex | Dipakai untuk |
|------|-----|---------------|
| Amalfi Tile | `#2E5AA7` | Sidebar, tombol utama, tautan, judul |
| Sea Breeze | `#86C5FF` | Item sidebar aktif, ikon bulat, fokus input, garis aksen |
| Cream Gelato | `#F8E6A0` | Pita header, penanda baris terpilih, lencana lembut |
| Citrus Zest | `#FFA62B` | **Satu** aksen: tombol aksi cepat utama dan lencana penting |

Warna turunan (bukan dari palet, disetel agar terbaca):

| Peran | Hex |
|-------|-----|
| Latar halaman | `#FFFBEA` (tint sangat muda dari Cream Gelato) |
| Teks utama | `#14264D` (Amalfi sangat gelap) |
| Teks sekunder | `#4A5C80` |
| Garis pemisah | `#E6DFC2` |

### Palet Admin (suasana tegas, dari gambar kedua)

| Nama | Hex | Dipakai untuk |
|------|-----|---------------|
| Charcoal Black | `#1C1C1C` | Sidebar, header, teks utama |
| Golden Yellow | `#F5B700` | Aksen: item aktif, tombol utama, lencana |
| Cream White | `#FFF8E6` | Latar halaman dan area konten |

Warna turunan:

| Peran | Hex |
|-------|-----|
| Teks sekunder | `#5A5648` |
| Garis pemisah | `#EADFC0` |

### Warna status (dipakai di kedua role)

Palet di atas tidak punya warna bahaya, jadi diperlukan satu set terpisah agar status
tidak bergantung pada kuning/biru saja.

| Status | Hex | Contoh |
|--------|-----|--------|
| Bahaya / gagal | `#C0392B` | Transaksi `GAGAL`, tombol hapus permanen, dialog konfirmasi |
| Berhasil | `#2E7D4F` | Transaksi `BERHASIL`, status `AKTIF` |
| Peringatan | pakai aksen role | `DIBEKUKAN`, deposito jatuh tempo |

Status selalu disertai **teks** pada lencana (bukan warna saja).

### Aturan kontras

- Teks putih hanya di atas **Amalfi Tile** atau **Charcoal Black**.
- Di atas **Citrus Zest**, **Golden Yellow**, **Sea Breeze**, dan **Cream Gelato**, pakai
  teks gelap (`#14264D` untuk Petugas, `#1C1C1C` untuk Admin). Teks putih di atas warna-warna
  itu tidak terbaca.
- Warna kuning/oranye tidak dipakai untuk teks kecil di atas latar krem.

### Tata letak

```text
┌────────────┬───────────────────────────────────────────────┐
│  Sidebar   │  Header: judul halaman · 🔔 · nama + role · keluar │
│  (logo     ├───────────────────────────────────────────────┤
│   Karma,   │                                               │
│   menu)    │  Konten                                       │
│            │                                               │
└────────────┴───────────────────────────────────────────────┘
```

Sidebar lebar tetap (~240 px), konten fleksibel. Pada layar sempit (di bawah ~900 px)
sidebar menjadi ikon saja. Tampilan seluler penuh bukan target karena pengguna adalah staf.

### Dashboard Petugas (tema Amalfi / Sea Breeze)

- **Header**: pita Cream Gelato dengan gradasi sangat halus ke latar (satu-satunya gradasi
  di aplikasi), judul halaman, lonceng, nama dan role.
- **Pencarian nasabah** besar di bagian atas (NIK atau nama).
- **Kartu rekening** muncul setelah nasabah dipilih: jenis rekening, nomor dengan tombol
  salin, saldo tersembunyi (`Rp ••••••`) dengan ikon mata, lencana status.
- **Menu ikon bulat**: Setor, Tarik, Transfer, Buka Rekening, Cairkan Deposito, Pindah Dana Beku.
  Satu ikon (Transfer atau Setor) boleh memakai Citrus Zest sebagai aksen.
- **Riwayat terakhir**: daftar baris sederhana, tanpa kotak per baris.
- **Lonceng**: deposito yang segera jatuh tempo **(rencana)**.
- **Sidebar**: Beranda, Nasabah, Rekening, Transaksi, Profil, Keluar.

### Dashboard Admin (tema Charcoal / Golden Yellow)

- **Header**: datar Charcoal Black, tanpa gradasi, judul halaman, lonceng, nama dan role.
- **Ringkasan** (satu kartu lebar, bukan banyak kotak): total saldo bank (bisa disembunyikan),
  saldo beku, lalu baris angka nasabah aktif / dibekukan / ditutup dan transaksi gagal,
  dipisah garis tipis.
- **Menu ikon bulat**: Nasabah, Rekening, Laporan, Pengguna, Pengaturan Bunga, Audit Log.
- **Perlu perhatian**: daftar pendek nasabah yang dibekukan dan menunggu pemindahan dana,
  serta koreksi NIK terbaru **(rencana)**.
- **Sidebar**: Beranda, Nasabah, Rekening, Transaksi, Laporan, Pengguna, Pengaturan Bunga,
  Audit Log, Profil, Keluar.

### Komponen bersama

| Komponen | Aturan |
|----------|--------|
| Tombol utama | Satu per layar. Warna tema role, teks kontras. |
| Aksi berbahaya | Bekukan, tutup, hapus permanen, koreksi NIK memakai **dialog konfirmasi** dengan tombol merah. Koreksi NIK dan penghapusan meminta **alasan**. |
| Lencana status | Pil kecil dengan teks: `AKTIF`, `DIBEKUKAN`, `DITUTUP`, `BERHASIL`, `GAGAL`. |
| Transaksi gagal | Baris diberi lencana `GAGAL` merah dan alasan singkat. Tidak dicampur samar dengan yang berhasil. |
| Struk | Setelah setor, tarik, atau transfer tampil ringkasan transaksi dengan tombol cetak **(rencana)**. |
| Formulir | Label di atas input, pesan galat di bawah input, jangan hanya mengandalkan warna. |
| Tabel | Garis horizontal tipis, header kecil huruf kapital, kolom nominal rata kanan. |

### Penerapan di kode

Tema diatur dengan CSS variable di `static/css/style.css`. Role menentukan kelas pada
`<body>`, jadi komponen yang sama dipakai untuk kedua role.

```css
:root {
  /* netral dan status (sama untuk kedua role) */
  --bahaya: #C0392B;
  --berhasil: #2E7D4F;
}

body.tema-petugas {
  --warna-utama:   #2E5AA7; /* Amalfi Tile  */
  --warna-lembut:  #86C5FF; /* Sea Breeze   */
  --warna-krem:    #F8E6A0; /* Cream Gelato */
  --warna-aksen:   #FFA62B; /* Citrus Zest  */
  --latar:         #FFFBEA;
  --teks:          #14264D;
  --teks-kedua:    #4A5C80;
  --garis:         #E6DFC2;
  --sidebar-latar: #2E5AA7;
  --sidebar-teks:  #FFFFFF;
}

body.tema-admin {
  --warna-utama:   #1C1C1C; /* Charcoal Black */
  --warna-aksen:   #F5B700; /* Golden Yellow  */
  --latar:         #FFF8E6; /* Cream White    */
  --teks:          #1C1C1C;
  --teks-kedua:    #5A5648;
  --garis:         #EADFC0;
  --sidebar-latar: #1C1C1C;
  --sidebar-teks:  #FFF8E6;
}
```

Di Thymeleaf, kelas diset sekali di `fragments/frag.html`, misalnya
`th:classappend="${sesi.role == 'ADMIN'} ? 'tema-admin' : 'tema-petugas'"`.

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

Schema membuat database `banksystem` dan tabel berikut:

| Tabel         | Isi |
|---------------|-----|
| `users`       | Akun login, `password_hash` BCrypt, role, status |
| `nasabah`     | Data nasabah + status + tanggal/keterangan penutupan + `jumlah_ubah_nik` **(rencana)** |
| `rekening`    | Tabungan/Giro/Deposito, saldo `DECIMAL(19,2)`, status, `version` |
| `transaksi`   | Riwayat berhasil **dan** gagal, relasi sumber/tujuan, user |
| `pengaturan`  | Parameter bunga, biaya admin, saldo minimum, limit, yang diatur Admin **(rencana)** |
| `audit_log`   | Catatan aksi penting, hanya bisa ditambah dan dibaca **(rencana)** |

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
│   │   ├── UserController.java
│   │   ├── PengaturanController.java   # (rencana) pengaturan bunga, khusus ADMIN
│   │   └── AuditController.java        # (rencana) lihat audit log, khusus ADMIN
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
│   │   ├── PengaturanRepository.java   # (rencana)
│   │   ├── AuditLogRepository.java     # (rencana)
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
│   │   ├── PengaturanService.java   # (rencana)
│   │   ├── AuditService.java        # (rencana)
│   │   └── PasswordUtil.java        # BCrypt
│   └── view/
│       ├── DashboardAdmin.java
│       └── DashboardPetugas.java
├── src/main/resources/
│   ├── application.properties       # port 8080, Thymeleaf cache off
│   ├── static/css/style.css         # tema-admin & tema-petugas (CSS variable)
│   └── templates/                   # login, dashboard, nasabah, rekening,
│       └── fragments/frag.html      #   transaksi, laporan, user, pengaturan, audit
├── out/                             # hasil kompilasi javac (diabaikan git)
└── target/                          # hasil Maven (diabaikan git)
```

## Cara Kompilasi & Menjalankan

### Versi Website

Pastikan MySQL/XAMPP berjalan, lalu dari folder `BankSystem`:

> Maven tidak perlu di-install ke PATH. Proyek ini menyediakan `mvnw.cmd`
> yang memakai Maven portable di `tools/apache-maven-3.9.9`. Gunakan
> `.\mvnw.cmd` sebagai pengganti `mvn` pada perintah di bawah ini.

```powershell
.\mvnw.cmd clean package
java -jar target\BankSystem-1.0.0.jar
```

Atau tanpa build jar:

```powershell
.\mvnw.cmd spring-boot:run
```

Buka browser di **http://localhost:8080/login** lalu login dengan
`admin / admin123` atau `petugas / petugas123`.

Halaman yang tersedia:

| URL | Isi | Role |
|-----|-----|------|
| `/dashboard` | Beranda sesuai role | Admin, Petugas |
| `/nasabah` | Tambah/ubah/detail, tutup. Bekukan, aktifkan, hapus permanen, koreksi NIK khusus Admin | Admin, Petugas |
| `/rekening` | Buka rekening, detail, setor, tarik, transfer, cair deposito, pindah dana beku (Petugas) | Admin (lihat), Petugas |
| `/transaksi` | Riwayat transaksi berhasil dan gagal | Admin, Petugas |
| `/laporan` | Ringkasan nasabah, rekening, saldo, dan transaksi | Admin |
| `/user` | Kelola pengguna | Admin |
| `/pengaturan` | Atur bunga dan parameter, jalankan proses bunga **(rencana)** | Admin |
| `/audit` | Audit log **(rencana)** | Admin |

Admin yang membuka `/rekening/buka` langsung (tanpa lewat menu) akan ditolak dengan
pesan "Aksi ini hanya dapat dilakukan PETUGAS!" karena pembatasan diperiksa di
controller, bukan hanya dengan menyembunyikan tombol.

> Semua perubahan lewat web langsung masuk ke MySQL dan tetap ada setelah aplikasi
> dimatikan/dinyalakan ulang. Console dan website memakai database yang sama.

### Versi Console dengan Maven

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

### Versi Console tanpa Maven (jar di folder `lib`)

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

Untuk menjalankan **website**, tetap gunakan Maven (Versi Website).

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
| Setor / tarik / transfer biasa (Petugas) | ✅ | ❌ | ❌ |
| Cairkan deposito biasa (Petugas) | ✅ | ❌ (lewat jalur beku) | ❌ |
| **Pindahkan dana beku** (**Petugas saja**) | ❌ | ✅ | ❌ |
| Tutup/arsipkan nasabah (Admin/Petugas) | ✅* | ✅* | ❌ |

\* Hanya jika semua rekening sudah `DITUTUP` dengan saldo `0`.

### Alur Penutupan Nasabah

1. **Admin**: `bekukanNasabah(nik)`. Nasabah dan seluruh rekeningnya menjadi
   `DIBEKUKAN`. Dana masih utuh dan tetap dihitung dalam laporan sebagai "Saldo Beku".
2. **Petugas**: `pindahkanDanaBeku(sumber, tujuan)`. Prosedur administratif yang
   sengaja melewati pengecekan `AKTIF` pada rekening sumber, tetapi wajib dicatat
   sebagai transaksi `PEMINDAHAN DANA BEKU`. Tujuan harus Tabungan/Giro yang `AKTIF`.
   Untuk Deposito, pokok **dan** bunga ikut dipindahkan. Admin **tidak** dapat melakukan
   langkah ini.
3. Rekening sumber otomatis menjadi `DITUTUP` dengan saldo `0`.
4. **Admin atau Petugas**: `tutupNasabah(nik, keterangan)`. Nasabah menjadi `DITUTUP`,
   disimpan `tanggalDitutup` dan `keteranganPenutupan`.
5. `hapusNasabah()` (menu lama) kini berarti arsip, bukan `DELETE`.
   `hapusNasabahPermanen()` (Admin) hanya tersedia jika nasabah sudah `DITUTUP`.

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

### Ubah NIK (rencana)

- NIK nasabah hanya boleh diubah **3 kali seumur hidup nasabah** oleh Petugas.
- Penghitung `jumlah_ubah_nik` bertambah **hanya jika NIK benar-benar berubah**, bukan
  setiap kali tombol simpan ditekan. Perubahan data lain (nama, email, dll.) tidak dibatasi.
- Pemeriksaan dilakukan di **service**, bukan hanya di formulir.
- Setelah batas tercapai, Petugas ditolak dengan pesan yang jelas. Hanya **Admin** yang dapat
  **mengoreksi NIK** sebagai pengecualian, dengan **alasan wajib diisi**, dan koreksi itu
  tercatat di audit log (nilai lama, nilai baru, alasan, pelaku).

### Parameter Rekening

Nilai di bawah adalah **nilai awal (default)**. Admin dapat mengubahnya lewat halaman
Pengaturan, yang disimpan di tabel `pengaturan` **(rencana)**. Setiap jenis rekening membaca
parameternya sendiri sehingga polymorphism pada `hitungBunga()` tetap utuh.

- **Tabungan**: saldo minimum `Rp50.000`, bunga `2%`/tahun (dibagi 12), biaya admin `Rp5.000`.
- **Giro**: limit transaksi `Rp50.000.000`, bunga `0,5%`/tahun (dibagi 12), biaya admin `Rp10.000`.
- **Deposito**: minimal `Rp1.000.000`, tenor lebih dari `0` bulan, bunga `6%`/tahun.
  Bunga = `pokok × 6% × tenor ÷ 12`. Penarikan biasa dan setoran/transfer ke deposito
  ditolak. Pencairan dilakukan setelah jatuh tempo ke rekening Tabungan atau Giro.

> **Perlu ditentukan:** apakah perubahan bunga berlaku untuk rekening yang sudah ada atau
> hanya rekening yang dibuka sesudahnya. Disarankan: Deposito yang sudah berjalan tetap
> memakai bunga saat dibuka, agar janji kepada nasabah tidak berubah.

### Bunga dan Administrasi

- Hanya **Admin** yang dapat mengatur parameter dan menjalankan proses bunga serta biaya
  administrasi.
- Hasilnya dicatat sebagai transaksi bertipe `BUNGA` atau `ADMINISTRASI` dengan pelaku
  "Admin (proses sistem)".

### Lain-lain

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

## Audit Log (rencana)

Mencatat aksi penting staf agar bisa ditelusuri. Hanya Admin yang dapat melihatnya (`/audit`).

| Kolom | Isi |
|-------|-----|
| `waktu` | Kapan aksi terjadi |
| `user`, `role` | Siapa yang melakukan |
| `aksi` | Misalnya `UBAH_NIK`, `KOREKSI_NIK`, `BEKUKAN`, `AKTIFKAN`, `TUTUP`, `HAPUS_PERMANEN`, `UBAH_PENGATURAN`, `PROSES_BUNGA`, `UBAH_USER`, `LOGIN_GAGAL`, `AKSES_DITOLAK` |
| `target` | Nasabah, rekening, atau user yang terkena |
| `nilai_lama`, `nilai_baru` | Khusus perubahan data |
| `alasan` | Wajib untuk koreksi NIK dan hapus permanen |
| `hasil` | `BERHASIL` atau `GAGAL` |

Aturan:

- Dicatat dalam `UnitOfWork` yang sama dengan aksinya. Jika aksi dibatalkan, lognya ikut batal.
- Hanya bisa **ditambah dan dibaca**. Tidak ada ubah atau hapus, termasuk oleh Admin.

## Proteksi Akses di Sisi Server

Menyembunyikan menu tidak melindungi apa pun. Aturan akses harus dipaksakan di server:

- **Satu pengecekan terpusat** (interceptor atau filter) berdasarkan pola URL, bukan mengulang
  `WebAkses` di tiap method yang rawan terlewat.
- **Setiap** endpoint dicek rolenya, termasuk `POST` dan aksi, bukan hanya halaman yang tampil.
- Halaman khusus Admin: `/user`, `/laporan`, `/pengaturan`, `/audit`, serta aksi bekukan,
  aktifkan, hapus permanen, dan koreksi NIK.
- Aksi khusus Petugas: buka rekening, setor, tarik, transfer, cairkan deposito, pindahkan dana beku.
- Akses yang tidak berhak dijawab **403** (atau diarahkan ke dashboard dengan pesan), dan
  percobaannya dicatat sebagai `AKSES_DITOLAK` di audit log.
- **Cek role juga di layer service**, karena dashboard console bisa dilewati. Tanpa itu,
  Admin tetap bisa memanggil `pindahkanDanaBeku` lewat jalur lain.

## Pengujian

| Program | Yang diuji |
|---------|-----------|
| `TestRekening` | Pembukaan Tabungan, Giro, Deposito |
| `TestTransaksi` | Setoran & penarikan |
| `TestTransfer` | Transfer antar Tabungan |
| `TestDeposito` | Perhitungan bunga deposito |
| `TestPencairanDeposito` | Pencairan dengan tanggal simulasi, status akhir `DITUTUP` |
| `TestLaporan` | Laporan keseluruhan bank |

Pengujian yang perlu ditambahkan untuk fitur baru **(rencana)**: batas ubah NIK (3 kali, dan
tidak bertambah bila NIK tidak berubah), koreksi NIK oleh Admin tanpa alasan harus ditolak,
Admin ditolak saat `pindahkanDanaBeku`, Petugas ditolak saat memproses bunga, dan akses
URL Admin oleh Petugas menghasilkan 403.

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
- Seluruh validasi penting (status, nominal, saldo, kepemilikan rekening, role) berada di
  layer service/model, bukan hanya di tampilan.
- Query JDBC memakai `PreparedStatement` untuk mencegah SQL injection.
- Rencana penguatan: penguncian akun setelah salah password berulang, timeout session,
  dan proteksi CSRF pada formulir.
