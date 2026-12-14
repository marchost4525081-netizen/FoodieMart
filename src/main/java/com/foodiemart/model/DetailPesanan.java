package com.foodiemart.model;

public class DetailPesanan {
    private final int idProduk;
    private final String namaProduk;
    private final int jumlahBeli;
    private final double subtotalHarga;

    public DetailPesanan(int idProduk, String namaProduk, int jumlahBeli, double subtotalHarga) {
        this.idProduk = idProduk;
        this.namaProduk = namaProduk;
        this.jumlahBeli = jumlahBeli;
        this.subtotalHarga = subtotalHarga;
    }

    public int getIdProduk() { return idProduk; }
    public String getNamaProduk() { return namaProduk; }
    public int getJumlahBeli() { return jumlahBeli; }
    public double getSubtotalHarga() { return subtotalHarga; }
}
