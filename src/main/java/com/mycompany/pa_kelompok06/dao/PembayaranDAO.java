package com.mycompany.pa_kelompok06.dao;

import com.mycompany.pa_kelompok06.model.Pembayaran;
import java.sql.SQLException;

public interface PembayaranDAO {
    void simpan(Pembayaran p) throws SQLException;
    void simpanDanKonfirmasiDP(Pembayaran dp) throws SQLException;
    void simpanDanLunasi(Pembayaran pelunasan) throws SQLException;
    double getTotalDpByBooking(int idBooking) throws SQLException;
}
