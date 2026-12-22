package com.mycompany.pa_kelompok06.model;

import java.time.LocalTime;

public class TarifSiang implements Tarif {

    // === ATRIBUT ===
    private int idTarif;
    private int idLapangan;
    private LocalTime jamMulai;
    private LocalTime jamSelesai;
    private double hargaPerJam;

    // === KONSTRUKTOR ===
    public TarifSiang(int idTarif, int idLapangan, LocalTime jamMulai, LocalTime jamSelesai, double hargaPerJam) {
        this.idTarif = idTarif;
        this.idLapangan = idLapangan;
        this.jamMulai = jamMulai;
        this.jamSelesai = jamSelesai;
        setHargaPerJam(hargaPerJam);
    }

    // === IMPLEMENTASI TARIF ===
    @Override
    public int getIdTarif() { return idTarif; }

    @Override
    public int getIdLapangan() { return idLapangan; }

    @Override
    public String getKategoriWaktu() { return "SIANG"; }

    @Override
    public LocalTime getJamMulai() { return jamMulai; }

    @Override
    public LocalTime getJamSelesai() { return jamSelesai; }

    @Override
    public double getHargaPerJam() { return hargaPerJam; }

    @Override
    public void setHargaPerJam(double hargaPerJam) {
        if (hargaPerJam < 0) throw new IllegalArgumentException("Harga tidak boleh negatif");
        this.hargaPerJam = hargaPerJam;
    }

    @Override
    public double hitungTarif(int durasiJam) {
        if (durasiJam <= 0) throw new IllegalArgumentException("Durasi harus > 0");
        return hargaPerJam * durasiJam;
    }
}
