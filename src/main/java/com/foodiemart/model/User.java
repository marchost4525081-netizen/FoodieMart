package com.foodiemart.model;

/** Induk semua akun (abstract class). Admin dan Pelanggan mewarisi kelas ini. */
public abstract class User {
    private final int idUser;
    private final String username;

    protected User(int idUser, String username) {
        this.idUser = idUser;
        this.username = username;
    }

    public int getIdUser() {
        return idUser;
    }

    public String getUsername() {
        return username;
    }

    /** Polimorfisme: tiap role mengisi sendiri. */
    public abstract String getRole();

    public abstract String getNama();

    public abstract String getHalamanUtama();
}
