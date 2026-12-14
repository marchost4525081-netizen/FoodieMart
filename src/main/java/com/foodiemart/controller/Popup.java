package com.foodiemart.controller;

import com.foodiemart.app.Navigator;
import javafx.animation.*;
import javafx.application.Platform;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.util.Duration;

/** Pop-up buatan sendiri yang muncul di dalam jendela aplikasi (bukan dialog bawaan sistem). */
public final class Popup {

    private Popup() {
    }

    public static void sukses(String judul, String isi) {
        tampil(Ilustrasi.maskot(Ilustrasi.Ekspresi.SENANG, 96), judul, isi, "Sip!", null);
    }

    public static void peringatan(String isi) {
        tampil(Ilustrasi.maskot(Ilustrasi.Ekspresi.KAGET, 96), "Eits, tunggu dulu", isi, "Oke", null);
    }

    public static void galat(String judul, String isi) {
        tampil(Ilustrasi.maskot(Ilustrasi.Ekspresi.SEDIH, 96), judul, isi, "Tutup", null);
    }

    public static boolean tanya(String judul, String isi) {
        return tampil(Ilustrasi.maskot(Ilustrasi.Ekspresi.BINGUNG, 96), judul, isi, "Ya, lanjut", "Nanti dulu");
    }

    public static void rincian(String judul, String isi) {
        tampil(Ilustrasi.maskot(Ilustrasi.Ekspresi.SENANG, 64), judul, isi, "Tutup", null);
    }

    /** Detail produk. Mengembalikan true kalau pengguna memilih menambah ke keranjang. */
    public static boolean detail(String nama, String isi, String kategori, boolean tersedia) {
        Node ikon = Ilustrasi.ikon(kategori, 90);
        if (!tersedia) {
            tampil(ikon, nama, isi, "Tutup", null);
            return false;
        }
        return tampil(ikon, nama, isi, "Tambah ke keranjang", "Tutup");
    }

    private static boolean tampil(Node gambar, String judul, String isi, String teksYa, String teksBatal) {
        StackPane lapisan = Navigator.lapisan();
        Node halaman = lapisan.getChildren().get(0);
        Object kunci = new Object();

        Label j = new Label(judul);
        j.getStyleClass().add("popup-judul");
        Label i = new Label(isi);
        i.getStyleClass().add("popup-isi");
        j.setWrapText(true);
        i.setWrapText(true);

        Button ya = new Button(teksYa);
        ya.getStyleClass().add("utama");
        HBox tombol = new HBox(10);
        tombol.setAlignment(Pos.CENTER);

        VBox kartu = new VBox(14, gambar, j, i, tombol);
        kartu.getStyleClass().add("popup");
        kartu.setAlignment(Pos.CENTER);
        kartu.setMaxSize(400, Region.USE_PREF_SIZE);
        StackPane tirai = new StackPane(kartu);
        tirai.getStyleClass().add("tirai");

        boolean sebelumnyaMati = halaman.isDisable();
        Runnable[] tutupYa = new Runnable[2];
        for (int n = 0; n < 2; n++) {
            boolean hasil = n == 0;
            tutupYa[n] = () -> {
                if (lapisan.getChildren().remove(tirai)) {
                    halaman.setDisable(sebelumnyaMati);
                    Platform.exitNestedEventLoop(kunci, hasil);
                }
            };
        }
        ya.setOnAction(e -> tutupYa[0].run());
        if (teksBatal != null) {
            Button batal = new Button(teksBatal);
            batal.getStyleClass().add("sekunder");
            batal.setOnAction(e -> tutupYa[1].run());
            tombol.getChildren().add(batal);
        }
        tombol.getChildren().add(ya);
        tirai.addEventFilter(KeyEvent.KEY_PRESSED, e -> {
            if (e.getCode() == KeyCode.ESCAPE) {
                tutupYa[teksBatal == null ? 0 : 1].run();
                e.consume();
            }
        });

        halaman.setDisable(true);
        lapisan.getChildren().add(tirai);
        ya.requestFocus();

        ScaleTransition muncul = new ScaleTransition(Duration.millis(220), kartu);
        muncul.setFromX(0.7);
        muncul.setFromY(0.7);
        muncul.setToX(1);
        muncul.setToY(1);
        muncul.setInterpolator(Interpolator.SPLINE(0.2, 0.9, 0.3, 1));
        muncul.play();

        return (Boolean) Platform.enterNestedEventLoop(kunci); // menunggu tombol ditekan
    }

    /** Notifikasi kecil yang hilang sendiri. */
    public static void toast(String isi) {
        StackPane lapisan = Navigator.lapisan();
        lapisan.getChildren().removeIf(n -> n.getStyleClass().contains("toast"));
        Label t = new Label(isi, Ilustrasi.maskot(Ilustrasi.Ekspresi.SENANG, 30));
        t.getStyleClass().add("toast");
        t.setGraphicTextGap(10);
        t.setMouseTransparent(true);
        StackPane.setAlignment(t, Pos.BOTTOM_CENTER);
        t.setTranslateY(-30);
        lapisan.getChildren().add(t);
        FadeTransition pudar = new FadeTransition(Duration.millis(400), t);
        pudar.setToValue(0);
        pudar.setDelay(Duration.seconds(1.8));
        pudar.setOnFinished(e -> lapisan.getChildren().remove(t));
        pudar.play();
    }
}
