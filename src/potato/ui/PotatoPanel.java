package potato.ui;

import potato.model.Potato;
import javax.swing.JPanel;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;

/**
 * Draws the potato with simple shapes (ovals, lines and arcs).
 * The face changes with the potato's mood, and the potato grows as it gets older.
 */
public class PotatoPanel extends JPanel {

    private Potato potato;

    public PotatoPanel(Potato potato) {
        this.potato = potato;
        setPreferredSize(new Dimension(300, 250));
        setBackground(new Color(150, 210, 240));   // sky blue
    }

    public void setPotato(Potato potato) {
        this.potato = potato;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int groundY = getHeight() - 40;

        // Ground
        g2.setColor(new Color(110, 70, 40));
        g2.fillRect(0, groundY, getWidth(), 40);

        // Body: grows from 80 to 140 pixels wide as the potato gets older
        int width = 80 + Math.min(potato.getAge(), 120) / 2;
        int height = width * 8 / 10;
        int x = getWidth() / 2 - width / 2;
        int y = groundY - height + 10;
        int centerX = getWidth() / 2;

        if (potato.isAlive()) {
            g2.setColor(potato.getColor());
        } else {
            g2.setColor(Color.GRAY);
        }
        g2.fillOval(x, y, width, height);

        // Face
        g2.setColor(Color.BLACK);
        g2.setStroke(new BasicStroke(3));
        int eyeY = y + height / 3;
        int leftEyeX = centerX - width / 5;
        int rightEyeX = centerX + width / 5;
        int mouthY = y + height * 6 / 10;
        String mood = potato.getMood();

        if (mood.equals("Dead")) {
            // X X eyes
            drawX(g2, leftEyeX, eyeY);
            drawX(g2, rightEyeX, eyeY);
            g2.drawLine(centerX - 12, mouthY + 5, centerX + 12, mouthY + 5);
            return;
        }

        // Round eyes
        g2.fillOval(leftEyeX - 5, eyeY - 5, 10, 10);
        g2.fillOval(rightEyeX - 5, eyeY - 5, 10, 10);

        if (mood.equals("Happy")) {
            g2.drawArc(centerX - 15, mouthY - 10, 30, 20, 180, 180);   // smile
        } else if (mood.equals("Okay")) {
            g2.drawLine(centerX - 12, mouthY, centerX + 12, mouthY);   // straight mouth
        } else {
            g2.drawArc(centerX - 15, mouthY, 30, 20, 0, 180);          // frown (Sad or Sick)
        }
    }

    private void drawX(Graphics2D g2, int cx, int cy) {
        g2.drawLine(cx - 5, cy - 5, cx + 5, cy + 5);
        g2.drawLine(cx - 5, cy + 5, cx + 5, cy - 5);
    }
}
