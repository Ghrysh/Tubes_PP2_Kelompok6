package com.mycompany.pa_kelompok06.dao;

import com.mycompany.pa_kelompok06.model.Booking;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

public interface BookingDAO {
    boolean cekBentrok(int idLapangan, LocalDate tanggal, LocalTime jamMulai, int durasiJam) throws SQLException;
    void simpan(Booking b) throws SQLException;
    List<Booking> findByStatus(String status) throws SQLException;
    List<Booking> cariJadwal(LocalDate tanggal, Integer idLapangan, String status, String keyword) throws SQLException;
    void updateStatus(int idBooking, String statusBaru) throws SQLException;
    int prosesAutoBatal() throws SQLException;
    String generateKodeBooking() throws SQLException;
}