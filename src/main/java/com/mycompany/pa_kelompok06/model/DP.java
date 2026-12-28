package com.mycompany.pa_kelompok06.model;

public class DP extends Pembayaran {

    private static final double PERSEN_MINIMAL = 0.30;

    @Override
    public String getJenisPembayaran() {
        return "DP";
    }

    @Override
    public double hitungNominal(double totalBiaya) {
        return totalBiaya * PERSEN_MINIMAL;
    }
}
