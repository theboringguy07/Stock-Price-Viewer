package com.stock;

import com.stock.ui.MarketViewer;
import javax.swing.*;
import com.formdev.flatlaf.FlatDarkLaf;

public class Main {
    public static void main(String[] args) {
        final String ACCESS_TOKEN = "YOUR_TOKEN_HERE";

        FlatDarkLaf.setup();

        // Use the hardcoded token directly
        if (ACCESS_TOKEN == null || ACCESS_TOKEN.equals("YOUR_TOKEN_HERE") || ACCESS_TOKEN.isEmpty()) {
            System.err.println("ERROR: Access token is missing or invalid in Main.java.");
            // Optionally show a message dialog to the user
            JOptionPane.showMessageDialog(null,
                    "Access token is missing in Main.java.\nPlease edit the file and add your token.",
                    "Token Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        // Launch the GUI, passing the token
        SwingUtilities.invokeLater(() -> {
            new MarketViewer(ACCESS_TOKEN).setVisible(true);
        });
    }
}

