package com.mycompany.pa_kelompok06.dao;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

public interface LaporanDAO {
    List<Object[]> laporanPendapatan(LocalDate tglAwal, LocalDate tglAkhir, Integer idLapangan, String jenisPembayaran) throws SQLException;
    List<Object[]> laporanOkupansi(LocalDate tglAwal, LocalDate tglAkhir, Integer idLapangan) throws SQLException;
}
