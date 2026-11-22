
package com.banksystem.model;

public class User {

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
        this.password = password;
        this.role = role;
        this.status = "AKTIF";
    }

    // Getter
    public String getIdUser() {
        return idUser;
    }

    public String getUsername() {
        return username;
    }

    public String getPassword() {
        return password;
    }

    public String getRole() {
        return role;
    }

    public String getStatus() {
        return status;
    }

    // Mengubah status user
    public void setStatus(String status) {
        this.status = status;
    }

    // Menampilkan data user
    public void tampilkanUser() {

        System.out.println("ID User  : " + idUser);
        System.out.println("Username : " + username);
        System.out.println("Role     : " + role);
        System.out.println("Status   : " + status);
    }
}
