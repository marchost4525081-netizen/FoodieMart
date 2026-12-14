package com.foodiemart.controller;

import com.foodiemart.app.Navigator;
import com.foodiemart.app.Session;
import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;

import java.io.File;
import java.sql.SQLException;

/** Induk semua controller: dialog, penanganan error, dan komponen kecil yang dipakai berulang. */
public abstract class BaseController {

    /** Aksi yang boleh melempar SQLException. */
    protected interface Aksi {
        void jalankan() throws SQLException;
    }

    /** Jalankan aksi database; kalau gagal, tampilkan pesan, aplikasi tidak crash. */
    protected boolean coba(Aksi aksi) {
        try {
            aksi.jalankan();
            return true;
        } catch (SQLException e) {
            e.printStackTrace();
            Popup.galat("Database lagi ngambek", "" + e.getMessage()
                    + "\n\nCek apakah MySQL sudah jalan dan db.properties sudah benar.");
        } catch (IllegalStateException | IllegalArgumentException e) {
            Popup.peringatan(e.getMessage());
        }
        return false;
    }

    protected void info(String isi) {
        Popup.sukses("Yeay, berhasil!", isi);
    }

    protected boolean yakin(String isi) {
        return Popup.tanya("Yakin nih?", isi);
    }

    public void logout() {
        Session.logout();
        Navigator.buka("login");
    }

    protected Label label(String teks, String... kelas) {
        Label l = new Label(teks);
        l.getStyleClass().addAll(kelas);
        l.setWrapText(true);
        return l;
    }

    protected Button tombol(String teks, String kelas, Runnable aksi) {
        Button b = new Button(teks);
        b.getStyleClass().add(kelas);
        b.setMinWidth(Region.USE_PREF_SIZE);
        b.setOnAction(e -> aksi.run());
        return b;
    }

    protected VBox kartu(Node... isi) {
        VBox box = new VBox(8, isi);
        box.getStyleClass().add("kartu");
        box.setPadding(new Insets(16));
        return box;
    }

    /** Foto produk, atau ilustrasi sesuai kategori kalau belum ada foto. */
    protected Node foto(String path, String kategori, double lebar, double tinggi) {
        StackPane kotak = new StackPane();
        kotak.setMinSize(lebar, tinggi);
        kotak.setPrefSize(lebar, tinggi);
        kotak.setMaxSize(lebar, tinggi);
        if (path != null && !path.isBlank() && new File(path).isFile()) {
            kotak.getChildren().add(new ImageView(new Image(new File(path).toURI().toString(), lebar, tinggi, true, true)));
        } else {
            kotak.getStyleClass().addAll("foto", "foto-" + Ilustrasi.jenis(kategori));
            kotak.getChildren().add(Ilustrasi.ikon(kategori, tinggi * 0.55));
        }
        return kotak;
    }
}
