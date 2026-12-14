package com.foodiemart.controller;

import javafx.scene.Group;
import javafx.scene.Node;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Ellipse;
import javafx.scene.shape.SVGPath;
import javafx.scene.shape.StrokeLineCap;

/** Gambar vektor buatan sendiri: ikon kategori dan maskot bulat (tidak butuh file gambar). */
public final class Ilustrasi {

    public enum Ekspresi { SENANG, KEREN, KAGET, SEDIH, BINGUNG }

    private Ilustrasi() {
    }

    public static String jenis(String kategori) {
        String k = kategori == null ? "" : kategori.toLowerCase();
        return switch (k) {
            case "makanan", "minuman", "snack", "dessert" -> k;
            default -> "lain";
        };
    }

    public static Node ikon(String kategori, double ukuran) {
        Group g = new Group();
        switch (jenis(kategori)) {
            case "makanan" -> g.getChildren().addAll(
                    isi("M2 11 H22 C22 16.5 17.5 20.5 12 20.5 C6.5 20.5 2 16.5 2 11 Z", "#e4572e"),
                    garis("M8 8 C6.5 6.5 9.5 5 8 3 M12 8 C10.5 6.5 13.5 5 12 3 M16 8 C14.5 6.5 17.5 5 16 3", "#e4572e"));
            case "minuman" -> g.getChildren().addAll(
                    isi("M6 8 H18 L16.3 22 H7.7 Z", "#1c7ed6"),
                    garis("M12 8 L14 2 L18 2", "#1c7ed6"), garis("M7.5 13 H16.5", "#ffffff"));
            case "snack" -> g.getChildren().addAll(
                    isi("M7 3 H9.5 V11 H7 Z M10.8 1.5 H13.3 V11 H10.8 Z M14.6 3.5 H17 V11 H14.6 Z", "#f2a900"),
                    isi("M5 9 C8 12 16 12 19 9 L16.8 22 H7.2 Z", "#d9480f"));
            case "dessert" -> g.getChildren().addAll(
                    isi("M7 11 H17 L12 23 Z", "#c68642"),
                    isi("M6 10.5 C4.5 7 7.5 5.5 8.5 6.5 C8 1.5 16 1.5 15.5 6.5 C16.5 5.5 19.5 7 18 10.5 C16 12.5 8 12.5 6 10.5 Z", "#d6336c"));
            default -> g.getChildren().add(isi("M12 3 A9 9 0 1 0 12.01 3 Z", "#868e96"));
        }
        return skala(g, ukuran / 24);
    }

    /** Maskot bulat dengan wajah, dipakai di pilihan peran dan pop-up. */
    public static Node maskot(Ekspresi e, double ukuran) {
        String warna = switch (e) {
            case SENANG -> "#ffc94d";
            case KEREN -> "#5fd3b3";
            case KAGET -> "#ffa94d";
            case SEDIH -> "#9bc4f5";
            case BINGUNG -> "#c8b6ff";
        };
        Circle kepala = new Circle(50, 50, 48, Color.web(warna));
        Ellipse pipiKiri = new Ellipse(23, 60, 8, 5);
        Ellipse pipiKanan = new Ellipse(77, 60, 8, 5);
        pipiKiri.setFill(Color.web("#ff7b7b", 0.55));
        pipiKanan.setFill(Color.web("#ff7b7b", 0.55));
        Group g = new Group(kepala, pipiKiri, pipiKanan);

        if (e == Ekspresi.KEREN) {
            g.getChildren().addAll(isi("M20 36 H44 V43 C44 52 22 52 20 43 Z M56 36 H80 L80 43 C78 52 56 52 56 43 Z", "#16302b"),
                    tebal("M42 39 H58", "#16302b"));
        } else {
            g.getChildren().addAll(new Circle(34, 44, 6, Color.web("#16302b")), new Circle(66, 44, 6, Color.web("#16302b")),
                    new Circle(36, 42, 2, Color.WHITE), new Circle(68, 42, 2, Color.WHITE));
        }
        g.getChildren().add(switch (e) {
            case SENANG, KEREN -> tebal("M36 63 Q50 78 64 63", "#16302b");
            case SEDIH -> tebal("M38 73 Q50 61 62 73", "#16302b");
            case KAGET -> new Ellipse(50, 70, 7, 9);
            case BINGUNG -> tebal("M38 70 Q44 64 50 70 T62 69", "#16302b");
        });
        return skala(g, ukuran / 96);
    }

    private static Node skala(Group g, double faktor) {
        g.setScaleX(faktor);
        g.setScaleY(faktor);
        return new Group(g);
    }

    private static SVGPath isi(String path, String warna) {
        SVGPath p = new SVGPath();
        p.setContent(path);
        p.setFill(Color.web(warna));
        return p;
    }

    private static SVGPath garis(String path, String warna) {
        SVGPath p = new SVGPath();
        p.setContent(path);
        p.setFill(null);
        p.setStroke(Color.web(warna));
        p.setStrokeWidth(1.6);
        p.setStrokeLineCap(StrokeLineCap.ROUND);
        return p;
    }

    private static SVGPath tebal(String path, String warna) {
        SVGPath p = garis(path, warna);
        p.setStrokeWidth(4);
        return p;
    }
}
