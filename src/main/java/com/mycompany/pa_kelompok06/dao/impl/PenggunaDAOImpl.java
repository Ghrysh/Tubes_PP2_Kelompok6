package com.mycompany.pa_kelompok06.dao.impl;

import com.mycompany.pa_kelompok06.config.KoneksiDB;
import com.mycompany.pa_kelompok06.dao.PenggunaDAO;
import com.mycompany.pa_kelompok06.model.Pengguna;
import com.mycompany.pa_kelompok06.util.PasswordUtil;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class PenggunaDAOImpl implements PenggunaDAO {

    // === LOGIN ===
    @Override
    public Pengguna login(String username, String password) throws SQLException {
        String sql = "SELECT * FROM pengguna WHERE username = ?";
        try (Connection conn = KoneksiDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    String hash = rs.getString("password_hash");
                    if (!PasswordUtil.verifikasi(password, hash)) {
                        return null;
                    }
                    if (!rs.getBoolean("aktif")) {
                        throw new SQLException("Akun non-aktif. Hubungi Admin.");
                    }
                    return mapRow(rs);
                }
            }
        }
        return null;
    }

    // === CRUD PENGGUNA ===
    @Override
    public List<Pengguna> findAll() throws SQLException {
        List<Pengguna> list = new ArrayList<>();
        String sql = "SELECT * FROM pengguna ORDER BY id_pengguna";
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
    public void insert(Pengguna p) throws SQLException {
        String sql = "INSERT INTO pengguna (username, password_hash, nama_lengkap, role, aktif) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = KoneksiDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, p.getUsername());
            ps.setString(2, p.getPasswordHash());
            ps.setString(3, p.getNamaLengkap());
            ps.setString(4, p.getRole());
            ps.setBoolean(5, p.isAktif());
            ps.executeUpdate();
        }
    }

    @Override
    public void update(Pengguna p) throws SQLException {
        String sql = "UPDATE pengguna SET nama_lengkap = ?, role = ?, aktif = ? WHERE id_pengguna = ?";
        try (Connection conn = KoneksiDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, p.getNamaLengkap());
            ps.setString(2, p.getRole());
            ps.setBoolean(3, p.isAktif());
            ps.setInt(4, p.getIdPengguna());
            ps.executeUpdate();
        }
    }

    private Pengguna mapRow(ResultSet rs) throws SQLException {
        return new Pengguna(
            rs.getInt("id_pengguna"),
            rs.getString("username"),
            rs.getString("password_hash"),
            rs.getString("nama_lengkap"),
            rs.getString("role"),
            rs.getBoolean("aktif")
        );
    }
}
