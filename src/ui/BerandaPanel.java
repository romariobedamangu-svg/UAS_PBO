package ui;

import config.Sesi;
import model.Transaksi;
import util.Analisis;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;
import java.util.Map;

public class BerandaPanel extends HalamanPanel {
    private final JLabel sapa = Tema.label(" ", Tema.ui(Font.BOLD, 26), Tema.TEKS);
    private final JLabel lblSaldo = new JLabel("-"), lblMasuk = new JLabel("-"), lblKeluar = new JLabel("-");
    private final JLabel lblCelengan = Tema.label("-", Tema.ui(Font.BOLD, 22), Tema.KUNING);
    private final JLabel lblPersen = Tema.label(" ", Tema.mono(Font.PLAIN, 11), Tema.TEKS_REDUP);
    private final Tema.Progres progres = new Tema.Progres();
    private final DefaultTableModel mTerbaru = modelTabel("Tanggal", "Jenis", "Kategori", "Jumlah");
    private final GrafikBatang grafik = new GrafikBatang();

    public BerandaPanel() {
        setLayout(new BorderLayout(0, 14));

        // --- atas: sapaan + 3 kartu statistik
        JPanel sapaan = new JPanel();
        sapaan.setOpaque(false);
        sapaan.setLayout(new BoxLayout(sapaan, BoxLayout.Y_AXIS));
        sapaan.add(sapa);
        sapaan.add(Tema.label("ringkasan keuangan kamu hari ini", Tema.mono(Font.PLAIN, 12), Tema.TEKS_REDUP));

        JPanel kartu = new JPanel(new GridLayout(1, 3, 14, 0));
        kartu.setOpaque(false);
        kartu.add(kartuStat("Saldo", lblSaldo, Tema.CYAN, "pemasukan - pengeluaran"));
        kartu.add(kartuStat("Total Pemasukan", lblMasuk, Tema.HIJAU, "uang yang masuk"));
        kartu.add(kartuStat("Total Pengeluaran", lblKeluar, Tema.MERAH, "uang yang keluar"));

        JPanel atas = new JPanel(new BorderLayout(0, 14));
        atas.setOpaque(false);
        atas.add(sapaan, BorderLayout.NORTH);
        atas.add(kartu, BorderLayout.CENTER);
        add(atas, BorderLayout.NORTH);

        // --- tengah: tabel transaksi terakhir | celengan + grafik
        JTable tabel = new JTable(mTerbaru);
        Tema.Kartu kiri = new Tema.Kartu(new BorderLayout(0, 10));
        kiri.add(judulKartu("5_transaksi_terakhir"), BorderLayout.NORTH);
        kiri.add(Tema.tabel(tabel), BorderLayout.CENTER);

        JPanel kanan = new JPanel(new GridLayout(2, 1, 0, 14));
        kanan.setOpaque(false);
        kanan.add(kartuCelengan());
        Tema.Kartu kGrafik = new Tema.Kartu(new BorderLayout(0, 10));
        kGrafik.add(judulKartu("pengeluaran_per_kategori"), BorderLayout.NORTH);
        kGrafik.add(grafik, BorderLayout.CENTER);
        kanan.add(kGrafik);

        JPanel tengah = new JPanel(new GridBagLayout());
        tengah.setOpaque(false);
        GridBagConstraints c = new GridBagConstraints();
        c.fill = GridBagConstraints.BOTH;
        c.weighty = 1;
        c.gridx = 0; c.weightx = 0.56; c.insets = new Insets(0, 0, 0, 14);
        tengah.add(kiri, c);
        c.gridx = 1; c.weightx = 0.44; c.insets = new Insets(0, 0, 0, 0);
        tengah.add(kanan, c);
        add(tengah, BorderLayout.CENTER);
    }

    private JPanel kartuStat(String judul, JLabel nilai, Color warna, String hint) {
        Tema.Kartu k = new Tema.Kartu(new BorderLayout(0, 4), warna);
        k.add(Tema.label(judul.toUpperCase(), Tema.mono(Font.BOLD, 11), Tema.TEKS_REDUP), BorderLayout.NORTH);
        nilai.setFont(Tema.mono(Font.BOLD, 24));
        nilai.setForeground(warna);
        k.add(nilai, BorderLayout.CENTER);
        k.add(Tema.label(hint, Tema.mono(Font.PLAIN, 11), Tema.TEKS_REDUP), BorderLayout.SOUTH);
        return k;
    }

    private JPanel kartuCelengan() {
        Tema.Kartu k = new Tema.Kartu(new BorderLayout(16, 0), Tema.KUNING);
        k.add(new Gambar(Gambar.Jenis.CELENGAN, 118), BorderLayout.WEST);

        JPanel isi = new JPanel();
        isi.setOpaque(false);
        isi.setLayout(new BoxLayout(isi, BoxLayout.Y_AXIS));
        JButton btnTarget = Tema.tombol("Atur Target", Tema.KUNING, true);
        btnTarget.addActionListener(e -> aturTarget());
        JLabel judulCelengan = judulKartu("celengan");
        for (JComponent j : new JComponent[]{judulCelengan, lblCelengan, progres, lblPersen, btnTarget})
            j.setAlignmentX(LEFT_ALIGNMENT);
        progres.setMaximumSize(new Dimension(Integer.MAX_VALUE, 14));
        isi.add(judulCelengan);
        isi.add(Box.createVerticalStrut(4));
        isi.add(lblCelengan);
        isi.add(Box.createVerticalStrut(8));
        isi.add(progres);
        isi.add(Box.createVerticalStrut(6));
        isi.add(lblPersen);
        isi.add(Box.createVerticalStrut(10));
        isi.add(btnTarget);
        k.add(isi, BorderLayout.CENTER);
        return k;
    }

    private void aturTarget() {
        Object in = JOptionPane.showInputDialog(this, "Target tabungan kamu (Rp):", "Atur Target Celengan",
                JOptionPane.PLAIN_MESSAGE, null, null, String.valueOf((long) Sesi.getTarget()));
        if (in == null) return;
        String angka = in.toString().replaceAll("[^0-9]", "");
        if (angka.isEmpty() || Long.parseLong(angka) <= 0) {
            JOptionPane.showMessageDialog(this, "Masukkan angka lebih dari 0.");
            return;
        }
        Sesi.setTarget(Long.parseLong(angka));
        refresh();
    }

    @Override
    public void refresh() {
        try {
            tampilkan(dao.semua());
        } catch (Exception ex) {
            error("Gagal memuat data: " + ex.getMessage());
        }
    }

    // Menampilkan data ke layar (dipisah dari pengambilan data agar mudah diuji)
    public void tampilkan(List<Transaksi> data) {
        sapa.setText("Halo, " + Sesi.user.getNama() + "!");
        double masuk = Analisis.total(data, true), keluar = Analisis.total(data, false);
        Map<String, Double> kategori = Analisis.pengeluaranPerKategori(data);   // TreeMap

        mTerbaru.setRowCount(0);
        for (int i = 0; i < Math.min(5, data.size()); i++) {
            Transaksi t = data.get(i);
            mTerbaru.addRow(new Object[]{t.getTanggal(), t.getJenis(), t.getKategori(), RUPIAH.format(t.getJumlah())});
        }
        grafik.setData(kategori);

        double saldo = masuk - keluar;
        lblMasuk.setText(RUPIAH.format(masuk));
        lblKeluar.setText(RUPIAH.format(keluar));
        lblSaldo.setText(RUPIAH.format(saldo));

        double target = Sesi.getTarget(), tabungan = Math.max(0, saldo);
        double rasio = target > 0 ? Math.min(1, tabungan / target) : 0;
        lblCelengan.setText(RUPIAH.format(tabungan));
        progres.setNilai(rasio);
        lblPersen.setText(Math.round(rasio * 100) + "% dari target " + RUPIAH.format(target));
    }
}
