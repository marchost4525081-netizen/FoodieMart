package com.foodiemart.dao;

import com.foodiemart.model.Kategori;
import com.foodiemart.model.Produk;

import java.sql.SQLException;
import java.util.List;

public class ProdukDao extends BaseDao implements Dao<Produk> {
    @Override
    public List<Produk> findAll() throws SQLException {
        String sql = "SELECT p.*, k.nama_kategori, "
                + "(SELECT COALESCE(SUM(d.jumlah_beli), 0) FROM detail_pesanan d WHERE d.id_produk = p.id_produk) terjual "
                + "FROM produk p JOIN kategori k ON k.id_kategori = p.id_kategori ORDER BY p.id_produk";
        return query(sql, rs -> {
            Produk p = new Produk(rs.getInt("id_produk"),
                    new Kategori(rs.getInt("id_kategori"), rs.getString("nama_kategori")),
                    rs.getString("nama_produk"), rs.getString("deskripsi"),
                    rs.getDouble("harga"), rs.getString("foto"), rs.getInt("stok"));
            p.setTerjual(rs.getInt("terjual"));
            return p;
        });
    }

    @Override
    public void simpan(Produk p) throws SQLException {
        if (p.getIdProduk() == 0) {
            update("INSERT INTO produk (id_kategori, nama_produk, deskripsi, harga, foto, stok) VALUES (?,?,?,?,?,?)",
                    p.getKategori().getIdKategori(), p.getNamaProduk(), p.getDeskripsi(),
                    p.getHarga(), p.getFoto(), p.getStok());
        } else {
            update("UPDATE produk SET id_kategori=?, nama_produk=?, deskripsi=?, harga=?, foto=?, stok=? WHERE id_produk=?",
                    p.getKategori().getIdKategori(), p.getNamaProduk(), p.getDeskripsi(),
                    p.getHarga(), p.getFoto(), p.getStok(), p.getIdProduk());
        }
    }

    public void ubahStok(int idProduk, int stok) throws SQLException {
        update("UPDATE produk SET stok = ? WHERE id_produk = ?", stok, idProduk);
    }

    @Override
    public void hapus(int id) throws SQLException {
        update("DELETE FROM produk WHERE id_produk = ?", id);
    }
}
