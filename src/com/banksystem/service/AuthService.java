
package com.banksystem.service;

import com.banksystem.model.User;
import java.util.ArrayList;
import java.util.List;

public class AuthService {

    private List<User> daftarUser;

    // Constructor
    public AuthService() {

        daftarUser = new ArrayList<>();

        // Membuat akun Admin
        daftarUser.add(new User(
            "U001",
            "admin",
            "admin123",
            "ADMIN"
        ));

        // Membuat akun Petugas
        daftarUser.add(new User(
            "U002",
            "petugas",
            "petugas123",
            "PETUGAS"
        ));
    }

    // Method login
    public User login(String username, String password) {

        for (User user : daftarUser) {

            if (user.getUsername().equals(username)
                && user.getPassword().equals(password)
                && user.getStatus().equals("AKTIF")) {

                System.out.println("Login berhasil!");
                System.out.println("Selamat datang, " + user.getUsername());
                System.out.println("Hak akses: " + user.getRole());

                return user;
            }
        }

        System.out.println("Username atau password salah!");

        return null;
    }

    // Method logout
    public void logout() {
        System.out.println("Anda berhasil logout!");
    }
}
