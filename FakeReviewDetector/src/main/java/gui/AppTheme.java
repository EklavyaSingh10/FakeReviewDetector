package gui;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.text.JTextComponent;
import java.awt.*;
import java.awt.geom.*;

public class AppTheme {
    // ── Palette ──────────────────────────────────────────────────
    public static final Color BG_DARK    = new Color(8,  10,  20);
    public static final Color BG_CARD    = new Color(16, 20,  38);
    public static final Color BG_INPUT   = new Color(22, 28,  50);
    public static final Color BG_HOVER   = new Color(30, 38,  65);
    public static final Color BG_SIDEBAR = new Color(11, 14,  28);

    public static final Color PURPLE      = new Color(139, 92, 246);
    public static final Color PURPLE_DARK = new Color(109, 40, 217);
    public static final Color CYAN        = new Color(34, 211, 238);
    public static final Color CYAN_DARK   = new Color(8,  145, 178);
    public static final Color GREEN       = new Color(52, 211, 153);
    public static final Color GREEN_DARK  = new Color(16, 185, 129);
    public static final Color RED         = new Color(248,113, 113);
    public static final Color RED_DARK    = new Color(239, 68,  68);
    public static final Color ORANGE      = new Color(251,191,  36);
    public static final Color ORANGE_DARK = new Color(245,158,  11);
    public static final Color PINK        = new Color(244,114, 182);
    public static final Color PINK_DARK   = new Color(236, 72, 153);
    public static final Color BLUE        = new Color(96, 165, 250);
    public static final Color BLUE_DARK   = new Color(59, 130, 246);

    public static final Color TEXT_WHITE  = new Color(248,250,252);
    public static final Color TEXT_MUTED  = new Color(148,163,184);
    public static final Color TEXT_FAINT  = new Color( 71, 85,105);
    public static final Color BORDER      = new Color( 30, 41, 59);
    public static final Color BORDER_BRIGHT = new Color(51,65,85);

    // ── Fonts ────────────────────────────────────────────────────
    public static final Font F_HUGE   = new Font("Segoe UI", Font.BOLD,  32);
    public static final Font F_TITLE  = new Font("Segoe UI", Font.BOLD,  22);
    public static final Font F_HEADER = new Font("Segoe UI", Font.BOLD,  16);
    public static final Font F_SUB    = new Font("Segoe UI", Font.BOLD,  13);
    public static final Font F_BODY   = new Font("Segoe UI", Font.PLAIN, 13);
    public static final Font F_SMALL  = new Font("Segoe UI", Font.PLAIN, 11);
    public static final Font F_TINY   = new Font("Segoe UI", Font.PLAIN, 10);
    public static final Font F_LABEL  = new Font("Segoe UI", Font.BOLD,  11);

    // ── Buttons ──────────────────────────────────────────────────
    public static JButton primaryBtn(String text) {
        JButton b = new JButton(text) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                Color c1 = getModel().isPressed() ? PURPLE_DARK : (getModel().isRollover() ? new Color(160,110,255) : PURPLE);
                Color c2 = getModel().isRollover() ? CYAN : PURPLE_DARK;
                g2.setPaint(new GradientPaint(0, 0, c1, getWidth(), 0, c2));
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 14, 14);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        styleBtn(b, TEXT_WHITE, F_SUB);
        return b;
    }

    public static JButton secondaryBtn(String text) {
        JButton b = new JButton(text) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(getModel().isRollover() ? BG_HOVER : BG_INPUT);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 14, 14);
                g2.setColor(getModel().isRollover() ? PURPLE : BORDER_BRIGHT);
                g2.setStroke(new BasicStroke(1.5f));
                g2.drawRoundRect(0, 0, getWidth()-1, getHeight()-1, 14, 14);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        styleBtn(b, TEXT_WHITE, F_SUB);
        return b;
    }

    public static JButton dangerBtn(String text) {
        JButton b = new JButton(text) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(getModel().isRollover() ? RED_DARK : new Color(180, 40, 40));
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 14, 14);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        styleBtn(b, TEXT_WHITE, F_SUB);
        return b;
    }

    public static JButton successBtn(String text) {
        JButton b = new JButton(text) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setPaint(new GradientPaint(0, 0, GREEN_DARK, getWidth(), 0, CYAN_DARK));
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 14, 14);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        styleBtn(b, TEXT_WHITE, F_SUB);
        return b;
    }

    private static void styleBtn(JButton b, Color fg, Font f) {
        b.setForeground(fg); b.setFont(f);
        b.setOpaque(false); b.setContentAreaFilled(false);
        b.setBorderPainted(false); b.setFocusPainted(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.setPreferredSize(new Dimension(b.getPreferredSize().width + 20, 44));
    }

    // ── Text Fields ──────────────────────────────────────────────
    public static JTextField textField() {
        JTextField tf = new JTextField();
        styleField(tf);
        return tf;
    }

    public static JPasswordField passField() {
        JPasswordField pf = new JPasswordField();
        styleField(pf);
        return pf;
    }

    public static JTextArea textArea(int rows) {
        JTextArea ta = new JTextArea(rows, 0);
        ta.setBackground(BG_INPUT); ta.setForeground(TEXT_WHITE);
        ta.setCaretColor(CYAN); ta.setFont(F_BODY);
        ta.setLineWrap(true); ta.setWrapStyleWord(true);
        ta.setBorder(BorderFactory.createEmptyBorder(10, 12, 10, 12));
        return ta;
    }

    // single correct styleField using javax.swing.text.JTextComponent
    private static void styleField(JTextComponent tf) {
        tf.setBackground(BG_INPUT); tf.setForeground(TEXT_WHITE);
        tf.setCaretColor(CYAN); tf.setFont(F_BODY);
        tf.setBorder(BorderFactory.createCompoundBorder(
            new LineBorder(BORDER, 1, true),
            BorderFactory.createEmptyBorder(8, 12, 8, 12)));
    }

    // ── Labels ───────────────────────────────────────────────────
    public static JLabel label(String t, Font f, Color c) {
        JLabel l = new JLabel(t); l.setFont(f); l.setForeground(c); return l;
    }
    public static JLabel fieldLabel(String t) {
        return label(t, F_LABEL, TEXT_MUTED);
    }

    // ── Cards ────────────────────────────────────────────────────
    public static JPanel card() {
        JPanel p = new JPanel();
        p.setBackground(BG_CARD);
        p.setBorder(BorderFactory.createCompoundBorder(
            new LineBorder(BORDER, 1, true),
            BorderFactory.createEmptyBorder(20, 20, 20, 20)));
        return p;
    }

    // ── Combo ────────────────────────────────────────────────────
    public static JComboBox<String> combo(String... items) {
        JComboBox<String> cb = new JComboBox<>(items);
        cb.setBackground(BG_INPUT); cb.setForeground(TEXT_WHITE);
        cb.setFont(F_BODY); cb.setBorder(new LineBorder(BORDER, 1, true));
        cb.setPreferredSize(new Dimension(cb.getPreferredSize().width, 44));
        return cb;
    }

    // ── Table ────────────────────────────────────────────────────
    public static void styleTable(JTable t) {
        t.setBackground(BG_CARD); t.setForeground(TEXT_WHITE);
        t.setFont(F_BODY); t.setRowHeight(38);
        t.setGridColor(BORDER);
        t.setSelectionBackground(new Color(139, 92, 246, 80));
        t.setSelectionForeground(TEXT_WHITE);
        t.setShowHorizontalLines(true); t.setShowVerticalLines(false);
        t.setIntercellSpacing(new Dimension(0, 1));
        t.getTableHeader().setBackground(BG_SIDEBAR);
        t.getTableHeader().setForeground(CYAN);
        t.getTableHeader().setFont(F_LABEL);
        t.getTableHeader().setPreferredSize(new Dimension(0, 40));
        t.getTableHeader().setBorder(BorderFactory.createMatteBorder(0, 0, 2, 0, PURPLE));
    }

    public static JScrollPane scroll(Component c) {
        JScrollPane sp = new JScrollPane(c);
        sp.setBackground(BG_CARD);
        sp.getViewport().setBackground(BG_CARD);
        sp.setBorder(BorderFactory.createEmptyBorder());
        return sp;
    }

    // ── Global UI ────────────────────────────────────────────────
    public static void applyGlobalTheme() {
        try { UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName()); }
        catch (Exception ignored) {}
        UIManager.put("Panel.background",             BG_DARK);
        UIManager.put("OptionPane.background",        BG_CARD);
        UIManager.put("OptionPane.messageForeground", TEXT_WHITE);
        UIManager.put("ScrollPane.background",        BG_DARK);
        UIManager.put("Viewport.background",          BG_CARD);
    }
}
