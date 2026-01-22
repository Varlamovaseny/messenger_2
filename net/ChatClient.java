package net;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.Socket;

public class ChatClient {
    public interface ConnectHandler {
        void onConnected(Socket socket);
        void onError(String error);
    }

    public void connect(String host, int port, int timeoutMs, ConnectHandler handler) {
        Thread t = new Thread(() -> {
            try {
                Socket s = new Socket();
                s.connect(new InetSocketAddress(host, port), timeoutMs);
                handler.onConnected(s);
            } catch (IOException e) {
                handler.onError("Connect error: " + e.getMessage());
            }
        }, "ChatClient-Connect");
        t.setDaemon(true);
        t.start();
    }
}

