package ui;

import net.ChatClient;
import net.ChatConnection;
import net.ChatServer;

import javax.imageio.ImageIO;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.text.*;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;

public class ChatFrame extends JFrame implements ChatConnection.Listener {
    private final Color PINK_BG = new Color(255, 220, 235);
    private final Color TURQ = new Color(0, 205, 200);
    private final Color TURQ_DARK = new Color(0, 155, 150);
    private final Color WHITE = new Color(255, 255, 255);

    private final JTextPane chatPane = new JTextPane();
    private final JTextField inputField = new JTextField();
    private final JButton sendBtn = new JButton("Send");
    private final JButton emojiBtn = new JButton("Emoji");
    private final JButton imgBtn = new JButton("Image");


    private final JTextField nameField = new JTextField("User");
    private final JTextField ipField = new JTextField("26.x.x.x"); 
    private final JTextField portField = new JTextField("5000");
    private final JButton hostBtn = new JButton("Host");
    private final JButton connectBtn = new JButton("Connect");
    private final JLabel statusLabel = new JLabel("Not connected");

    private ChatConnection connection;
    private final ChatServer server = new ChatServer();
    private final ChatClient client = new ChatClient();

    private JDialog emojiDialog;

    public ChatFrame() {
        super("PinkTurq Messenger (LAN / Radmin VPN)");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(860, 620);
        setLocationRelativeTo(null);

        setLayout(new BorderLayout());
        add(buildTopPanel(), BorderLayout.NORTH);
        add(buildCenter(), BorderLayout.CENTER);
        add(buildBottomPanel(), BorderLayout.SOUTH);

        style();

        inputField.addActionListener(e -> sendText());
        sendBtn.addActionListener(e -> sendText());
        emojiBtn.addActionListener(e -> showEmojiPopup());
        imgBtn.addActionListener(e -> sendImage());

        hostBtn.addActionListener(e -> startHost());
        connectBtn.addActionListener(e -> startConnect());

        setConnectedUI(false);
    }

    private JPanel buildTopPanel() {
        JPanel top = new JPanel(new BorderLayout());
        top.setBorder(new EmptyBorder(10, 10, 10, 10));
        top.setBackground(PINK_BG);

        JPanel left = new JPanel(new GridLayout(2, 4, 8, 6));
        left.setOpaque(false);

        left.add(new JLabel("Name:"));
        left.add(nameField);
        left.add(new JLabel("Port:"));
        left.add(portField);

        left.add(new JLabel("Peer IP:"));
        left.add(ipField);
        left.add(hostBtn);
        left.add(connectBtn);

        top.add(left, BorderLayout.CENTER);

        statusLabel.setOpaque(true);
        statusLabel.setBackground(WHITE);
        statusLabel.setBorder(new EmptyBorder(6, 10, 6, 10));
        statusLabel.setForeground(TURQ_DARK);
        top.add(statusLabel, BorderLayout.EAST);

        return top;
    }

    private JComponent buildCenter() {
        chatPane.setEditable(false);
        chatPane.setBorder(new EmptyBorder(12, 12, 12, 12));
        JScrollPane sp = new JScrollPane(chatPane);
        sp.setBorder(BorderFactory.createEmptyBorder());
        return sp;
    }

    private JPanel buildBottomPanel() {
        JPanel bottom = new JPanel(new BorderLayout(8, 8));
        bottom.setBorder(new EmptyBorder(10, 10, 10, 10));
        bottom.setBackground(PINK_BG);

        JPanel buttons = new JPanel(new GridLayout(1, 3, 8, 8));
        buttons.setOpaque(false);
        buttons.add(emojiBtn);
        buttons.add(imgBtn);
        buttons.add(sendBtn);

        bottom.add(inputField, BorderLayout.CENTER);
        bottom.add(buttons, BorderLayout.EAST);

        return bottom;
    }

    private void style() {
        Font uiFont = new Font("Segoe UI", Font.PLAIN, 14);
        setFontRecursively(this.getContentPane(), uiFont);

        hostBtn.setBackground(TURQ);
        connectBtn.setBackground(TURQ);
        sendBtn.setBackground(TURQ);
        emojiBtn.setBackground(new Color(255, 245, 250));
        imgBtn.setBackground(new Color(255, 245, 250));

        hostBtn.setForeground(Color.BLACK);
        connectBtn.setForeground(Color.BLACK);
        sendBtn.setForeground(Color.BLACK);

        chatPane.setBackground(new Color(255, 250, 253));
        inputField.setBackground(WHITE);

        for (JButton b : new JButton[]{hostBtn, connectBtn, sendBtn, emojiBtn, imgBtn}) {
            b.setFocusPainted(false);
            b.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(new Color(0, 180, 175), 1, true),
                    new EmptyBorder(8, 12, 8, 12)
            ));
        }

        StyledDocument doc = chatPane.getStyledDocument();
        Style base = doc.addStyle("base", null);
        StyleConstants.setFontFamily(base, "Segoe UI");
        StyleConstants.setFontSize(base, 14);

        Style mine = doc.addStyle("mine", base);
        StyleConstants.setForeground(mine, TURQ_DARK);
        StyleConstants.setBold(mine, true);

        Style other = doc.addStyle("other", base);
        StyleConstants.setForeground(other, new Color(190, 0, 110));
        StyleConstants.setBold(other, true);

        Style msg = doc.addStyle("msg", base);
        StyleConstants.setForeground(msg, Color.DARK_GRAY);

        Style status = doc.addStyle("status", base);
        StyleConstants.setForeground(status, new Color(120, 120, 120));
        StyleConstants.setItalic(status, true);
    }

    private void setFontRecursively(Component c, Font f) {
        c.setFont(f);
        if (c instanceof Container cont) {
            for (Component child : cont.getComponents()) setFontRecursively(child, f);
        }
    }

    private void setConnectedUI(boolean connected) {
        inputField.setEnabled(connected);
        sendBtn.setEnabled(connected);
        emojiBtn.setEnabled(connected);
        imgBtn.setEnabled(connected);

        hostBtn.setEnabled(!connected);
        connectBtn.setEnabled(!connected);
        ipField.setEnabled(!connected);
        portField.setEnabled(!connected);
        nameField.setEnabled(!connected);
    }


    private int readPort() {
        try {
            int p = Integer.parseInt(portField.getText().trim());
            if (p < 1 || p > 65535) throw new NumberFormatException();
            return p;
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Bad port. Use 1..65535", "Error", JOptionPane.ERROR_MESSAGE);
            return -1;
        }
    }

    private String readName() {
        String n = nameField.getText().trim();
        return n.isEmpty() ? "User" : n;
    }

    private void startHost() {
        int port = readPort();
        if (port < 0) return;

        appendStatus("Hosting on port " + port + " ... waiting for peer");
        statusLabel.setText("Hosting...");

        server.start(port, new ChatServer.AcceptHandler() {
            @Override public void onAccepted(java.net.Socket socket) {
                try {
                    connection = new net.ChatConnection(socket, readName(), ChatFrame.this);
                    connection.start();
                    SwingUtilities.invokeLater(() -> setConnectedUI(true));
                } catch (Exception e) {
                    SwingUtilities.invokeLater(() -> JOptionPane.showMessageDialog(ChatFrame.this, e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE));
                }
            }

            @Override public void onError(String error) {
                SwingUtilities.invokeLater(() -> {
                    appendStatus(error);
                    statusLabel.setText("Host error");
                });
            }
        });
    }

    private void startConnect() {
        int port = readPort();
        if (port < 0) return;

        String ip = ipField.getText().trim();
        if (ip.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Enter peer IP (Radmin VPN IP).", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        appendStatus("Connecting to " + ip + ":" + port + " ...");
        statusLabel.setText("Connecting...");

        client.connect(ip, port, 6000, new ChatClient.ConnectHandler() {
            @Override public void onConnected(java.net.Socket socket) {
                try {
                    connection = new net.ChatConnection(socket, readName(), ChatFrame.this);
                    connection.start();
                    SwingUtilities.invokeLater(() -> setConnectedUI(true));
                } catch (Exception e) {
                    SwingUtilities.invokeLater(() -> JOptionPane.showMessageDialog(ChatFrame.this, e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE));
                }
            }

            @Override public void onError(String error) {
                SwingUtilities.invokeLater(() -> {
                    appendStatus(error);
                    statusLabel.setText("Connect error");
                });
            }
        });
    }


    private void sendText() {
        if (connection == null || !connection.isAlive()) return;

        String text = inputField.getText().trim();
        if (text.isEmpty()) return;

        try {
            connection.sendText(text);
            onText(readName(), text);
            inputField.setText("");
        } catch (Exception e) {
            onError("Send failed: " + e.getMessage());
        }
    }

    private void sendImage() {
        if (connection == null || !connection.isAlive()) return;

        JFileChooser ch = new JFileChooser();
        ch.setDialogTitle("Choose image (png/jpg)");
        int res = ch.showOpenDialog(this);
        if (res != JFileChooser.APPROVE_OPTION) return;

        File f = ch.getSelectedFile();
        try {
            BufferedImage img = ImageIO.read(f);
            if (img == null) throw new IllegalArgumentException("Not an image");

            img = scaleDownIfNeeded(img, 1280, 1280);

            connection.sendImage(img);
            onImage(readName(), img);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Image send error: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private BufferedImage scaleDownIfNeeded(BufferedImage src, int maxW, int maxH) {
        int w = src.getWidth();
        int h = src.getHeight();
        double scale = Math.min(1.0, Math.min((double) maxW / w, (double) maxH / h));
        if (scale >= 1.0) return src;

        int nw = (int) Math.round(w * scale);
        int nh = (int) Math.round(h * scale);

        BufferedImage out = new BufferedImage(nw, nh, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = out.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        g.drawImage(src, 0, 0, nw, nh, null);
        g.dispose();
        return out;
    }

    private void showEmojiPopup() {
        if (emojiDialog != null && emojiDialog.isVisible()) {
            emojiDialog.setVisible(false);
            return;
        }

        emojiDialog = new JDialog(this, "Emojis", false);
        emojiDialog.setUndecorated(false);

        EmojiPanel panel = new EmojiPanel(e -> {
            inputField.setText(inputField.getText() + e);
            inputField.requestFocusInWindow();
        });

        emojiDialog.getContentPane().add(panel);
        emojiDialog.pack();
        emojiDialog.setLocationRelativeTo(this);
        emojiDialog.setVisible(true);
    }


    @Override
    public void onText(String from, String text) {
        boolean isMe = from.equals(readName());
        appendName(from, isMe);
        appendMessage(text);
        appendMessage("\n");
        statusLabel.setText("Connected");
    }

    @Override
    public void onImage(String from, BufferedImage image) {
        boolean isMe = from.equals(readName());
        appendName(from, isMe);
        appendMessage("[image]\n");

        ImageIcon icon = new ImageIcon(scaleForChat(image, 420, 320));
        chatPane.setCaretPosition(chatPane.getDocument().getLength());
        chatPane.insertIcon(icon);
        appendMessage("\n");
        statusLabel.setText("Connected");
    }

    @Override
    public void onStatus(String status) {
        appendStatus(status);
        statusLabel.setText(status);
    }

    @Override
    public void onError(String error) {
        appendStatus(error);
        statusLabel.setText("Error");
    }

    @Override
    public void onDisconnected() {
        appendStatus("Disconnected.");
        statusLabel.setText("Disconnected");
        setConnectedUI(false);
    }

    private void appendName(String name, boolean isMe) {
        StyledDocument doc = chatPane.getStyledDocument();
        try {
            doc.insertString(doc.getLength(),
                    name + ": ",
                    doc.getStyle(isMe ? "mine" : "other"));
        } catch (BadLocationException ignored) {}
        chatPane.setCaretPosition(doc.getLength());
    }

    private void appendMessage(String msg) {
        StyledDocument doc = chatPane.getStyledDocument();
        try {
            doc.insertString(doc.getLength(), msg, doc.getStyle("msg"));
        } catch (BadLocationException ignored) {}
        chatPane.setCaretPosition(doc.getLength());
    }

    private void appendStatus(String msg) {
        StyledDocument doc = chatPane.getStyledDocument();
        try {
            doc.insertString(doc.getLength(), "• " + msg + "\n", doc.getStyle("status"));
        } catch (BadLocationException ignored) {}
        chatPane.setCaretPosition(doc.getLength());
    }

    private Image scaleForChat(BufferedImage img, int maxW, int maxH) {
        int w = img.getWidth();
        int h = img.getHeight();
        double s = Math.min(1.0, Math.min((double) maxW / w, (double) maxH / h));
        int nw = (int) Math.round(w * s);
        int nh = (int) Math.round(h * s);

        return img.getScaledInstance(nw, nh, Image.SCALE_SMOOTH);
    }
}

