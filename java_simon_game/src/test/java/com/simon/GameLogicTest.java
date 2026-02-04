package com.simon;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class GameLogicTest {
    private GameLogic game;

    @BeforeEach
    void setUp() {
        game = new GameLogic();
    }

    @Test
    void testStartGame() {
        assertFalse(game.isGameActive());
        game.startGame();
        assertTrue(game.isGameActive());
        assertEquals(0, game.getScore());
        assertEquals(1, game.getSequence().size());
    }

    @Test
    void testCorrectInputStaysActive() {
        game.startGame();
        int target = game.getSequence().get(0);
        
        // Correct input
        int result = game.handleInput(target);
        
        // result 1 means round complete (since length is 1)
        assertEquals(1, result);
        assertTrue(game.isGameActive());
        assertEquals(1, game.getScore());
    }

    @Test
    void testWrongInputEndsGame() {
        game.startGame();
        int target = game.getSequence().get(0);
        int wrong = (target + 1) % 4; // Ensure it's different
        
        int result = game.handleInput(wrong);
        
        assertEquals(-1, result);
        assertFalse(game.isGameActive());
    }
}
