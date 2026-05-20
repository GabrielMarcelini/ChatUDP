package Client;

import Chat.ChatException;
import Chat.ChatFactory;
import Chat.MessageContainer;
import Chat.Sender;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.text.*;
import java.awt.*;
import java.awt.event.*;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

public class ChatSwingUI extends JFrame implements MessageContainer {

    private static final long serialVersionUID = 1L;

    private static final Color BG_MAIN       = new Color(18, 18, 30);
    private static final Color BG_PANEL      = new Color(28, 28, 45);
    private static final Color BG_FIELD      = new Color(38, 38, 58);
    private static final Color BG_CHAT       = new Color(22, 22, 36);
    private static final Color ACCENT        = new Color(99, 102, 241);
    private static final Color ACCENT_HOVER  = new Color(79,  82, 221);
    private static final Color TEXT_PRIMARY  = new Color(230, 230, 255);
    private static final Color TEXT_MUTED    = new Color(130, 130, 170);
    private static final Color SENT_BUBBLE   = new Color(99, 102, 241);
    private static final Color RECV_BUBBLE   = new Color(45, 45, 68);
    private static final Color SUCCESS       = new Color(52, 211, 153);
    private static final Color DANGER        = new Color(248, 113, 113);
    private static final Color BORDER_COLOR  = new Color(55, 55, 80);

    private static final Font FONT_TITLE  = new Font("Segoe UI", Font.BOLD,  15);
    private static final Font FONT_LABEL  = new Font("Segoe UI", Font.PLAIN, 12);
    private static final Font FONT_FIELD  = new Font("Segoe UI", Font.PLAIN, 13);
    private static final Font FONT_MSG    = new Font("Segoe UI", Font.PLAIN, 13);
    private static final Font FONT_SMALL  = new Font("Segoe UI", Font.PLAIN, 11);
    private static final Font FONT_MONO   = new Font("Consolas",  Font.PLAIN, 12);

    private JTextField fieldLocalPort;
    private JTextField fieldRemoteIP;
    private JTextField fieldRemotePort;
    private JTextField fieldUsername;
    private JButton    btnConnect;
    private JLabel     lblStatus;

    private JTextPane  chatPane;
    private StyledDocument chatDoc;

    private JTextField fieldMessage;
    private JButton    btnSend;

    private Sender  sender;
    private String  username    = "Eu";
    private boolean connected   = false;
    private static final DateTimeFormatter TIME_FMT =
            DateTimeFormatter.ofPattern("HH:mm");

    public ChatSwingUI() {
        super("UDP Chat");
        buildUI();
        pack();
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setVisible(true);
    }

    private void buildUI() {
        setBackground(BG_MAIN);
        getContentPane().setBackground(BG_MAIN);
        setLayout(new BorderLayout(0, 0));
        setMinimumSize(new Dimension(720, 560));
        setPreferredSize(new Dimension(820, 620));

        add(buildTopBar(),    BorderLayout.NORTH);
        add(buildChatArea(),  BorderLayout.CENTER);
        add(buildInputBar(),  BorderLayout.SOUTH);
    }

    private JPanel buildTopBar() {
        JPanel bar = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        bar.setBackground(BG_PANEL);
        bar.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, BORDER_COLOR));

        JLabel title = new JLabel("◈  UDP Chat");
        title.setFont(FONT_TITLE);
        title.setForeground(ACCENT);
        bar.add(title);

        bar.add(separator());

        bar.add(label("Usuário:"));
        fieldUsername = styledField(8);
        fieldUsername.setText("Você");
        bar.add(fieldUsername);

        bar.add(separator());

        bar.add(label("Porta local:"));
        fieldLocalPort = styledField(6);
        fieldLocalPort.setText("5000");
        bar.add(fieldLocalPort);

        bar.add(label("IP remoto:"));
        fieldRemoteIP = styledField(10);
        fieldRemoteIP.setText("localhost");
        bar.add(fieldRemoteIP);

        bar.add(label("Porta remota:"));
        fieldRemotePort = styledField(6);
        fieldRemotePort.setText("6000");
        bar.add(fieldRemotePort);

        bar.add(separator());

        btnConnect = buildButton("Conectar", ACCENT);
        btnConnect.addActionListener(e -> toggleConnection());
        bar.add(btnConnect);

        lblStatus = new JLabel("● Desconectado");
        lblStatus.setFont(FONT_SMALL);
        lblStatus.setForeground(DANGER);
        lblStatus.setBorder(new EmptyBorder(0, 8, 0, 0));
        bar.add(lblStatus);

        return bar;
    }

    private JScrollPane buildChatArea() {
        chatPane = new JTextPane();
        chatPane.setEditable(false);
        chatPane.setBackground(BG_CHAT);
        chatPane.setBorder(new EmptyBorder(12, 16, 12, 16));
        chatPane.setFont(FONT_MSG);
        chatDoc = chatPane.getStyledDocument();

        JScrollPane scroll = new JScrollPane(chatPane);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.getViewport().setBackground(BG_CHAT);
        scroll.setVerticalScrollBarPolicy(ScrollPaneConstants.VERTICAL_SCROLLBAR_AS_NEEDED);

        scroll.getVerticalScrollBar().setBackground(BG_CHAT);
        scroll.getVerticalScrollBar().setUI(new javax.swing.plaf.basic.BasicScrollBarUI() {
            @Override protected void configureScrollBarColors() {
                thumbColor      = BORDER_COLOR;
                trackColor      = BG_CHAT;
            }
        });

        appendSystemMessage("Bem-vindo ao UDP Chat! Configure a conexão acima e clique em Conectar.");

        return scroll;
    }

    private JPanel buildInputBar() {
        JPanel bar = new JPanel(new BorderLayout(8, 0));
        bar.setBackground(BG_PANEL);
        bar.setBorder(new EmptyBorder(10, 16, 10, 16));
        bar.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, BORDER_COLOR),
                new EmptyBorder(10, 16, 10, 16)));

        fieldMessage = new JTextField();
        fieldMessage.setBackground(BG_FIELD);
        fieldMessage.setForeground(TEXT_PRIMARY);
        fieldMessage.setCaretColor(TEXT_PRIMARY);
        fieldMessage.setFont(FONT_FIELD);
        fieldMessage.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_COLOR, 1, true),
                new EmptyBorder(8, 12, 8, 12)));
        fieldMessage.setEnabled(false);

        fieldMessage.addFocusListener(new FocusAdapter() {
            @Override public void focusGained(FocusEvent e) {
                fieldMessage.setForeground(TEXT_PRIMARY);
            }
        });

        fieldMessage.addActionListener(e -> sendMessage());

        btnSend = buildButton("Enviar  ➤", ACCENT);
        btnSend.setEnabled(false);
        btnSend.addActionListener(e -> sendMessage());

        btnSend.addMouseListener(new MouseAdapter() {
            @Override public void mouseEntered(MouseEvent e) {
                if (btnSend.isEnabled()) btnSend.setBackground(ACCENT_HOVER);
            }
            @Override public void mouseExited(MouseEvent e) {
                btnSend.setBackground(ACCENT);
            }
        });

        bar.add(fieldMessage, BorderLayout.CENTER);
        bar.add(btnSend,      BorderLayout.EAST);
        return bar;
    }

    private void toggleConnection() {
        if (!connected) {
            connect();
        } else {
            disconnect();
        }
    }

    private void connect() {
        String localPortStr  = fieldLocalPort.getText().trim();
        String remoteIP      = fieldRemoteIP.getText().trim();
        String remotePortStr = fieldRemotePort.getText().trim();
        String user          = fieldUsername.getText().trim();

        if (localPortStr.isEmpty() || remoteIP.isEmpty() || remotePortStr.isEmpty()) {
            showError("Preencha todos os campos de conexão.");
            return;
        }
        if (user.isEmpty()) user = "Usuário";

        int localPort, remotePort;
        try {
            localPort  = Integer.parseInt(localPortStr);
            remotePort = Integer.parseInt(remotePortStr);
        } catch (NumberFormatException ex) {
            showError("Portas devem ser números inteiros.");
            return;
        }
        if (localPort <= 1024 || remotePort <= 1024) {
            showError("Use portas acima de 1024.");
            return;
        }

        username = user;

        try {
            sender = ChatFactory.build(remoteIP, remotePort, localPort, this);

            connected = true;
            setConnectionState(true);
            appendSystemMessage("Conectado! Porta local: " + localPort
                    + " | Destino: " + remoteIP + ":" + remotePort
                    + " | Usuário: " + username);
        } catch (ChatException ex) {
            showError("Falha ao conectar: " + ex.getMessage());
        }
    }

    private void disconnect() {
        sender    = null;
        connected = false;
        setConnectionState(false);
        appendSystemMessage("Desconectado.");
    }

    private void setConnectionState(boolean isConnected) {
        fieldLocalPort.setEnabled(!isConnected);
        fieldRemoteIP.setEnabled(!isConnected);
        fieldRemotePort.setEnabled(!isConnected);
        fieldUsername.setEnabled(!isConnected);
        fieldMessage.setEnabled(isConnected);
        btnSend.setEnabled(isConnected);

        if (isConnected) {
            btnConnect.setText("Desconectar");
            btnConnect.setBackground(DANGER);
            lblStatus.setText("● Conectado");
            lblStatus.setForeground(SUCCESS);
            fieldMessage.requestFocus();
        } else {
            btnConnect.setText("Conectar");
            btnConnect.setBackground(ACCENT);
            lblStatus.setText("● Desconectado");
            lblStatus.setForeground(DANGER);
        }
    }

    private void sendMessage() {
        if (!connected || sender == null) return;

        String text = fieldMessage.getText().trim();
        if (text.isEmpty()) return;

        String fullMessage = text + MessageContainer.FROM + username;

        try {
            sender.send(fullMessage);
            appendSentMessage(text, LocalTime.now().format(TIME_FMT));
            fieldMessage.setText("");
        } catch (ChatException ex) {
            appendSystemMessage("⚠ Erro ao enviar: " + ex.getMessage());
        }
    }

    @Override
    public void newMessage(String message) {
        if (message == null) return;

        String trimmed = message.trim();
        if (trimmed.isEmpty()) return;

        SwingUtilities.invokeLater(() -> {
            String time = LocalTime.now().format(TIME_FMT);
            if (trimmed.contains(MessageContainer.FROM)) {
                String[] parts = trimmed.split(MessageContainer.FROM, 2);
                String content = parts[0].trim();
                String from    = parts.length > 1 ? parts[1].trim() : "?";
                appendReceivedMessage(from, content, time);
            } else {
                appendReceivedMessage("?", trimmed, time);
            }
        });
    }

    private void appendSentMessage(String text, String time) {
        try {
            SimpleAttributeSet align = new SimpleAttributeSet();
            StyleConstants.setAlignment(align, StyleConstants.ALIGN_RIGHT);
            chatDoc.setParagraphAttributes(chatDoc.getLength(), 0, align, false);

            insertStyledText("[" + time + "] " + username + "\n",
                    SENT_BUBBLE, FONT_SMALL, true);

            insertStyledText("  " + text + "\n",
                    TEXT_PRIMARY, FONT_MSG, false);

            insertStyledText("\n", TEXT_MUTED, FONT_SMALL, false);

            scrollToBottom();
        } catch (BadLocationException ignored) {}
    }

    private void appendReceivedMessage(String from, String text, String time) {
        try {
            SimpleAttributeSet align = new SimpleAttributeSet();
            StyleConstants.setAlignment(align, StyleConstants.ALIGN_LEFT);
            chatDoc.setParagraphAttributes(chatDoc.getLength(), 0, align, false);

            insertStyledText("[" + time + "] " + from + "\n",
                    SUCCESS, FONT_SMALL, true);

            insertStyledText("  " + text + "\n",
                    TEXT_PRIMARY, FONT_MSG, false);

            insertStyledText("\n", TEXT_MUTED, FONT_SMALL, false);
            scrollToBottom();
        } catch (BadLocationException ignored) {}
    }

    private void appendSystemMessage(String text) {
        try {
            SimpleAttributeSet align = new SimpleAttributeSet();
            StyleConstants.setAlignment(align, StyleConstants.ALIGN_CENTER);
            chatDoc.setParagraphAttributes(chatDoc.getLength(), 0, align, false);

            insertStyledText("─── " + text + " ───\n\n",
                    TEXT_MUTED, FONT_SMALL, false);
            scrollToBottom();
        } catch (BadLocationException ignored) {}
    }

    private void insertStyledText(String text, Color color,
                                  Font font, boolean bold)
            throws BadLocationException {
        SimpleAttributeSet attrs = new SimpleAttributeSet();
        StyleConstants.setForeground(attrs, color);
        StyleConstants.setFontFamily(attrs, font.getFamily());
        StyleConstants.setFontSize(attrs, font.getSize());
        StyleConstants.setBold(attrs, bold);
        chatDoc.insertString(chatDoc.getLength(), text, attrs);
    }

    private void scrollToBottom() {
        chatPane.setCaretPosition(chatDoc.getLength());
    }

    private JTextField styledField(int cols) {
        JTextField f = new JTextField(cols);
        f.setBackground(BG_FIELD);
        f.setForeground(TEXT_PRIMARY);
        f.setCaretColor(TEXT_PRIMARY);
        f.setFont(FONT_MONO);
        f.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_COLOR, 1, true),
                new EmptyBorder(4, 8, 4, 8)));
        return f;
    }

    private JButton buildButton(String text, Color bg) {
        JButton btn = new JButton(text);
        btn.setBackground(bg);
        btn.setForeground(Color.WHITE);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btn.setBorder(new EmptyBorder(7, 16, 7, 16));
        btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setOpaque(true);
        return btn;
    }

    private JLabel label(String text) {
        JLabel l = new JLabel(text);
        l.setFont(FONT_LABEL);
        l.setForeground(TEXT_MUTED);
        return l;
    }

    private JSeparator separator() {
        JSeparator sep = new JSeparator(JSeparator.VERTICAL);
        sep.setPreferredSize(new Dimension(1, 28));
        sep.setForeground(BORDER_COLOR);
        return sep;
    }

    private void showError(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Erro", JOptionPane.ERROR_MESSAGE);
    }

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {}

        SwingUtilities.invokeLater(ChatSwingUI::new);
    }
}