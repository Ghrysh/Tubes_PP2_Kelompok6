package com.mycompany.pa_kelompok06.dao.impl;

import com.mycompany.pa_kelompok06.config.KoneksiDB;
import com.mycompany.pa_kelompok06.dao.PembatalanDAO;
import com.mycompany.pa_kelompok06.model.Pembatalan;
import com.mycompany.pa_kelompok06.model.Refund;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.Timestamp;

public class PembatalanDAOImpl implements PembatalanDAO {

    // === SIMPAN PEMBATALAN & REFUND ===
    @Override
    public void simpanPembatalan(Pembatalan pb, Refund refund) throws SQLException {
        String sqlBatal = "INSERT INTO pembatalan (id_booking, id_pengguna, tanggal_batal, jarak_jam, persentase_refund, nominal_refund, alasan) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?)";
        String sqlRefund = "INSERT INTO pembayaran (id_booking, id_pengguna, jenis_pembayaran, nominal, metode_bayar, tanggal_bayar, keterangan) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?)";
        String sqlUpdateBooking = "UPDATE booking SET status_booking = 'DIBATALKAN' WHERE id_booking = ?";

        try (Connection conn = KoneksiDB.getConnection()) {
            conn.setAutoCommit(false);
            try {
                try (PreparedStatement ps = conn.prepareStatement(sqlBatal)) {
                    ps.setInt(1, pb.getIdBooking());
                    ps.setInt(2, pb.getIdPengguna());
                    ps.setTimestamp(3, Timestamp.valueOf(pb.getTanggalBatal()));
                    ps.setInt(4, pb.getJarakJam());
                    ps.setDouble(5, pb.getPersentaseRefund());
                    ps.setDouble(6, pb.getNominalRefund());
                    ps.setString(7, pb.getAlasan());
                    ps.executeUpdate();
                }

                if (refund != null && refund.getNominal() > 0) {
                    try (PreparedStatement ps = conn.prepareStatement(sqlRefund)) {
                        ps.setInt(1, refund.getIdBooking());
                        ps.setInt(2, refund.getIdPengguna());
                        ps.setString(3, refund.getJenisPembayaran());
                        ps.setDouble(4, refund.getNominal());
                        ps.setString(5, refund.getMetodeBayar());
                        ps.setTimestamp(6, Timestamp.valueOf(refund.getTanggalBayar()));
                        ps.setString(7, refund.getKeterangan());
                        ps.executeUpdate();
                    }
                }

                try (PreparedStatement ps = conn.prepareStatement(sqlUpdateBooking)) {
                    ps.setInt(1, pb.getIdBooking());
                    ps.executeUpdate();
                }

                conn.commit();
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }
        }
    }
}
