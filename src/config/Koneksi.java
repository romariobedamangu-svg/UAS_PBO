package config;

import java.sql.*;

public class Koneksi {
    private static final String URL  = "jdbc:mysql://localhost:3306/db_sekolah";
    private static final String USER = "root";
    private static final String PASS = "";

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASS);
    }

    // Tes koneksi saat aplikasi mulai (hasilnya tampil di console)
    public static void tesKoneksi() {
        try (Connection c = getConnection()) {
            System.out.println("[OK] Koneksi ke MySQL berhasil! " + c.getCatalog());
        } catch (SQLException e) {
            System.err.println("[GAGAL] Koneksi gagal: " + e.getMessage());
        }
    }
}
