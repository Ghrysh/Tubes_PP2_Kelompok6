package com.mycompany.pa_kelompok06.dao;

import com.mycompany.pa_kelompok06.model.Tarif;
import java.sql.SQLException;
import java.time.LocalTime;
import java.util.List;

public interface TarifDAO {
    List<Tarif> findAll() throws SQLException;
    List<Tarif> findByLapangan(int idLapangan) throws SQLException;
    Tarif cariTarif(int idLapangan, LocalTime jamMulai) throws SQLException;
    void updateHarga(int idTarif, double hargaPerJam) throws SQLException;
}