package ui;

import dao.TransaksiDAO;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.text.NumberFormat;

// Kelas induk semua halaman (inheritance + abstract method)
public abstract class HalamanPanel extends JPanel {
    protected static final NumberFormat RUPIAH = Tema.RUPIAH;
    protected final TransaksiDAO dao = new TransaksiDAO();

    protected HalamanPanel() {
        setOpaque(false);
        setBorder(BorderFactory.createEmptyBorder(18, 24, 18, 24));
    }

    public abstract void refresh();   // dipanggil setiap halaman dibuka

    protected void error(String pesan) {
        JOptionPane.showMessageDialog(this, pesan, "Error", JOptionPane.ERROR_MESSAGE);
    }

    protected static DefaultTableModel modelTabel(String... kolom) {
        return new DefaultTableModel(kolom, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
    }

    // Judul halaman: teks besar + subjudul gaya komentar kode
    protected static JComponent judul(String teks, String sub) {
        JPanel p = new JPanel();
        p.setOpaque(false);
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        JLabel a = Tema.label(teks, Tema.ui(Font.BOLD, 26), Tema.TEKS);
        JLabel b = Tema.label("// " + sub, Tema.mono(Font.PLAIN, 12), Tema.TEKS_REDUP);
        b.setBorder(BorderFactory.createEmptyBorder(2, 1, 0, 0));
        p.add(a);
        p.add(b);
        return p;
    }

    // Satu kolom form: label kecil bergaya mono di atas komponen input
    protected static JComponent kolom(String label, JComponent isi) {
        JPanel p = new JPanel(new BorderLayout(0, 5));
        p.setOpaque(false);
        p.add(Tema.label(label.toUpperCase(), Tema.mono(Font.BOLD, 11), Tema.TEKS_REDUP), BorderLayout.NORTH);
        p.add(isi, BorderLayout.CENTER);
        return p;
    }

    protected static JLabel judulKartu(String teks) {
        return Tema.label("> " + teks, Tema.mono(Font.BOLD, 12), Tema.CYAN);
    }
}
