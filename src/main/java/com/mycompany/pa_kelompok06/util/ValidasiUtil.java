package com.mycompany.pa_kelompok06.util;

import java.text.NumberFormat;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.Locale;

public class ValidasiUtil {

    // === VALIDASI TEKS & FORMAT ===
    public static boolean isKosong(String text) {
        return text == null || text.trim().isEmpty();
    }

    public static boolean isNoHpValid(String noHp) {
        return noHp != null && noHp.trim().matches("^[0-9+]{10,15}$");
    }

    public static boolean isEmailValid(String email) {
        if (isKosong(email)) {
            return true;
        }
        return email.trim().matches("^[\\w.-]+@[\\w.-]+\\.[a-zA-Z]{2,}$");
    }

    // === VALIDASI ANGKA & TANGGAL ===
    public static Integer parseAngkaPositif(String text) {
        try {
            int val = Integer.parseInt(text.trim());
            return val > 0 ? val : null;
        } catch (NumberFormatException e) {
            return null;
        }
    }

    public static Double parseNominalNonNegatif(String text) {
        try {
            double val = Double.parseDouble(text.trim());
            return val >= 0 ? val : null;
        } catch (NumberFormatException e) {
            return null;
        }
    }

    public static LocalDate parseTanggal(String text) {
        try {
            return LocalDate.parse(text.trim());
        } catch (DateTimeParseException e) {
            return null;
        }
    }

    // === FORMAT RUPIAH ===
    public static String formatRupiah(double nominal) {
        NumberFormat nf = NumberFormat.getCurrencyInstance(Locale.forLanguageTag("id-ID"));
        return nf.format(nominal);
    }
}