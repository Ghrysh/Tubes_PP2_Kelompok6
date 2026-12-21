package com.mycompany.pa_kelompok06.model;

public class Refund extends Pembayaran {

    private double persentaseRefund;

    public double getPersentaseRefund() { return persentaseRefund; }
    public void setPersentaseRefund(double persentaseRefund) { this.persentaseRefund = persentaseRefund; }

    @Override
    public String getJenisPembayaran() {
        return "REFUND";
    }

    @Override
    public double hitungNominal(double totalDpMasuk) {
        return totalDpMasuk * (persentaseRefund / 100.0);
    }
}
