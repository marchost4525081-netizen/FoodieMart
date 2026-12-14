package com.foodiemart.model;

public class Kategori {
    private final int idKategori;
    private String namaKategori;

    /** Constructor untuk data baru (belum punya id). */
    public Kategori(String namaKategori) {
        this(0, namaKategori);
    }

    public Kategori(int idKategori, String namaKategori) {
        this.idKategori = idKategori;
        this.namaKategori = namaKategori;
    }

    public int getIdKategori() {
        return idKategori;
    }

    public String getNamaKategori() {
        return namaKategori;
    }

    public void setNamaKategori(String namaKategori) {
        this.namaKategori = namaKategori;
    }

    @Override
    public String toString() {
        return namaKategori;
    }
}
