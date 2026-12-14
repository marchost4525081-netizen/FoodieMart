package com.foodiemart.controller;

import com.foodiemart.app.Navigator;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

/** Rangka panel Admin: menu samping + area isi. */
public class AdminController extends BaseController {
    @FXML private VBox menu;
    @FXML private StackPane konten;

    @FXML
    private void initialize() {
        buka("dashboard");
    }

    @FXML
    private void pilih(javafx.event.ActionEvent e) {
        buka((String) ((Button) e.getSource()).getUserData());
    }

    public void buka(String halaman) {
        for (Node n : menu.getChildren()) {
            n.getStyleClass().remove("menu-aktif");
            if (halaman.equals(n.getUserData())) {
                n.getStyleClass().add("menu-aktif");
            }
        }
        coba(() -> {
            if (halaman.equals("produk")) {
                konten.getChildren().setAll((Node) Navigator.muat("produk").getRoot());
            } else {
                konten.getChildren().setAll(new HalamanAdmin(this::buka).buat(halaman));
            }
        });
    }
}
