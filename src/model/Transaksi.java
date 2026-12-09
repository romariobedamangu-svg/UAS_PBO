package model;

import java.time.LocalDate;

// MODEL: encapsulation (atribut private + getter/setter) + constructor overloading
public class Transaksi {
    private int id;
    private LocalDate tanggal;
    private String jenis;      // Pemasukan / Pengeluaran
    private String kategori;
    private String keterangan;
    private double jumlah;

    // Constructor 1: lengkap dengan id (data dari database)
    public Transaksi(int id, LocalDate tanggal, String jenis,
                     String kategori, String keterangan, double jumlah) {
        this.id = id;
        this.tanggal = tanggal;
        this.jenis = jenis;
        this.kategori = kategori;
        this.keterangan = keterangan;
        this.jumlah = jumlah;
    }

    // Constructor 2 (overloading): tanpa id, untuk data baru yang belum disimpan
    public Transaksi(LocalDate tanggal, String jenis, String kategori,
                     String keterangan, double jumlah) {
        this(0, tanggal, jenis, kategori, keterangan, jumlah);
    }

    public int getId() { return id; }
    public LocalDate getTanggal() { return tanggal; }
    public String getJenis() { return jenis; }
    public String getKategori() { return kategori; }
    public String getKeterangan() { return keterangan; }
    public double getJumlah() { return jumlah; }
    public boolean isPemasukan() { return "Pemasukan".equals(jenis); }

    public void setJumlah(double jumlah) {
        if (jumlah <= 0) throw new IllegalArgumentException("Jumlah harus lebih dari 0");
        this.jumlah = jumlah;
    }

    @Override
    public String toString() {
        return tanggal + " | " + jenis + " | " + kategori + " | " + jumlah;
    }
}
