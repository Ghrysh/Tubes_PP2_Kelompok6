CREATE DATABASE IF NOT EXISTS db_arena7_futsal;
USE db_arena7_futsal;

-- ==========================================
-- TABEL MASTER
-- ==========================================

CREATE TABLE IF NOT EXISTS pengguna (
    id_pengguna INT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    nama_lengkap VARCHAR(100) NOT NULL,
    role ENUM('ADMIN', 'PETUGAS') NOT NULL,
    aktif BOOLEAN NOT NULL DEFAULT TRUE
);

CREATE TABLE IF NOT EXISTS pelanggan (
    id_pelanggan INT AUTO_INCREMENT PRIMARY KEY,
    nama_pelanggan VARCHAR(100) NOT NULL,
    no_hp VARCHAR(20) NOT NULL,
    email VARCHAR(100),
    alamat TEXT
);

CREATE TABLE IF NOT EXISTS lapangan (
    id_lapangan INT AUTO_INCREMENT PRIMARY KEY,
    kode_lapangan VARCHAR(10) NOT NULL UNIQUE,
    nama_lapangan VARCHAR(50) NOT NULL,
    jenis_lantai VARCHAR(30) NOT NULL,
    status ENUM('TERSEDIA', 'PERAWATAN') NOT NULL DEFAULT 'TERSEDIA'
);

CREATE TABLE IF NOT EXISTS tarif (
    id_tarif INT AUTO_INCREMENT PRIMARY KEY,
    id_lapangan INT NOT NULL,
    kategori_waktu ENUM('SIANG', 'MALAM') NOT NULL,
    jam_mulai TIME NOT NULL,
    jam_selesai TIME NOT NULL,
    harga_per_jam DECIMAL(12,2) NOT NULL,
    FOREIGN KEY (id_lapangan) REFERENCES lapangan(id_lapangan) ON DELETE CASCADE
);

-- ==========================================
-- TABEL TRANSAKSI
-- ==========================================

CREATE TABLE IF NOT EXISTS booking (
    id_booking INT AUTO_INCREMENT PRIMARY KEY,
    kode_booking VARCHAR(20) NOT NULL UNIQUE,
    id_pelanggan INT NOT NULL,
    id_lapangan INT NOT NULL,
    id_pengguna INT NOT NULL,
    id_tarif INT NOT NULL,
    tanggal_main DATE NOT NULL,
    jam_mulai TIME NOT NULL,
    durasi_jam INT NOT NULL,
    total_biaya DECIMAL(12,2) NOT NULL,
    batas_bayar_dp DATETIME NOT NULL,
    status_booking ENUM('MENUNGGU_DP', 'TERKONFIRMASI', 'LUNAS', 'DIBATALKAN', 'BATAL_OTOMATIS') NOT NULL DEFAULT 'MENUNGGU_DP',
    dibuat_pada DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (id_pelanggan) REFERENCES pelanggan(id_pelanggan),
    FOREIGN KEY (id_lapangan) REFERENCES lapangan(id_lapangan),
    FOREIGN KEY (id_pengguna) REFERENCES pengguna(id_pengguna),
    FOREIGN KEY (id_tarif) REFERENCES tarif(id_tarif)
);

CREATE TABLE IF NOT EXISTS pembayaran (
    id_pembayaran INT AUTO_INCREMENT PRIMARY KEY,
    id_booking INT NOT NULL,
    id_pengguna INT NOT NULL,
    jenis_pembayaran ENUM('DP', 'PELUNASAN', 'REFUND') NOT NULL,
    nominal DECIMAL(12,2) NOT NULL,
    metode_bayar ENUM('TUNAI', 'TRANSFER', 'QRIS') NOT NULL,
    tanggal_bayar DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    keterangan VARCHAR(255),
    FOREIGN KEY (id_booking) REFERENCES booking(id_booking),
    FOREIGN KEY (id_pengguna) REFERENCES pengguna(id_pengguna)
);

-- ==========================================
-- TABEL PEMBATALAN
-- ==========================================

CREATE TABLE IF NOT EXISTS pembatalan (
    id_pembatalan INT AUTO_INCREMENT PRIMARY KEY,
    id_booking INT NOT NULL UNIQUE,
    id_pengguna INT NOT NULL,
    tanggal_batal DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    jarak_jam INT NOT NULL,
    persentase_refund DECIMAL(5,2) NOT NULL,
    nominal_refund DECIMAL(12,2) NOT NULL,
    alasan TEXT,
    FOREIGN KEY (id_booking) REFERENCES booking(id_booking),
    FOREIGN KEY (id_pengguna) REFERENCES pengguna(id_pengguna)
);
