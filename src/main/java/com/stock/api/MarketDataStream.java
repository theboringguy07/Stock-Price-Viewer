package com.stock.api;

import org.java_websocket.client.WebSocketClient;
import org.java_websocket.handshake.ServerHandshake;
import java.net.URI;
import java.util.function.Consumer;

public class MarketDataStream extends WebSocketClient {
    private final Consumer<String> onMessageReceived;

    public MarketDataStream(String url, Consumer<String> onMessageReceived) {
        super(URI.create(url));
        this.onMessageReceived = onMessageReceived;
    }

    @Override
    public void onOpen(ServerHandshake handshake) {
        System.out.println("Connected to Stock WebSocket.");
    }

    @Override
    public void onMessage(String message) {
        onMessageReceived.accept(message);
    }

    @Override
    public void onClose(int code, String reason, boolean remote) {
        System.out.println("WebSocket closed: " + reason);
    }

    @Override
    public void onError(Exception ex) {
        ex.printStackTrace();
    }
}

