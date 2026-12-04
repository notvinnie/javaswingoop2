import javax.swing.*;
import java.awt.*;
import java.awt.event.HierarchyEvent;
import java.awt.geom.AffineTransform;
import java.awt.geom.Area;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Line2D;
import java.awt.geom.Path2D;
import java.awt.geom.Rectangle2D;
import java.awt.geom.RoundRectangle2D;
import java.util.Random;

public class BackdropPanel extends JPanel {
    private static final boolean ANIMATED = true;
    private static final int ITEM_COUNT = 18;
    private static final double SPEED = 1.0;
    private static final String MASCOT = "mixed";

    private static final int MARGIN_TOP = 46;
    private static final int MARGIN_BOTTOM = 16;
    private static final int MARGIN_SIDE = 20;

    private static int instances = 0;

    private enum Shape2 { PAW, BONE, HEART, SPARKLE }

    private static final Area BONE = new Area(new Rectangle2D.Double(-0.40, -0.11, 0.80, 0.22));
    private static final Area HEART = new Area();
    private static final Path2D SPARKLE = new Path2D.Double();

    static {
        double[][] knobs = {{-0.44, -0.10}, {-0.44, 0.10}, {0.44, -0.10}, {0.44, 0.10}};
        for (double[] k : knobs) {
            BONE.add(new Area(new Ellipse2D.Double(k[0] - 0.15, k[1] - 0.15, 0.30, 0.30)));
        }
        Path2D diamond = new Path2D.Double();
        diamond.moveTo(0, -0.42);
        diamond.lineTo(0.42, 0);
        diamond.lineTo(0, 0.42);
        diamond.lineTo(-0.42, 0);
        diamond.closePath();
        HEART.add(new Area(diamond));
        HEART.add(new Area(new Ellipse2D.Double(-0.51, -0.51, 0.60, 0.60)));
        HEART.add(new Area(new Ellipse2D.Double(-0.09, -0.51, 0.60, 0.60)));
        SPARKLE.moveTo(0, -0.5);
        SPARKLE.lineTo(0.12, -0.12);
        SPARKLE.lineTo(0.5, 0);
        SPARKLE.lineTo(0.12, 0.12);
        SPARKLE.lineTo(0, 0.5);
        SPARKLE.lineTo(-0.12, 0.12);
        SPARKLE.lineTo(-0.5, 0);
        SPARKLE.lineTo(-0.12, -0.12);
        SPARKLE.closePath();
    }

    private static class Item {
        double x, y, size, speed, angle, spin, sway, phase;
        int alpha;
        Shape2 shape;
    }

    private final JPanel card;
    private final int prefW, prefH;
    private final Item[] items = new Item[ITEM_COUNT];
    private final Random rnd = new Random(11);
    private final Timer timer;
    private final boolean dog;
    private long last = System.nanoTime();
    private double time = 0;
    private double lookX = 0, lookY = 0;
    private double nextBlink = 2.5;
    private double blinkUntil = 0;

    private static final double[][] GLOWS = {
            {0.10, 0.14, 150, 0}, {0.90, 0.86, 190, 1}, {0.78, 0.16, 110, 2}, {0.18, 0.86, 120, 1}
    };

    private static final Color[] GLOW_COLORS = {
            new Color(255, 214, 190, 90), new Color(190, 236, 226, 110), new Color(255, 236, 170, 90)
    };

    public BackdropPanel(JPanel card, int prefW, int prefH) {
        super(null);
        this.card = card;
        this.prefW = prefW;
        this.prefH = prefH;
        int index = instances++;
        this.dog = MASCOT.equals("dog") || (MASCOT.equals("mixed") && index % 2 == 1);
        add(card);

        for (int i = 0; i < ITEM_COUNT; i++) {
            items[i] = new Item();
            respawn(items[i], true);
        }

        timer = new Timer(33, e -> tick());

        addHierarchyListener(e -> {
            if ((e.getChangeFlags() & HierarchyEvent.SHOWING_CHANGED) != 0) {
                if (ANIMATED && isShowing()) {
                    last = System.nanoTime();
                    timer.start();
                } else {
                    timer.stop();
                }
            }
        });
    }

    private void respawn(Item p, boolean anywhere) {
        double roll = rnd.nextDouble();
        p.shape = roll < 0.45 ? Shape2.PAW : roll < 0.65 ? Shape2.BONE : roll < 0.85 ? Shape2.HEART : Shape2.SPARKLE;
        p.x = rnd.nextDouble();
        p.y = anywhere ? rnd.nextDouble() : 1.12;
        p.size = (p.shape == Shape2.SPARKLE ? 12 : 22) + rnd.nextDouble() * (p.shape == Shape2.SPARKLE ? 14 : 28);
        p.speed = (0.012 + rnd.nextDouble() * 0.020) * SPEED;
        p.angle = (rnd.nextDouble() - 0.5) * 0.9;
        p.spin = (rnd.nextDouble() - 0.5) * 0.16;
        p.sway = 0.01 + rnd.nextDouble() * 0.025;
        p.phase = rnd.nextDouble() * Math.PI * 2;
        p.alpha = 34 + rnd.nextInt(30);
    }

    private void tick() {
        long now = System.nanoTime();
        double dt = Math.min((now - last) / 1e9, 0.1);
        last = now;
        time += dt * SPEED;

        for (Item p : items) {
            p.y -= p.speed * dt;
            p.angle += p.spin * dt;
            if (p.y < -0.15) respawn(p, false);
        }

        double real = System.nanoTime() / 1e9;
        if (time > nextBlink) {
            blinkUntil = time + 0.16;
            nextBlink = time + 2.5 + rnd.nextDouble() * 3.5;
        }
        updateLook(real);
        repaint();
    }

    private void updateLook(double real) {
        double tx = 0, ty = 0;
        try {
            PointerInfo info = MouseInfo.getPointerInfo();
            if (info != null && isShowing()) {
                Point p = info.getLocation();
                SwingUtilities.convertPointFromScreen(p, this);
                Rectangle r = card.getBounds();
                double cx = r.x + r.width / 2.0;
                double cy = r.y - 10;
                tx = Math.max(-1, Math.min(1, (p.x - cx) / 140.0));
                ty = Math.max(-1, Math.min(1, (p.y - cy) / 160.0));
            }
        } catch (HeadlessException | SecurityException ignored) {
        }
        lookX += (tx * 2.6 - lookX) * 0.2;
        lookY += (ty * 1.8 - lookY) * 0.2;
    }

    @Override
    public void doLayout() {
        int w = Math.min(getWidth() - 2 * MARGIN_SIDE, (int) (prefW * 1.25));
        int availH = getHeight() - MARGIN_TOP - MARGIN_BOTTOM;
        int h = Math.min(availH, (int) (prefH * 1.25));
        w = Math.max(w, 200);
        h = Math.max(h, 200);
        card.setBounds((getWidth() - w) / 2, MARGIN_TOP + Math.max(0, (availH - h) / 2), w, h);
    }

    private static Shape place(Shape unit, double cx, double cy, double size, double angle) {
        AffineTransform at = new AffineTransform();
        at.translate(cx, cy);
        at.rotate(angle);
        at.scale(size, size);
        return at.createTransformedShape(unit);
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
        int w = getWidth(), h = getHeight();

        float breathe = (float) (0.5 + 0.5 * Math.sin(time * 0.35));
        int endY = (int) (h * (0.85 + 0.25 * breathe));
        g2.setPaint(new GradientPaint(0, 0, Theme.BG_TOP, w * 0.35f, endY, Theme.BG_BOTTOM));
        g2.fillRect(0, 0, w, h);

        for (int i = 0; i < GLOWS.length; i++) {
            double r = GLOWS[i][2];
            double cx = w * GLOWS[i][0] + Math.sin(time * 0.20 + i * 1.7) * 40;
            double cy = h * GLOWS[i][1] + Math.cos(time * 0.17 + i * 2.3) * 30;
            g2.setColor(GLOW_COLORS[(int) GLOWS[i][3]]);
            g2.fill(new Ellipse2D.Double(cx - r, cy - r, 2 * r, 2 * r));
        }

        for (Item p : items) {
            double px = (p.x + Math.sin(time * 0.6 + p.phase) * p.sway) * w;
            double py = p.y * h;
            switch (p.shape) {
                case PAW -> {
                    g2.setColor(new Color(47, 163, 150, p.alpha));
                    g2.fill(Theme.pawShape(px, py, p.size, p.angle));
                }
                case BONE -> {
                    g2.setColor(new Color(255, 142, 114, p.alpha));
                    g2.fill(place(BONE, px, py, p.size * 1.3, p.angle));
                }
                case HEART -> {
                    g2.setColor(new Color(255, 127, 158, p.alpha));
                    g2.fill(place(HEART, px, py, p.size * 0.9, p.angle * 0.4));
                }
                default -> {
                    double pulse = 0.75 + 0.25 * Math.sin(time * 2.2 + p.phase);
                    g2.setColor(new Color(255, 200, 87, Math.min(255, p.alpha + 40)));
                    g2.fill(place(SPARKLE, px, py, p.size * pulse, 0));
                }
            }
        }

        Rectangle r = card.getBounds();

        for (int i = 12; i >= 1; i--) {
            g2.setColor(new Color(30, 70, 65, 5));
            g2.fill(new RoundRectangle2D.Double(r.x - i, r.y - i + 6, r.width + 2 * i, r.height + 2 * i, 6 + i, 6 + i));
        }

        if (!MASCOT.equals("none")) {
            g2.translate(r.x + r.width / 2.0, r.y);
            if (dog) drawDog(g2); else drawCat(g2);
            g2.translate(-(r.x + r.width / 2.0), -r.y);
        }

        g2.dispose();
    }

    @Override
    protected void paintChildren(Graphics g) {
        super.paintChildren(g);
        if (MASCOT.equals("none")) return;
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
        Rectangle r = card.getBounds();
        g2.translate(r.x + r.width / 2.0, r.y);
        Color fur = dog ? new Color(0xE6BE92) : new Color(0xF6B26B);
        Color toe = dog ? new Color(0xB98A5E) : new Color(0xD98E45);
        for (int side = -1; side <= 1; side += 2) {
            double px = side * 60;
            g2.setColor(fur);
            g2.fill(new Ellipse2D.Double(px - 14, -9, 28, 17));
            g2.setColor(toe);
            g2.setStroke(new BasicStroke(1.6f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.draw(new Line2D.Double(px - 4.5, 2, px - 4.5, 6));
            g2.draw(new Line2D.Double(px + 4.5, 2, px + 4.5, 6));
        }
        g2.dispose();
    }

    private double eyeScale() {
        return time < blinkUntil ? 0.12 : 1.0;
    }

    private void drawCat(Graphics2D g) {
        Color fur = new Color(0xF6B26B);
        Color dark = new Color(0xD98E45);
        Color pink = new Color(0xFFC4C4);
        Color ink = new Color(0x2B3A38);

        for (int side = -1; side <= 1; side += 2) {
            Path2D ear = new Path2D.Double();
            ear.moveTo(side * 44, -2);
            ear.lineTo(side * 37, -44);
            ear.lineTo(side * 9, -24);
            ear.closePath();
            g.setColor(fur);
            g.fill(ear);
            Path2D inner = new Path2D.Double();
            inner.moveTo(side * 37, -10);
            inner.lineTo(side * 34, -35);
            inner.lineTo(side * 17, -23);
            inner.closePath();
            g.setColor(pink);
            g.fill(inner);
        }

        g.setColor(fur);
        g.fill(new Ellipse2D.Double(-47, -30, 94, 76));

        g.setColor(dark);
        g.setStroke(new BasicStroke(2.4f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.draw(new Line2D.Double(0, -29, 0, -21));
        g.draw(new Line2D.Double(-8, -28, -6.5, -21.5));
        g.draw(new Line2D.Double(8, -28, 6.5, -21.5));

        g.setColor(new Color(255, 150, 150, 120));
        g.fill(new Ellipse2D.Double(-40, -8, 14, 9));
        g.fill(new Ellipse2D.Double(26, -8, 14, 9));

        drawEyes(g, ink, 5.6, 7.2);

        g.setColor(new Color(0xE98A8A));
        Path2D nose = new Path2D.Double();
        nose.moveTo(-3.6, -6);
        nose.lineTo(3.6, -6);
        nose.lineTo(0, -1.8);
        nose.closePath();
        g.fill(nose);

        g.setColor(new Color(43, 58, 56, 85));
        g.setStroke(new BasicStroke(1.3f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        for (int side = -1; side <= 1; side += 2) {
            g.draw(new Line2D.Double(side * 36, -5, side * 54, -9));
            g.draw(new Line2D.Double(side * 36, -1, side * 55, -2));
        }
    }

    private void drawDog(Graphics2D g) {
        Color fur = new Color(0xE6BE92);
        Color ear = new Color(0x8D5B3A);
        Color muzzle = new Color(0xF8E6D2);
        Color ink = new Color(0x2B3A38);

        for (int side = -1; side <= 1; side += 2) {
            AffineTransform keep = g.getTransform();
            g.translate(side * 45, -2);
            g.rotate(side * 0.28);
            g.setColor(ear);
            g.fill(new Ellipse2D.Double(-12, -22, 24, 46));
            g.setTransform(keep);
        }

        g.setColor(fur);
        g.fill(new Ellipse2D.Double(-44, -30, 88, 76));

        g.setColor(ear);
        g.fill(new Ellipse2D.Double(-30, -22, 24, 26));

        g.setColor(muzzle);
        g.fill(new Ellipse2D.Double(-17, -8, 34, 24));

        drawEyes(g, ink, 5.4, 6.4);

        g.setColor(ink);
        g.fill(new Ellipse2D.Double(-6.5, -9, 13, 9.5));
        g.setColor(new Color(255, 255, 255, 170));
        g.fill(new Ellipse2D.Double(-3.5, -7.6, 4.2, 2.4));

        g.setColor(new Color(255, 150, 150, 110));
        g.fill(new Ellipse2D.Double(-42, -6, 13, 9));
        g.fill(new Ellipse2D.Double(29, -6, 13, 9));
    }

    private void drawEyes(Graphics2D g, Color ink, double rx, double ry) {
        double sc = eyeScale();
        for (int side = -1; side <= 1; side += 2) {
            double ex = side * 17 + lookX;
            double ey = -12 + lookY;
            double h = ry * 2 * sc;
            g.setColor(ink);
            g.fill(new Ellipse2D.Double(ex - rx, ey - h / 2.0, rx * 2, h));
            if (sc > 0.5) {
                g.setColor(Color.WHITE);
                g.fill(new Ellipse2D.Double(ex + rx * 0.05, ey - ry * 0.65, 3.6, 3.6));
                g.fill(new Ellipse2D.Double(ex - rx * 0.7, ey + ry * 0.25, 1.8, 1.8));
            }
        }
    }
}
