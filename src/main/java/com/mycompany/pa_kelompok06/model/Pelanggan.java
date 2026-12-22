package com.mycompany.pa_kelompok06.model;

public class Pelanggan {

    // === ATRIBUT ===
    private int idPelanggan;
    private String namaPelanggan;
    private String noHp;
    private String email;
    private String alamat;

    // === KONSTRUKTOR ===
    public Pelanggan() {}

    public Pelanggan(int idPelanggan, String namaPelanggan, String noHp, String email, String alamat) {
        this.idPelanggan = idPelanggan;
        this.namaPelanggan = namaPelanggan;
        this.noHp = noHp;
        this.email = email;
        this.alamat = alamat;
    }

    // === GETTER & SETTER ===
    public int getIdPelanggan() { return idPelanggan; }
    public void setIdPelanggan(int idPelanggan) { this.idPelanggan = idPelanggan; }

    public String getNamaPelanggan() { return namaPelanggan; }
    public void setNamaPelanggan(String namaPelanggan) { this.namaPelanggan = namaPelanggan; }

    public String getNoHp() { return noHp; }
    public void setNoHp(String noHp) { this.noHp = noHp; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getAlamat() { return alamat; }
    public void setAlamat(String alamat) { this.alamat = alamat; }

    @Override
    public String toString() {
        return namaPelanggan + " (" + noHp + ")";
    }
}
