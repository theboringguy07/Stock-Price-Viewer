package com.stock.api;

import org.apache.hc.client5.http.classic.methods.HttpGet;
import org.apache.hc.client5.http.impl.classic.CloseableHttpClient;
import org.apache.hc.client5.http.impl.classic.HttpClients;
import org.apache.hc.core5.http.ClassicHttpResponse;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

public class MarketDataFetcher {

    /**
     * Fetches the full market quote (LTP, OHLC, Volume) for a symbol.
     */
    public static String fetchFullQuote(String instrumentKey, String token) throws Exception {
        String encodedKey = URLEncoder.encode(instrumentKey, StandardCharsets.UTF_8);
        String url = "https://api.upstox.com/v2/market-quote/quotes?instrument_key=" + encodedKey;

        System.out.println("Fetching full quote for: " + encodedKey);
        System.out.println("Instrument Key: " + instrumentKey);
        try (CloseableHttpClient client = HttpClients.createDefault()) {
            HttpGet get = new HttpGet(url);
            get.addHeader("Authorization", "Bearer " + token);
            get.addHeader("Accept", "application/json");

            ClassicHttpResponse response = (ClassicHttpResponse) client.execute(get);
            return readResponse(response);
        }
    }

    /**
     * Fetches historical candle data for a given instrument.
     */
    public static String fetchHistoricalData(String instrumentKey, String interval, String toDate, String fromDate, String token) throws Exception {
        String encodedKey = URLEncoder.encode(instrumentKey, StandardCharsets.UTF_8);

        String url = String.format(
                "https://api.upstox.com/v2/historical-candle/%s/%s/%s/%s",
                encodedKey,
                interval,
                toDate,
                fromDate
        );

        try (CloseableHttpClient client = HttpClients.createDefault()) {
            HttpGet get = new HttpGet(url);
            get.addHeader("Authorization", "Bearer " + token);
            get.addHeader("Accept", "application/json");

            ClassicHttpResponse response = (ClassicHttpResponse) client.execute(get);
            return readResponse(response);
        }
    }

    /**
     * Helper utility to read the full response from the API.
     */
    private static String readResponse(ClassicHttpResponse response) throws Exception {
        BufferedReader br = new BufferedReader(new InputStreamReader(response.getEntity().getContent()));
        StringBuilder result = new StringBuilder();
        String line;
        while ((line = br.readLine()) != null) {
            result.append(line);
        }
        return result.toString();
    }
}

