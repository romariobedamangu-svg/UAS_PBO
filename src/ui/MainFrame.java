package ui;

import config.Koneksi;
import config.Sesi;

import javax.swing.Timer;
import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

public class MainFrame extends JFrame {
    private final CardLayout card = new CardLayout();
    private final JPanel isi = new JPanel(card);
    // LinkedHashMap: urutan menu mengikuti urutan dimasukkan
    private final Map<String, HalamanPanel> halaman = new LinkedHashMap<>();
    private final Map<String, MenuButton> menu = new LinkedHashMap<>();
    private final JLabel lblJalur = Tema.label(" ", Tema.mono(Font.BOLD, 13), Tema.CYAN);
    private final JLabel lblJam = Tema.label(" ", Tema.mono(Font.PLAIN, 12), Tema.TEKS_REDUP);
    private final DateTimeFormatter format = DateTimeFormatter.ofPattern("EEE, dd MMM yyyy  |  HH:mm:ss",
            Locale.forLanguageTag("id-ID"));

    public MainFrame() {
        super("Keuangan Anak Kost - " + Sesi.user.getNama());
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1200, 760);
        setMinimumSize(new Dimension(1020, 660));
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        halaman.put("Beranda", new BerandaPanel());
        halaman.put("Transaksi", new TransaksiPanel());
        halaman.put("Laporan", new LaporanPanel());
        halaman.put("Asisten Robot", new RobotPanel());
        halaman.put("Profil", new ProfilPanel());

        // --- sidebar
        JPanel daftarMenu = new JPanel();
        daftarMenu.setOpaque(false);
        daftarMenu.setLayout(new BoxLayout(daftarMenu, BoxLayout.Y_AXIS));
        int no = 1;
        for (Map.Entry<String, HalamanPanel> h : halaman.entrySet()) {
            isi.add(h.getValue(), h.getKey());
            MenuButton b = new MenuButton(String.format("%02d", no++), h.getKey());
            b.addActionListener(e -> tampil(h.getKey()));
            menu.put(h.getKey(), b);
            daftarMenu.add(b);
            daftarMenu.add(Box.createVerticalStrut(6));
        }

        JPanel logo = new JPanel(new BorderLayout(10, 0));
        logo.setOpaque(false);
        logo.add(new Gambar(Gambar.Jenis.ROBOT, 50), BorderLayout.WEST);
        JPanel teksLogo = new JPanel(new GridLayout(2, 1));
        teksLogo.setOpaque(false);
        teksLogo.add(Tema.label("FinTrack", Tema.ui(Font.BOLD, 18), Tema.TEKS));
        teksLogo.add(Tema.label("anak_kost.exe", Tema.mono(Font.PLAIN, 11), Tema.CYAN));
        logo.add(teksLogo, BorderLayout.CENTER);
        logo.setBorder(BorderFactory.createEmptyBorder(0, 4, 18, 0));

        Tema.Avatar avatar = new Tema.Avatar(36);
        avatar.setNama(Sesi.user.getNama());
        JPanel namaUser = new JPanel(new GridLayout(2, 1));
        namaUser.setOpaque(false);
        namaUser.add(Tema.label(Sesi.user.getNama(), Tema.ui(Font.BOLD, 13), Tema.TEKS));
        namaUser.add(Tema.label("@" + Sesi.user.getUsername(), Tema.mono(Font.PLAIN, 11), Tema.TEKS_REDUP));
        JPanel chip = new JPanel(new BorderLayout(10, 0));
        chip.setOpaque(false);
        chip.add(avatar, BorderLayout.WEST);
        chip.add(namaUser, BorderLayout.CENTER);
        chip.setBorder(BorderFactory.createEmptyBorder(0, 2, 12, 0));

        JButton btnLogout = Tema.tombol("Logout", Tema.MERAH, true);
        btnLogout.addActionListener(e -> logout());
        JPanel bawah = new JPanel(new BorderLayout());
        bawah.setOpaque(false);
        bawah.add(chip, BorderLayout.NORTH);
        bawah.add(btnLogout, BorderLayout.SOUTH);

        JPanel samping = new JPanel(new BorderLayout());
        samping.setBackground(Tema.PANEL);
        samping.setPreferredSize(new Dimension(236, 0));
        samping.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 0, 1, Tema.GARIS),
                BorderFactory.createEmptyBorder(20, 16, 18, 16)));
        samping.add(logo, BorderLayout.NORTH);
        samping.add(daftarMenu, BorderLayout.CENTER);
        samping.add(bawah, BorderLayout.SOUTH);

        // --- header atas: jalur ala terminal + jam
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(Tema.BG);
        header.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, Tema.GARIS),
                BorderFactory.createEmptyBorder(12, 24, 12, 24)));
        header.add(lblJalur, BorderLayout.WEST);
        header.add(lblJam, BorderLayout.EAST);

        isi.setBackground(Tema.BG);
        JPanel kanan = new JPanel(new BorderLayout());
        kanan.setBackground(Tema.BG);
        kanan.add(header, BorderLayout.NORTH);
        kanan.add(isi, BorderLayout.CENTER);

        add(samping, BorderLayout.WEST);
        add(kanan, BorderLayout.CENTER);

        Timer jam = new Timer(1000, e -> lblJam.setText(LocalDateTime.now().format(format)));
        jam.setInitialDelay(0);
        jam.start();
        tampil("Beranda");
    }

    public void tampil(String nama) {
        halaman.get(nama).refresh();
        card.show(isi, nama);
        for (Map.Entry<String, MenuButton> m : menu.entrySet()) m.getValue().setAktif(m.getKey().equals(nama));
        lblJalur.setText("~/" + Sesi.user.getUsername() + "/" + nama.toLowerCase().replace(' ', '_') + " $");
    }

    private void logout() {
        if (JOptionPane.showConfirmDialog(this, "Yakin ingin logout?", "Logout",
                JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) return;
        Sesi.user = null;
        dispose();
        new LoginFrame().setVisible(true);
    }

    public static void main(String[] args) {
        Tema.pasang();
        new Thread(Koneksi::tesKoneksi).start();
        SwingUtilities.invokeLater(() -> new LoginFrame().setVisible(true));
    }

    // ---------- tombol menu sidebar
    static class MenuButton extends JButton {
        private final String nomor;
        private boolean aktif, hover;

        MenuButton(String nomor, String label) {
            super(label);
            this.nomor = nomor;
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setOpaque(false);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setAlignmentX(LEFT_ALIGNMENT);
            setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
            setPreferredSize(new Dimension(200, 44));
            addMouseListener(new MouseAdapter() {
                @Override public void mouseEntered(MouseEvent e) { hover = true; repaint(); }
                @Override public void mouseExited(MouseEvent e)  { hover = false; repaint(); }
            });
        }

        void setAktif(boolean a) { aktif = a; repaint(); }

        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2 = Tema.halus(g);
            int w = getWidth(), h = getHeight();
            if (aktif) {
                g2.setColor(Tema.alpha(Tema.CYAN, 30));
                g2.fillRoundRect(0, 0, w, h, 12, 12);
                g2.setColor(Tema.CYAN);
                g2.fillRoundRect(0, 9, 3, h - 18, 3, 3);
            } else if (hover) {
                g2.setColor(new Color(255, 255, 255, 14));
                g2.fillRoundRect(0, 0, w, h, 12, 12);
            }
            g2.setFont(Tema.mono(Font.BOLD, 12));
            g2.setColor(aktif ? Tema.CYAN : Tema.TEKS_REDUP);
            int base = (h + g2.getFontMetrics().getAscent() - g2.getFontMetrics().getDescent()) / 2;
            g2.drawString(nomor, 16, base);
            g2.setFont(Tema.ui(aktif ? Font.BOLD : Font.PLAIN, 14));
            g2.setColor(aktif ? Color.WHITE : Tema.TEKS);
            g2.drawString(getText(), 46, (h + g2.getFontMetrics().getAscent() - g2.getFontMetrics().getDescent()) / 2);
            g2.dispose();
        }
    }
}
