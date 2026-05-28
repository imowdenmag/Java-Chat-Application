import java.io.*;
import java.net.*;
import java.util.*;
import java.util.concurrent.*;

/**
 * ChatServer manages a multi-user chat room over TCP.
 * It accepts incoming client connections, assigns a unique user ID to each,
 * and broadcasts every message to all currently connected clients.
 *
 * @author Owden Magnusen
 */
public class ChatServer {

    /** Default port number on which the server listens. */
    private static final int PORT = 12345;

    /** Thread‑safe set of all currently connected client handlers. */
    private static final Set<ClientHandler> CLIENTS = ConcurrentHashMap.newKeySet();

    /** Counter for generating unique user IDs. */
    private static int nextUserId = 1;

    /**
     * Main entry point: starts the server and continuously accepts new clients.
     *
     * @param args command‑line arguments (not used)
     */
    public static void main(String[] args) {
        System.out.println("Chat Server started on port " + PORT);
        try (ServerSocket serverSocket = new ServerSocket(PORT)) {
            while (true) {
                Socket clientSocket = serverSocket.accept();
                String userId = "User" + (nextUserId++);
                ClientHandler client = new ClientHandler(clientSocket, userId);
                CLIENTS.add(client);
                new Thread(client).start();
                broadcast("SERVER: " + userId + " joined the chat.");
                System.out.println("Active clients: " + CLIENTS.size());
            }
        } catch (IOException e) {
            System.err.println("Server exception: " + e.getMessage());
        }
    }

    /**
     * Sends a message to every client currently connected to the server.
     *
     * @param message the text to broadcast (will be sent as‑is)
     */
    public static void broadcast(String message) {
        for (ClientHandler client : CLIENTS) {
            client.sendMessage(message);
        }
    }

    /**
     * Removes a client from the active set and notifies all others.
     *
     * @param client the client handler to remove
     */
    public static void removeClient(ClientHandler client) {
        CLIENTS.remove(client);
        broadcast("SERVER: " + client.getUserId() + " left the chat.");
        System.out.println("Active clients: " + CLIENTS.size());
    }

    /**
     * ClientHandler handles the communication with one specific client.
     * It runs in its own thread, reads incoming messages, and broadcasts them.
     */
    static class ClientHandler implements Runnable {

        private final Socket socket;
        private PrintWriter out;
        private BufferedReader in;
        private final String userId;

        /**
         * Constructs a new ClientHandler for a given socket and user ID.
         *
         * @param socket the connected socket to the client
         * @param userId unique identifier for this user (e.g., "User3")
         */
        public ClientHandler(Socket socket, String userId) {
            this.socket = socket;
            this.userId = userId;
        }

        /**
         * Returns the user ID of this client.
         *
         * @return the user ID string
         */
        public String getUserId() {
            return userId;
        }

        /**
         * Sends a message to this specific client.
         *
         * @param message the text to send
         */
        public void sendMessage(String message) {
            if (out != null) {
                out.println(message);
                out.flush();
            }
        }

        /**
         * Main communication loop: reads lines from the client,
         * broadcasts them, and handles "/quit" command.
         */
        @Override
        public void run() {
            try {
                in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
                out = new PrintWriter(socket.getOutputStream(), true);
                sendMessage("Welcome " + userId + "! You can now chat.");

                String inputLine;
                while ((inputLine = in.readLine()) != null) {
                    if (inputLine.equalsIgnoreCase("/quit")) {
                        break;
                    }
                    broadcast(userId + ": " + inputLine);
                }
            } catch (IOException e) {
                System.err.println("Error handling client " + userId + ": " + e.getMessage());
            } finally {
                try {
                    socket.close();
                } catch (IOException e) {
                    e.printStackTrace();
                }
                removeClient(this);
            }
        }
    }
}