package ui;

import model.Transaksi;
import util.Analisis;

import javax.swing.*;
import java.awt.*;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.List;

// Halaman "Asisten Robot": menganalisis transaksi memakai berbagai Collection (materi pertemuan 9)
public class RobotPanel extends HalamanPanel {
    private final JTextArea gelembung = area(Tema.ui(Font.PLAIN, 14), Tema.TEKS);
    private final JTextArea hasil = area(Tema.mono(Font.PLAIN, 12), Tema.HIJAU);
    private final JTextArea riwayat = area(Tema.mono(Font.PLAIN, 12), Tema.TEKS_REDUP);
    private final LinkedList<String> log = new LinkedList<>();   // LinkedList: riwayat obrolan, terbaru di depan
    private String pesanTerakhir = "";

    public RobotPanel() {
        setLayout(new BorderLayout(0, 14));
        add(judul("Asisten Robot", "robo menganalisis catatan keuanganmu"), BorderLayout.NORTH);

        // --- kiri: robot + gelembung ucapan
        Tema.Kartu kiri = new Tema.Kartu(new BorderLayout(0, 12), Tema.UNGU);
        kiri.add(judulKartu("robo.exe"), BorderLayout.NORTH);
        kiri.add(new Gambar(Gambar.Jenis.ROBOT, 230), BorderLayout.CENTER);
        Tema.Kartu bicara = new Tema.Kartu(new BorderLayout());
        bicara.setBorder(BorderFactory.createEmptyBorder(10, 14, 10, 14));
        bicara.add(gelembung, BorderLayout.CENTER);
        JButton btnUlang = Tema.tombol("Analisis Ulang", Tema.UNGU);
        btnUlang.addActionListener(e -> refresh());
        JPanel bawah = new JPanel(new BorderLayout(0, 10));
        bawah.setOpaque(false);
        bawah.add(bicara, BorderLayout.CENTER);
        bawah.add(btnUlang, BorderLayout.SOUTH);
        kiri.add(bawah, BorderLayout.SOUTH);

        // --- kanan: hasil analisis + riwayat
        Tema.Kartu kAnalisis = new Tema.Kartu(new BorderLayout(0, 8), Tema.HIJAU);
        kAnalisis.add(judulKartu("analisis_cepat"), BorderLayout.NORTH);
        kAnalisis.add(hasil, BorderLayout.CENTER);
        Tema.Kartu kRiwayat = new Tema.Kartu(new BorderLayout(0, 8));
        kRiwayat.add(judulKartu("riwayat_obrolan"), BorderLayout.NORTH);
        kRiwayat.add(riwayat, BorderLayout.CENTER);
        JPanel kanan = new JPanel(new GridLayout(2, 1, 0, 14));
        kanan.setOpaque(false);
        kanan.add(kAnalisis);
        kanan.add(kRiwayat);

        JPanel tengah = new JPanel(new GridBagLayout());
        tengah.setOpaque(false);
        GridBagConstraints c = new GridBagConstraints();
        c.fill = GridBagConstraints.BOTH;
        c.weighty = 1;
        c.gridx = 0; c.weightx = 0.38; c.insets = new Insets(0, 0, 0, 14);
        tengah.add(kiri, c);
        c.gridx = 1; c.weightx = 0.62; c.insets = new Insets(0, 0, 0, 0);
        tengah.add(kanan, c);
        add(tengah, BorderLayout.CENTER);
    }

    private static JTextArea area(Font font, Color warna) {
        JTextArea a = new JTextArea();
        a.setEditable(false);
        a.setOpaque(false);
        a.setLineWrap(true);
        a.setWrapStyleWord(true);
        a.setFont(font);
        a.setForeground(warna);
        return a;
    }

    @Override
    public void refresh() {
        try {
            muat(dao.semua());
        } catch (Exception ex) {
            error("Gagal memuat data: " + ex.getMessage());
        }
    }

    public void muat(List<Transaksi> data) {
        double masuk = Analisis.total(data, true), keluar = Analisis.total(data, false);
        Map<String, Double> perKategori = Analisis.pengeluaranPerKategori(data);      // TreeMap
        Map<String, Integer> frekuensi = Analisis.frekuensiKategori(data);             // HashMap
        Map.Entry<String, Double> boros = Analisis.maks(perKategori);                  // Collections.max
        Map.Entry<String, Double> hemat = Analisis.min(perKategori);                   // Collections.min
        Map.Entry<String, Integer> sering = Analisis.maks(frekuensi);
        double rasio = masuk > 0 ? (masuk - keluar) / masuk * 100 : 0;

        // --- teks analisis bergaya output terminal
        StringBuilder sb = new StringBuilder("$ robo --analisis\n");
        sb.append(String.format("%-18s= %s%n", "saldo_bersih", RUPIAH.format(masuk - keluar)));
        sb.append(String.format("%-18s= %d%%%n", "rasio_tabungan", Math.round(rasio)));
        sb.append(String.format("%-18s= %s%n", "pos_terboros", boros == null ? "-" : boros.getKey() + " (" + RUPIAH.format(boros.getValue()) + ", " + Analisis.hitung(data, boros.getKey()) + " transaksi)"));
        sb.append(String.format("%-18s= %s%n", "pos_terhemat", hemat == null ? "-" : hemat.getKey() + " (" + RUPIAH.format(hemat.getValue()) + ")"));
        sb.append(String.format("%-18s= %s%n", "paling_sering", sering == null ? "-" : sering.getKey() + " (" + sering.getValue() + "x)"));
        sb.append(String.format("%-18s= %d hari%n", "hari_tercatat", Analisis.hariUnik(data).size()));   // HashSet
        sb.append(String.format("%-18s= %s%n", "kategori_terbaru", Analisis.kategoriUrut(data)));         // LinkedHashSet
        sb.append("top3_pengeluaran:\n");
        int no = 1;
        for (Transaksi t : Analisis.pengeluaranTerbesar(data, 3))                                          // ArrayList + sort
            sb.append(String.format("  %d. %s  %s (%s)%n", no++, RUPIAH.format(t.getJumlah()), t.getKategori(), t.getTanggal()));
        if (no == 1) sb.append("  (belum ada pengeluaran)\n");
        hasil.setText(sb.toString());

        // --- ucapan robot
        String pesan;
        if (data.isEmpty())
            pesan = "Halo! Aku Robot. Catat transaksi pertamamu, nanti aku bantu menganalisisnya.";
        else if (keluar > masuk)
            pesan = "Awas! Pengeluaranmu lebih besar dari pemasukan. Coba kurangi pos " + (boros == null ? "-" : boros.getKey()) + ".";
        else if (rasio >= 30)
            pesan = "Keren! Kamu menyisihkan " + Math.round(rasio) + "% dari pemasukan. Pertahankan dan isi celenganmu!";
        else
            pesan = "Kamu menyisihkan " + Math.round(rasio) + "% pemasukan. Targetkan minimal 30% ya. Pos terboros: " + (boros == null ? "-" : boros.getKey()) + ".";
        gelembung.setText(pesan);

        if (!pesan.equals(pesanTerakhir)) {
            log.addFirst(LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm")) + "  " + pesan);
            while (log.size() > 5) log.removeLast();
            pesanTerakhir = pesan;
        }
        StringBuilder r = new StringBuilder();
        for (String baris : log) r.append("> ").append(baris).append("\n");
        riwayat.setText(r.toString());
    }
}
