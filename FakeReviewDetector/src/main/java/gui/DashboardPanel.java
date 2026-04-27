package gui;

import dao.*;
import model.*;
import service.*;

import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.*;
import java.time.*;
import java.time.format.*;
import java.util.*;
import java.util.List;

public class DashboardPanel extends JPanel {
    private MainFrame frame;
    private ReviewDAO          reviewDAO = new ReviewDAO();
    private DetectionResultDAO resultDAO = new DetectionResultDAO();
    private UserDAO            userDAO   = new UserDAO();
    private ReviewAnalysisService svc    = new ReviewAnalysisService();
    private SessionManager session       = SessionManager.getInstance();

    private JPanel contentArea;
    private List<JButton> navBtns = new ArrayList<>();

    public DashboardPanel(MainFrame frame) {
        this.frame = frame;
        setLayout(new BorderLayout(0, 0));
        setBackground(AppTheme.BG_DARK);
        add(buildTopBar(),  BorderLayout.NORTH);
        add(buildSidebar(), BorderLayout.WEST);
        contentArea = new JPanel(new BorderLayout());
        contentArea.setBackground(AppTheme.BG_DARK);
        add(contentArea, BorderLayout.CENTER);
        showHome();
    }

    // ═══════════════════════════════════════════════════════════════
    //  TOP BAR
    // ═══════════════════════════════════════════════════════════════
    private JPanel buildTopBar() {
        JPanel bar = new JPanel(new BorderLayout()) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setColor(new Color(11, 14, 28, 240));
                g2.fillRect(0, 0, getWidth(), getHeight());
                g2.setColor(AppTheme.BORDER);
                g2.drawLine(0, getHeight()-1, getWidth(), getHeight()-1);
                g2.dispose();
            }
        };
        bar.setOpaque(false);
        bar.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
        bar.setPreferredSize(new Dimension(0, 58));

        bar.add(AppTheme.label("FakeDetect AI  -  Dashboard", AppTheme.F_SUB, AppTheme.TEXT_WHITE), BorderLayout.WEST);

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 16, 0));
        right.setOpaque(false);

        // Live clock — use javax.swing.Timer explicitly to avoid ambiguity
        JLabel clock = AppTheme.label("", AppTheme.F_SMALL, AppTheme.TEXT_MUTED);
        javax.swing.Timer clockTimer = new javax.swing.Timer(1000, e ->
            clock.setText(LocalDateTime.now().format(DateTimeFormatter.ofPattern("EEE, dd MMM  HH:mm:ss"))));
        clockTimer.start();
        clock.setText(LocalDateTime.now().format(DateTimeFormatter.ofPattern("EEE, dd MMM  HH:mm:ss")));
        right.add(clock);

        User u = session.getCurrentUser();
        if (u != null) {
            String role = u.getRole().name();
            Color roleColor = "ADMIN".equals(role) ? AppTheme.ORANGE : "ANALYST".equals(role) ? AppTheme.CYAN : AppTheme.GREEN;
            JLabel chip = AppTheme.label("  " + u.getUsername() + "  [" + role + "]  ", AppTheme.F_SMALL, roleColor);
            chip.setBorder(BorderFactory.createCompoundBorder(
                new javax.swing.border.LineBorder(roleColor, 1, true),
                BorderFactory.createEmptyBorder(3, 6, 3, 6)));
            right.add(chip);
        }
        bar.add(right, BorderLayout.EAST);
        return bar;
    }

    // ═══════════════════════════════════════════════════════════════
    //  SIDEBAR
    // ═══════════════════════════════════════════════════════════════
    private JPanel buildSidebar() {
        JPanel side = new JPanel() {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setColor(AppTheme.BG_SIDEBAR);
                g2.fillRect(0, 0, getWidth(), getHeight());
                g2.setColor(AppTheme.BORDER);
                g2.drawLine(getWidth()-1, 0, getWidth()-1, getHeight());
                // purple glow top
                g2.setPaint(new GradientPaint(0, 0, new Color(139,92,246,30), 0, 200, new Color(0,0,0,0)));
                g2.fillRect(0, 0, getWidth(), 200);
                g2.dispose();
            }
        };
        side.setLayout(new BoxLayout(side, BoxLayout.Y_AXIS));
        side.setPreferredSize(new Dimension(230, 0));
        side.setOpaque(false);

        // Logo
        JPanel logo = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        logo.setOpaque(false);
        logo.setBorder(BorderFactory.createEmptyBorder(22, 16, 18, 16));
        logo.setMaximumSize(new Dimension(Integer.MAX_VALUE, 70));
        JLabel icon = new JLabel("🔍");
        icon.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 24));
        JLabel lt = AppTheme.label("FakeDetect AI", AppTheme.F_HEADER, AppTheme.TEXT_WHITE);
        logo.add(icon); logo.add(lt);
        side.add(logo);
        side.add(glowDiv());
        side.add(Box.createVerticalStrut(10));

        // Nav buttons
        String[][] navDefs = {
            {"Dashboard",        "home"},
            {"Analyze Review",   "analyze"},
            {"Analysis History", "history"},
            {"Manage Reviews",   "manage"},
            {"Statistics",       "stats"},
            {"User Accounts",    "users"},
            {"Settings",         "settings"},
        };

        boolean isAdmin = session.getCurrentUser() != null && session.getCurrentUser().getRole() == User.Role.ADMIN;

        for (int i = 0; i < navDefs.length; i++) {
            if (navDefs[i][1].equals("users") && !isAdmin) continue;
            final String key = navDefs[i][1];
            final String label = navDefs[i][0];
            JButton btn = navBtn(label, i == 0);
            navBtns.add(btn);
            btn.addActionListener(e -> { setActiveNav(btn); navigate(key); });
            side.add(btn);
        }

        side.add(Box.createVerticalGlue());
        side.add(glowDiv());

        JButton logout = navBtn("Logout", false);
        logout.setForeground(AppTheme.RED);
        logout.addActionListener(e -> doLogout());
        side.add(logout);

        // User info strip
        User u = session.getCurrentUser();
        if (u != null) {
            JPanel ui = new JPanel();
            ui.setLayout(new BoxLayout(ui, BoxLayout.Y_AXIS));
            ui.setOpaque(false);
            ui.setBorder(BorderFactory.createEmptyBorder(8, 20, 14, 20));
            ui.setMaximumSize(new Dimension(Integer.MAX_VALUE, 52));
            JLabel nm = AppTheme.label(u.getFullName(), AppTheme.F_SMALL, AppTheme.TEXT_WHITE);
            JLabel em = AppTheme.label(u.getEmail(),    AppTheme.F_TINY,  AppTheme.TEXT_FAINT);
            nm.setAlignmentX(LEFT_ALIGNMENT);
            em.setAlignmentX(LEFT_ALIGNMENT);
            ui.add(nm); ui.add(em);
            side.add(ui);
        }
        return side;
    }

    private JButton navBtn(String text, boolean active) {
        JButton b = new JButton(text) {
            @Override protected void paintComponent(Graphics g) {
                boolean a = Boolean.TRUE.equals(getClientProperty("active"));
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                if (a) {
                    g2.setPaint(new GradientPaint(0, 0, new Color(139,92,246,50), getWidth(), 0, new Color(34,211,238,20)));
                    g2.fillRoundRect(6, 2, getWidth()-12, getHeight()-4, 10, 10);
                    g2.setColor(AppTheme.PURPLE);
                    g2.fillRoundRect(0, 6, 4, getHeight()-12, 4, 4);
                } else if (getModel().isRollover()) {
                    g2.setColor(new Color(255,255,255,8));
                    g2.fillRoundRect(6, 2, getWidth()-12, getHeight()-4, 10, 10);
                }
                g2.dispose();
                super.paintComponent(g);
            }
        };
        b.putClientProperty("active", active);
        b.setFont(AppTheme.F_BODY);
        b.setForeground(active ? AppTheme.TEXT_WHITE : AppTheme.TEXT_MUTED);
        b.setHorizontalAlignment(SwingConstants.LEFT);
        b.setOpaque(false); b.setContentAreaFilled(false);
        b.setBorderPainted(false); b.setFocusPainted(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        b.setBorder(BorderFactory.createEmptyBorder(0, 20, 0, 12));
        return b;
    }

    private void setActiveNav(JButton active) {
        for (JButton b : navBtns) {
            boolean isActive = (b == active);
            b.putClientProperty("active", isActive);
            b.setForeground(isActive ? AppTheme.TEXT_WHITE : AppTheme.TEXT_MUTED);
            b.repaint();
        }
    }

    private void navigate(String key) {
        switch (key) {
            case "home":     showHome();     break;
            case "analyze":  showAnalyze();  break;
            case "history":  showHistory();  break;
            case "manage":   showManage();   break;
            case "stats":    showStats();    break;
            case "users":    showUsers();    break;
            case "settings": showSettings(); break;
        }
    }

    private JSeparator glowDiv() {
        JSeparator s = new JSeparator() {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                // Use two GradientPaint calls instead of 3-arg
                g2.setPaint(new GradientPaint(0, 0, new Color(0,0,0,0), getWidth()/2f, 0, AppTheme.PURPLE));
                g2.fillRect(0, 0, getWidth()/2, getHeight());
                g2.setPaint(new GradientPaint(getWidth()/2f, 0, AppTheme.PURPLE, getWidth(), 0, new Color(0,0,0,0)));
                g2.fillRect(getWidth()/2, 0, getWidth()/2, getHeight());
                g2.dispose();
            }
        };
        s.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1));
        return s;
    }

    private void setContent(JPanel p) {
        contentArea.removeAll();
        contentArea.add(p, BorderLayout.CENTER);
        contentArea.revalidate();
        contentArea.repaint();
    }

    // ═══════════════════════════════════════════════════════════════
    //  HOME DASHBOARD
    // ═══════════════════════════════════════════════════════════════
    private void showHome() {
        JPanel p = new JPanel(new BorderLayout(0, 20));
        p.setBackground(AppTheme.BG_DARK);
        p.setBorder(BorderFactory.createEmptyBorder(28, 28, 28, 28));

        // Header
        JPanel hdr = new JPanel(new BorderLayout());
        hdr.setOpaque(false);
        JPanel titleBlock = new JPanel(new GridLayout(2, 1, 0, 3));
        titleBlock.setOpaque(false);
        String name = session.getCurrentUser() != null ? session.getCurrentUser().getFullName() : "User";
        titleBlock.add(AppTheme.label("Welcome back, " + name + "!", AppTheme.F_TITLE, AppTheme.TEXT_WHITE));
        titleBlock.add(AppTheme.label("Here is your review analysis overview for today.", AppTheme.F_SMALL, AppTheme.TEXT_MUTED));
        hdr.add(titleBlock, BorderLayout.WEST);
        JButton qBtn = AppTheme.primaryBtn("+ Quick Analyze");
        qBtn.addActionListener(e -> { setActiveNav(navBtns.size()>1?navBtns.get(1):null); showAnalyze(); });
        hdr.add(qBtn, BorderLayout.EAST);
        p.add(hdr, BorderLayout.NORTH);

        // Stats
        int total    = reviewDAO.getTotalReviews();
        int analyzed = resultDAO.getTotalAnalyzed();
        int fakes    = resultDAO.getFakeCount();
        int genuine  = analyzed - fakes;
        double avg   = resultDAO.getAverageFakeScore();
        double acc   = analyzed > 0 ? (double) genuine / analyzed * 100 : 0;

        JPanel statsGrid = new JPanel(new GridLayout(2, 3, 16, 16));
        statsGrid.setOpaque(false);
        statsGrid.add(statCard("Total Reviews",  String.valueOf(total),                "All submitted",       AppTheme.CYAN,   AppTheme.BLUE));
        statsGrid.add(statCard("Analyzed",       String.valueOf(analyzed),             "Results available",   AppTheme.PURPLE, AppTheme.PINK));
        statsGrid.add(statCard("Fake Detected",  String.valueOf(fakes),                "Suspicious reviews",  AppTheme.RED,    AppTheme.ORANGE));
        statsGrid.add(statCard("Genuine",        String.valueOf(genuine),              "Authentic reviews",   AppTheme.GREEN,  AppTheme.CYAN));
        statsGrid.add(statCard("Avg Fake Score", String.format("%.1f%%", avg),         "Mean confidence",     AppTheme.ORANGE, AppTheme.PINK));
        statsGrid.add(statCard("Accuracy",       String.format("%.0f%%", acc),         "Detection rate",      AppTheme.PINK,   AppTheme.PURPLE));

        JPanel bottom = new JPanel(new GridLayout(1, 2, 16, 0));
        bottom.setOpaque(false);
        bottom.add(buildRecentTable());
        bottom.add(buildQuickCard());

        JPanel center = new JPanel(new BorderLayout(0, 16));
        center.setOpaque(false);
        center.add(statsGrid, BorderLayout.NORTH);
        center.add(bottom,    BorderLayout.CENTER);
        p.add(center, BorderLayout.CENTER);
        setContent(p);
    }

    private JPanel statCard(String label, String value, String sub, Color c1, Color c2) {
        JPanel card = new JPanel() {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(AppTheme.BG_CARD);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 16, 16);
                g2.setPaint(new GradientPaint(0, 0, new Color(c1.getRed(),c1.getGreen(),c1.getBlue(),20), getWidth(), 0, new Color(0,0,0,0)));
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 16, 16);
                g2.setPaint(new GradientPaint(0, 0, c1, getWidth(), 0, c2));
                g2.fillRoundRect(0, 0, getWidth(), 5, 4, 4);
                g2.setColor(AppTheme.BORDER);
                g2.drawRoundRect(0, 0, getWidth()-1, getHeight()-1, 16, 16);
                g2.dispose();
            }
        };
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setOpaque(false);
        card.setBorder(BorderFactory.createEmptyBorder(18, 18, 18, 18));

        JLabel val = new JLabel(value);
        val.setFont(new Font("Segoe UI", Font.BOLD, 28));
        val.setForeground(c1); val.setAlignmentX(LEFT_ALIGNMENT);
        JLabel lbl = AppTheme.label(label, AppTheme.F_SUB,  AppTheme.TEXT_WHITE); lbl.setAlignmentX(LEFT_ALIGNMENT);
        JLabel sb  = AppTheme.label(sub,   AppTheme.F_TINY, AppTheme.TEXT_MUTED); sb.setAlignmentX(LEFT_ALIGNMENT);

        card.add(val); card.add(lbl); card.add(sb);
        return card;
    }

    private JPanel buildRecentTable() {
        JPanel card = AppTheme.card();
        card.setLayout(new BorderLayout(0, 12));
        card.add(AppTheme.label("Recent Analyses", AppTheme.F_HEADER, AppTheme.TEXT_WHITE), BorderLayout.NORTH);

        String[] cols = {"Product", "Reviewer", "Score", "Verdict", "Time"};
        DefaultTableModel mdl = new DefaultTableModel(cols, 0) { public boolean isCellEditable(int r, int c) { return false; } };
        List<DetectionResult> results = resultDAO.getAllResults();
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("HH:mm, MMM d");
        for (DetectionResult dr : results.subList(0, Math.min(6, results.size()))) {
            Review rv = reviewDAO.getById(dr.getReviewId());
            mdl.addRow(new Object[]{
                rv != null ? trunc(rv.getProductName(), 18) : "N/A",
                rv != null ? rv.getReviewerName() : "N/A",
                String.format("%.0f%%", dr.getFakeScore()),
                dr.isFake() ? "FAKE" : "GENUINE",
                dr.getAnalyzedAt() != null ? dr.getAnalyzedAt().format(fmt) : "N/A"
            });
        }
        JTable t = new JTable(mdl);
        AppTheme.styleTable(t);
        t.setDefaultRenderer(Object.class, new RowRenderer());
        card.add(AppTheme.scroll(t), BorderLayout.CENTER);
        return card;
    }

    private JPanel buildQuickCard() {
        JPanel card = AppTheme.card();
        card.setLayout(new BorderLayout(0, 12));
        card.add(AppTheme.label("Quick Analyze", AppTheme.F_HEADER, AppTheme.TEXT_WHITE), BorderLayout.NORTH);

        JPanel form = new JPanel(new GridLayout(0, 1, 0, 8));
        form.setOpaque(false);
        form.add(AppTheme.fieldLabel("Product Name"));
        JTextField prod = AppTheme.textField();
        form.add(prod);
        form.add(AppTheme.fieldLabel("Review Text"));
        JTextArea txt = AppTheme.textArea(4);
        JScrollPane sp = AppTheme.scroll(txt);
        sp.setBorder(new javax.swing.border.LineBorder(AppTheme.BORDER, 1, true));
        form.add(sp);
        card.add(form, BorderLayout.CENTER);

        JPanel bot = new JPanel(new BorderLayout(8, 0));
        bot.setOpaque(false);
        JLabel result = AppTheme.label("Enter details above and click Analyze", AppTheme.F_SMALL, AppTheme.TEXT_MUTED);
        JButton go = AppTheme.primaryBtn("Analyze");
        go.setPreferredSize(new Dimension(100, 40));
        bot.add(result, BorderLayout.CENTER);
        bot.add(go, BorderLayout.EAST);
        card.add(bot, BorderLayout.SOUTH);

        go.addActionListener(e -> {
            if (prod.getText().trim().isEmpty() || txt.getText().trim().isEmpty()) {
                result.setText("Fill in product name and review text first");
                result.setForeground(AppTheme.ORANGE); return;
            }
            Review rv = new Review.Builder()
                .productName(prod.getText().trim())
                .reviewerName("QuickAnalyze")
                .reviewText(txt.getText().trim())
                .rating(3)
                .submittedBy(session.getCurrentUser() != null ? session.getCurrentUser().getUserId() : 1)
                .reviewDate(LocalDate.now()).build();
            int rid = reviewDAO.saveReview(rv);
            rv.setReviewId(rid);
            int uid = session.getCurrentUser() != null ? session.getCurrentUser().getUserId() : 1;
            DetectionResult dr = svc.analyzeReview(rv, uid);
            resultDAO.saveResult(dr);
            boolean fake = dr.isFake();
            result.setText((fake ? "FAKE " : "GENUINE ") + String.format("%.1f%%", dr.getFakeScore()) + " | " + dr.getConfidenceLevel() + " confidence");
            result.setForeground(fake ? AppTheme.RED : AppTheme.GREEN);
            prod.setText(""); txt.setText("");
        });
        return card;
    }

    // ═══════════════════════════════════════════════════════════════
    //  ANALYZE VIEW
    // ═══════════════════════════════════════════════════════════════
    private void showAnalyze() {
        JPanel p = new JPanel(new BorderLayout(0, 20));
        p.setBackground(AppTheme.BG_DARK);
        p.setBorder(BorderFactory.createEmptyBorder(28, 28, 28, 28));
        p.add(pageHdr("Analyze Review", "Paste any review text — get instant AI fake detection with 12 algorithms"), BorderLayout.NORTH);

        JPanel main = new JPanel(new GridLayout(1, 2, 20, 0));
        main.setOpaque(false);

        // Form card
        JPanel formCard = AppTheme.card();
        formCard.setLayout(new GridBagLayout());
        GridBagConstraints gc = new GridBagConstraints();
        gc.fill = GridBagConstraints.HORIZONTAL; gc.weightx = 1; gc.gridwidth = 2;

        JTextField prodF = AppTheme.textField(); prodF.setPreferredSize(new Dimension(0, 44));
        JTextField revF  = AppTheme.textField(); revF.setPreferredSize(new Dimension(0, 44));
        JComboBox<String>  platCb = AppTheme.combo("Amazon","Flipkart","Apple Store","Google Play","Yelp","TripAdvisor","Other");
        JComboBox<Integer> ratCb  = new JComboBox<>(new Integer[]{1,2,3,4,5});
        ratCb.setSelectedIndex(4); ratCb.setBackground(AppTheme.BG_INPUT); ratCb.setForeground(AppTheme.TEXT_WHITE);
        JTextArea revTxt  = AppTheme.textArea(7);
        JScrollPane revSp = AppTheme.scroll(revTxt);
        revSp.setBorder(new javax.swing.border.LineBorder(AppTheme.BORDER, 1, true));
        revSp.setPreferredSize(new Dimension(0, 140));

        int row = 0;
        gc.gridy = row++; gc.insets = new Insets(4, 0, 3, 0);
        formCard.add(AppTheme.fieldLabel("PRODUCT NAME"), gc);
        gc.gridy = row++; gc.insets = new Insets(0, 0, 8, 0);
        formCard.add(prodF, gc);

        gc.gridy = row++; gc.insets = new Insets(4, 0, 3, 0);
        formCard.add(AppTheme.fieldLabel("REVIEWER NAME"), gc);
        gc.gridy = row++; gc.insets = new Insets(0, 0, 8, 0);
        formCard.add(revF, gc);

        gc.gridy = row; gc.gridwidth = 1; gc.weightx = 0.5; gc.insets = new Insets(4, 0, 3, 8);
        formCard.add(AppTheme.fieldLabel("PLATFORM"), gc);
        gc.gridx = 1; gc.insets = new Insets(4, 8, 3, 0);
        formCard.add(AppTheme.fieldLabel("RATING (1-5)"), gc);
        gc.gridx = 0; gc.gridy = ++row; gc.insets = new Insets(0, 0, 8, 8);
        platCb.setPreferredSize(new Dimension(0, 44));
        formCard.add(platCb, gc);
        gc.gridx = 1; gc.insets = new Insets(0, 8, 8, 0);
        ratCb.setPreferredSize(new Dimension(0, 44));
        formCard.add(ratCb, gc);
        row++;

        gc.gridx = 0; gc.gridy = row++; gc.gridwidth = 2; gc.weightx = 1; gc.insets = new Insets(8, 0, 3, 0);
        formCard.add(AppTheme.fieldLabel("REVIEW TEXT"), gc);
        gc.gridy = row++; gc.fill = GridBagConstraints.BOTH; gc.weighty = 1; gc.insets = new Insets(0, 0, 10, 0);
        formCard.add(revSp, gc);

        gc.gridy = row; gc.fill = GridBagConstraints.HORIZONTAL; gc.weighty = 0;
        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        btnRow.setOpaque(false);
        JButton clearBtn   = AppTheme.secondaryBtn("Clear");
        JButton analyzeBtn = AppTheme.primaryBtn("Analyze Now");
        btnRow.add(clearBtn); btnRow.add(analyzeBtn);
        formCard.add(btnRow, gc);
        main.add(formCard);

        // Result card
        JPanel resultCard = AppTheme.card();
        resultCard.setLayout(new BorderLayout(0, 12));
        resultCard.add(AppTheme.label("Analysis Result", AppTheme.F_HEADER, AppTheme.TEXT_WHITE), BorderLayout.NORTH);
        JPanel resultHolder = new JPanel(new BorderLayout());
        resultHolder.setOpaque(false);
        JLabel ph = AppTheme.label("Results will appear here after you click Analyze...", AppTheme.F_BODY, AppTheme.TEXT_FAINT);
        ph.setHorizontalAlignment(SwingConstants.CENTER);
        ph.setBorder(BorderFactory.createEmptyBorder(60, 20, 60, 20));
        resultHolder.add(ph, BorderLayout.CENTER);
        resultCard.add(resultHolder, BorderLayout.CENTER);
        main.add(resultCard);
        p.add(main, BorderLayout.CENTER);

        clearBtn.addActionListener(e -> { prodF.setText(""); revF.setText(""); revTxt.setText(""); });

        analyzeBtn.addActionListener(e -> {
            if (prodF.getText().trim().isEmpty() || revTxt.getText().trim().isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please fill in Product Name and Review Text.", "Missing Fields", JOptionPane.WARNING_MESSAGE);
                return;
            }
            analyzeBtn.setEnabled(false); analyzeBtn.setText("Analyzing...");
            Review rv = new Review.Builder()
                .productName(prodF.getText().trim())
                .reviewerName(revF.getText().trim().isEmpty() ? "Anonymous" : revF.getText().trim())
                .reviewText(revTxt.getText().trim())
                .rating((Integer) ratCb.getSelectedItem())
                .sourcePlatform((String) platCb.getSelectedItem())
                .reviewDate(LocalDate.now())
                .submittedBy(session.getCurrentUser() != null ? session.getCurrentUser().getUserId() : 1)
                .build();

            new SwingWorker<DetectionResult, Void>() {
                protected DetectionResult doInBackground() {
                    int rid = reviewDAO.saveReview(rv); rv.setReviewId(rid);
                    int uid = session.getCurrentUser() != null ? session.getCurrentUser().getUserId() : 1;
                    DetectionResult dr = svc.analyzeReview(rv, uid);
                    resultDAO.saveResult(dr);
                    return dr;
                }
                protected void done() {
                    try {
                        DetectionResult dr = get();
                        resultHolder.removeAll();
                        resultHolder.add(buildResultDisplay(dr), BorderLayout.CENTER);
                        resultHolder.revalidate(); resultHolder.repaint();
                    } catch (Exception ex) {
                        JOptionPane.showMessageDialog(DashboardPanel.this, "Error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                    } finally { analyzeBtn.setEnabled(true); analyzeBtn.setText("Analyze Now"); }
                }
            }.execute();
        });
        setContent(p);
    }

    private JPanel buildResultDisplay(DetectionResult dr) {
        JPanel p = new JPanel();
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setOpaque(false);
        boolean fake = dr.isFake();
        Color mainC = fake ? AppTheme.RED : AppTheme.GREEN;

        // Verdict box
        JPanel verdict = new JPanel() {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setPaint(new GradientPaint(0, 0, new Color(mainC.getRed(),mainC.getGreen(),mainC.getBlue(),30), 0, getHeight(), new Color(0,0,0,0)));
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 14, 14);
                g2.setColor(mainC); g2.setStroke(new BasicStroke(1.5f));
                g2.drawRoundRect(1, 1, getWidth()-2, getHeight()-2, 14, 14);
                g2.dispose();
            }
        };
        verdict.setLayout(new GridLayout(1, 3, 10, 0));
        verdict.setOpaque(false);
        verdict.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));
        verdict.setAlignmentX(LEFT_ALIGNMENT);
        verdict.setMaximumSize(new Dimension(Integer.MAX_VALUE, 90));

        Color confColor = dr.getConfidenceLevel() == DetectionResult.ConfidenceLevel.HIGH ? AppTheme.RED :
                          dr.getConfidenceLevel() == DetectionResult.ConfidenceLevel.MEDIUM ? AppTheme.ORANGE : AppTheme.GREEN;
        verdict.add(metricBlock(ReviewAnalysisService.getVerdictText(dr), "VERDICT",    mainC));
        verdict.add(metricBlock(String.format("%.1f%%", dr.getFakeScore()), "FAKE SCORE", fake ? AppTheme.ORANGE : AppTheme.CYAN));
        verdict.add(metricBlock(dr.getConfidenceLevel().name(), "CONFIDENCE", confColor));
        p.add(verdict);
        p.add(Box.createVerticalStrut(14));

        // Score bar
        JPanel barP = new JPanel(new BorderLayout(8, 4));
        barP.setOpaque(false); barP.setAlignmentX(LEFT_ALIGNMENT);
        barP.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        barP.add(AppTheme.label("Fake Probability Score", AppTheme.F_SMALL, AppTheme.TEXT_MUTED), BorderLayout.NORTH);
        JProgressBar bar = new JProgressBar(0, 100);
        bar.setValue((int) dr.getFakeScore());
        bar.setStringPainted(true);
        bar.setString(String.format("%.1f%%", dr.getFakeScore()));
        bar.setPreferredSize(new Dimension(0, 16));
        bar.setBorderPainted(false);
        bar.setBackground(AppTheme.BG_INPUT);
        bar.setForeground(fake ? AppTheme.RED : AppTheme.GREEN);
        bar.setFont(AppTheme.F_TINY);
        barP.add(bar, BorderLayout.CENTER);
        p.add(barP);
        p.add(Box.createVerticalStrut(14));

        // Threshold info
        JLabel thresh = AppTheme.label("Detection threshold: 45%  |  Score >= 45% = FAKE  |  Score < 45% = GENUINE",
            AppTheme.F_TINY, AppTheme.TEXT_FAINT);
        thresh.setAlignmentX(LEFT_ALIGNMENT);
        p.add(thresh);
        p.add(Box.createVerticalStrut(12));

        // Flags
        if (!dr.getFlags().isEmpty()) {
            p.add(AppTheme.label("Detection Flags (" + dr.getFlags().size() + " issues found):", AppTheme.F_SUB, AppTheme.ORANGE));
            p.add(Box.createVerticalStrut(6));
            for (String flag : dr.getFlags()) {
                JLabel fl = AppTheme.label(flag, AppTheme.F_SMALL, AppTheme.TEXT_MUTED);
                fl.setAlignmentX(LEFT_ALIGNMENT);
                fl.setBorder(BorderFactory.createEmptyBorder(0, 8, 3, 0));
                p.add(fl);
            }
        } else {
            p.add(AppTheme.label("No suspicious flags detected — review appears genuine.", AppTheme.F_SMALL, AppTheme.GREEN));
        }
        return p;
    }

    private JPanel metricBlock(String val, String lbl, Color c) {
        JPanel bp = new JPanel();
        bp.setLayout(new BoxLayout(bp, BoxLayout.Y_AXIS));
        bp.setOpaque(false);
        JLabel vl = new JLabel(val);
        vl.setFont(new Font("Segoe UI", Font.BOLD, 14));
        vl.setForeground(c); vl.setAlignmentX(LEFT_ALIGNMENT);
        JLabel ll = AppTheme.label(lbl, AppTheme.F_TINY, AppTheme.TEXT_FAINT);
        ll.setAlignmentX(LEFT_ALIGNMENT);
        bp.add(vl); bp.add(ll);
        return bp;
    }

    // ═══════════════════════════════════════════════════════════════
    //  HISTORY
    // ═══════════════════════════════════════════════════════════════
    private void showHistory() {
        JPanel p = basePanel("Analysis History", "Complete log of all fake review detections");
        JPanel card = AppTheme.card();
        card.setLayout(new BorderLayout(0, 12));

        JPanel filterBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        filterBar.setOpaque(false);
        JComboBox<String> filter = AppTheme.combo("All Results","Fake Only","Genuine Only","High Confidence");
        filterBar.add(AppTheme.label("Filter:", AppTheme.F_SUB, AppTheme.TEXT_MUTED));
        filterBar.add(filter);
        JLabel cnt = AppTheme.label("", AppTheme.F_SMALL, AppTheme.TEXT_MUTED);
        filterBar.add(cnt);
        card.add(filterBar, BorderLayout.NORTH);

        String[] cols = {"#","Product","Reviewer","Rating","Score","Verdict","Confidence","Flags","Date"};
        DefaultTableModel mdl = new DefaultTableModel(cols, 0) { public boolean isCellEditable(int r, int c) { return false; } };
        List<DetectionResult> all = resultDAO.getAllResults();
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd MMM, HH:mm");

        Runnable load = () -> {
            mdl.setRowCount(0);
            String sel = (String) filter.getSelectedItem();
            for (DetectionResult dr : all) {
                if ("Fake Only".equals(sel)        && !dr.isFake()) continue;
                if ("Genuine Only".equals(sel)     &&  dr.isFake()) continue;
                if ("High Confidence".equals(sel)  &&  dr.getConfidenceLevel() != DetectionResult.ConfidenceLevel.HIGH) continue;
                Review rv = reviewDAO.getById(dr.getReviewId());
                mdl.addRow(new Object[]{
                    dr.getResultId(),
                    rv != null ? trunc(rv.getProductName(), 20) : "N/A",
                    rv != null ? rv.getReviewerName() : "N/A",
                    rv != null ? rv.getRating() + " star" : "N/A",
                    String.format("%.1f%%", dr.getFakeScore()),
                    dr.isFake() ? "FAKE" : "GENUINE",
                    dr.getConfidenceLevel().name(),
                    dr.getFlags().size() + " flag(s)",
                    dr.getAnalyzedAt() != null ? dr.getAnalyzedAt().format(fmt) : "N/A"
                });
            }
            cnt.setText("Showing " + mdl.getRowCount() + " records");
        };
        load.run();
        filter.addActionListener(e -> load.run());

        JTable t = new JTable(mdl);
        AppTheme.styleTable(t);
        t.setDefaultRenderer(Object.class, new RowRenderer());
        card.add(AppTheme.scroll(t), BorderLayout.CENTER);

        JPanel bot = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        bot.setOpaque(false);
        JButton exp = AppTheme.secondaryBtn("Export to CSV");
        exp.addActionListener(e -> exportCSV(all));
        bot.add(exp);
        card.add(bot, BorderLayout.SOUTH);

        p.add(card, BorderLayout.CENTER);
        setContent(p);
    }

    // ═══════════════════════════════════════════════════════════════
    //  MANAGE REVIEWS
    // ═══════════════════════════════════════════════════════════════
    private void showManage() {
        JPanel p = basePanel("Manage Reviews", "View, search and delete reviews from the system");
        JPanel card = AppTheme.card();
        card.setLayout(new BorderLayout(0, 12));

        JPanel searchBar = new JPanel(new BorderLayout(10, 0));
        searchBar.setOpaque(false);
        JTextField searchF = AppTheme.textField();
        searchF.setPreferredSize(new Dimension(0, 42));
        JButton sb = AppTheme.primaryBtn("Search");
        JButton rb = AppTheme.secondaryBtn("Refresh");
        JPanel sbBtns = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        sbBtns.setOpaque(false);
        sbBtns.add(sb); sbBtns.add(rb);
        searchBar.add(searchF, BorderLayout.CENTER);
        searchBar.add(sbBtns, BorderLayout.EAST);
        card.add(searchBar, BorderLayout.NORTH);

        String[] cols = {"ID","Product","Reviewer","Rating","Platform","Review Preview","Date"};
        DefaultTableModel mdl = new DefaultTableModel(cols, 0) { public boolean isCellEditable(int r, int c) { return false; } };
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd MMM yyyy");

        Runnable load = () -> {
            mdl.setRowCount(0);
            String q = searchF.getText().trim();
            List<Review> list = q.isEmpty() ? reviewDAO.getAllReviews() : reviewDAO.searchByProduct(q);
            for (Review rv : list) {
                String prev = rv.getReviewText().length() > 55 ? rv.getReviewText().substring(0, 55) + "..." : rv.getReviewText();
                mdl.addRow(new Object[]{
                    rv.getReviewId(), trunc(rv.getProductName(), 22), rv.getReviewerName(),
                    rv.getRating() + " star", rv.getSourcePlatform(), prev,
                    rv.getReviewDate() != null ? rv.getReviewDate().format(fmt) : "N/A"
                });
            }
        };
        load.run();
        sb.addActionListener(e -> load.run());
        rb.addActionListener(e -> { searchF.setText(""); load.run(); });

        JTable table = new JTable(mdl);
        AppTheme.styleTable(table);
        card.add(AppTheme.scroll(table), BorderLayout.CENTER);

        JPanel bot = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 8));
        bot.setOpaque(false);
        JButton analyzeSelBtn = AppTheme.successBtn("Analyze Selected");
        JButton delBtn        = AppTheme.dangerBtn("Delete Selected");
        bot.add(analyzeSelBtn); bot.add(delBtn);
        card.add(bot, BorderLayout.SOUTH);

        delBtn.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row < 0) { JOptionPane.showMessageDialog(this, "Select a review first."); return; }
            int id = (int) mdl.getValueAt(row, 0);
            if (JOptionPane.showConfirmDialog(this, "Delete review #" + id + " and all related results?",
                    "Confirm Delete", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
                reviewDAO.deleteReview(id); load.run();
            }
        });

        analyzeSelBtn.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row < 0) { JOptionPane.showMessageDialog(this, "Select a review first."); return; }
            int id = (int) mdl.getValueAt(row, 0);
            Review rv = reviewDAO.getById(id);
            if (rv != null) {
                int uid = session.getCurrentUser() != null ? session.getCurrentUser().getUserId() : 1;
                DetectionResult dr = svc.analyzeReview(rv, uid);
                resultDAO.saveResult(dr);
                JOptionPane.showMessageDialog(this,
                    "Verdict: " + (dr.isFake() ? "FAKE" : "GENUINE") +
                    "\nFake Score: " + String.format("%.1f%%", dr.getFakeScore()) +
                    "\nConfidence: " + dr.getConfidenceLevel() +
                    "\nFlags found: " + dr.getFlags().size(),
                    "Analysis Result", JOptionPane.INFORMATION_MESSAGE);
            }
        });
        p.add(card, BorderLayout.CENTER);
        setContent(p);
    }

    // ═══════════════════════════════════════════════════════════════
    //  STATISTICS
    // ═══════════════════════════════════════════════════════════════
    private void showStats() {
        JPanel p = basePanel("Statistics", "Deep insights into your review analysis data");
        JPanel grid = new JPanel(new GridLayout(2, 2, 16, 16));
        grid.setOpaque(false);
        grid.add(platformStats());
        grid.add(scoreDistribution());
        grid.add(confidenceBreakdown());
        grid.add(topFakeProducts());
        p.add(grid, BorderLayout.CENTER);
        setContent(p);
    }

    private JPanel platformStats() {
        JPanel card = AppTheme.card();
        card.setLayout(new BorderLayout(0, 12));
        card.add(AppTheme.label("Reviews by Platform", AppTheme.F_HEADER, AppTheme.TEXT_WHITE), BorderLayout.NORTH);
        Map<String,Integer> counts = new LinkedHashMap<>();
        for (Review rv : reviewDAO.getAllReviews())
            counts.merge(rv.getSourcePlatform() != null ? rv.getSourcePlatform() : "Unknown", 1, Integer::sum);
        JPanel bars = barPanel(counts, new Color[]{AppTheme.PURPLE,AppTheme.CYAN,AppTheme.GREEN,AppTheme.ORANGE,AppTheme.PINK,AppTheme.BLUE});
        card.add(bars, BorderLayout.CENTER);
        return card;
    }

    private JPanel scoreDistribution() {
        JPanel card = AppTheme.card();
        card.setLayout(new BorderLayout(0, 12));
        card.add(AppTheme.label("Score Distribution", AppTheme.F_HEADER, AppTheme.TEXT_WHITE), BorderLayout.NORTH);
        int[] b = new int[5];
        for (DetectionResult dr : resultDAO.getAllResults()) b[Math.min(4,(int)(dr.getFakeScore()/20))]++;
        Map<String,Integer> m = new LinkedHashMap<>();
        String[] lbls = {"0-20%","20-40%","40-60%","60-80%","80-100%"};
        for (int i = 0; i < 5; i++) m.put(lbls[i], b[i]);
        card.add(barPanel(m, new Color[]{AppTheme.GREEN,AppTheme.CYAN,AppTheme.ORANGE,AppTheme.RED_DARK,AppTheme.RED}), BorderLayout.CENTER);
        return card;
    }

    private JPanel confidenceBreakdown() {
        JPanel card = AppTheme.card();
        card.setLayout(new BorderLayout(0, 12));
        card.add(AppTheme.label("Confidence Breakdown", AppTheme.F_HEADER, AppTheme.TEXT_WHITE), BorderLayout.NORTH);
        int hi = 0, med = 0, lo = 0;
        for (DetectionResult dr : resultDAO.getAllResults()) {
            if (dr.getConfidenceLevel() == DetectionResult.ConfidenceLevel.HIGH)   hi++;
            else if (dr.getConfidenceLevel() == DetectionResult.ConfidenceLevel.MEDIUM) med++;
            else lo++;
        }
        int tot = hi + med + lo;
        JPanel inner = new JPanel(new GridLayout(3, 1, 0, 12));
        inner.setOpaque(false);
        inner.add(confRow("HIGH Confidence",   hi,  tot, AppTheme.RED));
        inner.add(confRow("MEDIUM Confidence", med, tot, AppTheme.ORANGE));
        inner.add(confRow("LOW Confidence",    lo,  tot, AppTheme.GREEN));
        card.add(inner, BorderLayout.CENTER);
        return card;
    }

    private JPanel topFakeProducts() {
        JPanel card = AppTheme.card();
        card.setLayout(new BorderLayout(0, 12));
        card.add(AppTheme.label("Top Flagged Products", AppTheme.F_HEADER, AppTheme.TEXT_WHITE), BorderLayout.NORTH);
        Map<String,Integer> m = new LinkedHashMap<>();
        for (DetectionResult dr : resultDAO.getAllResults()) {
            if (dr.isFake()) {
                Review rv = reviewDAO.getById(dr.getReviewId());
                if (rv != null) m.merge(rv.getProductName(), 1, Integer::sum);
            }
        }
        JPanel list = new JPanel();
        list.setLayout(new BoxLayout(list, BoxLayout.Y_AXIS));
        list.setOpaque(false);
        m.entrySet().stream().sorted((a,b2)->b2.getValue()-a.getValue()).limit(6).forEach(e -> {
            JPanel row = new JPanel(new BorderLayout()); row.setOpaque(false);
            row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 28));
            row.add(AppTheme.label(trunc(e.getKey(), 24), AppTheme.F_SMALL, AppTheme.TEXT_WHITE), BorderLayout.WEST);
            row.add(AppTheme.label(e.getValue() + " fake(s)", AppTheme.F_SMALL, AppTheme.RED), BorderLayout.EAST);
            list.add(row); list.add(Box.createVerticalStrut(6));
        });
        if (m.isEmpty()) list.add(AppTheme.label("No fake reviews detected yet.", AppTheme.F_BODY, AppTheme.TEXT_FAINT));
        card.add(list, BorderLayout.CENTER);
        return card;
    }

    private JPanel barPanel(Map<String,Integer> data, Color[] colors) {
        JPanel p = new JPanel(); p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS)); p.setOpaque(false);
        int max = data.values().stream().mapToInt(i->i).max().orElse(1);
        int ci = 0;
        for (Map.Entry<String,Integer> e : data.entrySet()) {
            JPanel row = new JPanel(new BorderLayout(8, 0)); row.setOpaque(false);
            row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 28));
            JLabel lbl = AppTheme.label(e.getKey(), AppTheme.F_SMALL, AppTheme.TEXT_WHITE);
            lbl.setPreferredSize(new Dimension(90, 20));
            JProgressBar bar = new JProgressBar(0, 100); bar.setValue(max>0?e.getValue()*100/max:0);
            bar.setBorderPainted(false); bar.setBackground(AppTheme.BG_INPUT);
            bar.setForeground(colors[ci % colors.length]); bar.setPreferredSize(new Dimension(0, 16));
            JLabel cnt = AppTheme.label(String.valueOf(e.getValue()), AppTheme.F_SMALL, colors[ci%colors.length]);
            cnt.setPreferredSize(new Dimension(28, 20));
            row.add(lbl, BorderLayout.WEST); row.add(bar, BorderLayout.CENTER); row.add(cnt, BorderLayout.EAST);
            p.add(row); p.add(Box.createVerticalStrut(8)); ci++;
        }
        return p;
    }

    private JPanel confRow(String lbl, int val, int tot, Color c) {
        JPanel r = new JPanel(new BorderLayout(0, 4)); r.setOpaque(false);
        JPanel top = new JPanel(new BorderLayout()); top.setOpaque(false);
        top.add(AppTheme.label(lbl, AppTheme.F_SMALL, AppTheme.TEXT_WHITE), BorderLayout.WEST);
        top.add(AppTheme.label(tot>0?String.format("%d (%.0f%%)",val,(double)val/tot*100):val+" (0%)", AppTheme.F_SMALL, c), BorderLayout.EAST);
        JProgressBar bar = new JProgressBar(0, 100); bar.setValue(tot>0?val*100/tot:0);
        bar.setBorderPainted(false); bar.setBackground(AppTheme.BG_INPUT); bar.setForeground(c);
        bar.setPreferredSize(new Dimension(0, 12));
        r.add(top, BorderLayout.NORTH); r.add(bar, BorderLayout.CENTER);
        return r;
    }

    // ═══════════════════════════════════════════════════════════════
    //  USERS
    // ═══════════════════════════════════════════════════════════════
    private void showUsers() {
        JPanel p = basePanel("User Accounts", "Manage system users and their roles");
        JPanel card = AppTheme.card();
        card.setLayout(new BorderLayout(0, 12));
        String[] cols = {"ID","Username","Full Name","Email","Role","Active","Joined"};
        DefaultTableModel mdl = new DefaultTableModel(cols, 0) { public boolean isCellEditable(int r,int c){return false;} };
        for (User u : userDAO.getAllUsers()) {
            mdl.addRow(new Object[]{
                u.getUserId(), u.getUsername(), u.getFullName(), u.getEmail(),
                u.getRole().name(), u.isActive() ? "Yes" : "No",
                u.getCreatedAt() != null ? u.getCreatedAt().format(DateTimeFormatter.ofPattern("dd MMM yyyy")) : "N/A"
            });
        }
        JTable t = new JTable(mdl);
        AppTheme.styleTable(t);
        card.add(AppTheme.scroll(t), BorderLayout.CENTER);
        card.add(AppTheme.label("Total: " + userDAO.getTotalUsers() + " user(s)", AppTheme.F_SMALL, AppTheme.TEXT_MUTED), BorderLayout.SOUTH);
        p.add(card, BorderLayout.CENTER);
        setContent(p);
    }

    // ═══════════════════════════════════════════════════════════════
    //  SETTINGS
    // ═══════════════════════════════════════════════════════════════
    private void showSettings() {
        JPanel p = basePanel("Settings", "Account information and application details");
        JPanel grid = new JPanel(new GridLayout(1, 2, 16, 0));
        grid.setOpaque(false);

        JPanel acc = AppTheme.card();
        acc.setLayout(new BoxLayout(acc, BoxLayout.Y_AXIS));
        acc.add(AppTheme.label("Account Information", AppTheme.F_HEADER, AppTheme.TEXT_WHITE));
        acc.add(Box.createVerticalStrut(20));
        User u = session.getCurrentUser();
        if (u != null) {
            infoRow(acc, "Full Name:",  u.getFullName(),   AppTheme.TEXT_WHITE);
            infoRow(acc, "Username:",   u.getUsername(),   AppTheme.CYAN);
            infoRow(acc, "Email:",      u.getEmail(),      AppTheme.TEXT_MUTED);
            infoRow(acc, "Role:",       u.getRole().name(),AppTheme.ORANGE);
            infoRow(acc, "Status:",     u.isActive() ? "Active" : "Inactive", AppTheme.GREEN);
            infoRow(acc, "Session:",    session.getSessionDurationMinutes() + " minutes", AppTheme.TEXT_MUTED);
        }
        acc.add(Box.createVerticalGlue());

        JPanel app = AppTheme.card();
        app.setLayout(new BoxLayout(app, BoxLayout.Y_AXIS));
        app.add(AppTheme.label("Application Info", AppTheme.F_HEADER, AppTheme.TEXT_WHITE));
        app.add(Box.createVerticalStrut(20));
        infoRow(app, "App Name:",     "FakeDetect AI",                    AppTheme.CYAN);
        infoRow(app, "Version:",      "v6.0 Pro",                         AppTheme.GREEN);
        infoRow(app, "Database:",     "File-based Storage (no JAR needed)",AppTheme.TEXT_MUTED);
        infoRow(app, "Algorithms:",   "12 NLP Detection Algorithms",      AppTheme.PURPLE);
        infoRow(app, "Threshold:",    "45% = FAKE",                       AppTheme.ORANGE);
        infoRow(app, "Total Reviews", String.valueOf(reviewDAO.getTotalReviews()),   AppTheme.TEXT_WHITE);
        infoRow(app, "Analyzed:",     String.valueOf(resultDAO.getTotalAnalyzed()),  AppTheme.TEXT_WHITE);
        infoRow(app, "Fakes Found:",  String.valueOf(resultDAO.getFakeCount()),      AppTheme.RED);
        app.add(Box.createVerticalStrut(20));
        JButton logoutBtn = AppTheme.dangerBtn("Logout Now");
        logoutBtn.setAlignmentX(LEFT_ALIGNMENT);
        logoutBtn.addActionListener(e -> doLogout());
        app.add(logoutBtn);
        app.add(Box.createVerticalGlue());

        grid.add(acc); grid.add(app);
        p.add(grid, BorderLayout.CENTER);
        setContent(p);
    }

    // ═══════════════════════════════════════════════════════════════
    //  HELPERS
    // ═══════════════════════════════════════════════════════════════
    private JPanel basePanel(String title, String sub) {
        JPanel p = new JPanel(new BorderLayout(0, 20));
        p.setBackground(AppTheme.BG_DARK);
        p.setBorder(BorderFactory.createEmptyBorder(28, 28, 28, 28));
        p.add(pageHdr(title, sub), BorderLayout.NORTH);
        return p;
    }

    private JPanel pageHdr(String title, String sub) {
        JPanel h = new JPanel(new GridLayout(2, 1, 0, 4));
        h.setOpaque(false);
        h.add(AppTheme.label(title, AppTheme.F_TITLE, AppTheme.TEXT_WHITE));
        h.add(AppTheme.label(sub,   AppTheme.F_SMALL, AppTheme.TEXT_MUTED));
        return h;
    }

    private void infoRow(JPanel p, String lbl, String val, Color vc) {
        JPanel r = new JPanel(new BorderLayout(8, 0));
        r.setOpaque(false); r.setMaximumSize(new Dimension(Integer.MAX_VALUE, 28));
        r.add(AppTheme.label(lbl, AppTheme.F_SMALL, AppTheme.TEXT_MUTED), BorderLayout.WEST);
        r.add(AppTheme.label(val, AppTheme.F_SMALL, vc),                  BorderLayout.EAST);
        p.add(r); p.add(Box.createVerticalStrut(6));
    }

    private String trunc(String s, int max) {
        if (s == null) return "";
        return s.length() > max ? s.substring(0, max) + "..." : s;
    }

    private void exportCSV(List<DetectionResult> results) {
        try {
            String fname = "fakedetect_export_" + System.currentTimeMillis() + ".csv";
            java.io.PrintWriter pw = new java.io.PrintWriter(new java.io.FileWriter(fname));
            pw.println("result_id,review_id,product,reviewer,fake_score,is_fake,confidence,flags,date");
            for (DetectionResult dr : results) {
                Review rv = reviewDAO.getById(dr.getReviewId());
                pw.println(dr.getResultId() + "," + dr.getReviewId() + "," +
                    (rv!=null?rv.getProductName():"") + "," + (rv!=null?rv.getReviewerName():"") + "," +
                    String.format("%.2f", dr.getFakeScore()) + "," + dr.isFake() + "," +
                    dr.getConfidenceLevel() + "," + dr.getFlags().size() + "," +
                    (dr.getAnalyzedAt()!=null?dr.getAnalyzedAt().toString():""));
            }
            pw.close();
            JOptionPane.showMessageDialog(this, "Exported to: " + fname, "Export Successful", JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Export failed: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void doLogout() {
        if (JOptionPane.showConfirmDialog(this, "Logout from FakeDetect AI?", "Confirm Logout",
                JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
            session.logout(); frame.showLogin();
        }
    }

    // ═══════════════════════════════════════════════════════════════
    //  TABLE RENDERER
    // ═══════════════════════════════════════════════════════════════
    private static class RowRenderer extends DefaultTableCellRenderer {
        @Override public Component getTableCellRendererComponent(JTable t, Object v, boolean sel, boolean focus, int row, int col) {
            super.getTableCellRendererComponent(t, v, sel, focus, row, col);
            String txt = v != null ? v.toString() : "";
            setFont(AppTheme.F_BODY);
            setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 10));
            if (sel) { setBackground(new Color(139,92,246,80)); setForeground(AppTheme.TEXT_WHITE); }
            else {
                setBackground(row%2==0 ? AppTheme.BG_CARD : new Color(20,25,45));
                if      (txt.equals("FAKE"))    setForeground(AppTheme.RED);
                else if (txt.equals("GENUINE")) setForeground(AppTheme.GREEN);
                else if (txt.equals("HIGH"))    setForeground(AppTheme.RED);
                else if (txt.equals("MEDIUM"))  setForeground(AppTheme.ORANGE);
                else if (txt.equals("LOW"))     setForeground(AppTheme.CYAN);
                else                            setForeground(AppTheme.TEXT_WHITE);
            }
            return this;
        }
    }
}
