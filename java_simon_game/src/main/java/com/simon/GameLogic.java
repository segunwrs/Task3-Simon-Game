package com.simon;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class GameLogic {
    private List<Integer> sequence;
    private List<Integer> userSequence;
    private int score;
    private boolean gameActive;
    private Random random;

    public GameLogic() {
        this.sequence = new ArrayList<>();
        this.userSequence = new ArrayList<>();
        this.score = 0;
        this.gameActive = false;
        this.random = new Random();
    }

    public void startGame() {
        score = 0;
        sequence.clear();
        userSequence.clear();
        gameActive = true;
        nextRound();
    }

    public void nextRound() {
        userSequence.clear();
        // Add random color (0-3)
        sequence.add(random.nextInt(4));
    }

    public List<Integer> getSequence() {
        return sequence;
    }

    public int getScore() {
        return score;
    }

    public boolean isGameActive() {
        return gameActive;
    }

    /**
     * Handles user input.
     * @param colorIndex The index of the color pressed (0-3).
     * @return 0 if correct but round continues, 1 if correct and round complete, -1 if incorrect (game over).
     */
    public int handleInput(int colorIndex) {
        if (!gameActive) return -1;

        userSequence.add(colorIndex);
        int currentStep = userSequence.size() - 1;

        if (userSequence.get(currentStep) != sequence.get(currentStep)) {
            gameActive = false;
            return -1; // Wrong
        }

        if (userSequence.size() == sequence.size()) {
            score++;
            return 1; // Round Complete
        }

        return 0; // Correct so far
    }
}
