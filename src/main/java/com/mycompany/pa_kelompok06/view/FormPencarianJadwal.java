package com.mycompany.pa_kelompok06.view;

import com.mycompany.pa_kelompok06.dao.BookingDAO;
import com.mycompany.pa_kelompok06.dao.LapanganDAO;
import com.mycompany.pa_kelompok06.dao.impl.BookingDAOImpl;
import com.mycompany.pa_kelompok06.dao.impl.LapanganDAOImpl;
import com.mycompany.pa_kelompok06.model.Booking;
import com.mycompany.pa_kelompok06.model.Lapangan;
import com.mycompany.pa_kelompok06.util.ValidasiUtil;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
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

public class FormPencarianJadwal extends JFrame {

    private final BookingDAO bookingDAO = new BookingDAOImpl();
    private final LapanganDAO lapanganDAO = new LapanganDAOImpl();

    private final JTextField txtTanggal = new JTextField(10);
    private final JComboBox<Object> cmbLapangan = new JComboBox<>();
    private final JComboBox<String> cmbStatus = new JComboBox<>(new String[]{
        "SEMUA", "MENUNGGU_DP", "TERKONFIRMASI", "LUNAS", "DIBATALKAN", "BATAL_OTOMATIS"
    });
    private final JTextField txtKeyword = new JTextField(14);
    private final JLabel lblInfoHasil = new JLabel(" ");

    private final DefaultTableModel modelTabel = new DefaultTableModel(
        new String[]{"Kode", "Tanggal", "Jam", "Durasi", "Lapangan", "Pelanggan", "Total", "Status"}, 0
    );
    private final JTable tblHasil = new JTable(modelTabel);

    public FormPencarianJadwal() {
        setTitle("F5: Pencarian Jadwal & Booking (MySQL)");
        setSize(850, 480);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        // === PANEL FILTER ===
        JPanel pnlFilter = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 8));
        pnlFilter.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));
        pnlFilter.add(new JLabel("Tanggal (YYYY-MM-DD):")); pnlFilter.add(txtTanggal);
        pnlFilter.add(new JLabel("Lapangan:")); pnlFilter.add(cmbLapangan);
        pnlFilter.add(new JLabel("Status:")); pnlFilter.add(cmbStatus);
        pnlFilter.add(new JLabel("Kata Kunci:")); pnlFilter.add(txtKeyword);

        JButton btnCari = new JButton("Cari");
        JButton btnReset = new JButton("Reset");
        pnlFilter.add(btnCari);
        pnlFilter.add(btnReset);
        add(pnlFilter, BorderLayout.NORTH);

        // === TABEL HASIL ===
        add(new JScrollPane(tblHasil), BorderLayout.CENTER);

        lblInfoHasil.setBorder(BorderFactory.createEmptyBorder(5, 15, 10, 15));
        add(lblInfoHasil, BorderLayout.SOUTH);

        btnCari.addActionListener(e -> cariData());
        btnReset.addActionListener(e -> {
            txtTanggal.setText("");
            cmbLapangan.setSelectedIndex(0);
            cmbStatus.setSelectedIndex(0);
            txtKeyword.setText("");
            cariData();
        });

        loadLapangan();
        cariData();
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
                    for (Lapangan l : get()) {
                        cmbLapangan.addItem(l);
                    }
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(FormPencarianJadwal.this, "Gagal memuat lapangan: " + ex.getMessage());
                }
            }
        }.execute();
    }

    // === EKSEKUSI PENCARIAN MYSQL ===
    private void cariData() {
        LocalDate tgl = null;
        if (!ValidasiUtil.isKosong(txtTanggal.getText())) {
            tgl = ValidasiUtil.parseTanggal(txtTanggal.getText());
            if (tgl == null) {
                JOptionPane.showMessageDialog(this, "Format tanggal harus YYYY-MM-DD!", "Validasi", JOptionPane.WARNING_MESSAGE);
                return;
            }
        }

        Object lapObj = cmbLapangan.getSelectedItem();
        Integer idLap = (lapObj instanceof Lapangan) ? ((Lapangan) lapObj).getIdLapangan() : null;
        String status = cmbStatus.getSelectedItem().toString();
        String keyword = txtKeyword.getText();
        LocalDate finalTgl = tgl;

        new SwingWorker<List<Booking>, Void>() {
            @Override
            protected List<Booking> doInBackground() throws Exception {
                return bookingDAO.cariJadwal(finalTgl, idLap, status, keyword);
            }

            @Override
            protected void done() {
                try {
                    List<Booking> hasil = get();
                    modelTabel.setRowCount(0);
                    if (hasil.isEmpty()) {
                        lblInfoHasil.setText("Data tidak ditemukan.");
                        JOptionPane.showMessageDialog(FormPencarianJadwal.this, "Data tidak ditemukan.", "Info Pencarian", JOptionPane.INFORMATION_MESSAGE);
                    } else {
                        for (Booking b : hasil) {
                            modelTabel.addRow(new Object[]{
                                b.getKodeBooking(), b.getTanggalMain(), b.getJamMulai(), b.getDurasiJam() + " jam",
                                b.getNamaLapangan(), b.getNamaPelanggan(), ValidasiUtil.formatRupiah(b.getTotalBiaya()), b.getStatusBooking()
                            });
                        }
                        lblInfoHasil.setText("Menampilkan " + hasil.size() + " data.");
                    }
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(FormPencarianJadwal.this, "Gagal mencari data: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        }.execute();
    }
}
