package com.banksystem.web;

import com.banksystem.model.User;

import java.io.Serializable;

/** Data user yang disimpan di session. Tidak menyimpan hash password. */
public class SesiUser implements Serializable {

    private final String idUser;
    private final String username;
    private final String role;

    public SesiUser(String idUser, String username, String role) {
        this.idUser = idUser;
        this.username = username;
        this.role = role;
    }

    public static SesiUser dari(User user) {
        return new SesiUser(
                user.getIdUser(), user.getUsername(), user.getRole()
        );
    }

    public String getIdUser() {
        return idUser;
    }

    public String getUsername() {
        return username;
    }

    public String getRole() {
        return role;
    }

    public boolean isAdmin() {
        return "ADMIN".equals(role);
    }

    public boolean isPetugas() {
        return "PETUGAS".equals(role);
    }
}
