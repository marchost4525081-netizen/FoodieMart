package com.foodiemart.util;

import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.Locale;

public final class Rupiah {
    private Rupiah() {
    }

    public static String format(double nilai) {
        DecimalFormatSymbols simbol = new DecimalFormatSymbols(Locale.ROOT);
        simbol.setGroupingSeparator('.');
        return "Rp " + new DecimalFormat("#,##0", simbol).format(nilai);
    }
}
