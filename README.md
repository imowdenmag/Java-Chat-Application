# Online Chat Application – README

## Overview
This is a simple multi‑user chat application written in Java.  
It uses **TCP sockets** and a **client‑server** model.  
The server handles multiple clients concurrently using threads, and broadcasts every message to all connected clients.

## How to Run

### Prerequisites
- Java Development Kit (JDK) 8 or higher installed.
- Terminal / Command Prompt.

### Steps
1. **Compile** both files:

Repeat for as many clients as you want (recommend 2 or 3).

4. **Use the chat**:
- Type any message and press Enter – it will be sent to all other clients.
- Type `/quit` to exit a client.
- The server will notify everyone when a user joins or leaves.

## Implementation Details

### Server (`ChatServer.java`)
- Listens on port `12345` using `ServerSocket`.
- Each client gets a unique ID (`User1`, `User2`, …).
- A `ClientHandler` (inner class) runs in a separate thread for each client.
- The server maintains a thread‑safe `Set` of all active handlers.
- `broadcast()` sends a message to every connected client.
- When a client disconnects, `removeClient()` cleans up and notifies others.

### Client (`ChatClient.java`)
- Connects to `localhost:12345` via `Socket`.
- Uses a **receiver thread** to continuously listen for incoming messages from the server.
- The main thread reads user input from the console and sends it to the server.
- The `/quit` command terminates the client gracefully.

### Text‑Based User Interface
- The client runs in the console/terminal.
- Messages from other users appear automatically while the user types.
- No graphical components – purely text, as required by the assignment.

### Error Handling
- Server catches `IOException` and logs errors without crashing.
- Client handles `UnknownHostException` (server not found) and `IOException` (connection lost).
- All streams are closed automatically using try‑with‑resources where possible.



## Author
Owden Magnusen