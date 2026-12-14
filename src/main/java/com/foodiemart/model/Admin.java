package com.foodiemart.model;

public class Admin extends User {
    private final int idAdmin;
    private final String nama;
    private final String email;

    public Admin(int idUser, String username, int idAdmin, String nama, String email) {
        super(idUser, username);
        this.idAdmin = idAdmin;
        this.nama = nama;
        this.email = email;
    }

    public int getIdAdmin() {
        return idAdmin;
    }

    public String getEmail() {
        return email;
    }

    @Override
    public String getNama() {
        return nama;
    }

    @Override
    public String getRole() {
        return "Admin";
    }

    @Override
    public String getHalamanUtama() {
        return "admin";
    }
}
