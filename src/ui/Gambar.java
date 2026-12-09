package ui;

import javax.swing.Timer;
import javax.swing.*;
import java.awt.*;
import java.awt.geom.*;

// Gambar vektor beranimasi (digambar dengan Java2D, tidak perlu file gambar):
//   ROBOT    -> asisten robot (berkedip, melambai)
//   CELENGAN -> celengan babi (koin jatuh ke slot)
//   BANK     -> gedung bank (berkilau)
public class Gambar extends JComponent {

    public enum Jenis { ROBOT, CELENGAN, BANK }

    private final Jenis jenis;
    private int fase = 0;
    private final Timer timer = new Timer(40, e -> { fase++; repaint(); });

    public Gambar(Jenis jenis, int ukuran) {
        this.jenis = jenis;
        setOpaque(false);
        setPreferredSize(new Dimension(ukuran, ukuran));
        setMinimumSize(new Dimension(ukuran, ukuran));
    }

    public void setFase(int f) { fase = f; }

    @Override public void addNotify()    { super.addNotify(); timer.start(); }
    @Override public void removeNotify() { timer.stop(); super.removeNotify(); }

    @Override protected void paintComponent(Graphics g) {
        Graphics2D g2 = Tema.halus(g);
        int s = Math.min(getWidth(), getHeight());
        g2.translate((getWidth() - s) / 2.0, (getHeight() - s) / 2.0);
        g2.scale(s / 100.0, s / 100.0);   // semua gambar memakai kanvas 100 x 100
        switch (jenis) {
            case ROBOT    -> robot(g2);
            case CELENGAN -> celengan(g2);
            case BANK     -> bank(g2);
        }
        g2.dispose();
    }

    private static void glow(Graphics2D g, Shape s, Color c) {
        for (int i = 3; i >= 1; i--) {
            g.setStroke(new BasicStroke(i * 2.4f));
            g.setColor(Tema.alpha(c, 34 / i + 8));
            g.draw(s);
        }
    }

    private static void teksTengah(Graphics2D g, String t, double cx, double baseline) {
        FontMetrics fm = g.getFontMetrics();
        g.drawString(t, (float) (cx - fm.stringWidth(t) / 2.0), (float) baseline);
    }

    // ---------------------------------------------------------------- ROBOT
    private void robot(Graphics2D g) {
        double denyut = 0.5 + 0.5 * Math.sin(fase * 0.12);
        boolean kedip = (fase % 90) > 85;

        g.setColor(new Color(0, 0, 0, 80));
        g.fill(new Ellipse2D.Double(24, 94, 52, 5));

        // antena
        g.setStroke(new BasicStroke(2f));
        g.setColor(new Color(0x7C8DB5));
        g.draw(new Line2D.Double(50, 11, 50, 19));
        glow(g, new Ellipse2D.Double(46, 4, 8, 8), Tema.alpha(Tema.CYAN, (int) (110 + 140 * denyut)));
        g.setColor(Tema.CYAN);
        g.fill(new Ellipse2D.Double(46.5, 4.5, 7, 7));

        // telinga
        g.setColor(Tema.UNGU);
        g.fill(new RoundRectangle2D.Double(15, 33, 8, 14, 4, 4));
        g.fill(new RoundRectangle2D.Double(77, 33, 8, 14, 4, 4));

        // kepala
        RoundRectangle2D kepala = new RoundRectangle2D.Double(22, 19, 56, 42, 18, 18);
        g.setPaint(new GradientPaint(0, 19, new Color(0x4C5F9E), 0, 61, new Color(0x232F5E)));
        g.fill(kepala);
        g.setStroke(new BasicStroke(1.6f));
        g.setColor(Tema.CYAN);
        g.draw(kepala);

        // visor + mata
        g.setColor(new Color(0x070B1A));
        g.fill(new RoundRectangle2D.Double(28, 26, 44, 24, 14, 14));
        double lirik = Math.sin(fase * 0.05) * 1.6;
        double tinggi = kedip ? 1.5 : 9;
        for (double cx : new double[]{39, 61}) {
            Ellipse2D mata = new Ellipse2D.Double(cx - 5.5, 38 - tinggi / 2, 11, tinggi);
            glow(g, mata, Tema.CYAN);
            g.setColor(Tema.CYAN);
            g.fill(mata);
            if (!kedip) {
                g.setColor(Color.WHITE);
                g.fill(new Ellipse2D.Double(cx - 1.8 + lirik, 36.4, 3.6, 3.6));
            }
        }

        // mulut LED (bergerak seperti sedang bicara)
        for (int i = 0; i < 5; i++) {
            double h = 2 + 2.2 * Math.abs(Math.sin(fase * 0.2 + i));
            g.setColor(Tema.HIJAU);
            g.fill(new RoundRectangle2D.Double(39 + i * 5, 55.5 - h / 2, 3, h, 2, 2));
        }

        // leher + badan
        g.setColor(new Color(0x394878));
        g.fill(new Rectangle2D.Double(44, 61, 12, 4));
        RoundRectangle2D badan = new RoundRectangle2D.Double(27, 65, 46, 29, 14, 14);
        g.setPaint(new GradientPaint(0, 65, new Color(0x4A5C9B), 0, 94, new Color(0x232F5E)));
        g.fill(badan);
        g.setStroke(new BasicStroke(1.4f));
        g.setColor(Tema.UNGU);
        g.draw(badan);

        // layar dada berisi $
        g.setColor(new Color(0x070B1A));
        g.fill(new RoundRectangle2D.Double(35, 70, 30, 15, 6, 6));
        g.setFont(Tema.mono(Font.BOLD, 13f));
        g.setColor(Tema.HIJAU);
        teksTengah(g, "$", 50, 81.5);
        Color[] lampu = {Tema.MERAH, Tema.KUNING, Tema.HIJAU};
        for (int i = 0; i < 3; i++) {
            g.setColor(lampu[i]);
            g.fill(new Ellipse2D.Double(39 + i * 10.5, 87.4, 3.2, 3.2));
        }

        // lengan kiri
        g.setColor(new Color(0x2F3F73));
        g.fill(new RoundRectangle2D.Double(19, 67, 9, 22, 8, 8));
        g.setColor(Tema.CYAN);
        g.fill(new Ellipse2D.Double(19.5, 87.5, 8, 8));

        // lengan kanan melambai
        AffineTransform lama = g.getTransform();
        g.translate(72, 69);
        g.rotate(-0.5 + 0.35 * Math.sin(fase * 0.1));
        g.setColor(new Color(0x2F3F73));
        g.fill(new RoundRectangle2D.Double(-4.5, -1, 9, 22, 8, 8));
        g.setColor(Tema.CYAN);
        g.fill(new Ellipse2D.Double(-4, 19.5, 8, 8));
        g.setTransform(lama);
    }

    // ------------------------------------------------------------- CELENGAN
    private void celengan(Graphics2D g) {
        g.setColor(new Color(0, 0, 0, 80));
        g.fill(new Ellipse2D.Double(16, 90, 68, 6));
        g.translate(0, Math.sin(fase * 0.1) * 0.8);

        Color pinkTua = new Color(0xE05A9A), pinkGelap = new Color(0xBE3F7F);

        // kaki
        g.setColor(pinkTua);
        for (double x : new double[]{27, 41, 57, 69}) g.fill(new RoundRectangle2D.Double(x, 72, 8, 15, 4, 4));

        // ekor
        Path2D ekor = new Path2D.Double();
        ekor.moveTo(14, 54);
        ekor.curveTo(4, 50, 5, 38, 12, 41);
        g.setStroke(new BasicStroke(2.4f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.setColor(pinkTua);
        g.draw(ekor);

        // badan
        Ellipse2D badan = new Ellipse2D.Double(12, 32, 72, 50);
        g.setPaint(new GradientPaint(0, 32, new Color(0xFFB3D1), 0, 82, new Color(0xF06FAA)));
        g.fill(badan);
        g.setStroke(new BasicStroke(1.6f));
        g.setColor(pinkGelap);
        g.draw(badan);

        // telinga
        Path2D telinga = new Path2D.Double();
        telinga.moveTo(58, 35); telinga.lineTo(69, 24); telinga.lineTo(73, 41); telinga.closePath();
        g.setColor(new Color(0xF06FAA));
        g.fill(telinga);
        g.setColor(pinkGelap);
        g.draw(telinga);

        // moncong, hidung, mata, pipi
        Ellipse2D moncong = new Ellipse2D.Double(78, 47, 17, 15);
        g.setColor(new Color(0xF58BBB));
        g.fill(moncong);
        g.setColor(pinkGelap);
        g.draw(moncong);
        g.fill(new Ellipse2D.Double(82, 52, 2.2, 4));
        g.fill(new Ellipse2D.Double(88, 52, 2.2, 4));
        g.setColor(new Color(0x2A1030));
        g.fill(new Ellipse2D.Double(69.5, 43.5, 4.6, 4.6));
        g.setColor(Color.WHITE);
        g.fill(new Ellipse2D.Double(71, 44.2, 1.6, 1.6));
        g.setColor(new Color(255, 92, 138, 90));
        g.fill(new Ellipse2D.Double(60, 52, 8, 5));

        // slot koin + tulisan Rp
        g.setColor(new Color(0x7A1F4B));
        g.fill(new RoundRectangle2D.Double(35, 34, 22, 3.4, 2, 2));
        g.setFont(Tema.mono(Font.BOLD, 11f));
        g.setColor(new Color(255, 255, 255, 190));
        teksTengah(g, "Rp", 42, 64);

        // koin jatuh masuk slot (dipotong tepat di slot)
        double t = (fase % 70) / 70.0;
        double y = -6 + t * 42;
        double lebar = 12 * Math.max(0.25, Math.abs(Math.cos(fase * 0.22)));
        Shape lamaClip = g.getClip();
        g.setClip(new Rectangle2D.Double(0, -40, 100, 75.4));
        Ellipse2D koin = new Ellipse2D.Double(46 - lebar / 2, y - 6, lebar, 12);
        g.setPaint(new GradientPaint(0, (float) (y - 6), new Color(0xFDE68A), 0, (float) (y + 6), new Color(0xF59E0B)));
        g.fill(koin);
        g.setColor(new Color(0xB45309));
        g.setStroke(new BasicStroke(1.2f));
        g.draw(koin);
        g.setClip(lamaClip);
    }

    // ----------------------------------------------------------------- BANK
    private void bank(Graphics2D g) {
        // atap segitiga
        Path2D atap = new Path2D.Double();
        atap.moveTo(8, 40); atap.lineTo(50, 12); atap.lineTo(92, 40); atap.closePath();
        g.setPaint(new GradientPaint(8, 0, Tema.CYAN, 92, 0, new Color(0x3B82F6)));
        g.fill(atap);
        g.setColor(new Color(255, 255, 255, 120));
        g.setStroke(new BasicStroke(1.2f));
        g.draw(atap);

        // medali $
        g.setColor(new Color(0x0B1020));
        g.fill(new Ellipse2D.Double(43, 24, 14, 14));
        g.setColor(Tema.KUNING);
        g.setStroke(new BasicStroke(1.2f));
        g.draw(new Ellipse2D.Double(43, 24, 14, 14));
        g.setFont(Tema.mono(Font.BOLD, 10f));
        teksTengah(g, "$", 50, 34);

        // entablatur + kolom + tangga
        g.setColor(new Color(0xCBD5F5));
        g.fill(new RoundRectangle2D.Double(12, 41, 76, 6, 2, 2));
        for (double x : new double[]{20, 36, 52, 68}) {
            g.setPaint(new GradientPaint((float) x, 0, new Color(0xE9EEFF), (float) (x + 12), 0, new Color(0x95A5D6)));
            g.fill(new RoundRectangle2D.Double(x, 49, 12, 27, 3, 3));
        }
        g.setColor(new Color(0xCBD5F5));
        g.fill(new RoundRectangle2D.Double(10, 77, 80, 6, 2, 2));
        g.setColor(new Color(0xA3B1DE));
        g.fill(new RoundRectangle2D.Double(6, 84, 88, 7, 2, 2));

        // kilau bintang
        double[] sx = {10, 89, 22, 80}, sy = {22, 30, 6, 10};
        g.setStroke(new BasicStroke(1.3f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        for (int i = 0; i < 4; i++) {
            int a = (int) (30 + 225 * Math.max(0, Math.sin(fase * 0.08 + i * 1.7)));
            g.setColor(Tema.alpha(Tema.KUNING, a));
            g.draw(new Line2D.Double(sx[i] - 3, sy[i], sx[i] + 3, sy[i]));
            g.draw(new Line2D.Double(sx[i], sy[i] - 3, sx[i], sy[i] + 3));
        }
    }
}
