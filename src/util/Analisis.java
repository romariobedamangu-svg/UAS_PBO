package util;

import model.Transaksi;

import java.util.*;

// Kumpulan analisis data keuangan. Dipakai oleh Asisten Robot.
// Sengaja memakai berbagai Collection dari materi pertemuan 9.
public final class Analisis {
    private Analisis() {}

    public static double total(List<Transaksi> data, boolean pemasukan) {
        double hasil = 0;
        for (Transaksi t : data) if (t.isPemasukan() == pemasukan) hasil += t.getJumlah();
        return hasil;
    }

    // TreeMap: kategori otomatis terurut A-Z
    public static Map<String, Double> pengeluaranPerKategori(List<Transaksi> data) {
        Map<String, Double> peta = new TreeMap<>();
        for (Transaksi t : data) if (!t.isPemasukan()) peta.merge(t.getKategori(), t.getJumlah(), Double::sum);
        return peta;
    }

    // HashMap: hitung berapa kali tiap kategori muncul
    public static Map<String, Integer> frekuensiKategori(List<Transaksi> data) {
        Map<String, Integer> peta = new HashMap<>();
        for (Transaksi t : data) peta.merge(t.getKategori(), 1, Integer::sum);
        return peta;
    }

    // LinkedHashSet: kategori unik, urutan sesuai kemunculan (data terbaru lebih dulu)
    public static Set<String> kategoriUrut(List<Transaksi> data) {
        Set<String> hasil = new LinkedHashSet<>();
        for (Transaksi t : data) hasil.add(t.getKategori());
        return hasil;
    }

    // HashSet: tanggal unik = berapa hari berbeda yang tercatat
    public static Set<String> hariUnik(List<Transaksi> data) {
        Set<String> hasil = new HashSet<>();
        for (Transaksi t : data) hasil.add(t.getTanggal().toString());
        return hasil;
    }

    // ArrayList + Collections.sort: pengeluaran terbesar
    public static List<Transaksi> pengeluaranTerbesar(List<Transaksi> data, int n) {
        List<Transaksi> hasil = new ArrayList<>();
        for (Transaksi t : data) if (!t.isPemasukan()) hasil.add(t);
        Collections.sort(hasil, Comparator.comparingDouble(Transaksi::getJumlah).reversed());
        return new ArrayList<>(hasil.subList(0, Math.min(n, hasil.size())));
    }

    // Collections.frequency: berapa kali sebuah kategori muncul di daftar transaksi
    public static int hitung(List<Transaksi> data, String kategori) {
        List<String> semua = new ArrayList<>();
        for (Transaksi t : data) semua.add(t.getKategori());
        return Collections.frequency(semua, kategori);
    }

    // Collections.max / Collections.min pada entry Map (null jika map kosong)
    public static <K, V extends Comparable<V>> Map.Entry<K, V> maks(Map<K, V> peta) {
        return peta.isEmpty() ? null : Collections.max(peta.entrySet(), Map.Entry.comparingByValue());
    }

    public static <K, V extends Comparable<V>> Map.Entry<K, V> min(Map<K, V> peta) {
        return peta.isEmpty() ? null : Collections.min(peta.entrySet(), Map.Entry.comparingByValue());
    }
}
