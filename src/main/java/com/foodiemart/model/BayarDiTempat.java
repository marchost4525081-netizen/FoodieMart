package com.foodiemart.model;

import com.foodiemart.util.Rupiah;

public class BayarDiTempat implements MetodePembayaran {
    @Override
    public String getNama() {
        return "Bayar di tempat (COD)";
    }

    @Override
    public String getTujuan() {
        return "Tunai ke pengantar saat pesanan sampai";
    }

    @Override
    public String getInstruksi(double total) {
        return "Siapkan uang " + Rupiah.format(total) + " saat pesanan sampai.";
    }

    @Override
    public boolean bayarSaatDiterima() {
        return true;
    }
}
