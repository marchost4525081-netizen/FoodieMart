-- FoodieMart: 8 tabel sesuai ERD pada laporan.
-- PERHATIAN: menjalankan file ini akan MENGHAPUS database foodiemart lama.
DROP DATABASE IF EXISTS foodiemart;
CREATE DATABASE foodiemart CHARACTER SET utf8mb4;
USE foodiemart;

CREATE TABLE `user` (
  id_user INT AUTO_INCREMENT PRIMARY KEY,
  username VARCHAR(50) NOT NULL UNIQUE,
  role ENUM('Admin','Pelanggan') NOT NULL
);
CREATE TABLE admin (
  id_admin INT AUTO_INCREMENT PRIMARY KEY,
  id_user INT NOT NULL UNIQUE,
  nama_admin VARCHAR(100) NOT NULL,
  email VARCHAR(100) NOT NULL,
  password CHAR(64) NOT NULL,
  FOREIGN KEY (id_user) REFERENCES `user`(id_user)
);
CREATE TABLE pelanggan (
  id_pelanggan INT AUTO_INCREMENT PRIMARY KEY,
  id_user INT NOT NULL UNIQUE,
  nama VARCHAR(100) NOT NULL,
  email VARCHAR(100) NOT NULL,
  password CHAR(64) NOT NULL,
  telepon VARCHAR(20) NOT NULL,
  alamat VARCHAR(255) NOT NULL,
  FOREIGN KEY (id_user) REFERENCES `user`(id_user)
);
CREATE TABLE kategori (
  id_kategori INT AUTO_INCREMENT PRIMARY KEY,
  nama_kategori VARCHAR(50) NOT NULL UNIQUE
);
CREATE TABLE produk (
  id_produk INT AUTO_INCREMENT PRIMARY KEY,
  id_kategori INT NOT NULL,
  nama_produk VARCHAR(100) NOT NULL,
  deskripsi VARCHAR(500),
  harga DECIMAL(12,2) NOT NULL,
  foto VARCHAR(255),
  stok INT NOT NULL DEFAULT 0,
  FOREIGN KEY (id_kategori) REFERENCES kategori(id_kategori)
);
CREATE TABLE pesanan (
  id_pesanan INT AUTO_INCREMENT PRIMARY KEY,
  id_pelanggan INT NOT NULL,
  tanggal_pesanan DATETIME NOT NULL,
  total_harga DECIMAL(12,2) NOT NULL,
  status_pesanan VARCHAR(30) NOT NULL,
  FOREIGN KEY (id_pelanggan) REFERENCES pelanggan(id_pelanggan)
);
CREATE TABLE detail_pesanan (
  id_detail INT AUTO_INCREMENT PRIMARY KEY,
  id_pesanan INT NOT NULL,
  id_produk INT NOT NULL,
  jumlah_beli INT NOT NULL,
  subtotal_harga DECIMAL(12,2) NOT NULL,
  FOREIGN KEY (id_pesanan) REFERENCES pesanan(id_pesanan),
  FOREIGN KEY (id_produk) REFERENCES produk(id_produk)
);
CREATE TABLE pembayaran (
  id_pembayaran INT AUTO_INCREMENT PRIMARY KEY,
  id_pesanan INT NOT NULL UNIQUE,
  metode_pembayaran VARCHAR(30) NOT NULL,
  status_pembayaran VARCHAR(30) NOT NULL,
  FOREIGN KEY (id_pesanan) REFERENCES pesanan(id_pesanan)
);

-- Akun contoh: admin/admin123 dan rani/rani123
INSERT INTO `user` (id_user, username, role) VALUES (1,'admin','Admin'), (2,'rani','Pelanggan');
INSERT INTO admin (id_user, nama_admin, email, password) VALUES (1,'Admin FoodieMart','admin@foodiemart.test','240be518fabd2724ddb6f04eeb1da5967448d7e831c08c8fa822809f74c720a9');
INSERT INTO pelanggan (id_user, nama, email, password, telepon, alamat)
  VALUES (2,'Rani Wulandari','rani@foodiemart.test','fb47358cd2cb507ad052b3625bcc0e9e0c0f15b000418f059b70f50018a69654','081200000000','Jl. Melati No. 12, Jakarta Selatan');

INSERT INTO kategori (id_kategori, nama_kategori) VALUES (1,'Makanan'), (2,'Minuman');
INSERT INTO produk (id_produk, id_kategori, nama_produk, deskripsi, harga, stok) VALUES
 (1,1,'Nasi Goreng Spesial','Nasi goreng dengan telur, ayam suwir, dan kerupuk.',25000,24),
 (2,1,'Ayam Geprek','Ayam goreng tepung geprek dengan sambal bawang.',22000,18),
 (3,1,'Mie Ayam Bakso','Mie ayam dengan bakso sapi.',20000,12),
 (4,1,'Sate Ayam 10 Tusuk','Sate ayam bumbu kacang.',28000,5),
 (5,2,'Es Teh Manis','Teh manis dingin.',6000,60),
 (6,2,'Kopi Susu Gula Aren','Kopi susu dengan gula aren.',18000,31),
 (7,2,'Jus Alpukat','Jus alpukat segar.',15000,0),
 (8,2,'Es Jeruk Segar','Perasan jeruk dengan es.',8000,40);

-- Menu snack & dessert
INSERT IGNORE INTO kategori (nama_kategori) VALUES ('Snack'), ('Dessert');
INSERT INTO produk (id_kategori, nama_produk, deskripsi, harga, stok)
  SELECT id_kategori, 'Kentang Goreng', 'Kentang goreng renyah dengan saus.', 15000, 35 FROM kategori WHERE nama_kategori = 'Snack'
  AND NOT EXISTS (SELECT 1 FROM produk WHERE nama_produk = 'Kentang Goreng');
INSERT INTO produk (id_kategori, nama_produk, deskripsi, harga, stok)
  SELECT id_kategori, 'Pisang Goreng Keju', 'Pisang goreng dengan parutan keju.', 14000, 20 FROM kategori WHERE nama_kategori = 'Snack'
  AND NOT EXISTS (SELECT 1 FROM produk WHERE nama_produk = 'Pisang Goreng Keju');
INSERT INTO produk (id_kategori, nama_produk, deskripsi, harga, stok)
  SELECT id_kategori, 'Cireng Bumbu Rujak', 'Cireng garing dengan bumbu rujak.', 12000, 25 FROM kategori WHERE nama_kategori = 'Snack'
  AND NOT EXISTS (SELECT 1 FROM produk WHERE nama_produk = 'Cireng Bumbu Rujak');
INSERT INTO produk (id_kategori, nama_produk, deskripsi, harga, stok)
  SELECT id_kategori, 'Dimsum Ayam', 'Dimsum ayam isi 5 dengan saus.', 18000, 16 FROM kategori WHERE nama_kategori = 'Snack'
  AND NOT EXISTS (SELECT 1 FROM produk WHERE nama_produk = 'Dimsum Ayam');
INSERT INTO produk (id_kategori, nama_produk, deskripsi, harga, stok)
  SELECT id_kategori, 'Es Krim Cokelat', 'Dua scoop es krim cokelat.', 13000, 30 FROM kategori WHERE nama_kategori = 'Dessert'
  AND NOT EXISTS (SELECT 1 FROM produk WHERE nama_produk = 'Es Krim Cokelat');
INSERT INTO produk (id_kategori, nama_produk, deskripsi, harga, stok)
  SELECT id_kategori, 'Puding Mangga', 'Puding mangga dengan saus susu.', 11000, 22 FROM kategori WHERE nama_kategori = 'Dessert'
  AND NOT EXISTS (SELECT 1 FROM produk WHERE nama_produk = 'Puding Mangga');
INSERT INTO produk (id_kategori, nama_produk, deskripsi, harga, stok)
  SELECT id_kategori, 'Brownies Panggang', 'Brownies cokelat panggang.', 17000, 14 FROM kategori WHERE nama_kategori = 'Dessert'
  AND NOT EXISTS (SELECT 1 FROM produk WHERE nama_produk = 'Brownies Panggang');
INSERT INTO produk (id_kategori, nama_produk, deskripsi, harga, stok)
  SELECT id_kategori, 'Roti Bakar Cokelat', 'Roti bakar isi cokelat lumer.', 16000, 18 FROM kategori WHERE nama_kategori = 'Dessert'
  AND NOT EXISTS (SELECT 1 FROM produk WHERE nama_produk = 'Roti Bakar Cokelat');

-- Contoh transaksi supaya dashboard, grafik, dan riwayat tidak kosong
INSERT INTO pesanan (id_pesanan, id_pelanggan, tanggal_pesanan, total_harga, status_pesanan) VALUES
 (1,1,NOW() - INTERVAL 5 DAY,28000,'Selesai'),
 (2,1,NOW() - INTERVAL 3 DAY,52000,'Selesai'),
 (3,1,NOW() - INTERVAL 2 DAY,30000,'Selesai'),
 (4,1,NOW() - INTERVAL 1 HOUR,80000,'Sedang dikirim'),
 (5,1,NOW() - INTERVAL 10 MINUTE,46000,'Menunggu pembayaran');
INSERT INTO detail_pesanan (id_pesanan, id_produk, jumlah_beli, subtotal_harga) VALUES
 (1,4,1,28000), (2,3,2,40000), (2,5,2,12000), (3,2,1,22000), (3,8,1,8000),
 (4,1,2,50000), (4,5,2,12000), (4,6,1,18000), (5,4,1,28000), (5,6,1,18000);
INSERT INTO pembayaran (id_pesanan, metode_pembayaran, status_pembayaran) VALUES
 (1,'E-wallet','Terkonfirmasi'), (2,'Transfer bank','Terkonfirmasi'),
 (3,'Bayar di tempat (COD)','Terkonfirmasi'), (4,'Transfer bank','Terkonfirmasi'),
 (5,'E-wallet','Belum dikonfirmasi');
