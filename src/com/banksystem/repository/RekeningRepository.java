package com.banksystem.repository;

import com.banksystem.model.Nasabah;
import com.banksystem.model.Rekening;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;
import java.util.function.Function;

// [OOP - Abstraction] Interface repository sebagai kontrak akses data agar service terpisah dari detail SQL/JDBC.
public interface RekeningRepository {

    List<Rekening> findAll(
            Connection conn,
            Function<String, Nasabah> pencariNasabah) throws SQLException;

    /** Insert rekening dengan nomor sementara; mengembalikan primary key. */
    long save(Connection conn, Rekening rekening) throws SQLException;

    /** Menetapkan nomor rekening final dari primary key database. */
    void updateNomor(Connection conn, long id, String nomor) throws SQLException;

    /** Update saldo/status dengan optimistic locking (kolom version). */
    void update(Connection conn, Rekening rekening) throws SQLException;

    /** Dipakai saat penghapusan permanen nasabah yang sudah DITUTUP. */
    void deleteByNasabah(Connection conn, String idNasabah) throws SQLException;
}
