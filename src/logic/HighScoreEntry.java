package logic;

import java.io.Serializable; // dosyaya yazilip kaydedilmesi icin

public class HighScoreEntry implements Serializable {
    private final String name;
    private final int score;

    public HighScoreEntry(String name, int score) {
        this.name = name;
        this.score = score;
    }
    public String getName() {
        return name;
    }
    public int getScore() {
        return score;
    }
    @Override
    public String toString() {
        return name + " - " + score + " pts";
    }
}
