import javax.swing.*;
import java.awt.*;
import java.awt.event.HierarchyEvent;
import java.util.Random;

// animated backdrop: floating paw prints, drifting glow circles, breathing gradient.
// also sizes the card to fit the window and paints its shadow.
public class BackdropPanel extends JPanel {
    // ---- easy knobs ----
    private static final boolean ANIMATED = true;   // false = static background
    private static final int PAW_COUNT = 14;        // how many paw prints float around
    private static final double SPEED = 1.0;        // 0.5 = slower, 2.0 = faster
    // --------------------

    private static class Paw {
        double x, y, size, speed, angle, spin, sway, phase;
        int alpha;
    }

    private final JPanel card;
    private final int prefW, prefH;
    private final Paw[] paws = new Paw[PAW_COUNT];
    private final Random rnd = new Random(7);
    private final Timer timer;
    private long last = System.nanoTime();
    private double time = 0;

    // glow circles: x fraction, y fraction, radius
    private static final double[][] GLOWS = {
            {0.10, 0.12, 150}, {0.88, 0.85, 190}, {0.75, 0.15, 110}, {0.20, 0.85, 120}
    };

    public BackdropPanel(JPanel card, int prefW, int prefH) {
        super(null);
        this.card = card;
        this.prefW = prefW;
        this.prefH = prefH;
        add(card);

        for (int i = 0; i < PAW_COUNT; i++) {
            paws[i] = new Paw();
            respawn(paws[i], true);
        }

        timer = new Timer(33, e -> tick());   // about 30 frames per second

        // only animate while this screen is actually visible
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

    private void respawn(Paw p, boolean anywhere) {
        p.x = rnd.nextDouble();
        p.y = anywhere ? rnd.nextDouble() : 1.12;
        p.size = 22 + rnd.nextDouble() * 34;
        p.speed = (0.012 + rnd.nextDouble() * 0.020) * SPEED;   // screen heights per second
        p.angle = (rnd.nextDouble() - 0.5) * 0.8;
        p.spin = (rnd.nextDouble() - 0.5) * 0.15;
        p.sway = 0.01 + rnd.nextDouble() * 0.025;
        p.phase = rnd.nextDouble() * Math.PI * 2;
        p.alpha = 18 + rnd.nextInt(18);
    }

    private void tick() {
        long now = System.nanoTime();
        double dt = Math.min((now - last) / 1e9, 0.1);
        last = now;
        time += dt * SPEED;

        for (Paw p : paws) {
            p.y -= p.speed * dt;
            p.angle += p.spin * dt;
            if (p.y < -0.15) respawn(p, false);
        }
        repaint();
    }

    @Override
    public void doLayout() {
        int margin = 20;
        int w = Math.min(getWidth() - 2 * margin, (int) (prefW * 1.25));
        int h = Math.min(getHeight() - 2 * margin, (int) (prefH * 1.25));
        w = Math.max(w, 200);
        h = Math.max(h, 200);
        card.setBounds((getWidth() - w) / 2, (getHeight() - h) / 2, w, h);
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        int w = getWidth(), h = getHeight();

        // gradient that slowly "breathes"
        float breathe = (float) (0.5 + 0.5 * Math.sin(time * 0.35));
        int endY = (int) (h * (0.85 + 0.25 * breathe));
        g2.setPaint(new GradientPaint(0, 0, Theme.BG_TOP, 0, endY, Theme.BG_BOTTOM));
        g2.fillRect(0, 0, w, h);

        // soft glow circles drifting around
        for (int i = 0; i < GLOWS.length; i++) {
            double r = GLOWS[i][2];
            double cx = w * GLOWS[i][0] + Math.sin(time * 0.20 + i * 1.7) * 40;
            double cy = h * GLOWS[i][1] + Math.cos(time * 0.17 + i * 2.3) * 30;
            g2.setColor(new Color(255, 255, 255, 70));
            g2.fillOval((int) (cx - r), (int) (cy - r), (int) (2 * r), (int) (2 * r));
        }

        // floating paw prints
        for (Paw p : paws) {
            int px = (int) ((p.x + Math.sin(time * 0.6 + p.phase) * p.sway) * w);
            int py = (int) (p.y * h);
            g2.setColor(new Color(58, 143, 133, p.alpha));
            Theme.drawPaw(g2, px, py, (int) p.size, p.angle);
        }

        // card shadow
        Rectangle r = card.getBounds();
        for (int i = 10; i >= 1; i--) {
            g2.setColor(new Color(30, 70, 65, 6));
            g2.fillRoundRect(r.x - i, r.y - i + 5, r.width + 2 * i, r.height + 2 * i, 16 + i, 16 + i);
        }
        g2.dispose();
    }
}