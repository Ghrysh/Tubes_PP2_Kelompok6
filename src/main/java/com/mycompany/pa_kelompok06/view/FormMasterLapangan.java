package com.mycompany.pa_kelompok06.view;

import com.mycompany.pa_kelompok06.dao.LapanganDAO;
import com.mycompany.pa_kelompok06.dao.TarifDAO;
import com.mycompany.pa_kelompok06.dao.impl.LapanganDAOImpl;
import com.mycompany.pa_kelompok06.dao.impl.TarifDAOImpl;
import com.mycompany.pa_kelompok06.model.Lapangan;
import com.mycompany.pa_kelompok06.model.Tarif;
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

public class FormMasterLapangan extends JFrame {

    private final LapanganDAO lapanganDAO = new LapanganDAOImpl();
    private final TarifDAO tarifDAO = new TarifDAOImpl();

    private final JTextField txtKode = new JTextField();
    private final JTextField txtNama = new JTextField();
    private final JTextField txtLantai = new JTextField();
    private final JComboBox<String> cmbStatus = new JComboBox<>(new String[]{"TERSEDIA", "PERAWATAN"});
    private final JTextField txtHargaSiang = new JTextField();
    private final JTextField txtHargaMalam = new JTextField();

    private final DefaultTableModel modelTabel = new DefaultTableModel(
        new String[]{"ID", "Kode", "Nama Lapangan", "Jenis Lantai", "Status"}, 0
    );
    private final JTable tblLapangan = new JTable(modelTabel);

    private int selectedIdLapangan = -1;
    private int idTarifSiang = -1;
    private int idTarifMalam = -1;

    public FormMasterLapangan() {
        setTitle("Master Lapangan & Tarif");
        setSize(720, 480);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        // === FORM INPUT ===
        JPanel pnlForm = new JPanel(new GridLayout(6, 2, 8, 6));
        pnlForm.setBorder(BorderFactory.createEmptyBorder(10, 15, 5, 15));
        pnlForm.add(new JLabel("Kode Lapangan:")); pnlForm.add(txtKode);
        pnlForm.add(new JLabel("Nama Lapangan:")); pnlForm.add(txtNama);
        pnlForm.add(new JLabel("Jenis Lantai:")); pnlForm.add(txtLantai);
        pnlForm.add(new JLabel("Status:")); pnlForm.add(cmbStatus);
        pnlForm.add(new JLabel("Tarif Siang (08:00-17:00):")); pnlForm.add(txtHargaSiang);
        pnlForm.add(new JLabel("Tarif Malam (17:00-23:00):")); pnlForm.add(txtHargaMalam);

        JPanel pnlTombol = new JPanel();
        JButton btnSimpan = new JButton("Tambah Baru");
        JButton btnUbah = new JButton("Simpan Perubahan");
        JButton btnReset = new JButton("Reset");
        pnlTombol.add(btnSimpan);
        pnlTombol.add(btnUbah);
        pnlTombol.add(btnReset);

        JPanel pnlAtas = new JPanel(new BorderLayout());
        pnlAtas.add(pnlForm, BorderLayout.CENTER);
        pnlAtas.add(pnlTombol, BorderLayout.SOUTH);
        add(pnlAtas, BorderLayout.NORTH);

        // === TABEL DATA ===
        add(new JScrollPane(tblLapangan), BorderLayout.CENTER);

        // === EVENT ===
        btnSimpan.addActionListener(e -> tambahLapangan());
        btnUbah.addActionListener(e -> ubahLapanganDanTarif());
        btnReset.addActionListener(e -> resetForm());
        tblLapangan.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) pilihBaris();
        });

        loadData();
    }

    // === LOAD DATA ===
    private void loadData() {
        new SwingWorker<List<Lapangan>, Void>() {
            @Override
            protected List<Lapangan> doInBackground() throws Exception {
                return lapanganDAO.findAll();
            }

            @Override
            protected void done() {
                try {
                    modelTabel.setRowCount(0);
                    for (Lapangan l : get()) {
                        modelTabel.addRow(new Object[]{
                            l.getIdLapangan(), l.getKodeLapangan(), l.getNamaLapangan(), l.getJenisLantai(), l.getStatus()
                        });
                    }
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(FormMasterLapangan.this, "Gagal memuat data: " + ex.getMessage());
                }
            }
        }.execute();
    }

    // === PILIH BARIS & LOAD TARIF ===
    private void pilihBaris() {
        int row = tblLapangan.getSelectedRow();
        if (row < 0) return;

        selectedIdLapangan = (int) modelTabel.getValueAt(row, 0);
        txtKode.setText(modelTabel.getValueAt(row, 1).toString());
        txtNama.setText(modelTabel.getValueAt(row, 2).toString());
        txtLantai.setText(modelTabel.getValueAt(row, 3).toString());
        cmbStatus.setSelectedItem(modelTabel.getValueAt(row, 4).toString());

        new SwingWorker<List<Tarif>, Void>() {
            @Override
            protected List<Tarif> doInBackground() throws Exception {
                return tarifDAO.findByLapangan(selectedIdLapangan);
            }

            @Override
            protected void done() {
                try {
                    idTarifSiang = -1;
                    idTarifMalam = -1;
                    for (Tarif t : get()) {
                        if ("SIANG".equals(t.getKategoriWaktu())) {
                            idTarifSiang = t.getIdTarif();
                            txtHargaSiang.setText(String.valueOf((long) t.getHargaPerJam()));
                        } else {
                            idTarifMalam = t.getIdTarif();
                            txtHargaMalam.setText(String.valueOf((long) t.getHargaPerJam()));
                        }
                    }
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(FormMasterLapangan.this, "Gagal memuat tarif: " + ex.getMessage());
                }
            }
        }.execute();
    }

    // === TAMBAH LAPANGAN ===
    private void tambahLapangan() {
        if (ValidasiUtil.isKosong(txtKode.getText()) || ValidasiUtil.isKosong(txtNama.getText()) || ValidasiUtil.isKosong(txtLantai.getText())) {
            JOptionPane.showMessageDialog(this, "Kode, nama, dan jenis lantai wajib diisi!", "Validasi", JOptionPane.WARNING_MESSAGE);
            return;
        }
        Lapangan l = new Lapangan(0, txtKode.getText().trim(), txtNama.getText().trim(), txtLantai.getText().trim(), cmbStatus.getSelectedItem().toString());
        new SwingWorker<Void, Void>() {
            @Override
            protected Void doInBackground() throws Exception {
                lapanganDAO.insert(l);
                return null;
            }

            @Override
            protected void done() {
                try {
                    get();
                    JOptionPane.showMessageDialog(FormMasterLapangan.this, "Lapangan berhasil ditambahkan (tarif default dibuat).");
                    resetForm();
                    loadData();
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(FormMasterLapangan.this, "Gagal menambah: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        }.execute();
    }

    // === UBAH LAPANGAN & TARIF ===
    private void ubahLapanganDanTarif() {
        if (selectedIdLapangan < 0) {
            JOptionPane.showMessageDialog(this, "Pilih lapangan di tabel terlebih dahulu!");
            return;
        }
        Double hSiang = ValidasiUtil.parseNominalNonNegatif(txtHargaSiang.getText());
        Double hMalam = ValidasiUtil.parseNominalNonNegatif(txtHargaMalam.getText());
        if (hSiang == null || hMalam == null) {
            JOptionPane.showMessageDialog(this, "Tarif siang dan malam harus berupa angka >= 0!", "Validasi", JOptionPane.WARNING_MESSAGE);
            return;
        }

        Lapangan l = new Lapangan(selectedIdLapangan, txtKode.getText().trim(), txtNama.getText().trim(), txtLantai.getText().trim(), cmbStatus.getSelectedItem().toString());
        new SwingWorker<Void, Void>() {
            @Override
            protected Void doInBackground() throws Exception {
                lapanganDAO.update(l);
                if (idTarifSiang > 0) tarifDAO.updateHarga(idTarifSiang, hSiang);
                if (idTarifMalam > 0) tarifDAO.updateHarga(idTarifMalam, hMalam);
                return null;
            }

            @Override
            protected void done() {
                try {
                    get();
                    JOptionPane.showMessageDialog(FormMasterLapangan.this, "Data lapangan & tarif berhasil diperbarui.");
                    resetForm();
                    loadData();
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(FormMasterLapangan.this, "Gagal memperbarui: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        }.execute();
    }

    private void resetForm() {
        selectedIdLapangan = -1;
        idTarifSiang = -1;
        idTarifMalam = -1;
        txtKode.setText("");
        txtNama.setText("");
        txtLantai.setText("");
        txtHargaSiang.setText("");
        txtHargaMalam.setText("");
        cmbStatus.setSelectedIndex(0);
    }
}