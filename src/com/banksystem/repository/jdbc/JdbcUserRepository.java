package com.banksystem.repository.jdbc;

import com.banksystem.model.User;
import com.banksystem.repository.UserRepository;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class JdbcUserRepository implements UserRepository {

    @Override
    public List<User> findAll(Connection conn) throws SQLException {

        String sql = "SELECT id_user, username, password_hash, role, status "
                + "FROM users ORDER BY id";
        List<User> hasil = new ArrayList<>();

        try (Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            while (rs.next()) {
                hasil.add(User.dariDatabase(
                        rs.getString("id_user"),
                        rs.getString("username"),
                        rs.getString("password_hash"),
                        rs.getString("role"),
                        rs.getString("status")
                ));
            }
        }

        return hasil;
    }

    @Override
    public long save(Connection conn, User user) throws SQLException {

        String sql = "INSERT INTO users "
                + "(id_user, username, password_hash, role, status) "
                + "VALUES (?, ?, ?, ?, ?)";

        try (PreparedStatement ps = conn.prepareStatement(
                sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, user.getIdUser());
            ps.setString(2, user.getUsername());
            ps.setString(3, user.getPassword());
            ps.setString(4, user.getRole());
            ps.setString(5, user.getStatus());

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
    public void update(Connection conn, User user) throws SQLException {

        try (PreparedStatement ps = conn.prepareStatement(
                "UPDATE users SET username = ?, password_hash = ?, role = ?, "
                        + "status = ? WHERE id_user = ?")) {
            ps.setString(1, user.getUsername());
            ps.setString(2, user.getPassword());
            ps.setString(3, user.getRole());
            ps.setString(4, user.getStatus());
            ps.setString(5, user.getIdUser());
            ps.executeUpdate();
        }
    }

    @Override
    public void delete(Connection conn, String idUser) throws SQLException {

        try (PreparedStatement ps = conn.prepareStatement(
                "DELETE FROM users WHERE id_user = ?")) {
            ps.setString(1, idUser);
            ps.executeUpdate();
        }
    }
}
