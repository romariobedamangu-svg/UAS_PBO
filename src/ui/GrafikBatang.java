package ui;

import javax.swing.*;
import java.awt.*;
import java.util.*;
import java.util.List;

// Grafik batang horizontal sederhana untuk pengeluaran per kategori
public class GrafikBatang extends JComponent {
    private static final Color[] WARNA = {Tema.CYAN, Tema.UNGU, Tema.HIJAU, Tema.KUNING, Tema.MERAH, new Color(0x60A5FA)};
    private List<Map.Entry<String, Double>> data = new ArrayList<>();

    public void setData(Map<String, Double> peta) {
        data = new ArrayList<>(peta.entrySet());
        data.sort(Map.Entry.<String, Double>comparingByValue().reversed());   // terbesar dulu
        if (data.size() > 6) data = new ArrayList<>(data.subList(0, 6));
        repaint();
    }

    @Override protected void paintComponent(Graphics g) {
        Graphics2D g2 = Tema.halus(g);
        int w = getWidth(), h = getHeight();
        if (data.isEmpty()) {
            g2.setFont(Tema.mono(Font.PLAIN, 12));
            g2.setColor(Tema.TEKS_REDUP);
            String t = "// belum ada pengeluaran";
            g2.drawString(t, (w - g2.getFontMetrics().stringWidth(t)) / 2, h / 2);
            g2.dispose();
            return;
        }
        double maks = data.get(0).getValue();
        int baris = Math.min(34, h / data.size());
        int kiri = 104, kanan = 96, tebal = Math.max(8, baris - 16);
        for (int i = 0; i < data.size(); i++) {
            Map.Entry<String, Double> e = data.get(i);
            int y = i * baris + (baris - tebal) / 2;
            g2.setFont(Tema.ui(Font.PLAIN, 12));
            g2.setColor(Tema.TEKS);
            g2.drawString(e.getKey(), 0, y + tebal - 1);
            int lebarTrack = Math.max(10, w - kiri - kanan);
            g2.setColor(Tema.FIELD);
            g2.fillRoundRect(kiri, y, lebarTrack, tebal, tebal, tebal);
            int isi = (int) Math.max(tebal, lebarTrack * (e.getValue() / maks));
            g2.setPaint(new GradientPaint(kiri, 0, WARNA[i % WARNA.length], kiri + isi, 0, Tema.alpha(WARNA[i % WARNA.length], 150)));
            g2.fillRoundRect(kiri, y, isi, tebal, tebal, tebal);
            g2.setFont(Tema.mono(Font.BOLD, 11));
            g2.setColor(Tema.TEKS_REDUP);
            String v = Tema.rp(e.getValue());
            g2.drawString(v, w - g2.getFontMetrics().stringWidth(v), y + tebal - 1);
        }
        g2.dispose();
    }
}
