# Stock Price Viewer

A real-time stock market data viewer for NSE (National Stock Exchange) built with Java, Swing, and the Upstox API.

## Overview

Stock Price Viewer is a desktop application that fetches and displays real-time market data for NSE stocks using the Upstox API. It provides:

- Real-time market quotes (LTP, OHLC, Volume)
- Historical candle data visualization
- WebSocket-based market data streaming
- Automatic instrument key resolution from trading symbols
- Interactive charts and data display

## Project Structure

```
Stock-Price-Viewer/
├── src/
│   ├── main/
│   │   ├── java/com/stock/
│   │   │   ├── Main.java                 # Application entry point
│   │   │   ├── api/
│   │   │   │   ├── InstrumentKeyFetcher.java      # Maps trading symbols to instrument keys
│   │   │   │   ├── MarketDataFetcher.java         # Fetches market quotes and historical data
│   │   │   │   └── MarketDataStream.java          # WebSocket streaming for real-time data
│   │   │   └── ui/
│   │   │       └── MarketViewer.java              # Swing UI components and charts
│   │   └── resources/
│   │       └── NSE.json                 # NSE instrument data (ISIN and symbols)
│   └── test/
│       └── java/                        # Unit tests
├── build.gradle                         # Gradle build configuration
├── gradlew                              # Gradle wrapper (Unix)
├── gradlew.bat                          # Gradle wrapper (Windows)
└── settings.gradle                      # Gradle settings

```

## Getting Started

### Prerequisites

- Java 11 or higher
- Gradle (or use gradlew)
- Upstox API account and credentials

### Setup Instructions

#### 1. Get Upstox API Credentials

1. Visit https://upstox.com/developer/apps
2. Sign in with your Upstox account (create one if needed)
3. Create a new application
4. Generate your API key and access token
5. Copy the access token

#### 2. Configure Access Token

1. Open `src/main/java/com/stock/Main.java`
2. Replace the `ACCESS_TOKEN` variable with your token:

```java
final String ACCESS_TOKEN = "YOUR_ACCESS_TOKEN_HERE";
```

#### 3. Build the Project

```bash
# Using Gradle wrapper
gradlew build

# Or with system Gradle
gradle build
```

#### 4. Run the Application

```bash
# Using Gradle wrapper
gradlew run

# Or with system Gradle
gradle run
```

## Configuration

### NSE.json

The `NSE.json` file in `src/main/resources/` contains NSE instrument metadata including:
- `trading_symbol`: Stock symbol (e.g., RELIANCE, TCS)
- `isin`: International Securities Identification Number
- `exchange`: Stock exchange identifier

This file is used by InstrumentKeyFetcher to convert trading symbols to the format required by Upstox API.

## Key Components

### InstrumentKeyFetcher

Converts trading symbols (e.g., "RELIANCE") to Upstox instrument keys (e.g., "NSE_EQ|INE002A01018").

- Reads from NSE.json
- Caches results for performance
- Automatically appends "_EQ" suffix if needed

### MarketDataFetcher

Fetches market data from Upstox API:
- Real-time quotes with latest trading price
- OHLC (Open, High, Low, Close) data
- Historical candle data for charting

### MarketDataStream

Establishes WebSocket connection for real-time market updates and streaming data.

### MarketViewer

Swing-based UI component displaying:
- Stock price charts with historical data
- Real-time market information
- Interactive controls and data visualization using JFreeChart

## Dependencies

- **org.json:json** - JSON parsing and handling
- **org.apache.httpcomponents.client5:httpclient5** - HTTP requests to Upstox API
- **org.java-websocket:Java-WebSocket** - WebSocket support for real-time data
- **com.formdev:flatlaf** - Modern Swing look and feel
- **org.jfree:jfreechart** - Chart and graph visualization
- **org.slf4j:slf4j-simple** - Logging framework

## Usage Example

```java
// Fetch instrument key from trading symbol
String instrumentKey = InstrumentKeyFetcher.getInstrumentKey("RELIANCE");
// Returns: NSE_EQ|INE002A01018

// Fetch real-time market data
String marketData = MarketDataFetcher.fetchFullQuote(instrumentKey, accessToken);

// Fetch historical data for charting
String historicalData = MarketDataFetcher.fetchHistoricalData(
    instrumentKey, 
    "1m",           // 1-minute interval
    "2024-01-31",   // to date
    "2024-01-30",   // from date
    accessToken
);
```

## Troubleshooting

### "Access token is missing or invalid"
- Ensure you have set the correct access token in Main.java
- Check that the token hasn't expired

### "Instrument key not found"
- Verify the trading symbol exists in NSE.json
- Ensure NSE.json is in the resources folder

### "Resource file not found"
- Confirm NSE.json is located in src/main/resources/
- Rebuild the project after adding the file

### UDAPI1087 Error
- Verify the instrument key format is correct: EXCHANGE|ISIN
- Check that the access token is valid and has appropriate permissions

## Building for Distribution

To create a JAR file:

```bash
gradlew build
```

The compiled JAR will be available in `build/libs/`.

## Notes

- Tokens expire over time - regenerate them from the Upstox dashboard
- NSE.json should be kept up-to-date with latest instruments
- Market data updates depend on Upstox API rate limits and availability
- Real-time data requires active WebSocket connection

## License

This project is provided as-is for educational and personal use.

## Support

For issues with:
- Upstox API: Visit https://upstox.com/developer/
- Market data accuracy: Contact Upstox support
- Application bugs: Check project logs and error messages

