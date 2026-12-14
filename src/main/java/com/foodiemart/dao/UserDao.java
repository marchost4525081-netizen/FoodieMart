package com.foodiemart.dao;

import com.foodiemart.config.Database;
import com.foodiemart.model.Admin;
import com.foodiemart.model.Pelanggan;
import com.foodiemart.model.User;
import com.foodiemart.util.Password;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

public class UserDao extends BaseDao {

    /** Mengembalikan Admin atau Pelanggan sesuai role, atau null kalau salah. */
    public User login(String username, String password) throws SQLException {
        String hash = Password.hash(password);
        List<User> admin = query(
                "SELECT u.id_user, u.username, a.id_admin, a.nama_admin, a.email FROM `user` u "
                        + "JOIN admin a ON a.id_user = u.id_user "
                        + "WHERE u.username = ? AND a.password = ? AND u.role = 'Admin'",
                rs -> new Admin(rs.getInt(1), rs.getString(2), rs.getInt(3), rs.getString(4), rs.getString(5)),
                username, hash);
        if (!admin.isEmpty()) {
            return admin.get(0);
        }
        List<User> pelanggan = query(
                "SELECT u.id_user, u.username, p.* FROM `user` u JOIN pelanggan p ON p.id_user = u.id_user "
                        + "WHERE u.username = ? AND p.password = ? AND u.role = 'Pelanggan'",
                this::petakanPelanggan, username, hash);
        return pelanggan.isEmpty() ? null : pelanggan.get(0);
    }

    public boolean usernameTerpakai(String username) throws SQLException {
        return !query("SELECT 1 FROM `user` WHERE username = ?", rs -> 1, username).isEmpty();
    }

    /** Menyimpan ke tabel user dan pelanggan dalam satu transaksi. */
    public void registrasi(String username, String password, String nama, String email,
                           String telepon, String alamat) throws SQLException {
        try (Connection c = Database.getConnection()) {
            c.setAutoCommit(false);
            try {
                int idUser = insert(c, "INSERT INTO `user` (username, role) VALUES (?, 'Pelanggan')", username);
                insert(c, "INSERT INTO pelanggan (id_user, nama, email, password, telepon, alamat) "
                                + "VALUES (?, ?, ?, ?, ?, ?)",
                        idUser, nama, email, Password.hash(password), telepon, alamat);
                c.commit();
            } catch (SQLException e) {
                c.rollback();
                throw e;
            }
        }
    }

    public List<Pelanggan> semuaPelanggan() throws SQLException {
        return query("SELECT u.id_user, u.username, p.* FROM `user` u "
                + "JOIN pelanggan p ON p.id_user = u.id_user ORDER BY p.nama", this::petakanPelanggan);
    }

    public void ubahProfil(Pelanggan p) throws SQLException {
        update("UPDATE pelanggan SET nama = ?, email = ?, telepon = ?, alamat = ? WHERE id_pelanggan = ?",
                p.getNama(), p.getEmail(), p.getTelepon(), p.getAlamat(), p.getIdPelanggan());
    }

    public void ubahPassword(Pelanggan p, String passwordBaru) throws SQLException {
        update("UPDATE pelanggan SET password = ? WHERE id_pelanggan = ?",
                Password.hash(passwordBaru), p.getIdPelanggan());
    }

    private Pelanggan petakanPelanggan(ResultSet rs) throws SQLException {
        return new Pelanggan(rs.getInt("id_user"), rs.getString("username"), rs.getInt("id_pelanggan"),
                rs.getString("nama"), rs.getString("email"), rs.getString("telepon"), rs.getString("alamat"));
    }
}
