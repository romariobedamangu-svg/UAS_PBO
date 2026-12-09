package ui;

import javax.swing.*;
import javax.swing.border.AbstractBorder;
import javax.swing.border.Border;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.plaf.basic.BasicComboBoxUI;
import javax.swing.plaf.basic.BasicScrollBarUI;
import javax.swing.table.*;
import javax.swing.text.JTextComponent;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.RoundRectangle2D;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.text.NumberFormat;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Locale;
import java.util.Set;

// Tema "dark dev dashboard": warna, font, dan komponen kustom yang dipakai semua halaman.
public final class Tema {
    private Tema() {}

    // ---------- Palet warna ----------
    public static final Color BG         = new Color(0x0B1020);
    public static final Color PANEL      = new Color(0x0F1630);
    public static final Color CARD       = new Color(0x141C3A);
    public static final Color CARD_ALT   = new Color(0x182244);
    public static final Color FIELD      = new Color(0x0D1329);
    public static final Color GARIS      = new Color(0x27335F);
    public static final Color TEKS       = new Color(0xE6EDF7);
    public static final Color TEKS_REDUP = new Color(0x8795B8);
    public static final Color CYAN       = new Color(0x22D3EE);
    public static final Color HIJAU      = new Color(0x34D399);
    public static final Color MERAH      = new Color(0xFB7185);
    public static final Color UNGU       = new Color(0xA78BFA);
    public static final Color KUNING     = new Color(0xFBBF24);
    public static final Color PILIH      = new Color(0x1E3A5F);

    // ---------- Format rupiah ----------
    public static final NumberFormat RUPIAH = new DecimalFormat("'Rp' #,##0",
            DecimalFormatSymbols.getInstance(Locale.forLanguageTag("id-ID")));   // contoh: Rp 1.250.000
    public static String rp(double v) { return RUPIAH.format(v); }

    // ---------- Font ----------
    private static final String FAM_UI = pilih("Segoe UI", "Inter", "SF Pro Text", "Helvetica Neue",
            "Roboto", "Ubuntu", "Open Sans", "SansSerif");
    private static final String FAM_MONO = pilih("JetBrains Mono", "Cascadia Mono", "Consolas", "Menlo",
            "Fira Code", "DejaVu Sans Mono", "Monospaced");

    private static String pilih(String... kandidat) {
        Set<String> ada = new HashSet<>(Arrays.asList(
                GraphicsEnvironment.getLocalGraphicsEnvironment().getAvailableFontFamilyNames()));
        for (String k : kandidat) if (ada.contains(k)) return k;
        return kandidat[kandidat.length - 1];
    }

    public static Font ui(int gaya, float ukuran)   { return new Font(FAM_UI, gaya, 12).deriveFont(ukuran); }
    public static Font mono(int gaya, float ukuran) { return new Font(FAM_MONO, gaya, 12).deriveFont(ukuran); }

    public static Color alpha(Color c, int a) {
        return new Color(c.getRed(), c.getGreen(), c.getBlue(), Math.max(0, Math.min(255, a)));
    }

    public static Graphics2D halus(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
        return g2;
    }

    // ---------- Pasang tema ke seluruh aplikasi ----------
    public static void pasang() {
        try { UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName()); }
        catch (Exception ignored) { }
        UIManager.put("Panel.background", BG);
        UIManager.put("OptionPane.background", PANEL);
        UIManager.put("OptionPane.messageForeground", TEKS);
        UIManager.put("OptionPane.messageFont", ui(Font.PLAIN, 13));
        UIManager.put("OptionPane.buttonFont", ui(Font.BOLD, 12));
        UIManager.put("Label.foreground", TEKS);
        UIManager.put("Label.font", ui(Font.PLAIN, 13));
        UIManager.put("Button.background", CARD_ALT);
        UIManager.put("Button.foreground", TEKS);
        UIManager.put("Button.font", ui(Font.BOLD, 12));
        UIManager.put("TextField.background", FIELD);
        UIManager.put("TextField.foreground", TEKS);
        UIManager.put("TextField.caretForeground", CYAN);
        UIManager.put("PasswordField.background", FIELD);
        UIManager.put("PasswordField.foreground", TEKS);
        UIManager.put("ComboBox.background", FIELD);
        UIManager.put("ComboBox.foreground", TEKS);
        UIManager.put("ComboBox.selectionBackground", PILIH);
        UIManager.put("ComboBox.selectionForeground", Color.WHITE);
        UIManager.put("List.background", FIELD);
        UIManager.put("List.foreground", TEKS);
        UIManager.put("List.selectionBackground", PILIH);
        UIManager.put("List.selectionForeground", Color.WHITE);
        UIManager.put("ToolTip.background", CARD_ALT);
        UIManager.put("ToolTip.foreground", TEKS);
        UIManager.put("ToolTip.border", BorderFactory.createLineBorder(GARIS));
    }

    // ---------- Label ----------
    public static JLabel label(String teks, Font font, Color warna) {
        JLabel l = new JLabel(teks);
        l.setFont(font);
        l.setForeground(warna);
        return l;
    }

    // ---------- Tombol (method overloading: 3 versi) ----------
    public static Tombol tombol(String teks) { return tombol(teks, CYAN); }
    public static Tombol tombol(String teks, Color warna) { return new Tombol(teks, warna, false); }
    public static Tombol tombol(String teks, Color warna, boolean garis) { return new Tombol(teks, warna, garis); }

    public static class Tombol extends JButton {
        private final Color warna;
        private final boolean garis;
        private boolean hover, tekan;

        Tombol(String teks, Color warna, boolean garis) {
            super(teks);
            this.warna = warna;
            this.garis = garis;
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setOpaque(false);
            setFont(ui(Font.BOLD, 13));
            setForeground(garis ? warna : new Color(0x06101F));
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setMargin(new Insets(8, 18, 8, 18));
            addMouseListener(new MouseAdapter() {
                @Override public void mouseEntered(MouseEvent e)  { hover = true; repaint(); }
                @Override public void mouseExited(MouseEvent e)   { hover = false; tekan = false; repaint(); }
                @Override public void mousePressed(MouseEvent e)  { tekan = true; repaint(); }
                @Override public void mouseReleased(MouseEvent e) { tekan = false; repaint(); }
            });
        }

        @Override public Dimension getPreferredSize() {
            Dimension d = super.getPreferredSize();
            return new Dimension(d.width + 6, Math.max(d.height, 36));
        }

        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2 = halus(g);
            RoundRectangle2D bentuk = new RoundRectangle2D.Double(0.75, 0.75, getWidth() - 1.5, getHeight() - 1.5, 12, 12);
            if (garis) {
                g2.setColor(alpha(warna, tekan ? 70 : hover ? 40 : 0));
                g2.fill(bentuk);
                g2.setColor(warna);
                g2.setStroke(new BasicStroke(1.4f));
                g2.draw(bentuk);
            } else {
                g2.setColor(tekan ? warna.darker() : hover ? warna.brighter() : warna);
                g2.fill(bentuk);
            }
            g2.dispose();
            super.paintComponent(g);
        }
    }

    // ---------- Kartu (panel membulat dengan garis aksen di atas) ----------
    public static class Kartu extends JPanel {
        private final Color aksen;

        public Kartu(LayoutManager tata) { this(tata, null); }

        public Kartu(LayoutManager tata, Color aksen) {
            super(tata);
            this.aksen = aksen;
            setOpaque(false);
            setBorder(BorderFactory.createEmptyBorder(16, 18, 16, 18));
        }

        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2 = halus(g);
            RoundRectangle2D bentuk = new RoundRectangle2D.Double(0.5, 0.5, getWidth() - 1, getHeight() - 1, 16, 16);
            g2.setColor(CARD);
            g2.fill(bentuk);
            if (aksen != null) {
                Shape lama = g2.getClip();
                g2.clip(bentuk);
                g2.setPaint(new GradientPaint(0, 0, aksen, getWidth(), 0, alpha(aksen, 40)));
                g2.fillRect(0, 0, getWidth(), 3);
                g2.setClip(lama);
            }
            g2.setColor(GARIS);
            g2.setStroke(new BasicStroke(1f));
            g2.draw(bentuk);
            g2.dispose();
            super.paintComponent(g);
        }
    }

    // ---------- Latar bergaya blueprint: gradien + grid + glow ----------
    public static class Latar extends JPanel {
        public Latar(LayoutManager tata) { super(tata); setOpaque(true); setBackground(BG); }

        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2 = halus(g);
            int w = getWidth(), h = getHeight();
            g2.setPaint(new GradientPaint(0, 0, new Color(0x0E1838), w, h, new Color(0x080C1A)));
            g2.fillRect(0, 0, w, h);
            g2.setColor(new Color(255, 255, 255, 12));
            for (int x = 0; x < w; x += 32) g2.drawLine(x, 0, x, h);
            for (int y = 0; y < h; y += 32) g2.drawLine(0, y, w, y);
            g2.setPaint(new RadialGradientPaint(w * 0.55f, h * 0.48f, Math.max(w, h) * 0.45f,
                    new float[]{0f, 1f}, new Color[]{alpha(CYAN, 55), alpha(CYAN, 0)}));
            g2.fillRect(0, 0, w, h);
            g2.dispose();
        }
    }

    // ---------- Border membulat untuk field ----------
    static class BorderBulat extends AbstractBorder {
        private final Color warna;
        private final int radius, pad;
        BorderBulat(Color warna, int radius, int pad) { this.warna = warna; this.radius = radius; this.pad = pad; }

        @Override public void paintBorder(Component c, Graphics g, int x, int y, int w, int h) {
            Graphics2D g2 = halus(g);
            g2.setColor(warna);
            g2.drawRoundRect(x, y, w - 1, h - 1, radius, radius);
            g2.dispose();
        }
        @Override public Insets getBorderInsets(Component c) { return new Insets(pad, pad + 5, pad, pad + 5); }
    }

    public static <T extends JTextComponent> T field(T f) {
        f.setOpaque(true);
        f.setBackground(FIELD);
        f.setForeground(TEKS);
        f.setCaretColor(CYAN);
        f.setSelectionColor(new Color(0x1E4E6E));
        f.setSelectedTextColor(Color.WHITE);
        f.setFont(ui(Font.PLAIN, 13));
        Border biasa = new BorderBulat(GARIS, 8, 7), fokus = new BorderBulat(CYAN, 8, 7);
        f.setBorder(biasa);
        f.addFocusListener(new FocusAdapter() {
            @Override public void focusGained(FocusEvent e) { f.setBorder(fokus); }
            @Override public void focusLost(FocusEvent e)   { f.setBorder(biasa); }
        });
        return f;
    }

    public static void saatBerubah(JTextComponent f, Runnable aksi) {
        f.getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e)  { aksi.run(); }
            @Override public void removeUpdate(DocumentEvent e)  { aksi.run(); }
            @Override public void changedUpdate(DocumentEvent e) { aksi.run(); }
        });
    }

    // ---------- ComboBox gelap ----------
    static class ComboUI extends BasicComboBoxUI {
        @Override protected JButton createArrowButton() {
            JButton b = new JButton() {
                @Override public void paint(Graphics g) {
                    Graphics2D g2 = halus(g);
                    g2.setColor(FIELD);
                    g2.fillRect(0, 0, getWidth(), getHeight());
                    g2.setColor(CYAN);
                    int cx = getWidth() / 2, cy = getHeight() / 2;
                    g2.fillPolygon(new int[]{cx - 5, cx + 5, cx}, new int[]{cy - 2, cy - 2, cy + 3}, 3);
                    g2.dispose();
                }
            };
            b.setBorder(BorderFactory.createEmptyBorder());
            b.setContentAreaFilled(false);
            b.setFocusPainted(false);
            return b;
        }
        @Override public void paintCurrentValueBackground(Graphics g, Rectangle r, boolean fokus) {
            g.setColor(FIELD);
            g.fillRect(r.x, r.y, r.width, r.height);
        }
    }

    public static JComboBox<String> combo(String[] isi) {
        JComboBox<String> cb = new JComboBox<>(isi);
        cb.setUI(new ComboUI());
        cb.setFont(ui(Font.PLAIN, 13));
        cb.setBackground(FIELD);
        cb.setForeground(TEKS);
        cb.setBorder(new BorderBulat(GARIS, 8, 3));
        cb.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        cb.setRenderer(new DefaultListCellRenderer() {
            @Override public Component getListCellRendererComponent(JList<?> l, Object v, int i, boolean sel, boolean foc) {
                super.getListCellRendererComponent(l, v, i, sel, foc);
                setBorder(BorderFactory.createEmptyBorder(6, 10, 6, 10));
                setBackground(i >= 0 && sel ? PILIH : FIELD);
                setForeground(TEKS);
                setFont(ui(Font.PLAIN, 13));
                return this;
            }
        });
        return cb;
    }

    // ---------- Tabel gelap ----------
    static class SelRenderer extends DefaultTableCellRenderer {
        @Override public Component getTableCellRendererComponent(JTable t, Object v, boolean sel, boolean foc, int r, int c) {
            String teks = v instanceof Double d ? rp(d) : String.valueOf(v);
            super.getTableCellRendererComponent(t, teks, sel, false, r, c);
            setBorder(BorderFactory.createEmptyBorder(0, 12, 0, 12));
            if (!sel) setBackground(r % 2 == 0 ? CARD : CARD_ALT);
            Color fg = TEKS;
            if (teks.equals("Pemasukan")) fg = HIJAU;
            else if (teks.equals("Pengeluaran")) fg = MERAH;
            setForeground(sel ? Color.WHITE : fg);
            boolean uang = v instanceof Double || teks.startsWith("Rp");
            setHorizontalAlignment(uang ? RIGHT : LEFT);
            setFont(uang ? mono(Font.BOLD, 12) : ui(Font.PLAIN, 13));
            return this;
        }
    }

    public static JScrollPane tabel(JTable t) {
        t.setRowHeight(32);
        t.setShowGrid(false);
        t.setIntercellSpacing(new Dimension(0, 0));
        t.setBackground(CARD);
        t.setForeground(TEKS);
        t.setFont(ui(Font.PLAIN, 13));
        t.setSelectionBackground(PILIH);
        t.setSelectionForeground(Color.WHITE);
        t.setFillsViewportHeight(true);
        t.setDefaultRenderer(Object.class, new SelRenderer());

        JTableHeader h = t.getTableHeader();
        h.setReorderingAllowed(false);
        h.setPreferredSize(new Dimension(0, 34));
        h.setDefaultRenderer(new DefaultTableCellRenderer() {
            @Override public Component getTableCellRendererComponent(JTable tb, Object v, boolean s, boolean f, int r, int c) {
                super.getTableCellRendererComponent(tb, String.valueOf(v).toLowerCase(), false, false, r, c);
                setOpaque(true);
                setBackground(PANEL);
                setForeground(CYAN);
                setFont(mono(Font.BOLD, 12));
                setHorizontalAlignment(String.valueOf(v).equalsIgnoreCase("jumlah") ? RIGHT : LEFT);
                setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createMatteBorder(0, 0, 1, 0, GARIS),
                        BorderFactory.createEmptyBorder(0, 12, 0, 12)));
                return this;
            }
        });
        return scroll(t);
    }

    static class ScrollUI extends BasicScrollBarUI {
        @Override protected void configureScrollBarColors() { thumbColor = new Color(0x34457A); trackColor = CARD; }
        @Override protected JButton createDecreaseButton(int o) { return nol(); }
        @Override protected JButton createIncreaseButton(int o) { return nol(); }
        private JButton nol() { JButton b = new JButton(); b.setPreferredSize(new Dimension(0, 0)); return b; }
        @Override protected void paintTrack(Graphics g, JComponent c, Rectangle r) {
            g.setColor(CARD);
            g.fillRect(r.x, r.y, r.width, r.height);
        }
        @Override protected void paintThumb(Graphics g, JComponent c, Rectangle r) {
            Graphics2D g2 = halus(g);
            g2.setColor(thumbColor);
            g2.fillRoundRect(r.x + 2, r.y + 2, r.width - 4, r.height - 4, 8, 8);
            g2.dispose();
        }
    }

    public static JScrollPane scroll(Component isi) {
        JScrollPane sp = new JScrollPane(isi);
        sp.setBorder(BorderFactory.createEmptyBorder());
        sp.setBackground(CARD);
        sp.getViewport().setBackground(CARD);
        sp.getVerticalScrollBar().setUI(new ScrollUI());
        sp.getHorizontalScrollBar().setUI(new ScrollUI());
        sp.getVerticalScrollBar().setPreferredSize(new Dimension(10, 0));
        sp.getHorizontalScrollBar().setPreferredSize(new Dimension(0, 10));
        JPanel pojok = new JPanel();
        pojok.setBackground(PANEL);
        sp.setCorner(JScrollPane.UPPER_RIGHT_CORNER, pojok);
        return sp;
    }

    // ---------- Progress bar bergradasi ----------
    public static class Progres extends JComponent {
        private double nilai;
        public Progres() { setPreferredSize(new Dimension(100, 14)); }
        public void setNilai(double n) { nilai = Math.max(0, Math.min(1, n)); repaint(); }

        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2 = halus(g);
            int w = getWidth(), h = getHeight();
            g2.setColor(FIELD);
            g2.fillRoundRect(0, 0, w, h, h, h);
            int isi = (int) Math.round(w * nilai);
            if (isi > 0) {
                g2.setPaint(new GradientPaint(0, 0, CYAN, w, 0, HIJAU));
                g2.fillRoundRect(0, 0, Math.max(isi, h), h, h, h);
            }
            g2.setColor(GARIS);
            g2.drawRoundRect(0, 0, w - 1, h - 1, h, h);
            g2.dispose();
        }
    }

    // ---------- Avatar inisial ----------
    public static class Avatar extends JComponent {
        private String inisial = "?";
        public Avatar(int ukuran) { setPreferredSize(new Dimension(ukuran, ukuran)); setMinimumSize(new Dimension(ukuran, ukuran)); }
        public void setNama(String nama) {
            inisial = (nama == null || nama.isBlank()) ? "?" : nama.trim().substring(0, 1).toUpperCase();
            repaint();
        }

        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2 = halus(g);
            int s = Math.min(getWidth(), getHeight());
            g2.setPaint(new GradientPaint(0, 0, CYAN, s, s, UNGU));
            g2.fillOval(0, 0, s, s);
            g2.setColor(new Color(0x06101F));
            g2.setFont(ui(Font.BOLD, s * 0.45f));
            FontMetrics fm = g2.getFontMetrics();
            g2.drawString(inisial, (s - fm.stringWidth(inisial)) / 2f, (s - fm.getHeight()) / 2f + fm.getAscent());
            g2.dispose();
        }
    }
}
