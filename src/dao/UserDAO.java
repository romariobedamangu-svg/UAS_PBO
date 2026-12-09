package dao;

import config.Koneksi;
import model.User;

import java.security.MessageDigest;
import java.sql.*;

public class UserDAO {

    public static String hash(String teks) {
        try {
            byte[] b = MessageDigest.getInstance("SHA-256").digest(teks.getBytes("UTF-8"));
            StringBuilder sb = new StringBuilder();
            for (byte x : b) sb.append(String.format("%02x", x));
            return sb.toString();
        } catch (Exception e) { throw new RuntimeException(e); }
    }

    public User login(String username, String password) throws SQLException {
        String sql = "SELECT id, username, nama FROM users WHERE username=? AND password=?";
        try (Connection c = Koneksi.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, username);
            ps.setString(2, hash(password));
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return new User(rs.getInt(1), rs.getString(2), rs.getString(3));
            }
        }
        return null;
    }

    public void daftar(String username, String nama, String password) throws SQLException {
        String sql = "INSERT INTO users (username, password, nama) VALUES (?,?,?)";
        try (Connection c = Koneksi.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, username);
            ps.setString(2, hash(password));
            ps.setString(3, nama);
            ps.executeUpdate();
        }
    }

    public void ubahNama(int id, String nama) throws SQLException {
        try (Connection c = Koneksi.getConnection();
             PreparedStatement ps = c.prepareStatement("UPDATE users SET nama=? WHERE id=?")) {
            ps.setString(1, nama);
            ps.setInt(2, id);
            ps.executeUpdate();
        }
    }

    public boolean ubahPassword(int id, String lama, String baru) throws SQLException {
        try (Connection c = Koneksi.getConnection();
             PreparedStatement ps = c.prepareStatement("UPDATE users SET password=? WHERE id=? AND password=?")) {
            ps.setString(1, hash(baru));
            ps.setInt(2, id);
            ps.setString(3, hash(lama));
            return ps.executeUpdate() > 0;
        }
    }
}
