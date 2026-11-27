package com.banksystem.db;

import java.sql.Connection;
import java.sql.SQLException;

/**
 * Satu unit transaksi database. Seluruh perubahan saldo dan pencatatan
 * transaksi dalam satu operasi bank terjadi pada Connection yang sama,
 * lalu di-commit bersamaan. Jika gagal, close() otomatis melakukan rollback.
 */
public class UnitOfWork implements AutoCloseable {

    private final Connection connection;
    private boolean selesai;

    private UnitOfWork(Connection connection) {
        this.connection = connection;
    }

    public static UnitOfWork mulai() throws SQLException {
        Connection koneksi = DbConfig.getConnection();
        koneksi.setAutoCommit(false);
        return new UnitOfWork(koneksi);
    }

    public Connection getConnection() {
        return connection;
    }

    public void commit() throws SQLException {
        connection.commit();
        selesai = true;
    }

    public void rollback() {
        try {
            if (!selesai) {
                connection.rollback();
                selesai = true;
            }
        } catch (SQLException e) {
            System.out.println("Gagal rollback database: " + e.getMessage());
        }
    }

    @Override
    public void close() {
        rollback();
        try {
            connection.close();
        } catch (SQLException e) {
            System.out.println("Gagal menutup koneksi: " + e.getMessage());
        }
    }
}
