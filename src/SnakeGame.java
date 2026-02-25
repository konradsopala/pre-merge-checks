import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;
import java.util.Random;

public class SnakeGame extends JPanel implements ActionListener, KeyListener {

    private static final int TILE_SIZE = 25;
    private static final int GRID_WIDTH = 25;
    private static final int GRID_HEIGHT = 25;
    private static final int BOARD_WIDTH = TILE_SIZE * GRID_WIDTH;
    private static final int BOARD_HEIGHT = TILE_SIZE * GRID_HEIGHT;

    private final ArrayList<Point> snake = new ArrayList<>();
    private Point food;
    private int direction; // 0=up, 1=right, 2=down, 3=left
    private int nextDirection;
    private boolean running;
    private boolean gameOver;
    private int score;
    private final Timer timer;
    private final Random random = new Random();

    public SnakeGame() {
        setPreferredSize(new Dimension(BOARD_WIDTH, BOARD_HEIGHT));
        setBackground(Color.BLACK);
        setFocusable(true);
        addKeyListener(this);

        timer = new Timer(120, this);
        startGame();
    }

    private void startGame() {
        snake.clear();
        snake.add(new Point(GRID_WIDTH / 2, GRID_HEIGHT / 2));
        snake.add(new Point(GRID_WIDTH / 2, GRID_HEIGHT / 2 + 1));
        snake.add(new Point(GRID_WIDTH / 2, GRID_HEIGHT / 2 + 2));
        direction = 0;
        nextDirection = 0;
        running = true;
        gameOver = false;
        score = 0;
        spawnFood();
        timer.start();
    }

    private void spawnFood() {
        Point candidate;
        do {
            candidate = new Point(random.nextInt(GRID_WIDTH), random.nextInt(GRID_HEIGHT));
        } while (snake.contains(candidate));
        food = candidate;
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (running) {
            direction = nextDirection;
            move();
            checkCollision();
        }
        repaint();
    }

    private void move() {
        Point head = snake.get(0);
        Point newHead = switch (direction) {
            case 0 -> new Point(head.x, head.y - 1);
            case 1 -> new Point(head.x + 1, head.y);
            case 2 -> new Point(head.x, head.y + 1);
            case 3 -> new Point(head.x - 1, head.y);
            default -> head;
        };

        snake.add(0, newHead);

        if (newHead.equals(food)) {
            score += 10;
            spawnFood();
        } else {
            snake.remove(snake.size() - 1);
        }
    }

    private void checkCollision() {
        Point head = snake.get(0);

        // Wall collision
        if (head.x < 0 || head.x >= GRID_WIDTH || head.y < 0 || head.y >= GRID_HEIGHT) {
            running = false;
            gameOver = true;
            timer.stop();
            return;
        }

        // Self collision
        for (int i = 1; i < snake.size(); i++) {
            if (head.equals(snake.get(i))) {
                running = false;
                gameOver = true;
                timer.stop();
                return;
            }
        }
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // Draw grid lines
        g2.setColor(new Color(30, 30, 30));
        for (int x = 0; x < GRID_WIDTH; x++) {
            g2.drawLine(x * TILE_SIZE, 0, x * TILE_SIZE, BOARD_HEIGHT);
        }
        for (int y = 0; y < GRID_HEIGHT; y++) {
            g2.drawLine(0, y * TILE_SIZE, BOARD_WIDTH, y * TILE_SIZE);
        }

        // Draw food
        g2.setColor(Color.RED);
        g2.fillOval(food.x * TILE_SIZE + 2, food.y * TILE_SIZE + 2, TILE_SIZE - 4, TILE_SIZE - 4);

        // Draw snake
        for (int i = 0; i < snake.size(); i++) {
            Point p = snake.get(i);
            g2.setColor(i == 0 ? new Color(0, 200, 0) : new Color(0, 160, 0));
            g2.fillRoundRect(p.x * TILE_SIZE + 1, p.y * TILE_SIZE + 1,
                    TILE_SIZE - 2, TILE_SIZE - 2, 6, 6);
        }

        // Draw score
        g2.setColor(Color.WHITE);
        g2.setFont(new Font("SansSerif", Font.BOLD, 16));
        g2.drawString("Score: " + score, 10, 20);

        // Game over screen
        if (gameOver) {
            g2.setColor(new Color(0, 0, 0, 150));
            g2.fillRect(0, 0, BOARD_WIDTH, BOARD_HEIGHT);

            g2.setColor(Color.WHITE);
            g2.setFont(new Font("SansSerif", Font.BOLD, 40));
            String msg = "Game Over";
            FontMetrics fm = g2.getFontMetrics();
            g2.drawString(msg, (BOARD_WIDTH - fm.stringWidth(msg)) / 2, BOARD_HEIGHT / 2 - 20);

            g2.setFont(new Font("SansSerif", Font.PLAIN, 20));
            String scoreMsg = "Score: " + score;
            fm = g2.getFontMetrics();
            g2.drawString(scoreMsg, (BOARD_WIDTH - fm.stringWidth(scoreMsg)) / 2, BOARD_HEIGHT / 2 + 20);

            String restart = "Press SPACE to restart";
            g2.drawString(restart, (BOARD_WIDTH - fm.stringWidth(restart)) / 2, BOARD_HEIGHT / 2 + 50);
        }
    }

    @Override
    public void keyPressed(KeyEvent e) {
        switch (e.getKeyCode()) {
            case KeyEvent.VK_UP, KeyEvent.VK_W -> { if (direction != 2) nextDirection = 0; }
            case KeyEvent.VK_RIGHT, KeyEvent.VK_D -> { if (direction != 3) nextDirection = 1; }
            case KeyEvent.VK_DOWN, KeyEvent.VK_S -> { if (direction != 0) nextDirection = 2; }
            case KeyEvent.VK_LEFT, KeyEvent.VK_A -> { if (direction != 1) nextDirection = 3; }
            case KeyEvent.VK_SPACE -> { if (gameOver) startGame(); }
        }
    }

    @Override
    public void keyReleased(KeyEvent e) {}

    @Override
    public void keyTyped(KeyEvent e) {}

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            JFrame frame = new JFrame("Snake Game");
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setResizable(false);
            frame.add(new SnakeGame());
            frame.pack();
            frame.setLocationRelativeTo(null);
            frame.setVisible(true);
        });
    }
}
