package gui;

import dao.UserDAO;
import model.User;
import util.PasswordUtil;

import javax.swing.*;
import javax.swing.event.*;
import java.awt.*;
import java.awt.geom.*;

public class RegisterPanel extends JPanel {
    private JTextField nameField, userField, emailField;
    private JPasswordField passField, confirmField;
    private JComboBox<String> roleCombo;
    private JLabel statusLabel, strengthLabel;
    private JProgressBar strengthBar;
    private MainFrame frame;
    private UserDAO userDAO = new UserDAO();

    public RegisterPanel(MainFrame frame) {
        this.frame = frame;
        setLayout(new BorderLayout());
        setBackground(AppTheme.BG_DARK);
        buildUI();
    }

    @Override protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setPaint(new GradientPaint(0, 0, new Color(5, 5, 18), getWidth(), getHeight(), new Color(10, 5, 30)));
        g2.fillRect(0, 0, getWidth(), getHeight());
        g2.setColor(new Color(139, 92, 246, 25));
        g2.fillOval(-120, -120, 400, 400);
        g2.setColor(new Color(34, 211, 238, 18));
        g2.fillOval(getWidth()-200, getHeight()-200, 400, 400);
        g2.dispose();
    }

    private void buildUI() {
        JPanel wrap = new JPanel(new GridBagLayout());
        wrap.setOpaque(false);

        JPanel card = new JPanel() {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(16, 20, 38, 235));
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 28, 28);
                g2.setStroke(new BasicStroke(1.5f));
                g2.setPaint(new GradientPaint(0, 0, AppTheme.CYAN, getWidth(), getHeight(), AppTheme.PURPLE));
                g2.drawRoundRect(1, 1, getWidth()-2, getHeight()-2, 28, 28);
                g2.dispose();
            }
        };
        card.setLayout(new GridBagLayout());
        card.setOpaque(false);
        card.setPreferredSize(new Dimension(530, 690));
        card.setBorder(BorderFactory.createEmptyBorder(36, 48, 36, 48));

        GridBagConstraints gc = new GridBagConstraints();
        gc.fill = GridBagConstraints.HORIZONTAL;
        gc.weightx = 1; gc.gridwidth = 2;
        int row = 0;

        gc.gridy = row++; gc.insets = new Insets(0, 0, 4, 0);
        JLabel t = AppTheme.label("Create Account", AppTheme.F_TITLE, AppTheme.TEXT_WHITE);
        t.setHorizontalAlignment(SwingConstants.CENTER);
        card.add(t, gc);

        gc.gridy = row++; gc.insets = new Insets(0, 0, 20, 0);
        JLabel s = AppTheme.label("Join the FakeDetect AI Platform", AppTheme.F_SMALL, AppTheme.TEXT_MUTED);
        s.setHorizontalAlignment(SwingConstants.CENTER);
        card.add(s, gc);

        row = addField(card, gc, row, "FULL NAME",              nameField    = AppTheme.textField());
        row = addField(card, gc, row, "USERNAME (min 4 chars)", userField    = AppTheme.textField());
        row = addField(card, gc, row, "EMAIL ADDRESS",          emailField   = AppTheme.textField());
        row = addField(card, gc, row, "PASSWORD",               passField    = AppTheme.passField());

        // Strength bar
        gc.gridy = row++; gc.insets = new Insets(4, 0, 12, 0);
        JPanel sp = new JPanel(new BorderLayout(8, 0));
        sp.setOpaque(false);
        strengthBar = new JProgressBar(0, 100);
        strengthBar.setPreferredSize(new Dimension(0, 6));
        strengthBar.setBorderPainted(false);
        strengthBar.setBackground(AppTheme.BORDER);
        strengthBar.setForeground(AppTheme.GREEN);
        strengthLabel = AppTheme.label("", AppTheme.F_TINY, AppTheme.TEXT_MUTED);
        sp.add(strengthBar, BorderLayout.CENTER);
        sp.add(strengthLabel, BorderLayout.EAST);
        card.add(sp, gc);

        row = addField(card, gc, row, "CONFIRM PASSWORD", confirmField = AppTheme.passField());

        gc.gridy = row++; gc.insets = new Insets(6, 0, 3, 0);
        card.add(AppTheme.fieldLabel("ACCOUNT TYPE"), gc);
        gc.gridy = row++; gc.insets = new Insets(0, 0, 16, 0);
        roleCombo = AppTheme.combo("Viewer - Read-only access", "Analyst - Can analyze reviews");
        card.add(roleCombo, gc);

        gc.gridy = row++; gc.insets = new Insets(0, 0, 8, 0);
        statusLabel = AppTheme.label(" ", AppTheme.F_SMALL, AppTheme.RED);
        statusLabel.setHorizontalAlignment(SwingConstants.CENTER);
        card.add(statusLabel, gc);

        gc.gridy = row++; gc.insets = new Insets(0, 0, 10, 0);
        JButton regBtn = AppTheme.primaryBtn("  Create Account");
        regBtn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 50));
        card.add(regBtn, gc);

        gc.gridy = row;
        JButton backBtn = AppTheme.secondaryBtn("<- Back to Login");
        card.add(backBtn, gc);

        wrap.add(card);
        add(wrap, BorderLayout.CENTER);

        passField.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e)  { updateStrength(); }
            public void removeUpdate(DocumentEvent e)  { updateStrength(); }
            public void changedUpdate(DocumentEvent e) { updateStrength(); }
        });

        regBtn.addActionListener(e -> doRegister());
        backBtn.addActionListener(e -> frame.showLogin());
    }

    private int addField(JPanel p, GridBagConstraints gc, int row, String lbl, JComponent field) {
        gc.gridy = row++; gc.insets = new Insets(6, 0, 3, 0);
        p.add(AppTheme.fieldLabel(lbl), gc);
        gc.gridy = row++; gc.insets = new Insets(0, 0, 4, 0);
        field.setPreferredSize(new Dimension(0, 44));
        p.add(field, gc);
        return row;
    }

    private void updateStrength() {
        String pw = new String(passField.getPassword());
        String str = PasswordUtil.getPasswordStrength(pw);
        int v; Color c;
        switch (str) {
            case "Very Strong": v = 100; c = AppTheme.GREEN;      break;
            case "Strong":      v = 75;  c = AppTheme.GREEN_DARK; break;
            case "Moderate":    v = 50;  c = AppTheme.ORANGE;     break;
            case "Weak":        v = 25;  c = AppTheme.RED;        break;
            default:            v = 8;   c = AppTheme.RED_DARK;   break;
        }
        strengthBar.setValue(v); strengthBar.setForeground(c);
        strengthLabel.setText(str); strengthLabel.setForeground(c);
    }

    private void doRegister() {
        String name  = nameField.getText().trim();
        String user  = userField.getText().trim();
        String email = emailField.getText().trim();
        String pass  = new String(passField.getPassword());
        String conf  = new String(confirmField.getPassword());
        String role  = (String) roleCombo.getSelectedItem();

        if (name.isEmpty() || user.isEmpty() || email.isEmpty() || pass.isEmpty()) {
            status("All fields are required", false); return; }
        if (user.length() < 4) {
            status("Username must be at least 4 characters", false); return; }
        if (!PasswordUtil.isValidEmail(email)) {
            status("Invalid email address", false); return; }
        if (!pass.equals(conf)) {
            status("Passwords do not match", false); return; }
        if (!PasswordUtil.isStrongPassword(pass)) {
            status("Password needs 8+ chars, uppercase, digit & special char", false); return; }
        if (userDAO.usernameExists(user)) {
            status("Username already taken", false); return; }
        if (userDAO.emailExists(email)) {
            status("Email already registered", false); return; }

        User.Role r = (role != null && role.startsWith("Analyst")) ? User.Role.ANALYST : User.Role.VIEWER;
        User newUser = new User(user, email, PasswordUtil.hashPassword(pass), name, r);
        if (userDAO.registerUser(newUser)) {
            status("Account created successfully! Redirecting...", true);
            javax.swing.Timer t = new javax.swing.Timer(1500, ev -> { frame.showLogin(); reset(); });
            t.setRepeats(false);
            t.start();
        } else {
            status("Registration failed. Try again.", false);
        }
    }

    private void status(String m, boolean ok) {
        statusLabel.setText(m);
        statusLabel.setForeground(ok ? AppTheme.GREEN : AppTheme.RED);
    }

    private void reset() {
        nameField.setText(""); userField.setText(""); emailField.setText("");
        passField.setText(""); confirmField.setText("");
        statusLabel.setText(" "); strengthBar.setValue(0); strengthLabel.setText("");
    }
}
