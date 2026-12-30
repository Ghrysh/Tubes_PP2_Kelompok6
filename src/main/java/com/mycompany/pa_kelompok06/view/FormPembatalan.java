package com.mycompany.pa_kelompok06.view;

import com.mycompany.pa_kelompok06.dao.BookingDAO;
import com.mycompany.pa_kelompok06.dao.PembatalanDAO;
import com.mycompany.pa_kelompok06.dao.PembayaranDAO;
import com.mycompany.pa_kelompok06.dao.impl.BookingDAOImpl;
import com.mycompany.pa_kelompok06.dao.impl.PembatalanDAOImpl;
import com.mycompany.pa_kelompok06.dao.impl.PembayaranDAOImpl;
import com.mycompany.pa_kelompok06.model.Booking;
import com.mycompany.pa_kelompok06.model.Pembatalan;
import com.mycompany.pa_kelompok06.model.Pengguna;
import com.mycompany.pa_kelompok06.model.Refund;
import com.mycompany.pa_kelompok06.util.ValidasiUtil;
import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.time.Duration;
import java.time.LocalDateTime;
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
import javax.swing.JTextField;
import javax.swing.SwingWorker;
import javax.swing.table.DefaultTableModel;

public class FormPembatalan extends JFrame {

    private final Pengguna userLogin;
    private final BookingDAO bookingDAO = new BookingDAOImpl();
    private final PembayaranDAO pembayaranDAO = new PembayaranDAOImpl();
    private final PembatalanDAO pembatalanDAO = new PembatalanDAOImpl();

    private final DefaultTableModel modelTabel = new DefaultTableModel(
        new String[]{"ID", "Kode", "Pelanggan", "Lapangan", "Tanggal Main", "Jam Mulai"}, 0
    );
    private final JTable tblBooking = new JTable(modelTabel);

    private final JLabel lblKode = new JLabel("-");
    private final JLabel lblJarakJam = new JLabel("0 jam");
    private final JLabel lblPersenRefund = new JLabel("0%");
    private final JLabel lblNominalRefund = new JLabel("Rp0");
    private final JComboBox<String> cmbMetode = new JComboBox<>(new String[]{"TUNAI", "TRANSFER", "QRIS"});
    private final JTextField txtAlasan = new JTextField();

    private List<Booking> daftarBooking;
    private Booking selectedBooking;
    private int jarakJam = 0;
    private double persenRefund = 0;
    private double nominalRefund = 0;

    public FormPembatalan(Pengguna userLogin) {
        this.userLogin = userLogin;
        setTitle("P4: Pembatalan & Refund");
        setSize(750, 500);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        // === TABEL TERKONFIRMASI ===
        add(new JScrollPane(tblBooking), BorderLayout.CENTER);

        // === PANEL PEMBATALAN ===
        JPanel pnlForm = new JPanel(new GridLayout(6, 2, 8, 6));
        pnlForm.setBorder(BorderFactory.createEmptyBorder(10, 15, 5, 15));
        pnlForm.add(new JLabel("Kode Booking:")); pnlForm.add(lblKode);
        pnlForm.add(new JLabel("Jarak Waktu ke Jam Main:")); pnlForm.add(lblJarakJam);
        pnlForm.add(new JLabel("Persentase Refund:")); pnlForm.add(lblPersenRefund);
        pnlForm.add(new JLabel("Nominal Refund (dari DP):")); pnlForm.add(lblNominalRefund);
        pnlForm.add(new JLabel("Metode Refund:")); pnlForm.add(cmbMetode);
        pnlForm.add(new JLabel("Alasan Pembatalan:")); pnlForm.add(txtAlasan);

        JButton btnBatalkan = new JButton("Proses Pembatalan & Bebaskan Slot");
        JPanel pnlTombol = new JPanel();
        pnlTombol.add(btnBatalkan);

        JPanel pnlBawah = new JPanel(new BorderLayout());
        pnlBawah.add(pnlForm, BorderLayout.CENTER);
        pnlBawah.add(pnlTombol, BorderLayout.SOUTH);
        add(pnlBawah, BorderLayout.SOUTH);

        tblBooking.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) pilihBaris();
        });
        btnBatalkan.addActionListener(e -> prosesPembatalan());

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
                            b.getTanggalMain(), b.getJamMulai()
                        });
                    }
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(FormPembatalan.this, "Gagal memuat data: " + ex.getMessage());
                }
            }
        }.execute();
    }

    private void pilihBaris() {
        int row = tblBooking.getSelectedRow();
        if (row < 0 || daftarBooking == null) return;
        selectedBooking = daftarBooking.get(row);

        LocalDateTime waktuMain = LocalDateTime.of(selectedBooking.getTanggalMain(), selectedBooking.getJamMulai());
        long jam = Duration.between(LocalDateTime.now(), waktuMain).toHours();
        jarakJam = (int) Math.max(0, jam);
        persenRefund = Pembatalan.tentukanPersentaseRefund(jarakJam);

        new SwingWorker<Double, Void>() {
            @Override
            protected Double doInBackground() throws Exception {
                return pembayaranDAO.getTotalDpByBooking(selectedBooking.getIdBooking());
            }

            @Override
            protected void done() {
                try {
                    double totalDp = get();
                    Refund refund = new Refund();
                    refund.setPersentaseRefund(persenRefund);
                    nominalRefund = refund.hitungNominal(totalDp);

                    lblKode.setText(selectedBooking.getKodeBooking());
                    lblJarakJam.setText(jarakJam + " jam");
                    lblPersenRefund.setText(persenRefund + "%");
                    lblNominalRefund.setText(ValidasiUtil.formatRupiah(nominalRefund));
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(FormPembatalan.this, "Gagal menghitung refund: " + ex.getMessage());
                }
            }
        }.execute();
    }

    // === PROSES PEMBATALAN ===
    private void prosesPembatalan() {
        if (selectedBooking == null) {
            JOptionPane.showMessageDialog(this, "Pilih booking yang akan dibatalkan!");
            return;
        }
        if (ValidasiUtil.isKosong(txtAlasan.getText())) {
            JOptionPane.showMessageDialog(this, "Alasan pembatalan wajib diisi!", "Validasi", JOptionPane.WARNING_MESSAGE);
            return;
        }

        Pembatalan pb = new Pembatalan();
        pb.setIdBooking(selectedBooking.getIdBooking());
        pb.setIdPengguna(userLogin.getIdPengguna());
        pb.setTanggalBatal(LocalDateTime.now());
        pb.setJarakJam(jarakJam);
        pb.setPersentaseRefund(persenRefund);
        pb.setNominalRefund(nominalRefund);
        pb.setAlasan(txtAlasan.getText().trim());

        Refund refund = null;
        if (nominalRefund > 0) {
            refund = new Refund();
            refund.setIdBooking(selectedBooking.getIdBooking());
            refund.setIdPengguna(userLogin.getIdPengguna());
            refund.setNominal(nominalRefund);
            refund.setMetodeBayar(cmbMetode.getSelectedItem().toString());
            refund.setKeterangan("Refund pembatalan " + selectedBooking.getKodeBooking());
        }

        Refund finalRefund = refund;
        new SwingWorker<Void, Void>() {
            @Override
            protected Void doInBackground() throws Exception {
                pembatalanDAO.simpanPembatalan(pb, finalRefund);
                return null;
            }

            @Override
            protected void done() {
                try {
                    get();
                    JOptionPane.showMessageDialog(FormPembatalan.this, "Booking dibatalkan! Slot lapangan kembali tersedia.");
                    selectedBooking = null;
                    txtAlasan.setText("");
                    loadData();
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(FormPembatalan.this, "Gagal membatalkan: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        }.execute();
    }
}
