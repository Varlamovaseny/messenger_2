package ui;

import javax.swing.*;
import java.awt.*;
import java.util.function.Consumer;

public class EmojiPanel extends JPanel {
    private static final String[] EMOJIS = {
            "😀","😁","😂","🤣","😊","😍","😘","😎","🥺","😡",
            "👍","👎","👏","🙏","💪","🔥","💯","🎉","❤️","💔",
            "🐶","🐱","🍕","☕","⚡","🎮","📌","✅","❌","🫡"
    };

    public EmojiPanel(Consumer<String> onPick) {
        setLayout(new GridLayout(5, 6, 6, 6));
        setOpaque(true);
        setBackground(new Color(255, 230, 245));

        for (String e : EMOJIS) {
            JButton b = new JButton(e);
            b.setFocusPainted(false);
            b.setFont(b.getFont().deriveFont(18f));
            b.addActionListener(ev -> onPick.accept(e));
            add(b);
        }
    }
}
