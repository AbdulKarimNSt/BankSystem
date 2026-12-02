package com.banksystem.repository;

import com.banksystem.model.LaporanPetugas;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

// [OOP - Abstraction] Interface repository sebagai kontrak akses data LaporanPetugas tanpa detail SQL/JDBC.
public interface LaporanPetugasRepository {

    List<LaporanPetugas> findAll(Connection conn) throws SQLException;

    List<LaporanPetugas> findByPetugas(Connection conn, String petugasId)
            throws SQLException;

    LaporanPetugas findById(Connection conn, String idLaporan)
            throws SQLException;

    long save(Connection conn, LaporanPetugas laporan) throws SQLException;

    void updateStatus(
            Connection conn,
            String idLaporan,
            String status,
            String catatanAdmin,
            String ditanganiOleh) throws SQLException;

    String nextId(Connection conn) throws SQLException;
}
