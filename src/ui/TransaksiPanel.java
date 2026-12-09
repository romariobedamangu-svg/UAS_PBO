package ui;

import model.Transaksi;
import util.BisaDifilter;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import java.awt.*;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.regex.Pattern;

public class TransaksiPanel extends HalamanPanel implements BisaDifilter {
    private final JTextField txtTanggal = Tema.field(new JTextField(LocalDate.now().toString()));
    private final JComboBox<String> cbJenis = Tema.combo(new String[]{"Pemasukan", "Pengeluaran"});
    private final JComboBox<String> cbKategori = Tema.combo(new String[]{
            "Uang Saku", "Makan", "Bayar Kos", "Transport", "Pulsa/Internet", "Kuliah", "Hiburan", "Lainnya"});
    private final JTextField txtJumlah = Tema.field(new JTextField());
    private final JTextField txtKeterangan = Tema.field(new JTextField());
    private final JTextField txtCari = Tema.field(new JTextField());
    private final DefaultTableModel model = modelTabel("ID", "Tanggal", "Jenis", "Kategori", "Keterangan", "Jumlah");
    private final JTable tabel = new JTable(model);
    private final TableRowSorter<DefaultTableModel> sorter = new TableRowSorter<>(model);
    private int idTerpilih = -1;

    public TransaksiPanel() {
        setLayout(new BorderLayout(0, 14));
        add(judul("Transaksi", "catat pemasukan & pengeluaran (CRUD)"), BorderLayout.NORTH);

        // --- form input
        Tema.Kartu form = new Tema.Kartu(new GridBagLayout(), Tema.CYAN);
        GridBagConstraints c = new GridBagConstraints();
        c.fill = GridBagConstraints.HORIZONTAL;
        c.weightx = 1;
        c.insets = new Insets(0, 0, 10, 12);
        c.gridy = 0; c.gridx = 0; form.add(kolom("Tanggal (yyyy-MM-dd)", txtTanggal), c);
        c.gridx = 1; form.add(kolom("Jenis", cbJenis), c);
        c.gridx = 2; c.insets = new Insets(0, 0, 10, 0); form.add(kolom("Kategori", cbKategori), c);
        c.gridy = 1; c.gridx = 0; c.insets = new Insets(0, 0, 10, 12); form.add(kolom("Jumlah (Rp)", txtJumlah), c);
        c.gridx = 1; c.gridwidth = 2; c.insets = new Insets(0, 0, 10, 0); form.add(kolom("Keterangan", txtKeterangan), c);

        JButton btnTambah = Tema.tombol("Tambah", Tema.CYAN);
        JButton btnUbah = Tema.tombol("Ubah", Tema.UNGU);
        JButton btnHapus = Tema.tombol("Hapus", Tema.MERAH);
        JButton btnReset = Tema.tombol("Reset", Tema.TEKS_REDUP, true);
        JPanel tombol = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        tombol.setOpaque(false);
        tombol.add(btnReset); tombol.add(btnHapus); tombol.add(btnUbah); tombol.add(btnTambah);
        c.gridy = 2; c.gridx = 0; c.gridwidth = 3; c.insets = new Insets(0, 0, 0, 0);
        form.add(tombol, c);

        // --- tabel + kotak cari
        tabel.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabel.setRowSorter(sorter);
        txtCari.setPreferredSize(new Dimension(230, 34));
        JPanel barisAtas = new JPanel(new BorderLayout());
        barisAtas.setOpaque(false);
        barisAtas.add(judulKartu("riwayat_transaksi"), BorderLayout.WEST);
        JPanel cari = new JPanel(new BorderLayout(8, 0));
        cari.setOpaque(false);
        cari.add(Tema.label("cari:", Tema.mono(Font.PLAIN, 12), Tema.TEKS_REDUP), BorderLayout.WEST);
        cari.add(txtCari, BorderLayout.CENTER);
        barisAtas.add(cari, BorderLayout.EAST);

        Tema.Kartu kTabel = new Tema.Kartu(new BorderLayout(0, 10));
        kTabel.add(barisAtas, BorderLayout.NORTH);
        kTabel.add(Tema.tabel(tabel), BorderLayout.CENTER);

        JPanel isi = new JPanel(new BorderLayout(0, 14));
        isi.setOpaque(false);
        isi.add(form, BorderLayout.NORTH);
        isi.add(kTabel, BorderLayout.CENTER);
        add(isi, BorderLayout.CENTER);

        btnTambah.addActionListener(e -> simpan(false));
        btnUbah.addActionListener(e -> simpan(true));
        btnHapus.addActionListener(e -> hapus());
        btnReset.addActionListener(e -> reset());
        Tema.saatBerubah(txtCari, () -> filter(txtCari.getText()));
        tabel.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) isiFormDariTabel();
        });
    }

    @Override
    public void filter(String kriteria) {
        sorter.setRowFilter(kriteria == null || kriteria.isBlank() ? null
                : RowFilter.regexFilter("(?i)" + Pattern.quote(kriteria.trim())));
    }

    private void simpan(boolean ubah) {
        try {
            if (ubah && idTerpilih < 0) {
                JOptionPane.showMessageDialog(this, "Pilih data di tabel dulu.");
                return;
            }
            double jumlah = Double.parseDouble(txtJumlah.getText().trim());
            if (jumlah <= 0) throw new NumberFormatException();
            LocalDate tgl = LocalDate.parse(txtTanggal.getText().trim());
            String jenis = (String) cbJenis.getSelectedItem(), kat = (String) cbKategori.getSelectedItem();
            String ket = txtKeterangan.getText().trim();
            if (ubah) dao.ubah(new Transaksi(idTerpilih, tgl, jenis, kat, ket, jumlah));   // constructor 6 parameter
            else dao.tambah(new Transaksi(tgl, jenis, kat, ket, jumlah));                  // constructor 5 parameter (overloading)
            reset();
            refresh();
        } catch (NumberFormatException | DateTimeParseException ex) {
            JOptionPane.showMessageDialog(this, "Tanggal (yyyy-MM-dd) atau jumlah tidak valid.",
                    "Input tidak valid", JOptionPane.WARNING_MESSAGE);
        } catch (Exception ex) {
            error("Gagal: " + ex.getMessage());
        }
    }

    private void hapus() {
        if (idTerpilih < 0) {
            JOptionPane.showMessageDialog(this, "Pilih data di tabel dulu.");
            return;
        }
        if (JOptionPane.showConfirmDialog(this, "Hapus transaksi ini?", "Konfirmasi",
                JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) return;
        try {
            dao.hapus(idTerpilih);
            reset();
            refresh();
        } catch (Exception ex) {
            error("Gagal: " + ex.getMessage());
        }
    }

    private void reset() {
        idTerpilih = -1;
        txtTanggal.setText(LocalDate.now().toString());
        txtJumlah.setText("");
        txtKeterangan.setText("");
        cbJenis.setSelectedIndex(0);
        cbKategori.setSelectedIndex(0);
        tabel.clearSelection();
    }

    private void isiFormDariTabel() {
        int r = tabel.getSelectedRow();
        if (r < 0) return;
        r = tabel.convertRowIndexToModel(r);   // wajib: tabel punya sorter/filter
        idTerpilih = (int) model.getValueAt(r, 0);
        txtTanggal.setText(model.getValueAt(r, 1).toString());
        cbJenis.setSelectedItem(model.getValueAt(r, 2));
        cbKategori.setSelectedItem(model.getValueAt(r, 3));
        txtKeterangan.setText(String.valueOf(model.getValueAt(r, 4)));
        txtJumlah.setText(String.valueOf(((Double) model.getValueAt(r, 5)).longValue()));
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
        model.setRowCount(0);
        for (Transaksi t : data)
            model.addRow(new Object[]{t.getId(), t.getTanggal(), t.getJenis(),
                    t.getKategori(), t.getKeterangan(), t.getJumlah()});
    }
}
