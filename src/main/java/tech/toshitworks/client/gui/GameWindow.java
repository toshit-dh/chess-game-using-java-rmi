package tech.toshitworks.client.gui;

import tech.toshitworks.common.*;
import javax.swing.*;
import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;

public class GameWindow extends JFrame {

    private final ChessService     service;
    private final String           playerId;
    private final String           gameId;
    private final boolean          isWhite;

    private ChessBoardPanel boardPanel;
    private JLabel          statusLabel;
    private JLabel          playerInfoLabel;
    private JButton         resignButton;

    public GameWindow(ChessService service,
                      String playerId, String gameId,
                      String playerName, String opponentName,
                      boolean isWhite) {
        this.service   = service;
        this.playerId  = playerId;
        this.gameId    = gameId;
        this.isWhite   = isWhite;

        setTitle("Chess - " + playerName
                 + " (" + (isWhite ? "White" : "Black") + ")"
                 + " vs " + opponentName);
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        setResizable(false);

        initUI(playerName, opponentName);
        pack();
        setLocationRelativeTo(null);

        // Confirm before closing
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                int confirm = JOptionPane.showConfirmDialog(
                        GameWindow.this,
                        "Resign and quit?",
                        "Quit Game",
                        JOptionPane.YES_NO_OPTION);
                if (confirm == JOptionPane.YES_OPTION) {
                    tryResign();
                    System.exit(0);
                }
            }
        });
    }

    // ─── UI Setup ────────────────────────────────────────────────────────────

    private void initUI(String playerName, String opponentName) {
        setLayout(new BorderLayout(10, 10));
        getContentPane().setBackground(new Color(40, 40, 40));

        // Top info panel
        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setBackground(new Color(40, 40, 40));
        topPanel.setBorder(BorderFactory.createEmptyBorder(8, 10, 4, 10));

        String whiteLabel = isWhite ? playerName : opponentName;
        String blackLabel = isWhite ? opponentName : playerName;

        playerInfoLabel = new JLabel(
                "⬜ White: " + whiteLabel + "   ⬛ Black: " + blackLabel,
                SwingConstants.CENTER);
        playerInfoLabel.setForeground(Color.WHITE);
        playerInfoLabel.setFont(new Font("Arial", Font.BOLD, 14));
        topPanel.add(playerInfoLabel, BorderLayout.CENTER);
        add(topPanel, BorderLayout.NORTH);

        // Chess board
        boardPanel = new ChessBoardPanel(
                service, playerId, gameId, isWhite,
                msg -> SwingUtilities.invokeLater(() -> statusLabel.setText(msg)));
        boardPanel.setBorder(BorderFactory.createLineBorder(new Color(60, 60, 60), 4));
        add(boardPanel, BorderLayout.CENTER);

        // Bottom panel — status + resign
        JPanel bottomPanel = new JPanel(new BorderLayout(10, 0));
        bottomPanel.setBackground(new Color(40, 40, 40));
        bottomPanel.setBorder(BorderFactory.createEmptyBorder(6, 10, 10, 10));

        statusLabel = new JLabel("⏳ Waiting for game to start...", SwingConstants.LEFT);
        statusLabel.setForeground(new Color(200, 200, 200));
        statusLabel.setFont(new Font("Arial", Font.PLAIN, 13));
        bottomPanel.add(statusLabel, BorderLayout.CENTER);

        resignButton = new JButton("🏳 Resign");
        resignButton.setBackground(new Color(180, 60, 60));
        resignButton.setForeground(Color.WHITE);
        resignButton.setFocusPainted(false);
        resignButton.setFont(new Font("Arial", Font.BOLD, 12));
        resignButton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        resignButton.addActionListener(e -> confirmResign());
        bottomPanel.add(resignButton, BorderLayout.EAST);

        add(bottomPanel, BorderLayout.SOUTH);
    }

    // ─── Public methods (called from callback) ───────────────────────────────

    public void updateBoard(GameState state) {
        boardPanel.updateBoard(state);

        // Disable resign if game over
        if (state.status == GameStatus.CHECKMATE ||
            state.status == GameStatus.STALEMATE  ||
            state.status == GameStatus.RESIGNED) {
            resignButton.setEnabled(false);
        }
    }

    public void showGameOver(String result) {
        SwingUtilities.invokeLater(() -> {
            resignButton.setEnabled(false);
            statusLabel.setText("🏁 " + result);

            JOptionPane.showMessageDialog(
                    this,
                    result,
                    "Game Over",
                    JOptionPane.INFORMATION_MESSAGE);
        });
    }

    public void onOpponentJoined(String opponentName) {
        SwingUtilities.invokeLater(() ->
            statusLabel.setText("✅ Opponent joined! Game starting..."));
    }

    // ─── Resign ──────────────────────────────────────────────────────────────

    private void confirmResign() {
        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Are you sure you want to resign?",
                "Resign",
                JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION)
            tryResign();
    }

    private void tryResign() {
        new Thread(() -> {
            try {
                service.resign(gameId, playerId);
            } catch (Exception ex) {
                ex.printStackTrace();
            }
        }).start();
    }
}
