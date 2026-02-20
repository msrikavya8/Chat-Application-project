import java.io.*;
import java.net.*;
import java.util.*;

public class ChatServer {
    private static final Set<PrintWriter> clientWriters = 
        Collections.synchronizedSet(new HashSet<>());
    private static final Map<String, PrintWriter> userWriters = 
        new HashMap<>();

    public static void main(String[] args) {
        System.out.println("Chat Server Started - Port 12345");
        try (ServerSocket serverSocket = new ServerSocket(12345)) {
            while (true) {
                Socket socket = serverSocket.accept();
                System.out.println("Client connected: " + socket);
                new Thread(new ClientHandler(socket)).start();
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private static class ClientHandler implements Runnable {
        private Socket socket;
        private String username;
        private PrintWriter out;

        public ClientHandler(Socket socket) {
            this.socket = socket;
        }

        public void run() {
            try {
                BufferedReader in = new BufferedReader(
                    new InputStreamReader(socket.getInputStream()));
                out = new PrintWriter(socket.getOutputStream(), true);

                // Get username first
                username = in.readLine();
                if (username == null) username = "Anonymous";
                
                synchronized(userWriters) {
                    userWriters.put(username, out);
                    clientWriters.add(out);
                }
                
                broadcast(username + " joined! [" + clientWriters.size() + " online]");

                String message;
                while ((message = in.readLine()) != null) {
                    System.out.println(username + ": " + message);
                    if (message.equals("exit")) break;
                    
                    if (message.startsWith("/w ")) {
                        sendWhisper(message);
                    } else {
                        broadcast(username + ": " + message);
                    }
                }
            } catch (IOException e) {
                System.out.println("Client disconnected");
            } finally {
                cleanup();
            }
        }

        private void sendWhisper(String msg) {
            String[] parts = msg.split(" ", 3);
            if (parts.length == 3) {
                String target = parts[1];
                String text = parts[2];
                PrintWriter targetOut = userWriters.get(target);
                if (targetOut != null) {
                    targetOut.println(username + " whispers: " + text);
                    out.println("Whisper sent to " + target);
                } else {
                    out.println(target + " not found");
                }
            }
        }

        private void cleanup() {
            synchronized(userWriters) {
                if (username != null) {
                    userWriters.remove(username);
                    clientWriters.remove(out);
                }
            }
            broadcast(username + " left! [" + clientWriters.size() + " online]");
            try {
                socket.close();
            } catch (IOException e) {}
        }

        private void broadcast(String message) {
            synchronized(clientWriters) {
                for (PrintWriter writer : clientWriters) {
                    writer.println(message);
                }
            }
        }
    }
}