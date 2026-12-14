package com.foodiemart.dao;

import com.foodiemart.model.Kategori;

import java.sql.SQLException;
import java.util.List;

public class KategoriDao extends BaseDao implements Dao<Kategori> {
    @Override
    public List<Kategori> findAll() throws SQLException {
        return query("SELECT * FROM kategori ORDER BY id_kategori",
                rs -> new Kategori(rs.getInt("id_kategori"), rs.getString("nama_kategori")));
    }

    @Override
    public void simpan(Kategori k) throws SQLException {
        if (k.getIdKategori() == 0) {
            update("INSERT INTO kategori (nama_kategori) VALUES (?)", k.getNamaKategori());
        } else {
            update("UPDATE kategori SET nama_kategori = ? WHERE id_kategori = ?",
                    k.getNamaKategori(), k.getIdKategori());
        }
    }

    @Override
    public void hapus(int id) throws SQLException {
        update("DELETE FROM kategori WHERE id_kategori = ?", id);
    }
}
