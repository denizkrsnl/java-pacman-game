package logic;

import java.io.*;// dosya islemleri okuma yazma
import java.util.*;

public class ScoreManager {

    private static final String FILE_NAME = "highscores.ser";

    public static List<HighScoreEntry> loadScores() { // skoru okur
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(FILE_NAME))) {
            return (List<HighScoreEntry>) ois.readObject();
        } catch (Exception e) {
            return new ArrayList<>();
        }
    }

    public static void saveScores(List<HighScoreEntry> scores) { // skoru kaydeder
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(FILE_NAME))) {
            oos.writeObject(scores);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public static void addScore(String name, int score) { // yeni skoru ekler
        List<HighScoreEntry> scores = loadScores();
        scores.add(new HighScoreEntry(name, score));
        scores.sort((a, b) -> Integer.compare(b.getScore(), a.getScore())); // skora gore azalan sirala
        saveScores(scores);
    }
}
