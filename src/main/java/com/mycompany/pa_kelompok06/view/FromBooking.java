package com.mycompany.pa_kelompok06.view;

import com.mycompany.pa_kelompok06.dao.BookingDAO;
import com.mycompany.pa_kelompok06.dao.LapanganDAO;
import com.mycompany.pa_kelompok06.dao.PelangganDAO;
import com.mycompany.pa_kelompok06.dao.TarifDAO;
import com.mycompany.pa_kelompok06.dao.impl.BookingDAOImpl;
import com.mycompany.pa_kelompok06.dao.impl.LapanganDAOImpl;
import com.mycompany.pa_kelompok06.dao.impl.PelangganDAOImpl;
import com.mycompany.pa_kelompok06.dao.impl.TarifDAOImpl;
import com.mycompany.pa_kelompok06.model.Booking;
import com.mycompany.pa_kelompok06.model.Lapangan;
import com.mycompany.pa_kelompok06.model.Pelanggan;
import com.mycompany.pa_kelompok06.model.Pengguna;
import com.mycompany.pa_kelompok06.model.Tarif;
import com.mycompany.pa_kelompok06.util.ValidasiUtil;
import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.SwingWorker;

public class FormBooking extends JFrame {

    private final Pengguna userLogin;
    private final PelangganDAO pelangganDAO = new PelangganDAOImpl();
    private final LapanganDAO lapanganDAO = new LapanganDAOImpl();
    private final TarifDAO tarifDAO = new TarifDAOImpl();
    private final BookingDAO bookingDAO = new BookingDAOImpl();

    private final JComboBox<Pelanggan> cmbPelanggan = new JComboBox<>();
    private final JComboBox<Lapangan> cmbLapangan = new JComboBox<>();
    private final JTextField txtTanggal = new JTextField(LocalDate.now().toString());
    private final JComboBox<String> cmbJamMulai = new JComboBox<>(new String[]{
        "08:00", "09:00", "10:00", "11:00", "12:00", "13:00", "14:00", "15:00",
        "16:00", "17:00", "18:00", "19:00", "20:00", "21:00", "22:00"
    });
    private final JTextField txtDurasi = new JTextField("1");
    private final JLabel lblKategori = new JLabel("-");
    private final JLabel lblTotalBiaya = new JLabel("Rp0");

    private Tarif tarifTerpilih;
    private double estimasiTotal = 0;

    public FormBooking(Pengguna userLogin) {
        this.userLogin = userLogin;
        setTitle("P1: Booking Jadwal Futsal");
        setSize(480, 380);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        // === FORM BOOKING ===
        JPanel pnlForm = new JPanel(new GridLayout(7, 2, 8, 8));
        pnlForm.setBorder(BorderFactory.createEmptyBorder(15, 20, 10, 20));
        pnlForm.add(new JLabel("Pelanggan:")); pnlForm.add(cmbPelanggan);
        pnlForm.add(new JLabel("Lapangan:")); pnlForm.add(cmbLapangan);
        pnlForm.add(new JLabel("Tanggal Main (YYYY-MM-DD):")); pnlForm.add(txtTanggal);
        pnlForm.add(new JLabel("Jam Mulai:")); pnlForm.add(cmbJamMulai);
        pnlForm.add(new JLabel("Durasi (Jam):")); pnlForm.add(txtDurasi);
        pnlForm.add(new JLabel("Kategori Tarif:")); pnlForm.add(lblKategori);
        pnlForm.add(new JLabel("Estimasi Total Biaya:")); pnlForm.add(lblTotalBiaya);
        add(pnlForm, BorderLayout.CENTER);

        // === TOMBOL AKSI ===
        JPanel pnlTombol = new JPanel();
        JButton btnHitung = new JButton("Hitung Tarif");
        JButton btnSimpan = new JButton("Simpan Booking");
        pnlTombol.add(btnHitung);
        pnlTombol.add(btnSimpan);
        add(pnlTombol, BorderLayout.SOUTH);

        btnHitung.addActionListener(e -> hitungEstimasi());
        btnSimpan.addActionListener(e -> simpanBooking());

        loadComboData();
    }

    // === LOAD COMBO ===
    private void loadComboData() {
        new SwingWorker<Void, Void>() {
            List<Pelanggan> listPel;
            List<Lapangan> listLap;

            @Override
            protected Void doInBackground() throws Exception {
                listPel = pelangganDAO.findAll();
                listLap = lapanganDAO.findAll();
                return null;
            }

            @Override
            protected void done() {
                try {
                    get();
                    cmbPelanggan.removeAllItems();
                    for (Pelanggan p : listPel) cmbPelanggan.addItem(p);
                    cmbLapangan.removeAllItems();
                    for (Lapangan l : listLap) cmbLapangan.addItem(l);
                    hitungEstimasi();
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(FormBooking.this, "Gagal memuat master: " + ex.getMessage());
                }
            }
        }.execute();
    }

    // === HITUNG TARIF ===
    private void hitungEstimasi() {
        Lapangan lap = (Lapangan) cmbLapangan.getSelectedItem();
        Integer durasi = ValidasiUtil.parseAngkaPositif(txtDurasi.getText());
        if (lap == null || durasi == null) {
            JOptionPane.showMessageDialog(this, "Durasi harus berupa angka bulat > 0!", "Validasi", JOptionPane.WARNING_MESSAGE);
            return;
        }
        LocalTime jam = LocalTime.parse(cmbJamMulai.getSelectedItem().toString());
        new SwingWorker<Tarif, Void>() {
            @Override
            protected Tarif doInBackground() throws Exception {
                return tarifDAO.cariTarif(lap.getIdLapangan(), jam);
            }

            @Override
            protected void done() {
                try {
                    tarifTerpilih = get();
                    if (tarifTerpilih != null) {
                        estimasiTotal = tarifTerpilih.hitungTarif(durasi);
                        lblKategori.setText(tarifTerpilih.getKategoriWaktu() + " (" + ValidasiUtil.formatRupiah(tarifTerpilih.getHargaPerJam()) + "/jam)");
                        lblTotalBiaya.setText(ValidasiUtil.formatRupiah(estimasiTotal));
                    }
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(FormBooking.this, "Gagal cek tarif: " + ex.getMessage());
                }
            }
        }.execute();
    }

    // === SIMPAN BOOKING ===
    private void simpanBooking() {
        Pelanggan pel = (Pelanggan) cmbPelanggan.getSelectedItem();
        Lapangan lap = (Lapangan) cmbLapangan.getSelectedItem();
        LocalDate tgl = ValidasiUtil.parseTanggal(txtTanggal.getText());
        Integer durasi = ValidasiUtil.parseAngkaPositif(txtDurasi.getText());

        if (pel == null || lap == null || tgl == null || durasi == null) {
            JOptionPane.showMessageDialog(this, "Lengkapi data dengan format benar (Tanggal: YYYY-MM-DD, Durasi > 0)!", "Validasi", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if ("PERAWATAN".equalsIgnoreCase(lap.getStatus())) {
            JOptionPane.showMessageDialog(this, "Lapangan sedang dalam status PERAWATAN!", "Ditolak", JOptionPane.WARNING_MESSAGE);
            return;
        }

        LocalTime jam = LocalTime.parse(cmbJamMulai.getSelectedItem().toString());
        if (jam.plusHours(durasi).isAfter(LocalTime.of(23, 0)) && !jam.plusHours(durasi).equals(LocalTime.of(23, 0))) {
            JOptionPane.showMessageDialog(this, "Jam bermain melebihi jam tutup (23:00)!", "Validasi", JOptionPane.WARNING_MESSAGE);
            return;
        }

        new SwingWorker<String, Void>() {
            @Override
            protected String doInBackground() throws Exception {
                if (bookingDAO.cekBentrok(lap.getIdLapangan(), tgl, jam, durasi)) {
                    throw new IllegalStateException("Jadwal bentrok! Lapangan sudah dibooking pada jam tersebut.");
                }
                Tarif t = tarifDAO.cariTarif(lap.getIdLapangan(), jam);
                if (t == null) {
                    throw new IllegalStateException("Tarif untuk lapangan ini belum diatur.");
                }
                double total = t.hitungTarif(durasi);
                String kode = bookingDAO.generateKodeBooking();

                Booking b = new Booking();
                b.setKodeBooking(kode);
                b.setIdPelanggan(pel.getIdPelanggan());
                b.setIdLapangan(lap.getIdLapangan());
                b.setIdPengguna(userLogin.getIdPengguna());
                b.setIdTarif(t.getIdTarif());
                b.setTanggalMain(tgl);
                b.setJamMulai(jam);
                b.setDurasiJam(durasi);
                b.setTotalBiaya(total);
                b.setBatasBayarDp(LocalDateTime.now().plusHours(2));
                b.setStatusBooking("MENUNGGU_DP");

                bookingDAO.simpan(b);
                return kode;
            }

            @Override
            protected void done() {
                try {
                    String kode = get();
                    JOptionPane.showMessageDialog(FormBooking.this, "Booking berhasil disimpan!\nKode Booking: " + kode + "\nStatus: MENUNGGU_DP");
                    dispose();
                } catch (Exception ex) {
                    Throwable cause = ex.getCause() != null ? ex.getCause() : ex;
                    JOptionPane.showMessageDialog(FormBooking.this, cause.getMessage(), "Booking Ditolak", JOptionPane.ERROR_MESSAGE);
                }
            }
        }.execute();
    }
}