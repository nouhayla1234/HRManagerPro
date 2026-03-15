import java.awt.*;
import javax.swing.*;
import javax.swing.border.*;

public class Theme {
    // Palette
    public static final Color BG           = new Color(0xF4F6FB);
    public static final Color WHITE        = new Color(0xFFFFFF);
    public static final Color SURFACE      = new Color(0xF8F9FC);
    public static final Color BORDER       = new Color(0xE4E8F0);
    public static final Color BORDER2      = new Color(0xCDD3E0);
    public static final Color BLUE         = new Color(0x3B6FE8);
    public static final Color BLUE_LIGHT   = new Color(0xEEF2FD);
    public static final Color BLUE_MID     = new Color(0xC5D3F7);
    public static final Color INDIGO       = new Color(0x6366F1);
    public static final Color INDIGO_LIGHT = new Color(0xEEF0FE);
    public static final Color GREEN        = new Color(0x22C55E);
    public static final Color GREEN_LIGHT  = new Color(0xF0FDF4);
    public static final Color ORANGE       = new Color(0xF97316);
    public static final Color RED          = new Color(0xEF4444);
    public static final Color RED_LIGHT    = new Color(0xFEF2F2);
    public static final Color AMBER        = new Color(0xF59E0B);
    public static final Color AMBER_LIGHT  = new Color(0xFFFBEB);
    public static final Color TEXT         = new Color(0x1A1D2E);
    public static final Color TEXT2        = new Color(0x6B7280);
    public static final Color TEXT3        = new Color(0x9CA3AF);

    // Fonts
    public static final Font FONT_TITLE = new Font("Segoe UI", Font.BOLD,  22);
    public static final Font FONT_H2    = new Font("Segoe UI", Font.BOLD,  16);
    public static final Font FONT_H3    = new Font("Segoe UI", Font.BOLD,  13);
    public static final Font FONT_BODY  = new Font("Segoe UI", Font.PLAIN, 13);
    public static final Font FONT_SMALL = new Font("Segoe UI", Font.PLAIN, 11);
    public static final Font FONT_LABEL = new Font("Segoe UI", Font.BOLD,  11);
    public static final Font FONT_MONO  = new Font("Consolas",  Font.PLAIN, 12);
    public static final Font FONT_EMOJI = new Font("Segoe UI Emoji", Font.PLAIN, 16);

    public static final int RADIUS = 12;

    public static Border gap(int t, int l, int b, int r) {
        return BorderFactory.createEmptyBorder(t, l, b, r);
    }

    public static JLabel title(String text) {
        JLabel l = new JLabel(text);
        l.setFont(FONT_TITLE); l.setForeground(TEXT);
        return l;
    }

    public static JLabel sub(String text) {
        JLabel l = new JLabel(text);
        l.setFont(FONT_SMALL); l.setForeground(TEXT3);
        return l;
    }

    public static JLabel h3(String text) {
        JLabel l = new JLabel(text);
        l.setFont(FONT_H3); l.setForeground(TEXT2);
        return l;
    }

    public static JLabel label(String text) {
        JLabel l = new JLabel(text);
        l.setFont(FONT_LABEL); l.setForeground(TEXT2);
        return l;
    }

    public static JTextField field(String placeholder) {
        JTextField f = new JTextField();
        f.setFont(FONT_BODY);
        f.setForeground(TEXT);
        f.setBackground(SURFACE);
        f.setCaretColor(BLUE);
        f.setBorder(new RoundBorder(BORDER2, 10, 1));
        f.setPreferredSize(new Dimension(200, 36));
        f.putClientProperty("placeholder", placeholder);
        f.addFocusListener(new java.awt.event.FocusAdapter() {
            public void focusGained(java.awt.event.FocusEvent e) {
                f.setBorder(new RoundBorder(BLUE, 10, 2));
                f.setBackground(WHITE);
            }
            public void focusLost(java.awt.event.FocusEvent e) {
                f.setBorder(new RoundBorder(BORDER2, 10, 1));
                f.setBackground(SURFACE);
            }
        });
        return f;
    }

    public static JPasswordField passField() {
        JPasswordField f = new JPasswordField();
        f.setFont(FONT_BODY);
        f.setForeground(TEXT);
        f.setBackground(SURFACE);
        f.setCaretColor(BLUE);
        f.setBorder(new RoundBorder(BORDER2, 10, 1));
        f.setPreferredSize(new Dimension(200, 36));
        f.addFocusListener(new java.awt.event.FocusAdapter() {
            public void focusGained(java.awt.event.FocusEvent e) {
                f.setBorder(new RoundBorder(BLUE, 10, 2));
                f.setBackground(WHITE);
            }
            public void focusLost(java.awt.event.FocusEvent e) {
                f.setBorder(new RoundBorder(BORDER2, 10, 1));
                f.setBackground(SURFACE);
            }
        });
        return f;
    }

    public static JComboBox<String> combo(String[] items) {
        JComboBox<String> cb = new JComboBox<String>(items);
        cb.setFont(FONT_BODY);
        cb.setBackground(WHITE);
        cb.setForeground(TEXT);
        cb.setPreferredSize(new Dimension(160, 36));
        return cb;
    }

    public static Color accentLight(Color c) {
        return new Color(c.getRed(), c.getGreen(), c.getBlue(), 30);
    }
}
