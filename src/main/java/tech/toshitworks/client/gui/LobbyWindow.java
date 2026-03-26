package tech.toshitworks.client.gui;

import tech.toshitworks.common.ChessService;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.List;

public class LobbyWindow extends JFrame {

    public interface LobbyCallback {
        void onCreateRoom();
        void onJoinRoom(String roomCode);
    }

    private final ChessService   service;
    private final String         playerName;
    private final LobbyCallback  callback;

    private JList<String>  roomList;
    private DefaultListModel<String> listModel;
    private JTextField     roomCodeField;

    public LobbyWindow(ChessService service,
                       String playerName,
                       LobbyCallback callback) {
        this.service    = service;
        this.playerName = playerName;
        this.callback   = callback;

        setTitle("Chess Lobby — " + playerName);
        setSize(450, 400);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(false);

        initUI();
        refreshRooms();
    }

    private void initUI() {
        getContentPane().setBackground(new Color(30, 30, 30));
        setLayout(new BorderLayout(10, 10));

        // ── Title ──
        JLabel title = new JLabel("♟ Chess Lobby", SwingConstants.CENTER);
        title.setFont(new Font("Arial", Font.BOLD, 22));
        title.setForeground(Color.WHITE);
        title.setBorder(new EmptyBorder(15, 0, 5, 0));
        add(title, BorderLayout.NORTH);

        // ── Center — room list ──
        JPanel centerPanel = new JPanel(new BorderLayout(5, 5));
        centerPanel.setBackground(new Color(30, 30, 30));
        centerPanel.setBorder(new EmptyBorder(0, 15, 0, 15));

        JLabel roomLabel = new JLabel("Available Rooms:");
        roomLabel.setForeground(new Color(180, 180, 180));
        roomLabel.setFont(new Font("Arial", Font.PLAIN, 13));
        centerPanel.add(roomLabel, BorderLayout.NORTH);

        listModel = new DefaultListModel<>();
        roomList  = new JList<>(listModel);
        roomList.setBackground(new Color(50, 50, 50));
        roomList.setForeground(Color.WHITE);
        roomList.setFont(new Font("Monospaced", Font.PLAIN, 14));
        roomList.setSelectionBackground(new Color(80, 120, 80));
        roomList.setBorder(new EmptyBorder(5, 5, 5, 5));

        JScrollPane scroll = new JScrollPane(roomList);
        scroll.setBorder(BorderFactory.createLineBorder(new Color(80, 80, 80)));
        centerPanel.add(scroll, BorderLayout.CENTER);

        // Refresh button
        JButton refreshBtn = new JButton("🔄 Refresh");
        styleButton(refreshBtn, new Color(60, 90, 130));
        refreshBtn.addActionListener(e -> refreshRooms());
        centerPanel.add(refreshBtn, BorderLayout.SOUTH);

        add(centerPanel, BorderLayout.CENTER);

        // ── Bottom — actions ──
        JPanel bottomPanel = new JPanel(new GridLayout(3, 1, 8, 8));
        bottomPanel.setBackground(new Color(30, 30, 30));
        bottomPanel.setBorder(new EmptyBorder(5, 15, 15, 15));

        // Join selected room
        JButton joinSelectedBtn = new JButton("✅ Join Selected Room");
        styleButton(joinSelectedBtn, new Color(60, 130, 60));
        joinSelectedBtn.addActionListener(e -> {
            String selected = roomList.getSelectedValue();
            if (selected == null) {
                JOptionPane.showMessageDialog(this,
                        "Please select a room first!",
                        "No room selected",
                        JOptionPane.WARNING_MESSAGE);
                return;
            }
            // Extract room code from display string "Room: XXXX"
            String code = selected.split(":")[1].trim();
            dispose();
            callback.onJoinRoom(code);
        });
        bottomPanel.add(joinSelectedBtn);

        // Join by code
        JPanel codePanel = new JPanel(new BorderLayout(5, 0));
        codePanel.setBackground(new Color(30, 30, 30));
        roomCodeField = new JTextField();
        roomCodeField.setBackground(new Color(60, 60, 60));
        roomCodeField.setForeground(Color.WHITE);
        roomCodeField.setFont(new Font("Monospaced", Font.BOLD, 14));
        roomCodeField.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(100, 100, 100)),
                new EmptyBorder(5, 8, 5, 8)));
        roomCodeField.setToolTipText("Enter room code manually");

        JButton joinCodeBtn = new JButton("🔗 Join by Code");
        styleButton(joinCodeBtn, new Color(100, 100, 40));
        joinCodeBtn.addActionListener(e -> {
            String code = roomCodeField.getText().trim();
            if (code.isEmpty()) {
                JOptionPane.showMessageDialog(this,
                        "Enter a room code!",
                        "Empty code",
                        JOptionPane.WARNING_MESSAGE);
                return;
            }
            dispose();
            callback.onJoinRoom(code);
        });
        codePanel.add(roomCodeField, BorderLayout.CENTER);
        codePanel.add(joinCodeBtn,   BorderLayout.EAST);
        bottomPanel.add(codePanel);

        // Create new room
        JButton createBtn = new JButton("➕ Create New Room");
        styleButton(createBtn, new Color(130, 60, 60));
        createBtn.addActionListener(e -> {
            dispose();
            callback.onCreateRoom();
        });
        bottomPanel.add(createBtn);

        add(bottomPanel, BorderLayout.SOUTH);
    }

    private void refreshRooms() {
        try {
            List<String> available = service.getAvailableRooms();
            listModel.clear();
            if (available.isEmpty()) {
                listModel.addElement("  No rooms available — create one!");
            } else {
                for (String code : available)
                    listModel.addElement("  Room: " + code);
            }
        } catch (Exception e) {
            listModel.clear();
            listModel.addElement("  Error fetching rooms: " + e.getMessage());
        }
    }

    private void styleButton(JButton btn, Color bg) {
        btn.setBackground(bg);
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setFont(new Font("Arial", Font.BOLD, 13));
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setBorder(new EmptyBorder(8, 12, 8, 12));
    }
}