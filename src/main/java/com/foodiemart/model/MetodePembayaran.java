package com.foodiemart.model;

import java.util.List;

/** Interface + polimorfisme: tiap metode punya nama dan instruksi sendiri. */
public interface MetodePembayaran {
    String getNama();

    String getInstruksi(double total);

    /** Ke mana uangnya dibayarkan (data contoh). */
    String getTujuan();

    /** true = uang baru dibayar saat pesanan sampai (alurnya beda). */
    default boolean bayarSaatDiterima() {
        return false;
    }

    static List<MetodePembayaran> semua() {
        return List.of(new TransferBank(), new EWallet(), new BayarDiTempat());
    }

    static MetodePembayaran dariNama(String nama) {
        return semua().stream()
                .filter(m -> m.getNama().equals(nama))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Metode tidak dikenal: " + nama));
    }
}
