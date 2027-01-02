package com.mycompany.pa_kelompok06.view;

import com.mycompany.pa_kelompok06.dao.LapanganDAO;
import com.mycompany.pa_kelompok06.dao.LaporanDAO;
import com.mycompany.pa_kelompok06.dao.impl.LapanganDAOImpl;
import com.mycompany.pa_kelompok06.dao.impl.LaporanDAOImpl;
import com.mycompany.pa_kelompok06.model.Lapangan;
import com.mycompany.pa_kelompok06.report.LaporanPrinter;
import com.mycompany.pa_kelompok06.util.ValidasiUtil;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.time.LocalDate;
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

public class FormLaporan extends JFrame {

    private final LaporanDAO laporanDAO = new LaporanDAOImpl();
    private final LapanganDAO lapanganDAO = new LapanganDAOImpl();

    private final JComboBox<String> cmbJenisLaporan = new JComboBox<>(new String[]{"PENDAPATAN", "OKUPANSI"});
    private final JTextField txtTglAwal = new JTextField(LocalDate.now().withDayOfMonth(1).toString(), 9);
    private final JTextField txtTglAkhir = new JTextField(LocalDate.now().toString(), 9);
    private final JComboBox<Object> cmbLapangan = new JComboBox<>();
    private final JComboBox<String> cmbJenisBayar = new JComboBox<>(new String[]{"SEMUA", "DP", "PELUNASAN", "REFUND"});

    private final DefaultTableModel modelTabel = new DefaultTableModel();
    private final JTable tblLaporan = new JTable(modelTabel);
    private final JLabel lblRingkasan = new JLabel("Total: -");

    public FormLaporan() {
        setTitle("F6: Laporan Berparameter (Pendapatan & Okupansi)");
        setSize(900, 520);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        // === PANEL PARAMETER ===
        JPanel pnlParam = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 8));
        pnlParam.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));
        pnlParam.add(new JLabel("Laporan:")); pnlParam.add(cmbJenisLaporan);
        pnlParam.add(new JLabel("Dari:")); pnlParam.add(txtTglAwal);
        pnlParam.add(new JLabel("Sampai:")); pnlParam.add(txtTglAkhir);
        pnlParam.add(new JLabel("Lapangan:")); pnlParam.add(cmbLapangan);
        pnlParam.add(new JLabel("Jenis Bayar:")); pnlParam.add(cmbJenisBayar);

        JButton btnTampil = new JButton("Tampilkan");
        pnlParam.add(btnTampil);
        add(pnlParam, BorderLayout.NORTH);

        // === TABEL LAPORAN ===
        add(new JScrollPane(tblLaporan), BorderLayout.CENTER);

        // === PANEL RINGKASAN & CETAK ===
        JPanel pnlBawah = new JPanel(new BorderLayout());
        pnlBawah.setBorder(BorderFactory.createEmptyBorder(5, 15, 10, 15));
        lblRingkasan.setFont(new Font("SansSerif", Font.BOLD, 13));
        pnlBawah.add(lblRingkasan, BorderLayout.WEST);

        JPanel pnlCetak = new JPanel();
        JButton btnPratinjau = new JButton("Pratinjau");
        JButton btnCetak = new JButton("Cetak");
        pnlCetak.add(btnPratinjau);
        pnlCetak.add(btnCetak);
        pnlBawah.add(pnlCetak, BorderLayout.EAST);
        add(pnlBawah, BorderLayout.SOUTH);

        btnTampil.addActionListener(e -> tampilkanLaporan());
        cmbJenisLaporan.addActionListener(e -> cmbJenisBayar.setEnabled("PENDAPATAN".equals(cmbJenisLaporan.getSelectedItem())));
        btnPratinjau.addActionListener(e -> LaporanPrinter.tampilkanPratinjau(
            this,
            "Laporan " + cmbJenisLaporan.getSelectedItem(),
            txtTglAwal.getText() + " s/d " + txtTglAkhir.getText(),
            tblLaporan,
            lblRingkasan.getText()
        ));
        btnCetak.addActionListener(e -> LaporanPrinter.cetakTabel(
            this,
            "GOR Arena 7 - Laporan " + cmbJenisLaporan.getSelectedItem() + " (" + txtTglAwal.getText() + " s/d " + txtTglAkhir.getText() + ")",
            tblLaporan,
            lblRingkasan.getText()
        ));

        loadLapangan();
    }

    // === LOAD LAPANGAN ===
    private void loadLapangan() {
        new SwingWorker<List<Lapangan>, Void>() {
            @Override
            protected List<Lapangan> doInBackground() throws Exception {
                return lapanganDAO.findAll();
            }

            @Override
            protected void done() {
                try {
                    cmbLapangan.removeAllItems();
                    cmbLapangan.addItem("SEMUA");
                    for (Lapangan l : get()) cmbLapangan.addItem(l);
                    tampilkanLaporan();
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(FormLaporan.this, "Gagal memuat lapangan: " + ex.getMessage());
                }
            }
        }.execute();
    }

    // === TAMPILKAN LAPORAN ===
    private void tampilkanLaporan() {
        LocalDate tglAwal = ValidasiUtil.parseTanggal(txtTglAwal.getText());
        LocalDate tglAkhir = ValidasiUtil.parseTanggal(txtTglAkhir.getText());
        if (tglAwal == null || tglAkhir == null || tglAwal.isAfter(tglAkhir)) {
            JOptionPane.showMessageDialog(this, "Rentang tanggal tidak valid (gunakan YYYY-MM-DD)!", "Validasi", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String jenisLap = cmbJenisLaporan.getSelectedItem().toString();
        Object lapObj = cmbLapangan.getSelectedItem();
        Integer idLap = (lapObj instanceof Lapangan) ? ((Lapangan) lapObj).getIdLapangan() : null;
        String jenisBayar = cmbJenisBayar.getSelectedItem().toString();

        new SwingWorker<List<Object[]>, Void>() {
            @Override
            protected List<Object[]> doInBackground() throws Exception {
                if ("PENDAPATAN".equals(jenisLap)) {
                    return laporanDAO.laporanPendapatan(tglAwal, tglAkhir, idLap, jenisBayar);
                }
                return laporanDAO.laporanOkupansi(tglAwal, tglAkhir, idLap);
            }

            @Override
            protected void done() {
                try {
                    List<Object[]> rows = get();
                    modelTabel.setRowCount(0);
                    if ("PENDAPATAN".equals(jenisLap)) {
                        modelTabel.setColumnIdentifiers(new String[]{"Tanggal", "Kode", "Lapangan", "Pelanggan", "Jenis", "Metode", "Nominal"});
                        double totalMasuk = 0;
                        double totalRefund = 0;
                        for (Object[] r : rows) {
                            double nom = (double) r[6];
                            String jenis = r[4].toString();
                            if ("REFUND".equals(jenis)) totalRefund += nom;
                            else totalMasuk += nom;

                            modelTabel.addRow(new Object[]{
                                r[0], r[1], r[2], r[3], jenis, r[5], ValidasiUtil.formatRupiah(nom)
                            });
                        }
                        double bersih = totalMasuk - totalRefund;
                        lblRingkasan.setText("Masuk: " + ValidasiUtil.formatRupiah(totalMasuk)
                            + " | Refund: " + ValidasiUtil.formatRupiah(totalRefund)
                            + " | Bersih: " + ValidasiUtil.formatRupiah(bersih));
                    } else {
                        modelTabel.setColumnIdentifiers(new String[]{"Kode", "Nama Lapangan", "Jumlah Booking", "Total Jam", "Total Nilai"});
                        int totalBooking = 0;
                        int totalJam = 0;
                        double totalNilai = 0;
                        for (Object[] r : rows) {
                            int jb = (int) r[2];
                            int tj = (int) r[3];
                            double tn = (double) r[4];
                            totalBooking += jb;
                            totalJam += tj;
                            totalNilai += tn;
                            modelTabel.addRow(new Object[]{
                                r[0], r[1], jb, tj + " jam", ValidasiUtil.formatRupiah(tn)
                            });
                        }
                        lblRingkasan.setText("Total Booking: " + totalBooking + " | Total Jam: " + totalJam + " jam | Total Nilai: " + ValidasiUtil.formatRupiah(totalNilai));
                    }
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(FormLaporan.this, "Gagal memuat laporan: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        }.execute();
    }
}
