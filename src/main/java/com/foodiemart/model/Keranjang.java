package com.foodiemart.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Keranjang disimpan di memori selama sesi login. */
public class Keranjang {

    /** Nested class: Item hanya dipakai di dalam konteks Keranjang. */
    public static class Item {
        private final Produk produk;
        private int jumlah;

        private Item(Produk produk, int jumlah) {
            this.produk = produk;
            this.jumlah = jumlah;
        }

        public Produk getProduk() {
            return produk;
        }

        public int getJumlah() {
            return jumlah;
        }

        public double getSubtotal() {
            return produk.getHarga() * jumlah;
        }
    }

    private final List<Item> daftar = new ArrayList<>();

    public void tambah(Produk produk) {
        Item item = cari(produk.getIdProduk());
        int jumlahBaru = item == null ? 1 : item.jumlah + 1;
        if (jumlahBaru > produk.getStok()) {
            throw new IllegalStateException("Stok " + produk.getNamaProduk() + " tidak cukup.");
        }
        if (item == null) {
            daftar.add(new Item(produk, 1));
        } else {
            item.jumlah = jumlahBaru;
        }
    }

    public void ubahJumlah(int idProduk, int jumlah) {
        Item item = cari(idProduk);
        if (item == null) {
            return;
        }
        if (jumlah <= 0) {
            hapus(idProduk);
        } else if (jumlah > item.produk.getStok()) {
            throw new IllegalStateException("Stok " + item.produk.getNamaProduk() + " tinggal "
                    + item.produk.getStok() + ".");
        } else {
            item.jumlah = jumlah;
        }
    }

    public void hapus(int idProduk) {
        daftar.removeIf(item -> item.produk.getIdProduk() == idProduk);
    }

    private Item cari(int idProduk) {
        for (Item item : daftar) {
            if (item.produk.getIdProduk() == idProduk) {
                return item;
            }
        }
        return null;
    }

    public List<Item> getDaftar() {
        return Collections.unmodifiableList(daftar);
    }

    public int getJumlahProduk() {
        return daftar.stream().mapToInt(Item::getJumlah).sum();
    }

    public double getTotal() {
        return daftar.stream().mapToDouble(Item::getSubtotal).sum();
    }

    public void kosongkan() {
        daftar.clear();
    }
}
