package com.mycompany.pa_kelompok06.model;

import java.time.LocalDateTime;

public abstract class Pembayaran {

    // === ATRIBUT ===
    protected int idPembayaran;
    protected int idBooking;
    protected int idPengguna;
    protected double nominal;
    protected String metodeBayar;
    protected LocalDateTime tanggalBayar;
    protected String keterangan;

    // === KONSTRUKTOR ===
    public Pembayaran() {
        this.tanggalBayar = LocalDateTime.now();
    }

    // === METHOD ABSTRAK ===
    public abstract String getJenisPembayaran();
    public abstract double hitungNominal(double dasar);

    // === GETTER & SETTER ===
    public int getIdPembayaran() { return idPembayaran; }
    public void setIdPembayaran(int idPembayaran) { this.idPembayaran = idPembayaran; }

    public int getIdBooking() { return idBooking; }
    public void setIdBooking(int idBooking) { this.idBooking = idBooking; }

    public int getIdPengguna() { return idPengguna; }
    public void setIdPengguna(int idPengguna) { this.idPengguna = idPengguna; }

    public double getNominal() { return nominal; }
    public void setNominal(double nominal) {
        if (nominal < 0) throw new IllegalArgumentException("Nominal tidak boleh negatif");
        this.nominal = nominal;
    }

    public String getMetodeBayar() { return metodeBayar; }
    public void setMetodeBayar(String metodeBayar) { this.metodeBayar = metodeBayar; }

    public LocalDateTime getTanggalBayar() { return tanggalBayar; }
    public void setTanggalBayar(LocalDateTime tanggalBayar) { this.tanggalBayar = tanggalBayar; }

    public String getKeterangan() { return keterangan; }
    public void setKeterangan(String keterangan) { this.keterangan = keterangan; }
}
