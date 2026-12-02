package com.banksystem.repository;

import com.banksystem.model.User;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

// [OOP - Abstraction] Interface repository sebagai kontrak akses data User tanpa detail SQL/JDBC.
public interface UserRepository {

    List<User> findAll(Connection conn) throws SQLException;

    long save(Connection conn, User user) throws SQLException;

    void update(Connection conn, User user) throws SQLException;

    void delete(Connection conn, String idUser) throws SQLException;
}
