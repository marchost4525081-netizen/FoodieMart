# FoodieMart

Java 17+ , JavaFX (FXML), MySQL, JDBC.

## Cara menjalankan
1. Install JDK 17 atau lebih baru, dan XAMPP.
2. Nyalakan MySQL di XAMPP, buka http://localhost/phpmyadmin, menu Import, pilih `database/foodiemart.sql`.
   (File ini menghapus lalu membuat ulang database `foodiemart`.)
3. Kalau MySQL pakai password atau port lain, ubah `db.properties`.
4. Buka folder `FoodieMart` di IntelliJ / NetBeans / VS Code sebagai proyek Maven (butuh internet saat pertama kali).
5. Jalankan class `com.foodiemart.app.Launcher`, atau lewat terminal: `mvn javafx:run`.
   Jalankan dari folder proyek, supaya `db.properties` dan `foto/` ketemu.

Sudah pernah import database versi lama dan tidak mau datanya hilang? Import `database/tambah_menu.sql` saja.

Akun contoh: `admin` / `admin123` dan `rani` / `rani123`.

## Peta materi (buat konsul)
| Materi | Contoh di kode |
|---|---|
| 1. Class dan object | `model/Produk`, `model/Kategori` |
| 2. Constructor, visibility, this | `model/Kategori` (2 constructor, `this(...)`), atribut `private`, `protected User(...)` |
| 3. Inheritance | `Admin` dan `Pelanggan` extends `User`; semua controller extends `BaseController`; semua DAO extends `BaseDao` |
| 4. Polimorfisme | `user.getHalamanUtama()` di `LoginController`; `metode.getInstruksi()` di checkout |
| 5. Association | `Produk` punya `Kategori`; `Pesanan` berisi `DetailPesanan` dan `Pembayaran` |
| 5. Abstract dan interface | `abstract User`; interface `Dao<T>`, `MetodePembayaran` |
| 6. Nested class | `Keranjang.Item`, `Pesanan.Status`, `BaseDao.Pemetaan` |
| 7. Anonymous class | `Comparator` di `PelangganController.isiGrid()`, `TableCell` di `ProdukController` |
| JavaFX | `resources/fxml`, `resources/css` |

## Struktur
- `model` data dan aturan objek
- `dao` semua query SQL (checkout memakai transaksi)
- `controller` logika layar, pop-up (`Popup`), dan gambar vektor (`Ilustrasi`)
- `app` titik masuk, pindah halaman, sesi login

Pilih peran, login, rangka halaman Pelanggan, rangka panel Admin, dan Manajemen Produk memakai FXML.
Isi halaman lainnya dibuat lewat kode Java.
