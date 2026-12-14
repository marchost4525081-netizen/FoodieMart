package com.foodiemart.model;

import com.foodiemart.util.Rupiah;

public class EWallet implements MetodePembayaran {
    @Override
    public String getNama() {
        return "E-wallet";
    }

    @Override
    public String getTujuan() {
        return "E-wallet FoodieMart 0812-0000-0000";
    }

    @Override
    public String getInstruksi(double total) {
        return "Kirim " + Rupiah.format(total) + " ke e-wallet FoodieMart 0812-0000-0000.";
    }
}
