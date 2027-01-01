package com.mycompany.pa_kelompok06.view;

import com.mycompany.pa_kelompok06.dao.BookingDAO;
import com.mycompany.pa_kelompok06.dao.PembayaranDAO;
import com.mycompany.pa_kelompok06.dao.impl.BookingDAOImpl;
import com.mycompany.pa_kelompok06.dao.impl.PembayaranDAOImpl;
import com.mycompany.pa_kelompok06.model.Booking;
import com.mycompany.pa_kelompok06.model.DP;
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
import javax.swing.JTextField;
import javax.swing.SwingWorker;
import javax.swing.table.DefaultTableModel;

public class FormPembayaranDP extends JFrame {

    private final Pengguna userLogin;
    private final BookingDAO bookingDAO = new BookingDAOImpl();
    private final PembayaranDAO pembayaranDAO = new PembayaranDAOImpl();

    private final DefaultTableModel modelTabel = new DefaultTableModel(
        new String[]{"ID", "Kode", "Pelanggan", "Lapangan", "Tanggal", "Jam", "Total Biaya", "Batas DP"}, 0
    );
    private final JTable tblBooking = new JTable(modelTabel);

    private final JLabel lblInfo = new JLabel("Pilih booking dari tabel");
    private final JLabel lblMinDp = new JLabel("Rp0");
    private final JTextField txtNominalDp = new JTextField();
    private final JComboBox<String> cmbMetode = new JComboBox<>(new String[]{"TUNAI", "TRANSFER", "QRIS"});

    private List<Booking> daftarBooking;
    private Booking selectedBooking;

    public FormPembayaranDP(Pengguna userLogin) {
        this.userLogin = userLogin;
        setTitle("P2: Pembayaran DP & Auto-Batal");
        setSize(760, 480);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        // === TABEL MENUNGGU DP ===
        add(new JScrollPane(tblBooking), BorderLayout.CENTER);

        // === PANEL PEMBAYARAN DP ===
        JPanel pnlForm = new JPanel(new GridLayout(4, 2, 8, 6));
        pnlForm.setBorder(BorderFactory.createEmptyBorder(10, 15, 5, 15));
        pnlForm.add(new JLabel("Booking Terpilih:")); pnlForm.add(lblInfo);
        pnlForm.add(new JLabel("Minimal DP (30%):")); pnlForm.add(lblMinDp);
        pnlForm.add(new JLabel("Nominal DP:")); pnlForm.add(txtNominalDp);
        pnlForm.add(new JLabel("Metode Bayar:")); pnlForm.add(cmbMetode);

        JPanel pnlTombol = new JPanel();
        JButton btnAutoBatal = new JButton("Proses Auto-Batal (Lewat Batas)");
        JButton btnBayarDp = new JButton("Simpan Pembayaran DP");
        pnlTombol.add(btnAutoBatal);
        pnlTombol.add(btnBayarDp);

        JPanel pnlBawah = new JPanel(new BorderLayout());
        pnlBawah.add(pnlForm, BorderLayout.CENTER);
        pnlBawah.add(pnlTombol, BorderLayout.SOUTH);
        add(pnlBawah, BorderLayout.SOUTH);

        tblBooking.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) pilihBaris();
        });
        btnAutoBatal.addActionListener(e -> jalankanAutoBatal());
        btnBayarDp.addActionListener(e -> simpanDP());

        loadData();
    }

    // === LOAD DATA ===
    private void loadData() {
        new SwingWorker<List<Booking>, Void>() {
            @Override
            protected List<Booking> doInBackground() throws Exception {
                return bookingDAO.findByStatus("MENUNGGU_DP");
            }

            @Override
            protected void done() {
                try {
                    daftarBooking = get();
                    modelTabel.setRowCount(0);
                    for (Booking b : daftarBooking) {
                        modelTabel.addRow(new Object[]{
                            b.getIdBooking(), b.getKodeBooking(), b.getNamaPelanggan(), b.getNamaLapangan(),
                            b.getTanggalMain(), b.getJamMulai(), ValidasiUtil.formatRupiah(b.getTotalBiaya()), b.getBatasBayarDp()
                        });
                    }
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(FormPembayaranDP.this, "Gagal memuat data: " + ex.getMessage());
                }
            }
        }.execute();
    }

    private void pilihBaris() {
        int row = tblBooking.getSelectedRow();
        if (row < 0 || daftarBooking == null) return;
        selectedBooking = daftarBooking.get(row);
        DP dpHelper = new DP();
        double minDp = dpHelper.hitungNominal(selectedBooking.getTotalBiaya());
        lblInfo.setText(selectedBooking.getKodeBooking() + " - " + selectedBooking.getNamaPelanggan());
        lblMinDp.setText(ValidasiUtil.formatRupiah(minDp));
        txtNominalDp.setText(String.valueOf((long) minDp));
    }

    // === AUTO-BATAL ===
    private void jalankanAutoBatal() {
        new SwingWorker<Integer, Void>() {
            @Override
            protected Integer doInBackground() throws Exception {
                return bookingDAO.prosesAutoBatal();
            }

            @Override
            protected void done() {
                try {
                    int jumlah = get();
                    JOptionPane.showMessageDialog(FormPembayaranDP.this, jumlah + " booking melewati batas waktu telah diubah menjadi BATAL_OTOMATIS.");
                    selectedBooking = null;
                    lblInfo.setText("Pilih booking dari tabel");
                    loadData();
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(FormPembayaranDP.this, "Gagal auto-batal: " + ex.getMessage());
                }
            }
        }.execute();
    }

    // === SIMPAN DP ===
    private void simpanDP() {
        if (selectedBooking == null) {
            JOptionPane.showMessageDialog(this, "Pilih booking terlebih dahulu!");
            return;
        }
        Double nominal = ValidasiUtil.parseNominalNonNegatif(txtNominalDp.getText());
        if (nominal == null) {
            JOptionPane.showMessageDialog(this, "Nominal DP harus berupa angka valid!", "Validasi", JOptionPane.WARNING_MESSAGE);
            return;
        }
        DP dp = new DP();
        double minDp = dp.hitungNominal(selectedBooking.getTotalBiaya());
        if (nominal < minDp || nominal > selectedBooking.getTotalBiaya()) {
            JOptionPane.showMessageDialog(this, "Nominal DP harus antara " + ValidasiUtil.formatRupiah(minDp) + " s/d " + ValidasiUtil.formatRupiah(selectedBooking.getTotalBiaya()), "Validasi", JOptionPane.WARNING_MESSAGE);
            return;
        }

        dp.setIdBooking(selectedBooking.getIdBooking());
        dp.setIdPengguna(userLogin.getIdPengguna());
        dp.setNominal(nominal);
        dp.setMetodeBayar(cmbMetode.getSelectedItem().toString());
        dp.setKeterangan("Pembayaran DP " + selectedBooking.getKodeBooking());

        new SwingWorker<Void, Void>() {
            @Override
            protected Void doInBackground() throws Exception {
                pembayaranDAO.simpanDanKonfirmasiDP(dp);
                return null;
            }

            @Override
            protected void done() {
                try {
                    get();
                    JOptionPane.showMessageDialog(FormPembayaranDP.this, "Pembayaran DP berhasil! Status booking menjadi TERKONFIRMASI.");
                    selectedBooking = null;
                    txtNominalDp.setText("");
                    loadData();
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(FormPembayaranDP.this, "Gagal simpan DP: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        }.execute();
    }
}
