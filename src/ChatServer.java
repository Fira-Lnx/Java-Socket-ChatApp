import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.*;
import java.io.*;
import java.net.*;

public class ChatServer {
    private static final int PORT = 12345;
    private static PrintWriter out;
    private static JPanel messagePanel;
    private static JScrollPane scrollPane;

    public static void main(String[] args) {
        SwingUtilities.invokeLater(ChatServer::createAndShowGUI);
        System.out.println("Chat server started on port " + PORT);
        new Thread(ChatServer::startServer).start();
    }

    private static void startServer() {
        try {
            ServerSocket serverSocket = new ServerSocket(PORT);
            while (true) {
                Socket clientSocket = serverSocket.accept();
                new ClientHandler(clientSocket).start();
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
    private static class ClientHandler extends Thread {
        private final Socket socket;

        public ClientHandler(Socket socket) {
            this.socket = socket;
        }

        public void run() {
            try {
                BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
                out = new PrintWriter(socket.getOutputStream(), true);

                String welcomeMessage = "Welcome to the chat server!";
                out.println("Server" + welcomeMessage);
                addMessageToChat("You: " + welcomeMessage, true);

                // Handle incoming messages from this client
                String message;
                while ((message = in.readLine()) != null) {
                    addMessageToChat("Client: " + message, false);
                }
            } catch (IOException e) {
                e.printStackTrace();
            } finally {
                try {
                    socket.close();
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }
        }
    }
    private static void createAndShowGUI() {
        JFrame frame = new JFrame("Chat Server");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(750, 850);

        messagePanel = new JPanel();
        messagePanel.setLayout(new BoxLayout(messagePanel, BoxLayout.Y_AXIS));
        scrollPane = new JScrollPane(messagePanel);
        scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_ALWAYS);
        frame.add(scrollPane, BorderLayout.CENTER);

        JPanel inputPanel = new JPanel();
        inputPanel.setLayout(new BorderLayout());

        JTextArea textArea = new JTextArea(3, 25);
        textArea.setLineWrap(true);
        textArea.setWrapStyleWord(true);

        JScrollPane textAreaScrollPane = new JScrollPane(textArea);
        textAreaScrollPane.setBorder(BorderFactory.createEmptyBorder()); // Remove border

        JButton sendButton = new JButton("Send");

        sendButton.addActionListener(e -> {
            String message = textArea.getText();
            sendMessage(message);
            textArea.setText("");
        });

        textArea.addKeyListener(new KeyAdapter() {
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_ENTER && !e.isShiftDown()) {
                    String message = textArea.getText();
                    sendMessage(message);
                    textArea.setText("");
                    e.consume(); // Prevent newline
                }
            }
        });

        // Adding components to the input panel
        inputPanel.add(textAreaScrollPane, BorderLayout.CENTER);
        JPanel buttonPanel2 = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttonPanel2.add(sendButton);
        inputPanel.add(buttonPanel2, BorderLayout.EAST);

        frame.add(inputPanel, BorderLayout.SOUTH);
        frame.setVisible(true);
    }

    private static void sendMessage(String message) {
        if (out != null && !message.trim().isEmpty()) {
            out.println(message);
            addMessageToChat("You: " + message, true);
        }
    }



    private static void addMessageToChat(String message, boolean isServerMessage) {
        JLabel messageLabel = new JLabel( message ); // HTML for wrapping
        messageLabel.setOpaque(true);
        messageLabel.setBackground(isServerMessage ? new Color(144,238,144) : new Color(207, 159, 255));
        messageLabel.setBorder(new EmptyBorder(5, 10, 5, 10));
        messageLabel.setMaximumSize(new Dimension(300, Short.MAX_VALUE)); // Set max width
        Font messageFont = new Font("Arial",Font.BOLD, 14);
        messageLabel.setFont(messageFont);

        JPanel messageBox = new JPanel();
        messageBox.setLayout(new FlowLayout(isServerMessage ? FlowLayout.RIGHT : FlowLayout.LEFT)); // Align messages
        messageBox.add(messageLabel);

        // Add a rigid area for consistent spacing
        messagePanel.add(messageBox);
        messagePanel.add(Box.createRigidArea(new Dimension(0,5)));

        // Revalidate and repaint the message panel
        messagePanel.revalidate();
        messagePanel.repaint();

        // Auto-scroll to the bottom
        JScrollBar vertical = scrollPane.getVerticalScrollBar();
        vertical.setValue(vertical.getMaximum());
    }


}