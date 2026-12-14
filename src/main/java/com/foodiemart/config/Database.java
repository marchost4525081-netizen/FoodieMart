package com.foodiemart.config;

import java.io.IOException;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/** Satu pintu untuk koneksi JDBC. Pengaturannya dibaca dari file db.properties. */
public final class Database {
    private static final Properties PROP = new Properties();

    static {
        Path file = Path.of("db.properties");
        if (Files.exists(file)) {
            try (Reader reader = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
                PROP.load(reader);
            } catch (IOException e) {
                System.err.println("db.properties tidak bisa dibaca: " + e.getMessage());
            }
        }
    }

    private Database() {
    }

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(
                PROP.getProperty("db.url", "jdbc:mysql://localhost:3306/foodiemart"),
                PROP.getProperty("db.user", "root"),
                PROP.getProperty("db.password", ""));
    }
}
