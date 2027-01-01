package com.mycompany.pa_kelompok06.view;

import com.mycompany.pa_kelompok06.dao.BookingDAO;
import com.mycompany.pa_kelompok06.dao.PembayaranDAO;
import com.mycompany.pa_kelompok06.dao.impl.BookingDAOImpl;
import com.mycompany.pa_kelompok06.dao.impl.PembayaranDAOImpl;
import com.mycompany.pa_kelompok06.model.Booking;
import com.mycompany.pa_kelompok06.model.Pelunasan;
import com.mycompany.pa_kelompok06.model.Pengguna;
import com.mycompany.pa_kelompok06.util.ValidasiUtil;
import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.SwingWorker;
import javax.swing.table.DefaultTableModel;

public class FormPelunasan extends JFrame {

    private final Pengguna userLogin;
    private final BookingDAO bookingDAO = new BookingDAOImpl();
    private final PembayaranDAO pembayaranDAO = new PembayaranDAOImpl();

    private final DefaultTableModel modelTabel = new DefaultTableModel(
        new String[]{"ID", "Kode", "Pelanggan", "Lapangan", "Tanggal", "Tarif", "Total Biaya"}, 0
    );
    private final JTable tblBooking = new JTable(modelTabel);

    private final JLabel lblKode = new JLabel("-");
    private final JLabel lblTotal = new JLabel("Rp0");
    private final JLabel lblDpMasuk = new JLabel("Rp0");
    private final JLabel lblSisa = new JLabel("Rp0");
    private final JComboBox<String> cmbMetode = new JComboBox<>(new String[]{"TUNAI", "TRANSFER", "QRIS"});

    private List<Booking> daftarBooking;
    private Booking selectedBooking;
    private double sisaTagihan = 0;

    public FormPelunasan(Pengguna userLogin) {
        this.userLogin = userLogin;
        setTitle("P3: Pelunasan Pembayaran");
        setSize(750, 480);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        // === TABEL TERKONFIRMASI ===
        add(new JScrollPane(tblBooking), BorderLayout.CENTER);

        // === PANEL RINCIAN PELUNASAN ===
        JPanel pnlForm = new JPanel(new GridLayout(5, 2, 8, 6));
        pnlForm.setBorder(BorderFactory.createEmptyBorder(10, 15, 5, 15));
        pnlForm.add(new JLabel("Kode Booking:")); pnlForm.add(lblKode);
        pnlForm.add(new JLabel("Total Biaya:")); pnlForm.add(lblTotal);
        pnlForm.add(new JLabel("DP Sudah Dibayar:")); pnlForm.add(lblDpMasuk);
        pnlForm.add(new JLabel("Sisa Tagihan:")); pnlForm.add(lblSisa);
        pnlForm.add(new JLabel("Metode Pelunasan:")); pnlForm.add(cmbMetode);

        JButton btnLunasi = new JButton("Proses Pelunasan");
        JPanel pnlTombol = new JPanel();
        pnlTombol.add(btnLunasi);

        JPanel pnlBawah = new JPanel(new BorderLayout());
        pnlBawah.add(pnlForm, BorderLayout.CENTER);
        pnlBawah.add(pnlTombol, BorderLayout.SOUTH);
        add(pnlBawah, BorderLayout.SOUTH);

        tblBooking.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) pilihBaris();
        });
        btnLunasi.addActionListener(e -> prosesPelunasan());

        loadData();
    }

    // === LOAD DATA ===
    private void loadData() {
        new SwingWorker<List<Booking>, Void>() {
            @Override
            protected List<Booking> doInBackground() throws Exception {
                return bookingDAO.findByStatus("TERKONFIRMASI");
            }

            @Override
            protected void done() {
                try {
                    daftarBooking = get();
                    modelTabel.setRowCount(0);
                    for (Booking b : daftarBooking) {
                        modelTabel.addRow(new Object[]{
                            b.getIdBooking(), b.getKodeBooking(), b.getNamaPelanggan(), b.getNamaLapangan(),
                            b.getTanggalMain(), b.getKategoriTarif(), ValidasiUtil.formatRupiah(b.getTotalBiaya())
                        });
                    }
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(FormPelunasan.this, "Gagal memuat data: " + ex.getMessage());
                }
            }
        }.execute();
    }

    private void pilihBaris() {
        int row = tblBooking.getSelectedRow();
        if (row < 0 || daftarBooking == null) return;
        selectedBooking = daftarBooking.get(row);

        new SwingWorker<Double, Void>() {
            @Override
            protected Double doInBackground() throws Exception {
                return pembayaranDAO.getTotalDpByBooking(selectedBooking.getIdBooking());
            }

            @Override
            protected void done() {
                try {
                    double totalDp = get();
                    Pelunasan pelunasan = new Pelunasan();
                    sisaTagihan = pelunasan.hitungNominal(selectedBooking.getTotalBiaya() - totalDp);

                    lblKode.setText(selectedBooking.getKodeBooking() + " (" + selectedBooking.getKategoriTarif() + ")");
                    lblTotal.setText(ValidasiUtil.formatRupiah(selectedBooking.getTotalBiaya()));
                    lblDpMasuk.setText(ValidasiUtil.formatRupiah(totalDp));
                    lblSisa.setText(ValidasiUtil.formatRupiah(sisaTagihan));
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(FormPelunasan.this, "Gagal menghitung sisa: " + ex.getMessage());
                }
            }
        }.execute();
    }

    // === PROSES PELUNASAN ===
    private void prosesPelunasan() {
        if (selectedBooking == null) {
            JOptionPane.showMessageDialog(this, "Pilih booking terlebih dahulu!");
            return;
        }
        Pelunasan p = new Pelunasan();
        p.setIdBooking(selectedBooking.getIdBooking());
        p.setIdPengguna(userLogin.getIdPengguna());
        p.setNominal(sisaTagihan);
        p.setMetodeBayar(cmbMetode.getSelectedItem().toString());
        p.setKeterangan("Pelunasan " + selectedBooking.getKodeBooking());

        new SwingWorker<Void, Void>() {
            @Override
            protected Void doInBackground() throws Exception {
                pembayaranDAO.simpanDanLunasi(p);
                return null;
            }

            @Override
            protected void done() {
                try {
                    get();
                    JOptionPane.showMessageDialog(FormPelunasan.this, "Pelunasan berhasil! Status booking menjadi LUNAS.");
                    selectedBooking = null;
                    lblKode.setText("-");
                    loadData();
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(FormPelunasan.this, "Gagal melunasi: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        }.execute();
    }
}