package net;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;

public class ChatServer {
    private ServerSocket serverSocket;

    public interface AcceptHandler {
        void onAccepted(Socket socket);
        void onError(String error);
    }

    public void start(int port, AcceptHandler handler) {
        Thread t = new Thread(() -> {
            try (ServerSocket ss = new ServerSocket(port)) {
                serverSocket = ss;
                Socket client = ss.accept();
                handler.onAccepted(client);
            } catch (IOException e) {
                handler.onError("Server error: " + e.getMessage());
            }
        }, "ChatServer-Accept");
        t.setDaemon(true);
        t.start();
    }

    public void stop() {
        try { if (serverSocket != null) serverSocket.close(); } catch (Exception ignored) {}
    }
}
