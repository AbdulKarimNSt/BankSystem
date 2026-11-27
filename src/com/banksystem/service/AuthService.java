package com.banksystem.service;

import com.banksystem.db.UnitOfWork;
import com.banksystem.model.User;
import com.banksystem.repository.UserRepository;
import com.banksystem.repository.jdbc.JdbcUserRepository;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class AuthService {

    private List<User> daftarUser;
    private UserRepository repo;

    public AuthService() {
        this(new JdbcUserRepository());
    }

    public AuthService(UserRepository repo) {
        this.repo = repo;
        this.daftarUser = new ArrayList<>();
        muatUlang();
    }

    /** Memuat pengguna dari database dan membuat akun default bila kosong. */
    public final void muatUlang() {

        try (UnitOfWork uow = UnitOfWork.mulai()) {
            List<User> hasil = repo.findAll(uow.getConnection());
            daftarUser = new ArrayList<>(hasil);
            uow.commit();

            if (daftarUser.isEmpty()) {
                buatAkunDefault();
            }

        } catch (SQLException e) {
            System.out.println(
                    "Peringatan: gagal memuat pengguna dari database: "
                            + e.getMessage()
            );
        }
    }

    private void buatAkunDefault() {

        try (UnitOfWork uow = UnitOfWork.mulai()) {
            Connection conn = uow.getConnection();

            User admin = new User("U001", "admin", "admin123", "ADMIN");
            User petugas = new User("U002", "petugas", "petugas123", "PETUGAS");

            repo.save(conn, admin);
            repo.save(conn, petugas);

            daftarUser.add(admin);
            daftarUser.add(petugas);

            uow.commit();
            System.out.println("Akun default (admin/petugas) dibuat di database.");

        } catch (SQLException e) {
            System.out.println("Gagal membuat akun default: " + e.getMessage());
        }
    }

    // Mengecek apakah pengguna merupakan Admin utama
    private boolean isAdminUtama(User user) {
        return user != null && "U001".equals(user.getIdUser());
    }

    // LOGIN
    public User login(String username, String password) {

        if (username == null || password == null) {
            System.out.println("Username atau password salah!");
            return null;
        }

        for (User user : daftarUser) {
            if (user.getUsername().equalsIgnoreCase(username)
                    && PasswordUtil.cocok(password, user.getPassword())
                    && "AKTIF".equals(user.getStatus())) {

                System.out.println("Login berhasil!");
                System.out.println("Selamat datang, " + user.getUsername());
                System.out.println("Hak akses: " + user.getRole());
                return user;
            }
        }

        System.out.println("Username atau password salah!");
        return null;
    }

    // TAMBAH PENGGUNA
    public boolean tambahUser(
            String username, String password, String role) {

        if (username == null || username.trim().isEmpty()
                || password == null || password.trim().isEmpty()) {
            System.out.println("Username dan password wajib diisi!");
            return false;
        }

        if (role == null
                || (!role.equals("ADMIN") && !role.equals("PETUGAS"))) {
            System.out.println("Role tidak valid!");
            return false;
        }

        if (cariUser(username) != null) {
            System.out.println("Username sudah digunakan!");
            return false;
        }

        String id = idUserBaru();
        User userBaru = new User(id, username.trim(), password, role);

        try (UnitOfWork uow = UnitOfWork.mulai()) {
            repo.save(uow.getConnection(), userBaru);
            daftarUser.add(userBaru);
            uow.commit();

            System.out.println("Pengguna berhasil ditambahkan!");
            System.out.println("ID User: " + id);
            return true;

        } catch (SQLException e) {
            System.out.println("Gagal menambah pengguna: " + e.getMessage());
            return false;
        }
    }

    private String idUserBaru() {

        int terbesar = 0;

        for (User user : daftarUser) {
            String id = user.getIdUser();
            if (id != null && id.matches("U\\d+")) {
                int nomor = Integer.parseInt(id.substring(1));
                if (nomor > terbesar) {
                    terbesar = nomor;
                }
            }
        }

        return String.format("U%03d", terbesar + 1);
    }

    // TAMPILKAN SEMUA PENGGUNA
    public void tampilkanSemuaUser() {

        System.out.println("\n================================");
        System.out.println("        DAFTAR PENGGUNA");
        System.out.println("================================");

        if (daftarUser.isEmpty()) {
            System.out.println("Belum ada pengguna.");
            return;
        }

        for (User user : daftarUser) {
            user.tampilkanUser();
        }

        System.out.println("Jumlah Pengguna: " + daftarUser.size());
    }

    // CARI PENGGUNA
    public User cariUser(String username) {

        if (username == null || username.trim().isEmpty()) {
            return null;
        }

        for (User user : daftarUser) {
            if (user.getUsername().equalsIgnoreCase(username.trim())) {
                return user;
            }
        }

        return null;
    }

    // UBAH DATA PENGGUNA
    public boolean ubahUser(
            String usernameLama, String usernameBaru,
            String passwordBaru, String roleBaru) {

        User user = cariUser(usernameLama);

        if (user == null) {
            System.out.println("Pengguna tidak ditemukan!");
            return false;
        }

        if (isAdminUtama(user)) {
            System.out.println("Data Admin utama tidak boleh diubah!");
            return false;
        }

        if (usernameBaru == null || usernameBaru.trim().isEmpty()
                || passwordBaru == null || passwordBaru.trim().isEmpty()) {
            System.out.println("Username dan password tidak boleh kosong!");
            return false;
        }

        if (roleBaru == null
                || (!roleBaru.equals("ADMIN") && !roleBaru.equals("PETUGAS"))) {
            System.out.println("Role tidak valid!");
            return false;
        }

        User userLain = cariUser(usernameBaru);
        if (userLain != null && userLain != user) {
            System.out.println("Username baru sudah digunakan!");
            return false;
        }

        user.setUsername(usernameBaru.trim());
        user.setPassword(passwordBaru);
        user.setRole(roleBaru);

        try (UnitOfWork uow = UnitOfWork.mulai()) {
            repo.update(uow.getConnection(), user);
            uow.commit();
            System.out.println("Data pengguna berhasil diubah!");
            return true;

        } catch (SQLException e) {
            System.out.println("Gagal mengubah pengguna: " + e.getMessage());
            return false;
        }
    }

    // UBAH STATUS PENGGUNA
    public boolean ubahStatusUser(String username, String statusBaru) {

        User user = cariUser(username);

        if (user == null) {
            System.out.println("Pengguna tidak ditemukan!");
            return false;
        }

        if (statusBaru == null
                || (!statusBaru.equals("AKTIF")
                && !statusBaru.equals("NONAKTIF"))) {
            System.out.println("Status tidak valid!");
            return false;
        }

        if (isAdminUtama(user) && statusBaru.equals("NONAKTIF")) {
            System.out.println("Admin utama tidak boleh dinonaktifkan!");
            return false;
        }

        user.setStatus(statusBaru);

        try (UnitOfWork uow = UnitOfWork.mulai()) {
            repo.update(uow.getConnection(), user);
            uow.commit();
            System.out.println("Status pengguna berhasil diubah!");
            return true;

        } catch (SQLException e) {
            System.out.println("Gagal mengubah status: " + e.getMessage());
            return false;
        }
    }

    // HAPUS PENGGUNA
    public boolean hapusUser(String username) {

        User user = cariUser(username);

        if (user == null) {
            System.out.println("Pengguna tidak ditemukan!");
            return false;
        }

        if (isAdminUtama(user)) {
            System.out.println("Akun Admin utama tidak boleh dihapus!");
            return false;
        }

        try (UnitOfWork uow = UnitOfWork.mulai()) {
            repo.delete(uow.getConnection(), user.getIdUser());
            daftarUser.remove(user);
            uow.commit();
            System.out.println("Pengguna berhasil dihapus!");
            return true;

        } catch (SQLException e) {
            System.out.println("Gagal menghapus pengguna: " + e.getMessage());
            return false;
        }
    }

    /** Daftar pengguna untuk ditampilkan lapisan web (read-only). */
    public List<User> getDaftarUser() {
        return java.util.Collections.unmodifiableList(daftarUser);
    }

    // JUMLAH PENGGUNA
    public int getJumlahUser() {
        return daftarUser.size();
    }

    // LOGOUT
    public void logout() {
        System.out.println("Anda berhasil logout!");
    }
}
