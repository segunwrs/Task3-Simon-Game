package com.simon;

import java.io.*;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * A Generic class to manage scores.
 * Demonstrates use of Generics and Collections.
 * 
 * @param <T> The type of score (must be Comparable)
 */
public class ScoreManager<T extends Comparable<T>> {
    private String filename;
    private List<T> scores;

    public ScoreManager(String filename) {
        this.filename = filename;
        this.scores = new ArrayList<>();
        loadScores();
    }

    public void loadScores() {
        File file = new File(filename);
        if (file.exists()) {
            try (Reader reader = new FileReader(file)) {
                if (file.length() == 0)
                    return;

                StringBuilder content = new StringBuilder();
                int ch;
                while ((ch = reader.read()) != -1) {
                    content.append((char) ch);
                }

                String json = content.toString().trim();
                // Simple parser for List<Integer> like [10, 5, 2]
                if (json.startsWith("[") && json.endsWith("]")) {
                    json = json.substring(1, json.length() - 1); // remove brackets
                    if (!json.isEmpty()) {
                        String[] parts = json.split(",");
                        for (String part : parts) {
                            try {
                                String clean = part.trim();
                                if (!clean.isEmpty()) {
                                    // Hacky cast logic since we know it's Integer for this game
                                    // For a generic T, this is hard without deps.
                                    // We will assume T is Integer/String.
                                    Object val = null;
                                    try {
                                        val = Integer.parseInt(clean);
                                    } catch (NumberFormatException e) {
                                        val = clean; // Fallback
                                    }
                                    scores.add((T) val);
                                }
                            } catch (Exception e) {
                                // ignore parse error
                            }
                        }
                    }
                }

            } catch (IOException e) {
                this.scores = new ArrayList<>();
            }
        } else {
            this.scores = new ArrayList<>();
        }
    }

    public void saveScores() {
        try (Writer writer = new FileWriter(filename)) {
            // Manual JSON serialization: [10, 5, 2]
            StringBuilder sb = new StringBuilder();
            sb.append("[");
            for (int i = 0; i < scores.size(); i++) {
                sb.append(scores.get(i));
                if (i < scores.size() - 1) {
                    sb.append(", ");
                }
            }
            sb.append("]");
            writer.write(sb.toString());
        } catch (IOException e) {
            System.err.println("Error saving scores: " + e.getMessage());
        }
    }

    public void addScore(T score) {
        scores.add(score);
        // Sort descending
        scores.sort(Collections.reverseOrder());

        // Keep top 10
        if (scores.size() > 10) {
            scores = scores.subList(0, 10);
        }
        saveScores();
    }

    public List<T> getTopScores() {
        return scores;
    }
}
