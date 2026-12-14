package com.foodiemart.dao;

import com.foodiemart.config.Database;
import com.foodiemart.model.*;

import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class PesananDao extends BaseDao {

    /**
     * Checkout: pesanan, detail, pembayaran, dan pengurangan stok dalam SATU transaksi.
     * Kalau salah satu gagal, semuanya dibatalkan.
     */
    public int buat(int idPelanggan, List<Keranjang.Item> item, MetodePembayaran metode) throws SQLException {
        if (item.isEmpty()) {
            throw new IllegalStateException("Keranjang masih kosong.");
        }
        try (Connection c = Database.getConnection()) {
            c.setAutoCommit(false);
            try {
                int idPesanan = insert(c,
                        "INSERT INTO pesanan (id_pelanggan, tanggal_pesanan, total_harga, status_pesanan) VALUES (?,?,0,?)",
                        idPelanggan, LocalDateTime.now(), Pesanan.Status.MENUNGGU.getLabel());
                for (Keranjang.Item i : item) {
                    Produk p = i.getProduk();
                    int berubah = update(c, "UPDATE produk SET stok = stok - ? WHERE id_produk = ? AND stok >= ?",
                            i.getJumlah(), p.getIdProduk(), i.getJumlah());
                    if (berubah == 0) {
                        throw new IllegalStateException("Stok " + p.getNamaProduk() + " sudah tidak cukup.");
                    }
                    // harga diambil dari database, bukan dari data lama di layar
                    insert(c, "INSERT INTO detail_pesanan (id_pesanan, id_produk, jumlah_beli, subtotal_harga) "
                                    + "SELECT ?, id_produk, ?, harga * ? FROM produk WHERE id_produk = ?",
                            idPesanan, i.getJumlah(), i.getJumlah(), p.getIdProduk());
                }
                update(c, "UPDATE pesanan SET total_harga = "
                        + "(SELECT SUM(subtotal_harga) FROM detail_pesanan WHERE id_pesanan = ?) WHERE id_pesanan = ?",
                        idPesanan, idPesanan);
                insert(c, "INSERT INTO pembayaran (id_pesanan, metode_pembayaran, status_pembayaran) VALUES (?,?,?)",
                        idPesanan, metode.getNama(), Pembayaran.BELUM);
                c.commit();
                return idPesanan;
            } catch (SQLException | RuntimeException e) {
                c.rollback();
                throw e;
            }
        }
    }

    public List<Pesanan> semua() throws SQLException {
        return cari("1 = 1");
    }

    public List<Pesanan> milik(int idPelanggan) throws SQLException {
        return cari("s.id_pelanggan = ?", idPelanggan);
    }

    private List<Pesanan> cari(String syarat, Object... parameter) throws SQLException {
        String dari = " FROM pesanan s JOIN pelanggan p ON p.id_pelanggan = s.id_pelanggan "
                + "JOIN pembayaran b ON b.id_pesanan = s.id_pesanan ";
        Map<Integer, Pesanan> hasil = query(
                "SELECT s.*, p.nama, b.id_pembayaran, b.metode_pembayaran, b.status_pembayaran" + dari
                        + "WHERE " + syarat + " ORDER BY s.tanggal_pesanan DESC, s.id_pesanan DESC",
                rs -> new Pesanan(rs.getInt("id_pesanan"), rs.getInt("id_pelanggan"), rs.getString("nama"),
                        rs.getObject("tanggal_pesanan", LocalDateTime.class), rs.getDouble("total_harga"),
                        Pesanan.Status.dariLabel(rs.getString("status_pesanan")),
                        new Pembayaran(rs.getInt("id_pembayaran"), rs.getString("metode_pembayaran"),
                                rs.getString("status_pembayaran"))),
                parameter).stream().collect(Collectors.toMap(Pesanan::getIdPesanan, s -> s, (a, b) -> a, LinkedHashMap::new));

        query("SELECT d.*, pr.nama_produk" + dari
                        + "JOIN detail_pesanan d ON d.id_pesanan = s.id_pesanan "
                        + "JOIN produk pr ON pr.id_produk = d.id_produk WHERE " + syarat + " ORDER BY d.id_detail",
                rs -> hasil.get(rs.getInt("id_pesanan")).getDetail().add(new DetailPesanan(
                        rs.getInt("id_produk"), rs.getString("nama_produk"),
                        rs.getInt("jumlah_beli"), rs.getDouble("subtotal_harga"))),
                parameter);
        return List.copyOf(hasil.values());
    }

    private static final String COD = new BayarDiTempat().getNama();
    private static final String GABUNG = "UPDATE pembayaran b JOIN pesanan s ON s.id_pesanan = b.id_pesanan ";

    /**
     * Transfer/e-wallet: dikonfirmasi dulu, lalu pesanan masuk tahap Disiapkan.
     * COD: dikonfirmasi saat sedang diantar (uang sudah diterima), status pesanan tetap.
     */
    public void konfirmasiPembayaran(int idPesanan) throws SQLException {
        int berubah = update(GABUNG + "SET b.status_pembayaran = ?, s.status_pesanan = ? "
                        + "WHERE s.id_pesanan = ? AND b.status_pembayaran = ? AND b.metode_pembayaran <> ? "
                        + "AND s.status_pesanan = ?",
                Pembayaran.TERKONFIRMASI, Pesanan.Status.DISIAPKAN.getLabel(), idPesanan, Pembayaran.BELUM,
                COD, Pesanan.Status.MENUNGGU.getLabel());
        if (berubah == 0) {
            berubah = update(GABUNG + "SET b.status_pembayaran = ? "
                            + "WHERE s.id_pesanan = ? AND b.status_pembayaran = ? AND b.metode_pembayaran = ? "
                            + "AND s.status_pesanan = ?",
                    Pembayaran.TERKONFIRMASI, idPesanan, Pembayaran.BELUM, COD, Pesanan.Status.DIKIRIM.getLabel());
        }
        pastikan(berubah, "Belum bisa dikonfirmasi. Pembayaran sudah diproses, atau pesanan COD belum diantar.");
    }

    /** Pesanan COD langsung disiapkan tanpa menunggu pembayaran. */
    public void siapkanCod(int idPesanan) throws SQLException {
        pastikan(update(GABUNG + "SET s.status_pesanan = ? "
                        + "WHERE s.id_pesanan = ? AND b.metode_pembayaran = ? AND s.status_pesanan = ?",
                Pesanan.Status.DISIAPKAN.getLabel(), idPesanan, COD, Pesanan.Status.MENUNGGU.getLabel()),
                "Hanya pesanan COD yang baru masuk yang bisa disiapkan dari sini.");
    }

    public void tolakPembayaran(int idPesanan) throws SQLException {
        pastikan(update("UPDATE pembayaran SET status_pembayaran = ? "
                        + "WHERE id_pesanan = ? AND status_pembayaran = ? AND metode_pembayaran <> ?",
                Pembayaran.DITOLAK, idPesanan, Pembayaran.BELUM, COD),
                "Tidak bisa ditolak: sudah diproses, atau ini pesanan COD.");
    }

    /** Pelanggan mengulang pembayaran yang ditolak. */
    public void bayarUlang(int idPesanan, MetodePembayaran metode) throws SQLException {
        pastikan(update("UPDATE pembayaran SET metode_pembayaran = ?, status_pembayaran = ? "
                        + "WHERE id_pesanan = ? AND status_pembayaran = ?",
                metode.getNama(), Pembayaran.BELUM, idPesanan, Pembayaran.DITOLAK), "Pembayaran tidak bisa diulang.");
    }

    public void ubahStatus(int idPesanan, Pesanan.Status dari, Pesanan.Status ke) throws SQLException {
        if (ke == Pesanan.Status.SELESAI) {
            pastikan(update(GABUNG + "SET s.status_pesanan = ? "
                            + "WHERE s.id_pesanan = ? AND s.status_pesanan = ? AND b.status_pembayaran = ?",
                    ke.getLabel(), idPesanan, dari.getLabel(), Pembayaran.TERKONFIRMASI),
                    "Belum bisa diselesaikan: pembayaran belum dikonfirmasi Admin.");
            return;
        }
        pastikan(update("UPDATE pesanan SET status_pesanan = ? WHERE id_pesanan = ? AND status_pesanan = ?",
                ke.getLabel(), idPesanan, dari.getLabel()), "Status pesanan sudah berubah, muat ulang halaman.");
    }

    private void pastikan(int barisBerubah, String pesanGagal) {
        if (barisBerubah == 0) {
            throw new IllegalStateException(pesanGagal);
        }
    }

    /** Total penjualan = pesanan yang pembayarannya sudah terkonfirmasi. */
    public Map<LocalDate, Double> penjualanPerHari(LocalDate dari, LocalDate sampai) throws SQLException {
        Map<LocalDate, Double> hasil = new LinkedHashMap<>();
        for (LocalDate t = dari; !t.isAfter(sampai); t = t.plusDays(1)) {
            hasil.put(t, 0.0);
        }
        query("SELECT DATE(s.tanggal_pesanan), SUM(s.total_harga) FROM pesanan s "
                        + "JOIN pembayaran b ON b.id_pesanan = s.id_pesanan "
                        + "WHERE b.status_pembayaran = ? AND DATE(s.tanggal_pesanan) BETWEEN ? AND ? "
                        + "GROUP BY DATE(s.tanggal_pesanan)",
                rs -> hasil.put(rs.getObject(1, LocalDate.class), rs.getDouble(2)),
                Pembayaran.TERKONFIRMASI, dari, sampai);
        return hasil;
    }
}
