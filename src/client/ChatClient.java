package client;

import java.io.*;
import java.net.*;
import java.util.Scanner;

public class ChatClient {

    public static void main(String[] args) {
        String host = "localhost";
        int port = 12345;

        try (Socket socket = new Socket(host, port);
             DataInputStream in = new DataInputStream(socket.getInputStream());
             DataOutputStream out = new DataOutputStream(socket.getOutputStream());
             Scanner scanner = new Scanner(System.in)) {

            System.out.println("Connected to server at " + host + ":" + port);

            // Send your name to the server
            System.out.print("Enter your name: ");
            String name = scanner.nextLine();
            out.writeUTF(name);

            // Thread to read messages from server
            Thread readThread = new Thread(() -> {
                try {
                    String message;
                    while (!socket.isClosed() && (message = in.readUTF()) != null) {
                        System.out.println(message);
                    }
                } catch (IOException e) {
                    System.out.println("Disconnected from server.");
                }
            });
            readThread.start();

            // Main thread: send messages to server
            while (!socket.isClosed()) {
                String message = scanner.nextLine();
                if (message.equalsIgnoreCase("/quit")) {  // Optional: quit command
                    System.out.println("Exiting chat...");
                    break;
                }
                out.writeUTF(message);
            }

        } catch (IOException e) {
            System.out.println("Connection error: " + e.getMessage());
        }

        System.out.println("Client closed.");
    }
}
