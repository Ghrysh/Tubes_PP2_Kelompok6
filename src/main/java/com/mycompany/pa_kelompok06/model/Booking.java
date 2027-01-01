package com.mycompany.pa_kelompok06.model;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

public class Booking {

    // === ATRIBUT ===
    private int idBooking;
    private String kodeBooking;
    private int idPelanggan;
    private int idLapangan;
    private int idPengguna;
    private int idTarif;
    private LocalDate tanggalMain;
    private LocalTime jamMulai;
    private int durasiJam;
    private double totalBiaya;
    private LocalDateTime batasBayarDp;
    private String statusBooking;
    private LocalDateTime dibuatPada;

    // === ATRIBUT TAMPILAN ===
    private String namaPelanggan;
    private String namaLapangan;
    private String kategoriTarif;

    // === KONSTRUKTOR ===
    public Booking() {}

    // === GETTER & SETTER ===
    public int getIdBooking() { return idBooking; }
    public void setIdBooking(int idBooking) { this.idBooking = idBooking; }

    public String getKodeBooking() { return kodeBooking; }
    public void setKodeBooking(String kodeBooking) { this.kodeBooking = kodeBooking; }

    public int getIdPelanggan() { return idPelanggan; }
    public void setIdPelanggan(int idPelanggan) { this.idPelanggan = idPelanggan; }

    public int getIdLapangan() { return idLapangan; }
    public void setIdLapangan(int idLapangan) { this.idLapangan = idLapangan; }

    public int getIdPengguna() { return idPengguna; }
    public void setIdPengguna(int idPengguna) { this.idPengguna = idPengguna; }

    public int getIdTarif() { return idTarif; }
    public void setIdTarif(int idTarif) { this.idTarif = idTarif; }

    public LocalDate getTanggalMain() { return tanggalMain; }
    public void setTanggalMain(LocalDate tanggalMain) { this.tanggalMain = tanggalMain; }

    public LocalTime getJamMulai() { return jamMulai; }
    public void setJamMulai(LocalTime jamMulai) { this.jamMulai = jamMulai; }

    public int getDurasiJam() { return durasiJam; }
    public void setDurasiJam(int durasiJam) {
        if (durasiJam <= 0) throw new IllegalArgumentException("Durasi minimal 1 jam");
        this.durasiJam = durasiJam;
    }

    public double getTotalBiaya() { return totalBiaya; }
    public void setTotalBiaya(double totalBiaya) {
        if (totalBiaya < 0) throw new IllegalArgumentException("Total biaya tidak boleh negatif");
        this.totalBiaya = totalBiaya;
    }

    public LocalDateTime getBatasBayarDp() { return batasBayarDp; }
    public void setBatasBayarDp(LocalDateTime batasBayarDp) { this.batasBayarDp = batasBayarDp; }

    public String getStatusBooking() { return statusBooking; }
    public void setStatusBooking(String statusBooking) { this.statusBooking = statusBooking; }

    public LocalDateTime getDibuatPada() { return dibuatPada; }
    public void setDibuatPada(LocalDateTime dibuatPada) { this.dibuatPada = dibuatPada; }

    public String getNamaPelanggan() { return namaPelanggan; }
    public void setNamaPelanggan(String namaPelanggan) { this.namaPelanggan = namaPelanggan; }

    public String getNamaLapangan() { return namaLapangan; }
    public void setNamaLapangan(String namaLapangan) { this.namaLapangan = namaLapangan; }

    public String getKategoriTarif() { return kategoriTarif; }
    public void setKategoriTarif(String kategoriTarif) { this.kategoriTarif = kategoriTarif; }
}