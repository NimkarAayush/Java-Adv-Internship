import java.io.*;
import java.net.*;
import java.util.Scanner;

public class MultiChatClient {
    private static final String SERVER_HOST = "172.20.10.2";
    private static final int SERVER_PORT = 5000;

    
    public static void main(String[] args) {
        try (
            Socket socket = new Socket(SERVER_HOST, SERVER_PORT);
            BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            PrintWriter out = new PrintWriter(socket.getOutputStream(), true);
            Scanner scanner = new Scanner(System.in)
        ) {
            System.out.print("Enter your name: ");
            String name = scanner.nextLine();
            out.println(name);

            System.out.println("Connected to chat! Type your message and press Enter (type 'exit' to quit).\n");

            // Background thread to continuously listen for incoming messages
            Thread receiveThread = new Thread(() -> {
                try {
                    String serverMessage;
                    while ((serverMessage = in.readLine()) != null) {
                        System.out.println("\r" + serverMessage);
                        System.out.print("> ");
                    }
                } catch (IOException e) {
                    System.out.println("\nDisconnected from server.");
                }
            });
            receiveThread.setDaemon(true);
            receiveThread.start();

            // Main thread handles sending user input
            while (true) {
                System.out.print("> ");
                String userInput = scanner.nextLine();
                out.println(userInput);
                if (userInput.equalsIgnoreCase("exit")) {
                    break;
                }
            }
        } catch (IOException e) {
            System.out.println("Unable to connect to server: " + e.getMessage());
        }
    }
}