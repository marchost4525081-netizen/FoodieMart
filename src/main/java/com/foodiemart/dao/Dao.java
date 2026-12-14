package com.foodiemart.dao;

import java.sql.SQLException;
import java.util.List;

/** Kontrak CRUD (interface generik). */
public interface Dao<T> {
    List<T> findAll() throws SQLException;

    void simpan(T data) throws SQLException;

    void hapus(int id) throws SQLException;
}
