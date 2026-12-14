package com.foodiemart.controller;

import com.foodiemart.app.Navigator;
import com.foodiemart.app.Session;
import com.foodiemart.dao.UserDao;
import com.foodiemart.model.User;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

public class LoginController extends BaseController {
    @FXML private VBox formMasuk;
    @FXML private VBox formDaftar;
    @FXML private Button btnMasuk;
    @FXML private Button btnDaftar;
    @FXML private StackPane gambar;
    @FXML private TextField username;
    @FXML private PasswordField password;
    @FXML private TextField regUsername;
    @FXML private PasswordField regPassword;
    @FXML private TextField regNama;
    @FXML private TextField regEmail;
    @FXML private TextField regTelepon;
    @FXML private TextArea regAlamat;

    private final UserDao userDao = new UserDao();

    @FXML
    private void initialize() {
        gambar.getChildren().setAll(Ilustrasi.maskot(Ilustrasi.Ekspresi.SENANG, 100));
        keMasuk();
    }

    private void tampilkan(Node n, boolean ya) {
        n.setVisible(ya);
        n.setManaged(ya);
    }

    private void aktifkan(Node form, Button tombolAktif) {
        tampilkan(formMasuk, form == formMasuk);
        tampilkan(formDaftar, form == formDaftar);
        btnMasuk.getStyleClass().remove("segmen-aktif");
        btnDaftar.getStyleClass().remove("segmen-aktif");
        tombolAktif.getStyleClass().add("segmen-aktif");
    }

    @FXML
    private void keMasuk() {
        aktifkan(formMasuk, btnMasuk);
    }

    @FXML
    private void masuk() {
        coba(() -> {
            if (username.getText().isBlank() || password.getText().isEmpty()) {
                throw new IllegalArgumentException("Username dan password wajib diisi.");
            }
            User user = userDao.login(username.getText().trim(), password.getText());
            if (user == null) {
                throw new IllegalArgumentException("Username atau password salah.");
            }
            Session.login(user);
            Navigator.buka(user.getHalamanUtama()); // polimorfisme: Admin / Pelanggan
        });
    }

    @FXML
    private void daftar() {
        coba(() -> {
            String u = regUsername.getText().trim();
            for (String isi : new String[]{u, regNama.getText(), regEmail.getText(),
                    regTelepon.getText(), regAlamat.getText()}) {
                if (isi.isBlank()) {
                    throw new IllegalArgumentException("Semua kolom wajib diisi.");
                }
            }
            if (regPassword.getText().length() < 6) {
                throw new IllegalArgumentException("Password minimal 6 karakter.");
            }
            if (!regEmail.getText().trim().matches("[^@\\s]+@[^@\\s]+\\.[^@\\s]+")) {
                throw new IllegalArgumentException("Format email belum benar.");
            }
            if (!regTelepon.getText().trim().matches("\\+?\\d{8,15}")) {
                throw new IllegalArgumentException("Nomor telepon harus 8-15 digit angka.");
            }
            if (userDao.usernameTerpakai(u)) {
                throw new IllegalArgumentException("Username sudah dipakai.");
            }
            userDao.registrasi(u, regPassword.getText(), regNama.getText().trim(), regEmail.getText().trim(),
                    regTelepon.getText().trim(), regAlamat.getText().trim());
            info("Pendaftaran berhasil. Silakan masuk.");
            username.setText(u);
            keMasuk();
        });
    }

    @FXML
    private void keDaftar() {
        aktifkan(formDaftar, btnDaftar);
    }
}
