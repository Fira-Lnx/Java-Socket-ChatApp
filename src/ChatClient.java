import java.awt.*;
import java.io.*;
import java.net.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.event.*;

public class ChatClient {
    private static PrintWriter out;
    public static JTextArea textArea;
    private static JScrollPane scrollPane;
    private static JPanel messagePanel;

    public static void main(String[] args) {
        new ChatClient().start();
    }

    public void start() {
        // Set up the GUI
        JFrame frame = new JFrame("Chat Client");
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

        // Connect to the server
        try {
            Socket socket = new Socket("127.0.0.1", 12345);
            out = new PrintWriter(socket.getOutputStream(), true);
            new Thread(new IncomingMessageHandler(socket)).start();
        } catch (IOException e) {
            textArea.append("Connection error: " + e.getMessage() + "\n");
        }
    }

    private void sendMessage(String message) {
        if (out != null && !message.isEmpty()) {
            out.println(message);
            addMessageToChat("You: " + message, true);
        }
    }

    private static void addMessageToChat(String message, boolean isClientMessage) {
        JLabel messageLabel = new JLabel("<html>" + message + "</html>"); // HTML for wrapping
        messageLabel.setOpaque(true);
        messageLabel.setBackground(isClientMessage ? new Color(144,238,144) : new Color(207, 159, 255));
        messageLabel.setBorder(new EmptyBorder(5, 10, 5, 10));
        messageLabel.setMaximumSize(new Dimension(300, Short.MAX_VALUE)); // Set max width
        Font messageFont = new Font("Arial",Font.BOLD, 14);
        messageLabel.setFont(messageFont);

        JPanel messageBox = new JPanel();
        messageBox.setLayout(new FlowLayout(isClientMessage ? FlowLayout.RIGHT : FlowLayout.LEFT)); // Align messages
        messageBox.add(messageLabel);

        // Add a rigid area for consistent spacing
        messagePanel.add(messageBox);
        messagePanel.add(Box.createRigidArea(new Dimension(0,0)));

        // Revalidate and repaint the message panel
        messagePanel.revalidate();
        messagePanel.repaint();

        // Auto-scroll to the bottom
        JScrollBar vertical = scrollPane.getVerticalScrollBar();
        vertical.setValue(vertical.getMaximum());
    }

    private static class IncomingMessageHandler implements Runnable {
        private BufferedReader in;

        public IncomingMessageHandler(Socket socket) {
            try {
                in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            } catch (IOException e) {
                textArea.append("Error initializing input stream: " + e.getMessage() + "\n");
            }
        }

        @Override
        public void run() {
            String message;
            try {
                while ((message = in.readLine()) != null) {
                    // Display messages from the server
                    addMessageToChat("Server: " + message, false);
                }
            } catch (IOException e) {
                textArea.append("Error reading message: " + e.getMessage() + "\n");
            }
        }
    }
}