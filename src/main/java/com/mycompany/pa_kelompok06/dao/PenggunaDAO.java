package com.mycompany.pa_kelompok06.dao;

import com.mycompany.pa_kelompok06.model.Pengguna;
import java.sql.SQLException;
import java.util.List;

public interface PenggunaDAO {
    Pengguna login(String username, String password) throws SQLException;
    List<Pengguna> findAll() throws SQLException;
    void insert(Pengguna p) throws SQLException;
    void update(Pengguna p) throws SQLException;
}
