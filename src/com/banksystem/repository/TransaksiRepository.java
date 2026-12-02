package com.banksystem.repository;

import com.banksystem.model.Transaksi;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

// [OOP - Abstraction] Interface repository sebagai kontrak akses data Transaksi tanpa detail SQL/JDBC.
public interface TransaksiRepository {

    List<Transaksi> findAll(Connection conn) throws SQLException;

    /** Insert transaksi dengan id sementara; mengembalikan primary key. */
    long save(Connection conn, Transaksi transaksi) throws SQLException;

    void updateIdTransaksi(
            Connection conn, long id, String idTransaksi) throws SQLException;
}
