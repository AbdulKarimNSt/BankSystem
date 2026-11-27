package com.banksystem.db;

import java.io.FileInputStream;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/**
 * Konfigurasi koneksi database.
 *
 * Prioritas: system property (-Ddb.url=...) > file config/db.properties >
 * nilai default. System property dipakai untuk menjalankan pengujian dengan
 * H2 in-memory tanpa menyentuh database MySQL utama.
 */
public final class DbConfig {

    private static final Properties PROPERTIES = muat();

    private DbConfig() {
    }

    private static Properties muat() {

        Properties props = new Properties();

        // Nilai default
        props.setProperty("db.driver", "com.mysql.cj.jdbc.Driver");
        props.setProperty("db.url", "jdbc:mysql://localhost:3306/banksystem");
        props.setProperty("db.user", "root");
        props.setProperty("db.password", "");

        try (InputStream file = new FileInputStream("config/db.properties")) {
            props.load(file);
        } catch (Exception ignored) {
            try (InputStream resource =
                         DbConfig.class.getResourceAsStream("/db.properties")) {
                if (resource != null) {
                    props.load(resource);
                }
            } catch (Exception fallbackError) {
                // Pakai nilai default
            }
        }

        // System property memiliki prioritas tertinggi
        for (String kunci : new String[]{
                "db.driver", "db.url", "db.user", "db.password"}) {
            String nilai = System.getProperty(kunci);
            if (nilai != null) {
                props.setProperty(kunci, nilai);
            }
        }

        return props;
    }

    public static String getUrl() {
        return PROPERTIES.getProperty("db.url");
    }

    public static String getUser() {
        return PROPERTIES.getProperty("db.user");
    }

    public static String getPassword() {
        return PROPERTIES.getProperty("db.password");
    }

    public static Connection getConnection() throws SQLException {

        try {
            Class.forName(PROPERTIES.getProperty("db.driver"));
        } catch (ClassNotFoundException e) {
            throw new SQLException(
                    "Driver database tidak ditemukan: "
                            + PROPERTIES.getProperty("db.driver"), e
            );
        }

        Connection koneksi = DriverManager.getConnection(
                getUrl(), getUser(), getPassword()
        );
        koneksi.setAutoCommit(true);
        return koneksi;
    }
}
