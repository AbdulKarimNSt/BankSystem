package com.banksystem.model;

import com.banksystem.service.PasswordUtil;

public class User {

    // [OOP - Encapsulation] Data akun dan hash password dibuat private.
    private String idUser;
    private String username;
    private String password;
    private String role;
    private String status;

    // Constructor
    public User(String idUser, String username,
                String password, String role) {

        this.idUser = idUser;
        this.username = username;
        this.password = PasswordUtil.hash(password);
        this.role = role;
        this.status = "AKTIF";
    }

    /** Membuat objek dari baris database. Password sudah berupa hash BCrypt. */
    public static User dariDatabase(
            String idUser, String username, String passwordHash,
            String role, String status) {

        User user = new User(idUser, username, "dummy", role);
        user.password = passwordHash;
        user.status = status;
        return user;
    }

    // Getter
    public String getIdUser() {
        return idUser;
    }

    public String getUsername() {
        return username;
    }

    /**
     * Mengembalikan hash password, bukan password plaintext.
     * Gunakan PasswordUtil.cocok(password, hash) untuk verifikasi.
     */
    public String getPassword() {
        return password;
    }

    public String getRole() {
        return role;
    }

    public String getStatus() {
        return status;
    }

    // [OOP - Encapsulation] Perubahan password melalui constructor/setter otomatis di-hash di dalam class.
    // Setter
    public void setUsername(String username) {
        this.username = username;
    }

    public void setPassword(String password) {
        this.password = PasswordUtil.hash(password);
    }

    public void setRole(String role) {
        this.role = role;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    // Menampilkan data user (password tidak pernah ditampilkan)
    public void tampilkanUser() {

        System.out.println("--------------------------------");
        System.out.println("ID User  : " + idUser);
        System.out.println("Username : " + username);
        System.out.println("Role     : " + role);
        System.out.println("Status   : " + status);
        System.out.println("--------------------------------");
    }
}
