package com.mycompany.pa_kelompok06.dao.impl;

import com.mycompany.pa_kelompok06.config.KoneksiDB;
import com.mycompany.pa_kelompok06.dao.TarifDAO;
import com.mycompany.pa_kelompok06.model.Tarif;
import com.mycompany.pa_kelompok06.model.TarifMalam;
import com.mycompany.pa_kelompok06.model.TarifSiang;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Time;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

public class TarifDAOImpl implements TarifDAO {

    // === TAMPIL TARIF ===
    @Override
    public List<Tarif> findAll() throws SQLException {
        List<Tarif> list = new ArrayList<>();
        String sql = "SELECT * FROM tarif ORDER BY id_lapangan, kategori_waktu";
        try (Connection conn = KoneksiDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        }
        return list;
    }

    @Override
    public List<Tarif> findByLapangan(int idLapangan) throws SQLException {
        List<Tarif> list = new ArrayList<>();
        String sql = "SELECT * FROM tarif WHERE id_lapangan = ? ORDER BY kategori_waktu";
        try (Connection conn = KoneksiDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idLapangan);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        }
        return list;
    }

    @Override
    public Tarif cariTarif(int idLapangan, LocalTime jamMulai) throws SQLException {
        String kategori = jamMulai.isBefore(LocalTime.of(17, 0)) ? "SIANG" : "MALAM";
        String sql = "SELECT * FROM tarif WHERE id_lapangan = ? AND kategori_waktu = ?";
        try (Connection conn = KoneksiDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idLapangan);
            ps.setString(2, kategori);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        }
        return null;
    }

    @Override
    public void updateHarga(int idTarif, double hargaPerJam) throws SQLException {
        String sql = "UPDATE tarif SET harga_per_jam = ? WHERE id_tarif = ?";
        try (Connection conn = KoneksiDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setDouble(1, hargaPerJam);
            ps.setInt(2, idTarif);
            ps.executeUpdate();
        }
    }

    private Tarif mapRow(ResultSet rs) throws SQLException {
        int idTarif = rs.getInt("id_tarif");
        int idLap = rs.getInt("id_lapangan");
        String kat = rs.getString("kategori_waktu");
        LocalTime mulai = rs.getTime("jam_mulai").toLocalTime();
        LocalTime selesai = rs.getTime("jam_selesai").toLocalTime();
        double harga = rs.getDouble("harga_per_jam");
        if ("SIANG".equals(kat)) {
            return new TarifSiang(idTarif, idLap, mulai, selesai, harga);
        }
        return new TarifMalam(idTarif, idLap, mulai, selesai, harga);
    }
}