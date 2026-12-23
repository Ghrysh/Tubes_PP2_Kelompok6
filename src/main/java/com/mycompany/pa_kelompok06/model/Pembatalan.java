package com.mycompany.pa_kelompok06.model;

import java.time.LocalDateTime;

public class Pembatalan {

    // === ATRIBUT ===
    private int idPembatalan;
    private int idBooking;
    private int idPengguna;
    private LocalDateTime tanggalBatal;
    private int jarakJam;
    private double persentaseRefund;
    private double nominalRefund;
    private String alasan;

    // === HITUNG PERSENTASE REFUND ===
    public static double tentukanPersentaseRefund(long jarakJam) {
        if (jarakJam >= 24) return 75.0;
        if (jarakJam >= 12) return 50.0;
        return 0.0;
    }

    // === GETTER & SETTER ===
    public int getIdPembatalan() { return idPembatalan; }
    public void setIdPembatalan(int idPembatalan) { this.idPembatalan = idPembatalan; }

    public int getIdBooking() { return idBooking; }
    public void setIdBooking(int idBooking) { this.idBooking = idBooking; }

    public int getIdPengguna() { return idPengguna; }
    public void setIdPengguna(int idPengguna) { this.idPengguna = idPengguna; }

    public LocalDateTime getTanggalBatal() { return tanggalBatal; }
    public void setTanggalBatal(LocalDateTime tanggalBatal) { this.tanggalBatal = tanggalBatal; }

    public int getJarakJam() { return jarakJam; }
    public void setJarakJam(int jarakJam) { this.jarakJam = jarakJam; }

    public double getPersentaseRefund() { return persentaseRefund; }
    public void setPersentaseRefund(double persentaseRefund) { this.persentaseRefund = persentaseRefund; }

    public double getNominalRefund() { return nominalRefund; }
    public void setNominalRefund(double nominalRefund) { this.nominalRefund = nominalRefund; }

    public String getAlasan() { return alasan; }
    public void setAlasan(String alasan) { this.alasan = alasan; }
}
