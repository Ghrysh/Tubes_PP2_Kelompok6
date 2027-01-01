package com.mycompany.pa_kelompok06.model;

public class Lapangan {

    // === ATRIBUT ===
    private int idLapangan;
    private String kodeLapangan;
    private String namaLapangan;
    private String jenisLantai;
    private String status;

    // === KONSTRUKTOR ===
    public Lapangan() {}

    public Lapangan(int idLapangan, String kodeLapangan, String namaLapangan, String jenisLantai, String status) {
        this.idLapangan = idLapangan;
        this.kodeLapangan = kodeLapangan;
        this.namaLapangan = namaLapangan;
        this.jenisLantai = jenisLantai;
        this.status = status;
    }

    // === GETTER & SETTER ===
    public int getIdLapangan() { return idLapangan; }
    public void setIdLapangan(int idLapangan) { this.idLapangan = idLapangan; }

    public String getKodeLapangan() { return kodeLapangan; }
    public void setKodeLapangan(String kodeLapangan) { this.kodeLapangan = kodeLapangan; }

    public String getNamaLapangan() { return namaLapangan; }
    public void setNamaLapangan(String namaLapangan) { this.namaLapangan = namaLapangan; }

    public String getJenisLantai() { return jenisLantai; }
    public void setJenisLantai(String jenisLantai) { this.jenisLantai = jenisLantai; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    @Override
    public String toString() {
        return kodeLapangan + " - " + namaLapangan;
    }
}
