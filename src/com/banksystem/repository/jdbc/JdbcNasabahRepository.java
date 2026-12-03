package com.banksystem.repository.jdbc;

import com.banksystem.model.Nasabah;
import com.banksystem.model.StatusNasabah;
import com.banksystem.repository.NasabahRepository;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class JdbcNasabahRepository implements NasabahRepository {

    @Override
    public List<Nasabah> findAll(Connection conn) throws SQLException {

        String sql = "SELECT id_nasabah, nik, nama, alamat, no_telepon, email, "
                + "pin_hash, status, tanggal_ditutup, keterangan_penutupan "
                + "FROM nasabah ORDER BY id";

        List<Nasabah> hasil = new ArrayList<>();

        try (Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            while (rs.next()) {
                Date tanggalTutup = rs.getDate("tanggal_ditutup");

                hasil.add(Nasabah.dariDatabase(
                        rs.getString("id_nasabah"),
                        rs.getString("nik"),
                        rs.getString("nama"),
                        rs.getString("alamat"),
                        rs.getString("no_telepon"),
                        rs.getString("email"),
                        rs.getString("pin_hash"),
                        StatusNasabah.valueOf(rs.getString("status")),
                        tanggalTutup == null ? null : tanggalTutup.toLocalDate(),
                        rs.getString("keterangan_penutupan")
                ));
            }
        }

        return hasil;
    }

    @Override
    public boolean existsByNik(Connection conn, String nik) throws SQLException {
        return exists(conn, "nik", nik);
    }

    @Override
    public boolean existsById(Connection conn, String id) throws SQLException {
        return exists(conn, "id_nasabah", id);
    }

    private boolean exists(Connection conn, String kolom, String nilai)
            throws SQLException {

        String sql = "SELECT COUNT(*) FROM nasabah WHERE " + kolom + " = ?";

        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, nilai);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1) > 0;
            }
        }
    }

    @Override
    public long save(Connection conn, Nasabah nasabah) throws SQLException {

        String sql = "INSERT INTO nasabah "
                + "(id_nasabah, nik, nama, alamat, no_telepon, email, "
                + "pin_hash, status) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";

        try (PreparedStatement ps = conn.prepareStatement(
                sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, nasabah.getIdNasabah());
            ps.setString(2, nasabah.getNik());
            ps.setString(3, nasabah.getNama());
            ps.setString(4, nasabah.getAlamat());
            ps.setString(5, nasabah.getNoTelepon());
            ps.setString(6, nasabah.getEmail());
            ps.setString(7, nasabah.getPinHash());
            ps.setString(8, nasabah.getStatus().name());

            ps.executeUpdate();

            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    return keys.getLong(1);
                }
            }
        }

        return 0;
    }

    @Override
    public void update(Connection conn, Nasabah nasabah) throws SQLException {

        String sql = "UPDATE nasabah SET nama = ?, alamat = ?, no_telepon = ?, "
                + "email = ?, pin_hash = ?, status = ?, tanggal_ditutup = ?, "
                + "keterangan_penutupan = ? WHERE id_nasabah = ?";

        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, nasabah.getNama());
            ps.setString(2, nasabah.getAlamat());
            ps.setString(3, nasabah.getNoTelepon());
            ps.setString(4, nasabah.getEmail());
            ps.setString(5, nasabah.getPinHash());
            ps.setString(6, nasabah.getStatus().name());

            if (nasabah.getTanggalDitutup() == null) {
                ps.setNull(7, java.sql.Types.DATE);
            } else {
                ps.setDate(7, Date.valueOf(nasabah.getTanggalDitutup()));
            }

            ps.setString(8, nasabah.getKeteranganPenutupan());
            ps.setString(9, nasabah.getIdNasabah());
            ps.executeUpdate();
        }
    }

    @Override
    public void deletePermanen(Connection conn, String idNasabah)
            throws SQLException {

        try (PreparedStatement ps = conn.prepareStatement(
                "DELETE FROM nasabah WHERE id_nasabah = ?")) {
            ps.setString(1, idNasabah);
            ps.executeUpdate();
        }
    }

    @Override
    public int countByStatus(Connection conn, String status)
            throws SQLException {

        try (PreparedStatement ps = conn.prepareStatement(
                "SELECT COUNT(*) FROM nasabah WHERE status = ?")) {
            ps.setString(1, status);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1);
            }
        }
    }
}
