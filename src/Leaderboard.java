import javax.swing.*;
import java.awt.*;
import java.io.*;
import java.nio.file.*;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class Leaderboard {

    private static final int MAX_ENTRIES = 10;
    private static final Path SCORES_FILE = Path.of(
            System.getProperty("user.home"), ".snake_scores.txt");

    private final List<Entry> entries = new ArrayList<>();

    public Leaderboard() {
        load();
    }

    public boolean isHighScore(int score) {
        return entries.size() < MAX_ENTRIES
                || score > entries.get(entries.size() - 1).score();
    }

    public void addScore(String name, int score) {
        entries.add(new Entry(name, score));
        entries.sort(Comparator.comparingInt(Entry::score).reversed());
        if (entries.size() > MAX_ENTRIES) {
            entries.subList(MAX_ENTRIES, entries.size()).clear();
        }
        save();
    }

    public List<Entry> getEntries() {
        return List.copyOf(entries);
    }

    public int getHighScore() {
        return entries.isEmpty() ? 0 : entries.get(0).score();
    }

    private void load() {
        entries.clear();
        if (!Files.exists(SCORES_FILE)) return;
        try {
            for (String line : Files.readAllLines(SCORES_FILE)) {
                String[] parts = line.split("\t", 2);
                if (parts.length == 2) {
                    entries.add(new Entry(parts[1], Integer.parseInt(parts[0])));
                }
            }
            entries.sort(Comparator.comparingInt(Entry::score).reversed());
        } catch (IOException | NumberFormatException e) {
            entries.clear();
        }
    }

    private void save() {
        try {
            List<String> lines = entries.stream()
                    .map(e -> e.score() + "\t" + e.name())
                    .toList();
            Files.write(SCORES_FILE, lines);
        } catch (IOException e) {
            System.err.println("Failed to save scores: " + e.getMessage());
        }
    }

    public void showDialog(Component parent) {
        StringBuilder sb = new StringBuilder();
        sb.append(String.format("%-4s %-15s %s%n", "Rank", "Name", "Score"));
        sb.append("-".repeat(30)).append("\n");

        List<Entry> all = getEntries();
        for (int i = 0; i < all.size(); i++) {
            Entry e = all.get(i);
            sb.append(String.format("%-4d %-15s %d%n", i + 1, e.name(), e.score()));
        }
        if (all.isEmpty()) {
            sb.append("No scores yet. Play a game!\n");
        }

        JTextArea area = new JTextArea(sb.toString());
        area.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 14));
        area.setEditable(false);
        area.setBackground(new Color(30, 30, 30));
        area.setForeground(Color.GREEN);
        JScrollPane scroll = new JScrollPane(area);
        scroll.setPreferredSize(new Dimension(350, 280));

        JOptionPane.showMessageDialog(parent, scroll, "Leaderboard",
                JOptionPane.PLAIN_MESSAGE);
    }

    public String promptPlayerName(Component parent, int score) {
        return JOptionPane.showInputDialog(parent,
                "New high score: " + score + "!\nEnter your name:",
                "High Score!", JOptionPane.PLAIN_MESSAGE);
    }

    public record Entry(String name, int score) {}
}
