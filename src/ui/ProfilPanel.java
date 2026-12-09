package ui;

import config.Sesi;
import dao.UserDAO;

import javax.swing.*;
import java.awt.*;

public class ProfilPanel extends HalamanPanel {
    private final UserDAO userDao = new UserDAO();
    private final JLabel lblUser = Tema.label(" ", Tema.mono(Font.BOLD, 14), Tema.CYAN);
    private final JLabel lblNamaBesar = Tema.label(" ", Tema.ui(Font.BOLD, 18), Tema.TEKS);
    private final Tema.Avatar avatar = new Tema.Avatar(72);
    private final JTextField txtNama = Tema.field(new JTextField());
    private final JPasswordField pLama = Tema.field(new JPasswordField()), pBaru = Tema.field(new JPasswordField()),
            pKonf = Tema.field(new JPasswordField());

    public ProfilPanel() {
        setLayout(new BorderLayout(0, 14));
        add(judul("Profil", "kelola akun dan keamanan"), BorderLayout.NORTH);

        // --- kartu akun
        JButton btnNama = Tema.tombol("Simpan Nama", Tema.CYAN);
        Tema.Kartu akun = new Tema.Kartu(new BorderLayout(0, 14), Tema.CYAN);
        JPanel kepala = new JPanel(new BorderLayout(14, 0));
        kepala.setOpaque(false);
        kepala.add(avatar, BorderLayout.WEST);
        JPanel nama = new JPanel(new GridLayout(2, 1));
        nama.setOpaque(false);
        nama.add(lblNamaBesar);
        nama.add(lblUser);
        kepala.add(nama, BorderLayout.CENTER);
        JPanel isiAkun = new JPanel(new GridLayout(0, 1, 0, 12));
        isiAkun.setOpaque(false);
        isiAkun.add(kolom("Nama lengkap", txtNama));
        JPanel b1 = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        b1.setOpaque(false);
        b1.add(btnNama);
        akun.add(judulKartu("akun_saya"), BorderLayout.NORTH);
        JPanel tengahAkun = new JPanel(new BorderLayout(0, 16));
        tengahAkun.setOpaque(false);
        tengahAkun.add(kepala, BorderLayout.NORTH);
        JPanel formAkun = new JPanel(new BorderLayout());
        formAkun.setOpaque(false);
        formAkun.add(isiAkun, BorderLayout.NORTH);
        tengahAkun.add(formAkun, BorderLayout.CENTER);
        tengahAkun.add(b1, BorderLayout.SOUTH);
        akun.add(tengahAkun, BorderLayout.CENTER);

        // --- kartu keamanan
        JButton btnPass = Tema.tombol("Ubah Password", Tema.UNGU);
        Tema.Kartu aman = new Tema.Kartu(new BorderLayout(0, 14), Tema.UNGU);
        JPanel isiAman = new JPanel(new GridLayout(0, 1, 0, 12));
        isiAman.setOpaque(false);
        isiAman.add(kolom("Password lama", pLama));
        isiAman.add(kolom("Password baru (min 6 karakter)", pBaru));
        isiAman.add(kolom("Ulangi password baru", pKonf));
        JPanel b2 = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        b2.setOpaque(false);
        b2.add(btnPass);
        aman.add(judulKartu("keamanan"), BorderLayout.NORTH);
        aman.add(isiAman, BorderLayout.CENTER);
        aman.add(b2, BorderLayout.SOUTH);

        JPanel dua = new JPanel(new GridLayout(1, 2, 14, 0));
        dua.setOpaque(false);
        dua.add(akun);
        dua.add(aman);
        JPanel atas = new JPanel(new BorderLayout());
        atas.setOpaque(false);
        atas.add(dua, BorderLayout.NORTH);
        add(atas, BorderLayout.CENTER);

        btnNama.addActionListener(e -> simpanNama());
        btnPass.addActionListener(e -> ubahPassword());
    }

    private void simpanNama() {
        String nama = txtNama.getText().trim();
        if (nama.isEmpty()) { JOptionPane.showMessageDialog(this, "Nama tidak boleh kosong."); return; }
        try {
            userDao.ubahNama(Sesi.user.getId(), nama);
            Sesi.user.setNama(nama);
            refresh();
            JOptionPane.showMessageDialog(this, "Nama berhasil diubah.");
        } catch (Exception ex) { error("Gagal: " + ex.getMessage()); }
    }

    private void ubahPassword() {
        String lama = new String(pLama.getPassword()), baru = new String(pBaru.getPassword());
        if (baru.length() < 6) { JOptionPane.showMessageDialog(this, "Password baru minimal 6 karakter."); return; }
        if (!baru.equals(new String(pKonf.getPassword()))) {
            JOptionPane.showMessageDialog(this, "Konfirmasi password tidak sama.");
            return;
        }
        try {
            if (userDao.ubahPassword(Sesi.user.getId(), lama, baru)) {
                JOptionPane.showMessageDialog(this, "Password berhasil diubah.");
                pLama.setText(""); pBaru.setText(""); pKonf.setText("");
            } else JOptionPane.showMessageDialog(this, "Password lama salah.");
        } catch (Exception ex) { error("Gagal: " + ex.getMessage()); }
    }

    @Override
    public void refresh() {
        lblUser.setText("@" + Sesi.user.getUsername());
        lblNamaBesar.setText(Sesi.user.getNama());
        avatar.setNama(Sesi.user.getNama());
        txtNama.setText(Sesi.user.getNama());
    }
}
