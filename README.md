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
- [Alur Aplikasi dan Arsitektur](#alur-aplikasi-dan-arsitektur)
- [Peran dan Hak Akses](#peran-dan-hak-akses)
- [Fitur](#fitur)
- [Laporan Petugas ke Admin](#laporan-petugas-ke-admin)
- [Penerapan 4 Pilar OOP](#penerapan-4-pilar-oop)
- [Desain Antarmuka](#desain-antarmuka)
- [Akun Default](#akun-default)
- [Halaman Keamanan](#halaman-keamanan)
- [Prasyarat](#prasyarat)
- [Menyiapkan Database](#menyiapkan-database)
- [Struktur Proyek](#struktur-proyek)
- [Cara Kompilasi & Menjalankan](#cara-kompilasi--menjalankan)
- [Referensi Rute Website](#referensi-rute-website)
- [Aturan Status & Pembekuan Dana](#aturan-status--pembekuan-dana)
- [Aturan Bisnis](#aturan-bisnis)
- [Audit Log](#audit-log-rencana)
- [Proteksi Akses di Sisi Server](#proteksi-akses-di-sisi-server)
- [Pengujian](#pengujian)
- [Catatan Keamanan](#catatan-keamanan)
- [Pemecahan Masalah](#pemecahan-masalah)
- [Batasan dan Status Fitur](#batasan-dan-status-fitur)

## Ringkasan

Bank Karma mensimulasikan operasional bank: pengelolaan nasabah, pembukaan rekening
(Tabungan, Giro, Deposito), setoran, penarikan, transfer, pencairan deposito dengan
tanggal simulasi, pemindahan dana beku, bunga dan biaya administrasi, riwayat transaksi
(termasuk yang gagal), bukti transaksi cetak/PDF, PIN nasabah, laporan bank, dan laporan
Petugas ke Admin.

Prinsip pembagian kerja:

> **Admin mengawasi dan mengatur. Petugas mengerjakan transaksi.**
> Admin tidak menyentuh uang nasabah secara langsung (tidak ada setor, tarik, transfer,
> pencairan, atau pemindahan dana beku di sisi Admin).

Data tersimpan di database sehingga tidak reset saat aplikasi dimatikan. Operasi yang
mengubah saldo sekaligus mencatat riwayat berjalan dalam satu transaksi database
(`UnitOfWork`): semua berhasil bersamaan atau semua dibatalkan.

## Alur Aplikasi dan Arsitektur

Alur umum permintaan pada versi website:

```text
Browser
  -> Controller (web): sesi, role, input, dan navigasi halaman
  -> Service: aturan bisnis dan validasi
  -> Repository JDBC: baca/tulis data
  -> MySQL/MariaDB
```

Template Thymeleaf merender halaman HTML dari data yang disiapkan controller.
Versi console menggunakan model dan service yang sama, tetapi menu dan inputnya
dikelola oleh kelas di `view`. Kedua antarmuka menggunakan repository JDBC dan
database yang dikonfigurasi melalui `DbConfig`.

Untuk operasi yang mengubah saldo, perubahan rekening dan pencatatan transaksi
menggunakan koneksi `UnitOfWork` yang sama. Service menjadi tempat aturan bisnis;
controller berfungsi sebagai lapisan antarmuka dan pemeriksaan akses web.

## Peran dan Hak Akses

| Fitur | Admin | Petugas |
|-------|:-----:|:-------:|
| Tambah nasabah | ❌ | ✅ |
| Cari, tampilkan nasabah | ✅ | ✅ |
| Ubah data nasabah | ✅ | ✅ (batas NIK 3 kali masih **(rencana)**) |
| Koreksi NIK setelah batas 3 kali | ✅ (wajib alasan, tercatat) **(rencana)** | ❌ |
| Bekukan dan aktifkan kembali nasabah | ✅ | ❌ |
| Tutup/arsipkan nasabah | ✅ | ✅ |
| Hapus permanen nasabah (`DITUTUP`) | ✅ | ❌ |
| Buka rekening (Tabungan, Giro, Deposito) | ❌ | ✅ |
| Buat/ubah PIN nasabah (6 digit) | ❌ | ✅ |
| Setor, tarik, transfer | ❌ | ✅ |
| Cairkan deposito | ❌ | ✅ |
| Pindahkan dana beku | ❌ | ✅ |
| Atur bunga, biaya admin, saldo minimum, limit | ✅ **(rencana)** | ❌ |
| Jalankan proses bunga dan biaya administrasi | ✅ | ❌ |
| Lihat riwayat transaksi (termasuk ID petugas pelaksana) | ✅ (semua) | ✅ |
| Laporan keseluruhan bank | ✅ | ❌ |
| Kirim laporan ke Admin | ❌ | ✅ |
| Tangani laporan Petugas | ✅ | ❌ |
| Kelola pengguna: tambah, ubah status, hapus | ✅ | ❌ |
| Lihat audit log | ✅ **(rencana)** | ❌ |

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
- Kelola data nasabah: cari, ubah, **bekukan**, aktifkan kembali,
  **tutup/arsipkan**, dan hapus permanen (hanya untuk nasabah `DITUTUP`).
  Admin tidak dapat menambah nasabah; pembuatan nasabah baru dilakukan Petugas.
- **Koreksi NIK** sebagai pengecualian setelah batas 3 kali, wajib mengisi alasan **(rencana)**.
- Kelola rekening: tampilkan semua, cari, rekening per nasabah, total saldo.
- **Pengaturan bunga** dan parameter rekening (bunga, biaya admin, saldo minimum, limit) **(rencana)**.
- **Jalankan proses bunga dan biaya administrasi**.
- Lihat seluruh riwayat transaksi dan laporan keseluruhan bank.
- **Terima laporan dari Petugas**, ubah status (`BARU`, `DIPROSES`, `SELESAI`),
  dan beri catatan tindak lanjut.
- Kelola pengguna: tambah, ubah username/password/role, ubah status, dan hapus
  melalui menu console. Di website, Admin dapat menambah pengguna, mengubah
  status, dan menghapus; ubah username/password/role belum tersedia di UI web.
- Lihat **audit log** **(rencana)**.

### Petugas
- Cari, tambah, tampilkan, dan ubah data nasabah.
  Saat menambah, ID nasabah dibuat otomatis; NIK, Nama Lengkap, No. Telepon, Email,
  dan Alamat wajib diisi. Batas ubah NIK 3 kali masih **(rencana)**.
- Tutup/arsipkan nasabah.
- Buka rekening Tabungan, Giro, atau Deposito. Nasabah aktif dipilih lewat
  pencarian nama/NIK; field tenor hanya muncul saat jenis rekening Deposito.
  Saat nasabah pertama kali membuka rekening, Petugas membuat PIN 6 digit;
  untuk pembukaan berikutnya, PIN nasabah yang sama wajib diverifikasi.
- Atur PIN nasabah dari halaman detail nasabah. Nasabah lama yang belum punya
  PIN dapat dibuatkan PIN; mengubah PIN wajib memasukkan PIN lama.
- Proses setoran, penarikan, dan transfer antar rekening. Setiap transaksi wajib
  menyertakan PIN pemilik rekening sumber. Transfer dapat menyertakan catatan
  yang ikut tersimpan pada riwayat transaksi.
- Cairkan deposito dengan simulasi tanggal (`YYYY-MM-DD`), dengan PIN pemilik deposito.
- **Pindahkan dana beku** ke rekening Tabungan/Giro yang aktif, dengan PIN pemilik
  rekening sumber.
- **Lapor ke Admin** dari beranda atau halaman Lapor Admin ketika nasabah ingin
  membekukan rekening, menutup rekening, mengalami kendala transaksi, atau
  membutuhkan perubahan data. Laporan dapat dikaitkan dengan nasabah tertentu.
- Lihat riwayat transaksi.

### Rekening
- **Tabungan**: saldo minimum, bunga, biaya administrasi.
- **Giro**: limit transaksi, bunga, biaya administrasi, method pembayaran.
- **Deposito**: minimal pokok, tenor, bunga, jatuh tempo, pencairan, dan penolakan
  setoran/transfer biasa agar dana tidak hilang.

## Laporan Petugas ke Admin

Petugas tidak dapat membekukan nasabah. Jika nasabah meminta pembekuan rekening,
penutupan, perubahan data, atau mengalami kendala transaksi, Petugas mengirim
**laporan** agar ditangani Admin. Laporan dapat dikirim dari dashboard Petugas
(form ringkas) atau halaman `/lapor`.

### Alur status

| Status | Arti | Bisa diubah ke |
|--------|------|----------------|
| `BARU` | Laporan masuk, belum ditangani | `DIPROSES`, `SELESAI` |
| `DIPROSES` | Admin sedang menindaklanjuti | `SELESAI` |
| `SELESAI` | Selesai, bersifat final | — (tidak bisa diubah lagi) |

Status awal selalu `BARU`. Hanya Admin yang boleh mengubah status. Admin mengisi
catatan tindak lanjut dan sistem mencatat ID Admin yang menangani (`ditangani_oleh`)
serta waktu pembaruan (`updated_at`).

### Kategori

| Kode | Label |
|------|-------|
| `PEMBEKUAN_REKENING` | Pembekuan rekening |
| `PENUTUPAN_REKENING` | Penutupan rekening |
| `KENDALA_TRANSAKSI` | Kendala transaksi |
| `PERUBAHAN_DATA` | Perubahan data nasabah |
| `LAINNYA` | Masalah lainnya |

### Validasi dan ID

- Kategori wajib valid, judul wajib diisi (maksimal 150 karakter), dan uraian wajib diisi.
- Nasabah terkait **opsional**. Jika diisi, ID nasabah harus benar-benar ada.
- ID laporan dibuat otomatis dengan format `L0001`, `L0002`, ... dari ID terbesar
  yang sudah ada, sehingga tidak menimpa laporan lama.
- Pembuatan laporan dan perubahan status berjalan dalam `UnitOfWork`.

### Hak akses

- `GET/POST /lapor`: Petugas. Petugas hanya melihat riwayat laporannya sendiri.
- `GET /lapor/masuk`, `GET /lapor/{id}`, `POST /lapor/{id}/tangani`: Admin.
- Petugas yang membuka halaman Admin diarahkan ke dashboard; Admin yang membuka
  halaman Petugas diarahkan ke `/lapor/masuk`. Pemeriksaan dilakukan di controller,
  bukan hanya dengan menyembunyikan menu.

### Kenapa tanpa foreign key

Tabel `laporan_petugas` sengaja **tidak** memakai foreign key ke `users` atau
`nasabah`. Tujuannya agar Petugas atau nasabah yang dihapus permanen tidak
menggagalkan operasi dan tidak memblokir penghapusan. `petugas_id` dan `nasabah_id`
tetap disimpan sebagai referensi historis; nama Petugas/nasabah diambil dengan
`LEFT JOIN` dan boleh kosong bila datanya sudah tidak ada.

### Integrasi dashboard

- Dashboard Petugas menampilkan form laporan, daftar laporan terakhir miliknya,
  jumlah laporan baru, dan aksi cepat **Lapor Admin**.
- Dashboard Admin menampilkan jumlah laporan baru/diproses, panel **Laporan dari
  Petugas** berisi laporan yang belum selesai, dan aksi cepat menuju `/lapor/masuk`.
- Lonceng di topbar mengarah ke `/lapor` untuk Petugas dan `/lapor/masuk` untuk Admin.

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
| Laporan `BARU` | `#1E4A86` di atas `#E3ECFA` | Lencana laporan baru |
| Laporan `DIPROSES` | pakai warna peringatan role | Laporan sedang ditangani Admin |
| Laporan `SELESAI` | `#1E6038` di atas `#DDF1E4` | Laporan selesai |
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

Sidebar lebar tetap 244 px, konten fleksibel. Pada lebar layar ≤1000 px sidebar
menyusut menjadi ikon saja (label menu disembunyikan). Tampilan seluler penuh bukan
target karena pengguna adalah staf.

### Halaman login

- Dua panel: panel brand (Amalfi Tile, logo **K**, ringkasan layanan, catatan akses
  khusus staf) dan panel form login di kanan.
- Form berisi username, password, pesan galat/sukses, dan petunjuk akun default.
- Memakai palet Petugas; setelah login, halaman mengikuti tema role masing-masing.

### Dashboard Petugas (tema Amalfi / Sea Breeze)

- **Header**: pita Cream Gelato dengan gradasi sangat halus ke latar (satu-satunya gradasi
  di aplikasi), judul halaman, lonceng, nama dan role.
- **Pencarian nasabah** besar di bagian atas (NIK atau nama). Hasil pencarian
  menampilkan rekening nasabah yang cocok; tanpa kata kunci, ditampilkan rekening
  yang relevan/terbaru.
- **Kartu rekening**: jenis rekening, nomor dengan tombol salin, saldo tersembunyi
  (`Rp ••••••`) dengan ikon mata, dan lencana status.
- **Aksi cepat** (ikon bulat): Setor, Tarik, Transfer, Buka Rekening, Cairkan Deposito,
  Pindah Dana Beku, dan **Lapor Admin**. Satu ikon boleh memakai Citrus Zest.
- **Lapor ke Admin**: form kategori, nasabah terkait (opsional), judul, dan uraian;
  di bawahnya daftar laporan terakhir milik Petugas dengan lencana status.
- **Riwayat terakhir**: daftar baris sederhana, tanpa kotak per baris.
- **Lonceng**: mengarah ke `/lapor` dan menampilkan penanda notifikasi.
- **Sidebar**: Beranda, Nasabah, Rekening, Transaksi, Lapor Admin, Keamanan, Keluar.

### Dashboard Admin (tema Charcoal / Golden Yellow)

- **Header**: datar Charcoal Black, tanpa gradasi, judul halaman, lonceng, nama dan role.
- **Ringkasan** (satu kartu lebar, bukan banyak kotak): total saldo bank (bisa
  disembunyikan), saldo beku, jumlah rekening, lalu enam angka nasabah aktif /
  dibekukan / ditutup, transaksi gagal, laporan baru, dan laporan diproses dalam
  grid tiga kolom dengan label di atas nilai dan garis pemisah tipis.
- **Aksi cepat** (ikon bulat): Nasabah, Rekening, Laporan, Ringkasan Bank, Pengguna,
  dan Laporan Petugas.
- **Laporan dari Petugas**: panel laporan yang belum selesai, dengan tautan ke
  detail dan pengelolaan laporan.
- **Perlu perhatian**: daftar nasabah yang dibekukan dan rekening yang menunggu
  pemindahan dana.
- **Lonceng**: mengarah ke `/lapor/masuk`.
- **Sidebar**: Beranda, Nasabah, Rekening, Transaksi, Laporan Petugas, Laporan,
  Ringkasan Bank, Pengguna, Keamanan, Keluar.

### Komponen bersama

| Komponen | Aturan |
|----------|--------|
| Tombol utama | Satu per layar. Warna tema role, teks kontras. |
| Aksi berbahaya | Bekukan, tutup, hapus permanen memakai **dialog konfirmasi** dengan tombol merah. Penghapusan meminta **alasan**. Koreksi NIK beserta alasan wajibnya masih **(rencana)**. |
| Lencana status | Pil kecil dengan teks: `AKTIF`, `DIBEKUKAN`, `DITUTUP`, `BERHASIL`, `GAGAL`, `BARU`, `DIPROSES`, `SELESAI`. |
| Transaksi gagal | Baris diberi lencana `GAGAL` merah dan alasan singkat. Tidak dicampur samar dengan yang berhasil. |
| Petugas pelaksana | Riwayat transaksi menampilkan kolom **Petugas** berisi ID user (`U001`, `U002`, ...) dan username pelaksana, diambil dari `transaksi.user_id`. |
| Notifikasi transaksi | Hasil setor, tarik, transfer, pencairan deposito, pemindahan dana beku, dan proses bunga tampil sebagai **popup** di tengah layar. Popup sukses tanpa bukti menutup sendiri setelah 3,5 detik; popup sukses dengan tautan **Cetak Bukti** dan **Unduh PDF** menunggu ditutup. Popup gagal juga menunggu ditutup. Bisa ditutup lewat tombol **Tutup**, klik latar, atau tombol `Esc`. |
| Bukti transaksi | Setiap transaksi berstatus **BERHASIL** dapat dicetak lewat tombol **Cetak** di riwayat atau **Cetak Bukti** pada popup sukses. Halaman bukti menampilkan ID, waktu, jenis, nominal, nasabah, rekening, petugas, dan keterangan, lalu dapat dicetak dengan tombol **Cetak Bukti** atau diunduh sebagai **PDF**. Transaksi gagal tidak memiliki bukti. |
| Ketentuan produk | Halaman **Buka Rekening** menampilkan bunga dalam persen per tahun, biaya administrasi per bulan, serta saldo minimum/limit transaksi/minimal deposito sesuai jenis rekening yang dipilih. |
| Urut riwayat | Riwayat transaksi dapat diurutkan lewat header kolom: ID, nasabah, jenis, nominal, waktu, status, petugas, dan keterangan. Klik header yang sama untuk membalik arah; pencarian tetap mempertahankan urutan. |
| Struk PDF | Bukti transaksi **BERHASIL** dapat diunduh sebagai PDF A4 langsung dari halaman bukti atau kolom **PDF** di riwayat. Berkas dibuat server-side dengan OpenPDF dan hanya tersedia untuk transaksi berhasil. |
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

Di Thymeleaf, setiap halaman terautentikasi mengeset kelas tema pada `<body>`
lewat `th:classappend`, bukan di fragmen:

```html
<body th:classappend="${user != null and user.admin} ? 'tema-admin' : 'tema-petugas'">
```

Shell (sidebar, topbar, popup notifikasi, footer) berasal dari `fragments/frag.html`
dan menerima judul halaman serta nama menu aktif:

```html
<div th:replace="~{fragments/frag :: header('Beranda', 'beranda')}"></div>
```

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

Kredensial demo hanya untuk pengujian lokal. Akun default dibuat otomatis ketika
tabel `users` kosong; aplikasi tidak menambahkan ulang akun default jika tabel
sudah berisi pengguna. Akun Admin utama `U001` dilindungi dan tidak dapat diubah,
dinonaktifkan, atau dihapus lewat aplikasi.

## Halaman Keamanan

Halaman `/keamanan` tersedia untuk Admin dan Petugas melalui menu **Keamanan**
di sidebar. Halaman ini bersifat informatif: menjelaskan perlindungan yang
diterapkan, kebiasaan aman bagi pengguna, serta batasan keamanan aplikasi.
Halaman ini tidak mengubah password atau konfigurasi keamanan.

## Prasyarat

- **JDK 25 (LTS)** atau lebih baru; proyek dikompilasi dengan target Java 25.
- **MySQL atau MariaDB** yang berjalan dan dapat diakses dari komputer aplikasi.
- **PowerShell** untuk menyalin perintah pada panduan ini. Perintah build memakai
  `mvnw.cmd` dan Maven portable yang disediakan proyek.
- Koneksi internet saat build pertama jika dependency Maven belum tersedia di cache.
- Browser modern untuk versi website.

Periksa Java dari PowerShell:

```powershell
java -version
javac -version
```

Pastikan versi yang ditampilkan minimal Java 25. Jalankan seluruh perintah dari
folder root `BankSystem`, karena file koneksi default dibaca dari
`config/db.properties` relatif terhadap direktori kerja.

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

Schema membuat database `banksystem` dan tabel yang sudah ada:

| Tabel         | Isi |
|---------------|-----|
| `users`       | Akun login, `password_hash` BCrypt, role, status |
| `nasabah`     | Data nasabah + status + tanggal/keterangan penutupan + `pin_hash` BCrypt |
| `rekening`    | Tabungan/Giro/Deposito, saldo `DECIMAL(19,2)`, status, `version` |
| `transaksi`   | Riwayat berhasil **dan** gagal, relasi sumber/tujuan, user |
| `laporan_petugas` | Laporan Petugas ke Admin: kategori, judul, isi, status, catatan Admin, pelaku penanganan |

> **Database lama.** `schema.sql` memakai `CREATE TABLE IF NOT EXISTS`, sehingga
> tabel `nasabah` yang sudah ada tidak otomatis mendapat kolom PIN. Jalankan sekali:
> `ALTER TABLE nasabah ADD COLUMN pin_hash VARCHAR(100) NULL AFTER email;`

Tabel berikut **belum dibuat** karena fiturnya masih **(rencana)**:

| Tabel         | Isi |
|---------------|-----|
| `pengaturan`  | Parameter bunga, biaya admin, saldo minimum, limit, yang diatur Admin |
| `audit_log`   | Catatan aksi penting, hanya bisa ditambah dan dibaca |

Kolom `nasabah.jumlah_ubah_nik` juga belum ada; penghitung batas ubah NIK masih
**(rencana)**.

### 3. Konfigurasi koneksi

File `config/db.properties`:

```properties
db.url=jdbc:mysql://localhost:3306/banksystem?useUnicode=true&characterEncoding=UTF-8&serverTimezone=Asia/Jakarta&allowPublicKeyRetrieval=true&useSSL=false
db.user=root
db.password=
db.driver=com.mysql.cj.jdbc.Driver
```

Urutan konfigurasi koneksi adalah **system property JVM**, lalu
`config/db.properties`, lalu nilai default yang ada di `DbConfig`. Jangan menaruh
kredensial lingkungan bersama ke file yang di-commit. Nilai dapat ditimpa lewat
system property tanpa mengubah file, misalnya:

```powershell
java "-Ddb.url=jdbc:mysql://localhost:3306/banksystem" "-Ddb.user=root" "-Ddb.password=rahasia" -cp "out;lib\*" com.banksystem.LoginApp
```

Untuk menjalankan website dari JAR dengan konfigurasi sementara:

```powershell
java "-Ddb.url=jdbc:mysql://localhost:3306/banksystem" "-Ddb.user=root" "-Ddb.password=rahasia" -jar target\BankSystem-1.0.0.jar
```

`database/schema.sql` menyiapkan database dan tabel yang belum ada. Skrip ini
bukan alat migrasi: `CREATE TABLE IF NOT EXISTS` tidak mengubah tabel lama agar
sesuai dengan versi kode terbaru. Buat backup sebelum mengganti schema pada
database yang sudah berisi data.

### 4. ID otomatis

- ID database (`BIGINT AUTO_INCREMENT`) menjadi sumber nomor rekening: `100000 + id`.
- ID transaksi diturunkan dari primary key: `TRX0001`, `TRX0002`, ...
- ID nasabah dibuat otomatis oleh aplikasi dengan format `N0001`, `N0002`, ... dari
  nomor terbesar yang sudah ada.
- ID laporan Petugas dibuat otomatis dengan format `L0001`, `L0002`, ...
- ID user (`U001`, `U002`, dan seterusnya) dibuat oleh `AuthService` berdasarkan
  ID terbesar yang sudah ada; kolom `id_user` juga `UNIQUE` di database.

## Struktur Proyek

```text
BankSystem/
├── README.md
├── .github/
│   └── copilot-instructions.md     # panduan proyek untuk GitHub Copilot di VS Code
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
│   │   ├── LaporanPetugasController.java
│   │   ├── UserController.java
│   │   ├── PengaturanController.java   # (rencana, belum ada)
│   │   └── AuditController.java        # (rencana, belum ada)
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
│   │   ├── LaporanPetugasRepository.java
│   │   ├── PengaturanRepository.java   # (rencana, belum ada)
│   │   ├── AuditLogRepository.java     # (rencana, belum ada)
│   │   └── jdbc/                    # implementasi JDBC MySQL (termasuk JdbcLaporanPetugasRepository)
│   ├── model/
│   │   ├── Nasabah.java
│   │   ├── User.java
│   │   ├── Rekening.java            # abstract class
│   │   ├── Tabungan.java
│   │   ├── Giro.java
│   │   ├── Deposito.java
│   │   ├── Transaksi.java
│   │   ├── LaporanPetugas.java
│   │   ├── KategoriLaporan.java     # enum kategori laporan
│   │   ├── StatusRekening.java      # AKTIF / DIBEKUKAN / DITUTUP
│   │   └── StatusNasabah.java       # AKTIF / DIBEKUKAN / DITUTUP
│   ├── service/
│   │   ├── AuthService.java
│   │   ├── NasabahService.java
│   │   ├── RekeningService.java
│   │   ├── TransaksiService.java
│   │   ├── LaporanService.java
│   │   ├── LaporanPetugasService.java
│   │   ├── PengaturanService.java   # (rencana, belum ada)
│   │   ├── AuditService.java        # (rencana, belum ada)
│   │   └── PasswordUtil.java        # BCrypt
│   ├── util/
│   │   └── FormatUang.java          # format Rp1.000.000 (titik ribuan)
│   └── view/
│       ├── DashboardAdmin.java
│       └── DashboardPetugas.java
├── src/main/resources/
│   ├── application.properties       # port 8080, Thymeleaf cache off
│   ├── static/css/style.css         # tema-admin & tema-petugas (CSS variable)
│   └── templates/                   # login, dashboard, nasabah, rekening, transaksi
│       ├── laporan/                 #   laporan bank (detail + ringkasan)
│       ├── lapor/                   #   laporan Petugas (index, masuk, detail)
│       ├── user/                    #   kelola pengguna
│       └── fragments/frag.html      # sidebar + topbar + flash + footer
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
| `/keamanan` | Informasi perlindungan dan batasan keamanan aplikasi | Admin, Petugas |
| `/nasabah` | Cari dan lihat; Admin dan Petugas dapat mengubah data dan menutup/arsipkan. Tambah hanya Petugas; bekukan, aktifkan, dan hapus permanen khusus Admin. PIN nasabah dibuat/diubah Petugas dari halaman detail. Koreksi NIK **(rencana)** | Admin, Petugas |
| `/rekening` | Buka rekening (dengan PIN), detail, setor, tarik, transfer, cair deposito, pindah dana beku (Petugas); proses bunga dari detail rekening (Admin) | Admin (lihat), Petugas |
| `/transaksi` | Riwayat transaksi berhasil dan gagal, termasuk unduh bukti PDF | Admin, Petugas |
| `/laporan` | Laporan detail: pencarian nasabah/rekening, data rekening, dan riwayat transaksi | Admin |
| `/laporan/ringkasan` | Ringkasan bank: jumlah nasabah, rekening, saldo, dan transaksi per jenis | Admin |
| `/laporan/export` | Unduh CSV laporan detail sesuai filter nasabah/rekening | Admin |
| `/lapor` | Form laporan ke Admin dan riwayat laporan sendiri | Petugas |
| `/lapor/masuk` | Daftar laporan Petugas dengan filter status dan pencarian | Admin |
| `/lapor/{id}` | Detail laporan dan form tindak lanjut Admin | Admin |
| `/user` | Kelola pengguna | Admin |
| `/pengaturan` | Atur parameter bunga, biaya admin, saldo minimum, dan limit **(rencana)** | Admin |
| `/audit` | Audit log **(rencana)** | Admin |

Admin yang membuka `/rekening/buka` atau `/nasabah/tambah` langsung (tanpa lewat
menu) akan ditolak dengan pesan "Aksi ini hanya dapat dilakukan PETUGAS!" karena
pembatasan diperiksa di controller, bukan hanya dengan menyembunyikan tombol.
Pemeriksaan serupa berlaku untuk laporan: Admin yang membuka `/lapor` diarahkan ke
`/lapor/masuk`, dan Petugas yang membuka `/lapor/masuk` diarahkan ke dashboard.

> Semua perubahan lewat web langsung masuk ke MySQL dan tetap ada setelah aplikasi
> dimatikan/dinyalakan ulang. Console dan website memakai database yang sama.

### Versi Console dengan Maven

```powershell
.\mvnw.cmd clean compile
.\mvnw.cmd exec:java '-Dexec.mainClass=com.banksystem.LoginApp'
```

Di PowerShell, argumen `-Dexec.mainClass=...` perlu dibungkus tanda kutip.

Kompilasi + surefire:

```powershell
.\mvnw.cmd clean test
```

Program `Test*.java` bukan JUnit, jadi `.\mvnw.cmd test` tidak menjalankannya. Jalankan
satu per satu dengan exec plugin, misalnya:

```powershell
.\mvnw.cmd exec:java '-Dexec.mainClass=com.banksystem.TestRekening'
.\mvnw.cmd exec:java '-Dexec.mainClass=com.banksystem.TestTransaksi'
.\mvnw.cmd exec:java '-Dexec.mainClass=com.banksystem.TestTransfer'
.\mvnw.cmd exec:java '-Dexec.mainClass=com.banksystem.TestDeposito'
.\mvnw.cmd exec:java '-Dexec.mainClass=com.banksystem.TestPencairanDeposito'
.\mvnw.cmd exec:java '-Dexec.mainClass=com.banksystem.TestLaporan'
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

Untuk menjalankan **website**, gunakan Maven (Versi Website).

## Referensi Rute Website

Semua halaman selain form login memerlukan sesi login, kecuali rute yang
memang menangani login. Pembatasan role dilakukan di controller web. Jika role
tidak sesuai, aplikasi mengarahkan pengguna ke halaman lain dengan pesan; saat
ini responsnya bukan halaman error HTTP `403`.

| Metode | Rute | Akses | Kegunaan |
|--------|------|-------|----------|
| `GET` | `/`, `/login` | Publik | Beranda mengarahkan ke login/dashboard; form login |
| `POST` | `/login` | Publik | Memeriksa kredensial dan membuat sesi |
| `GET` | `/logout` | Login | Mengakhiri sesi |
| `GET` | `/dashboard` | Login | Dashboard sesuai role |
| `GET` | `/tentang-kami` | Login | Halaman informasi |
| `GET` | `/keamanan` | Login | Informasi keamanan untuk Admin dan Petugas |
| `GET` | `/nasabah` | Login | Cari dan tampilkan nasabah |
| `GET`, `POST` | `/nasabah/tambah` | Petugas | Form dan pembuatan nasabah |
| `GET` | `/nasabah/{nik}/detail` | Login | Detail nasabah dan rekening |
| `GET`, `POST` | `/nasabah/{nik}/edit` | Login | Tampilkan dan ubah data nasabah |
| `POST` | `/nasabah/{nik}/pin` | Petugas | Buat PIN pertama kali atau ubah PIN (wajib PIN lama) |
| `POST` | `/nasabah/{nik}/bekukan`, `/nasabah/{nik}/aktifkan`, `/nasabah/{nik}/hapus` | Admin | Bekukan, aktifkan, atau hapus permanen nasabah |
| `POST` | `/nasabah/{nik}/tutup` | Login | Tutup/arsipkan nasabah |
| `GET` | `/rekening` | Login | Cari dan tampilkan rekening |
| `GET`, `POST` | `/rekening/buka` | Petugas | Form dan pembukaan rekening |
| `GET` | `/rekening/{nomor}/detail` | Login | Detail rekening dan tindakan yang tersedia |
| `POST` | `/rekening/{nomor}/setor`, `/rekening/{nomor}/tarik` | Petugas | Setor atau tarik dana |
| `POST` | `/rekening/transfer` | Petugas | Transfer antar rekening |
| `POST` | `/rekening/{nomor}/cair` | Petugas | Cairkan deposito |
| `POST` | `/rekening/{nomor}/pindah` | Petugas | Pindahkan dana beku |
| `POST` | `/rekening/{nomor}/bunga` | Admin | Proses bunga dan biaya administrasi |
| `GET` | `/transaksi` | Login | Cari, urutkan, dan lihat riwayat transaksi |
| `GET` | `/transaksi/{id}/bukti` | Login | Cetak bukti transaksi yang berhasil |
| `GET` | `/transaksi/{id}/bukti/pdf` | Login | Unduh bukti transaksi **BERHASIL** sebagai PDF |
| `GET` | `/laporan`, `/laporan/ringkasan`, `/laporan/export` | Admin | Laporan detail, ringkasan, dan unduh CSV |
| `GET`, `POST` | `/lapor` | Petugas | Buat laporan dan lihat laporan sendiri |
| `GET` | `/lapor/masuk`, `/lapor/{id}` | Admin | Daftar dan detail laporan Petugas |
| `POST` | `/lapor/{id}/tangani` | Admin | Ubah status dan catatan tindak lanjut |
| `GET` | `/user` | Admin | Lihat dan kelola akun yang tersedia di UI |
| `POST` | `/user/tambah`, `/user/{username}/status`, `/user/{username}/hapus` | Admin | Tambah, ubah status, atau hapus akun |

`/pengaturan` dan `/audit` belum tersedia; keduanya merupakan fitur rencana,
bukan rute yang dapat digunakan.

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

   > Petugas **tidak** dapat membekukan nasabah. Bila nasabah meminta pembekuan,
   > Petugas mengirim laporan kategori `PEMBEKUAN_REKENING` ke Admin. Admin yang
   > mengeksekusi pembekuan.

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
- Transfer dapat menyertakan catatan opsional. Catatan ditambahkan ke
  `transaksi.keterangan` dengan format `... | Catatan: ...`; tidak ada kolom baru.
- Rekening **Deposito tidak boleh menjadi sumber maupun tujuan transfer**. Deposito
  hanya dicairkan setelah jatuh tempo ke rekening Tabungan/Giro.
- Data nasabah wajib memiliki NIK, Nama Lengkap, No. Telepon, Email, dan Alamat.
  Email harus berformat `nama@domain.ekstensi` (contoh: `rahmat@gmail.com`).
  ID nasabah dibuat otomatis (`N0001`, ...), bukan diinput manual.
- Rekening hanya bisa dibuka untuk nasabah `AKTIF`; field tenor hanya wajib dan
  ditampilkan untuk jenis Deposito.
- Setiap nasabah memiliki PIN transaksi tepat **6 digit angka** yang disimpan
  sebagai hash BCrypt di `nasabah.pin_hash`. PIN wajib diisi saat nasabah pertama
  kali membuka rekening; nasabah lama dapat dibuatkan PIN dari halaman detail.
  Mengubah PIN wajib memverifikasi PIN lama.
- Setor, tarik, transfer, pencairan deposito, dan pemindahan dana beku wajib
  menyertakan PIN pemilik rekening sumber. PIN salah membatalkan transaksi dan
  dicatat sebagai transaksi `GAGAL` untuk audit. Proses bunga/administrasi oleh
  Admin tidak memakai PIN.
- Laporan Petugas wajib memiliki kategori valid, judul (maksimal 150 karakter),
  dan uraian. Nasabah terkait opsional, tetapi harus ada bila diisi. Status hanya
  boleh berpindah ke `DIPROSES`/`SELESAI`, dan laporan `SELESAI` tidak dapat diubah lagi.
- Semua nominal ditampilkan dengan format `Rp` + titik ribuan tanpa desimal,
  misalnya `Rp1.000.000.000`, melalui `FormatUang`. Persentase seperti `0.02`
  ditampilkan sebagai `2%` dan `0.005` sebagai `0,5%` melalui `FormatUang.persen`.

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
  Bunga = `pokok × 6% × tenor ÷ 12`. Penarikan biasa serta transfer dari/ke deposito
  ditolak. Pencairan dilakukan setelah jatuh tempo ke rekening Tabungan atau Giro.

> **Perlu ditentukan:** apakah perubahan bunga berlaku untuk rekening yang sudah ada atau
> hanya rekening yang dibuka sesudahnya. Disarankan: Deposito yang sudah berjalan tetap
> memakai bunga saat dibuka, agar janji kepada nasabah tidak berubah.

### Bunga dan Administrasi

- Hanya **Admin** yang dapat mengatur parameter dan menjalankan proses bunga serta biaya
  administrasi.
- Hasilnya dicatat sebagai transaksi bertipe `BUNGA` atau `ADMINISTRASI` dan menyimpan
  ID Admin yang menjalankan proses pada kolom `transaksi.user_id`.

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

Menyembunyikan menu tidak melindungi apa pun. Pemeriksaan dilakukan di controller
web melalui `WebAkses`, dan aturan bisnis penting juga dijaga di service/model.

| Halaman/Aksi | Pemeriksaan |
|--------------|-------------|
| `/dashboard`, `/keamanan`, `/nasabah`, `/rekening`, `/transaksi` | Wajib login |
| `/nasabah/tambah`, `/rekening/buka`, setor/tarik/transfer, pencairan, pindah dana beku | Petugas |
| `/nasabah/{nik}/bekukan`, aktifkan, hapus permanen | Admin |
| `/nasabah/{nik}/tutup` | Admin atau Petugas (wajib login) |
| `/rekening/{nomor}/bunga` | Admin |
| `/user` | Admin |
| `/laporan`, `/laporan/ringkasan`, `/laporan/export` | Admin |
| `/lapor` (GET/POST) | Petugas |
| `/lapor/masuk`, `/lapor/{id}`, `/lapor/{id}/tangani` (POST) | Admin |

Perilaku saat akses tidak berhak: pengguna diarahkan ke dashboard dengan pesan
galat; khusus Admin yang membuka `/lapor`, diarahkan ke `/lapor/masuk`. Tidak ada
endpoint `POST` yang hanya mengandalkan tombol yang disembunyikan. Contoh: Admin
yang membuka `/rekening/buka` atau `/nasabah/tambah` ditolak dengan pesan
"Aksi ini hanya dapat dilakukan PETUGAS!".

Penguatan yang masih direncanakan: pengecekan terpusat lewat interceptor/filter
berbasis pola URL, respons **403** yang seragam, dan pencatatan `AKSES_DITOLAK`
ke audit log.

## Pengujian

| Program | Yang diuji |
|---------|-----------|
| `TestRekening` | Pembukaan Tabungan, Giro, Deposito |
| `TestTransaksi` | Setoran & penarikan |
| `TestTransfer` | Transfer antar Tabungan |
| `TestDeposito` | Perhitungan bunga deposito |
| `TestPencairanDeposito` | Pencairan dengan tanggal simulasi, status akhir `DITUTUP` |
| `TestLaporan` | Laporan keseluruhan bank |

Pengujian laporan Petugas dilakukan manual di browser (runtime): Petugas login,
kirim laporan, lihat riwayat di `/lapor`, lalu Admin membuka `/lapor/masuk`,
detail laporan, mengubah status ke `DIPROSES` dengan catatan, dan melihat panel
laporan di dashboard Admin. Guard juga diuji: Petugas yang membuka `/lapor/masuk`
diarahkan ke dashboard, Admin yang membuka `/lapor` diarahkan ke `/lapor/masuk`,
dan laporan yang tidak ada diarahkan kembali dengan pesan galat. Guard proses
bunga juga diuji: Petugas yang mengirim `POST /rekening/{nomor}/bunga` diarahkan
ke dashboard dan form bunga tidak tampil untuk Petugas, sedangkan Admin melihat
form tersebut.

Pengujian yang perlu ditambahkan untuk fitur baru **(rencana)**: batas ubah NIK (3 kali, dan
tidak bertambah bila NIK tidak berubah), koreksi NIK oleh Admin tanpa alasan harus ditolak,
Admin ditolak saat `pindahkanDanaBeku`, Petugas ditolak saat memproses bunga, validasi
laporan (kategori/judul/isi/nasabah), transisi status laporan, larangan transfer dari/ke
Deposito, dan akses URL Admin oleh Petugas menghasilkan 403.

Contoh (tanpa Maven):

```powershell
java -cp "out;lib\*" com.banksystem.TestTransaksi
java -cp "out;lib\*" com.banksystem.TestPencairanDeposito
java -cp "out;lib\*" com.banksystem.TestLaporan
```

Program `Test*.java` memakai service tanpa repository, sehingga berjalan
in-memory dan tidak membaca atau mengubah database MySQL. Pengujian antarmuka
web yang disebut di atas dilakukan manual; belum ada suite uji otomatis untuk
controller/template.

## Catatan Keamanan

- Password di-hash dengan **BCrypt** (`$2a$10$...`) dan salt unik per pengguna.
  Jangan pernah menyimpan password plaintext di database.
- Akun demo menggunakan password yang diketahui umum (`admin123` dan
  `petugas123`). Jangan bagikan atau ekspos aplikasi dengan kredensial ini.
  Akun Admin utama `U001` tidak dapat diubah melalui UI, sehingga proyek ini
  hanya aman digunakan sebagai demo lokal dengan data uji.
- `config/db.properties` berisi kredensial lokal. Untuk lingkungan lain, gunakan
  system property `-Ddb.user=... -Ddb.password=...` atau file konfigurasi yang
  tidak ikut di-commit.
- `System.console()` dipakai untuk masking password bila tersedia.
- Seluruh validasi penting (status, nominal, saldo, kepemilikan rekening) berada di
  layer service/model, bukan hanya di tampilan. Pemeriksaan role berada di controller
  melalui `WebAkses`.
- Query JDBC memakai `PreparedStatement` untuk mencegah SQL injection.
- Rencana penguatan: penguncian akun setelah salah password berulang, timeout session,
  dan proteksi CSRF pada formulir.

**Aplikasi ini adalah simulasi akademik, bukan sistem perbankan produksi.** Jangan
gunakan untuk menyimpan data nasabah nyata, memproses uang sungguhan, atau
mengekspos server ke internet. Aplikasi web menggunakan HTTP pada port 8080 dan
belum memiliki konfigurasi TLS/HTTPS, perlindungan CSRF, pembatasan percobaan
login, atau mekanisme session timeout yang dikonfigurasi khusus. Gunakan hanya
dengan data uji dan lingkungan terisolasi.

## Pemecahan Masalah

### Aplikasi tidak dapat tersambung ke database

1. Pastikan MySQL/MariaDB berjalan dan port pada `db.url` benar.
2. Pastikan database `banksystem` sudah dibuat dengan menjalankan
   `database/schema.sql`.
3. Periksa `db.user` dan `db.password` pada `config/db.properties`, atau jalankan
   proses dengan system property JVM.
4. Jalankan aplikasi dari root proyek agar file `config/db.properties` ditemukan.
   Jika file tidak ditemukan, `DbConfig` menggunakan nilai default.

### Tabel atau kolom tidak ditemukan

Pastikan schema diterapkan ke database `banksystem` yang sama dengan database pada
`db.url`. `schema.sql` bukan sistem migrasi dan tidak mengubah struktur tabel yang
sudah ada. Backup data, lalu lakukan migrasi/perbaikan schema secara terencana;
jangan menghapus database berisi data hanya untuk menghilangkan error.

### Login akun default gagal

Akun `admin` dan `petugas` hanya dibuat otomatis jika tabel `users` kosong.
Jika database sudah berisi baris pengguna, periksa username/status akun yang
tersimpan; aplikasi tidak akan menambahkan ulang akun default secara otomatis.

### Port 8080 sudah digunakan

Jalankan JAR dengan port alternatif:

```powershell
java -jar target\BankSystem-1.0.0.jar --server.port=8081
```

Kemudian buka `http://localhost:8081/login`.

### Build gagal

- Pastikan `java -version` menampilkan JDK 25 (LTS) atau lebih baru.
- Jalankan perintah `.\mvnw.cmd` dari root proyek.
- Pada build pertama, pastikan komputer dapat mengunduh dependency Maven.
- Jika hanya ingin menjalankan versi console tanpa Maven, ikuti bagian
  **Versi Console tanpa Maven**.

## Batasan dan Status Fitur

- Fitur yang ditandai **(rencana)** adalah spesifikasi, bukan kemampuan aplikasi
  saat ini. Contohnya pengaturan parameter rekening, audit log, dan pembatasan
  perubahan NIK.
- Website merupakan aplikasi server-rendered dengan Thymeleaf, bukan REST API
  publik atau aplikasi nasabah.
- Pengguna web saat ini tidak dapat mengubah username/password/role akun yang
  sudah ada melalui halaman kelola pengguna; fungsi perubahan tersedia di menu
  console. Akun Admin utama `U001` tetap tidak dapat diubah, dinonaktifkan, atau
  dihapus lewat aplikasi.
- `mvnw.cmd test` menjalankan fase Maven, tetapi program `Test*.java` adalah
  program manual dan bukan JUnit. Jalankan setiap kelas test dengan perintah
  `exec:java` yang tercantum di atas.
- `database/schema.sql` menyiapkan tabel baru, bukan migrasi versi schema.
- Sistem tidak dirancang untuk deployment produksi atau penanganan uang sungguhan.
