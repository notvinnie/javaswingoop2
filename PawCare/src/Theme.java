import javax.swing.*;
import javax.swing.border.*;
import javax.swing.plaf.basic.BasicButtonUI;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.text.JTextComponent;
import java.awt.*;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.Set;

public class Theme {
    public static final Color PRIMARY      = new Color(0x3A8F85);
    public static final Color PRIMARY_DARK = new Color(0x2C746B);
    public static final Color ACCENT       = new Color(0xF4A261);
    public static final Color BACKGROUND   = new Color(0xEAF4F1);
    public static final Color BG_TOP       = new Color(0xF4FAF8);
    public static final Color BG_BOTTOM    = new Color(0xD3EAE4);
    public static final Color CARD         = Color.WHITE;
    public static final Color TEXT         = new Color(0x2F3E3B);
    public static final Color MUTED        = new Color(0x6B7F7B);
    public static final Color BORDER       = new Color(0xC9DCD7);

    private static final Color GOOD = new Color(0x2E8B57);
    private static final Color WARN = new Color(0xD9822B);
    private static final Color BAD  = new Color(0xC0504D);

    // buttons with these texts get the white outlined style
    private static final Set<String> SECONDARY =
            Set.of("back", "log out", "cancel", "sign up", "back to login");

    // call this on every screen's panel
    public static void styleScreen(JPanel screen) {
        screen.setBackground(CARD);
        screen.setBorder(new CompoundBorder(
                new MatteBorder(5, 0, 0, 0, ACCENT),
                new CompoundBorder(
                        new LineBorder(BORDER, 1),
                        new EmptyBorder(20, 24, 20, 24))));
        styleTree(screen, null);
    }

    private static void styleTree(Container container, JPanel titledPanel) {
        for (Component c : container.getComponents()) {
            if (c instanceof JButton b) {
                styleButton(b);
            } else if (c instanceof JTextComponent f) {
                styleField(f, titledPanel);
            } else if (c instanceof JComboBox<?> box) {
                box.setBackground(Color.WHITE);
                box.setForeground(TEXT);
            } else if (c instanceof JLabel l) {
                l.setForeground(l.getFont().isBold() ? PRIMARY_DARK : TEXT);
            } else if (c instanceof JScrollPane sp) {
                sp.setBorder(new LineBorder(BORDER, 1, true));
                sp.getViewport().setBackground(Color.WHITE);
                if (sp.getViewport().getView() instanceof JTable t) {
                    styleTable(t);
                }
            } else if (c instanceof JPanel p) {
                p.setBackground(CARD);
                boolean titled = p.getBorder() instanceof TitledBorder;
                if (titled) {
                    TitledBorder tb = (TitledBorder) p.getBorder();
                    tb.setTitleColor(PRIMARY_DARK);
                    tb.setTitleFont(p.getFont().deriveFont(Font.BOLD, 12f));
                    tb.setBorder(new LineBorder(BORDER, 1, true));
                }
                styleTree(p, titled ? p : null);
            }
        }
    }

    // ---------- buttons ----------

    private static void styleButton(JButton b) {
        boolean secondary = SECONDARY.contains(b.getText().trim().toLowerCase());
        Color base  = secondary ? Color.WHITE : PRIMARY;
        Color hover = secondary ? BACKGROUND : PRIMARY_DARK;
        Color text  = secondary ? PRIMARY_DARK : Color.WHITE;

        b.setUI(new RoundedButtonUI());
        b.setOpaque(false);
        b.setFocusPainted(false);
        b.setBackground(base);
        b.setForeground(text);
        b.setFont(b.getFont().deriveFont(Font.BOLD));
        b.setBorder(new CompoundBorder(
                new RoundedBorder(PRIMARY, 14),
                new EmptyBorder(8, 16, 8, 16)));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.addMouseListener(new MouseAdapter() {
            @Override public void mouseEntered(MouseEvent e) { b.setBackground(hover); }
            @Override public void mouseExited(MouseEvent e)  { b.setBackground(base); }
        });
    }

    private static class RoundedButtonUI extends BasicButtonUI {
        @Override
        public void paint(Graphics g, JComponent c) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(c.getBackground());
            g2.fillRoundRect(0, 0, c.getWidth(), c.getHeight(), 14, 14);
            g2.dispose();
            super.paint(g, c);
        }
    }

    private static class RoundedBorder extends AbstractBorder {
        private final Color color;
        private final int arc;

        RoundedBorder(Color color, int arc) {
            this.color = color;
            this.arc = arc;
        }

        @Override
        public void paintBorder(Component c, Graphics g, int x, int y, int w, int h) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(color);
            g2.drawRoundRect(x, y, w - 1, h - 1, arc, arc);
            g2.dispose();
        }

        @Override
        public Insets getBorderInsets(Component c) {
            return new Insets(1, 1, 1, 1);
        }
    }

    // ---------- text fields ----------

    private static void styleField(JTextComponent f, JPanel titledPanel) {
        f.setBackground(Color.WHITE);
        f.setForeground(TEXT);
        f.setCaretColor(PRIMARY_DARK);

        if (titledPanel != null) {
            // the titled panel draws the box, so the highlight changes its line color
            TitledBorder tb = (TitledBorder) titledPanel.getBorder();
            f.setBorder(new EmptyBorder(4, 6, 4, 6));
            f.addFocusListener(new FocusAdapter() {
                @Override public void focusGained(FocusEvent e) {
                    tb.setBorder(new LineBorder(PRIMARY, 1, true));
                    titledPanel.repaint();
                }
                @Override public void focusLost(FocusEvent e) {
                    tb.setBorder(new LineBorder(BORDER, 1, true));
                    titledPanel.repaint();
                }
            });
        } else {
            f.setBorder(fieldBorder(BORDER));
            f.addFocusListener(new FocusAdapter() {
                @Override public void focusGained(FocusEvent e) { f.setBorder(fieldBorder(PRIMARY)); }
                @Override public void focusLost(FocusEvent e)   { f.setBorder(fieldBorder(BORDER)); }
            });
        }
    }

    private static Border fieldBorder(Color color) {
        return new CompoundBorder(new RoundedBorder(color, 10), new EmptyBorder(4, 8, 4, 8));
    }

    // ---------- tables ----------

    private static void styleTable(JTable t) {
        t.setRowHeight(30);
        t.setForeground(TEXT);
        t.setGridColor(BORDER);
        t.setShowVerticalLines(false);
        t.setSelectionBackground(new Color(0xCFE8E3));
        t.setSelectionForeground(TEXT);

        // header
        DefaultTableCellRenderer header = new DefaultTableCellRenderer();
        header.setBackground(PRIMARY);
        header.setForeground(Color.WHITE);
        header.setFont(t.getFont().deriveFont(Font.BOLD));
        header.setBorder(new EmptyBorder(6, 8, 6, 8));
        t.getTableHeader().setDefaultRenderer(header);
        t.getTableHeader().setReorderingAllowed(false);

        // striped rows, with colored status words
        t.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                                                           boolean isSelected, boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(
                        table, value, isSelected, false, row, column);
                setBorder(new EmptyBorder(0, 8, 0, 8));
                setFont(table.getFont());
                setForeground(TEXT);
                if (!isSelected) {
                    setBackground(row % 2 == 0 ? Color.WHITE : new Color(0xF3F9F7));
                }

                String s = value == null ? "" : value.toString();
                Color statusColor = switch (s) {
                    case "Confirmed", "Paid" -> GOOD;
                    case "Pending", "Unpaid", "Not billed" -> WARN;
                    case "Cancelled" -> BAD;
                    default -> null;
                };
                if (statusColor != null) {
                    setForeground(statusColor);
                    setFont(table.getFont().deriveFont(Font.BOLD));
                }
                return c;
            }
        });
    }

    // ---------- paw drawing (used by the background and header) ----------

    // draws a paw print centered near (cx, cy) in the graphics' current color
    public static void drawPaw(Graphics2D g, int cx, int cy, int s, double angle) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.translate(cx, cy);
        g2.rotate(angle);
        g2.fillOval(-s / 2, 0, s, (int) (s * 0.8));          // main pad
        int t = (int) (s * 0.36);                             // toe size
        int[][] toes = {
                {(int) (-0.62 * s), (int) (-0.12 * s)},
                {(int) (-0.22 * s), (int) (-0.42 * s)},
                {(int) (0.22 * s),  (int) (-0.42 * s)},
                {(int) (0.62 * s),  (int) (-0.12 * s)}
        };
        for (int[] p : toes) {
            g2.fillOval(p[0] - t / 2, p[1] - t / 2, t, t);
        }
        g2.dispose();
    }

    public static Icon pawIcon(int size, Color color) {
        return new Icon() {
            @Override
            public void paintIcon(Component c, Graphics g, int x, int y) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(color);
                int s = (int) (size / 1.7);
                drawPaw(g2, x + size / 2, y + size / 2 - (int) (0.1 * s), s, 0);
                g2.dispose();
            }
            @Override public int getIconWidth()  { return size; }
            @Override public int getIconHeight() { return size; }
        };
    }
}