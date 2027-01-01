package com.mycompany.pa_kelompok06.model;

public class Pelunasan extends Pembayaran {

    @Override
    public String getJenisPembayaran() {
        return "PELUNASAN";
    }

    @Override
    public double hitungNominal(double sisaTagihan) {
        return Math.max(0, sisaTagihan);
    }
}