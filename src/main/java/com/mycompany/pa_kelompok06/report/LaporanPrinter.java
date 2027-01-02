package com.mycompany.pa_kelompok06.report;

import java.awt.BorderLayout;
import java.awt.Font;
import java.awt.print.PrinterException;
import java.text.MessageFormat;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextArea;

public class LaporanPrinter {

    // === PRATINJAU LAPORAN ===
    public static void tampilkanPratinjau(JFrame parent, String judul, String periode, JTable table, String ringkasan) {
        StringBuilder sb = new StringBuilder();
        sb.append("============================================================\n");
        sb.append("            GOR ARENA 7 - ").append(judul.toUpperCase()).append("\n");
        sb.append("            Periode: ").append(periode).append("\n");
        sb.append("============================================================\n\n");

        for (int c = 0; c < table.getColumnCount(); c++) {
            sb.append(String.format("%-18s", table.getColumnName(c)));
        }
        sb.append("\n------------------------------------------------------------\n");

        for (int r = 0; r < table.getRowCount(); r++) {
            for (int c = 0; c < table.getColumnCount(); c++) {
                Object val = table.getValueAt(r, c);
                sb.append(String.format("%-18s", val == null ? "" : val.toString()));
            }
            sb.append("\n");
        }

        sb.append("------------------------------------------------------------\n");
        sb.append(ringkasan).append("\n");
        sb.append("============================================================\n");

        JDialog dialog = new JDialog(parent, "Pratinjau Cetak - " + judul, true);
        dialog.setSize(720, 480);
        dialog.setLocationRelativeTo(parent);
        dialog.setLayout(new BorderLayout(8, 8));

        JTextArea area = new JTextArea(sb.toString());
        area.setEditable(false);
        area.setFont(new Font("Monospaced", Font.PLAIN, 12));
        dialog.add(new JScrollPane(area), BorderLayout.CENTER);

        JButton btnCetak = new JButton("Cetak Sekarang");
        btnCetak.addActionListener(e -> cetakTabel(parent, judul + " (" + periode + ")", table, ringkasan));
        JPanel pnlBawah = new JPanel();
        pnlBawah.add(btnCetak);
        dialog.add(pnlBawah, BorderLayout.SOUTH);

        dialog.setVisible(true);
    }

    // === CETAK SWING ===
    public static void cetakTabel(JFrame parent, String headerText, JTable table, String footerText) {
        try {
            MessageFormat header = new MessageFormat(headerText);
            MessageFormat footer = new MessageFormat(footerText + " | Halaman {0}");
            boolean selesai = table.print(JTable.PrintMode.FIT_WIDTH, header, footer);
            if (selesai) {
                JOptionPane.showMessageDialog(parent, "Laporan berhasil dikirim ke printer.");
            }
        } catch (PrinterException e) {
            JOptionPane.showMessageDialog(parent, "Gagal mencetak: " + e.getMessage(), "Error Cetak", JOptionPane.ERROR_MESSAGE);
        }
    }
}
