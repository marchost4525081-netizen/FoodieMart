package com.foodiemart.controller;

import com.foodiemart.app.Session;
import com.foodiemart.dao.PesananDao;
import com.foodiemart.dao.ProdukDao;
import com.foodiemart.dao.UserDao;
import com.foodiemart.model.*;
import com.foodiemart.util.Rupiah;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.layout.*;

import java.sql.SQLException;
import java.time.format.DateTimeFormatter;
import java.util.*;

/** Semua halaman Pelanggan: katalog, keranjang & checkout, riwayat, profil. */
public class PelangganController extends BaseController {
    private static final DateTimeFormatter TANGGAL =
            DateTimeFormatter.ofPattern("dd MMM yyyy, HH.mm", new Locale("id", "ID"));

    @FXML private TextField cari;
    @FXML private Button btnKatalog;
    @FXML private Button btnKeranjang;
    @FXML private Button btnRiwayat;
    @FXML private Button btnProfil;
    @FXML private ScrollPane konten;

    private final ProdukDao produkDao = new ProdukDao();
    private final PesananDao pesananDao = new PesananDao();
    private final UserDao userDao = new UserDao();
    private final Keranjang keranjang = Session.getKeranjang();
    private Pelanggan pelanggan;

    private List<Produk> semuaProduk = new ArrayList<>();
    private String kategoriDipilih = "Semua";
    private String urutan = "Terlaris";
    private FlowPane grid;

    @FXML
    private void initialize() {
        pelanggan = (Pelanggan) Session.getUser();
        btnProfil.setText(pelanggan.getNama());
        cari.textProperty().addListener((o, lama, baru) -> {
            if (grid == null || grid.getScene() == null) {
                bukaKatalog();
            } else {
                isiGrid();
            }
        });
        bukaKatalog();
    }

    private void tampil(Node isi, Button aktif) {
        for (Button b : List.of(btnKatalog, btnKeranjang, btnRiwayat, btnProfil)) {
            b.getStyleClass().remove("nav-aktif");
        }
        aktif.getStyleClass().add("nav-aktif");
        btnKeranjang.setText("Keranjang (" + keranjang.getJumlahProduk() + ")");
        konten.setContent(isi);
        konten.setVvalue(0);
    }

    private VBox halaman(String judul) {
        VBox box = new VBox(16, label(judul, "judul"));
        box.getStyleClass().add("halaman");
        return box;
    }

    // ===================== KATALOG =====================
    @FXML
    public void bukaKatalog() {
        coba(() -> {
            semuaProduk = produkDao.findAll();
            VBox box = halaman("Halo, " + pelanggan.getNama().split(" ")[0] + ". Mau makan apa hari ini?");

            pesananDao.milik(pelanggan.getIdPelanggan()).stream()
                    .filter(p -> p.getStatus() != Pesanan.Status.SELESAI)
                    .findFirst()
                    .ifPresent(p -> box.getChildren().add(label(
                            "Pesanan aktif " + p.getNomor() + ": " + p.getLabelStatus(), "info")));

            HBox filter = new HBox(8);
            filter.setAlignment(Pos.CENTER_LEFT);
            List<String> kategori = new ArrayList<>(List.of("Semua"));
            semuaProduk.stream().map(p -> p.getKategori().getNamaKategori()).distinct().forEach(kategori::add);
            for (String k : kategori) {
                filter.getChildren().add(tombol(k, k.equals(kategoriDipilih) ? "chip-aktif" : "chip", () -> {
                    kategoriDipilih = k;
                    bukaKatalog();
                }));
            }
            Region jarak = new Region();
            HBox.setHgrow(jarak, Priority.ALWAYS);
            ComboBox<String> pilihUrutan = new ComboBox<>();
            pilihUrutan.getItems().addAll("Terlaris", "Termurah", "Termahal", "Nama A-Z");
            pilihUrutan.setValue(urutan);
            pilihUrutan.setOnAction(e -> {
                urutan = pilihUrutan.getValue();
                isiGrid();
            });
            filter.getChildren().addAll(jarak, label("Urutkan"), pilihUrutan);

            grid = new FlowPane(16, 16);
            box.getChildren().addAll(filter, grid);
            isiGrid();
            tampil(box, btnKatalog);
        });
    }

    private void isiGrid() {
        String kata = cari.getText().trim().toLowerCase();

        // Anonymous class: aturan pengurutan sesuai pilihan
        Comparator<Produk> pembanding = new Comparator<Produk>() {
            @Override
            public int compare(Produk a, Produk b) {
                switch (urutan) {
                    case "Termurah": return Double.compare(a.getHarga(), b.getHarga());
                    case "Termahal": return Double.compare(b.getHarga(), a.getHarga());
                    case "Nama A-Z": return a.getNamaProduk().compareToIgnoreCase(b.getNamaProduk());
                    default: return Integer.compare(b.getTerjual(), a.getTerjual());
                }
            }
        };

        grid.getChildren().clear();
        semuaProduk.stream()
                .filter(p -> kategoriDipilih.equals("Semua")
                        || p.getKategori().getNamaKategori().equals(kategoriDipilih))
                .filter(p -> p.getNamaProduk().toLowerCase().contains(kata)
                        || p.getKategori().getNamaKategori().toLowerCase().contains(kata))
                .sorted(pembanding)
                .forEach(p -> grid.getChildren().add(kartuProduk(p)));
        if (grid.getChildren().isEmpty()) {
            grid.getChildren().add(label("Produk tidak ditemukan.", "redup"));
        }
    }

    private Node kartuProduk(Produk p) {
        String stok = p.isHabis() ? "Habis" : p.isMenipis() ? "Stok menipis (" + p.getStok() + ")" : "Stok " + p.getStok();
        Button beli = tombol(p.isHabis() ? "Stok habis" : "Tambah ke keranjang", "utama", () -> tambah(p));
        beli.setDisable(p.isHabis());
        beli.setMaxWidth(Double.MAX_VALUE);
        Node gambar = foto(p.getFoto(), p.getKategori().getNamaKategori(), 220, 120);
        Label nama = label(p.getNamaProduk(), "tebal");
        gambar.setOnMouseClicked(e -> detail(p));
        nama.setOnMouseClicked(e -> detail(p));
        VBox box = kartu(gambar, label(p.getKategori().getNamaKategori().toUpperCase(), "redup"), nama,
                label(Rupiah.format(p.getHarga()), "harga"),
                label(stok, p.isHabis() || p.isMenipis() ? "badge-kuning" : "badge-hijau"), beli);
        box.setPrefWidth(252);
        return box;
    }

    private void detail(Produk p) {
        String isi = Objects.toString(p.getDeskripsi(), "") + "\n\n" + Rupiah.format(p.getHarga())
                + "  |  Stok " + p.getStok();
        if (Popup.detail(p.getNamaProduk(), isi, p.getKategori().getNamaKategori(), !p.isHabis())) {
            tambah(p);
        }
    }

    private void tambah(Produk p) {
        coba(() -> {
            keranjang.tambah(p);
            btnKeranjang.setText("Keranjang (" + keranjang.getJumlahProduk() + ")");
            Popup.toast(p.getNamaProduk() + " masuk keranjang!");
        });
    }

    // ===================== KERANJANG & CHECKOUT =====================
    @FXML
    public void bukaKeranjang() {
        VBox box = halaman("Keranjang & Checkout");
        if (keranjang.getDaftar().isEmpty()) {
            box.getChildren().addAll(label("Keranjang masih kosong.", "redup"),
                    tombol("Lihat katalog", "utama", this::bukaKatalog));
            tampil(box, btnKeranjang);
            return;
        }

        VBox daftar = new VBox(12, label("Pesananmu (" + keranjang.getDaftar().size() + " item)", "tebal"));
        HBox.setHgrow(daftar, Priority.ALWAYS);
        for (Keranjang.Item item : keranjang.getDaftar()) {
            Produk p = item.getProduk();
            VBox nama = new VBox(4, label(p.getNamaProduk(), "tebal"),
                    label(Rupiah.format(p.getHarga()) + " / item", "redup"));
            HBox.setHgrow(nama, Priority.ALWAYS);
            HBox baris = new HBox(12,
                    foto(p.getFoto(), p.getKategori().getNamaKategori(), 72, 64), nama,
                    tombol("-", "sekunder", () -> ubah(p, item.getJumlah() - 1)),
                    label(String.valueOf(item.getJumlah()), "tebal"),
                    tombol("+", "sekunder", () -> ubah(p, item.getJumlah() + 1)),
                    label(Rupiah.format(item.getSubtotal()), "harga"),
                    tombol("Hapus", "tautan", () -> ubah(p, 0)));
            baris.setAlignment(Pos.CENTER_LEFT);
            daftar.getChildren().add(kartu(baris));
        }
        daftar.getChildren().add(tombol("Tambah menu lain", "tautan", this::bukaKatalog));

        ToggleGroup grup = new ToggleGroup();
        VBox metode = new VBox(8);
        for (MetodePembayaran m : MetodePembayaran.semua()) {
            RadioButton r = new RadioButton(m.getNama());
            r.setUserData(m);
            r.setToggleGroup(grup);
            metode.getChildren().add(r);
        }
        grup.selectToggle(grup.getToggles().get(0));

        VBox ringkasan = kartu(label("Checkout", "subjudul"),
                label("Alamat pengiriman", "redup"),
                label(pelanggan.getNama() + "\n" + pelanggan.getAlamat() + "\n" + pelanggan.getTelepon()),
                tombol("Ubah alamat", "tautan", this::bukaProfil),
                label("Metode pembayaran", "redup"), metode,
                new Separator(),
                label("Subtotal (" + keranjang.getJumlahProduk() + " produk)", "redup"),
                label("Total " + Rupiah.format(keranjang.getTotal()), "total"),
                tombol("Checkout & Bayar", "utama",
                        () -> checkout((MetodePembayaran) grup.getSelectedToggle().getUserData())),
                label("Transfer dan e-wallet dikonfirmasi Admin sebelum diproses. COD dibayar saat pesanan sampai.", "redup"));
        ringkasan.setPrefWidth(340);
        ringkasan.setMinWidth(340);

        box.getChildren().add(new HBox(20, daftar, ringkasan));
        tampil(box, btnKeranjang);
    }

    private void ubah(Produk p, int jumlah) {
        coba(() -> keranjang.ubahJumlah(p.getIdProduk(), jumlah));
        bukaKeranjang();
    }

    private void checkout(MetodePembayaran metode) {
        if (!yakin("Buat pesanan sebesar " + Rupiah.format(keranjang.getTotal()) + "?")) {
            return;
        }
        coba(() -> {
            double total = keranjang.getTotal();
            int id = pesananDao.buat(pelanggan.getIdPelanggan(), keranjang.getDaftar(), metode);
            keranjang.kosongkan();
            Popup.sukses("Pesanan masuk!", String.format("Nomor pesananmu #FM-%04d.%n%n%s", id, metode.getInstruksi(total)));
            bukaRiwayat();
        });
    }

    // ===================== RIWAYAT & STATUS =====================
    @FXML
    public void bukaRiwayat() {
        coba(() -> {
            VBox box = halaman("Riwayat & Status Pesanan");
            List<Pesanan> daftar = pesananDao.milik(pelanggan.getIdPelanggan());
            box.getChildren().add(tombol("Muat ulang status", "sekunder", this::bukaRiwayat));
            if (daftar.isEmpty()) {
                box.getChildren().add(label("Belum ada pesanan.", "redup"));
            }
            for (Pesanan p : daftar) {
                box.getChildren().add(kartuPesanan(p));
            }
            tampil(box, btnRiwayat);
        });
    }

    private Node kartuPesanan(Pesanan p) {
        Pembayaran bayar = p.getPembayaran();
        VBox box = kartu(
                label(p.getNomor() + "  |  " + TANGGAL.format(p.getTanggal()) + "  |  "
                        + Rupiah.format(p.getTotalHarga()), "tebal"),
                label(p.getRingkasanProduk()),
                tombol(bayar.getMetode() + " - " + bayar.getStatus() + "  |  Lihat rincian", "tautan",
                        () -> rincianPembayaran(p)),
                pelacak(p));

        if (bayar.getStatus().equals(Pembayaran.DITOLAK)) {
            ComboBox<String> metode = new ComboBox<>();
            MetodePembayaran.semua().forEach(m -> metode.getItems().add(m.getNama()));
            metode.setValue(bayar.getMetode());
            box.getChildren().add(new HBox(8, label("Pembayaran ditolak, bayar ulang:", "badge-kuning"), metode,
                    tombol("Bayar ulang", "utama", () -> coba(() -> {
                        MetodePembayaran m = MetodePembayaran.dariNama(metode.getValue());
                        pesananDao.bayarUlang(p.getIdPesanan(), m);
                        info(m.getInstruksi(p.getTotalHarga()));
                        bukaRiwayat();
                    }))));
        }
        if (p.getStatus() == Pesanan.Status.DIKIRIM && !p.isLunas()) {
            box.getChildren().add(label("Pesanan sedang diantar. Bayar ke kurir, lalu tunggu Admin mengonfirmasi.",
                    "badge-kuning"));
        } else if (p.getStatus() == Pesanan.Status.DIKIRIM) {
            box.getChildren().add(tombol("Pesanan sudah diterima", "utama", () -> {
                coba(() -> pesananDao.ubahStatus(p.getIdPesanan(), Pesanan.Status.DIKIRIM, Pesanan.Status.SELESAI));
                bukaRiwayat();
            }));
        }
        return box;
    }

    /** Pop-up: tujuan pembayaran, daftar belanja, dan total. */
    private void rincianPembayaran(Pesanan p) {
        Pembayaran bayar = p.getPembayaran();
        StringBuilder isi = new StringBuilder();
        isi.append(p.getNomor()).append("  |  ").append(TANGGAL.format(p.getTanggal()));
        isi.append("\n\nMetode: ").append(bayar.getMetode());
        isi.append("\nTujuan: ").append(MetodePembayaran.dariNama(bayar.getMetode()).getTujuan());
        isi.append("\nStatus: ").append(bayar.getStatus()).append("\n");
        for (DetailPesanan d : p.getDetail()) {
            isi.append("\n").append(d.getNamaProduk()).append(" x").append(d.getJumlahBeli())
                    .append(" = ").append(Rupiah.format(d.getSubtotalHarga()));
        }
        isi.append("\n\nTotal belanja: ").append(Rupiah.format(p.getTotalHarga()));
        Popup.rincian("Rincian Pembayaran", isi.toString());
    }

    /**
     * Pelacak lima tahap.
     * Biasa: Dipesan, Dibayar, Disiapkan, Dikirim, Selesai.
     * COD  : Dipesan, Disiapkan, Diantar, Dibayar, Selesai.
     */
    private Node pelacak(Pesanan p) {
        boolean disiapkan = p.getStatus().ordinal() >= Pesanan.Status.DISIAPKAN.ordinal();
        boolean dikirim = p.getStatus().ordinal() >= Pesanan.Status.DIKIRIM.ordinal();
        boolean selesai = p.getStatus() == Pesanan.Status.SELESAI;
        String[] tahap = p.isCod()
                ? new String[]{"Dipesan", "Disiapkan", "Diantar", "Dibayar", "Selesai"}
                : new String[]{"Dipesan", "Dibayar", "Disiapkan", "Dikirim", "Selesai"};
        boolean[] lewat = p.isCod()
                ? new boolean[]{true, disiapkan, dikirim, p.isLunas(), selesai}
                : new boolean[]{true, p.isLunas(), disiapkan, dikirim, selesai};
        HBox baris = new HBox(6);
        for (int i = 0; i < tahap.length; i++) {
            Label l = label((i + 1) + ". " + tahap[i], "tahap");
            if (lewat[i]) {
                l.getStyleClass().add("tahap-lewat");
            }
            l.setMaxWidth(Double.MAX_VALUE);
            HBox.setHgrow(l, Priority.ALWAYS);
            baris.getChildren().add(l);
        }
        return baris;
    }

    // ===================== PROFIL =====================
    @FXML
    public void bukaProfil() {
        VBox box = halaman("Profil Saya");
        TextField nama = new TextField(pelanggan.getNama());
        TextField email = new TextField(pelanggan.getEmail());
        TextField telepon = new TextField(pelanggan.getTelepon());
        TextArea alamat = new TextArea(pelanggan.getAlamat());
        alamat.setPrefRowCount(3);
        PasswordField sandi = new PasswordField();
        sandi.setPromptText("Kosongkan kalau tidak diganti");

        VBox form = kartu(label("Username: " + pelanggan.getUsername(), "redup"),
                label("Nama"), nama, label("Email"), email, label("Telepon"), telepon,
                label("Alamat pengiriman"), alamat, label("Password baru"), sandi,
                tombol("Simpan", "utama", () -> coba(() -> {
                    if (nama.getText().isBlank() || email.getText().isBlank()
                            || telepon.getText().isBlank() || alamat.getText().isBlank()) {
                        throw new IllegalArgumentException("Data profil tidak boleh kosong.");
                    }
                    if (!sandi.getText().isEmpty() && sandi.getText().length() < 6) {
                        throw new IllegalArgumentException("Password minimal 6 karakter.");
                    }
                    simpanProfil(nama.getText().trim(), email.getText().trim(),
                            telepon.getText().trim(), alamat.getText().trim(), sandi.getText());
                })));
        form.setMaxWidth(480);
        box.getChildren().add(form);
        tampil(box, btnProfil);
    }

    private void simpanProfil(String nama, String email, String telepon, String alamat, String sandi)
            throws SQLException {
        pelanggan.setNama(nama);
        pelanggan.setEmail(email);
        pelanggan.setTelepon(telepon);
        pelanggan.setAlamat(alamat);
        userDao.ubahProfil(pelanggan);
        if (!sandi.isEmpty()) {
            userDao.ubahPassword(pelanggan, sandi);
        }
        btnProfil.setText(nama);
        info("Profil disimpan.");
    }
}
