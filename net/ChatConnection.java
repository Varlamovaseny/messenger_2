package net;

import model.MessageType;

import javax.imageio.ImageIO;
import javax.swing.*;
import java.awt.image.BufferedImage;
import java.io.*;
import java.net.Socket;
import java.nio.charset.StandardCharsets;

public class ChatConnection {
    public interface Listener {
        void onText(String from, String text);
        void onImage(String from, BufferedImage image);
        void onStatus(String status);
        void onError(String error);
        void onDisconnected();
    }

    private final Socket socket;
    private final DataInputStream in;
    private final DataOutputStream out;
    private final Listener listener;
    private final String myName;

    private volatile boolean running = true;
    private Thread readerThread;

    public ChatConnection(Socket socket, String myName, Listener listener) throws IOException {
        this.socket = socket;
        this.myName = myName;
        this.listener = listener;

        this.in = new DataInputStream(new BufferedInputStream(socket.getInputStream()));
        this.out = new DataOutputStream(new BufferedOutputStream(socket.getOutputStream()));
    }

    public void start() {
        readerThread = new Thread(this::readLoop, "ChatConnection-Reader");
        readerThread.setDaemon(true);
        readerThread.start();
        listener.onStatus("Connected: " + socket.getRemoteSocketAddress());
    }

    public void stop() {
        running = false;
        try { socket.close(); } catch (Exception ignored) {}
    }

    public boolean isAlive() {
        return running && socket != null && socket.isConnected() && !socket.isClosed();
    }


    public synchronized void sendText(String text) throws IOException {
        writeInt(MessageType.TEXT.code);
        writeUtf(myName);
        writeUtf(text);
        out.flush();
    }

    public synchronized void sendImage(BufferedImage image) throws IOException {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        ImageIO.write(image, "png", baos);
        byte[] bytes = baos.toByteArray();

        writeInt(MessageType.IMAGE.code);
        writeUtf(myName);
        writeInt(bytes.length);
        out.write(bytes);
        out.flush();
    }


    private void readLoop() {
        try {
            while (running) {
                int typeCode;
                try {
                    typeCode = in.readInt();
                } catch (EOFException eof) {
                    break;
                }
                MessageType type = MessageType.fromCode(typeCode);

                String from = readUtf();
                if (type == MessageType.TEXT) {
                    String text = readUtf();
                    SwingUtilities.invokeLater(() -> listener.onText(from, text));
                } else if (type == MessageType.IMAGE) {
                    int len = in.readInt();
                    if (len <= 0 || len > 50_000_000) throw new IOException("Bad image length: " + len);
                    byte[] data = in.readNBytes(len);
                    BufferedImage img = ImageIO.read(new ByteArrayInputStream(data));
                    if (img == null) throw new IOException("Failed to decode image");
                    SwingUtilities.invokeLater(() -> listener.onImage(from, img));
                }
            }
        } catch (Exception e) {
            SwingUtilities.invokeLater(() -> listener.onError("Connection error: " + e.getMessage()));
        } finally {
            running = false;
            try { socket.close(); } catch (Exception ignored) {}
            SwingUtilities.invokeLater(listener::onDisconnected);
        }
    }

    private void writeInt(int v) throws IOException { out.writeInt(v); }

    private void writeUtf(String s) throws IOException {
        if (s == null) s = "";
        byte[] b = s.getBytes(StandardCharsets.UTF_8);
        out.writeInt(b.length);
        out.write(b);
    }

    private String readUtf() throws IOException {
        int len = in.readInt();
        if (len < 0 || len > 10_000_000) throw new IOException("Bad string length: " + len);
        byte[] b = in.readNBytes(len);
        return new String(b, StandardCharsets.UTF_8);
    }
}

