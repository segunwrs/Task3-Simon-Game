package com.simon;

import java.io.File;
import java.util.List;

/**
 * Custom Test Runner to replace JUnit for dependency-free verification.
 */
public class TestRunner {

    public static void main(String[] args) {
        System.out.println("Running Tests...");
        int passed = 0;
        int failed = 0;

        // ScoreManager Tests
        try {
            testScoreManagerAdd();
            System.out.println("PASS: testScoreManagerAdd");
            passed++;
        } catch (Exception e) {
            System.out.println("FAIL: testScoreManagerAdd - " + e);
            e.printStackTrace();
            failed++;
        }
        try {
            testScoreManagerSorting();
            System.out.println("PASS: testScoreManagerSorting");
            passed++;
        } catch (Exception e) {
            System.out.println("FAIL: testScoreManagerSorting - " + e);
            e.printStackTrace();
            failed++;
        }
        try {
            testScoreManagerPersistence();
            System.out.println("PASS: testScoreManagerPersistence");
            passed++;
        } catch (Exception e) {
            System.out.println("FAIL: testScoreManagerPersistence - " + e);
            e.printStackTrace();
            failed++;
        }

        // GameLogic Tests
        try {
            testGameStart();
            System.out.println("PASS: testGameStart");
            passed++;
        } catch (Exception e) {
            System.out.println("FAIL: testGameStart - " + e);
            e.printStackTrace();
            failed++;
        }
        try {
            testGameLogicFlow();
            System.out.println("PASS: testGameLogicFlow");
            passed++;
        } catch (Exception e) {
            System.out.println("FAIL: testGameLogicFlow - " + e);
            e.printStackTrace();
            failed++;
        }

        // Final
        System.out.println("--------------------------------------------------");
        System.out.println("Tests Completed. Passed: " + passed + ", Failed: " + failed);

        // Cleanup
        new File("test_scores.json").delete();
    }

    private static void assertEquals(Object expected, Object actual) {
        if (!expected.equals(actual)) {
            throw new RuntimeException("Assertion Failed: Expected " + expected + " but got " + actual);
        }
    }

    private static void assertTrue(boolean condition) {
        if (!condition)
            throw new RuntimeException("Assertion Failed: Expected true");
    }

    private static void assertFalse(boolean condition) {
        if (condition)
            throw new RuntimeException("Assertion Failed: Expected false");
    }

    // --- Tests ---

    static void testScoreManagerAdd() {
        String file = "test_scores.json";
        new File(file).delete();
        ScoreManager<Integer> sm = new ScoreManager<>(file);
        sm.addScore(10);
        assertEquals(1, sm.getTopScores().size());
        assertEquals(10, sm.getTopScores().get(0));
    }

    static void testScoreManagerSorting() {
        String file = "test_scores.json";
        new File(file).delete();
        ScoreManager<Integer> sm = new ScoreManager<>(file);
        sm.addScore(10);
        sm.addScore(20);
        sm.addScore(5);
        List<Integer> scores = sm.getTopScores();
        assertEquals(20, scores.get(0));
        assertEquals(10, scores.get(1));
        assertEquals(5, scores.get(2));
    }

    static void testScoreManagerPersistence() {
        String file = "test_scores.json";
        new File(file).delete();
        ScoreManager<Integer> sm = new ScoreManager<>(file);
        sm.addScore(100);

        ScoreManager<Integer> sm2 = new ScoreManager<>(file);
        assertEquals(1, sm2.getTopScores().size());
        assertEquals(100, sm2.getTopScores().get(0));
    }

    static void testGameStart() {
        GameLogic logic = new GameLogic();
        assertFalse(logic.isGameActive());
        logic.startGame();
        assertTrue(logic.isGameActive());
        assertEquals(0, logic.getScore());
        assertEquals(1, logic.getSequence().size());
    }

    static void testGameLogicFlow() {
        GameLogic logic = new GameLogic();
        logic.startGame();
        int target = logic.getSequence().get(0);

        // Correct input
        int res = logic.handleInput(target);
        assertEquals(1, res);
        assertEquals(1, logic.getScore());

        // Wrong input
        logic.nextRound(); // adds one more color, length 2
        // Sequence is now length 2. User input cleared?
        // Logic check: nextRound clears userSequence.
        // We need to input 2 colors.

        int first = logic.getSequence().get(0);
        assertEquals(0, logic.handleInput(first)); // Correct, incomplete

        int second = logic.getSequence().get(1);
        int wrong = (second + 1) % 4;
        assertEquals(-1, logic.handleInput(wrong));
        assertFalse(logic.isGameActive());
    }
}
