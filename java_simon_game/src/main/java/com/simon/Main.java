package com.simon;

import javax.swing.SwingUtilities;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            SimonGame game = new SimonGame();
            game.setVisible(true);
        });
    }
}
