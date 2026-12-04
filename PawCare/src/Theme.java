import javax.swing.*;
import javax.swing.border.*;
import javax.swing.plaf.basic.BasicButtonUI;
import javax.swing.plaf.basic.BasicComboBoxUI;
import javax.swing.plaf.basic.BasicScrollBarUI;
import javax.swing.table.JTableHeader;
import javax.swing.table.TableCellRenderer;
import javax.swing.text.JTextComponent;
import java.awt.*;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.event.HierarchyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.AffineTransform;
import java.awt.geom.Area;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Line2D;
import java.awt.geom.Path2D;
import java.awt.geom.RoundRectangle2D;
import java.awt.image.BufferedImage;
import java.util.Set;

public class Theme {
    public static final Color PRIMARY      = new Color(0x2FA396);
    public static final Color PRIMARY_DARK = new Color(0x1E7C72);
    public static final Color PRIMARY_SOFT = new Color(0xE0F4F0);
    public static final Color ACCENT       = new Color(0xFF8E72);
    public static final Color SUNNY        = new Color(0xFFC857);
    public static final Color BACKGROUND   = new Color(0xFFF6EC);
    public static final Color BG_TOP       = new Color(0xFFF8F1);
    public static final Color BG_BOTTOM    = new Color(0xD8F1EA);
    public static final Color CARD         = Color.WHITE;
    public static final Color TEXT         = new Color(0x2B3A38);
    public static final Color MUTED        = new Color(0x6F8481);
    public static final Color BORDER       = new Color(0xD6E6E1);

    private static final Color GOOD  = new Color(0x2E9E68);
    private static final Color WARN  = new Color(0xDB8A1F);
    private static final Color BAD   = new Color(0xD9534F);
    private static final Color SKY   = new Color(0x4C9BE0);
    private static final Color AMBER = new Color(0xF0A531);
    private static final Color LILAC = new Color(0x8F7FE0);

    private static final Color[] TILES = {PRIMARY, ACCENT, SKY, AMBER, LILAC};

    private static final Set<String> SECONDARY =
            Set.of("back", "logout", "log out", "cancel", "sign up", "back to login");

    private static final Set<String> MENU = Set.of(
            "my pets", "book appointment", "medical bills", "medical records", "edit profile",
            "all pets", "all medical records", "pet owners", "appointments", "billing", "send reminders");

    private static final Set<String> HEADINGS = Set.of(
            "all pets", "appointments", "billing", "my bills", "medical records",
            "pet owners", "my pets", "sign up");

    private static final String HOVER = "pawcare.hover";
    private static final int SHADOW = 3;
    private static final int MENU_BADGE = 34;
    private static final double ARC = 8;

    private static int tileIndex = 0;

    private static final Area PAW_UNIT = new Area(new Ellipse2D.Double(-0.5, 0.0, 1.0, 0.8));

    static {
        double[][] toes = {{-0.62, -0.12}, {-0.22, -0.42}, {0.22, -0.42}, {0.62, -0.12}};
        for (double[] t : toes) {
            PAW_UNIT.add(new Area(new Ellipse2D.Double(t[0] - 0.18, t[1] - 0.18, 0.36, 0.36)));
        }
    }

    public static void installDefaults() {
        UIManager.put("OptionPane.background", CARD);
        UIManager.put("Panel.background", CARD);
        UIManager.put("OptionPane.messageForeground", TEXT);
        UIManager.put("Label.foreground", TEXT);
        UIManager.put("ToolTip.background", PRIMARY_DARK);
        UIManager.put("ToolTip.foreground", Color.WHITE);
        UIManager.put("ToolTip.border", new EmptyBorder(4, 8, 4, 8));
    }

    public static void styleScreen(JPanel screen) {
        tileIndex = 0;
        screen.setOpaque(true);
        screen.setBackground(CARD);
        screen.setBorder(new CardBorder());
        styleTree(screen, null);
    }

    private static void styleTree(Container container, JPanel titledPanel) {
        for (Component c : container.getComponents()) {
            if (c instanceof JButton b) {
                styleButton(b);
            } else if (c instanceof JTextComponent f) {
                styleField(f, titledPanel);
            } else if (c instanceof JComboBox<?> box) {
                styleCombo(box);
            } else if (c instanceof JLabel l) {
                styleLabel(l);
            } else if (c instanceof JScrollPane sp) {
                sp.setBorder(new LineBorder(BORDER, 1));
                sp.getViewport().setBackground(Color.WHITE);
                sp.getVerticalScrollBar().setUI(new SlimScrollBarUI());
                sp.getHorizontalScrollBar().setUI(new SlimScrollBarUI());
                sp.getVerticalScrollBar().setBackground(Color.WHITE);
                sp.getHorizontalScrollBar().setBackground(Color.WHITE);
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

    private static void styleLabel(JLabel l) {
        String text = l.getText() == null ? "" : l.getText().trim().toLowerCase();
        Font f = l.getFont();
        boolean listed = HEADINGS.contains(text);
        if (listed) {
            l.setFont(f.deriveFont(Font.BOLD, 20f));
        }
        if (listed || (f.isBold() && f.getSize2D() >= 17f)) {
            l.setForeground(PRIMARY_DARK);
            l.setIcon(pawIcon(22, ACCENT));
            l.setIconTextGap(9);
        } else if (text.equals("what would you like to do?")) {
            l.setForeground(MUTED);
        } else {
            l.setForeground(f.isBold() ? PRIMARY_DARK : TEXT);
        }
    }

    private enum Kind { PRIMARY, SECONDARY, DANGER, MENU }

    private enum Glyph {
        NONE, PAW, CALENDAR, COIN, CLIPBOARD, PERSON, PEOPLE, BELL, BACK, LOGOUT,
        LOGIN, PLUS, CHECK, CROSS, PENCIL, TRASH, CLOCK
    }

    private static Glyph glyphFor(String key) {
        return switch (key) {
            case "my pets", "all pets" -> Glyph.PAW;
            case "book appointment", "book", "appointments" -> Glyph.CALENDAR;
            case "medical bills", "billing", "pay", "compute" -> Glyph.COIN;
            case "medical records", "all medical records" -> Glyph.CLIPBOARD;
            case "edit profile", "sign up" -> Glyph.PERSON;
            case "pet owners" -> Glyph.PEOPLE;
            case "send reminders" -> Glyph.BELL;
            case "back", "back to login" -> Glyph.BACK;
            case "logout", "log out" -> Glyph.LOGOUT;
            case "login" -> Glyph.LOGIN;
            case "add", "new" -> Glyph.PLUS;
            case "save", "confirm", "create" -> Glyph.CHECK;
            case "cancel" -> Glyph.CROSS;
            case "edit" -> Glyph.PENCIL;
            case "delete" -> Glyph.TRASH;
            case "reschedule" -> Glyph.CLOCK;
            default -> Glyph.NONE;
        };
    }

    private static void drawGlyph(Graphics2D g, Glyph glyph, double x, double y, double size, Color color) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
        g2.translate(x, y);
        double k = size / 24.0;
        g2.scale(k, k);
        g2.setColor(color);
        g2.setStroke(new BasicStroke(2.1f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        switch (glyph) {
            case PAW -> g2.fill(pawShape(12, 8, 14.5, 0));
            case CALENDAR -> {
                g2.draw(new RoundRectangle2D.Double(4, 6, 16, 14, 4, 4));
                g2.draw(new Line2D.Double(4, 11, 20, 11));
                g2.draw(new Line2D.Double(8, 3.5, 8, 7.5));
                g2.draw(new Line2D.Double(16, 3.5, 16, 7.5));
                g2.fill(new Ellipse2D.Double(8, 14, 2.6, 2.6));
                g2.fill(new Ellipse2D.Double(13.4, 14, 2.6, 2.6));
            }
            case COIN -> {
                g2.draw(new Ellipse2D.Double(3.5, 3.5, 17, 17));
                g2.draw(new Ellipse2D.Double(8.5, 8.5, 7, 7));
            }
            case CLIPBOARD -> {
                g2.draw(new RoundRectangle2D.Double(5, 5, 14, 16, 4, 4));
                g2.fill(new RoundRectangle2D.Double(9, 2.5, 6, 5, 2.5, 2.5));
                g2.draw(new Line2D.Double(8.5, 12, 15.5, 12));
                g2.draw(new Line2D.Double(8.5, 16, 13.5, 16));
            }
            case PERSON -> {
                g2.draw(new Ellipse2D.Double(8, 3.5, 8, 8));
                Path2D body = new Path2D.Double();
                body.moveTo(4.5, 21);
                body.quadTo(4.5, 14, 12, 14);
                body.quadTo(19.5, 14, 19.5, 21);
                g2.draw(body);
            }
            case PEOPLE -> {
                g2.draw(new Ellipse2D.Double(4.5, 5, 7, 7));
                Path2D b1 = new Path2D.Double();
                b1.moveTo(2, 20.5);
                b1.quadTo(2, 14.5, 8, 14.5);
                b1.quadTo(14, 14.5, 14, 20.5);
                g2.draw(b1);
                g2.draw(new Ellipse2D.Double(14, 5, 6, 6));
                Path2D b2 = new Path2D.Double();
                b2.moveTo(16, 14.8);
                b2.quadTo(22, 14.8, 22, 20.5);
                g2.draw(b2);
            }
            case BELL -> {
                Path2D bell = new Path2D.Double();
                bell.moveTo(5.5, 17);
                bell.quadTo(8, 15.5, 8, 11);
                bell.quadTo(8, 6, 12, 6);
                bell.quadTo(16, 6, 16, 11);
                bell.quadTo(16, 15.5, 18.5, 17);
                bell.closePath();
                g2.draw(bell);
                g2.draw(new Line2D.Double(12, 3.5, 12, 6));
                g2.fill(new Ellipse2D.Double(10.2, 18.6, 3.6, 3));
            }
            case BACK -> {
                g2.draw(new Line2D.Double(19, 12, 5, 12));
                Path2D head = new Path2D.Double();
                head.moveTo(11, 6);
                head.lineTo(5, 12);
                head.lineTo(11, 18);
                g2.draw(head);
            }
            case LOGOUT -> {
                Path2D door = new Path2D.Double();
                door.moveTo(10, 4);
                door.lineTo(6, 4);
                door.quadTo(4, 4, 4, 6);
                door.lineTo(4, 18);
                door.quadTo(4, 20, 6, 20);
                door.lineTo(10, 20);
                g2.draw(door);
                g2.draw(new Line2D.Double(10, 12, 20, 12));
                Path2D head = new Path2D.Double();
                head.moveTo(16, 8);
                head.lineTo(20, 12);
                head.lineTo(16, 16);
                g2.draw(head);
            }
            case LOGIN -> {
                Path2D door = new Path2D.Double();
                door.moveTo(14, 4);
                door.lineTo(18, 4);
                door.quadTo(20, 4, 20, 6);
                door.lineTo(20, 18);
                door.quadTo(20, 20, 18, 20);
                door.lineTo(14, 20);
                g2.draw(door);
                g2.draw(new Line2D.Double(4, 12, 14, 12));
                Path2D head = new Path2D.Double();
                head.moveTo(10, 8);
                head.lineTo(14, 12);
                head.lineTo(10, 16);
                g2.draw(head);
            }
            case PLUS -> {
                g2.draw(new Line2D.Double(12, 5, 12, 19));
                g2.draw(new Line2D.Double(5, 12, 19, 12));
            }
            case CHECK -> {
                Path2D tick = new Path2D.Double();
                tick.moveTo(5, 12.5);
                tick.lineTo(10, 17.5);
                tick.lineTo(19, 7);
                g2.draw(tick);
            }
            case CROSS -> {
                g2.draw(new Line2D.Double(6, 6, 18, 18));
                g2.draw(new Line2D.Double(18, 6, 6, 18));
            }
            case PENCIL -> {
                Path2D pencil = new Path2D.Double();
                pencil.moveTo(5, 19);
                pencil.lineTo(6, 14);
                pencil.lineTo(16, 4);
                pencil.lineTo(20, 8);
                pencil.lineTo(10, 18);
                pencil.closePath();
                g2.draw(pencil);
                g2.draw(new Line2D.Double(13.5, 6.5, 17.5, 10.5));
            }
            case TRASH -> {
                g2.draw(new Line2D.Double(4.5, 7, 19.5, 7));
                Path2D handle = new Path2D.Double();
                handle.moveTo(9, 7);
                handle.lineTo(9, 4.5);
                handle.lineTo(15, 4.5);
                handle.lineTo(15, 7);
                g2.draw(handle);
                Path2D can = new Path2D.Double();
                can.moveTo(6.5, 7);
                can.lineTo(7.7, 19.5);
                can.lineTo(16.3, 19.5);
                can.lineTo(17.5, 7);
                g2.draw(can);
                g2.draw(new Line2D.Double(10.2, 10.5, 10.2, 16.5));
                g2.draw(new Line2D.Double(13.8, 10.5, 13.8, 16.5));
            }
            case CLOCK -> {
                g2.draw(new Ellipse2D.Double(3.5, 3.5, 17, 17));
                Path2D hands = new Path2D.Double();
                hands.moveTo(12, 7.5);
                hands.lineTo(12, 12);
                hands.lineTo(15.5, 14);
                g2.draw(hands);
            }
            default -> { }
        }
        g2.dispose();
    }

    private static Color lerp(Color a, Color b, float t) {
        float u = Math.max(0f, Math.min(1f, t));
        return new Color(
                Math.round(a.getRed() + (b.getRed() - a.getRed()) * u),
                Math.round(a.getGreen() + (b.getGreen() - a.getGreen()) * u),
                Math.round(a.getBlue() + (b.getBlue() - a.getBlue()) * u));
    }

    private static Color withAlpha(Color c, int alpha) {
        return new Color(c.getRed(), c.getGreen(), c.getBlue(), alpha);
    }

    private static class HoverAnim {
        float value;
        float target;
        private final javax.swing.Timer timer;
        private final JComponent owner;

        HoverAnim(JComponent owner) {
            this.owner = owner;
            this.timer = new javax.swing.Timer(16, e -> step());
        }

        void to(float t) {
            target = t;
            if (!timer.isRunning()) timer.start();
        }

        private void step() {
            float d = target - value;
            if (Math.abs(d) < 0.03f) {
                value = target;
                timer.stop();
            } else {
                value += d * 0.32f;
            }
            owner.repaint();
        }
    }

    private static void styleButton(JButton b) {
        String key = b.getText() == null ? "" : b.getText().trim().toLowerCase();
        Kind kind = MENU.contains(key) ? Kind.MENU
                : SECONDARY.contains(key) ? Kind.SECONDARY
                : key.equals("delete") ? Kind.DANGER
                : Kind.PRIMARY;
        Color tile = kind == Kind.MENU ? TILES[tileIndex++ % TILES.length] : PRIMARY;

        b.setUI(new PawButtonUI(kind, glyphFor(key), tile));
        b.setOpaque(false);
        b.setContentAreaFilled(false);
        b.setFocusPainted(false);
        b.setFont(b.getFont().deriveFont(Font.BOLD));
        b.setBorder(kind == Kind.MENU ? new EmptyBorder(7, 12, 7, 14) : new EmptyBorder(7, 16, 7, 16));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        HoverAnim anim = new HoverAnim(b);
        b.putClientProperty(HOVER, anim);
        b.addMouseListener(new MouseAdapter() {
            @Override public void mouseEntered(MouseEvent e) { anim.to(1f); }
            @Override public void mouseExited(MouseEvent e)  { anim.to(0f); }
        });
    }

    private static class PawButtonUI extends BasicButtonUI {
        private final Kind kind;
        private final Glyph glyph;
        private final Color tile;

        PawButtonUI(Kind kind, Glyph glyph, Color tile) {
            this.kind = kind;
            this.glyph = glyph;
            this.tile = tile;
        }

        @Override
        public Dimension getPreferredSize(JComponent c) {
            AbstractButton b = (AbstractButton) c;
            FontMetrics fm = b.getFontMetrics(b.getFont());
            Insets in = c.getInsets();
            int textW = fm.stringWidth(b.getText() == null ? "" : b.getText());
            if (kind == Kind.MENU) {
                return new Dimension(in.left + MENU_BADGE + 12 + textW + 14 + 12 + in.right,
                        in.top + MENU_BADGE + in.bottom + SHADOW);
            }
            int icon = glyph == Glyph.NONE ? 0 : 16;
            int gap = icon > 0 ? 8 : 0;
            return new Dimension(in.left + icon + gap + textW + in.right,
                    in.top + Math.max(fm.getHeight(), icon) + in.bottom + SHADOW);
        }

        @Override
        public Dimension getMinimumSize(JComponent c) {
            return getPreferredSize(c);
        }

        @Override
        public Dimension getMaximumSize(JComponent c) {
            return getPreferredSize(c);
        }

        @Override
        public void paint(Graphics g, JComponent c) {
            AbstractButton b = (AbstractButton) c;
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
            if (!b.isEnabled()) {
                g2.setComposite(AlphaComposite.SrcOver.derive(0.45f));
            }

            HoverAnim anim = (HoverAnim) b.getClientProperty(HOVER);
            float hv = anim == null ? 0f : anim.value;
            boolean pressed = b.getModel().isPressed() && b.getModel().isArmed();

            int w = c.getWidth();
            int bodyH = c.getHeight() - SHADOW;
            double y = pressed ? 2 : 1 - hv;

            Color fill;
            Color line = null;
            Color shadow;
            Color textColor;
            switch (kind) {
                case PRIMARY -> {
                    fill = lerp(PRIMARY, PRIMARY_DARK, hv);
                    shadow = new Color(0x17665E);
                    textColor = Color.WHITE;
                }
                case DANGER -> {
                    fill = lerp(BAD, new Color(0xC2433F), hv);
                    shadow = new Color(0x9E3532);
                    textColor = Color.WHITE;
                }
                case SECONDARY -> {
                    fill = lerp(Color.WHITE, PRIMARY_SOFT, hv);
                    line = lerp(BORDER, PRIMARY, hv);
                    shadow = BORDER;
                    textColor = PRIMARY_DARK;
                }
                default -> {
                    fill = lerp(Color.WHITE, lerp(Color.WHITE, tile, 0.12f), hv);
                    line = lerp(BORDER, tile, hv);
                    shadow = lerp(BORDER, tile, hv * 0.6f);
                    textColor = TEXT;
                }
            }

            g2.setColor(shadow);
            g2.fill(new RoundRectangle2D.Double(0, 3, w, bodyH, ARC, ARC));
            g2.setColor(fill);
            g2.fill(new RoundRectangle2D.Double(0, y, w, bodyH, ARC, ARC));
            if (line != null) {
                g2.setColor(line);
                g2.setStroke(new BasicStroke(1f));
                g2.draw(new RoundRectangle2D.Double(0.5, y + 0.5, w - 1, bodyH - 1, ARC, ARC));
            }

            g2.setFont(b.getFont());
            FontMetrics fm = g2.getFontMetrics();
            String text = b.getText() == null ? "" : b.getText();
            double cy = y + bodyH / 2.0;
            int textY = (int) Math.round(cy - fm.getHeight() / 2.0 + fm.getAscent());

            if (kind == Kind.MENU) {
                int left = c.getInsets().left;
                double by = cy - MENU_BADGE / 2.0;
                g2.setColor(tile);
                g2.fill(new Ellipse2D.Double(left, by, MENU_BADGE, MENU_BADGE));
                drawGlyph(g2, glyph, left + MENU_BADGE * 0.25, by + MENU_BADGE * 0.25, MENU_BADGE * 0.5, Color.WHITE);
                g2.setColor(textColor);
                g2.drawString(text, left + MENU_BADGE + 12, textY);
                double cx = w - 20 + hv * 3;
                g2.setColor(lerp(MUTED, tile, hv));
                g2.setStroke(new BasicStroke(2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                Path2D chevron = new Path2D.Double();
                chevron.moveTo(cx - 2.5, cy - 5);
                chevron.lineTo(cx + 2.5, cy);
                chevron.lineTo(cx - 2.5, cy + 5);
                g2.draw(chevron);
            } else {
                int icon = glyph == Glyph.NONE ? 0 : 16;
                int gap = icon > 0 && !text.isEmpty() ? 8 : 0;
                int contentW = icon + gap + fm.stringWidth(text);
                int x = (w - contentW) / 2;
                if (icon > 0) {
                    drawGlyph(g2, glyph, x, cy - icon / 2.0, icon, textColor);
                }
                g2.setColor(textColor);
                g2.drawString(text, x + icon + gap, textY);
            }
            g2.dispose();
        }
    }

    private static class CardBorder extends AbstractBorder {
        @Override
        public void paintBorder(Component c, Graphics g, int x, int y, int w, int h) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(BORDER);
            g2.drawRect(x, y, w - 1, h - 1);

            double[][] trail = {{w - 138, 44, 0}, {w - 102, 34, 1}, {w - 66, 44, 0}, {w - 30, 34, 1}};
            for (int i = 0; i < trail.length; i++) {
                double a = 30 + i * 12;
                g2.setColor(i == trail.length - 1 ? withAlpha(ACCENT, 90) : withAlpha(PRIMARY, (int) a));
                g2.fill(pawShape(x + trail[i][0], y + trail[i][1], 13, Math.PI / 2 + (trail[i][2] == 0 ? -0.2 : 0.2)));
            }

            g2.setPaint(new LinearGradientPaint(x, 0, x + w, 0,
                    new float[]{0f, 0.55f, 1f}, new Color[]{PRIMARY, ACCENT, SUNNY}));
            g2.fillRect(x, y, w, 5);
            g2.dispose();
        }

        @Override
        public Insets getBorderInsets(Component c) {
            return new Insets(26, 25, 21, 25);
        }
    }

    private static class FieldBorder extends AbstractBorder {
        private final boolean focused;

        FieldBorder(boolean focused) {
            this.focused = focused;
        }

        @Override
        public void paintBorder(Component c, Graphics g, int x, int y, int w, int h) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
            if (focused) {
                g2.setColor(withAlpha(PRIMARY, 70));
                g2.setStroke(new BasicStroke(2f));
                g2.draw(new RoundRectangle2D.Double(x + 1, y + 1, w - 2, h - 2, ARC + 2, ARC + 2));
            }
            g2.setColor(focused ? PRIMARY : BORDER);
            g2.setStroke(new BasicStroke(focused ? 1.5f : 1f));
            g2.draw(new RoundRectangle2D.Double(x + 2.5, y + 2.5, w - 5, h - 5, ARC, ARC));
            g2.dispose();
        }

        @Override
        public Insets getBorderInsets(Component c) {
            return new Insets(3, 3, 3, 3);
        }
    }

    private static Border fieldBorder(boolean focused) {
        return new CompoundBorder(new FieldBorder(focused), new EmptyBorder(3, 7, 3, 7));
    }

    private static void styleField(JTextComponent f, JPanel titledPanel) {
        f.setBackground(Color.WHITE);
        f.setForeground(TEXT);
        f.setCaretColor(PRIMARY_DARK);
        f.setSelectionColor(withAlpha(PRIMARY, 90));
        f.setSelectedTextColor(TEXT);

        if (titledPanel != null) {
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
            f.setBorder(fieldBorder(false));
            f.addFocusListener(new FocusAdapter() {
                @Override public void focusGained(FocusEvent e) { f.setBorder(fieldBorder(true)); }
                @Override public void focusLost(FocusEvent e)   { f.setBorder(fieldBorder(false)); }
            });
        }
    }

    private static class ComboUI extends BasicComboBoxUI {
        @Override
        protected JButton createArrowButton() {
            JButton arrow = new JButton() {
                @Override
                public void paint(Graphics g) {
                    Graphics2D g2 = (Graphics2D) g.create();
                    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                    g2.setColor(PRIMARY_DARK);
                    g2.setStroke(new BasicStroke(2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                    int cx = getWidth() / 2;
                    int cy = getHeight() / 2;
                    g2.drawPolyline(new int[]{cx - 4, cx, cx + 4}, new int[]{cy - 2, cy + 2, cy - 2}, 3);
                    g2.dispose();
                }
            };
            arrow.setBorder(new EmptyBorder(0, 0, 0, 0));
            arrow.setContentAreaFilled(false);
            arrow.setFocusPainted(false);
            arrow.setOpaque(false);
            arrow.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            return arrow;
        }

        @Override
        public void paintCurrentValueBackground(Graphics g, Rectangle bounds, boolean hasFocus) {
        }
    }

    @SuppressWarnings("unchecked")
    private static void styleCombo(JComboBox<?> raw) {
        JComboBox<Object> box = (JComboBox<Object>) raw;
        box.setUI(new ComboUI());
        box.setBackground(Color.WHITE);
        box.setForeground(TEXT);
        box.setBorder(new CompoundBorder(new FieldBorder(false), new EmptyBorder(1, 4, 1, 0)));
        box.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        box.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                                                          boolean selected, boolean focus) {
                JLabel l = (JLabel) super.getListCellRendererComponent(list, value, index, selected, false);
                l.setBorder(new EmptyBorder(5, 8, 5, 8));
                l.setForeground(TEXT);
                l.setBackground(selected && index >= 0 ? PRIMARY_SOFT : Color.WHITE);
                return l;
            }
        });
    }

    private static class SlimScrollBarUI extends BasicScrollBarUI {
        @Override
        protected JButton createDecreaseButton(int orientation) {
            return emptyButton();
        }

        @Override
        protected JButton createIncreaseButton(int orientation) {
            return emptyButton();
        }

        private JButton emptyButton() {
            JButton b = new JButton();
            Dimension zero = new Dimension(0, 0);
            b.setPreferredSize(zero);
            b.setMinimumSize(zero);
            b.setMaximumSize(zero);
            return b;
        }

        @Override
        protected void paintTrack(Graphics g, JComponent c, Rectangle r) {
        }

        @Override
        protected void paintThumb(Graphics g, JComponent c, Rectangle r) {
            if (r.isEmpty()) return;
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(isDragging || isThumbRollover() ? PRIMARY : withAlpha(PRIMARY, 120));
            g2.fill(new RoundRectangle2D.Double(r.x + 2, r.y + 2, r.width - 4, r.height - 4, 8, 8));
            g2.dispose();
        }

        @Override
        public Dimension getPreferredSize(JComponent c) {
            return new Dimension(12, 12);
        }
    }

    private static class HeaderRenderer extends JLabel implements TableCellRenderer {
        HeaderRenderer(Font base) {
            setOpaque(true);
            setBackground(PRIMARY);
            setForeground(Color.WHITE);
            setFont(base.deriveFont(Font.BOLD));
            setBorder(new EmptyBorder(0, 10, 0, 8));
        }

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                                                       boolean hasFocus, int row, int column) {
            setText(value == null ? "" : value.toString());
            return this;
        }

        @Override
        public Dimension getPreferredSize() {
            Dimension d = super.getPreferredSize();
            d.height = 36;
            return d;
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            g.setColor(ACCENT);
            g.fillRect(0, getHeight() - 3, getWidth(), 3);
        }
    }

    private static class CellRenderer extends JLabel implements TableCellRenderer {
        private static final Color STRIPE = new Color(0xF6FBFA);
        private static final Color HOVER_ROW = new Color(0xE9F7F4);
        private static final Color SELECTED = new Color(0xCDEEE7);
        private static final Color LINE = new Color(0xE8F0EE);

        private final int[] hoverRow;
        private Color chip;
        private Color rowBackground = Color.WHITE;
        private boolean selectedFirst;

        CellRenderer(int[] hoverRow) {
            this.hoverRow = hoverRow;
            setOpaque(false);
        }

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                                                       boolean hasFocus, int row, int column) {
            String s = value == null ? "" : value.toString();
            chip = switch (s) {
                case "Confirmed", "Paid" -> GOOD;
                case "Pending", "Unpaid", "Not billed" -> WARN;
                case "Cancelled" -> BAD;
                default -> null;
            };
            setText(s);
            setFont(chip != null ? table.getFont().deriveFont(Font.BOLD) : table.getFont());
            setForeground(chip != null ? chip : TEXT);
            setBorder(new EmptyBorder(0, chip != null ? 18 : 10, 0, 8));
            rowBackground = isSelected ? SELECTED
                    : row == hoverRow[0] ? HOVER_ROW
                    : row % 2 == 0 ? Color.WHITE : STRIPE;
            selectedFirst = isSelected && column == 0;
            return this;
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(rowBackground);
            g2.fillRect(0, 0, getWidth(), getHeight());
            g2.setColor(LINE);
            g2.fillRect(0, getHeight() - 1, getWidth(), 1);
            if (selectedFirst) {
                g2.setColor(ACCENT);
                g2.fillRect(0, 0, 4, getHeight());
            }
            if (chip != null) {
                int tw = getFontMetrics(getFont()).stringWidth(getText());
                g2.setColor(withAlpha(chip, 36));
                g2.fill(new RoundRectangle2D.Double(8, (getHeight() - 24) / 2.0, tw + 20, 24, 8, 8));
            }
            g2.dispose();
            super.paintComponent(g);
        }
    }

    private static void styleTable(JTable t) {
        t.setRowHeight(36);
        t.setForeground(TEXT);
        t.setShowGrid(false);
        t.setIntercellSpacing(new Dimension(0, 0));
        t.setFillsViewportHeight(true);
        t.setBackground(Color.WHITE);
        t.setSelectionBackground(new Color(0xCDEEE7));
        t.setSelectionForeground(TEXT);

        JTableHeader header = t.getTableHeader();
        header.setDefaultRenderer(new HeaderRenderer(t.getFont()));
        header.setReorderingAllowed(false);
        header.setBackground(PRIMARY);

        int[] hoverRow = {-1};
        CellRenderer renderer = new CellRenderer(hoverRow);
        t.setDefaultRenderer(Object.class, renderer);
        t.setDefaultRenderer(Number.class, renderer);
        t.addMouseMotionListener(new MouseAdapter() {
            @Override public void mouseMoved(MouseEvent e) {
                int r = t.rowAtPoint(e.getPoint());
                if (r != hoverRow[0]) {
                    hoverRow[0] = r;
                    t.repaint();
                }
            }
        });
        t.addMouseListener(new MouseAdapter() {
            @Override public void mouseExited(MouseEvent e) {
                hoverRow[0] = -1;
                t.repaint();
            }
        });
    }

    public static Shape pawShape(double cx, double cy, double s, double angle) {
        AffineTransform at = new AffineTransform();
        at.translate(cx, cy);
        at.rotate(angle);
        at.scale(s, s);
        return at.createTransformedShape(PAW_UNIT);
    }

    public static void drawPaw(Graphics2D g, int cx, int cy, int s, double angle) {
        g.fill(pawShape(cx, cy, s, angle));
    }

    public static Icon pawIcon(int size, Color color) {
        return new Icon() {
            @Override
            public void paintIcon(Component c, Graphics g, int x, int y) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(color);
                double s = size / 1.7;
                g2.fill(pawShape(x + size / 2.0, y + size / 2.0 - 0.1 * s, s, 0));
                g2.dispose();
            }
            @Override public int getIconWidth()  { return size; }
            @Override public int getIconHeight() { return size; }
        };
    }

    public static Image appIcon() {
        int size = 64;
        BufferedImage img = new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = img.createGraphics();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setPaint(new GradientPaint(0, 0, PRIMARY, size, size, PRIMARY_DARK));
        g2.fill(new Ellipse2D.Double(1, 1, size - 2, size - 2));
        g2.setColor(Color.WHITE);
        g2.fill(pawShape(size / 2.0, size / 2.0 - 5, 30, 0));
        g2.dispose();
        return img;
    }

    public static class Header extends JPanel {
        private String name;
        private String role;
        private final long start = System.nanoTime();
        private final javax.swing.Timer timer;

        public Header() {
            setOpaque(true);
            setPreferredSize(new Dimension(100, 68));
            timer = new javax.swing.Timer(50, e -> repaint());
            addHierarchyListener(e -> {
                if ((e.getChangeFlags() & HierarchyEvent.SHOWING_CHANGED) != 0) {
                    if (isShowing()) timer.start();
                    else timer.stop();
                }
            });
        }

        public void setUser(String name, String role) {
            this.name = name;
            this.role = role;
            repaint();
        }

        public void clearUser() {
            name = null;
            role = null;
            repaint();
        }

        private static String initials(String full) {
            String[] parts = full.trim().split("\\s+");
            String first = parts[0].isEmpty() ? "?" : parts[0].substring(0, 1);
            String last = parts.length > 1 ? parts[parts.length - 1].substring(0, 1) : "";
            return (first + last).toUpperCase();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            int w = getWidth();
            int h = getHeight();
            int body = h - 4;

            g2.setPaint(new GradientPaint(0, 0, PRIMARY_DARK, w, 0, PRIMARY));
            g2.fillRect(0, 0, w, h);

            g2.setColor(new Color(255, 255, 255, 20));
            g2.fill(new Ellipse2D.Double(w - 260, -90, 220, 220));
            g2.fill(new Ellipse2D.Double(w * 0.45, -110, 160, 160));
            g2.fill(new Ellipse2D.Double(190, body - 30, 90, 90));

            double t = ((System.nanoTime() - start) / 1e9) % 6.0;
            int trailStart = 300;
            int trailEnd = w - 250;
            int count = Math.max(0, (trailEnd - trailStart) / 46);
            double fadeOut = t > 5.0 ? Math.max(0, 1 - (t - 5.0)) : 1;
            for (int k = 0; k < count; k++) {
                double appear = 0.3 + k * 0.26;
                double a = Math.max(0, Math.min(1, (t - appear) / 0.35)) * fadeOut;
                if (a <= 0) continue;
                double px = trailStart + k * 46;
                double py = body / 2.0 + (k % 2 == 0 ? -7 : 7);
                g2.setColor(new Color(255, 255, 255, (int) (70 * a)));
                g2.fill(pawShape(px, py - 3, 11, Math.PI / 2 + (k % 2 == 0 ? -0.18 : 0.18)));
            }

            g2.setPaint(new LinearGradientPaint(0, 0, w, 0,
                    new float[]{0f, 0.5f, 1f}, new Color[]{ACCENT, SUNNY, ACCENT}));
            g2.fillRect(0, h - 4, w, 4);

            int badge = 44;
            double bx = 18;
            double by = (body - badge) / 2.0;
            g2.setColor(new Color(0, 0, 0, 28));
            g2.fill(new Ellipse2D.Double(bx, by + 2, badge, badge));
            g2.setColor(Color.WHITE);
            g2.fill(new Ellipse2D.Double(bx, by, badge, badge));
            g2.setColor(PRIMARY);
            g2.fill(pawShape(bx + badge / 2.0, by + badge / 2.0 - 3, 23, 0));

            Font base = getFont();
            g2.setFont(base.deriveFont(Font.BOLD, 22f));
            g2.setColor(Color.WHITE);
            g2.drawString("PawCare", (int) (bx + badge + 14), (int) by + 24);
            g2.setFont(base.deriveFont(Font.PLAIN, 11.5f));
            g2.setColor(new Color(255, 255, 255, 205));
            g2.drawString("Veterinary Clinic System", (int) (bx + badge + 15), (int) by + 40);

            if (name != null) {
                int av = 38;
                double ax = w - 18 - av;
                double ay = (body - av) / 2.0;
                g2.setColor(new Color(255, 255, 255, 52));
                g2.fill(new Ellipse2D.Double(ax, ay, av, av));
                g2.setColor(Color.WHITE);
                g2.setStroke(new BasicStroke(1.5f));
                g2.draw(new Ellipse2D.Double(ax, ay, av, av));
                g2.setFont(base.deriveFont(Font.BOLD, 14f));
                FontMetrics fm = g2.getFontMetrics();
                String ini = initials(name);
                g2.drawString(ini, (float) (ax + (av - fm.stringWidth(ini)) / 2.0),
                        (float) (ay + (av - fm.getHeight()) / 2.0 + fm.getAscent()));

                g2.setFont(base.deriveFont(Font.BOLD, 13.5f));
                fm = g2.getFontMetrics();
                int nameW = fm.stringWidth(name);
                g2.drawString(name, (int) (ax - 12 - nameW), (int) ay + 15);
                g2.setFont(base.deriveFont(Font.PLAIN, 11.5f));
                fm = g2.getFontMetrics();
                g2.setColor(SUNNY);
                g2.drawString(role == null ? "" : role, (int) (ax - 12 - fm.stringWidth(role == null ? "" : role)), (int) ay + 31);
            }
            g2.dispose();
        }
    }
}
