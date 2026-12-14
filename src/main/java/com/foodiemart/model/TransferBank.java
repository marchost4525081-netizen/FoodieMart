package com.foodiemart.model;

import com.foodiemart.util.Rupiah;

public class TransferBank implements MetodePembayaran {
    @Override
    public String getNama() {
        return "Transfer bank";
    }

    @Override
    public String getTujuan() {
        return "Rekening FoodieMart 123-456-7890";
    }

    @Override
    public String getInstruksi(double total) {
        return "Transfer " + Rupiah.format(total) + " ke rekening FoodieMart 123-456-7890.";
    }
}
