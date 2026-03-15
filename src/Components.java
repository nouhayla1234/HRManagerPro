import java.awt.*;
import java.awt.event.*;
import java.awt.geom.*;
import javax.swing.*;
import javax.swing.border.*;

// ══════════════════════════════════════
//  Rounded border for text fields
// ══════════════════════════════════════
class RoundBorder extends AbstractBorder {
    private final Color color;
    private final int radius, thick;

    RoundBorder(Color color, int radius, int thick) {
        this.color = color; this.radius = radius; this.thick = thick;
    }

    public void paintBorder(Component c, Graphics g, int x, int y, int w, int h) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(color);
        g2.setStroke(new BasicStroke(thick));
        g2.drawRoundRect(x + thick/2, y + thick/2, w - thick - 1, h - thick - 1, radius, radius);
        g2.dispose();
    }

    public Insets getBorderInsets(Component c) {
        return new Insets(thick + 4, 10, thick + 4, 10);
    }
}

// ══════════════════════════════════════
//  Rounded panel with shadow
// ══════════════════════════════════════
class RoundPanel extends JPanel {
    private final int radius;
    private final Color bg;
    private final boolean shadow;

    RoundPanel(int radius, Color bg) {
        this(radius, bg, true);
    }

    RoundPanel(int radius, Color bg, boolean shadow) {
        this.radius = radius; this.bg = bg; this.shadow = shadow;
        setOpaque(false);
        if (shadow) setBorder(BorderFactory.createEmptyBorder(4, 4, 8, 4));
    }

    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        int w = getWidth(), h = getHeight();
        if (shadow) {
            g2.setColor(new Color(0, 0, 0, 18));
            g2.fillRoundRect(4, 6, w - 8, h - 8, radius + 4, radius + 4);
            g2.setColor(new Color(0, 0, 0, 10));
            g2.fillRoundRect(3, 5, w - 6, h - 6, radius + 2, radius + 2);
        }
        g2.setColor(bg);
        int ox = shadow ? 4 : 0;
        int oy = shadow ? 4 : 0;
        g2.fillRoundRect(ox, oy, w - ox*2, h - (shadow ? 12 : 0), radius, radius);
        g2.dispose();
        super.paintComponent(g);
    }
}

// ══════════════════════════════════════
//  Premium button
// ══════════════════════════════════════
class PBtn extends JButton {
    public static final int PRIMARY = 0, GHOST = 1, DANGER = 2, SUCCESS = 3, SOFT = 4;
    private final int style;
    private boolean hovered = false;
    private Color bgNormal, bgHover, fg;

    PBtn(String text, int style) {
        super(text);
        this.style = style;
        setFont(Theme.FONT_H3);
        setFocusPainted(false);
        setBorderPainted(false);
        setContentAreaFilled(false);
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        switch (style) {
            case PRIMARY: bgNormal=Theme.BLUE;        bgHover=new Color(0x2D5FD4); fg=Color.WHITE;      break;
            case GHOST:   bgNormal=Theme.WHITE;       bgHover=Theme.SURFACE;       fg=Theme.TEXT2;      break;
            case DANGER:  bgNormal=Theme.RED_LIGHT;   bgHover=new Color(0xFEE2E2); fg=Theme.RED;        break;
            case SUCCESS: bgNormal=Theme.GREEN_LIGHT; bgHover=new Color(0xDCFCE7); fg=Theme.GREEN;      break;
            default:      bgNormal=Theme.BLUE_LIGHT;  bgHover=Theme.BLUE_MID;      fg=Theme.BLUE;       break;
        }
        setForeground(fg);
        setPreferredSize(new Dimension(getPreferredSize().width + 24, 36));
        addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) { hovered = true;  repaint(); }
            public void mouseExited (MouseEvent e) { hovered = false; repaint(); }
        });
    }

    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        int w = getWidth(), h = getHeight();
        if (style == PRIMARY) {
            g2.setColor(new Color(59, 111, 232, hovered ? 60 : 35));
            g2.fillRoundRect(2, 4, w - 4, h - 2, 10, 10);
        }
        g2.setColor(hovered ? bgHover : bgNormal);
        g2.fillRoundRect(0, 0, w, h - 2, 10, 10);
        if (style == GHOST) {
            g2.setColor(Theme.BORDER2);
            g2.setStroke(new BasicStroke(1.2f));
            g2.drawRoundRect(0, 0, w - 1, h - 3, 10, 10);
        }
        g2.dispose();
        super.paintComponent(g);
    }
}

// ══════════════════════════════════════
//  KPI Card
// ══════════════════════════════════════
class KpiCard extends RoundPanel {
    private final String emoji, labelTxt, valueTxt, deltaTxt;
    private final Color accent;

    KpiCard(String emoji, String labelTxt, String valueTxt, String deltaTxt, Color accent) {
        super(Theme.RADIUS, Theme.WHITE);
        this.emoji = emoji; this.labelTxt = labelTxt;
        this.valueTxt = valueTxt; this.deltaTxt = deltaTxt; this.accent = accent;
        setPreferredSize(new Dimension(160, 115));
        setLayout(null);
    }

    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        int ox = 14, oy = 14;
        // Top accent bar
        g2.setColor(accent);
        g2.fillRoundRect(ox, oy, getWidth() - ox*2, 3, 2, 2);
        // Icon background
        g2.setColor(new Color(accent.getRed(), accent.getGreen(), accent.getBlue(), 28));
        g2.fillRoundRect(ox, oy + 10, 36, 36, 9, 9);
        g2.setFont(Theme.FONT_EMOJI);
        g2.drawString(emoji, ox + 8, oy + 34);
        // Label
        g2.setFont(Theme.FONT_LABEL);
        g2.setColor(Theme.TEXT2);
        g2.drawString(labelTxt.toUpperCase(), ox, oy + 58);
        // Value
        g2.setFont(new Font("Segoe UI", Font.BOLD, 21));
        g2.setColor(Theme.TEXT);
        g2.drawString(valueTxt, ox, oy + 80);
        // Delta
        g2.setFont(Theme.FONT_SMALL);
        g2.setColor(Theme.TEXT3);
        g2.drawString(deltaTxt, ox, oy + 95);
        g2.dispose();
    }
}

// ══════════════════════════════════════
//  Badge chip
// ══════════════════════════════════════
class Badge extends JLabel {
    Badge(String text, Color bg, Color fg) {
        super("  " + text + "  ");
        setFont(new Font("Segoe UI", Font.BOLD, 11));
        setForeground(fg);
        setOpaque(false);
        setBackground(bg);
        setBorder(BorderFactory.createEmptyBorder(2, 6, 2, 6));
    }

    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(getBackground());
        g2.fillRoundRect(0, 0, getWidth(), getHeight(), 20, 20);
        g2.dispose();
        super.paintComponent(g);
    }

    static Badge forType(String type) {
        if ("Manager".equals(type))     return new Badge(type, Theme.INDIGO_LIGHT, Theme.INDIGO);
        if ("Contractuel".equals(type)) return new Badge(type, Theme.AMBER_LIGHT,  Theme.AMBER);
        if ("Stagiaire".equals(type))   return new Badge(type, Theme.GREEN_LIGHT,  Theme.GREEN);
        return new Badge(type, Theme.BLUE_LIGHT, Theme.BLUE);
    }
}

// ══════════════════════════════════════
//  Bar Chart
// ══════════════════════════════════════
class BarChart extends JPanel {
    private String[] labels;
    private double[] values;
    private Color[]  colors;

    BarChart(String[] labels, double[] values, Color[] colors) {
        this.labels = labels; this.values = values; this.colors = colors;
        setOpaque(false);
        setPreferredSize(new Dimension(400, 150));
    }

    public void update(String[] l, double[] v, Color[] c) {
        labels = l; values = v; colors = c; repaint();
    }

    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        if (values == null || values.length == 0) return;
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        double max = 0;
        for (double v : values) if (v > max) max = v;
        if (max == 0) max = 1;
        int n = values.length, w = getWidth(), h = getHeight();
        int area = h - 28, slot = w / n, bw = Math.max(18, slot - 20);
        for (int i = 0; i < n; i++) {
            int bh = (int)(area * values[i] / max);
            int x = i * slot + (slot - bw) / 2;
            int y = area - bh + 4;
            g2.setColor(new Color(colors[i].getRed(), colors[i].getGreen(), colors[i].getBlue(), 210));
            g2.fillRoundRect(x, y, bw, bh, 6, 6);
            String val = values[i] >= 1000 ? String.format("%.0fK", values[i]/1000) : String.format("%.0f", values[i]);
            g2.setFont(Theme.FONT_SMALL);
            g2.setColor(Theme.TEXT2);
            FontMetrics fm = g2.getFontMetrics();
            g2.drawString(val, x + (bw - fm.stringWidth(val))/2, y - 3);
            String lbl = labels[i].length() > 5 ? labels[i].substring(0,5)+"." : labels[i];
            g2.setColor(Theme.TEXT3);
            g2.drawString(lbl, x + (bw - fm.stringWidth(lbl))/2, area + 20);
        }
        g2.dispose();
    }
}

// ══════════════════════════════════════
//  Donut Chart
// ══════════════════════════════════════
class DonutChart extends JPanel {
    private String[] labels;
    private double[] values;
    private Color[]  colors;

    DonutChart(String[] labels, double[] values, Color[] colors) {
        this.labels = labels; this.values = values; this.colors = colors;
        setOpaque(false);
        setPreferredSize(new Dimension(180, 180));
    }

    public void update(String[] l, double[] v) {
        labels = l; values = v; repaint();
    }

    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        int w = getWidth(), h = getHeight(), d = Math.min(w, h) - 16;
        int x = (w - d)/2, y = (h - d)/2;
        double total = 0;
        for (double v : values) total += v;
        if (total == 0) total = 1;
        double start = 0;
        for (int i = 0; i < values.length; i++) {
            double sweep = 360.0 * values[i] / total;
            g2.setColor(colors[i % colors.length]);
            g2.fillArc(x, y, d, d, (int)start, (int)Math.ceil(sweep));
            start += sweep;
        }
        // Center hole
        int inner = d / 3;
        g2.setColor(Theme.WHITE);
        g2.fillOval((w - inner)/2, (h - inner)/2, inner, inner);
        // Center text
        g2.setFont(new Font("Segoe UI", Font.BOLD, 15));
        g2.setColor(Theme.TEXT);
        String tot = String.valueOf((int)total);
        FontMetrics fm = g2.getFontMetrics();
        g2.drawString(tot, w/2 - fm.stringWidth(tot)/2, h/2 + 5);
        g2.setFont(Theme.FONT_SMALL);
        g2.setColor(Theme.TEXT3);
        g2.drawString("total", w/2 - fm.stringWidth("total")/2, h/2 + 17);
        g2.dispose();
    }
}

// ══════════════════════════════════════
//  Line / Area Chart
// ══════════════════════════════════════
class LineChart extends JPanel {
    private String[] xLabels;
    private double[] yValues;
    private Color    lineColor;

    LineChart(String[] xLabels, double[] yValues, Color lineColor) {
        this.xLabels = xLabels; this.yValues = yValues; this.lineColor = lineColor;
        setOpaque(false);
        setPreferredSize(new Dimension(600, 120));
    }

    public void update(double[] v) { yValues = v; repaint(); }

    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        if (yValues == null || yValues.length < 2) return;
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        int w = getWidth(), h = getHeight() - 20, pad = 28, n = yValues.length;
        double min = Double.MAX_VALUE, max = 0;
        for (double v : yValues) { if (v < min) min = v; if (v > max) max = v; }
        double range = max - min; if (range == 0) range = 1;
        int[] px = new int[n], py = new int[n];
        for (int i = 0; i < n; i++) {
            px[i] = pad + i * (w - pad*2) / (n - 1);
            py[i] = h - (int)((yValues[i] - min) / range * (h - pad));
        }
        // Area
        GeneralPath area = new GeneralPath();
        area.moveTo(px[0], h);
        for (int i = 0; i < n; i++) area.lineTo(px[i], py[i]);
        area.lineTo(px[n-1], h);
        area.closePath();
        g2.setColor(new Color(lineColor.getRed(), lineColor.getGreen(), lineColor.getBlue(), 45));
        g2.fill(area);
        // Line
        g2.setStroke(new BasicStroke(2.4f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g2.setColor(lineColor);
        for (int i = 0; i < n - 1; i++) g2.drawLine(px[i], py[i], px[i+1], py[i+1]);
        // Dots + labels
        FontMetrics fm = g2.getFontMetrics(Theme.FONT_SMALL);
        for (int i = 0; i < n; i++) {
            g2.setColor(Theme.WHITE); g2.fillOval(px[i]-5, py[i]-5, 10, 10);
            g2.setColor(lineColor);  g2.fillOval(px[i]-3, py[i]-3, 7,  7);
            g2.setFont(Theme.FONT_SMALL); g2.setColor(Theme.TEXT3);
            g2.drawString(xLabels[i], px[i] - fm.stringWidth(xLabels[i])/2, h + 16);
        }
        g2.dispose();
    }
}

// ══════════════════════════════════════
//  Toast notification
// ══════════════════════════════════════
class Toast extends JWindow {
    Toast(Window owner, String title, String msg, Color accent) {
        super(owner);
        setBackground(new Color(0, 0, 0, 0));
        RoundPanel p = new RoundPanel(12, Theme.WHITE, true);
        p.setLayout(new BorderLayout(10, 4));
        p.setBorder(Theme.gap(12, 14, 12, 14));

        String icoStr;
        if (accent == Theme.GREEN)  icoStr = "OK";
        else if (accent == Theme.RED)  icoStr = "!!";
        else if (accent == Theme.AMBER) icoStr = "(!)" ;
        else icoStr = "(i)";

        JLabel ico = new JLabel(icoStr);
        ico.setFont(new Font("Segoe UI", Font.BOLD, 13));
        ico.setForeground(accent);
        ico.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 6));

        JLabel t = new JLabel(title); t.setFont(Theme.FONT_H3);    t.setForeground(Theme.TEXT);
        JLabel m = new JLabel(msg);   m.setFont(Theme.FONT_SMALL);  m.setForeground(Theme.TEXT2);

        // Accent left bar
        JPanel bar = new JPanel();
        bar.setBackground(accent);
        bar.setOpaque(true);
        bar.setPreferredSize(new Dimension(4, 44));

        JPanel txt = new JPanel(new GridLayout(2, 1, 0, 2));
        txt.setOpaque(false);
        txt.add(t); txt.add(m);

        p.add(bar, BorderLayout.WEST);
        p.add(ico, BorderLayout.CENTER);
        p.add(txt, BorderLayout.EAST);
        add(p);
        pack();

        Dimension scr = Toolkit.getDefaultToolkit().getScreenSize();
        setLocation(scr.width - getWidth() - 24, 24);
        setVisible(true);

        Timer timer = new Timer(3200, new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                setVisible(false);
                dispose();
            }
        });
        timer.setRepeats(false);
        timer.start();
    }
}
