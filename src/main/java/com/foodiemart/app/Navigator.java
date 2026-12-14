package com.foodiemart.app;

import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;

import java.io.IOException;
import java.io.UncheckedIOException;

/** Pindah antarhalaman FXML. */
public final class Navigator {
    private static Stage stage;

    private Navigator() {
    }

    public static void mulai(Stage utama) {
        stage = utama;
        stage.setTitle("FoodieMart");
        stage.setMinWidth(1100);
        stage.setMinHeight(700);
    }

    public static FXMLLoader muat(String nama) {
        FXMLLoader loader = new FXMLLoader(Navigator.class.getResource("/fxml/" + nama + ".fxml"));
        try {
            loader.load();
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
        return loader;
    }

    public static void buka(String nama) {
        Parent halaman = muat(nama).getRoot();
        if (stage.getScene() == null) {
            // lapisan bawah = halaman, lapisan atas = pop-up dan toast
            Scene scene = new Scene(new StackPane(halaman), 1280, 800);
            scene.getStylesheets().add(Navigator.class.getResource("/css/style.css").toExternalForm());
            stage.setScene(scene);
        } else {
            lapisan().getChildren().set(0, halaman);
        }
    }

    public static StackPane lapisan() {
        return (StackPane) stage.getScene().getRoot();
    }
}
