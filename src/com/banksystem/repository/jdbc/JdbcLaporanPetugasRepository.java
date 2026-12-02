package com.banksystem.repository.jdbc;

import com.banksystem.model.LaporanPetugas;
import com.banksystem.repository.LaporanPetugasRepository;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class JdbcLaporanPetugasRepository implements LaporanPetugasRepository {

    private static final Pattern ID_LAPORAN = Pattern.compile("^L(\\d+)$");

    private static final String SELECT_DASAR =
            "SELECT l.id, l.id_laporan, l.petugas_id, u.username AS petugas_nama, "
            + "l.nasabah_id, n.nama AS nasabah_nama, l.kategori, l.judul, l.isi, "
            + "l.status, l.catatan_admin, l.ditangani_oleh, l.created_at, l.updated_at "
            + "FROM laporan_petugas l "
            + "LEFT JOIN users u ON u.id_user = l.petugas_id "
            + "LEFT JOIN nasabah n ON n.id_nasabah = l.nasabah_id ";

    @Override
    public List<LaporanPetugas> findAll(Connection conn) throws SQLException {
        return cari(conn, SELECT_DASAR + "ORDER BY l.created_at DESC, l.id DESC", null);
    }

    @Override
    public List<LaporanPetugas> findByPetugas(
            Connection conn, String petugasId) throws SQLException {

        return cari(
                conn,
                SELECT_DASAR + "WHERE l.petugas_id = ? "
                        + "ORDER BY l.created_at DESC, l.id DESC",
                petugasId
        );
    }

    @Override
    public LaporanPetugas findById(Connection conn, String idLaporan)
            throws SQLException {

        List<LaporanPetugas> hasil = cari(
                conn,
                SELECT_DASAR + "WHERE l.id_laporan = ?",
                idLaporan
        );
        return hasil.isEmpty() ? null : hasil.get(0);
    }

    private List<LaporanPetugas> cari(
            Connection conn, String sql, String parameter) throws SQLException {

        List<LaporanPetugas> hasil = new ArrayList<>();

        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            if (parameter != null) {
                ps.setString(1, parameter);
            }

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    hasil.add(baca(rs));
                }
            }
        }

        return hasil;
    }

    private LaporanPetugas baca(ResultSet rs) throws SQLException {
        return LaporanPetugas.dariDatabase(
                rs.getLong("id"),
                rs.getString("id_laporan"),
                rs.getString("petugas_id"),
                rs.getString("petugas_nama"),
                rs.getString("nasabah_id"),
                rs.getString("nasabah_nama"),
                rs.getString("kategori"),
                rs.getString("judul"),
                rs.getString("isi"),
                rs.getString("status"),
                rs.getString("catatan_admin"),
                rs.getString("ditangani_oleh"),
                keWaktu(rs.getTimestamp("created_at")),
                keWaktu(rs.getTimestamp("updated_at"))
        );
    }

    @Override
    public long save(Connection conn, LaporanPetugas laporan)
            throws SQLException {

        String sql = "INSERT INTO laporan_petugas "
                + "(id_laporan, petugas_id, nasabah_id, kategori, judul, isi, "
                + "status, created_at) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";

        try (PreparedStatement ps = conn.prepareStatement(
                sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, laporan.getIdLaporan());
            ps.setString(2, laporan.getPetugasId());
            ps.setString(3, laporan.getNasabahId());
            ps.setString(4, laporan.getKategori());
            ps.setString(5, laporan.getJudul());
            ps.setString(6, laporan.getIsi());
            ps.setString(7, laporan.getStatus());
            ps.setTimestamp(8, Timestamp.valueOf(LocalDateTime.now()));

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
    public void updateStatus(
            Connection conn,
            String idLaporan,
            String status,
            String catatanAdmin,
            String ditanganiOleh) throws SQLException {

        String sql = "UPDATE laporan_petugas SET status = ?, catatan_admin = ?, "
                + "ditangani_oleh = ?, updated_at = ? WHERE id_laporan = ?";

        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, status);
            ps.setString(2, catatanAdmin);
            ps.setString(3, ditanganiOleh);
            ps.setTimestamp(4, Timestamp.valueOf(LocalDateTime.now()));
            ps.setString(5, idLaporan);
            ps.executeUpdate();
        }
    }

    @Override
    public String nextId(Connection conn) throws SQLException {

        int terbesar = 0;

        try (Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(
                     "SELECT id_laporan FROM laporan_petugas")) {

            while (rs.next()) {
                Matcher m = ID_LAPORAN.matcher(rs.getString(1));
                if (m.matches()) {
                    try {
                        terbesar = Math.max(terbesar, Integer.parseInt(m.group(1)));
                    } catch (NumberFormatException e) {
                        // abaikan ID yang tidak sesuai pola
                    }
                }
            }
        }

        return String.format("L%04d", terbesar + 1);
    }

    private LocalDateTime keWaktu(Timestamp timestamp) {
        return timestamp == null ? null : timestamp.toLocalDateTime();
    }
}
