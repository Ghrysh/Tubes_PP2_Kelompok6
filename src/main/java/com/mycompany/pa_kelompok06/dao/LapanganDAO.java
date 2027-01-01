package com.mycompany.pa_kelompok06.dao;

import com.mycompany.pa_kelompok06.model.Lapangan;
import java.sql.SQLException;
import java.util.List;

public interface LapanganDAO {
    List<Lapangan> findAll() throws SQLException;
    void insert(Lapangan l) throws SQLException;
    void update(Lapangan l) throws SQLException;
    void delete(int idLapangan) throws SQLException;
}
