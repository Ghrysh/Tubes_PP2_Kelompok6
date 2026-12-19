# Aplikasi Penyewaan Lapangan Futsal — GOR "Arena 7" (SK-10)

**Kelompok 6 — Praktikum Pemrograman II (IF21W0508)**

## Struktur Proyek
- `database/schema.sql` : Struktur 7 tabel MySQL (`db_arena7_futsal`)
- `database/data_uji.sql` : Data uji awal (akun dummy, 3 lapangan, tarif siang/malam, transaksi contoh)
- `config/db.properties.example` : Contoh konfigurasi koneksi database
- `src/` : Kode sumber Java (Swing + JDBC + DAO + OOP)

## Cara Menjalankan
1. Jalankan MySQL (misal melalui Laragon atau service MySQL lokal).
2. Impor `database/schema.sql` lalu `database/data_uji.sql` ke MySQL.
3. Salin `config/db.properties.example` menjadi `config/db.properties` dan sesuaikan `db.user` / `db.password`.
4. Buka folder `PA_Kelompok06` di Apache NetBeans (Maven Project) lalu **Clean and Build** dan **Run**.

## Akun Uji
- **Admin:** `admin` / `admin123`
- **Petugas:** `petugas` / `petugas123`
