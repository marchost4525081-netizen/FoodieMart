package com.foodiemart.model;

public class Pelanggan extends User {
    private final int idPelanggan;
    private String nama;
    private String email;
    private String telepon;
    private String alamat;

    public Pelanggan(int idUser, String username, int idPelanggan, String nama,
                     String email, String telepon, String alamat) {
        super(idUser, username);
        this.idPelanggan = idPelanggan;
        this.nama = nama;
        this.email = email;
        this.telepon = telepon;
        this.alamat = alamat;
    }

    public int getIdPelanggan() {
        return idPelanggan;
    }

    @Override
    public String getNama() {
        return nama;
    }

    public void setNama(String nama) {
        this.nama = nama;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getTelepon() {
        return telepon;
    }

    public void setTelepon(String telepon) {
        this.telepon = telepon;
    }

    public String getAlamat() {
        return alamat;
    }

    public void setAlamat(String alamat) {
        this.alamat = alamat;
    }

    @Override
    public String getRole() {
        return "Pelanggan";
    }

    @Override
    public String getHalamanUtama() {
        return "pelanggan";
    }
}
