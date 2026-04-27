package gui;

import javax.swing.*;
import java.awt.*;

public class MainFrame extends JFrame {
    private CardLayout cards = new CardLayout();
    private JPanel root = new JPanel(cards);
    private LoginPanel loginPanel;
    private RegisterPanel registerPanel;
    private DashboardPanel dashPanel;

    public MainFrame() {
        setTitle("FakeDetect AI - Review Intelligence System");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1350, 820);
        setMinimumSize(new Dimension(1100, 700));
        setLocationRelativeTo(null);
        root.setBackground(AppTheme.BG_DARK);
        loginPanel    = new LoginPanel(this);
        registerPanel = new RegisterPanel(this);
        root.add(loginPanel,    "LOGIN");
        root.add(registerPanel, "REGISTER");
        add(root);
        showLogin();
        addWindowListener(new java.awt.event.WindowAdapter() {
            public void windowClosing(java.awt.event.WindowEvent e) {
                util.DatabaseConnection.getInstance().closeConnection();
            }
        });
    }

    public void showLogin()    { loginPanel.reset(); cards.show(root, "LOGIN");    setTitle("FakeDetect AI - Login"); }
    public void showRegister() { cards.show(root, "REGISTER"); setTitle("FakeDetect AI - Register"); }

    public void showDashboard() {
        if (dashPanel != null) root.remove(dashPanel);
        dashPanel = new DashboardPanel(this);
        root.add(dashPanel, "DASHBOARD");
        cards.show(root, "DASHBOARD");
        String uname = service.SessionManager.getInstance().getCurrentUser() != null
            ? service.SessionManager.getInstance().getCurrentUser().getUsername() : "User";
        setTitle("FakeDetect AI - Dashboard | " + uname);
    }
}
