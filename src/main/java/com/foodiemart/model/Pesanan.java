package com.foodiemart.model;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/** Komposisi: satu Pesanan berisi banyak DetailPesanan dan satu Pembayaran. */
public class Pesanan {

    /** Nested enum untuk status pesanan. */
    public enum Status {
        MENUNGGU("Menunggu pembayaran"),
        DISIAPKAN("Disiapkan"),
        DIKIRIM("Sedang dikirim"),
        SELESAI("Selesai");

        private final String label;

        Status(String label) {
            this.label = label;
        }

        public String getLabel() {
            return label;
        }

        public static Status dariLabel(String label) {
            for (Status s : values()) {
                if (s.label.equals(label)) {
                    return s;
                }
            }
            throw new IllegalArgumentException("Status tidak dikenal: " + label);
        }
    }

    private final int idPesanan;
    private final int idPelanggan;
    private final String namaPelanggan;
    private final LocalDateTime tanggal;
    private final double totalHarga;
    private final Status status;
    private final Pembayaran pembayaran;
    private final List<DetailPesanan> detail = new ArrayList<>();

    public Pesanan(int idPesanan, int idPelanggan, String namaPelanggan, LocalDateTime tanggal,
                   double totalHarga, Status status, Pembayaran pembayaran) {
        this.idPesanan = idPesanan;
        this.idPelanggan = idPelanggan;
        this.namaPelanggan = namaPelanggan;
        this.tanggal = tanggal;
        this.totalHarga = totalHarga;
        this.status = status;
        this.pembayaran = pembayaran;
    }

    public int getIdPesanan() { return idPesanan; }
    public int getIdPelanggan() { return idPelanggan; }
    public String getNamaPelanggan() { return namaPelanggan; }
    public LocalDateTime getTanggal() { return tanggal; }
    public double getTotalHarga() { return totalHarga; }
    public Status getStatus() { return status; }
    public Pembayaran getPembayaran() { return pembayaran; }
    public List<DetailPesanan> getDetail() { return detail; }

    public boolean isCod() {
        return MetodePembayaran.dariNama(pembayaran.getMetode()).bayarSaatDiterima();
    }

    public boolean isLunas() {
        return pembayaran.getStatus().equals(Pembayaran.TERKONFIRMASI);
    }

    /** COD dikonfirmasi saat sedang diantar; metode lain dikonfirmasi sebelum disiapkan. */
    public boolean bisaDikonfirmasi() {
        return pembayaran.getStatus().equals(Pembayaran.BELUM)
                && status == (isCod() ? Status.DIKIRIM : Status.MENUNGGU);
    }

    public String getLabelStatus() {
        return isCod() && status == Status.MENUNGGU ? "Menunggu diproses" : status.getLabel();
    }

    public String getNomor() {
        return String.format("#FM-%04d", idPesanan);
    }

    public String getRingkasanProduk() {
        return detail.stream()
                .map(d -> d.getNamaProduk() + " x" + d.getJumlahBeli())
                .collect(Collectors.joining(", "));
    }
}
