package com.stock;

import com.stock.ui.MarketViewer;
import com.stock.api.InstrumentKeyFetcher;
import javax.swing.*;
import com.formdev.flatlaf.FlatDarkLaf;

public class Main {
    public static void main(String[] args) {
        final String ACCESS_TOKEN = "eyJ0eXAiOiJKV1QiLCJrZXlfaWQiOiJza192MS4wIiwiYWxnIjoiSFMyNTYifQ.eyJzdWIiOiJLSzk5MDIiLCJqdGkiOiI2OGZlYzk4OTZmYzliMzVhNWEwNTFiYjQiLCJpc011bHRpQ2xpZW50IjpmYWxzZSwiaXNQbHVzUGxhbiI6dHJ1ZSwiaWF0IjoxNzYxNTI4MjAxLCJpc3MiOiJ1ZGFwaS1nYXRld2F5LXNlcnZpY2UiLCJleHAiOjE3NjE2MDI0MDB9.p_bGwusd5sKSMF6Ff2j3Z4x8u330jxszhx0vCkLkVnE";

        FlatDarkLaf.setup();

        if (ACCESS_TOKEN == null || ACCESS_TOKEN.equals("YOUR_TOKEN_HERE") || ACCESS_TOKEN.isEmpty()) {
            System.err.println("ERROR: Access token is missing or invalid in Main.java.");
            JOptionPane.showMessageDialog(null,
                    "Access token is missing in Main.java.\nPlease edit the file and add your token.",
                    "Token Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        SwingUtilities.invokeLater(() -> {
            new MarketViewer(ACCESS_TOKEN).setVisible(true);
        });

        try {
            String instrumentKey = InstrumentKeyFetcher.getInstrumentKey("RELIANCE");
            System.out.println("Instrument Key: " + instrumentKey);
        } catch (Exception e) {
            System.err.println("Error fetching instrument key: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
