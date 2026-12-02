package com.banksystem.repository;

import com.banksystem.model.Nasabah;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

// [OOP - Abstraction] Interface repository sebagai kontrak akses data Nasabah tanpa detail SQL/JDBC.
public interface NasabahRepository {

    List<Nasabah> findAll(Connection conn) throws SQLException;

    boolean existsByNik(Connection conn, String nik) throws SQLException;

    boolean existsById(Connection conn, String idNasabah) throws SQLException;

    long save(Connection conn, Nasabah nasabah) throws SQLException;

    void update(Connection conn, Nasabah nasabah) throws SQLException;

    void deletePermanen(Connection conn, String idNasabah) throws SQLException;

    int countByStatus(Connection conn, String status) throws SQLException;
}
