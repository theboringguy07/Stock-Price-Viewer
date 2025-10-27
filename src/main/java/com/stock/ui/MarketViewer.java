package com.stock.ui;

import com.stock.api.MarketDataFetcher;
import com.stock.api.InstrumentKeyFetcher;
import org.jfree.chart.ChartFactory;
import org.jfree.chart.ChartPanel;
import org.jfree.chart.JFreeChart;
import org.jfree.chart.axis.DateAxis;
import org.jfree.chart.plot.XYPlot;
import org.jfree.chart.title.TextTitle;
import org.jfree.chart.ui.HorizontalAlignment;
import org.jfree.chart.ui.RectangleEdge;
import org.jfree.chart.ui.RectangleInsets;
import org.jfree.chart.ui.VerticalAlignment;
import org.jfree.data.time.Millisecond;
import org.jfree.data.time.TimeSeries;
import org.jfree.data.time.TimeSeriesCollection;
import org.json.JSONArray;
import org.json.JSONObject;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Timer;
import java.util.TimerTask;

public class MarketViewer extends JFrame {

    // --- Class Fields ---
    private final String token;
    private Timer realtimeTimer; // Timer for real-time polling
    private final TimeSeries series = new TimeSeries("Price");
    private final JFreeChart chart;

    // --- UI Components ---
    private final JTextField instrumentKeyField; // Reverted to original field
    private final List<JButton> historicalButtons = new ArrayList<>(); // To enable/disable
    private final JLabel lblStatus = new JLabel("Status: Idle");
    private final JLabel lblLtp = new JLabel("LTP: -");
    private final JLabel lblOpen = new JLabel("Open: -");
    private final JLabel lblHigh = new JLabel("High: -");
    private final JLabel lblLow = new JLabel("Low: -");
    private final JLabel lblClose = new JLabel("Close: -");
    private final JLabel lblVolume = new JLabel("Volume: -");

    // --- State ---
    private String currentInstrumentKey; // Store the validated key
    private double currentOpenPrice = 0.0; // Store open price for color logic


    // --- STUNNING COLOR PALETTE ---
    private static final Color COLOR_BACKGROUND = new Color(21, 23, 29);
    private static final Color COLOR_PANEL = new Color(29, 32, 40);
    private static final Color COLOR_GRIDLINE = new Color(50, 53, 60);
    private static final Color COLOR_SERIES_LINE = new Color(0, 221, 255); // Electric Cyan
    private static final Color COLOR_GREEN = new Color(0, 255, 127);       // Vibrant Lime
    private static final Color COLOR_RED = new Color(255, 59, 148);       // Hot Pink/Magenta
    private static final Color COLOR_GRAY_TEXT = new Color(220, 220, 220);  // Off-white text
    private static final Font FONT_DETAILS = new Font("SansSerif", Font.BOLD, 14);

    public MarketViewer(String token) {
        this.token = token;

        // --- Frame Setup ---
        setTitle("Stock Market Viewer");
        setSize(1000, 700);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        // --- Main Content Pane ---
        JPanel contentPane = new JPanel(new BorderLayout(10, 10));
        contentPane.setBackground(COLOR_BACKGROUND);
        contentPane.setBorder(new EmptyBorder(10, 10, 10, 10));
        setContentPane(contentPane);

        // --- Top Control Panel ---
        JPanel topPanel = new JPanel(new BorderLayout(10, 10));
        topPanel.setOpaque(false);

        // 1. Instrument Key Input
        JPanel inputPanel = new JPanel(new BorderLayout(5, 5));
        inputPanel.setOpaque(false);
        JLabel keyLabel = new JLabel("Instrument Key:");
        keyLabel.setForeground(COLOR_GRAY_TEXT);

        instrumentKeyField = new JTextField(""); // Example key for RELIANCE
        instrumentKeyField.putClientProperty("JComponent.roundRect", true);

        JButton fetchButton = new JButton("Fetch Data");
        fetchButton.putClientProperty("JComponent.roundRect", true);
        fetchButton.addActionListener(e -> fetchAndDisplayData());

        inputPanel.add(keyLabel, BorderLayout.WEST);
        inputPanel.add(instrumentKeyField, BorderLayout.CENTER);
        inputPanel.add(fetchButton, BorderLayout.EAST);

        topPanel.add(inputPanel, BorderLayout.NORTH);

        // 2. Details Panel
        JPanel detailsPanel = new JPanel(new GridLayout(1, 6, 10, 10));
        detailsPanel.setOpaque(false);
        detailsPanel.setBorder(new EmptyBorder(10, 0, 10, 0));
        setupDetailLabel(lblLtp);
        setupDetailLabel(lblOpen);
        setupDetailLabel(lblHigh, COLOR_GREEN);
        setupDetailLabel(lblLow, COLOR_RED);
        setupDetailLabel(lblClose);
        setupDetailLabel(lblVolume);
        detailsPanel.add(lblLtp);
        detailsPanel.add(lblOpen);
        detailsPanel.add(lblHigh);
        detailsPanel.add(lblLow);
        detailsPanel.add(lblClose);
        detailsPanel.add(lblVolume);

        topPanel.add(detailsPanel, BorderLayout.CENTER);

        // 3. Historical Range Buttons
        JPanel historicalPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 5));
        historicalPanel.setOpaque(false);
        JLabel historicalLabel = new JLabel("Historical:");
        historicalLabel.setForeground(COLOR_GRAY_TEXT);
        historicalPanel.add(historicalLabel);

        String[] ranges = {"1D", "7D", "1M", "6M", "1Y"};
        String[] intervals = {"1minute", "30minute", "day", "day", "week"};
        for (int i = 0; i < ranges.length; i++) {
            JButton btn = new JButton(ranges[i]);
            btn.putClientProperty("JComponent.roundRect", true);
            String range = ranges[i];
            String interval = intervals[i];
            btn.addActionListener(e -> fetchHistoricalData(range, interval));
            historicalButtons.add(btn); // Add to list to be enabled/disabled
            historicalPanel.add(btn);
        }

        topPanel.add(historicalPanel, BorderLayout.SOUTH);
        contentPane.add(topPanel, BorderLayout.NORTH);

        // --- Center Chart Panel ---
        this.chart = createChart();
        ChartPanel chartPanel = new ChartPanel(chart);
        chartPanel.setBorder(BorderFactory.createLineBorder(COLOR_PANEL, 1));
        contentPane.add(chartPanel, BorderLayout.CENTER);

        // --- Bottom Status Bar ---
        JPanel statusPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        statusPanel.setOpaque(false);
        lblStatus.setForeground(COLOR_GRAY_TEXT);
        statusPanel.add(lblStatus);
        contentPane.add(statusPanel, BorderLayout.SOUTH);

        // Disable historical buttons on startup (until data is fetched)
        setHistoricalControlsEnabled(false);
    }

    private void setupDetailLabel(JLabel label) {
        label.setFont(FONT_DETAILS);
        label.setForeground(COLOR_GRAY_TEXT);
    }

    private void setupDetailLabel(JLabel label, Color color) {
        setupDetailLabel(label);
        label.setForeground(color);
    }

    /**
     * Creates and styles the JFreeChart instance.
     */
    private JFreeChart createChart() {
        TimeSeriesCollection dataset = new TimeSeriesCollection(this.series);
        JFreeChart lineChart = ChartFactory.createTimeSeriesChart(
                "Market Price", "Time", "Price", dataset, true, true, false
        );

        // --- Apply New Stunning Dark Theme to Chart ---
        lineChart.setBackgroundPaint(COLOR_PANEL);
        lineChart.getTitle().setPaint(COLOR_GRAY_TEXT);

        XYPlot plot = lineChart.getXYPlot();
        plot.setBackgroundPaint(COLOR_PANEL);
        plot.setDomainGridlinePaint(COLOR_GRIDLINE);
        plot.setRangeGridlinePaint(COLOR_GRIDLINE);
        plot.getRenderer().setSeriesPaint(0, COLOR_SERIES_LINE);
        plot.getRenderer().setSeriesStroke(0, new BasicStroke(2.0f));

        plot.getDomainAxis().setTickLabelPaint(Color.WHITE);
        plot.getDomainAxis().setLabelPaint(Color.WHITE);

        plot.setDomainAxis(new DateAxis("Time"));

        plot.getRangeAxis().setTickLabelPaint(Color.WHITE);
        plot.getRangeAxis().setLabelPaint(Color.WHITE);

        lineChart.getLegend().setBackgroundPaint(COLOR_PANEL);
        lineChart.getLegend().setItemPaint(COLOR_GRAY_TEXT);

        return lineChart;
    }

    /**
     * Initiates the fetching of real-time data for the entered instrument key.
     */
    private void fetchAndDisplayData() {
        stopRealtimePolling(); // Stop any existing polling


        InstrumentKeyFetcher fetcher = new InstrumentKeyFetcher();

        try {
            currentInstrumentKey = fetcher.getInstrumentKey(instrumentKeyField.getText().trim().toUpperCase());
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        if (currentInstrumentKey.isEmpty()) {
            lblStatus.setText("Status: Please enter an instrument key.");
            setHistoricalControlsEnabled(false); // Disable buttons if no key
            return;
        }

        // Reset UI for new key
        series.clear(); // Clear existing chart data
        resetDetailsLabels();
        setHistoricalControlsEnabled(true); // Enable historical buttons
        chart.clearSubtitles(); // Clear any previous subtitles
        chart.setTitle(currentInstrumentKey + " (Live)"); // Set main title

        lblStatus.setText("Status: Fetching real-time data for " + currentInstrumentKey + "...");

        // Start a timer to poll for real-time data every 3 seconds
        realtimeTimer = new Timer();
        realtimeTimer.schedule(new TimerTask() {
            public void run() {
                try {
                    try {
                        currentInstrumentKey = fetcher.getInstrumentKey(instrumentKeyField.getText().trim().toUpperCase());
                    } catch (Exception e) {
                        throw new RuntimeException(e);
                    }
                    String json = MarketDataFetcher.fetchFullQuote(currentInstrumentKey, token);
                    parseAndUpdaeUI(json);
                } catch (Exception e) {
                    e.printStackTrace();
                    System.err.println("API Quote Error: " + e.getMessage());
                    SwingUtilities.invokeLater(() -> lblStatus.setText("Status: Error fetching data. Check console."));
                    stopRealtimePolling(); // Stop on error
                }
            }
        }, 0, 3000); // Start immediately, then every 3 seconds
    }

    /**
     * Stops the real-time polling timer.
     */
    private void stopRealtimePolling() {
        if (realtimeTimer != null) {
            realtimeTimer.cancel();
            realtimeTimer = null;
            lblStatus.setText("Status: Real-time polling stopped.");
        }
    }

    /**
     * Fetches and displays historical data.
     */
    private void fetchHistoricalData(String range, String interval) {
        stopRealtimePolling(); // Stop real-time polling before showing historical

        if (currentInstrumentKey == null || currentInstrumentKey.isEmpty()) {
            lblStatus.setText("Status: Please enter an instrument key first.");
            return;
        }

        lblStatus.setText("Status: Fetching historical data (" + range + ") for " + currentInstrumentKey + "...");
        chart.setTitle(currentInstrumentKey + " (" + range + ")");

        LocalDate toDate = LocalDate.now();
        LocalDate fromDate;
        switch (range) {
            case "1D": fromDate = toDate.minusDays(1); break;
            case "7D": fromDate = toDate.minusDays(7); break;
            case "1M": fromDate = toDate.minusMonths(1); break;
            case "6M": fromDate = toDate.minusMonths(6); break;
            case "1Y": fromDate = toDate.minusYears(1); break;
            default: fromDate = toDate.minusDays(7); // Default to 7 days
        }

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");

        new Thread(() -> {
            try {
                String json = MarketDataFetcher.fetchHistoricalData(
                        currentInstrumentKey, interval, toDate.format(formatter), fromDate.format(formatter), token
                );
                parseAndDisplayHistoricalData(json);
            } catch (Exception e) {
                e.printStackTrace();
                System.err.println("API Historical Error: " + e.getMessage());
                SwingUtilities.invokeLater(() -> lblStatus.setText("Status: Error fetching historical. Check console."));
            }
        }).start();
    }

    /**
     * Parses and displays the historical candle data on the chart.
     */
    private void parseAndDisplayHistoricalData(String json) {
        try {
            JSONObject root = new JSONObject(json);
            if (!root.getString("status").equals("success")) {
                System.err.println("API Historical Error: " + json);
                SwingUtilities.invokeLater(() -> lblStatus.setText("Status: API Error (Historical). See console."));
                return;
            }

            JSONArray candles = root.getJSONObject("data").getJSONArray("candles");

            SwingUtilities.invokeLater(() -> {
                series.clear(); // Clear existing data for historical view

                if (candles.length() == 0) {
                    lblStatus.setText("Status: No historical data found for this period.");
                    return;
                }

                for (int i = 0; i < candles.length(); i++) {
                    JSONArray candle = candles.getJSONArray(i);
                    long timestamp = parseTimestamp(candle.getString(0));
                    double closePrice = candle.getDouble(4); // Close price is at index 4
                    series.addOrUpdate(new Millisecond(new java.util.Date(timestamp)), closePrice);
                }

                // --- Aggregate OHLC for the *entire* period ---
                JSONArray firstCandle = candles.getJSONArray(0);
                JSONArray lastCandle = candles.getJSONArray(candles.length() - 1);
                double periodOpen = firstCandle.getDouble(1);
                double periodClose = lastCandle.getDouble(4);
                double periodHigh = firstCandle.getDouble(2);
                double periodLow = firstCandle.getDouble(3);
                long totalVolume = 0;
                for (int i = 0; i < candles.length(); i++) {
                    JSONArray candle = candles.getJSONArray(i);
                    double currentHigh = candle.getDouble(2);
                    double currentLow = candle.getDouble(3);
                    long currentVolume = candle.getLong(5);
                    if (currentHigh > periodHigh) periodHigh = currentHigh;
                    if (currentLow < periodLow) periodLow = currentLow;
                    totalVolume += currentVolume;
                }
                // --- End of Aggregate Logic ---

                lblLtp.setText(String.format("LTP: %.2f", periodClose));
                lblOpen.setText(String.format("Open: %.2f", periodOpen));
                lblHigh.setText(String.format("High: %.2f", periodHigh));
                lblLow.setText(String.format("Low: %.2f", periodLow));
                lblClose.setText(String.format("Close: %.2f", periodClose));
                lblVolume.setText(String.format("Volume: %d", totalVolume));

                // REVERSED: Color logic based on period performance
                if (periodClose > periodOpen) { // Price went up, show RED
                    lblLtp.setForeground(COLOR_RED);
                    chart.getXYPlot().getRenderer().setSeriesPaint(0, COLOR_RED);
                } else if (periodClose < periodOpen) { // Price went down, show GREEN
                    lblLtp.setForeground(COLOR_GREEN);
                    chart.getXYPlot().getRenderer().setSeriesPaint(0, COLOR_GREEN);
                } else {
                    lblLtp.setForeground(COLOR_GRAY_TEXT);
                    chart.getXYPlot().getRenderer().setSeriesPaint(0, COLOR_GRAY_TEXT);
                }

                lblStatus.setText("Status: Historical data loaded.");
            });

        } catch (Exception e) {
            e.printStackTrace();
            SwingUtilities.invokeLater(() -> lblStatus.setText("Status: Error parsing historical data."));
        }
    }

    /**
     * Helper to parse the API's timestamp string.
     * Example: "2024-10-25T09:15:00+05:30"
     */
    private long parseTimestamp(String timestamp) {
        try {
            return new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ssXXX")
                    .parse(timestamp).getTime();
        } catch (Exception e) {
            return System.currentTimeMillis(); // Fallback to current time on parse error
        }
    }

    /**
     * Parses the real-time quote JSON and updates all GUI components.
     */
    private void parseAndUpdaeUI(String json) {
        try {
            JSONObject root = new JSONObject(json);
            if (!root.getString("status").equals("success")) {
                System.err.println("API Real-time Quote Error: " + json);
                SwingUtilities.invokeLater(() -> lblStatus.setText("Status: API Error (Quote). See console."));
                return;
            }

            JSONObject data = root.getJSONObject("data");
            String responseKey = data.keys().next(); // Get the key (e.g., "NSE_EQ:RELIANCE")
            JSONObject quote = data.getJSONObject(responseKey);

            double ltp = quote.getDouble("last_price");
            long volume = quote.getLong("volume");
            long lastTradeTime = quote.getLong("last_trade_time");
            JSONObject ohlc = quote.getJSONObject("ohlc");
            double open = ohlc.getDouble("open");
            double high = ohlc.getDouble("high");
            double low = ohlc.getDouble("low");
            double close = ohlc.getDouble("close"); // Note: 'close' here is previous day's close

            currentOpenPrice = open; // Store for live color logic

            SwingUtilities.invokeLater(() -> {
                series.addOrUpdate(new Millisecond(), ltp); // Add new point to chart

                lblLtp.setText(String.format("LTP: %.2f", ltp));
                lblOpen.setText(String.format("Open: %.2f", open));
                lblHigh.setText(String.format("High: %.2f", high));
                lblLow.setText(String.format("Low: %.2f", low));
                lblClose.setText(String.format("Close: %.2f", close));
                lblVolume.setText(String.format("Volume: %d", volume));

                // REVERSED: Color logic for live data based on LTP vs. Open
                if (ltp > open) { // Price is up since open, show RED
                    lblLtp.setForeground(COLOR_RED);
                    chart.getXYPlot().getRenderer().setSeriesPaint(0, COLOR_RED);
                } else if (ltp < open) { // Price is down since open, show GREEN
                    lblLtp.setForeground(COLOR_GREEN);
                    chart.getXYPlot().getRenderer().setSeriesPaint(0, COLOR_GREEN);
                } else {
                    lblLtp.setForeground(COLOR_GRAY_TEXT);
                    chart.getXYPlot().getRenderer().setSeriesPaint(0, COLOR_GRAY_TEXT);
                }
            });

            // Check if Market is Closed (e.g., last trade more than 15 minutes ago)
            long timeDiff = System.currentTimeMillis() - lastTradeTime;
            if (timeDiff > 900_000) { // 900,000 milliseconds = 15 minutes
                stopRealtimePolling();
                SwingUtilities.invokeLater(() -> lblStatus.setText("Status: Market is closed. Polling stopped."));
            } else {
                SwingUtilities.invokeLater(() -> lblStatus.setText("Status: Receiving live data..."));
            }

        } catch (Exception e) {
            e.printStackTrace();
            System.err.println("Error parsing JSON: " + json);
            SwingUtilities.invokeLater(() -> lblStatus.setText("Status: Error parsing real-time data."));
        }
    }

    /**
     * Helper to enable/disable historical buttons.
     */
    private void setHistoricalControlsEnabled(boolean enabled) {
        for (JButton btn : historicalButtons) {
            btn.setEnabled(enabled);
        }
    }

    /**
     * Helper to reset detail labels on a new data fetch.
     */
    private void resetDetailsLabels() {
        SwingUtilities.invokeLater(() -> {
            lblLtp.setText("LTP: -");
            lblOpen.setText("Open: -");
            lblHigh.setText("High: -");
            lblLow.setText("Low: -");
            lblClose.setText("Close: -");
            lblVolume.setText("Volume: -");

            lblLtp.setForeground(COLOR_GRAY_TEXT); // Reset LTP to default
            lblHigh.setForeground(COLOR_GREEN); // Keep High as green
            lblLow.setForeground(COLOR_RED); // Keep Low as red
        });
    }
}

