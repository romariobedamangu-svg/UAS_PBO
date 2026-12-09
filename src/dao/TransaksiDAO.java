package dao;

import config.Koneksi;
import config.Sesi;
import model.Transaksi;

import java.sql.*;
import java.util.*;

// Semua query dibatasi untuk user yang sedang login (Sesi.user)
public class TransaksiDAO implements Repository<Transaksi> {

    private void isi(PreparedStatement ps, Transaksi t) throws SQLException {
        ps.setDate(1, java.sql.Date.valueOf(t.getTanggal()));
        ps.setString(2, t.getJenis());
        ps.setString(3, t.getKategori());
        ps.setString(4, t.getKeterangan());
        ps.setDouble(5, t.getJumlah());
    }

    @Override
    public void tambah(Transaksi t) throws SQLException {
        String sql = "INSERT INTO transaksi (tanggal, jenis, kategori, keterangan, jumlah, user_id) VALUES (?,?,?,?,?,?)";
        try (Connection c = Koneksi.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            isi(ps, t);
            ps.setInt(6, Sesi.user.getId());
            ps.executeUpdate();
        }
    }

    @Override
    public void ubah(Transaksi t) throws SQLException {
        String sql = "UPDATE transaksi SET tanggal=?, jenis=?, kategori=?, keterangan=?, jumlah=? WHERE id=? AND user_id=?";
        try (Connection c = Koneksi.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            isi(ps, t);
            ps.setInt(6, t.getId());
            ps.setInt(7, Sesi.user.getId());
            ps.executeUpdate();
        }
    }

    @Override
    public void hapus(int id) throws SQLException {
        try (Connection c = Koneksi.getConnection();
             PreparedStatement ps = c.prepareStatement("DELETE FROM transaksi WHERE id=? AND user_id=?")) {
            ps.setInt(1, id);
            ps.setInt(2, Sesi.user.getId());
            ps.executeUpdate();
        }
    }

    @Override
    public List<Transaksi> semua() throws SQLException {
        List<Transaksi> list = new ArrayList<>();
        String sql = "SELECT * FROM transaksi WHERE user_id=? ORDER BY tanggal DESC, id DESC";
        try (Connection c = Koneksi.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, Sesi.user.getId());
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new Transaksi(rs.getInt("id"), rs.getDate("tanggal").toLocalDate(),
                            rs.getString("jenis"), rs.getString("kategori"),
                            rs.getString("keterangan"), rs.getDouble("jumlah")));
                }
            }
        }
        return list;
    }
}
