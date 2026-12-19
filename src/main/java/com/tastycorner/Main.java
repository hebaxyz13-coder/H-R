package com.tastycorner;

import com.tastycorner.ui.MainFrame;

import javax.swing.*;

/**
 * Entry point for Tasty Corner - Restaurant Ordering System.
 */
public class Main {
    public static void main(String[] args) {
        // Use cross-platform Look & Feel so custom theme colors render consistently
        try {
            UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
        } catch (Exception ignored) {
            // Fall back to default Swing look and feel
        }

        SwingUtilities.invokeLater(() -> {
            MainFrame frame = new MainFrame();
            frame.setVisible(true);
        });
    }
}
