package com.banksystem.repository.jdbc;

import com.banksystem.model.Transaksi;
import com.banksystem.repository.TransaksiRepository;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

public class JdbcTransaksiRepository implements TransaksiRepository {

    @Override
    public List<Transaksi> findAll(Connection conn) throws SQLException {

        String sql = "SELECT t.id, t.id_transaksi, t.jenis, t.nominal, t.tanggal, "
                + "t.status, t.keterangan, t.user_id, u.username AS petugas_nama "
                + "FROM transaksi t LEFT JOIN users u ON u.id_user = t.user_id "
                + "ORDER BY t.id";
        List<Transaksi> hasil = new ArrayList<>();

        try (Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            while (rs.next()) {
                Timestamp tanggal = rs.getTimestamp("tanggal");

                Transaksi transaksi = new Transaksi(
                        rs.getLong("id"),
                        rs.getString("id_transaksi"),
                        rs.getString("jenis"),
                        rs.getBigDecimal("nominal"),
                        tanggal.toLocalDateTime(),
                        rs.getString("status"),
                        rs.getString("keterangan")
                );
                transaksi.setUserId(rs.getString("user_id"));
                transaksi.setPetugasNama(rs.getString("petugas_nama"));
                hasil.add(transaksi);
            }
        }

        return hasil;
    }

    @Override
    public long save(Connection conn, Transaksi transaksi)
            throws SQLException {

        String sql = "INSERT INTO transaksi "
                + "(id_transaksi, jenis, nominal, tanggal, status, keterangan, user_id) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?)";

        try (PreparedStatement ps = conn.prepareStatement(
                sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, "TMP");
            ps.setString(2, transaksi.getJenisTransaksi());
            ps.setBigDecimal(3, transaksi.getNominal());
            ps.setTimestamp(4, Timestamp.valueOf(
                    transaksi.getTanggalTransaksi()));
            ps.setString(5, transaksi.getStatus());
            ps.setString(6, transaksi.getKeterangan());
            ps.setString(7, transaksi.getUserId());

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
    public void updateIdTransaksi(
            Connection conn, long id, String idTransaksi) throws SQLException {

        try (PreparedStatement ps = conn.prepareStatement(
                "UPDATE transaksi SET id_transaksi = ? WHERE id = ?")) {
            ps.setString(1, idTransaksi);
            ps.setLong(2, id);
            ps.executeUpdate();
        }
    }
}
