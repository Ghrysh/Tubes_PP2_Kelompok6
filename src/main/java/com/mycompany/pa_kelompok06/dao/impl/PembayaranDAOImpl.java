package com.mycompany.pa_kelompok06.dao.impl;

import com.mycompany.pa_kelompok06.config.KoneksiDB;
import com.mycompany.pa_kelompok06.dao.PembayaranDAO;
import com.mycompany.pa_kelompok06.model.Pembayaran;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;

public class PembayaranDAOImpl implements PembayaranDAO {

    // === SIMPAN PEMBAYARAN POLIMORFIK ===
    @Override
    public void simpan(Pembayaran p) throws SQLException {
        try (Connection conn = KoneksiDB.getConnection()) {
            insertPembayaran(conn, p);
        }
    }

    @Override
    public void simpanDanKonfirmasiDP(Pembayaran dp) throws SQLException {
        prosesDenganStatus(dp, "TERKONFIRMASI");
    }

    @Override
    public void simpanDanLunasi(Pembayaran pelunasan) throws SQLException {
        prosesDenganStatus(pelunasan, "LUNAS");
    }

    @Override
    public double getTotalDpByBooking(int idBooking) throws SQLException {
        String sql = "SELECT COALESCE(SUM(nominal), 0) FROM pembayaran WHERE id_booking = ? AND jenis_pembayaran = 'DP'";
        try (Connection conn = KoneksiDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idBooking);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getDouble(1);
                }
            }
        }
        return 0;
    }

    private void prosesDenganStatus(Pembayaran p, String statusBookingBaru) throws SQLException {
        String sqlUpdate = "UPDATE booking SET status_booking = ? WHERE id_booking = ?";
        try (Connection conn = KoneksiDB.getConnection()) {
            conn.setAutoCommit(false);
            try {
                insertPembayaran(conn, p);
                try (PreparedStatement ps = conn.prepareStatement(sqlUpdate)) {
                    ps.setString(1, statusBookingBaru);
                    ps.setInt(2, p.getIdBooking());
                    ps.executeUpdate();
                }
                conn.commit();
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }
        }
    }

    private void insertPembayaran(Connection conn, Pembayaran p) throws SQLException {
        String sql = "INSERT INTO pembayaran (id_booking, id_pengguna, jenis_pembayaran, nominal, metode_bayar, tanggal_bayar, keterangan) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, p.getIdBooking());
            ps.setInt(2, p.getIdPengguna());
            ps.setString(3, p.getJenisPembayaran());
            ps.setDouble(4, p.getNominal());
            ps.setString(5, p.getMetodeBayar());
            ps.setTimestamp(6, Timestamp.valueOf(p.getTanggalBayar()));
            ps.setString(7, p.getKeterangan());
            ps.executeUpdate();
        }
    }
}
