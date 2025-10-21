package ui;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.io.*;
import java.net.*;

public class ChatClientSwing extends JFrame {

    private JTextArea chatArea;
    private JTextField inputField;
    private JButton sendButton;

    private Socket socket;
    private DataInputStream in;
    private DataOutputStream out;

    public ChatClientSwing() {
        setupUI();
        setupNetworking();
        startReading();
    }

    private void setupUI() {
        setTitle("Swing Chat Client");
        setSize(500, 400);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        chatArea = new JTextArea();
        chatArea.setEditable(false);
        chatArea.setLineWrap(true);
        JScrollPane scrollPane = new JScrollPane(chatArea);
        add(scrollPane, BorderLayout.CENTER);

        JPanel bottomPanel = new JPanel(new BorderLayout());
        inputField = new JTextField();
        sendButton = new JButton("Send");
        bottomPanel.add(inputField, BorderLayout.CENTER);
        bottomPanel.add(sendButton, BorderLayout.EAST);

        add(bottomPanel, BorderLayout.SOUTH);

        sendButton.addActionListener(e -> sendMessage());
        inputField.addActionListener(e -> sendMessage());

        setVisible(true);
    }

    private void setupNetworking() {
        try {
            String host = "localhost";
            int port = 12345;
            socket = new Socket(host, port);
            in = new DataInputStream(socket.getInputStream());
            out = new DataOutputStream(socket.getOutputStream());

            String name = JOptionPane.showInputDialog(this, "Enter your name:");
            if (name == null || name.isEmpty()) name = "Guest";
            out.writeUTF(name);

        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "Cannot connect to server: " + e.getMessage());
            System.exit(0);
        }
    }

    private void startReading() {
          Thread readThread = new Thread(() -> {
        try {
            String message;
            while ((message = in.readUTF()) != null) {
                String finalMessage = message;
                SwingUtilities.invokeLater(() -> chatArea.append(finalMessage + "\n"));
            }
        } catch (IOException e) {
            SwingUtilities.invokeLater(() -> chatArea.append("Disconnected from server.\n"));
        }
    });
    readThread.start();
    }

    private void sendMessage() {
        String message = inputField.getText();
        if (message.isEmpty()) return;

        try {
            out.writeUTF(message);
            inputField.setText("");
        } catch (IOException e) {
            chatArea.append("Failed to send message.\n");
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(ChatClientSwing::new);
    }
}
