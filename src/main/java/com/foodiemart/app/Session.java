package com.foodiemart.app;

import com.foodiemart.model.Keranjang;
import com.foodiemart.model.User;

/** Menyimpan siapa yang sedang login beserta keranjangnya. */
public final class Session {
    private static User user;
    private static final Keranjang KERANJANG = new Keranjang();

    public static User getUser() {
        return user;
    }

    public static Keranjang getKeranjang() {
        return KERANJANG;
    }

    public static void login(User u) {
        user = u;
        KERANJANG.kosongkan();
    }

    public static void logout() {
        user = null;
        KERANJANG.kosongkan();
    }
}
