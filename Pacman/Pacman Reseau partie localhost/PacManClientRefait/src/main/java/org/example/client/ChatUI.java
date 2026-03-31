package org.example.client;

import javax.swing.*;
import java.awt.*;

public class ChatUI {
    private static JTextArea chatArea;
    private static JTextField messageField;
    private static ClientEnvoi clientEnvoi;

    public static void createChat(ClientEnvoi envoi) {
        clientEnvoi = envoi;

        JFrame frame = new JFrame("Pacman Chat");
        frame.setSize(400, 250);
        frame.setLayout(new BorderLayout());
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        chatArea = new JTextArea();
        chatArea.setEditable(false);
        chatArea.setBackground(Color.BLACK);
        chatArea.setForeground(Color.YELLOW);
        chatArea.setFont(new Font("Courier New", Font.BOLD, 14));

        JScrollPane scroll = new JScrollPane(chatArea);
        frame.add(scroll, BorderLayout.CENTER);

        messageField = new JTextField();
        frame.add(messageField, BorderLayout.SOUTH);

        // IMPORTANT : focus automatique
        SwingUtilities.invokeLater(() -> messageField.requestFocusInWindow());

        // Quand on appuie sur Entrée
        messageField.addActionListener(e -> {
            String msg = messageField.getText();
            if (!msg.isEmpty()) {
                clientEnvoi.envoyerChat(msg);
                messageField.setText("");
            }
        });

        frame.setVisible(true);
    }

    public static void addMessage(String msg) {
        if (chatArea != null) {
            chatArea.append(msg + "\n");
        }
    }
}