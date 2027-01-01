package com.mycompany.pa_kelompok06.view;

import com.mycompany.pa_kelompok06.model.Pengguna;
import java.awt.BorderLayout;
import java.awt.Font;
import java.awt.GridLayout;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

public class MenuUtama extends JFrame {

    private final Pengguna userLogin;

    public MenuUtama(Pengguna userLogin) {
        this.userLogin = userLogin;
        setTitle("Menu Utama - GOR Arena 7 Futsal");
        setSize(520, 420);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        // === INFO PENGGUNA ===
        JLabel lblInfo = new JLabel("Selamat Datang, " + userLogin.getNamaLengkap() + " [" + userLogin.getRole() + "]", SwingConstants.CENTER);
        lblInfo.setFont(new Font("SansSerif", Font.BOLD, 14));
        lblInfo.setBorder(BorderFactory.createEmptyBorder(15, 10, 5, 10));
        add(lblInfo, BorderLayout.NORTH);

        // === MENU NAVIGASI ===
        JPanel pnlMenu = new JPanel(new GridLayout(5, 2, 10, 10));
        pnlMenu.setBorder(BorderFactory.createEmptyBorder(10, 25, 10, 25));

        JButton btnLapangan = new JButton("Master Lapangan & Tarif");
        JButton btnPelanggan = new JButton("Master Pelanggan");
        JButton btnBooking = new JButton("P1: Booking Jadwal");
        JButton btnDP = new JButton("P2: Pembayaran DP & Auto-Batal");
        JButton btnPelunasan = new JButton("P3: Pelunasan");
        JButton btnPembatalan = new JButton("P4: Pembatalan & Refund");
        JButton btnPencarian = new JButton("F5: Pencarian Jadwal");
        JButton btnLaporan = new JButton("F6: Laporan Berparameter");
        JButton btnLogout = new JButton("Logout");

        boolean isAdmin = "ADMIN".equalsIgnoreCase(userLogin.getRole());
        btnLapangan.setEnabled(isAdmin);

        pnlMenu.add(btnLapangan);
        pnlMenu.add(btnPelanggan);
        pnlMenu.add(btnBooking);
        pnlMenu.add(btnDP);
        pnlMenu.add(btnPelunasan);
        pnlMenu.add(btnPembatalan);
        pnlMenu.add(btnPencarian);
        pnlMenu.add(btnLaporan);
        pnlMenu.add(btnLogout);

        add(pnlMenu, BorderLayout.CENTER);

        // === AKSI TOMBOL ===
        btnLapangan.addActionListener(e -> new FormMasterLapangan().setVisible(true));
        btnPelanggan.addActionListener(e -> new FormMasterPelanggan().setVisible(true));
        btnBooking.addActionListener(e -> new FormBooking(userLogin).setVisible(true));
        btnDP.addActionListener(e -> new FormPembayaranDP(userLogin).setVisible(true));
        btnPelunasan.addActionListener(e -> new FormPelunasan(userLogin).setVisible(true));
        btnPembatalan.addActionListener(e -> new FormPembatalan(userLogin).setVisible(true));
        btnPencarian.addActionListener(e -> new FormPencarianJadwal().setVisible(true));
        btnLaporan.addActionListener(e -> new FormLaporan().setVisible(true));
        btnLogout.addActionListener(e -> {
            new FormLogin().setVisible(true);
            dispose();
        });
    }
}