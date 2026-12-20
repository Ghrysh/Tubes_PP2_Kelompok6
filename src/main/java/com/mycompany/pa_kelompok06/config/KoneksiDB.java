package com.mycompany.pa_kelompok06.config;

import java.io.FileInputStream;
import java.io.IOException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

public class KoneksiDB {

    // === KONFIGURASI KONEKSI ===
    private static final String CONFIG_PATH = "config/db.properties";

    public static Connection getConnection() throws SQLException {
        Properties props = new Properties();
        try (FileInputStream fis = new FileInputStream(CONFIG_PATH)) {
            props.load(fis);
        } catch (IOException e) {
            throw new SQLException("File konfigurasi tidak ditemukan: " + CONFIG_PATH, e);
        }

        String url = props.getProperty("db.url");
        String user = props.getProperty("db.user");
        String password = props.getProperty("db.password", "");
        return DriverManager.getConnection(url, user, password);
    }
}
