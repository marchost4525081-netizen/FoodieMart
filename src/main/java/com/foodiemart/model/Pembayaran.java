package com.foodiemart.model;

public class Pembayaran {
    public static final String BELUM = "Belum dikonfirmasi";
    public static final String TERKONFIRMASI = "Terkonfirmasi";
    public static final String DITOLAK = "Ditolak";

    private final int idPembayaran;
    private final String metode;
    private final String status;

    public Pembayaran(int idPembayaran, String metode, String status) {
        this.idPembayaran = idPembayaran;
        this.metode = metode;
        this.status = status;
    }

    public int getIdPembayaran() { return idPembayaran; }
    public String getMetode() { return metode; }
    public String getStatus() { return status; }
}
