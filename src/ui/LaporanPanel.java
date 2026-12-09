package ui;

import model.Transaksi;
import util.Analisis;
import util.BisaDifilter;
import util.Ekspor;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.List;

// extends (inheritance) + implements 2 interface sekaligus
public class LaporanPanel extends HalamanPanel implements Ekspor, BisaDifilter {
    private final JComboBox<String> cbBulan = Tema.combo(new String[]{"Semua"});
    private final DefaultTableModel model = modelTabel("Tanggal", "Jenis", "Kategori", "Keterangan", "Jumlah");
    private final JLabel lblMasuk = Tema.label("-", Tema.mono(Font.BOLD, 20), Tema.HIJAU);
    private final JLabel lblKeluar = Tema.label("-", Tema.mono(Font.BOLD, 20), Tema.MERAH);
    private final JLabel lblSelisih = Tema.label("-", Tema.mono(Font.BOLD, 20), Tema.CYAN);
    private List<Transaksi> data = new ArrayList<>();
    private List<Transaksi> tampilanSaatIni = new ArrayList<>();
    private boolean updating = false;

    public LaporanPanel() {
        setLayout(new BorderLayout(0, 14));
        add(judul("Laporan", "rekap per bulan + ekspor CSV"), BorderLayout.NORTH);

        // --- toolbar
        JButton btnEkspor = Tema.tombol("Ekspor CSV", Tema.HIJAU, true);
        btnEkspor.addActionListener(e -> aksiEkspor());
        cbBulan.setPreferredSize(new Dimension(160, 34));
        JPanel kiri = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        kiri.setOpaque(false);
        kiri.add(Tema.label("periode:", Tema.mono(Font.PLAIN, 12), Tema.TEKS_REDUP));
        kiri.add(cbBulan);
        Tema.Kartu toolbar = new Tema.Kartu(new BorderLayout());
        toolbar.setBorder(BorderFactory.createEmptyBorder(10, 16, 10, 16));
        toolbar.add(kiri, BorderLayout.WEST);
        toolbar.add(btnEkspor, BorderLayout.EAST);

        // --- tabel
        Tema.Kartu kTabel = new Tema.Kartu(new BorderLayout(0, 10));
        kTabel.add(judulKartu("data_laporan"), BorderLayout.NORTH);
        kTabel.add(Tema.tabel(new JTable(model)), BorderLayout.CENTER);

        // --- ringkasan
        JPanel ringkas = new JPanel(new GridLayout(1, 3, 14, 0));
        ringkas.setOpaque(false);
        ringkas.add(chip("Pemasukan", lblMasuk, Tema.HIJAU));
        ringkas.add(chip("Pengeluaran", lblKeluar, Tema.MERAH));
        ringkas.add(chip("Selisih", lblSelisih, Tema.CYAN));

        JPanel isi = new JPanel(new BorderLayout(0, 14));
        isi.setOpaque(false);
        isi.add(toolbar, BorderLayout.NORTH);
        isi.add(kTabel, BorderLayout.CENTER);
        isi.add(ringkas, BorderLayout.SOUTH);
        add(isi, BorderLayout.CENTER);

        cbBulan.addActionListener(e -> { if (!updating) tampil(); });
    }

    private JPanel chip(String judul, JLabel nilai, Color warna) {
        Tema.Kartu k = new Tema.Kartu(new BorderLayout(0, 2), warna);
        k.setBorder(BorderFactory.createEmptyBorder(12, 18, 10, 18));
        k.add(Tema.label(judul.toUpperCase(), Tema.mono(Font.BOLD, 11), Tema.TEKS_REDUP), BorderLayout.NORTH);
        k.add(nilai, BorderLayout.CENTER);
        return k;
    }

    @Override
    public void refresh() {
        try {
            muat(dao.semua());
        } catch (Exception ex) {
            error("Gagal memuat data: " + ex.getMessage());
        }
    }

    public void muat(List<Transaksi> baru) {
        data = baru;
        Set<String> bulan = new TreeSet<>(Comparator.reverseOrder());   // TreeSet: terurut, tanpa duplikat
        for (Transaksi t : data) bulan.add(t.getTanggal().toString().substring(0, 7));
        Object pilih = cbBulan.getSelectedItem();
        updating = true;
        cbBulan.removeAllItems();
        cbBulan.addItem("Semua");
        bulan.forEach(cbBulan::addItem);
        if (pilih != null) cbBulan.setSelectedItem(pilih);
        updating = false;
        tampil();
    }

    @Override
    public void filter(String bulan) { cbBulan.setSelectedItem(bulan); }

    private void tampil() {
        String b = (String) cbBulan.getSelectedItem();
        tampilanSaatIni = new ArrayList<>(data);
        Iterator<Transaksi> it = tampilanSaatIni.iterator();   // hapus data di luar bulan lewat Iterator
        while (it.hasNext()) {
            Transaksi t = it.next();
            if (b != null && !b.equals("Semua") && !t.getTanggal().toString().startsWith(b)) it.remove();
        }
        model.setRowCount(0);
        for (Transaksi t : tampilanSaatIni)
            model.addRow(new Object[]{t.getTanggal(), t.getJenis(), t.getKategori(),
                    t.getKeterangan(), RUPIAH.format(t.getJumlah())});
        double masuk = Analisis.total(tampilanSaatIni, true), keluar = Analisis.total(tampilanSaatIni, false);
        lblMasuk.setText(RUPIAH.format(masuk));
        lblKeluar.setText(RUPIAH.format(keluar));
        lblSelisih.setText(RUPIAH.format(masuk - keluar));
    }

    private void aksiEkspor() {
        JFileChooser fc = new JFileChooser();
        fc.setSelectedFile(new File("laporan-" + cbBulan.getSelectedItem() + ".csv"));
        if (fc.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) return;
        try {
            eksporCsv(fc.getSelectedFile());
            JOptionPane.showMessageDialog(this, "Laporan tersimpan di:\n" + fc.getSelectedFile().getAbsolutePath());
        } catch (IOException ex) {
            error("Gagal menyimpan: " + ex.getMessage());
        }
    }

    @Override
    public void eksporCsv(File tujuan) throws IOException {
        try (PrintWriter out = new PrintWriter(new OutputStreamWriter(new FileOutputStream(tujuan), StandardCharsets.UTF_8))) {
            out.println("tanggal,jenis,kategori,keterangan,jumlah");
            for (Transaksi t : tampilanSaatIni) {
                out.println(t.getTanggal() + "," + t.getJenis() + "," + t.getKategori() + ",\""
                        + t.getKeterangan().replace("\"", "\"\"") + "\"," + (long) t.getJumlah());
            }
        }
    }
}
