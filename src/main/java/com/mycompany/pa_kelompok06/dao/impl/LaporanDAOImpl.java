package com.mycompany.pa_kelompok06.dao.impl;

import com.mycompany.pa_kelompok06.config.KoneksiDB;
import com.mycompany.pa_kelompok06.dao.LaporanDAO;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class LaporanDAOImpl implements LaporanDAO {

    // === LAPORAN PENDAPATAN ===
    @Override
    public List<Object[]> laporanPendapatan(LocalDate tglAwal, LocalDate tglAkhir, Integer idLapangan, String jenisPembayaran) throws SQLException {
        List<Object[]> list = new ArrayList<>();
        StringBuilder sql = new StringBuilder(
            "SELECT DATE(p.tanggal_bayar) AS tgl, b.kode_booking, l.nama_lapangan, pel.nama_pelanggan, "
            + "p.jenis_pembayaran, p.metode_bayar, p.nominal "
            + "FROM pembayaran p "
            + "JOIN booking b ON p.id_booking = b.id_booking "
            + "JOIN lapangan l ON b.id_lapangan = l.id_lapangan "
            + "JOIN pelanggan pel ON b.id_pelanggan = pel.id_pelanggan "
            + "WHERE DATE(p.tanggal_bayar) BETWEEN ? AND ? "
        );
        List<Object> params = new ArrayList<>();
        params.add(Date.valueOf(tglAwal));
        params.add(Date.valueOf(tglAkhir));

        if (idLapangan != null) {
            sql.append("AND b.id_lapangan = ? ");
            params.add(idLapangan);
        }
        if (jenisPembayaran != null && !"SEMUA".equals(jenisPembayaran)) {
            sql.append("AND p.jenis_pembayaran = ? ");
            params.add(jenisPembayaran);
        }
        sql.append("ORDER BY p.tanggal_bayar ASC");

        try (Connection conn = KoneksiDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) {
                ps.setObject(i + 1, params.get(i));
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new Object[]{
                        rs.getDate("tgl"),
                        rs.getString("kode_booking"),
                        rs.getString("nama_lapangan"),
                        rs.getString("nama_pelanggan"),
                        rs.getString("jenis_pembayaran"),
                        rs.getString("metode_bayar"),
                        rs.getDouble("nominal")
                    });
                }
            }
        }
        return list;
    }

    // === LAPORAN OKUPANSI ===
    @Override
    public List<Object[]> laporanOkupansi(LocalDate tglAwal, LocalDate tglAkhir, Integer idLapangan) throws SQLException {
        List<Object[]> list = new ArrayList<>();
        StringBuilder sql = new StringBuilder(
            "SELECT l.kode_lapangan, l.nama_lapangan, "
            + "COUNT(b.id_booking) AS jumlah_booking, "
            + "COALESCE(SUM(b.durasi_jam), 0) AS total_jam, "
            + "COALESCE(SUM(b.total_biaya), 0) AS total_nilai "
            + "FROM lapangan l "
            + "LEFT JOIN booking b ON l.id_lapangan = b.id_lapangan "
            + "AND b.tanggal_main BETWEEN ? AND ? "
            + "AND b.status_booking IN ('TERKONFIRMASI', 'LUNAS') "
            + "WHERE 1=1 "
        );
        List<Object> params = new ArrayList<>();
        params.add(Date.valueOf(tglAwal));
        params.add(Date.valueOf(tglAkhir));

        if (idLapangan != null) {
            sql.append("AND l.id_lapangan = ? ");
            params.add(idLapangan);
        }
        sql.append("GROUP BY l.id_lapangan, l.kode_lapangan, l.nama_lapangan ORDER BY l.kode_lapangan");

        try (Connection conn = KoneksiDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) {
                ps.setObject(i + 1, params.get(i));
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new Object[]{
                        rs.getString("kode_lapangan"),
                        rs.getString("nama_lapangan"),
                        rs.getInt("jumlah_booking"),
                        rs.getInt("total_jam"),
                        rs.getDouble("total_nilai")
                    });
                }
            }
        }
        return list;
    }
}
