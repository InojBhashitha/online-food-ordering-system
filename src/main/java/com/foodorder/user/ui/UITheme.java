package com.foodorder.user.ui;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.RoundRectangle2D;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

/**
 * Modern Food-Delivery UI Theme & Reusable Custom Swing Components.
 * Demonstrates OOP in GUI development (Inheritance & Overriding paintComponent).
 */
public final class UITheme {

    // --- Color Palette (Modern Food Delivery App Aesthetic) ---
    public static final Color PRIMARY = new Color(249, 115, 22);       // Vibrant Coral Orange (#F97316)
    public static final Color PRIMARY_HOVER = new Color(234, 88, 12);  // Deep Orange (#EA580C)
    public static final Color PRIMARY_SOFT = new Color(255, 237, 213); // Warm Peach Tint

    public static final Color DARK_BG = new Color(15, 23, 42);         // Slate 900 (#0F172A)
    public static final Color DARK_SURFACE = new Color(30, 41, 59);    // Slate 800 (#1E293B)
    public static final Color DARK_HOVER = new Color(51, 65, 85);      // Slate 700 (#334155)

    public static final Color BG_CANVAS = new Color(241, 245, 249);    // Cool Light Slate (#F1F5F9)
    public static final Color CARD_BG = Color.WHITE;
    public static final Color BORDER_COLOR = new Color(226, 232, 240); // Slate 200 (#E2E8F0)

    public static final Color TEXT_PRIMARY = new Color(15, 23, 42);    // Slate 900
    public static final Color TEXT_SECONDARY = new Color(100, 116, 139); // Slate 500
    public static final Color TEXT_ON_DARK = new Color(248, 250, 252);

    public static final Color SUCCESS = new Color(16, 185, 129);       // Emerald (#10B981)
    public static final Color SUCCESS_SOFT = new Color(209, 250, 229);
    public static final Color INDIGO = new Color(99, 102, 241);        // Indigo (#6366F1)
    public static final Color INDIGO_SOFT = new Color(224, 231, 255);
    public static final Color DANGER = new Color(239, 68, 68);         // Red (#EF4444)
    public static final Color DANGER_HOVER = new Color(220, 38, 38);
    public static final Color DANGER_SOFT = new Color(254, 226, 226);

    private static final String FONT_FAMILY = detectBestFont();

    private UITheme() {
    }

    private static String detectBestFont() {
        String[] preferred = {"Inter", "Ubuntu", "Segoe UI", "SF Pro Display", "Cantarell", "SansSerif"};
        Set<String> available = new HashSet<>(Arrays.asList(
                GraphicsEnvironment.getLocalGraphicsEnvironment().getAvailableFontFamilyNames()
        ));
        for (String f : preferred) {
            if (available.contains(f)) {
                return f;
            }
        }
        return "SansSerif";
    }

    public static Font fontBold(int size) {
        return new Font(FONT_FAMILY, Font.BOLD, size);
    }

    public static Font fontRegular(int size) {
        return new Font(FONT_FAMILY, Font.PLAIN, size);
    }

    public static void enableSmoothRendering(Graphics2D g2) {
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_LCD_HRGB);
        g2.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
    }

    public static Color roleAccent(String role) {
        if (role == null) return PRIMARY;
        return switch (role.toUpperCase()) {
            case "ADMIN" -> INDIGO;
            case "RIDER" -> SUCCESS;
            default -> PRIMARY;
        };
    }

    public static Color roleSoftBg(String role) {
        if (role == null) return PRIMARY_SOFT;
        return switch (role.toUpperCase()) {
            case "ADMIN" -> INDIGO_SOFT;
            case "RIDER" -> SUCCESS_SOFT;
            default -> PRIMARY_SOFT;
        };
    }

    // --- Custom Rounded Card Panel ---
    public static class CardPanel extends JPanel {
        private final int radius;
        private Color fillColor;
        private Color strokeColor;

        public CardPanel(int radius, Color fillColor, Color strokeColor) {
            this.radius = radius;
            this.fillColor = fillColor;
            this.strokeColor = strokeColor;
            setOpaque(false);
        }

        public CardPanel() {
            this(18, CARD_BG, BORDER_COLOR);
        }

        public void setColors(Color fill, Color stroke) {
            this.fillColor = fill;
            this.strokeColor = stroke;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            enableSmoothRendering(g2);
            int w = getWidth();
            int h = getHeight();
            g2.setColor(fillColor);
            g2.fill(new RoundRectangle2D.Float(0, 0, w - 1, h - 1, radius, radius));
            if (strokeColor != null) {
                g2.setColor(strokeColor);
                g2.draw(new RoundRectangle2D.Float(0.5f, 0.5f, w - 2, h - 2, radius, radius));
            }
            g2.dispose();
            super.paintComponent(g);
        }
    }

    // --- Gradient Banner Panel ---
    public static class GradientBanner extends JPanel {
        private final Color startColor;
        private final Color endColor;
        private final int radius;

        public GradientBanner(Color startColor, Color endColor, int radius) {
            this.startColor = startColor;
            this.endColor = endColor;
            this.radius = radius;
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            enableSmoothRendering(g2);
            int w = getWidth();
            int h = getHeight();
            GradientPaint gp = new GradientPaint(0, 0, startColor, w, h, endColor);
            g2.setPaint(gp);
            g2.fill(new RoundRectangle2D.Float(0, 0, w, h, radius, radius));

            // Decorative subtle glow circles
            g2.setColor(new Color(255, 255, 255, 22));
            g2.fillOval(w - 140, -40, 180, 180);
            g2.fillOval(w - 70, h - 90, 130, 130);

            g2.dispose();
            super.paintComponent(g);
        }
    }

    // --- Modern Rounded Button with Hover Effect ---
    public static class ModernButton extends JButton {
        private Color normalBg;
        private Color hoverBg;
        private Color fgColor;
        private boolean hovered = false;
        private final int radius;

        public ModernButton(String text, Color normalBg, Color hoverBg, Color fgColor, int radius) {
            super(text);
            this.normalBg = normalBg;
            this.hoverBg = hoverBg;
            this.fgColor = fgColor;
            this.radius = radius;

            setFont(fontBold(13));
            setForeground(fgColor);
            setFocusPainted(false);
            setBorderPainted(false);
            setContentAreaFilled(false);
            setOpaque(false);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setBorder(new EmptyBorder(10, 18, 10, 18));

            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) {
                    hovered = true;
                    repaint();
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    hovered = false;
                    repaint();
                }
            });
        }

        public static ModernButton primary(String text) {
            return new ModernButton(text, PRIMARY, PRIMARY_HOVER, Color.WHITE, 12);
        }

        public static ModernButton secondary(String text) {
            return new ModernButton(text, new Color(241, 245, 249), new Color(226, 232, 240), TEXT_PRIMARY, 12);
        }

        public static ModernButton danger(String text) {
            return new ModernButton(text, DANGER, DANGER_HOVER, Color.WHITE, 12);
        }

        public void setPalette(Color normalBg, Color hoverBg, Color fgColor) {
            this.normalBg = normalBg;
            this.hoverBg = hoverBg;
            this.fgColor = fgColor;
            setForeground(fgColor);
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            enableSmoothRendering(g2);
            g2.setColor(isEnabled() ? (hovered ? hoverBg : normalBg) : BORDER_COLOR);
            g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), radius, radius));
            g2.dispose();
            super.paintComponent(g);
        }
    }

    // --- Modern Rounded TextField with Focus Ring ---
    public static class ModernTextField extends JTextField {
        private boolean focused = false;
        private String placeholder = "";

        public ModernTextField(String text, int columns) {
            super(text, columns);
            setOpaque(false);
            setFont(fontRegular(13));
            setForeground(TEXT_PRIMARY);
            setCaretColor(PRIMARY);
            setBorder(new EmptyBorder(10, 14, 10, 14));
            addFocusListener(new FocusAdapter() {
                @Override
                public void focusGained(FocusEvent e) {
                    focused = true;
                    repaint();
                }

                @Override
                public void focusLost(FocusEvent e) {
                    focused = false;
                    repaint();
                }
            });
        }

        public ModernTextField(int columns) {
            this("", columns);
        }

        public ModernTextField withPlaceholder(String placeholder) {
            this.placeholder = placeholder;
            return this;
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            enableSmoothRendering(g2);
            g2.setColor(isEditable() && isEnabled() ? Color.WHITE : new Color(248, 250, 252));
            g2.fill(new RoundRectangle2D.Float(0, 0, getWidth() - 1, getHeight() - 1, 12, 12));

            g2.setColor(focused ? PRIMARY : BORDER_COLOR);
            g2.setStroke(new BasicStroke(focused ? 1.8f : 1f));
            g2.draw(new RoundRectangle2D.Float(0.5f, 0.5f, getWidth() - 2, getHeight() - 2, 12, 12));
            g2.dispose();

            super.paintComponent(g);

            if (getText().isEmpty() && placeholder != null && !placeholder.isEmpty()) {
                Graphics2D gp = (Graphics2D) g.create();
                enableSmoothRendering(gp);
                gp.setColor(new Color(148, 163, 184));
                gp.setFont(getFont());
                FontMetrics fm = gp.getFontMetrics();
                int y = (getHeight() - fm.getHeight()) / 2 + fm.getAscent();
                gp.drawString(placeholder, 14, y);
                gp.dispose();
            }
        }
    }

    // --- Modern Rounded PasswordField with Focus Ring ---
    public static class ModernPasswordField extends JPasswordField {
        private boolean focused = false;
        private String placeholder = "";

        public ModernPasswordField(String text, int columns) {
            super(text, columns);
            setOpaque(false);
            setFont(fontRegular(13));
            setForeground(TEXT_PRIMARY);
            setCaretColor(PRIMARY);
            setBorder(new EmptyBorder(10, 14, 10, 14));
            addFocusListener(new FocusAdapter() {
                @Override
                public void focusGained(FocusEvent e) {
                    focused = true;
                    repaint();
                }

                @Override
                public void focusLost(FocusEvent e) {
                    focused = false;
                    repaint();
                }
            });
        }

        public ModernPasswordField(int columns) {
            this("", columns);
        }

        public ModernPasswordField withPlaceholder(String placeholder) {
            this.placeholder = placeholder;
            return this;
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            enableSmoothRendering(g2);
            g2.setColor(Color.WHITE);
            g2.fill(new RoundRectangle2D.Float(0, 0, getWidth() - 1, getHeight() - 1, 12, 12));

            g2.setColor(focused ? PRIMARY : BORDER_COLOR);
            g2.setStroke(new BasicStroke(focused ? 1.8f : 1f));
            g2.draw(new RoundRectangle2D.Float(0.5f, 0.5f, getWidth() - 2, getHeight() - 2, 12, 12));
            g2.dispose();

            super.paintComponent(g);

            if (getPassword().length == 0 && placeholder != null && !placeholder.isEmpty()) {
                Graphics2D gp = (Graphics2D) g.create();
                enableSmoothRendering(gp);
                gp.setColor(new Color(148, 163, 184));
                gp.setFont(getFont());
                FontMetrics fm = gp.getFontMetrics();
                int y = (getHeight() - fm.getHeight()) / 2 + fm.getAscent();
                gp.drawString(placeholder, 14, y);
                gp.dispose();
            }
        }
    }

    // --- Pill Badge Component ---
    public static class PillBadge extends JLabel {
        private final Color bg;

        public PillBadge(String text, Color bg, Color fg) {
            super(text);
            this.bg = bg;
            setForeground(fg);
            setFont(fontBold(11));
            setBorder(new EmptyBorder(4, 10, 4, 10));
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            enableSmoothRendering(g2);
            g2.setColor(bg);
            g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), getHeight(), getHeight()));
            g2.dispose();
            super.paintComponent(g);
        }
    }

    // --- Circular User Initials Avatar ---
    public static class AvatarCircle extends JComponent {
        private final String initials;
        private final Color bgColor;
        private final int size;

        public AvatarCircle(String fullName, Color bgColor, int size) {
            this.initials = extractInitials(fullName);
            this.bgColor = bgColor;
            this.size = size;
            setPreferredSize(new Dimension(size, size));
            setMinimumSize(new Dimension(size, size));
        }

        private static String extractInitials(String name) {
            if (name == null || name.isBlank()) return "U";
            String[] parts = name.trim().split("\\s+");
            if (parts.length == 1) {
                return parts[0].substring(0, 1).toUpperCase();
            }
            return (parts[0].substring(0, 1) + parts[parts.length - 1].substring(0, 1)).toUpperCase();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            enableSmoothRendering(g2);
            g2.setColor(bgColor);
            g2.fillOval(0, 0, size - 1, size - 1);

            g2.setColor(Color.WHITE);
            g2.setFont(fontBold(size / 3 + 2));
            FontMetrics fm = g2.getFontMetrics();
            int x = (size - fm.stringWidth(initials)) / 2;
            int y = (size - fm.getHeight()) / 2 + fm.getAscent();
            g2.drawString(initials, x, y);
            g2.dispose();
        }
    }

    // --- Reusable Dashboard KPI / Feature Stat Card ---
    public static CardPanel createStatCard(String tag, String value, String subtitle, Color accent, Color softAccent) {
        CardPanel card = new CardPanel(16, CARD_BG, BORDER_COLOR);
        card.setLayout(new BorderLayout(0, 8));
        card.setBorder(new EmptyBorder(16, 18, 16, 18));

        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);
        PillBadge badge = new PillBadge(tag, softAccent, accent);
        top.add(badge, BorderLayout.WEST);

        JLabel valueLabel = new JLabel(value);
        valueLabel.setFont(fontBold(20));
        valueLabel.setForeground(TEXT_PRIMARY);

        JLabel subLabel = new JLabel(subtitle);
        subLabel.setFont(fontRegular(12));
        subLabel.setForeground(TEXT_SECONDARY);

        JPanel center = new JPanel(new GridLayout(2, 1, 0, 3));
        center.setOpaque(false);
        center.add(valueLabel);
        center.add(subLabel);

        card.add(top, BorderLayout.NORTH);
        card.add(center, BorderLayout.CENTER);
        return card;
    }

    // --- Helper for Clean Form Labels ---
    public static JLabel fieldLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(fontBold(12));
        label.setForeground(new Color(51, 65, 85));
        return label;
    }

    // --- Modern JTable Styling ---
    public static void styleTable(JTable table) {
        table.setFont(fontRegular(13));
        table.setForeground(TEXT_PRIMARY);
        table.setBackground(Color.WHITE);
        table.setRowHeight(40);
        table.setShowVerticalLines(false);
        table.setGridColor(new Color(241, 245, 249));
        table.setSelectionBackground(PRIMARY_SOFT);
        table.setSelectionForeground(TEXT_PRIMARY);
        table.setIntercellSpacing(new Dimension(0, 1));

        JTableHeader header = table.getTableHeader();
        header.setFont(fontBold(12));
        header.setBackground(new Color(248, 250, 252));
        header.setForeground(TEXT_SECONDARY);
        header.setPreferredSize(new Dimension(header.getWidth(), 38));
        header.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, BORDER_COLOR));

        DefaultTableCellRenderer cellRenderer = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable tbl, Object val, boolean isSel, boolean hasFocus, int row, int col) {
                Component c = super.getTableCellRendererComponent(tbl, val, isSel, false, row, col);
                setBorder(new EmptyBorder(0, 12, 0, 12));
                if (!isSel) {
                    c.setBackground(row % 2 == 0 ? Color.WHITE : new Color(250, 252, 255));
                    if (col == 1 && val != null) {
                        c.setForeground(roleAccent(val.toString()));
                        setFont(fontBold(12));
                    } else {
                        c.setForeground(TEXT_PRIMARY);
                        setFont(fontRegular(13));
                    }
                }
                return c;
            }
        };
        for (int i = 0; i < table.getColumnCount(); i++) {
            table.getColumnModel().getColumn(i).setCellRenderer(cellRenderer);
        }
    }
}
