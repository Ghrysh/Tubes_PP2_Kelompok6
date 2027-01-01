package com.mycompany.pa_kelompok06;

import com.mycompany.pa_kelompok06.view.FormLogin;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;

public class PA_Kelompok06 {

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {
        }
        SwingUtilities.invokeLater(() -> new FormLogin().setVisible(true));
    }
}