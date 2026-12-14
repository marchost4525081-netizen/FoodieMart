-- Menambah menu snack & dessert TANPA menghapus data lama.
USE foodiemart;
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
