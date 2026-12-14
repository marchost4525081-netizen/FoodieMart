package com.foodiemart.model;

/** Asosiasi: setiap Produk punya satu Kategori. */
public class Produk {
    public static final int BATAS_MENIPIS = 5;

    private int idProduk;
    private Kategori kategori;
    private String namaProduk;
    private String deskripsi;
    private double harga;
    private String foto;
    private int stok;
    private int terjual;

    public Produk() {
    }

    public Produk(int idProduk, Kategori kategori, String namaProduk, String deskripsi,
                  double harga, String foto, int stok) {
        this.idProduk = idProduk;
        this.kategori = kategori;
        this.namaProduk = namaProduk;
        this.deskripsi = deskripsi;
        this.harga = harga;
        this.foto = foto;
        this.stok = stok;
    }

    public int getIdProduk() { return idProduk; }
    public void setIdProduk(int idProduk) { this.idProduk = idProduk; }
    public Kategori getKategori() { return kategori; }
    public void setKategori(Kategori kategori) { this.kategori = kategori; }
    public String getNamaProduk() { return namaProduk; }
    public void setNamaProduk(String namaProduk) { this.namaProduk = namaProduk; }
    public String getDeskripsi() { return deskripsi; }
    public void setDeskripsi(String deskripsi) { this.deskripsi = deskripsi; }
    public double getHarga() { return harga; }
    public void setHarga(double harga) { this.harga = harga; }
    public String getFoto() { return foto; }
    public void setFoto(String foto) { this.foto = foto; }
    public int getStok() { return stok; }
    public void setStok(int stok) { this.stok = stok; }
    public int getTerjual() { return terjual; }
    public void setTerjual(int terjual) { this.terjual = terjual; }

    public boolean isHabis() {
        return stok <= 0;
    }

    public boolean isMenipis() {
        return stok > 0 && stok <= BATAS_MENIPIS;
    }
}
