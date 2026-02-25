import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.List;

public class GameMenu extends JPanel implements KeyListener {

    private static final int WIDTH = 625;
    private static final int HEIGHT = 625;
    private static final Color BG_COLOR = new Color(15, 15, 15);
    private static final Color SELECTED_COLOR = new Color(0, 200, 0);
    private static final Color UNSELECTED_COLOR = new Color(120, 120, 120);

    private final List<MenuItem> items = List.of(
            new MenuItem("Play", "Start a new game"),
            new MenuItem("Leaderboard", "View top scores"),
            new MenuItem("Quit", "Exit the game")
    );

    private int selectedIndex = 0;
    private final Runnable onPlay;
    private final Runnable onLeaderboard;
    private final Runnable onQuit;

    private float titlePulse = 0f;

    public GameMenu(Runnable onPlay, Runnable onLeaderboard, Runnable onQuit) {
        this.onPlay = onPlay;
        this.onLeaderboard = onLeaderboard;
        this.onQuit = onQuit;

        setPreferredSize(new Dimension(WIDTH, HEIGHT));
        setBackground(BG_COLOR);
        setFocusable(true);
        addKeyListener(this);

        // Animate title glow
        Timer pulseTimer = new Timer(50, e -> {
            titlePulse += 0.08f;
            repaint();
        });
        pulseTimer.start();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        drawBackground(g2);
        drawTitle(g2);
        drawMenuItems(g2);
        drawControls(g2);
    }

    private void drawBackground(Graphics2D g2) {
        // Subtle grid
        g2.setColor(new Color(25, 25, 25));
        for (int x = 0; x < WIDTH; x += 25) {
            g2.drawLine(x, 0, x, HEIGHT);
        }
        for (int y = 0; y < HEIGHT; y += 25) {
            g2.drawLine(0, y, WIDTH, y);
        }

        // Decorative snake shape
        g2.setColor(new Color(0, 60, 0));
        int[] snakeX = {80, 105, 130, 155, 180, 180, 180, 155, 130};
        int[] snakeY = {500, 500, 500, 500, 500, 525, 550, 550, 550};
        for (int i = 0; i < snakeX.length; i++) {
            g2.fillRoundRect(snakeX[i], snakeY[i], 23, 23, 6, 6);
        }
        // Snake head
        g2.setColor(new Color(0, 100, 0));
        g2.fillRoundRect(snakeX[0], snakeY[0], 23, 23, 6, 6);
    }

    private void drawTitle(Graphics2D g2) {
        float glow = (float) (Math.sin(titlePulse) * 0.3 + 0.7);
        g2.setColor(new Color(0, (int) (200 * glow), 0));
        g2.setFont(new Font("SansSerif", Font.BOLD, 64));
        String title = "SNAKE";
        FontMetrics fm = g2.getFontMetrics();
        g2.drawString(title, (WIDTH - fm.stringWidth(title)) / 2, 160);

        g2.setColor(new Color(100, 100, 100));
        g2.setFont(new Font("SansSerif", Font.PLAIN, 16));
        String subtitle = "A Classic Arcade Game";
        fm = g2.getFontMetrics();
        g2.drawString(subtitle, (WIDTH - fm.stringWidth(subtitle)) / 2, 195);
    }

    private void drawMenuItems(Graphics2D g2) {
        int startY = 270;
        int spacing = 70;

        for (int i = 0; i < items.size(); i++) {
            MenuItem item = items.get(i);
            boolean selected = i == selectedIndex;

            // Selection indicator
            if (selected) {
                g2.setColor(new Color(0, 60, 0));
                g2.fillRoundRect(WIDTH / 2 - 130, startY + i * spacing - 30, 260, 50, 10, 10);
                g2.setColor(SELECTED_COLOR);
                g2.drawRoundRect(WIDTH / 2 - 130, startY + i * spacing - 30, 260, 50, 10, 10);

                // Arrow
                g2.drawString(">", WIDTH / 2 - 115, startY + i * spacing);
            }

            // Item label
            g2.setColor(selected ? SELECTED_COLOR : UNSELECTED_COLOR);
            g2.setFont(new Font("SansSerif", selected ? Font.BOLD : Font.PLAIN, 28));
            FontMetrics fm = g2.getFontMetrics();
            g2.drawString(item.label(), (WIDTH - fm.stringWidth(item.label())) / 2,
                    startY + i * spacing);

            // Description
            if (selected) {
                g2.setFont(new Font("SansSerif", Font.PLAIN, 13));
                g2.setColor(new Color(150, 150, 150));
                fm = g2.getFontMetrics();
                g2.drawString(item.description(),
                        (WIDTH - fm.stringWidth(item.description())) / 2,
                        startY + i * spacing + 20);
            }
        }
    }

    private void drawControls(Graphics2D g2) {
        g2.setColor(new Color(80, 80, 80));
        g2.setFont(new Font("SansSerif", Font.PLAIN, 13));
        String controls = "UP/DOWN to select  |  ENTER to confirm";
        FontMetrics fm = g2.getFontMetrics();
        g2.drawString(controls, (WIDTH - fm.stringWidth(controls)) / 2, HEIGHT - 30);
    }

    @Override
    public void keyPressed(KeyEvent e) {
        switch (e.getKeyCode()) {
            case KeyEvent.VK_UP, KeyEvent.VK_W ->
                    selectedIndex = (selectedIndex - 1 + items.size()) % items.size();
            case KeyEvent.VK_DOWN, KeyEvent.VK_S ->
                    selectedIndex = (selectedIndex + 1) % items.size();
            case KeyEvent.VK_ENTER, KeyEvent.VK_SPACE -> {
                switch (selectedIndex) {
                    case 0 -> onPlay.run();
                    case 1 -> onLeaderboard.run();
                    case 2 -> onQuit.run();
                }
            }
        }
        repaint();
    }

    @Override
    public void keyReleased(KeyEvent e) {}

    @Override
    public void keyTyped(KeyEvent e) {}

    private record MenuItem(String label, String description) {}
}
