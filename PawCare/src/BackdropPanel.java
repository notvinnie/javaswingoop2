import javax.swing.*;
import java.awt.*;

// paints the background and shadow, and sizes the card to fit the window
public class BackdropPanel extends JPanel {
    private final JPanel card;
    private final int prefW, prefH;

    public BackdropPanel(JPanel card, int prefW, int prefH) {
        super(null);
        this.card = card;
        this.prefW = prefW;
        this.prefH = prefH;
        add(card);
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

        // gradient background
        g2.setPaint(new GradientPaint(0, 0, Theme.BG_TOP, 0, h, Theme.BG_BOTTOM));
        g2.fillRect(0, 0, w, h);

        // soft circles
        g2.setColor(new Color(255, 255, 255, 80));
        g2.fillOval(-90, -90, 280, 280);
        g2.fillOval(w - 200, h - 170, 320, 320);

        // faint paw prints
        g2.setColor(new Color(58, 143, 133, 24));
        Theme.drawPaw(g2, (int) (w * 0.08), (int) (h * 0.72), 46, -0.4);
        Theme.drawPaw(g2, (int) (w * 0.14), (int) (h * 0.90), 30, 0.3);
        Theme.drawPaw(g2, (int) (w * 0.90), (int) (h * 0.22), 52, 0.5);
        Theme.drawPaw(g2, (int) (w * 0.84), (int) (h * 0.08), 30, -0.2);
        Theme.drawPaw(g2, (int) (w * 0.93), (int) (h * 0.80), 40, -0.6);

        // card shadow
        Rectangle r = card.getBounds();
        for (int i = 10; i >= 1; i--) {
            g2.setColor(new Color(30, 70, 65, 6));
            g2.fillRoundRect(r.x - i, r.y - i + 5, r.width + 2 * i, r.height + 2 * i, 16 + i, 16 + i);
        }
        g2.dispose();
    }
}