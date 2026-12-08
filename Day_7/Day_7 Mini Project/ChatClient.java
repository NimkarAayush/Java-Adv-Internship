import java.io.*;
import java.net.*;

public class ChatClient {
    public static void main(String[] args) {
        String serverIP = "10.126.111.190";

        try (Socket socket = new Socket(serverIP, 5000)) {
            BufferedReader console = new BufferedReader(new InputStreamReader(System.in));
            BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            PrintWriter out = new PrintWriter(socket.getOutputStream(), true);

            // Pick a unique username
            String username;
            while (true) {
                System.out.print("Enter your username: ");
                username = console.readLine();
                out.println(username);

                String response = in.readLine();
                if ("USERNAME_OK".equals(response)) {
                    break;
                }
                System.out.println("Username already taken or invalid. Try another.");
            }

            System.out.println("Joined the chat as " + username + "! Type 'exit' to leave.\n");

            Thread receiveThread = new Thread(() -> {
                try {
                    String msg;
                    while ((msg = in.readLine()) != null) {
                        System.out.println(msg);
                    }
                } catch (IOException e) {
                    System.out.println("Disconnected from server.");
                }
            });
            receiveThread.start();

            String msg;
            while ((msg = console.readLine()) != null) {
                out.println(msg);
                if (msg.equalsIgnoreCase("exit")) {
                    System.out.println("You left the chat.");
                    break;
                }
            }
        } catch (IOException e) {
            System.out.println("Client error: " + e.getMessage());
        }
    }
}