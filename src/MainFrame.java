import java.awt.*;
import java.awt.event.*;
import java.util.*;
import javax.swing.*;

public class MainFrame extends JFrame {
    private final CardLayout cardLayout = new CardLayout();
    private final JPanel     pagePanel  = new JPanel(cardLayout);
    private final Map<String, NavItem> navMap = new LinkedHashMap<String, NavItem>();
    private JLabel badgeLbl;
    private String currentPage = "dashboard";

    private DashboardPage  pgDashboard;
    private EmployeesPage  pgEmployees;
    private StatsPage      pgStats;
    private SimPage        pgSim;
    private LogsPage       pgLogs;
    private UsersPage      pgUsers;
    private AlertsPage     pgAlerts;

    public MainFrame() {
        setTitle("HR Manager Pro");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(1100, 680));
        setPreferredSize(new Dimension(1280, 750));

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(Theme.BG);
        root.add(buildSidebar(), BorderLayout.WEST);
        root.add(buildPages(),   BorderLayout.CENTER);
        setContentPane(root);
        pack();
        setLocationRelativeTo(null);
        setVisible(true);
        navigate("dashboard");
    }

    // ── Sidebar ──────────────────────────────
    private JPanel buildSidebar() {
        JPanel sb = new JPanel(new BorderLayout());
        sb.setBackground(Theme.WHITE);
        sb.setPreferredSize(new Dimension(230, 0));
        sb.setBorder(BorderFactory.createMatteBorder(0, 0, 0, 1, Theme.BORDER));

        // Logo
        JPanel logo = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        logo.setBackground(Theme.WHITE);
        logo.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0, 0, 1, 0, Theme.BORDER),
            Theme.gap(16, 10, 14, 10)));

        JPanel iconBox = new JPanel() {
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                GradientPaint gp = new GradientPaint(0, 0, Theme.BLUE, getWidth(), getHeight(), Theme.INDIGO);
                g2.setPaint(gp);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
                g2.setFont(new Font("Segoe UI", Font.BOLD, 14));
                g2.setColor(Color.WHITE);
                g2.drawString("HR", 6, 24);
                g2.dispose();
            }
        };
        iconBox.setOpaque(false);
        iconBox.setPreferredSize(new Dimension(36, 36));

        JPanel logoTxt = new JPanel(new GridLayout(2, 1, 0, 1));
        logoTxt.setOpaque(false);
        JLabel ln = new JLabel("HR Manager"); ln.setFont(new Font("Segoe UI", Font.BOLD, 13)); ln.setForeground(Theme.TEXT);
        JLabel lt = new JLabel("PRO v2.0");   lt.setFont(Theme.FONT_MONO);                     lt.setForeground(Theme.TEXT3);
        logoTxt.add(ln); logoTxt.add(lt);
        logo.add(iconBox); logo.add(logoTxt);
        sb.add(logo, BorderLayout.NORTH);

        // Nav items
        JPanel nav = new JPanel();
        nav.setBackground(Theme.WHITE);
        nav.setLayout(new BoxLayout(nav, BoxLayout.Y_AXIS));
        nav.setBorder(Theme.gap(14, 10, 10, 10));

        nav.add(sectionLbl("Principal"));
        nav.add(navItem("dashboard",  ">>", "Tableau de bord"));
        nav.add(navItem("employees",  "==", "Employes"));
        nav.add(navItem("stats",      "~",  "Statistiques"));
        nav.add(Box.createVerticalStrut(4));
        nav.add(sectionLbl("Outils"));
        nav.add(navItem("simulation", "#",  "Simulation"));
        nav.add(navItem("logs",       "[]", "Historique"));
        nav.add(Box.createVerticalStrut(4));
        nav.add(sectionLbl("Systeme"));
        nav.add(navItem("users",  "[U]", "Utilisateurs"));

        // Alerts item with badge
        NavItem alertItem = navItem("alerts", "[!]", "Alertes");
        badgeLbl = new JLabel(String.valueOf(DataStore.get().alerts.size()));
        badgeLbl.setFont(new Font("Segoe UI", Font.BOLD, 10));
        badgeLbl.setForeground(Color.WHITE);
        badgeLbl.setOpaque(false);
        JPanel badgeWrap = new JPanel() {
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(Theme.RED);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 20, 20);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        badgeWrap.setOpaque(false);
        badgeWrap.setLayout(new FlowLayout(FlowLayout.CENTER, 5, 1));
        badgeWrap.add(badgeLbl);
        alertItem.add(badgeWrap, BorderLayout.EAST);
        nav.add(alertItem);

        JScrollPane navScroll = new JScrollPane(nav);
        navScroll.setBorder(null);
        navScroll.getViewport().setBackground(Theme.WHITE);
        navScroll.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        sb.add(navScroll, BorderLayout.CENTER);

        // User footer
        JPanel footer = new JPanel(new BorderLayout());
        footer.setBackground(Theme.WHITE);
        footer.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(1, 0, 0, 0, Theme.BORDER),
            Theme.gap(10, 12, 12, 12)));

        RoundPanel userCard = new RoundPanel(10, Theme.SURFACE, false);
        userCard.setLayout(new FlowLayout(FlowLayout.LEFT, 10, 8));
        userCard.setBorder(new RoundBorder(Theme.BORDER, 10, 1));
        userCard.setPreferredSize(new Dimension(204, 52));
        userCard.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        JPanel avPanel = new JPanel() {
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                GradientPaint gp = new GradientPaint(0, 0, Theme.BLUE, getWidth(), getHeight(), Theme.INDIGO);
                g2.setPaint(gp);
                g2.fillOval(0, 0, 30, 30);
                g2.setColor(Color.WHITE);
                g2.setFont(new Font("Segoe UI", Font.BOLD, 14));
                String ini = DataStore.get().currentUserName.substring(0, 1).toUpperCase();
                FontMetrics fm = g2.getFontMetrics();
                g2.drawString(ini, 15 - fm.stringWidth(ini)/2, 21);
                g2.dispose();
            }
        };
        avPanel.setOpaque(false);
        avPanel.setPreferredSize(new Dimension(30, 30));

        JPanel uInfo = new JPanel(new GridLayout(2, 1, 0, 0));
        uInfo.setOpaque(false);
        JLabel uName = new JLabel(DataStore.get().currentUserName);
        uName.setFont(Theme.FONT_H3); uName.setForeground(Theme.TEXT);
        JLabel uRole = new JLabel(DataStore.get().currentUserRole.toUpperCase());
        uRole.setFont(Theme.FONT_MONO); uRole.setForeground(Theme.BLUE);
        uInfo.add(uName); uInfo.add(uRole);
        userCard.add(avPanel); userCard.add(uInfo);
        userCard.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) { navigate("users"); }
        });
        footer.add(userCard, BorderLayout.CENTER);
        sb.add(footer, BorderLayout.SOUTH);
        return sb;
    }

    private JLabel sectionLbl(String text) {
        JLabel l = new JLabel(text.toUpperCase());
        l.setFont(new Font("Segoe UI", Font.BOLD, 10));
        l.setForeground(Theme.TEXT3);
        l.setBorder(Theme.gap(8, 8, 4, 0));
        l.setAlignmentX(Component.LEFT_ALIGNMENT);
        return l;
    }

    private NavItem navItem(String page, String icon, String label) {
        NavItem item = new NavItem(icon, label);
        navMap.put(page, item);
        final String pg = page;
        item.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) { navigate(pg); }
        });
        return item;
    }

    // ── Pages ──────────────────────────────
    private JPanel buildPages() {
        pagePanel.setBackground(Theme.BG);
        pgDashboard = new DashboardPage(this);
        pgEmployees = new EmployeesPage(this);
        pgStats     = new StatsPage();
        pgSim       = new SimPage(this);
        pgLogs      = new LogsPage();
        pgUsers     = new UsersPage(this);
        pgAlerts    = new AlertsPage(this);

        pagePanel.add(pgDashboard, "dashboard");
        pagePanel.add(pgEmployees, "employees");
        pagePanel.add(pgStats,     "stats");
        pagePanel.add(pgSim,       "simulation");
        pagePanel.add(pgLogs,      "logs");
        pagePanel.add(pgUsers,     "users");
        pagePanel.add(pgAlerts,    "alerts");
        return pagePanel;
    }

    // ── Navigation ──────────────────────────
    public void navigate(String page) {
        currentPage = page;
        for (NavItem ni : navMap.values()) ni.setActive(false);
        NavItem target = navMap.get(page);
        if (target != null) target.setActive(true);
        cardLayout.show(pagePanel, page);
        refreshPage(page);
    }

    private void refreshPage(String page) {
        if ("dashboard".equals(page))  pgDashboard.refresh();
        if ("employees".equals(page))  pgEmployees.refresh();
        if ("stats".equals(page))      pgStats.refresh();
        if ("simulation".equals(page)) pgSim.refresh();
        if ("logs".equals(page))       pgLogs.refresh();
        if ("users".equals(page))      pgUsers.refresh();
        if ("alerts".equals(page))     { pgAlerts.refresh(); updateBadge(); }
    }

    public void refreshAll() {
        refreshPage(currentPage);
        updateBadge();
    }

    public void updateBadge() {
        if (badgeLbl != null)
            badgeLbl.setText(String.valueOf(DataStore.get().alerts.size()));
    }

    public void toast(String title, String msg, Color accent) {
        new Toast(this, title, msg, accent);
    }

    // ── Nav item widget ──────────────────────
    static class NavItem extends JPanel {
        private boolean active = false, hovered = false;
        private final String icon, label;

        NavItem(String icon, String label) {
            this.icon = icon; this.label = label;
            setOpaque(false);
            setLayout(new BorderLayout());
            setPreferredSize(new Dimension(210, 36));
            setMaximumSize(new Dimension(210, 36));
            setAlignmentX(Component.LEFT_ALIGNMENT);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            addMouseListener(new MouseAdapter() {
                public void mouseEntered(MouseEvent e) { hovered = true;  repaint(); }
                public void mouseExited (MouseEvent e) { hovered = false; repaint(); }
            });
        }

        public void setActive(boolean a) { this.active = a; repaint(); }

        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            if (active) {
                g2.setColor(Theme.BLUE_LIGHT);
                g2.fillRoundRect(0, 0, getWidth(), getHeight() - 2, 8, 8);
                g2.setColor(Theme.BLUE);
                g2.setStroke(new BasicStroke(3, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g2.drawLine(0, 6, 0, getHeight() - 8);
            } else if (hovered) {
                g2.setColor(Theme.SURFACE);
                g2.fillRoundRect(0, 0, getWidth(), getHeight() - 2, 8, 8);
            }
            g2.setFont(Theme.FONT_MONO);
            g2.setColor(active ? Theme.BLUE : Theme.TEXT2);
            g2.drawString(icon, 10, 23);
            g2.setFont(Theme.FONT_H3);
            g2.setColor(active ? Theme.BLUE : Theme.TEXT2);
            g2.drawString(label, 42, 23);
            g2.dispose();
        }
    }
}
