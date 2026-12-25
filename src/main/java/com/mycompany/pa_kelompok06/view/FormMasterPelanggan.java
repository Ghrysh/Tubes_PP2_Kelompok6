package com.mycompany.pa_kelompok06.view;

import com.mycompany.pa_kelompok06.dao.PelangganDAO;
import com.mycompany.pa_kelompok06.dao.impl.PelangganDAOImpl;
import com.mycompany.pa_kelompok06.model.Pelanggan;
import com.mycompany.pa_kelompok06.util.ValidasiUtil;
import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingWorker;
import javax.swing.table.DefaultTableModel;

public class FormMasterPelanggan extends JFrame {

    private final PelangganDAO pelangganDAO = new PelangganDAOImpl();
    private final JTextField txtNama = new JTextField();
    private final JTextField txtNoHp = new JTextField();
    private final JTextField txtEmail = new JTextField();
    private final JTextField txtAlamat = new JTextField();

    private final DefaultTableModel modelTabel = new DefaultTableModel(
        new String[]{"ID", "Nama Pelanggan", "No. HP", "Email", "Alamat"}, 0
    );
    private final JTable tblPelanggan = new JTable(modelTabel);
    private int selectedId = -1;

    public FormMasterPelanggan() {
        setTitle("Master Data Pelanggan");
        setSize(700, 450);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        // === FORM INPUT ===
        JPanel pnlForm = new JPanel(new GridLayout(4, 2, 8, 6));
        pnlForm.setBorder(BorderFactory.createEmptyBorder(10, 15, 5, 15));
        pnlForm.add(new JLabel("Nama Pelanggan:")); pnlForm.add(txtNama);
        pnlForm.add(new JLabel("No. HP:")); pnlForm.add(txtNoHp);
        pnlForm.add(new JLabel("Email:")); pnlForm.add(txtEmail);
        pnlForm.add(new JLabel("Alamat:")); pnlForm.add(txtAlamat);

        JPanel pnlTombol = new JPanel();
        JButton btnTambah = new JButton("Tambah");
        JButton btnUbah = new JButton("Ubah");
        JButton btnHapus = new JButton("Hapus");
        JButton btnReset = new JButton("Reset");
        pnlTombol.add(btnTambah);
        pnlTombol.add(btnUbah);
        pnlTombol.add(btnHapus);
        pnlTombol.add(btnReset);

        JPanel pnlAtas = new JPanel(new BorderLayout());
        pnlAtas.add(pnlForm, BorderLayout.CENTER);
        pnlAtas.add(pnlTombol, BorderLayout.SOUTH);
        add(pnlAtas, BorderLayout.NORTH);

        // === TABEL ===
        add(new JScrollPane(tblPelanggan), BorderLayout.CENTER);

        // === EVENT ===
        btnTambah.addActionListener(e -> simpanData(false));
        btnUbah.addActionListener(e -> simpanData(true));
        btnHapus.addActionListener(e -> hapusData());
        btnReset.addActionListener(e -> resetForm());
        tblPelanggan.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) pilihBaris();
        });

        loadData();
    }

    // === LOAD DATA ===
    private void loadData() {
        new SwingWorker<List<Pelanggan>, Void>() {
            @Override
            protected List<Pelanggan> doInBackground() throws Exception {
                return pelangganDAO.findAll();
            }

            @Override
            protected void done() {
                try {
                    modelTabel.setRowCount(0);
                    for (Pelanggan p : get()) {
                        modelTabel.addRow(new Object[]{
                            p.getIdPelanggan(), p.getNamaPelanggan(), p.getNoHp(), p.getEmail(), p.getAlamat()
                        });
                    }
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(FormMasterPelanggan.this, "Gagal memuat: " + ex.getMessage());
                }
            }
        }.execute();
    }

    private void pilihBaris() {
        int row = tblPelanggan.getSelectedRow();
        if (row < 0) return;
        selectedId = (int) modelTabel.getValueAt(row, 0);
        txtNama.setText(modelTabel.getValueAt(row, 1).toString());
        txtNoHp.setText(modelTabel.getValueAt(row, 2).toString());
        Object em = modelTabel.getValueAt(row, 3);
        txtEmail.setText(em == null ? "" : em.toString());
        Object al = modelTabel.getValueAt(row, 4);
        txtAlamat.setText(al == null ? "" : al.toString());
    }

    // === SIMPAN / UBAH ===
    private void simpanData(boolean isUpdate) {
        if (isUpdate && selectedId < 0) {
            JOptionPane.showMessageDialog(this, "Pilih data pelanggan terlebih dahulu!");
            return;
        }
        if (ValidasiUtil.isKosong(txtNama.getText()) || !ValidasiUtil.isNoHpValid(txtNoHp.getText())) {
            JOptionPane.showMessageDialog(this, "Nama wajib diisi dan No. HP harus 10-15 digit angka!", "Validasi", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (!ValidasiUtil.isEmailValid(txtEmail.getText())) {
            JOptionPane.showMessageDialog(this, "Format email tidak valid!", "Validasi", JOptionPane.WARNING_MESSAGE);
            return;
        }

        Pelanggan p = new Pelanggan(
            isUpdate ? selectedId : 0,
            txtNama.getText().trim(),
            txtNoHp.getText().trim(),
            txtEmail.getText().trim(),
            txtAlamat.getText().trim()
        );

        new SwingWorker<Void, Void>() {
            @Override
            protected Void doInBackground() throws Exception {
                if (isUpdate) pelangganDAO.update(p);
                else pelangganDAO.insert(p);
                return null;
            }

            @Override
            protected void done() {
                try {
                    get();
                    JOptionPane.showMessageDialog(FormMasterPelanggan.this, "Data pelanggan berhasil disimpan.");
                    resetForm();
                    loadData();
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(FormMasterPelanggan.this, "Gagal menyimpan: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        }.execute();
    }

    // === HAPUS ===
    private void hapusData() {
        if (selectedId < 0) {
            JOptionPane.showMessageDialog(this, "Pilih data yang akan dihapus!");
            return;
        }
        int konfirm = JOptionPane.showConfirmDialog(this, "Hapus pelanggan ini?", "Konfirmasi", JOptionPane.YES_NO_OPTION);
        if (konfirm != JOptionPane.YES_OPTION) return;

        new SwingWorker<Void, Void>() {
            @Override
            protected Void doInBackground() throws Exception {
                pelangganDAO.delete(selectedId);
                return null;
            }

            @Override
            protected void done() {
                try {
                    get();
                    JOptionPane.showMessageDialog(FormMasterPelanggan.this, "Pelanggan berhasil dihapus.");
                    resetForm();
                    loadData();
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(FormMasterPelanggan.this, "Gagal menghapus (mungkin sudah ada transaksi): " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        }.execute();
    }

    private void resetForm() {
        selectedId = -1;
        txtNama.setText("");
        txtNoHp.setText("");
        txtEmail.setText("");
        txtAlamat.setText("");
    }
}
