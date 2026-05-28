import java.io.*;
import java.net.*;

/**
 * ChatClient connects to a chat server and provides a simple text‑based user interface.
 * It sends user input to the server and displays any messages received from other clients.
 *
 * @author Your Name Here   (replace with your actual name)
 */
public class ChatClient {

    /** The server's host name or IP address. */
    private static final String SERVER_ADDRESS = "localhost";

    /** The port on which the server is listening. */
    private static final int SERVER_PORT = 12345;

    /**
     * Main entry point: connects to the server, starts a receiver thread,
     * and reads user input from the console.
     *
     * @param args command‑line arguments (not used)
     */
    public static void main(String[] args) {
        try (Socket socket = new Socket(SERVER_ADDRESS, SERVER_PORT);
             BufferedReader userInput = new BufferedReader(new InputStreamReader(System.in));
             BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
             PrintWriter out = new PrintWriter(socket.getOutputStream(), true)) {

            System.out.println("Connected to chat server. "
                    + "Type messages below. Type '/quit' to exit.");

            // Thread to listen for incoming messages from the server
            Thread receiver = new Thread(() -> {
                String serverMessage;
                try {
                    while ((serverMessage = in.readLine()) != null) {
                        System.out.println(serverMessage);
                    }
                } catch (IOException e) {
                    System.out.println("Connection lost.");
                }
            });
            receiver.start();

            // Main thread reads user input and sends to server
            String userMessage;
            while ((userMessage = userInput.readLine()) != null) {
                out.println(userMessage);
                if (userMessage.equalsIgnoreCase("/quit")) {
                    break;
                }
            }
            receiver.interrupt();
            System.out.println("Disconnected.");

        } catch (UnknownHostException e) {
            System.err.println("Server not found: " + e.getMessage());
        } catch (IOException e) {
            System.err.println("I/O error: " + e.getMessage());
        }
    }
}