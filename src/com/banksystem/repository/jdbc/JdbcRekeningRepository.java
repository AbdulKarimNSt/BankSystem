package com.banksystem.repository.jdbc;

import com.banksystem.model.Deposito;
import com.banksystem.model.Giro;
import com.banksystem.model.Nasabah;
import com.banksystem.model.Rekening;
import com.banksystem.model.StatusRekening;
import com.banksystem.model.Tabungan;
import com.banksystem.repository.RekeningRepository;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;

// [OOP - Abstraction & Polymorphism] Implementasi konkret RekeningRepository berbasis JDBC; mengembalikan subclass Tabungan/Giro/Deposito sebagai Rekening.
public class JdbcRekeningRepository implements RekeningRepository {

    private static final String KOLOM =
            "id, nomor_rekening, nasabah_id, tipe, saldo, status, "
                    + "tanggal_pembukaan, saldo_minimum, suku_bunga, "
                    + "biaya_administrasi, limit_transaksi, nominal_deposito, "
                    + "tenor, tanggal_jatuh_tempo, sudah_dicairkan, version";

    @Override
    public List<Rekening> findAll(
            Connection conn, Function<String, Nasabah> pencariNasabah)
            throws SQLException {

        String sql = "SELECT " + KOLOM + " FROM rekening ORDER BY id";
        List<Rekening> hasil = new ArrayList<>();

        try (Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            while (rs.next()) {
                Nasabah nasabah = pencariNasabah.apply(rs.getString("nasabah_id"));
                if (nasabah == null) {
                    continue;
                }
                hasil.add(buatRekening(rs, nasabah));
            }
        }

        return hasil;
    }

    private Rekening buatRekening(ResultSet rs, Nasabah nasabah)
            throws SQLException {

        String nomor = rs.getString("nomor_rekening");
        BigDecimal saldo = rs.getBigDecimal("saldo");
        String tipe = rs.getString("tipe");

        Rekening rekening;

        if ("TABUNGAN".equals(tipe)) {
            Tabungan tabungan = new Tabungan(nomor, saldo, nasabah);
            tabungan.setSaldoMinimum(rs.getBigDecimal("saldo_minimum"));
            tabungan.setSukuBunga(rs.getBigDecimal("suku_bunga"));
            tabungan.setBiayaAdministrasi(rs.getBigDecimal("biaya_administrasi"));
            rekening = tabungan;

        } else if ("GIRO".equals(tipe)) {
            Giro giro = new Giro(nomor, saldo, nasabah);
            giro.setBiayaAdministrasi(rs.getBigDecimal("biaya_administrasi"));
            giro.setLimitTransaksi(rs.getBigDecimal("limit_transaksi"));
            giro.setSukuBunga(rs.getBigDecimal("suku_bunga"));
            rekening = giro;

        } else {
            BigDecimal pokok = rs.getBigDecimal("nominal_deposito");
            if (pokok == null) {
                pokok = saldo;
            }
            int tenor = rs.getInt("tenor");
            if (tenor <= 0) {
                tenor = 1;
            }

            Deposito deposito = new Deposito(nomor, pokok, nasabah, tenor);
            Date jatuhTempo = rs.getDate("tanggal_jatuh_tempo");
            deposito.setTanggalJatuhTempo(
                    jatuhTempo == null ? null : jatuhTempo.toLocalDate()
            );
            deposito.setSudahDicairkan(rs.getBoolean("sudah_dicairkan"));
            rekening = deposito;
        }

        rekening.setIdDatabase(rs.getLong("id"));
        rekening.setSaldo(saldo);
        rekening.setStatus(StatusRekening.valueOf(rs.getString("status")));

        Date tanggalBuka = rs.getDate("tanggal_pembukaan");
        if (tanggalBuka != null) {
            rekening.setTanggalPembukaan(tanggalBuka.toLocalDate());
        }

        return rekening;
    }

    @Override
    public long save(Connection conn, Rekening rekening) throws SQLException {

        String sql = "INSERT INTO rekening "
                + "(nomor_rekening, nasabah_id, tipe, saldo, status, "
                + "tanggal_pembukaan, saldo_minimum, suku_bunga, "
                + "biaya_administrasi, limit_transaksi, nominal_deposito, "
                + "tenor, tanggal_jatuh_tempo, sudah_dicairkan) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (PreparedStatement ps = conn.prepareStatement(
                sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, "TMP");
            ps.setString(2, rekening.getNasabah().getIdNasabah());
            ps.setString(3, tipe(rekening));
            setDecimal(ps, 4, rekening.getSaldo());
            ps.setString(5, rekening.getStatus().name());
            ps.setDate(6, Date.valueOf(rekening.getTanggalPembukaan()));

            if (rekening instanceof Tabungan) {
                Tabungan t = (Tabungan) rekening;
                setDecimal(ps, 7, t.getSaldoMinimum());
                setDecimal(ps, 8, t.getSukuBunga());
                setDecimal(ps, 9, t.getBiayaAdministrasi());
                ps.setNull(10, Types.DECIMAL);
                ps.setNull(11, Types.DECIMAL);
                ps.setNull(12, Types.INTEGER);
                ps.setNull(13, Types.DATE);
                ps.setBoolean(14, false);

            } else if (rekening instanceof Giro) {
                Giro g = (Giro) rekening;
                ps.setNull(7, Types.DECIMAL);
                setDecimal(ps, 8, g.getSukuBunga());
                setDecimal(ps, 9, g.getBiayaAdministrasi());
                setDecimal(ps, 10, g.getLimitTransaksi());
                ps.setNull(11, Types.DECIMAL);
                ps.setNull(12, Types.INTEGER);
                ps.setNull(13, Types.DATE);
                ps.setBoolean(14, false);

            } else {
                Deposito d = (Deposito) rekening;
                ps.setNull(7, Types.DECIMAL);
                setDecimal(ps, 8, d.getSukuBunga());
                ps.setNull(9, Types.DECIMAL);
                ps.setNull(10, Types.DECIMAL);
                setDecimal(ps, 11, d.getNominalDeposito());
                ps.setInt(12, d.getTenor());
                ps.setDate(13, Date.valueOf(d.getTanggalJatuhTempo()));
                ps.setBoolean(14, d.isSudahDicairkan());
            }

            ps.executeUpdate();

            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    return keys.getLong(1);
                }
            }
        }

        return 0;
    }

    private String tipe(Rekening rekening) {
        if (rekening instanceof Tabungan) {
            return "TABUNGAN";
        }
        if (rekening instanceof Giro) {
            return "GIRO";
        }
        return "DEPOSITO";
    }

    @Override
    public void updateNomor(Connection conn, long id, String nomor)
            throws SQLException {

        try (PreparedStatement ps = conn.prepareStatement(
                "UPDATE rekening SET nomor_rekening = ? WHERE id = ?")) {
            ps.setString(1, nomor);
            ps.setLong(2, id);
            ps.executeUpdate();
        }
    }

    @Override
    public void update(Connection conn, Rekening rekening) throws SQLException {

        String sql = "UPDATE rekening SET saldo = ?, status = ?, "
                + "saldo_minimum = ?, suku_bunga = ?, biaya_administrasi = ?, "
                + "limit_transaksi = ?, nominal_deposito = ?, tenor = ?, "
                + "tanggal_jatuh_tempo = ?, sudah_dicairkan = ?, "
                + "version = version + 1 WHERE id = ? AND version = ?";

        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            setDecimal(ps, 1, rekening.getSaldo());
            ps.setString(2, rekening.getStatus().name());

            if (rekening instanceof Tabungan) {
                Tabungan t = (Tabungan) rekening;
                setDecimal(ps, 3, t.getSaldoMinimum());
                setDecimal(ps, 4, t.getSukuBunga());
                setDecimal(ps, 5, t.getBiayaAdministrasi());
                ps.setNull(6, Types.DECIMAL);
                ps.setNull(7, Types.DECIMAL);
                ps.setNull(8, Types.INTEGER);
                ps.setNull(9, Types.DATE);
                ps.setBoolean(10, false);

            } else if (rekening instanceof Giro) {
                Giro g = (Giro) rekening;
                ps.setNull(3, Types.DECIMAL);
                setDecimal(ps, 4, g.getSukuBunga());
                setDecimal(ps, 5, g.getBiayaAdministrasi());
                setDecimal(ps, 6, g.getLimitTransaksi());
                ps.setNull(7, Types.DECIMAL);
                ps.setNull(8, Types.INTEGER);
                ps.setNull(9, Types.DATE);
                ps.setBoolean(10, false);

            } else {
                Deposito d = (Deposito) rekening;
                ps.setNull(3, Types.DECIMAL);
                setDecimal(ps, 4, d.getSukuBunga());
                ps.setNull(5, Types.DECIMAL);
                ps.setNull(6, Types.DECIMAL);
                setDecimal(ps, 7, d.getNominalDeposito());
                ps.setInt(8, d.getTenor());
                ps.setDate(9, Date.valueOf(d.getTanggalJatuhTempo()));
                ps.setBoolean(10, d.isSudahDicairkan());
            }

            ps.setLong(11, rekening.getIdDatabase());
            ps.setLong(12, ambilVersi(conn, rekening.getIdDatabase()));

            if (ps.executeUpdate() != 1) {
                throw new SQLException(
                        "Rekening " + rekening.getNomorRekening()
                                + " berubah di database. Silakan ulangi."
                );
            }
        }
    }

    @Override
    public void deleteByNasabah(Connection conn, String idNasabah)
            throws SQLException {

        try (PreparedStatement ps = conn.prepareStatement(
                "DELETE FROM rekening WHERE nasabah_id = ?")) {
            ps.setString(1, idNasabah);
            ps.executeUpdate();
        }
    }

    /** Versi saat ini dibaca dalam transaksi yang sama dengan update. */
    private long ambilVersi(Connection conn, long id) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement(
                "SELECT version FROM rekening WHERE id = ?")) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getLong(1);
                }
            }
        }
        return -1;
    }

    private void setDecimal(PreparedStatement ps, int index, BigDecimal nilai)
            throws SQLException {
        if (nilai == null) {
            ps.setNull(index, Types.DECIMAL);
        } else {
            ps.setBigDecimal(index, nilai);
        }
    }
}
