import java.io.*;
import java.net.*;
import java.util.Scanner;

public class ChatClient {
    public static void main(String[] args) {
        try (Socket socket = new Socket("localhost", 12345);
             BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
             PrintWriter out = new PrintWriter(socket.getOutputStream(), true);
             Scanner scanner = new Scanner(System.in)) {  
            
            // Get username
            System.out.print("Enter your name: ");
            String username = scanner.nextLine();
            out.println(username);
            
            // Read messages from server (background thread)
            Thread readThread = new Thread(() -> {
                try {
                    String msg;
                    while ((msg = in.readLine()) != null) {
                        System.out.println(msg);
                    }
                } catch (IOException e) {}
            });
            readThread.start();
            
            // Send messages
            System.out.println("Chat started! Type 'exit' to quit:");
            while (true) {
                String message = scanner.nextLine();
                out.println(message);
                if (message.equals("exit")) break;
            }
            
        } catch (IOException e) {
            System.out.println("Server not running! Start ChatServer first.");
        }
    }
}
// cmds in terminal..
//rm *.class
// after compile creat class files 
//javac ChatServer.java ChatClient.java
//Terminal 1: java ChatServer
//Terminal 2: java ChatClient  (Alice)
//Terminal 3: java ChatClient  (Bob)  we take multiple terminal as ChatClient
