package com.foodiemart.controller;

import com.foodiemart.dao.KategoriDao;
import com.foodiemart.dao.ProdukDao;
import com.foodiemart.model.Kategori;
import com.foodiemart.model.Produk;
import com.foodiemart.util.Rupiah;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.FileChooser;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;

/** CRUD produk (F04, F05, F06). */
public class ProdukController extends BaseController {
    @FXML private TextField cari;
    @FXML private ComboBox<String> filterKategori;
    @FXML private TableView<Produk> tabel;
    @FXML private TableColumn<Produk, String> kolNama;
    @FXML private TableColumn<Produk, String> kolKategori;
    @FXML private TableColumn<Produk, String> kolHarga;
    @FXML private TableColumn<Produk, String> kolStok;
    @FXML private Label judulForm;
    @FXML private TextField nama;
    @FXML private ComboBox<Kategori> kategori;
    @FXML private TextField harga;
    @FXML private TextField stok;
    @FXML private TextArea deskripsi;
    @FXML private Label namaFoto;

    private final ProdukDao produkDao = new ProdukDao();
    private final KategoriDao kategoriDao = new KategoriDao();
    private List<Produk> semua = new ArrayList<>();
    private Produk dipilih;
    private File fotoBaru;

    @FXML
    private void initialize() {
        kolNama.setCellValueFactory(d -> new ReadOnlyStringWrapper(d.getValue().getNamaProduk()));
        kolKategori.setCellValueFactory(d -> new ReadOnlyStringWrapper(d.getValue().getKategori().getNamaKategori()));
        kolHarga.setCellValueFactory(d -> new ReadOnlyStringWrapper(Rupiah.format(d.getValue().getHarga())));
        kolStok.setCellValueFactory(d -> new ReadOnlyStringWrapper(String.valueOf(d.getValue().getStok())));
        // Anonymous class: mewarnai stok yang menipis / habis
        kolStok.setCellFactory(k -> new TableCell<Produk, String>() {
            @Override
            protected void updateItem(String nilai, boolean kosong) {
                super.updateItem(nilai, kosong);
                getStyleClass().removeAll("badge-kuning", "badge-merah");
                if (kosong || nilai == null) {
                    setText(null);
                    return;
                }
                int jumlah = Integer.parseInt(nilai);
                setText(jumlah == 0 ? "Habis" : nilai);
                if (jumlah == 0) {
                    getStyleClass().add("badge-merah");
                } else if (jumlah <= Produk.BATAS_MENIPIS) {
                    getStyleClass().add("badge-kuning");
                }
            }
        });
        tabel.getSelectionModel().selectedItemProperty().addListener((o, lama, p) -> {
            if (p != null) {
                isiForm(p);
            }
        });
        coba(() -> {
            kategori.getItems().setAll(kategoriDao.findAll());
            filterKategori.getItems().add("Semua kategori");
            kategori.getItems().forEach(k -> filterKategori.getItems().add(k.getNamaKategori()));
            filterKategori.setValue("Semua kategori");
            semua = produkDao.findAll();
        });
        cari.textProperty().addListener((o, lama, baru) -> saring());
        filterKategori.valueProperty().addListener((o, lama, baru) -> saring());
        saring();
        tambahBaru();
    }

    private void saring() {
        String kata = cari.getText().trim().toLowerCase();
        String k = filterKategori.getValue();
        tabel.setItems(FXCollections.observableArrayList(semua.stream()
                .filter(p -> p.getNamaProduk().toLowerCase().contains(kata))
                .filter(p -> k == null || k.equals("Semua kategori") || p.getKategori().getNamaKategori().equals(k))
                .toList()));
    }

    private void isiForm(Produk p) {
        dipilih = p;
        fotoBaru = null;
        judulForm.setText("Ubah Produk");
        nama.setText(p.getNamaProduk());
        kategori.getItems().stream()
                .filter(k -> k.getIdKategori() == p.getKategori().getIdKategori())
                .findFirst().ifPresent(kategori::setValue);
        harga.setText(String.valueOf((long) p.getHarga()));
        stok.setText(String.valueOf(p.getStok()));
        deskripsi.setText(p.getDeskripsi());
        namaFoto.setText(p.getFoto() == null ? "Belum ada foto" : p.getFoto());
    }

    @FXML
    private void tambahBaru() {
        dipilih = null;
        fotoBaru = null;
        tabel.getSelectionModel().clearSelection();
        judulForm.setText("Tambah Produk");
        nama.clear();
        harga.clear();
        stok.clear();
        deskripsi.clear();
        kategori.setValue(null);
        namaFoto.setText("Belum ada foto dipilih");
    }

    @FXML
    private void pilihFoto() {
        FileChooser pilih = new FileChooser();
        pilih.getExtensionFilters().add(new FileChooser.ExtensionFilter("Gambar", "*.png", "*.jpg", "*.jpeg"));
        File file = pilih.showOpenDialog(nama.getScene().getWindow());
        if (file != null) {
            fotoBaru = file;
            namaFoto.setText(file.getName());
        }
    }

    @FXML
    private void simpan() {
        coba(() -> {
            if (nama.getText().isBlank() || kategori.getValue() == null) {
                throw new IllegalArgumentException("Nama dan kategori wajib diisi.");
            }
            if (!harga.getText().trim().matches("\\d{1,9}") || Long.parseLong(harga.getText().trim()) <= 0) {
                throw new IllegalArgumentException("Harga harus angka lebih dari 0 (tanpa titik).");
            }
            if (!stok.getText().trim().matches("\\d{1,6}")) {
                throw new IllegalArgumentException("Stok harus angka 0 atau lebih.");
            }
            Produk p = dipilih == null ? new Produk() : dipilih;
            p.setNamaProduk(nama.getText().trim());
            p.setKategori(kategori.getValue());
            p.setHarga(Double.parseDouble(harga.getText().trim()));
            p.setStok(Integer.parseInt(stok.getText().trim()));
            p.setDeskripsi(deskripsi.getText() == null ? "" : deskripsi.getText().trim());
            if (fotoBaru != null) {
                p.setFoto(salinFoto(fotoBaru));
            }
            produkDao.simpan(p);
            muatUlang();
        });
    }

    /** Foto disalin ke folder "foto" milik aplikasi, yang disimpan di database hanya path-nya. */
    private String salinFoto(File asal) {
        try {
            Path folder = Files.createDirectories(Path.of("foto"));
            Path tujuan = folder.resolve(System.currentTimeMillis() + "-" + asal.getName());
            Files.copy(asal.toPath(), tujuan, StandardCopyOption.REPLACE_EXISTING);
            return tujuan.toString();
        } catch (IOException e) {
            throw new IllegalStateException("Foto gagal disalin: " + e.getMessage());
        }
    }

    @FXML
    private void hapus() {
        coba(() -> {
            if (dipilih == null) {
                throw new IllegalStateException("Pilih produk di tabel dulu.");
            }
            if (dipilih.getTerjual() > 0) {
                throw new IllegalStateException("Produk ini sudah ada di riwayat pesanan, jadi tidak bisa dihapus. "
                        + "Set stoknya 0 kalau tidak dijual lagi.");
            }
            if (yakin("Hapus " + dipilih.getNamaProduk() + "?")) {
                produkDao.hapus(dipilih.getIdProduk());
                muatUlang();
            }
        });
    }

    private void muatUlang() throws java.sql.SQLException {
        semua = produkDao.findAll();
        saring();
        tambahBaru();
    }
}
