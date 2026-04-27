package gui;

import dao.UserDAO;
import model.User;
import service.SessionManager;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.*;
import java.util.Optional;

public class LoginPanel extends JPanel {
    private JTextField userField;
    private JPasswordField passField;
    private JLabel statusLabel;
    private JButton loginBtn;
    private MainFrame frame;
    private UserDAO userDAO = new UserDAO();
    private javax.swing.Timer animTimer;
    private float tick = 0;

    public LoginPanel(MainFrame frame) {
        this.frame = frame;
        setLayout(new BorderLayout());
        setBackground(AppTheme.BG_DARK);
        animTimer = new javax.swing.Timer(40, e -> { tick += 0.6f; if (tick > 360) tick = 0; repaint(); });
        animTimer.start();
        buildUI();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setPaint(new GradientPaint(0, 0, new Color(5, 5, 18), getWidth(), getHeight(), new Color(15, 8, 35)));
        g2.fillRect(0, 0, getWidth(), getHeight());
        paintOrb(g2, getWidth()*0.08f + (float)Math.sin(Math.toRadians(tick))*60,
                     getHeight()*0.15f + (float)Math.cos(Math.toRadians(tick*0.7))*40, 220, AppTheme.PURPLE);
        paintOrb(g2, getWidth()*0.88f + (float)Math.cos(Math.toRadians(tick*1.1))*70,
                     getHeight()*0.75f + (float)Math.sin(Math.toRadians(tick*0.9))*50, 180, AppTheme.CYAN);
        paintOrb(g2, getWidth()*0.5f  + (float)Math.sin(Math.toRadians(tick*0.5))*100,
                     getHeight()*0.92f, 140, AppTheme.PINK);
        paintOrb(g2, getWidth()*0.2f  + (float)Math.cos(Math.toRadians(tick*1.3))*50,
                     getHeight()*0.6f  + (float)Math.sin(Math.toRadians(tick))*30, 100, AppTheme.BLUE);
        // Grid lines
        g2.setColor(new Color(255, 255, 255, 4));
        for (int x = 0; x < getWidth();  x += 60) g2.drawLine(x, 0, x, getHeight());
        for (int y = 0; y < getHeight(); y += 60) g2.drawLine(0, y, getWidth(), y);
        g2.dispose();
    }

    private void paintOrb(Graphics2D g2, float x, float y, int r, Color c) {
        RadialGradientPaint rp = new RadialGradientPaint(
            new Point2D.Float(x, y), r,
            new float[]{0f, 1f},
            new Color[]{new Color(c.getRed(), c.getGreen(), c.getBlue(), 70),
                        new Color(c.getRed(), c.getGreen(), c.getBlue(), 0)});
        g2.setPaint(rp);
        g2.fillOval((int)(x-r), (int)(y-r), r*2, r*2);
    }

    private void buildUI() {
        JPanel center = new JPanel(new GridBagLayout());
        center.setOpaque(false);

        JPanel card = new JPanel() {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(16, 20, 38, 230));
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 28, 28);
                g2.setStroke(new BasicStroke(1.5f));
                g2.setPaint(new GradientPaint(0, 0, AppTheme.PURPLE, getWidth(), getHeight(), AppTheme.CYAN));
                g2.drawRoundRect(1, 1, getWidth()-2, getHeight()-2, 28, 28);
                g2.dispose();
            }
        };
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setOpaque(false);
        card.setPreferredSize(new Dimension(460, 560));
        card.setBorder(BorderFactory.createEmptyBorder(45, 50, 45, 50));

        // Logo
        JLabel logoIcon = new JLabel("🔍", SwingConstants.CENTER);
        logoIcon.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 44));
        logoIcon.setAlignmentX(CENTER_ALIGNMENT);
        card.add(logoIcon);
        card.add(Box.createVerticalStrut(10));

        JLabel title = AppTheme.label("FakeDetect AI", AppTheme.F_HUGE, AppTheme.TEXT_WHITE);
        title.setAlignmentX(CENTER_ALIGNMENT);
        card.add(title);

        JLabel sub = AppTheme.label("Review Intelligence Platform", AppTheme.F_SMALL, AppTheme.TEXT_MUTED);
        sub.setAlignmentX(CENTER_ALIGNMENT);
        card.add(sub);
        card.add(Box.createVerticalStrut(6));

        JLabel badge = AppTheme.label("  LIVE  ", AppTheme.F_TINY, AppTheme.GREEN);
        badge.setAlignmentX(CENTER_ALIGNMENT);
        badge.setBorder(BorderFactory.createCompoundBorder(
            new javax.swing.border.LineBorder(AppTheme.GREEN, 1, true),
            BorderFactory.createEmptyBorder(2, 8, 2, 8)));
        card.add(badge);
        card.add(Box.createVerticalStrut(28));

        // Divider
        JSeparator div = new JSeparator();
        div.setForeground(AppTheme.BORDER);
        div.setAlignmentX(LEFT_ALIGNMENT);
        div.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1));
        card.add(div);
        card.add(Box.createVerticalStrut(20));

        // Username
        addFieldLabel(card, "USERNAME");
        userField = AppTheme.textField();
        userField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 46));
        userField.setAlignmentX(LEFT_ALIGNMENT);
        card.add(userField);
        card.add(Box.createVerticalStrut(16));

        // Password
        addFieldLabel(card, "PASSWORD");
        passField = AppTheme.passField();
        passField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 46));
        passField.setAlignmentX(LEFT_ALIGNMENT);
        card.add(passField);
        card.add(Box.createVerticalStrut(6));

        JLabel hint = AppTheme.label("Demo: admin / Admin@123   |   analyst1 / Admin@123", AppTheme.F_TINY, AppTheme.TEXT_FAINT);
        hint.setAlignmentX(LEFT_ALIGNMENT);
        card.add(hint);
        card.add(Box.createVerticalStrut(18));

        statusLabel = AppTheme.label(" ", AppTheme.F_SMALL, AppTheme.RED);
        statusLabel.setAlignmentX(CENTER_ALIGNMENT);
        card.add(statusLabel);
        card.add(Box.createVerticalStrut(8));

        loginBtn = AppTheme.primaryBtn("  Sign In  ->");
        loginBtn.setAlignmentX(CENTER_ALIGNMENT);
        loginBtn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 50));
        card.add(loginBtn);
        card.add(Box.createVerticalStrut(16));

        JPanel regRow = new JPanel(new FlowLayout(FlowLayout.CENTER, 4, 0));
        regRow.setOpaque(false);
        regRow.setAlignmentX(CENTER_ALIGNMENT);
        regRow.add(AppTheme.label("New user?", AppTheme.F_SMALL, AppTheme.TEXT_MUTED));
        JButton regBtn = new JButton("Create Account");
        regBtn.setFont(AppTheme.F_SMALL); regBtn.setForeground(AppTheme.CYAN);
        regBtn.setOpaque(false); regBtn.setBorderPainted(false);
        regBtn.setContentAreaFilled(false); regBtn.setFocusPainted(false);
        regBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        regRow.add(regBtn);
        card.add(regRow);

        center.add(card);
        add(center, BorderLayout.CENTER);

        JLabel footer = AppTheme.label("(c) 2024 FakeDetect AI - Powered by NLP Intelligence", AppTheme.F_TINY, AppTheme.TEXT_FAINT);
        footer.setHorizontalAlignment(SwingConstants.CENTER);
        footer.setBorder(BorderFactory.createEmptyBorder(0, 0, 12, 0));
        add(footer, BorderLayout.SOUTH);

        loginBtn.addActionListener(e -> doLogin());
        regBtn.addActionListener(e -> frame.showRegister());
        passField.addKeyListener(new KeyAdapter() {
            public void keyPressed(KeyEvent e) { if (e.getKeyCode() == KeyEvent.VK_ENTER) doLogin(); }
        });
        userField.addKeyListener(new KeyAdapter() {
            public void keyPressed(KeyEvent e) { if (e.getKeyCode() == KeyEvent.VK_ENTER) passField.requestFocus(); }
        });
    }

    private void addFieldLabel(JPanel p, String text) {
        JLabel l = AppTheme.label(text, AppTheme.F_LABEL, AppTheme.TEXT_MUTED);
        l.setAlignmentX(LEFT_ALIGNMENT);
        p.add(l);
        p.add(Box.createVerticalStrut(5));
    }

    private void doLogin() {
        String u = userField.getText().trim();
        String p = new String(passField.getPassword());
        if (u.isEmpty() || p.isEmpty()) { status("Please fill in all fields", false); return; }
        loginBtn.setEnabled(false); loginBtn.setText("Signing in...");
        new SwingWorker<Optional<User>, Void>() {
            protected Optional<User> doInBackground() { return userDAO.login(u, p); }
            protected void done() {
                try {
                    Optional<User> user = get();
                    if (user.isPresent()) {
                        SessionManager.getInstance().setCurrentUser(user.get());
                        animTimer.stop();
                        frame.showDashboard();
                        passField.setText(""); status(" ", true);
                    } else { status("Invalid username or password", false); }
                } catch (Exception ex) { status("Error: " + ex.getMessage(), false); }
                finally { loginBtn.setEnabled(true); loginBtn.setText("  Sign In  ->"); }
            }
        }.execute();
    }

    private void status(String msg, boolean ok) {
        statusLabel.setText(msg);
        statusLabel.setForeground(ok ? AppTheme.GREEN : AppTheme.RED);
    }

    public void reset() {
        userField.setText(""); passField.setText(""); statusLabel.setText(" ");
        if (!animTimer.isRunning()) animTimer.start();
    }
}
