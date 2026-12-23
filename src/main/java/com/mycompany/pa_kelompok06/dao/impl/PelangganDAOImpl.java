package com.mycompany.pa_kelompok06.dao.impl;

import com.mycompany.pa_kelompok06.config.KoneksiDB;
import com.mycompany.pa_kelompok06.dao.PelangganDAO;
import com.mycompany.pa_kelompok06.model.Pelanggan;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class PelangganDAOImpl implements PelangganDAO {

    // === TAMPIL DATA ===
    @Override
    public List<Pelanggan> findAll() throws SQLException {
        List<Pelanggan> list = new ArrayList<>();
        String sql = "SELECT * FROM pelanggan ORDER BY nama_pelanggan";
        try (Connection conn = KoneksiDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(new Pelanggan(
                    rs.getInt("id_pelanggan"),
                    rs.getString("nama_pelanggan"),
                    rs.getString("no_hp"),
                    rs.getString("email"),
                    rs.getString("alamat")
                ));
            }
        }
        return list;
    }

    // === TAMBAH, UBAH, HAPUS ===
    @Override
    public void insert(Pelanggan p) throws SQLException {
        String sql = "INSERT INTO pelanggan (nama_pelanggan, no_hp, email, alamat) VALUES (?, ?, ?, ?)";
        try (Connection conn = KoneksiDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, p.getNamaPelanggan());
            ps.setString(2, p.getNoHp());
            ps.setString(3, p.getEmail());
            ps.setString(4, p.getAlamat());
            ps.executeUpdate();
        }
    }

    @Override
    public void update(Pelanggan p) throws SQLException {
        String sql = "UPDATE pelanggan SET nama_pelanggan = ?, no_hp = ?, email = ?, alamat = ? WHERE id_pelanggan = ?";
        try (Connection conn = KoneksiDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, p.getNamaPelanggan());
            ps.setString(2, p.getNoHp());
            ps.setString(3, p.getEmail());
            ps.setString(4, p.getAlamat());
            ps.setInt(5, p.getIdPelanggan());
            ps.executeUpdate();
        }
    }

    @Override
    public void delete(int idPelanggan) throws SQLException {
        String sql = "DELETE FROM pelanggan WHERE id_pelanggan = ?";
        try (Connection conn = KoneksiDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idPelanggan);
            ps.executeUpdate();
        }
    }
}
