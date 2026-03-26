package tech.toshitworks.client;

import tech.toshitworks.common.*;
import tech.toshitworks.client.gui.GameWindow;
import tech.toshitworks.client.gui.LobbyWindow;

import javax.swing.*;
import java.rmi.RemoteException;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;

public class ChessClient {

    private ChessService      service;
    private String            playerId;
    private String            gameId;
    private String            playerName;
    private boolean           isWhite;
    private GameWindow        gameWindow;
    private ChessCallbackImpl callback;     // ← store reference
    private JFrame            currentWaitFrame = null;

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new ChessClient().start());
    }

    private void start() {
        String host = JOptionPane.showInputDialog(
                null, "Enter server IP:",
                "Connect", JOptionPane.QUESTION_MESSAGE);
        if (host == null || host.trim().isEmpty()) host = "localhost";

        playerName = JOptionPane.showInputDialog(
                null, "Enter your name:",
                "Player Name", JOptionPane.QUESTION_MESSAGE);
        if (playerName == null || playerName.trim().isEmpty())
            playerName = "Player";

        try {
            Registry registry = LocateRegistry.getRegistry(host, 1099);
            service = (ChessService) registry.lookup("ChessService");
            System.out.println("[Client] Connected to " + host);
            showLobby();

        } catch (Exception e) {
            JOptionPane.showMessageDialog(null,
                    "Failed to connect: " + e.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
        }
    }

    // ─── Lobby ───────────────────────────────────────────────────────────────

    private void showLobby() {
        SwingUtilities.invokeLater(() -> {
            LobbyWindow lobby = new LobbyWindow(service, playerName,
                    new LobbyWindow.LobbyCallback() {
                        @Override public void onCreateRoom()             { createRoom();       }
                        @Override public void onJoinRoom(String code)   { joinRoom(code);     }
                    });
            lobby.setVisible(true);
        });
    }

    // ─── Create Room ─────────────────────────────────────────────────────────

    private void createRoom() {
        try {
            callback = buildCallback();
            String result  = service.createRoom(playerName, callback);
            String[] parts = result.split(":");
            playerId = parts[0];
            gameId   = parts[1];

            System.out.println("[Client] Room created: " + gameId);
            showWaitingScreen(gameId);

        } catch (Exception e) {
            JOptionPane.showMessageDialog(null,
                    "Error creating room: " + e.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
        }
    }

    // ─── Join Room ────────────────────────────────────────────────────────────

    private void joinRoom(String roomCode) {
        try {
            callback = buildCallback();
            String result  = service.joinRoom(roomCode, playerName, callback);
            String[] parts = result.split(":");
            playerId = parts[0];
            gameId   = parts[1];

            System.out.println("[Client] Joined room: " + gameId);

        } catch (Exception e) {
            JOptionPane.showMessageDialog(null,
                    "Error joining room: " + e.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
            SwingUtilities.invokeLater(this::showLobby);
        }
    }

    // ─── Waiting Screen ───────────────────────────────────────────────────────

    private void showWaitingScreen(String roomCode) {
        SwingUtilities.invokeLater(() -> {
            JFrame wait = new JFrame("Waiting for opponent...");
            JLabel label = new JLabel(
                    "<html><center><b>Room Created!</b><br><br>"
                    + "Share this code:<br><br>"
                    + "<font size='6' color='green'><b>"
                    + roomCode + "</b></font>"
                    + "<br><br>Waiting for opponent...</center></html>",
                    SwingConstants.CENTER);
            label.setFont(new java.awt.Font("Arial", java.awt.Font.PLAIN, 14));
            wait.add(label);
            wait.setSize(350, 220);
            wait.setLocationRelativeTo(null);
            wait.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            wait.setVisible(true);
            currentWaitFrame = wait;
        });
    }

    // ─── Callback Builder ─────────────────────────────────────────────────────

    private ChessCallbackImpl buildCallback() throws Exception {

        // opponent name holder
        final String[] opponentHolder = {null};

        ChessCallbackImpl cb = new ChessCallbackImpl() {

            @Override
            public void onOpponentJoined(String opponentName)
                    throws RemoteException {
                System.out.println("[Client] Opponent joined: " + opponentName);
                opponentHolder[0] = opponentName;

                SwingUtilities.invokeLater(() -> {
                    if (currentWaitFrame != null) {
                        currentWaitFrame.dispose();
                        currentWaitFrame = null;
                    }
                });
            }

            @Override
            public void onMoveMade(GameState newState)
                    throws RemoteException {

                System.out.println("[Client] onMoveMade received."
                        + " gameWindow=" + (gameWindow != null)
                        + " playerId=" + playerId);

                if (gameWindow == null && playerId != null) {
                    // First state — launch board
                    isWhite = playerId.equals(newState.whitePlayerId);
                    String opponent = opponentHolder[0] != null
                            ? opponentHolder[0] : "Opponent";

                    SwingUtilities.invokeLater(() -> {
                        if (currentWaitFrame != null) {
                            currentWaitFrame.dispose();
                            currentWaitFrame = null;
                        }
                        launchGame(newState, opponent);
                    });

                } else if (gameWindow != null) {
                    // ✅ Subsequent moves — update existing board
                    System.out.println("[Client] Updating board...");
                    gameWindow.updateBoard(newState);
                }
            }

            @Override
            public void onGameOver(String result)
                    throws RemoteException {
                System.out.println("[Client] Game over: " + result);
                if (gameWindow != null)
                    gameWindow.showGameOver(result);
            }
        };

        return cb;
    }

    // ─── Launch Game ──────────────────────────────────────────────────────────

    private void launchGame(GameState initial, String opponentName) {
        try {
            isWhite = playerId.equals(initial.whitePlayerId);
            System.out.println("[Client] Launching. isWhite=" + isWhite);

            gameWindow = new GameWindow(
                    service, playerId, initial.gameId,
                    playerName, opponentName, isWhite);

            // ✅ Critical — tell callback about the window
            // so subsequent onMoveMade calls update the board
            callback.setGameWindow(gameWindow);

            gameWindow.updateBoard(initial);
            gameWindow.setVisible(true);

        } catch (Exception e) {
            JOptionPane.showMessageDialog(null,
                    "Error launching: " + e.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
        }
    }
}