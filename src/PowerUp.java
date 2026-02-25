import java.awt.*;
import java.util.Random;

public class PowerUp {

    public enum Type {
        SPEED_BOOST("Speed+", new Color(255, 165, 0), 5000),
        SLOW_MOTION("Slow",   new Color(100, 149, 237), 5000),
        DOUBLE_POINTS("2x",   new Color(255, 215, 0), 7000),
        SHRINK("Shrink",      new Color(200, 100, 255), 0);

        final String label;
        final Color color;
        final long durationMs;

        Type(String label, Color color, long durationMs) {
            this.label = label;
            this.color = color;
            this.durationMs = durationMs;
        }
    }

    private static final int SPAWN_CHANCE_PERCENT = 15;
    private static final Random RANDOM = new Random();

    private Point position;
    private Type type;
    private boolean active;

    // Currently applied effect
    private Type activeEffect;
    private long effectEndTime;

    public PowerUp() {
        this.active = false;
        this.activeEffect = null;
    }

    public boolean trySpawn(int gridWidth, int gridHeight, java.util.List<Point> snake, Point food) {
        if (active) return false;
        if (RANDOM.nextInt(100) >= SPAWN_CHANCE_PERCENT) return false;

        Point candidate;
        int attempts = 0;
        do {
            candidate = new Point(RANDOM.nextInt(gridWidth), RANDOM.nextInt(gridHeight));
            attempts++;
        } while ((snake.contains(candidate) || candidate.equals(food)) && attempts < 100);

        if (attempts >= 100) return false;

        position = candidate;
        Type[] types = Type.values();
        type = types[RANDOM.nextInt(types.length)];
        active = true;
        return true;
    }

    public boolean isActive() {
        return active;
    }

    public Point getPosition() {
        return position;
    }

    public Type getType() {
        return type;
    }

    public boolean checkCollision(Point head) {
        return active && head.equals(position);
    }

    public Type collect() {
        if (!active) return null;
        active = false;
        Type collected = type;

        if (collected.durationMs > 0) {
            activeEffect = collected;
            effectEndTime = System.currentTimeMillis() + collected.durationMs;
        }

        return collected;
    }

    public void updateEffect() {
        if (activeEffect != null && System.currentTimeMillis() >= effectEndTime) {
            activeEffect = null;
        }
    }

    public boolean hasActiveEffect() {
        return activeEffect != null;
    }

    public Type getActiveEffect() {
        return activeEffect;
    }

    public long getEffectRemainingMs() {
        if (activeEffect == null) return 0;
        return Math.max(0, effectEndTime - System.currentTimeMillis());
    }

    public int getTimerDelay(int baseDelay) {
        if (activeEffect == Type.SPEED_BOOST) return Math.max(40, baseDelay - 50);
        if (activeEffect == Type.SLOW_MOTION) return baseDelay + 60;
        return baseDelay;
    }

    public int getScoreMultiplier() {
        return activeEffect == Type.DOUBLE_POINTS ? 2 : 1;
    }

    public int getShrinkAmount() {
        return 3;
    }

    public void draw(Graphics2D g2, int tileSize) {
        if (!active) return;

        g2.setColor(type.color);
        int x = position.x * tileSize + 3;
        int y = position.y * tileSize + 3;
        int size = tileSize - 6;

        // Draw diamond shape
        int cx = x + size / 2;
        int cy = y + size / 2;
        int[] xPoints = {cx, cx + size / 2, cx, cx - size / 2};
        int[] yPoints = {cy - size / 2, cy, cy + size / 2, cy};
        g2.fillPolygon(xPoints, yPoints, 4);

        // Draw label
        g2.setFont(new Font("SansSerif", Font.BOLD, 9));
        FontMetrics fm = g2.getFontMetrics();
        g2.setColor(Color.WHITE);
        g2.drawString(type.label,
                cx - fm.stringWidth(type.label) / 2,
                cy + fm.getAscent() / 2 - 1);
    }

    public void drawEffectBar(Graphics2D g2, int boardWidth, int yOffset) {
        if (activeEffect == null) return;

        long remaining = getEffectRemainingMs();
        double fraction = (double) remaining / activeEffect.durationMs;

        g2.setColor(activeEffect.color);
        int barWidth = (int) (200 * fraction);
        g2.fillRoundRect(boardWidth - 220, yOffset, barWidth, 12, 4, 4);

        g2.setColor(Color.WHITE);
        g2.setFont(new Font("SansSerif", Font.BOLD, 11));
        g2.drawString(activeEffect.label, boardWidth - 220 - 45, yOffset + 11);
    }
}
