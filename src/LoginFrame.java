import java.awt.*;
import java.awt.event.*;
import javax.swing.*;

public class LoginFrame extends JFrame {
    private String selectedRole = "admin";
    private RoleCard adminCard, userCard;
    private JTextField    userField;
    private JPasswordField passField;

    public LoginFrame() {
        setTitle("HR Manager Pro - Connexion");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setResizable(false);

        JPanel bg = new JPanel() {
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setPaint(new GradientPaint(0, 0, new Color(0xEEF2FD), getWidth(), getHeight(), new Color(0xF4F6FB)));
                g2.fillRect(0, 0, getWidth(), getHeight());
                g2.setColor(new Color(59, 111, 232, 18));
                g2.fillOval(-50, -50, 200, 200);
                g2.fillOval(getWidth() - 100, getHeight() - 100, 200, 200);
                g2.dispose();
            }
        };
        bg.setLayout(new GridBagLayout());
        setContentPane(bg);

        RoundPanel card = new RoundPanel(18, Theme.WHITE, true);
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(Theme.gap(36, 40, 32, 40));
        card.setPreferredSize(new Dimension(420, 520));

        // Logo
        JLabel logoIco = new JLabel("HR");
        logoIco.setFont(new Font("Segoe UI", Font.BOLD, 22));
        logoIco.setForeground(Color.WHITE);
        JPanel logoBox = new JPanel() {
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                GradientPaint gp = new GradientPaint(0, 0, Theme.BLUE, getWidth(), getHeight(), Theme.INDIGO);
                g2.setPaint(gp);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 14, 14);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        logoBox.setOpaque(false);
        logoBox.setLayout(new FlowLayout(FlowLayout.CENTER, 0, 8));
        logoBox.setPreferredSize(new Dimension(52, 52));
        logoBox.setMaximumSize(new Dimension(52, 52));
        logoBox.add(logoIco);

        JPanel logoRow = new JPanel(new FlowLayout(FlowLayout.CENTER));
        logoRow.setOpaque(false);
        logoRow.add(logoBox);
        card.add(logoRow);
        card.add(Box.createVerticalStrut(14));

        JLabel titleLbl = Theme.title("HR Manager Pro");
        titleLbl.setAlignmentX(Component.CENTER_ALIGNMENT);
        titleLbl.setHorizontalAlignment(SwingConstants.CENTER);
        card.add(titleLbl);
        card.add(Box.createVerticalStrut(4));

        JLabel subLbl = Theme.sub("Gestion des Ressources Humaines");
        subLbl.setAlignmentX(Component.CENTER_ALIGNMENT);
        subLbl.setHorizontalAlignment(SwingConstants.CENTER);
        card.add(subLbl);
        card.add(Box.createVerticalStrut(24));

        // Role selector
        JLabel roleTitle = Theme.label("Choisir un role");
        roleTitle.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.add(roleTitle);
        card.add(Box.createVerticalStrut(8));

        JPanel roleRow = new JPanel(new GridLayout(1, 2, 10, 0));
        roleRow.setOpaque(false);
        roleRow.setMaximumSize(new Dimension(340, 80));
        roleRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        adminCard = new RoleCard("Admin", "Acces complet", true);
        userCard  = new RoleCard("Utilisateur", "Lecture seule", false);
        roleRow.add(adminCard);
        roleRow.add(userCard);
        adminCard.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                selectedRole = "admin";
                adminCard.setSelected(true); userCard.setSelected(false);
            }
        });
        userCard.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                selectedRole = "user";
                userCard.setSelected(true); adminCard.setSelected(false);
            }
        });
        card.add(roleRow);
        card.add(Box.createVerticalStrut(18));

        // Fields
        JLabel userLbl = Theme.label("Identifiant");
        userLbl.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.add(userLbl);
        card.add(Box.createVerticalStrut(5));
        userField = Theme.field("admin");
        userField.setText("admin");
        userField.setMaximumSize(new Dimension(340, 38));
        userField.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.add(userField);
        card.add(Box.createVerticalStrut(12));

        JLabel passLbl = Theme.label("Mot de passe");
        passLbl.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.add(passLbl);
        card.add(Box.createVerticalStrut(5));
        passField = Theme.passField();
        passField.setText("1234");
        passField.setMaximumSize(new Dimension(340, 38));
        passField.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.add(passField);
        card.add(Box.createVerticalStrut(20));

        PBtn loginBtn = new PBtn("  Se connecter  -->  ", PBtn.PRIMARY);
        loginBtn.setMaximumSize(new Dimension(340, 42));
        loginBtn.setAlignmentX(Component.LEFT_ALIGNMENT);
        loginBtn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        loginBtn.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) { doLogin(); }
        });
        passField.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) { doLogin(); }
        });
        card.add(loginBtn);

        bg.add(card);
        pack();
        setLocationRelativeTo(null);
        setVisible(true);
    }

    private void doLogin() {
        String u = userField.getText().trim();
        String p = new String(passField.getPassword());
        if (u.isEmpty() || p.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Veuillez remplir tous les champs.", "Erreur", JOptionPane.ERROR_MESSAGE);
            return;
        }
        DataStore.get().currentUserName = Character.toUpperCase(u.charAt(0)) + u.substring(1);
        DataStore.get().currentUserRole = selectedRole;
        dispose();
        new MainFrame();
    }

    // Inner role card
    static class RoleCard extends JPanel {
        private boolean selected;
        private final String name, desc;

        RoleCard(String name, String desc, boolean selected) {
            this.name = name; this.desc = desc; this.selected = selected;
            setOpaque(false);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setPreferredSize(new Dimension(148, 74));
            updateBorder();
        }

        private void updateBorder() {
            setBorder(new RoundBorder(selected ? Theme.BLUE : Theme.BORDER2, 10, selected ? 2 : 1));
        }

        public void setSelected(boolean s) {
            this.selected = s;
            updateBorder();
            repaint();
        }

        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(selected ? Theme.BLUE_LIGHT : Theme.SURFACE);
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
            int cx = getWidth() / 2;
            g2.setFont(Theme.FONT_H3);
            g2.setColor(selected ? Theme.BLUE : Theme.TEXT);
            FontMetrics fm = g2.getFontMetrics();
            g2.drawString(name, cx - fm.stringWidth(name)/2, 36);
            g2.setFont(Theme.FONT_SMALL);
            g2.setColor(Theme.TEXT3);
            fm = g2.getFontMetrics();
            g2.drawString(desc, cx - fm.stringWidth(desc)/2, 54);
            g2.dispose();
        }
    }
}
