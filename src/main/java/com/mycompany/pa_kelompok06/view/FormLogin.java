package com.mycompany.pa_kelompok06.view;

import com.mycompany.pa_kelompok06.dao.PenggunaDAO;
import com.mycompany.pa_kelompok06.dao.impl.PenggunaDAOImpl;
import com.mycompany.pa_kelompok06.model.Pengguna;
import com.mycompany.pa_kelompok06.util.ValidasiUtil;
import java.awt.BorderLayout;
import java.awt.Font;
import java.awt.GridLayout;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.SwingWorker;

public class FormLogin extends JFrame {

    private final JTextField txtUsername = new JTextField();
    private final JPasswordField txtPassword = new JPasswordField();
    private final JButton btnLogin = new JButton("Login");
    private final PenggunaDAO penggunaDAO = new PenggunaDAOImpl();

    public FormLogin() {
        setTitle("Login - GOR Arena 7 Futsal");
        setSize(380, 230);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        // === HEADER ===
        JLabel lblJudul = new JLabel("GOR ARENA 7 FUTSAL", SwingConstants.CENTER);
        lblJudul.setFont(new Font("SansSerif", Font.BOLD, 16));
        lblJudul.setBorder(BorderFactory.createEmptyBorder(12, 10, 5, 10));
        add(lblJudul, BorderLayout.NORTH);

        // === FORM INPUT ===
        JPanel pnlForm = new JPanel(new GridLayout(2, 2, 8, 10));
        pnlForm.setBorder(BorderFactory.createEmptyBorder(10, 25, 10, 25));
        pnlForm.add(new JLabel("Username:"));
        pnlForm.add(txtUsername);
        pnlForm.add(new JLabel("Password:"));
        pnlForm.add(txtPassword);
        add(pnlForm, BorderLayout.CENTER);

        // === TOMBOL LOGIN ===
        JPanel pnlBawah = new JPanel();
        pnlBawah.setBorder(BorderFactory.createEmptyBorder(0, 10, 12, 10));
        pnlBawah.add(btnLogin);
        add(pnlBawah, BorderLayout.SOUTH);

        btnLogin.addActionListener(e -> prosesLogin());
        txtPassword.addActionListener(e -> prosesLogin());
    }

    // === PROSES LOGIN ===
    private void prosesLogin() {
        String username = txtUsername.getText().trim();
        String password = new String(txtPassword.getPassword());

        if (ValidasiUtil.isKosong(username) || ValidasiUtil.isKosong(password)) {
            JOptionPane.showMessageDialog(this, "Username dan password wajib diisi!", "Validasi", JOptionPane.WARNING_MESSAGE);
            return;
        }

        btnLogin.setEnabled(false);
        new SwingWorker<Pengguna, Void>() {
            @Override
            protected Pengguna doInBackground() throws Exception {
                return penggunaDAO.login(username, password);
            }

            @Override
            protected void done() {
                btnLogin.setEnabled(true);
                try {
                    Pengguna user = get();
                    if (user == null) {
                        JOptionPane.showMessageDialog(FormLogin.this, "Username atau password salah!", "Login Gagal", JOptionPane.ERROR_MESSAGE);
                        return;
                    }
                    new MenuUtama(user).setVisible(true);
                    dispose();
                } catch (Exception ex) {
                    Throwable cause = ex.getCause() != null ? ex.getCause() : ex;
                    JOptionPane.showMessageDialog(FormLogin.this, cause.getMessage(), "Login Gagal", JOptionPane.ERROR_MESSAGE);
                }
            }
        }.execute();
    }
}
