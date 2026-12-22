package com.mycompany.pa_kelompok06.model;

public class Pengguna {

    // === ATRIBUT ===
    private int idPengguna;
    private String username;
    private String passwordHash;
    private String namaLengkap;
    private String role;
    private boolean aktif;

    // === KONSTRUKTOR ===
    public Pengguna() {}

    public Pengguna(int idPengguna, String username, String passwordHash, String namaLengkap, String role, boolean aktif) {
        this.idPengguna = idPengguna;
        this.username = username;
        this.passwordHash = passwordHash;
        this.namaLengkap = namaLengkap;
        this.role = role;
        this.aktif = aktif;
    }

    // === GETTER & SETTER ===
    public int getIdPengguna() { return idPengguna; }
    public void setIdPengguna(int idPengguna) { this.idPengguna = idPengguna; }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getPasswordHash() { return passwordHash; }
    public void setPasswordHash(String passwordHash) { this.passwordHash = passwordHash; }

    public String getNamaLengkap() { return namaLengkap; }
    public void setNamaLengkap(String namaLengkap) { this.namaLengkap = namaLengkap; }

    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }

    public boolean isAktif() { return aktif; }
    public void setAktif(boolean aktif) { this.aktif = aktif; }
}
