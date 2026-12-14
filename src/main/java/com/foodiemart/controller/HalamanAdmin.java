package com.foodiemart.controller;

import com.foodiemart.dao.*;
import com.foodiemart.model.*;
import com.foodiemart.util.Rupiah;
import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.collections.FXCollections;
import javafx.scene.Node;
import javafx.scene.chart.BarChart;
import javafx.scene.chart.CategoryAxis;
import javafx.scene.chart.NumberAxis;
import javafx.scene.chart.XYChart;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.FileChooser;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.function.Consumer;
import java.util.function.Function;

/** Halaman Admin selain Produk: dashboard, kategori, stok, pelanggan, pesanan, pembayaran, laporan. */
public class HalamanAdmin extends BaseController {
    private static final DateTimeFormatter TANGGAL = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    private final ProdukDao produkDao = new ProdukDao();
    private final KategoriDao kategoriDao = new KategoriDao();
    private final PesananDao pesananDao = new PesananDao();
    private final UserDao userDao = new UserDao();
    private final Consumer<String> pindah;

    public HalamanAdmin(Consumer<String> pindah) {
        this.pindah = pindah;
    }

    public Node buat(String halaman) throws SQLException {
        return switch (halaman) {
            case "kategori" -> kategori();
            case "stok" -> stok();
            case "pelanggan" -> pelanggan();
            case "pesanan" -> pesanan();
            case "pembayaran" -> pembayaran();
            case "laporan" -> laporan();
            default -> dashboard();
        };
    }

    private VBox halaman(String judul, Node... isi) {
        VBox box = new VBox(14, label(judul, "judul"));
        box.getStyleClass().add("halaman");
        box.getChildren().addAll(isi);
        return box;
    }

    private <T> TableColumn<T, Object> kolom(String judul, double lebar, Function<T, Object> nilai) {
        TableColumn<T, Object> k = new TableColumn<>(judul);
        k.setPrefWidth(lebar);
        k.setCellValueFactory(d -> new ReadOnlyObjectWrapper<>(nilai.apply(d.getValue())));
        return k;
    }

    private <T> TableView<T> tabel(List<T> data) {
        TableView<T> t = new TableView<>(FXCollections.observableArrayList(data));
        t.setPlaceholder(new Label("Belum ada data."));
        VBox.setVgrow(t, Priority.ALWAYS);
        return t;
    }

    private <T> T terpilih(TableView<T> tabel) {
        T data = tabel.getSelectionModel().getSelectedItem();
        if (data == null) {
            throw new IllegalStateException("Pilih satu baris di tabel dulu.");
        }
        return data;
    }

    // ===================== DASHBOARD =====================
    private Node dashboard() throws SQLException {
        List<Produk> produk = produkDao.findAll();
        List<Pesanan> pesanan = pesananDao.semua();
        List<Pesanan> menunggu = pesanan.stream()
                .filter(Pesanan::bisaDikonfirmasi).toList();
        LocalDate hariIni = LocalDate.now();
        double bulanIni = pesananDao.penjualanPerHari(hariIni.withDayOfMonth(1), hariIni)
                .values().stream().mapToDouble(Double::doubleValue).sum();

        HBox ringkasan = new HBox(14,
                angka("Jumlah produk", String.valueOf(produk.size()),
                        produk.stream().filter(p -> p.getStok() <= Produk.BATAS_MENIPIS).count() + " stok menipis/habis"),
                angka("Jumlah pelanggan", String.valueOf(userDao.semuaPelanggan().size()), "akun terdaftar"),
                angka("Jumlah pesanan", String.valueOf(pesanan.size()), menunggu.size() + " menunggu konfirmasi"),
                angka("Total penjualan", Rupiah.format(bulanIni), "bulan ini"));

        CategoryAxis x = new CategoryAxis();
        NumberAxis y = new NumberAxis();
        BarChart<String, Number> grafik = new BarChart<>(x, y);
        grafik.setTitle("Penjualan 7 hari terakhir (ribu rupiah)");
        grafik.setLegendVisible(false);
        grafik.setAnimated(false);
        grafik.setPrefHeight(260);
        grafik.setMinHeight(220);
        HBox.setHgrow(grafik, Priority.ALWAYS);
        XYChart.Series<String, Number> seri = new XYChart.Series<>();
        pesananDao.penjualanPerHari(hariIni.minusDays(6), hariIni).forEach((tgl, total) ->
                seri.getData().add(new XYChart.Data<>(tgl.format(DateTimeFormatter.ofPattern("dd/MM")), total / 1000)));
        grafik.getData().add(seri);

        VBox konfirmasi = kartu(label("Menunggu konfirmasi (" + menunggu.size() + ")", "subjudul"));
        konfirmasi.setPrefWidth(320);
        konfirmasi.setMinWidth(320);
        for (Pesanan p : menunggu.stream().limit(3).toList()) {
            konfirmasi.getChildren().add(new HBox(10,
                    label(p.getNomor() + "\n" + p.getNamaPelanggan() + " - " + Rupiah.format(p.getTotalHarga())),
                    tombol("Konfirmasi", "utama", () -> {
                        coba(() -> pesananDao.konfirmasiPembayaran(p.getIdPesanan()));
                        pindah.accept("dashboard");
                    })));
        }

        TableView<Pesanan> terbaru = tabelPesanan(pesanan.stream().limit(8).toList());
        terbaru.setMinHeight(200);
        return halaman("Dashboard Admin", ringkasan, new HBox(14, grafik, konfirmasi),
                label("Pesanan terbaru", "subjudul"), terbaru);
    }

    private Node angka(String judul, String nilai, String catatan) {
        VBox box = kartu(label(judul, "redup"), label(nilai, "total"), label(catatan, "redup"));
        box.setPrefWidth(240);
        HBox.setHgrow(box, Priority.ALWAYS);
        return box;
    }

    // ===================== KATEGORI =====================
    private Node kategori() throws SQLException {
        TableView<Kategori> t = tabel(kategoriDao.findAll());
        t.getColumns().add(kolom("ID", 80, Kategori::getIdKategori));
        t.getColumns().add(kolom("Nama kategori", 300, Kategori::getNamaKategori));
        TextField nama = new TextField();
        nama.setPromptText("Nama kategori");
        t.getSelectionModel().selectedItemProperty().addListener((o, lama, k) -> {
            if (k != null) {
                nama.setText(k.getNamaKategori());
            }
        });
        HBox aksi = new HBox(10, nama,
                tombol("Tambah", "utama", () -> simpanKategori(new Kategori(wajib(nama)))),
                tombol("Ubah", "sekunder", () -> coba(() -> {
                    Kategori k = terpilih(t);
                    k.setNamaKategori(wajib(nama));
                    simpanKategori(k);
                })),
                tombol("Hapus", "sekunder", () -> coba(() -> {
                    Kategori k = terpilih(t);
                    if (produkDao.findAll().stream().anyMatch(p -> p.getKategori().getIdKategori() == k.getIdKategori())) {
                        throw new IllegalStateException("Kategori masih dipakai produk, tidak bisa dihapus.");
                    }
                    if (yakin("Hapus kategori " + k.getNamaKategori() + "?")) {
                        kategoriDao.hapus(k.getIdKategori());
                        pindah.accept("kategori");
                    }
                })));
        return halaman("Kategori", aksi, t);
    }

    private String wajib(TextField f) {
        return f.getText().trim();
    }

    private void simpanKategori(Kategori k) {
        coba(() -> {
            if (k.getNamaKategori().isBlank()) {
                throw new IllegalArgumentException("Nama kategori wajib diisi.");
            }
            if (kategoriDao.findAll().stream().anyMatch(lain -> lain.getIdKategori() != k.getIdKategori()
                    && lain.getNamaKategori().equalsIgnoreCase(k.getNamaKategori()))) {
                throw new IllegalArgumentException("Kategori itu sudah ada.");
            }
            kategoriDao.simpan(k);
            pindah.accept("kategori");
        });
    }

    // ===================== STOK =====================
    private Node stok() throws SQLException {
        TableView<Produk> t = tabel(produkDao.findAll());
        t.getColumns().add(kolom("Produk", 260, Produk::getNamaProduk));
        t.getColumns().add(kolom("Kategori", 140, p -> p.getKategori().getNamaKategori()));
        t.getColumns().add(kolom("Harga", 130, p -> Rupiah.format(p.getHarga())));
        t.getColumns().add(kolom("Stok", 80, Produk::getStok));
        t.getColumns().add(kolom("Keterangan", 130, p -> p.isHabis() ? "Habis" : p.isMenipis() ? "Menipis" : "Tersedia"));
        Spinner<Integer> jumlah = new Spinner<>(0, 100000, 10);
        jumlah.setEditable(true);
        HBox aksi = new HBox(10, label("Stok baru"), jumlah, tombol("Simpan stok", "utama", () -> coba(() -> {
            Produk p = terpilih(t);
            String teks = jumlah.getEditor().getText().trim();
            if (!teks.matches("\\d{1,6}")) {
                throw new IllegalArgumentException("Stok harus angka 0 atau lebih.");
            }
            produkDao.ubahStok(p.getIdProduk(), Integer.parseInt(teks));
            pindah.accept("stok");
        })));
        return halaman("Kelola Stok", aksi, t);
    }

    // ===================== PELANGGAN =====================
    private Node pelanggan() throws SQLException {
        TableView<Pelanggan> t = tabel(userDao.semuaPelanggan());
        t.getColumns().add(kolom("Nama", 180, Pelanggan::getNama));
        t.getColumns().add(kolom("Username", 120, Pelanggan::getUsername));
        t.getColumns().add(kolom("Email", 210, Pelanggan::getEmail));
        t.getColumns().add(kolom("Telepon", 130, Pelanggan::getTelepon));
        t.getColumns().add(kolom("Alamat", 300, Pelanggan::getAlamat));
        return halaman("Data Pelanggan", t);
    }

    // ===================== PESANAN =====================
    private TableView<Pesanan> tabelPesanan(List<Pesanan> data) {
        TableView<Pesanan> t = tabel(data);
        t.getColumns().add(kolom("No. Pesanan", 110, Pesanan::getNomor));
        t.getColumns().add(kolom("Tanggal", 150, p -> TANGGAL.format(p.getTanggal())));
        t.getColumns().add(kolom("Pelanggan", 150, Pesanan::getNamaPelanggan));
        t.getColumns().add(kolom("Total", 110, p -> Rupiah.format(p.getTotalHarga())));
        t.getColumns().add(kolom("Pembayaran", 150, p -> p.getPembayaran().getStatus()));
        t.getColumns().add(kolom("Status pesanan", 185, Pesanan::getLabelStatus));
        t.getColumns().add(kolom("Metode", 170, p -> p.getPembayaran().getMetode()));
        return t;
    }

    private Node pesanan() throws SQLException {
        TableView<Pesanan> t = tabelPesanan(pesananDao.semua());
        Label rincian = label("Pilih pesanan untuk melihat produknya.", "redup");
        t.getSelectionModel().selectedItemProperty().addListener((o, lama, p) -> {
            if (p != null) {
                rincian.setText(p.getNomor() + ": " + p.getRingkasanProduk());
            }
        });
        HBox aksi = new HBox(10,
                tombol("Siapkan (COD)", "sekunder", () -> coba(() -> {
                    pesananDao.siapkanCod(terpilih(t).getIdPesanan());
                    pindah.accept("pesanan");
                })),
                tombol("Kirim pesanan", "utama", () -> majukan(t, Pesanan.Status.DISIAPKAN, Pesanan.Status.DIKIRIM)),
                tombol("Tandai selesai", "sekunder", () -> majukan(t, Pesanan.Status.DIKIRIM, Pesanan.Status.SELESAI)));
        return halaman("Kelola Pesanan", aksi, t, rincian);
    }

    private void majukan(TableView<Pesanan> t, Pesanan.Status dari, Pesanan.Status ke) {
        coba(() -> {
            Pesanan p = terpilih(t);
            if (p.getStatus() != dari) {
                throw new IllegalStateException("Hanya pesanan berstatus \"" + dari.getLabel() + "\" yang bisa diproses.");
            }
            pesananDao.ubahStatus(p.getIdPesanan(), dari, ke);
            pindah.accept("pesanan");
        });
    }

    // ===================== PEMBAYARAN =====================
    private Node pembayaran() throws SQLException {
        TableView<Pesanan> t = tabelPesanan(pesananDao.semua());
        HBox aksi = new HBox(10,
                tombol("Konfirmasi pembayaran", "utama", () -> coba(() -> {
                    pesananDao.konfirmasiPembayaran(terpilih(t).getIdPesanan());
                    pindah.accept("pembayaran");
                })),
                tombol("Tolak", "sekunder", () -> coba(() -> {
                    Pesanan p = terpilih(t);
                    if (yakin("Tolak pembayaran " + p.getNomor() + "?")) {
                        pesananDao.tolakPembayaran(p.getIdPesanan());
                        pindah.accept("pembayaran");
                    }
                })));
        return halaman("Konfirmasi Pembayaran", aksi, t);
    }

    // ===================== LAPORAN =====================
    private Node laporan() {
        DatePicker dari = new DatePicker(LocalDate.now().minusDays(30));
        DatePicker sampai = new DatePicker(LocalDate.now());
        VBox hasil = new VBox(10);
        VBox.setVgrow(hasil, Priority.ALWAYS);
        List<Pesanan> data = new ArrayList<>();

        Runnable tampilkan = () -> coba(() -> {
            if (dari.getValue() == null || sampai.getValue() == null || dari.getValue().isAfter(sampai.getValue())) {
                throw new IllegalArgumentException("Rentang tanggal belum benar.");
            }
            data.clear();
            data.addAll(pesananDao.semua().stream()
                    .filter(p -> p.getPembayaran().getStatus().equals(Pembayaran.TERKONFIRMASI))
                    .filter(p -> !p.getTanggal().toLocalDate().isBefore(dari.getValue())
                            && !p.getTanggal().toLocalDate().isAfter(sampai.getValue()))
                    .toList());
            double total = data.stream().mapToDouble(Pesanan::getTotalHarga).sum();
            Map<String, Integer> terjual = new TreeMap<>();
            data.forEach(p -> p.getDetail().forEach(d ->
                    terjual.merge(d.getNamaProduk(), d.getJumlahBeli(), Integer::sum)));
            String terlaris = terjual.entrySet().stream()
                    .sorted(Map.Entry.<String, Integer>comparingByValue().reversed())
                    .limit(3)
                    .map(e -> e.getKey() + " (" + e.getValue() + ")")
                    .reduce((a, b) -> a + ", " + b).orElse("-");
            hasil.getChildren().setAll(
                    label(data.size() + " transaksi  |  Total " + Rupiah.format(total), "subjudul"),
                    label("Produk terlaris: " + terlaris), tabelPesanan(data));
        });
        tampilkan.run();

        HBox filter = new HBox(10, label("Dari"), dari, label("Sampai"), sampai,
                tombol("Tampilkan", "utama", tampilkan), tombol("Simpan CSV", "sekunder", () -> eksporCsv(data)));
        return halaman("Laporan Penjualan", filter, hasil);
    }

    private void eksporCsv(List<Pesanan> data) {
        FileChooser pilih = new FileChooser();
        pilih.setInitialFileName("laporan-penjualan.csv");
        pilih.getExtensionFilters().add(new FileChooser.ExtensionFilter("CSV", "*.csv"));
        File file = pilih.showSaveDialog(null);
        if (file == null) {
            return;
        }
        StringBuilder isi = new StringBuilder("No Pesanan,Tanggal,Pelanggan,Produk,Total\n");
        for (Pesanan p : data) {
            isi.append(String.join(",", p.getNomor(), TANGGAL.format(p.getTanggal()),
                    kutip(p.getNamaPelanggan()), kutip(p.getRingkasanProduk()),
                    String.valueOf((long) p.getTotalHarga()))).append('\n');
        }
        try {
            Files.writeString(file.toPath(), isi, StandardCharsets.UTF_8);
            info("Laporan disimpan.");
        } catch (IOException e) {
            Popup.galat("Gagal menyimpan", e.getMessage());
        }
    }

    private String kutip(String teks) {
        // awalan ' mencegah teks dari pengguna dianggap rumus oleh Excel
        if (!teks.isEmpty() && "=+-@".indexOf(teks.charAt(0)) >= 0) {
            teks = "'" + teks;
        }
        return "\"" + teks.replace("\"", "\"\"") + "\"";
    }
}
