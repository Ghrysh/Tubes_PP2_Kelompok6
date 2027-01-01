package com.mycompany.pa_kelompok06.dao.impl;

import com.mycompany.pa_kelompok06.config.KoneksiDB;
import com.mycompany.pa_kelompok06.dao.LapanganDAO;
import com.mycompany.pa_kelompok06.model.Lapangan;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class LapanganDAOImpl implements LapanganDAO {

    // === TAMPIL DATA ===
    @Override
    public List<Lapangan> findAll() throws SQLException {
        List<Lapangan> list = new ArrayList<>();
        String sql = "SELECT * FROM lapangan ORDER BY kode_lapangan";
        try (Connection conn = KoneksiDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(new Lapangan(
                    rs.getInt("id_lapangan"),
                    rs.getString("kode_lapangan"),
                    rs.getString("nama_lapangan"),
                    rs.getString("jenis_lantai"),
                    rs.getString("status")
                ));
            }
        }
        return list;
    }

    // === TAMBAH, UBAH, HAPUS ===
    @Override
    public void insert(Lapangan l) throws SQLException {
        String sql = "INSERT INTO lapangan (kode_lapangan, nama_lapangan, jenis_lantai, status) VALUES (?, ?, ?, ?)";
        String sqlTarif = "INSERT INTO tarif (id_lapangan, kategori_waktu, jam_mulai, jam_selesai, harga_per_jam) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = KoneksiDB.getConnection()) {
            conn.setAutoCommit(false);
            try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                ps.setString(1, l.getKodeLapangan());
                ps.setString(2, l.getNamaLapangan());
                ps.setString(3, l.getJenisLantai());
                ps.setString(4, l.getStatus());
                ps.executeUpdate();
                try (ResultSet keys = ps.getGeneratedKeys()) {
                    if (keys.next()) {
                        int idLap = keys.getInt(1);
                        try (PreparedStatement pst = conn.prepareStatement(sqlTarif)) {
                            pst.setInt(1, idLap);
                            pst.setString(2, "SIANG");
                            pst.setString(3, "08:00:00");
                            pst.setString(4, "17:00:00");
                            pst.setDouble(5, 100000);
                            pst.executeUpdate();

                            pst.setInt(1, idLap);
                            pst.setString(2, "MALAM");
                            pst.setString(3, "17:00:00");
                            pst.setString(4, "23:00:00");
                            pst.setDouble(5, 150000);
                            pst.executeUpdate();
                        }
                    }
                }
                conn.commit();
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }
        }
    }

    @Override
    public void update(Lapangan l) throws SQLException {
        String sql = "UPDATE lapangan SET kode_lapangan = ?, nama_lapangan = ?, jenis_lantai = ?, status = ? WHERE id_lapangan = ?";
        try (Connection conn = KoneksiDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, l.getKodeLapangan());
            ps.setString(2, l.getNamaLapangan());
            ps.setString(3, l.getJenisLantai());
            ps.setString(4, l.getStatus());
            ps.setInt(5, l.getIdLapangan());
            ps.executeUpdate();
        }
    }

    @Override
    public void delete(int idLapangan) throws SQLException {
        String sql = "DELETE FROM lapangan WHERE id_lapangan = ?";
        try (Connection conn = KoneksiDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idLapangan);
            ps.executeUpdate();
        }
    }
}
