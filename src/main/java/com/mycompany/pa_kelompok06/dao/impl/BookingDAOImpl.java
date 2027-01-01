package com.mycompany.pa_kelompok06.dao.impl;

import com.mycompany.pa_kelompok06.config.KoneksiDB;
import com.mycompany.pa_kelompok06.dao.BookingDAO;
import com.mycompany.pa_kelompok06.model.Booking;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Time;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class BookingDAOImpl implements BookingDAO {

    // === CEK BENTROK JADWAL ===
    @Override
    public boolean cekBentrok(int idLapangan, LocalDate tanggal, LocalTime jamMulai, int durasiJam) throws SQLException {
        LocalTime jamSelesai = jamMulai.plusHours(durasiJam);
        String sql = "SELECT COUNT(*) FROM booking "
                + "WHERE id_lapangan = ? AND tanggal_main = ? "
                + "AND status_booking IN ('MENUNGGU_DP', 'TERKONFIRMASI', 'LUNAS') "
                + "AND jam_mulai < ? AND ADDTIME(jam_mulai, SEC_TO_TIME(durasi_jam * 3600)) > ?";
        try (Connection conn = KoneksiDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idLapangan);
            ps.setDate(2, Date.valueOf(tanggal));
            ps.setTime(3, Time.valueOf(jamSelesai));
            ps.setTime(4, Time.valueOf(jamMulai));
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }
        }
        return false;
    }

    // === SIMPAN BOOKING ===
    @Override
    public void simpan(Booking b) throws SQLException {
        String sql = "INSERT INTO booking (kode_booking, id_pelanggan, id_lapangan, id_pengguna, id_tarif, "
                + "tanggal_main, jam_mulai, durasi_jam, total_biaya, batas_bayar_dp, status_booking) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = KoneksiDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, b.getKodeBooking());
            ps.setInt(2, b.getIdPelanggan());
            ps.setInt(3, b.getIdLapangan());
            ps.setInt(4, b.getIdPengguna());
            ps.setInt(5, b.getIdTarif());
            ps.setDate(6, Date.valueOf(b.getTanggalMain()));
            ps.setTime(7, Time.valueOf(b.getJamMulai()));
            ps.setInt(8, b.getDurasiJam());
            ps.setDouble(9, b.getTotalBiaya());
            ps.setTimestamp(10, Timestamp.valueOf(b.getBatasBayarDp()));
            ps.setString(11, b.getStatusBooking());
            ps.executeUpdate();
        }
    }

    // === PENCARIAN & FILTER LANGSUNG KE MYSQL ===
    @Override
    public List<Booking> findByStatus(String status) throws SQLException {
        return cariJadwal(null, null, status, null);
    }

    @Override
    public List<Booking> cariJadwal(LocalDate tanggal, Integer idLapangan, String status, String keyword) throws SQLException {
        List<Booking> list = new ArrayList<>();
        StringBuilder sql = new StringBuilder(
            "SELECT b.*, p.nama_pelanggan, l.nama_lapangan, t.kategori_waktu "
            + "FROM booking b "
            + "JOIN pelanggan p ON b.id_pelanggan = p.id_pelanggan "
            + "JOIN lapangan l ON b.id_lapangan = l.id_lapangan "
            + "JOIN tarif t ON b.id_tarif = t.id_tarif "
            + "WHERE 1=1 "
        );
        List<Object> params = new ArrayList<>();

        if (tanggal != null) {
            sql.append("AND b.tanggal_main = ? ");
            params.add(Date.valueOf(tanggal));
        }
        if (idLapangan != null) {
            sql.append("AND b.id_lapangan = ? ");
            params.add(idLapangan);
        }
        if (status != null && !status.isEmpty() && !"SEMUA".equals(status)) {
            sql.append("AND b.status_booking = ? ");
            params.add(status);
        }
        if (keyword != null && !keyword.trim().isEmpty()) {
            sql.append("AND (b.kode_booking LIKE ? OR p.nama_pelanggan LIKE ?) ");
            String pattern = "%" + keyword.trim() + "%";
            params.add(pattern);
            params.add(pattern);
        }
        sql.append("ORDER BY b.tanggal_main DESC, b.jam_mulai ASC");

        try (Connection conn = KoneksiDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) {
                ps.setObject(i + 1, params.get(i));
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        }
        return list;
    }

    // === UPDATE STATUS & AUTO-BATAL ===
    @Override
    public void updateStatus(int idBooking, String statusBaru) throws SQLException {
        String sql = "UPDATE booking SET status_booking = ? WHERE id_booking = ?";
        try (Connection conn = KoneksiDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, statusBaru);
            ps.setInt(2, idBooking);
            ps.executeUpdate();
        }
    }

    @Override
    public int prosesAutoBatal() throws SQLException {
        String sql = "UPDATE booking SET status_booking = 'BATAL_OTOMATIS' "
                + "WHERE status_booking = 'MENUNGGU_DP' AND batas_bayar_dp < NOW()";
        try (Connection conn = KoneksiDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            return ps.executeUpdate();
        }
    }

    @Override
    public String generateKodeBooking() throws SQLException {
        String tgl = LocalDate.now().format(DateTimeFormatter.BASIC_ISO_DATE);
        String prefix = "BK-" + tgl + "-";
        String sql = "SELECT COUNT(*) FROM booking WHERE kode_booking LIKE ?";
        try (Connection conn = KoneksiDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, prefix + "%");
            try (ResultSet rs = ps.executeQuery()) {
                int urut = 1;
                if (rs.next()) {
                    urut = rs.getInt(1) + 1;
                }
                return prefix + String.format("%03d", urut);
            }
        }
    }

    private Booking mapRow(ResultSet rs) throws SQLException {
        Booking b = new Booking();
        b.setIdBooking(rs.getInt("id_booking"));
        b.setKodeBooking(rs.getString("kode_booking"));
        b.setIdPelanggan(rs.getInt("id_pelanggan"));
        b.setIdLapangan(rs.getInt("id_lapangan"));
        b.setIdPengguna(rs.getInt("id_pengguna"));
        b.setIdTarif(rs.getInt("id_tarif"));
        b.setTanggalMain(rs.getDate("tanggal_main").toLocalDate());
        b.setJamMulai(rs.getTime("jam_mulai").toLocalTime());
        b.setDurasiJam(rs.getInt("durasi_jam"));
        b.setTotalBiaya(rs.getDouble("total_biaya"));
        b.setBatasBayarDp(rs.getTimestamp("batas_bayar_dp").toLocalDateTime());
        b.setStatusBooking(rs.getString("status_booking"));
        b.setDibuatPada(rs.getTimestamp("dibuat_pada").toLocalDateTime());
        b.setNamaPelanggan(rs.getString("nama_pelanggan"));
        b.setNamaLapangan(rs.getString("nama_lapangan"));
        b.setKategoriTarif(rs.getString("kategori_waktu"));
        return b;
    }
}