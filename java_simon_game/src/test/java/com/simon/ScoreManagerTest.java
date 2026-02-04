package com.simon;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.io.File;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

class ScoreManagerTest {
    private ScoreManager<Integer> scoreManager;
    private final String TEST_FILE = "test_scores.json";

    @BeforeEach
    void setUp() {
        scoreManager = new ScoreManager<>(TEST_FILE);
    }

    @AfterEach
    void tearDown() {
        new File(TEST_FILE).delete();
    }

    @Test
    void testAddScore() {
        scoreManager.addScore(10);
        List<Integer> scores = scoreManager.getTopScores();
        assertEquals(1, scores.size());
        assertEquals(10, scores.get(0));
    }

    @Test
    void testOrdering() {
        scoreManager.addScore(10);
        scoreManager.addScore(20);
        scoreManager.addScore(5);
        
        List<Integer> scores = scoreManager.getTopScores();
        assertEquals(3, scores.size());
        assertEquals(20, scores.get(0)); // Highest first
        assertEquals(10, scores.get(1));
        assertEquals(5, scores.get(2));
    }

    @Test
    void testPersistence() {
        scoreManager.addScore(100);
        
        // Reload from disk
        ScoreManager<Integer> newManager = new ScoreManager<>(TEST_FILE);
        // Note: Generic type erasure might cause issues here if deserialization isn't perfect, 
        // but for Integers it should be fine or be Doubles. 
        // We will assert on value.
        assertEquals(1, newManager.getTopScores().size());
        // Handling the potential Number types issue
        Number val = newManager.getTopScores().get(0);
        assertEquals(100, val.intValue());
    }
}
