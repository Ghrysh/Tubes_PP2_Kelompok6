# Product Requirements Document (PRD)
## Aplikasi Desktop Penyewaan Lapangan Futsal — GOR "Arena 7"

**Mata Kuliah:** IF21W0508 – Praktikum Pemrograman II  
**Dosen Pengampu:** Wanda Gusdya Purnama, S.T., M.T.  
**Studi Kasus:** SK-10 – Penyewaan Lapangan Futsal  
**Kelompok:** Kelompok 6  
**Target Pengumpulan:** 4–8 Januari 2027 (`PA_Kelompok06.zip`)

### Anggota Tim
| No | Nama | NIM | Peran Utama | Modul End-to-End |
| :--- | :--- | :--- | :--- | :--- |
| 1 | Ghryshvi Taushiyah Dzickra | 243040086 | Ketua, Arsitek Proyek & Integrator GitHub | F1 (Autentikasi & Role), Master Data, P1 (Booking) |
| 2 | Dimas Muhammad Fadhil | 243040023 | Lead Basis Data & Skema SQL | P2 (Pembayaran DP & Auto-Batal), F5 (Pencarian DB) |
| 3 | Destrian Graha Pratama | 243040069 | Lead OOP & Quality Assurance (QA) | P3 (Pelunasan & Tarif Siang/Malam), F4 (Validasi) |
| 4 | Julvah Dwi Sovia | 253040101 | Lead Dokumentasi & Laporan | P4 (Pembatalan/Refund), F6 (Laporan Berparameter) |

---

## 1. Latar Belakang & Tujuan Produk

### 1.1 Masalah yang Diselesaikan
GOR "Arena 7" memiliki 3 lapangan futsal dan selama ini masih menerima pemesanan (booking) melalui chat secara manual. Hal ini menimbulkan beberapa masalah operasional:
* Jadwal pemakaian lapangan sering **bentrok** karena pengecekan slot dilakukan manual.
* Pencatatan **DP, pelunasan, dan pembedaan tarif siang/malam** tidak terstruktur.
* Sulit melacak booking yang belum dibayar DP melewati batas waktu.
* Perhitungan **pembatalan dan refund** tidak terdokumentasi dengan jelas, dan rekap pendapatan maupun tingkat okupansi lapangan sulit dibuat.

### 1.2 Tujuan Produk
1. Mencegah bentrok jadwal pemesanan pada 3 lapangan futsal melalui validasi slot di basis data.
2. Mengelola siklus status booking secara otomatis dan konsisten (*Menunggu DP → Terkonfirmasi → Lunas / Dibatalkan / Batal Otomatis*).
3. Memisahkan dan menghitung tarif sewa berdasarkan jam **Siang** dan **Malam** serta mencatat pembayaran DP, Pelunasan, dan Refund.
4. Menyediakan fitur pencarian data langsung ke basis data dan laporan berparameter (okupansi/pendapatan) lengkap dengan pratinjau dan cetak Swing.

### 1.3 Ruang Lingkup & Batasan
* **Termasuk:** Autentikasi pengguna (Admin & Petugas), pengelolaan data master (lapangan, pelanggan, tarif), transaksi booking, pembayaran DP & auto-batal, pelunasan, pembatalan/refund, pencarian jadwal dari MySQL, dan laporan berparameter cetak Swing.
* **Tidak Termasuk:** Pembayaran otomatis melalui *payment gateway* online, notifikasi WhatsApp/SMS otomatis, dan akses aplikasi berbasis web/mobile.

---

## 2. Aktor & Hak Akses (F1)

| Peran | Deskripsi | Hak Akses Utama |
| :--- | :--- | :--- |
| **Admin** | Pengelola/pemilik GOR Arena 7 | Login/logout, kelola data pengguna, kelola data lapangan & tarif, seluruh fitur transaksi (Booking, DP, Pelunasan, Pembatalan), pencarian data, dan akses penuh Laporan Berparameter. |
| **Petugas** | Staf operasional/front desk | Login/logout, kelola data pelanggan, transaksi harian (Booking, DP, Pelunasan, Pembatalan), pencarian jadwal/booking, dan melihat/mencetak laporan operasional harian. |

**Aturan Autentikasi (F1):**
* Login memvalidasi `username` dan `password_hash` ke tabel `pengguna` di MySQL.
* Kata sandi **wajib disimpan dalam bentuk hash** (bukan *plain text*).
* Akun non-aktif (`aktif = false`) atau kredensial salah ditolak dengan pesan kesalahan yang jelas tanpa membuat aplikasi crash.

---

## 3. Alur Proses Bisnis Saling Terkait (F2)

Aplikasi harus menjalankan minimal **4 proses bisnis yang saling memengaruhi data di basis data**:

| Kode | Proses Bisnis | Aktor | Aturan Bisnis & Dampak Data | Keterkaitan |
| :--- | :--- | :--- | :--- | :--- |
| **P1** | **Booking Jadwal** | Admin, Petugas | Pelanggan memilih lapangan, tanggal main, jam mulai, dan durasi. Sistem mengecek slot di tabel `booking` (status aktif: `MENUNGGU_DP`, `TERKONFIRMASI`, `LUNAS`) dan status `lapangan` (`TERSEDIA`). Jika bentrok atau lapangan sedang `PERAWATAN`, booking ditolak. Jika valid, data tersimpan dengan status `MENUNGGU_DP` dan `batas_bayar_dp` terisi. | Dipengaruhi oleh hasil P2 (auto-batal) dan P4 (pembatalan membebaskan slot). |
| **P2** | **Pembayaran DP & Auto-Batal** | Admin, Petugas | Pelanggan membayar uang muka (DP). Sistem mencatat ke tabel `pembayaran` (`jenis_pembayaran = 'DP'`) dan mengubah `status_booking` menjadi `TERKONFIRMASI`. Booking berstatus `MENUNGGU_DP` yang melewati `batas_bayar_dp` otomatis diubah statusnya menjadi `BATAL_OTOMATIS` sehingga slotnya kembali tersedia. | Mengubah status booking dari P1 dan menjadi syarat sebelum P3/P4. |
| **P3** | **Pelunasan** | Admin, Petugas | Saat hari main, pelanggan melunasi sisa tagihan (`total_biaya - total_DP`). Tarif dihitung sesuai kategori jam **Siang** atau **Malam**. Sistem mencatat ke `pembayaran` (`jenis_pembayaran = 'PELUNASAN'`) dan mengubah `status_booking` menjadi `LUNAS`. | Mengambil referensi booking `TERKONFIRMASI` dan nominal DP dari P2. |
| **P4** | **Pembatalan & Refund** | Admin, Petugas | Jika pelanggan membatalkan booking berstatus `TERKONFIRMASI`, sistem menghitung `jarak_jam` antara waktu batal dan waktu main untuk menentukan `persentase_refund` dan `nominal_refund` (dari DP yang sudah masuk). Sistem mencatat ke tabel `pembatalan`, mencatat arus keluar ke `pembayaran` (`jenis_pembayaran = 'REFUND'`), dan mengubah `status_booking` menjadi `DIBATALKAN`. | Mengubah status booking dari P2 dan mengembalikan ketersediaan slot untuk P1. |

### Aturan Bisnis Tarif & Refund (Rekomendasi Default)
* **Kategori Tarif:**
  * **Siang:** `08:00` – `17:00`
  * **Malam:** `17:00` – `23:00`
* **Aturan DP:** Minimal misalnya 30%–50% dari `total_biaya`, batas waktu bayar misalnya 2 jam setelah dibuat (atau H-1 sebelum main).
* **Aturan Refund (berdasarkan jarak jam sebelum waktu main):**
  * `jarak_jam >= 24 jam`: refund 75% dari DP
  * `12 jam <= jarak_jam < 24 jam`: refund 50% dari DP
  * `jarak_jam < 12 jam`: refund 0% (DP hangus, status tetap `DIBATALKAN` agar slot terbuka kembali)

---

## 4. Spesifikasi Fungsional Minimum (F1–F6)

| Kode | Fitur Wajib | Kriteria Penerimaan |
| :--- | :--- | :--- |
| **F1** | Identifikasi & Autentikasi | Login dengan `username` & password hash terhadap DB; minimal 2 peran (`ADMIN`, `PETUGAS`); navigasi menu menyesuaikan peran. |
| **F2** | Empat Proses Bisnis Terkait | P1 (Booking), P2 (DP & Auto-Batal), P3 (Pelunasan), P4 (Pembatalan/Refund) saling mengubah status dan data di DB. |
| **F3** | Basis Data Relasional | Minimal 4 tabel berelasi PK/FK (dirancang 7 tabel: `pengguna`, `pelanggan`, `lapangan`, `tarif`, `booking`, `pembayaran`, `pembatalan`) dengan tabel transaksi `booking` & `pembayaran`. |
| **F4** | Validasi Masukan | Validasi field wajib (tidak boleh kosong), format angka/tanggal/no HP/email, batas nilai (durasi > 0, nominal >= 0, tidak melebihi sisa tagihan), serta pencegahan data ganda/slot bentrok. Pesan kesalahan jelas dan aplikasi tidak crash. |
| **F5** | Pencarian | Pencarian/filter data jadwal atau booking (berdasarkan tanggal, nama pelanggan, kode booking, atau status) dijalankan langsung ke MySQL melalui query DAO (`PreparedStatement`), bukan memfilter `List` di memori. Menangani kondisi hasil kosong dengan pesan informatif. |
| **F6** | Laporan Berparameter | Laporan **Okupansi per Lapangan per Periode** dan/atau **Pendapatan per Rentang Tanggal** melalui DAO. Mengubah parameter (rentang tanggal / lapangan / jenis pembayaran) menghasilkan data dan total yang berbeda sesuai aturan bisnis. Tersedia **pratinjau** dan **cetak Swing**. |

---

## 5. Spesifikasi Teknis & Arsitektur

### 5.1 Lingkungan & Teknologi yang Diizinkan
* **Bahasa & Platform:** Java SE Desktop (JDK sesuai `pom.xml` / disepakati tim, mis. JDK 21 atau 26)
* **GUI:** Java Swing (tanpa library UI eksternal di luar materi kelas)
* **Basis Data:** MySQL (dijalankan melalui Laragon di Windows atau Docker/MySQL di Linux saat pengembangan; wajib diuji di Laragon)
* **Driver:** MySQL Connector/J (JDBC)
* **Cetak Laporan:** Fasilitas cetak bawaan Java Swing (`Printable` / `JTable.print` / komponen pratinjau Swing)

### 5.2 Struktur Paket yang Disarankan
* `model` — Kelas entitas dan hierarki OOP (`Pengguna`, `Pelanggan`, `Lapangan`, `Tarif`, `TarifSiang`, `TarifMalam`, `Booking`, `Pembayaran`, `DP`, `Pelunasan`, `Refund`, `Pembatalan`)
* `dao` & `dao.impl` — Interface DAO dan implementasi JDBC dengan `PreparedStatement`
* `view` — Form Java Swing (tidak boleh berisi query SQL langsung)
* `util` / `config` — `KoneksiDB` (membaca `db.properties`), `PasswordUtil`, `ValidasiUtil`
* `report` — Kelas pembantu pratinjau dan cetak laporan Swing

### 5.3 Aturan Integrasi GUI, Keamanan & Konfigurasi
1. **Pola DAO & Keamanan Query:** Seluruh query SQL berada di kelas `dao.impl`, terpisah dari GUI, dan **wajib menggunakan `PreparedStatement`** (dilarang menggabungkan string SQL untuk input pengguna).
2. **Konfigurasi Kredensial:** Kredensial DB dibaca dari file `db.properties` (dikecualikan di `.gitignore`). Yang dikumpulkan dan masuk GitHub hanya `config/db.properties.example` tanpa kata sandi asli.
3. **Concurrency Swing:** Akses basis data yang dipicu dari GUI dijalankan melalui **`SwingWorker`**; pembacaan field input dan pembaruan tampilan (`JTable`, label, dialog pesan) dilakukan pada **Event Dispatch Thread (EDT)**. Pesan sukses hanya muncul setelah operasi penyimpanan ke DB terkonfirmasi berhasil.

### 5.4 Rancangan 5 Konsep OOP (Wajib untuk Bab 4.1)
| Konsep OOP | Target Implementasi pada SK-10 | Peran & Perilaku Bermakna |
| :--- | :--- | :--- |
| **Enkapsulasi** | Seluruh kelas di paket `model` (`Booking`, `Pembayaran`, `Lapangan`, dll.) | Atribut `private`, validasi perubahan state/nilai melalui getter/setter dan method bisnis (misal mencegah perubahan status ilegal atau nominal negatif). |
| **Abstraksi** | `abstract class Pembayaran` | Mendefinisikan kontrak dan atribut umum setiap transaksi keuangan (`idBooking`, `nominal`, `tanggalBayar`, method abstrak `hitungNominal()` / `getJenis()`). |
| **Pewarisan** | `DP`, `Pelunasan`, `Refund` *extends* `Pembayaran` | Masing-masing mewarisi atribut dasar `Pembayaran` dengan aturan perhitungan nominal dan jenis transaksi masing-masing. |
| **Interface** | `interface Tarif` diimplementasikan oleh `TarifSiang` & `TarifMalam` | Kontrak perhitungan biaya sewa lapangan (`hitungTarif(int durasi)` atau berbasis rentang jam) sesuai kategori waktu. |
| **Polimorfisme** | Pemanggilan melalui tipe umum `Pembayaran` atau `Tarif` di layer DAO/form transaksi | Satu method pemroses transaksi menerima objek `Pembayaran` dan mengeksekusi perilaku spesifik (`DP`, `Pelunasan`, atau `Refund`) sesuai objek nyatanya. |

---

## 6. Kebutuhan Antarmuka (Wireframe / Form Utama)

Minimal form Swing yang perlu disediakan:
1. **Form Login (`FormLogin`):** Input username & password, tombol Login, pesan error jika gagal.
2. **Menu Utama (`MenuUtama`):** Menampilkan identitas pengguna & role, navigasi ke Master Data, Booking, DP, Pelunasan, Pembatalan, Pencarian, Laporan, serta tombol Logout.
3. **Form Master Lapangan & Pelanggan:** Tambah, ubah, lihat daftar lapangan (3 lapangan + status) dan pelanggan.
4. **Form Booking (`FormBooking`):** Pilih pelanggan, lapangan, tanggal, jam mulai, durasi; cek bentrok jadwal; hitung estimasi biaya; simpan booking.
5. **Form Pembayaran DP (`FormPembayaranDP`):** Daftar booking `MENUNGGU_DP`, tombol cek/proses auto-batal yang lewat batas waktu, input nominal & metode bayar DP.
6. **Form Pelunasan (`FormPelunasan`):** Pilih booking `TERKONFIRMASI`, tampilkan rincian total biaya (tarif siang/malam), DP yang sudah dibayar, dan sisa tagihan; simpan pelunasan.
7. **Form Pembatalan (`FormPembatalan`):** Pilih booking `TERKONFIRMASI`, hitung otomatis jarak jam, persentase & nominal refund, input alasan, simpan pembatalan & bebaskan slot.
8. **Form Pencarian Jadwal (`FormPencarianJadwal`):** Filter berdasarkan tanggal, lapangan, status, atau kata kunci nama/kode booking langsung ke MySQL + tabel hasil.
9. **Form Laporan (`FormLaporan`):** Pilih parameter (rentang tanggal awal–akhir, lapangan, jenis laporan), tampilkan tabel data & ringkasan total, tombol **Pratinjau** dan **Cetak**.

---

## 7. Rencana Pengujian Minimum (12 Kasus Uji — Bab V)

| ID | Fitur | Skenario Uji |
| :--- | :--- | :--- |
| **UJ-01** | F1 Login | Login menggunakan akun valid (`admin` / `petugas`) → berhasil masuk sesuai hak akses. |
| **UJ-02** | F1 Login | Login menggunakan kata sandi salah → ditolak dengan pesan error jelas. |
| **UJ-03** | F4 Validasi | Input format salah (misal huruf pada field durasi/nominal) → muncul pesan validasi, aplikasi tidak crash. |
| **UJ-04** | F2 Proses Bisnis | Jalankan alur berurutan: Booking (P1) → Bayar DP (P2) → Pelunasan (P3) → cek status `LUNAS` & data pembayaran. |
| **UJ-05** | F3 Persistensi | Tutup dan buka ulang aplikasi → data booking dan pembayaran tetap tersimpan di MySQL. |
| **UJ-06** | F4 Batas Nilai | Input nilai tepat di batas aturan (misal durasi minimum 1 jam / pelunasan tepat sesuai sisa tagihan) → diterima. |
| **UJ-07** | F4 Di Luar Batas | Input booking pada slot yang bentrok atau durasi <= 0 → ditolak dengan pesan jelas. |
| **UJ-08** | F5 Pencarian | Cari booking berdasarkan tanggal/nama yang ada di DB → data tampil sesuai hasil query. |
| **UJ-09** | F5 Pencarian | Cari kata kunci yang tidak ada di DB → tabel kosong dengan pesan "Data tidak ditemukan" tanpa error. |
| **UJ-10** | F6 Laporan | Tampilkan laporan pendapatan/okupansi dengan parameter rentang tanggal A → tampil data & total yang sesuai. |
| **UJ-11** | F6 Laporan | Ubah ke parameter rentang tanggal B → hasil data & total berubah sesuai isi DB, pratinjau & cetak berfungsi. |
| **UJ-12** | F2–F6 End-to-End | Alur lengkap Booking (P1) → DP (P2) → Pembatalan/Refund (P4) → cek slot kembali bisa dibooking & refund tercatat di laporan. |

---

## 8. Checklist Berkas Pengumpulan (`PA_Kelompok06.zip`)

* `source/` — Proyek lengkap NetBeans/Maven yang dapat di-build & dijalankan.
* `database/schema.sql` — Struktur 7 tabel (tanpa data).
* `database/data_uji.sql` — Data uji sintetis (akun dummy, 3 lapangan, tarif siang/malam, transaksi contoh).
* `config/db.properties.example` — Contoh konfigurasi koneksi DB tanpa kata sandi asli.
* `dist/` — File `.jar` yang dapat dijalankan beserta driver JDBC MySQL.
* `dokumen/`:
  * `Laporan_PA_Kelompok06.pdf` (mengikuti template resmi, halaman petunjuk dihapus).
  * `proposal_desain.pdf`
  * `presentasi.pdf` / `.pptx`
  * `backlog.pdf` / `.xlsx`
  * `log_kontribusi.pdf` / `.xlsx`
  * `refleksi/` (4 file, masing-masing 1 halaman per anggota)
* `riwayat_repo.txt` — Link repositori GitHub + hasil `git log --pretty=format:"%h %an %ad %s" --date=short` & `git shortlog -sn`.
* `link_video.txt` — Link video YouTube (Public/Unlisted, durasi 10–20 menit, judul `[PP2] Proyek Akhir – Kelompok 6 – <Nama Aplikasi>`).
* `README.md` — Identitas anggota, deskripsi kasus, versi JDK/IDE/Laragon/MySQL/Connector-J, cara impor SQL, konfigurasi, build/run, dan akun dummy pengujian.
