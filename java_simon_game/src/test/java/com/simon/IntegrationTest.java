package com.simon;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import java.io.File;
import static org.junit.jupiter.api.Assertions.*;

class IntegrationTest {
    private final String TEST_FILE = "integration_scores.json";

    @AfterEach
    void tearDown() {
        new File(TEST_FILE).delete();
    }

    @Test
    void testGameFlowAndScoreSaving() {
        // 1. Setup
        GameLogic logic = new GameLogic();
        ScoreManager<Integer> scoreManager = new ScoreManager<>(TEST_FILE);

        // 2. Play a game
        logic.startGame();
        
        // Round 1 (simulate correct play)
        int target = logic.getSequence().get(0);
        logic.handleInput(target); 
        // Score should be 1
        assertEquals(1, logic.getScore());

        // Simulate Game Over
        logic.startGame(); // Restart
        // Fail immediately
        int wrong = (logic.getSequence().get(0) + 1) % 4;
        logic.handleInput(wrong);
        assertFalse(logic.isGameActive());
        
        // 3. Save Score
        scoreManager.addScore(logic.getScore());

        // 4. Verify Score Saved
        ScoreManager<Integer> verifyingManager = new ScoreManager<>(TEST_FILE);
        assertTrue(verifyingManager.getTopScores().contains(0)); // Score was 0 on second run
    }
}
