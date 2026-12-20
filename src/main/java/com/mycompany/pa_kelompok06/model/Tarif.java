package com.mycompany.pa_kelompok06.model;

import java.time.LocalTime;

public interface Tarif {

    int getIdTarif();
    int getIdLapangan();
    String getKategoriWaktu();
    LocalTime getJamMulai();
    LocalTime getJamSelesai();
    double getHargaPerJam();
    void setHargaPerJam(double hargaPerJam);

    double hitungTarif(int durasiJam);
}
