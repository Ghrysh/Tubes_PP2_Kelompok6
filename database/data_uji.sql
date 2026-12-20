USE db_arena7_futsal;

-- ==========================================
-- DATA PENGGUNA (Password: admin123 / petugas123)
-- ==========================================
INSERT INTO pengguna (username, password_hash, nama_lengkap, role, aktif) VALUES
('admin', SHA2('admin123', 256), 'Ghryshvi Taushiyah (Admin)', 'ADMIN', TRUE),
('petugas', SHA2('petugas123', 256), 'Dimas Muhammad (Petugas)', 'PETUGAS', TRUE),
('nonaktif', SHA2('nonaktif123', 256), 'Akun Nonaktif', 'PETUGAS', FALSE);

-- ==========================================
-- DATA PELANGGAN
-- ==========================================
INSERT INTO pelanggan (nama_pelanggan, no_hp, email, alamat) VALUES
('Budi Santoso', '081234567890', 'budi@email.com', 'Jl. Merdeka No. 10, Bandung'),
('Andi Wijaya', '082198765432', 'andi@email.com', 'Jl. Asia Afrika No. 45, Bandung'),
('Tim Garuda FC', '085611223344', 'garudafc@email.com', 'Jl. Soekarno Hatta No. 120, Bandung');

-- ==========================================
-- DATA LAPANGAN (3 LAPANGAN)
-- ==========================================
INSERT INTO lapangan (kode_lapangan, nama_lapangan, jenis_lantai, status) VALUES
('LAP-01', 'Lapangan 1 (Utama)', 'Rumput Sintetis', 'TERSEDIA'),
('LAP-02', 'Lapangan 2 (Vinyl)', 'Vinyl Matras', 'TERSEDIA'),
('LAP-03', 'Lapangan 3 (Indoor)', 'Interlock', 'TERSEDIA');

-- ==========================================
-- DATA TARIF SIANG & MALAM
-- ==========================================
INSERT INTO tarif (id_lapangan, kategori_waktu, jam_mulai, jam_selesai, harga_per_jam) VALUES
(1, 'SIANG', '08:00:00', '17:00:00', 100000.00),
(1, 'MALAM', '17:00:00', '23:00:00', 150000.00),
(2, 'SIANG', '08:00:00', '17:00:00', 90000.00),
(2, 'MALAM', '17:00:00', '23:00:00', 135000.00),
(3, 'SIANG', '08:00:00', '17:00:00', 85000.00),
(3, 'MALAM', '17:00:00', '23:00:00', 125000.00);

-- ==========================================
-- DATA BOOKING & PEMBAYARAN CONTOH
-- ==========================================
INSERT INTO booking (kode_booking, id_pelanggan, id_lapangan, id_pengguna, id_tarif, tanggal_main, jam_mulai, durasi_jam, total_biaya, batas_bayar_dp, status_booking) VALUES
('BK-20261218-001', 1, 1, 2, 1, CURDATE(), '10:00:00', 2, 200000.00, DATE_ADD(NOW(), INTERVAL 2 HOUR), 'TERKONFIRMASI'),
('BK-20261218-002', 2, 2, 2, 4, CURDATE(), '19:00:00', 2, 270000.00, DATE_ADD(NOW(), INTERVAL 2 HOUR), 'MENUNGGU_DP'),
('BK-20261218-003', 3, 3, 2, 6, DATE_SUB(CURDATE(), INTERVAL 1 DAY), '20:00:00', 2, 250000.00, DATE_SUB(NOW(), INTERVAL 1 DAY), 'LUNAS');

INSERT INTO pembayaran (id_booking, id_pengguna, jenis_pembayaran, nominal, metode_bayar, keterangan) VALUES
(1, 2, 'DP', 100000.00, 'QRIS', 'DP 50% booking Lapangan 1'),
(3, 2, 'DP', 100000.00, 'TRANSFER', 'DP booking Lapangan 3'),
(3, 2, 'PELUNASAN', 150000.00, 'TUNAI', 'Pelunasan Lapangan 3');
