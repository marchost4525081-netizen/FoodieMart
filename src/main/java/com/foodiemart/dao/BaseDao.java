package com.foodiemart.dao;

import com.foodiemart.config.Database;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/** Kode JDBC yang berulang dikumpulkan di sini, DAO lain tinggal mewarisi. */
public abstract class BaseDao {

    /** Nested interface: cara mengubah satu baris hasil query menjadi objek. */
    protected interface Pemetaan<T> {
        T petakan(ResultSet rs) throws SQLException;
    }

    protected <T> List<T> query(String sql, Pemetaan<T> pemetaan, Object... parameter) throws SQLException {
        try (Connection c = Database.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            isi(ps, parameter);
            try (ResultSet rs = ps.executeQuery()) {
                List<T> hasil = new ArrayList<>();
                while (rs.next()) {
                    hasil.add(pemetaan.petakan(rs));
                }
                return hasil;
            }
        }
    }

    protected int update(String sql, Object... parameter) throws SQLException {
        try (Connection c = Database.getConnection()) {
            return update(c, sql, parameter);
        }
    }

    /** Versi ini dipakai di dalam transaksi (koneksi yang sama). */
    protected int update(Connection c, String sql, Object... parameter) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            isi(ps, parameter);
            return ps.executeUpdate();
        }
    }

    protected int insert(Connection c, String sql, Object... parameter) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            isi(ps, parameter);
            ps.executeUpdate();
            try (ResultSet kunci = ps.getGeneratedKeys()) {
                kunci.next();
                return kunci.getInt(1);
            }
        }
    }

    private void isi(PreparedStatement ps, Object[] parameter) throws SQLException {
        for (int i = 0; i < parameter.length; i++) {
            ps.setObject(i + 1, parameter[i]);
        }
    }
}
