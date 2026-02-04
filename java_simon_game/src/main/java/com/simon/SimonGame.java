package com.simon;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.List;

public class SimonGame extends JFrame {
    private GameLogic gameLogic;
    private ScoreManager<Integer> scoreManager;
    private JPanel[] buttons;
    private Color[] baseColors;
    private Color[] lightColors;
    private int[] soundFreqs;

    private JLabel scoreLabel;
    private JTextArea highScoreArea;
    private JButton startButton;

    private boolean playingSequence = false;

    public SimonGame() {
        gameLogic = new GameLogic();
        scoreManager = new ScoreManager<>("top_scores.json");

        setTitle("Simon Game - Retro Edition");
        setSize(600, 700);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());
        getContentPane().setBackground(Color.decode("#222222"));

        initColors();
        initUI();
        updateScore(0);
        updateHighScores();
    }

    private void initColors() {
        baseColors = new Color[] {
                Color.decode("#008000"), // Green
                Color.decode("#800000"), // Red
                Color.decode("#808000"), // Yellow
                Color.decode("#000080") // Blue
        };
        lightColors = new Color[] {
                Color.decode("#55FF55"),
                Color.decode("#FF5555"),
                Color.decode("#FFFF80"),
                Color.decode("#6666FF")
        };
        soundFreqs = new int[] { 300, 400, 500, 600 };
    }

    private void initUI() {
        // Header
        JPanel headerPanel = new JPanel();
        headerPanel.setBackground(Color.decode("#222222"));
        scoreLabel = new JLabel("Score: 0");
        scoreLabel.setFont(new Font("Consolas", Font.BOLD, 20));
        scoreLabel.setForeground(Color.WHITE);
        headerPanel.add(scoreLabel);
        add(headerPanel, BorderLayout.NORTH);

        // Board
        JPanel boardPanel = new JPanel();
        boardPanel.setBackground(Color.decode("#222222"));
        boardPanel.setLayout(new GridLayout(2, 2, 20, 20));
        boardPanel.setBorder(BorderFactory.createEmptyBorder(20, 50, 20, 50));

        buttons = new JPanel[4];
        for (int i = 0; i < 4; i++) {
            final int index = i;
            buttons[i] = new JPanel();
            buttons[i].setBackground(baseColors[i]);
            buttons[i].setBorder(BorderFactory.createRaisedBevelBorder());

            buttons[i].addMouseListener(new MouseAdapter() {
                @Override
                public void mousePressed(MouseEvent e) {
                    handleButtonClick(index);
                }
            });
            boardPanel.add(buttons[i]);
        }
        add(boardPanel, BorderLayout.CENTER);

        // Controls & High Scores
        JPanel bottomPanel = new JPanel();
        bottomPanel.setLayout(new BoxLayout(bottomPanel, BoxLayout.Y_AXIS));
        bottomPanel.setBackground(Color.decode("#222222"));
        bottomPanel.setBorder(BorderFactory.createEmptyBorder(20, 0, 20, 0));

        startButton = new JButton("START GAME");
        startButton.setFont(new Font("Arial", Font.BOLD, 14));
        startButton.setAlignmentX(Component.CENTER_ALIGNMENT);
        startButton.addActionListener(e -> startGame());
        bottomPanel.add(startButton);

        bottomPanel.add(Box.createRigidArea(new Dimension(0, 20)));

        JLabel highScoreLabel = new JLabel("Top 10 Scores:");
        highScoreLabel.setFont(new Font("Arial", Font.PLAIN, 12));
        highScoreLabel.setForeground(Color.LIGHT_GRAY);
        highScoreLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        bottomPanel.add(highScoreLabel);

        highScoreArea = new JTextArea();
        highScoreArea.setFont(new Font("Consolas", Font.PLAIN, 10));
        highScoreArea.setBackground(Color.decode("#222222"));
        highScoreArea.setForeground(Color.LIGHT_GRAY);
        highScoreArea.setEditable(false);
        highScoreArea.setAlignmentX(Component.CENTER_ALIGNMENT);
        // Dumb workaround to center text roughly
        bottomPanel.add(highScoreArea);

        add(bottomPanel, BorderLayout.SOUTH);
    }

    private void updateScore(int score) {
        scoreLabel.setText("Score: " + score);
    }

    private void updateHighScores() {
        List<Integer> scores = scoreManager.getTopScores();
        StringBuilder sb = new StringBuilder();
        if (scores.isEmpty()) {
            sb.append("No scores yet!");
        } else {
            for (int i = 0; i < scores.size(); i++) {
                sb.append(i + 1).append(". ").append(scores.get(i)).append("\n");
            }
        }
        highScoreArea.setText(sb.toString());
    }

    private void startGame() {
        if (playingSequence)
            return;
        gameLogic.startGame();
        updateScore(0);
        startButton.setEnabled(false);
        startButton.setText("PLAYING...");

        // Slight delay before first round
        updateScoreLabel("Watch!");
        new Timer(1000, e -> {
            ((Timer) e.getSource()).stop();
            playSequence();
        }).start();
    }

    private void updateScoreLabel(String suffix) {
        scoreLabel.setText("Score: " + gameLogic.getScore() + " (" + suffix + ")");
    }

    private void playSequence() {
        playingSequence = true;
        List<Integer> seq = gameLogic.getSequence();

        // Timer to play sequence step by step
        Timer sequenceTimer = new Timer(800, null);
        final int[] currentStep = { 0 };

        sequenceTimer.addActionListener(e -> {
            if (currentStep[0] < seq.size()) {
                int colorIdx = seq.get(currentStep[0]);
                flashButton(colorIdx);
                currentStep[0]++;
            } else {
                ((Timer) e.getSource()).stop();
                playingSequence = false;
                updateScoreLabel("Your Turn");
            }
        });
        sequenceTimer.setInitialDelay(500);
        sequenceTimer.start();
    }

    private void flashButton(int index) {
        JPanel btn = buttons[index];
        Color original = baseColors[index];
        Color light = lightColors[index];

        btn.setBackground(light);
        SoundPlayer.tone(soundFreqs[index], 300);

        // Turn off after 400ms
        new Timer(400, e -> {
            btn.setBackground(original);
            ((Timer) e.getSource()).stop();
        }).start();
    }

    private void handleButtonClick(int index) {
        if (playingSequence || !gameLogic.isGameActive())
            return;

        flashButton(index);
        int result = gameLogic.handleInput(index);

        if (result == -1) {
            // Game Over
            SoundPlayer.tone(150, 800);
            JOptionPane.showMessageDialog(this, "Game Over! Score: " + gameLogic.getScore());
            scoreManager.addScore(gameLogic.getScore());
            updateHighScores();
            startButton.setEnabled(true);
            startButton.setText("PLAY AGAIN");
            updateScoreLabel("Final: " + gameLogic.getScore());
        } else if (result == 1) {
            // Round Complete
            updateScore(gameLogic.getScore());
            playingSequence = true; // Block input
            new Timer(1000, e -> {
                ((Timer) e.getSource()).stop();
                gameLogic.nextRound();
                playSequence();
            }).start();
        }
    }
}
