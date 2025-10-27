package com.stock.api;

import org.json.JSONArray;
import org.json.JSONObject;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;
import java.util.Scanner;

public class InstrumentKeyFetcher {

    private static Map<String, String> instrumentCache = new HashMap<>();

    public static String getInstrumentKey(String tradingSymbol) throws Exception {
        String cacheKey = tradingSymbol.toUpperCase();
        if (instrumentCache.containsKey(cacheKey)) {
            return instrumentCache.get(cacheKey);
        }

        String content = readResourceFile("NSE.json");
        JSONArray instruments = new JSONArray(content);

        for (int i = 0; i < instruments.length(); i++) {
            JSONObject instrument = instruments.getJSONObject(i);
            String symbol = instrument.getString("trading_symbol").trim();

            if (symbol.equalsIgnoreCase(tradingSymbol)) {
                String isin = instrument.getString("isin");
                String exchange = instrument.optString("exchange", "NSE");

                // Ensure exchange has _EQ suffix
                if (!exchange.contains("_EQ")) {
                    exchange = exchange + "_EQ";
                }

                String instrumentKey = exchange + "|" + isin;
                instrumentCache.put(cacheKey, instrumentKey);
                return instrumentKey;
            }
        }

        throw new Exception("Instrument key not found for " + tradingSymbol);
    }

    private static String readResourceFile(String fileName) throws Exception {
        InputStream inputStream = InstrumentKeyFetcher.class.getClassLoader()
                .getResourceAsStream(fileName);

        if (inputStream == null) {
            throw new Exception("Resource file not found: " + fileName);
        }

        Scanner scanner = new Scanner(inputStream, StandardCharsets.UTF_8).useDelimiter("\\A");
        String content = scanner.hasNext() ? scanner.next() : "";
        scanner.close();
        inputStream.close();

        return content;
    }

    public static void clearCache() {
        instrumentCache.clear();
    }
}
