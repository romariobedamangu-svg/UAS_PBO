package ui;

import config.Sesi;
import dao.UserDAO;
import model.User;

import javax.swing.Timer;
import javax.swing.*;
import java.awt.*;
import java.sql.SQLIntegrityConstraintViolationException;

public class LoginFrame extends JFrame {
    private final JTextField txtUser = Tema.field(new JTextField());
    private final JPasswordField txtPass = Tema.field(new JPasswordField());
    private final UserDAO dao = new UserDAO();

    public LoginFrame() {
        super("Login - Keuangan Anak Kost");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(940, 580);
        setLocationRelativeTo(null);
        setLayout(new GridLayout(1, 2));
        add(buatHero());
        add(buatForm());
    }

    // ---------- sisi kiri: ilustrasi robot + bank + celengan + teks terminal
    private JPanel buatHero() {
        Tema.Latar hero = new Tema.Latar(new BorderLayout(0, 10));
        hero.setBorder(BorderFactory.createEmptyBorder(32, 34, 28, 34));

        JPanel judul = new JPanel();
        judul.setOpaque(false);
        judul.setLayout(new BoxLayout(judul, BoxLayout.Y_AXIS));
        judul.add(Tema.label("FINTRACK.OS  //  v2.0", Tema.mono(Font.BOLD, 12), Tema.CYAN));
        judul.add(Box.createVerticalStrut(6));
        judul.add(Tema.label("Keuangan Anak Kost", Tema.ui(Font.BOLD, 32), Color.WHITE));
        judul.add(Box.createVerticalStrut(4));
        judul.add(Tema.label("Catat, pantau, dan tabung - ditemani robot asisten.", Tema.ui(Font.PLAIN, 13), Tema.TEKS_REDUP));
        hero.add(judul, BorderLayout.NORTH);

        JPanel gambar = new JPanel(new GridBagLayout());
        gambar.setOpaque(false);
        GridBagConstraints c = new GridBagConstraints();
        c.anchor = GridBagConstraints.SOUTH;
        c.insets = new Insets(0, 4, 8, 4);
        gambar.add(new Gambar(Gambar.Jenis.BANK, 112), c);
        gambar.add(new Gambar(Gambar.Jenis.ROBOT, 200), c);
        gambar.add(new Gambar(Gambar.Jenis.CELENGAN, 112), c);
        hero.add(gambar, BorderLayout.CENTER);

        hero.add(new Terminal(new String[]{
                "$ boot fintrack --mode=anak_kost",
                "> memuat modul: transaksi, laporan, robot",
                "> asisten robot siap membantu"}), BorderLayout.SOUTH);
        return hero;
    }

    // ---------- sisi kanan: form login
    private JPanel buatForm() {
        JPanel kanan = new JPanel(new GridBagLayout());
        kanan.setBackground(Tema.BG);

        JPanel isi = new JPanel();
        isi.setOpaque(false);
        isi.setLayout(new BoxLayout(isi, BoxLayout.Y_AXIS));
        isi.setPreferredSize(new Dimension(350, 400));

        JButton btnMasuk = Tema.tombol("Masuk");
        JButton btnDaftar = Tema.tombol("Daftar Akun", Tema.CYAN, true);
        for (JButton b : new JButton[]{btnMasuk, btnDaftar}) b.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        txtUser.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        txtPass.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));

        Component[] urutan = {
                Tema.label("// auth.login", Tema.mono(Font.BOLD, 12), Tema.CYAN),
                Box.createVerticalStrut(6),
                Tema.label("Selamat datang", Tema.ui(Font.BOLD, 28), Tema.TEKS),
                Tema.label("Masuk untuk melanjutkan ke dashboard.", Tema.ui(Font.PLAIN, 13), Tema.TEKS_REDUP),
                Box.createVerticalStrut(26),
                Tema.label("USERNAME", Tema.mono(Font.BOLD, 11), Tema.TEKS_REDUP),
                Box.createVerticalStrut(5),
                txtUser,
                Box.createVerticalStrut(14),
                Tema.label("PASSWORD", Tema.mono(Font.BOLD, 11), Tema.TEKS_REDUP),
                Box.createVerticalStrut(5),
                txtPass,
                Box.createVerticalStrut(24),
                btnMasuk,
                Box.createVerticalStrut(10),
                btnDaftar,
                Box.createVerticalStrut(22),
                Tema.label("v2.0  |  PBO - Sistem Informasi", Tema.mono(Font.PLAIN, 11), Tema.TEKS_REDUP)};
        for (Component j : urutan) {
            if (j instanceof JComponent jc) jc.setAlignmentX(LEFT_ALIGNMENT);
            isi.add(j);
        }
        kanan.add(isi);

        btnMasuk.addActionListener(e -> login());
        txtPass.addActionListener(e -> login());
        btnDaftar.addActionListener(e -> daftar());
        getRootPane().setDefaultButton(btnMasuk);
        return kanan;
    }

    private void login() {
        try {
            User u = dao.login(txtUser.getText().trim(), new String(txtPass.getPassword()));
            if (u == null) {
                JOptionPane.showMessageDialog(this, "Username atau password salah.",
                        "Login gagal", JOptionPane.WARNING_MESSAGE);
                return;
            }
            Sesi.user = u;
            new MainFrame().setVisible(true);
            dispose();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Tidak bisa terhubung ke database:\n" + ex.getMessage(),
                    "Error Koneksi", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void daftar() {
        JTextField user = Tema.field(new JTextField()), nama = Tema.field(new JTextField());
        JPasswordField p1 = Tema.field(new JPasswordField()), p2 = Tema.field(new JPasswordField());
        Object[] isi = {"Username", user, "Nama lengkap", nama, "Password (min 6 karakter)", p1,
                "Ulangi password", p2};
        if (JOptionPane.showConfirmDialog(this, isi, "Daftar Akun",
                JOptionPane.OK_CANCEL_OPTION) != JOptionPane.OK_OPTION) return;

        String u = user.getText().trim(), n = nama.getText().trim();
        String a = new String(p1.getPassword());
        if (u.isEmpty() || n.isEmpty() || a.length() < 6) {
            JOptionPane.showMessageDialog(this, "Semua kolom wajib diisi, password minimal 6 karakter.");
            return;
        }
        if (!a.equals(new String(p2.getPassword()))) {
            JOptionPane.showMessageDialog(this, "Konfirmasi password tidak sama.");
            return;
        }
        try {
            dao.daftar(u, n, a);
            txtUser.setText(u);
            JOptionPane.showMessageDialog(this, "Akun dibuat. Silakan login.");
        } catch (SQLIntegrityConstraintViolationException ex) {
            JOptionPane.showMessageDialog(this, "Username sudah dipakai.");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Gagal: " + ex.getMessage());
        }
    }

    // ---------- jendela terminal kecil dengan efek mengetik
    static class Terminal extends JComponent {
        private final String[] baris;
        private int total;
        private int muncul = 0, tik = 0;
        private final Timer timer = new Timer(38, e -> { if (muncul < total) muncul++; tik++; repaint(); });

        Terminal(String[] baris) {
            this.baris = baris;
            int t = 0;
            for (String b : baris) t += b.length();
            total = t;
            setPreferredSize(new Dimension(100, 112));
            setOpaque(false);
        }

        void selesaikan() { muncul = total; }

        @Override public void addNotify()    { super.addNotify(); timer.start(); }
        @Override public void removeNotify() { timer.stop(); super.removeNotify(); }

        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2 = Tema.halus(g);
            int w = getWidth(), h = getHeight();
            g2.setColor(new Color(5, 8, 20, 215));
            g2.fillRoundRect(0, 0, w - 1, h - 1, 14, 14);
            g2.setColor(Tema.GARIS);
            g2.drawRoundRect(0, 0, w - 1, h - 1, 14, 14);
            Color[] titik = {Tema.MERAH, Tema.KUNING, Tema.HIJAU};
            for (int i = 0; i < 3; i++) { g2.setColor(titik[i]); g2.fillOval(12 + i * 16, 10, 9, 9); }

            g2.setFont(Tema.mono(Font.PLAIN, 12));
            FontMetrics fm = g2.getFontMetrics();
            int sisa = muncul, y = 40;
            for (String b : baris) {
                int n = Math.max(0, Math.min(sisa, b.length()));
                sisa -= n;
                g2.setColor(b.startsWith("$") ? Tema.CYAN : Tema.HIJAU);
                String tampil = b.substring(0, n);
                g2.drawString(tampil, 14, y);
                if (n > 0 && n < b.length() || (sisa == 0 && n == b.length() && b == baris[baris.length - 1] && (tik / 10) % 2 == 0)) {
                    g2.setColor(Tema.TEKS);
                    g2.fillRect(14 + fm.stringWidth(tampil) + 1, y - fm.getAscent() + 2, 7, fm.getAscent());
                }
                y += 22;
                if (n == 0) break;
            }
            g2.dispose();
        }
    }
}
