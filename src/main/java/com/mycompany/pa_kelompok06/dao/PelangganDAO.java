package com.mycompany.pa_kelompok06.dao;

import com.mycompany.pa_kelompok06.model.Pelanggan;
import java.sql.SQLException;
import java.util.List;

public interface PelangganDAO {
    List<Pelanggan> findAll() throws SQLException;
    void insert(Pelanggan p) throws SQLException;
    void update(Pelanggan p) throws SQLException;
    void delete(int idPelanggan) throws SQLException;
}
