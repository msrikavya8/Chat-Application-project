import javax.swing.*;
import java.awt.*;
import java.io.*;
import java.net.*;

public class ChatClientGUI extends JFrame {
    private JTextArea chatArea;
    private JTextField messageField;
    private PrintWriter out;
    private BufferedReader in;
    private String username;

    public ChatClientGUI() {
        setTitle("Group Chat Client");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(600, 500);
        setLocationRelativeTo(null);
        
        chatArea = new JTextArea();
        chatArea.setEditable(false);
        chatArea.setFont(new Font("Monospaced", Font.PLAIN, 14));
        add(new JScrollPane(chatArea), BorderLayout.CENTER);
        
        JPanel inputPanel = new JPanel(new FlowLayout());
        messageField = new JTextField(30);
        JButton sendButton = new JButton("Send");
        
        JLabel statusLabel = new JLabel("Status: Connecting...");
        inputPanel.add(statusLabel);
        inputPanel.add(messageField);
        inputPanel.add(sendButton);
        
        sendButton.addActionListener(e -> sendMessage());
        messageField.addActionListener(e -> sendMessage()); // ENTER key
        
        add(inputPanel, BorderLayout.SOUTH);
        setVisible(true);
        
        connect(statusLabel);
    }
    
    private void connect(JLabel statusLabel) {
        try (Socket socket = new Socket("localhost", 12345)) {
            statusLabel.setText("Status: Connected ✓");
            
            in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            out = new PrintWriter(socket.getOutputStream(), true);
            
            // Get username
            username = JOptionPane.showInputDialog(this, "Enter your username:", "Chat Login", JOptionPane.PLAIN_MESSAGE);
            if (username == null || username.trim().isEmpty()) username = "Anonymous";
            out.println(username);
            
            // THREAD for reading messages
            new Thread(() -> {
                try {
                    String msg;
                    while ((msg = in.readLine()) != null) {
                        chatArea.append(msg + " ");
                        chatArea.setCaretPosition(chatArea.getDocument().getLength());
                    }
                } catch (IOException e) {
                    statusLabel.setText("Status: Disconnected");
                }
            }).start();
            
        } catch (IOException e) {
            statusLabel.setText("Status: Connection failed!");
            chatArea.append("Server not running! Start ChatServer first.");
        }
    }
    
    private void sendMessage() {
        String text = messageField.getText().trim();
        if (!text.isEmpty()) {
            out.println(text);  // Send to server
            messageField.setText("");
        }
    }
    
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new ChatClientGUI());
    }
}
