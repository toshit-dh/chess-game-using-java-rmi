package tech.toshitworks.server;

import tech.toshitworks.common.*;
import tech.toshitworks.server.logic.Board;
import tech.toshitworks.server.logic.MoveValidator;

import java.rmi.RemoteException;
import java.util.UUID;

public class GameRoom {

    private final String gameId;
    private GameState    state;

    private String        whitePlayerId;
    private String        blackPlayerId;
    private ChessCallback whiteCallback;
    private ChessCallback blackCallback;

    public GameRoom(String whitePlayerId, ChessCallback whiteCallback) {
        this.gameId        = UUID.randomUUID().toString().substring(0, 8);
        this.whitePlayerId = whitePlayerId;
        this.whiteCallback = whiteCallback;

        state          = new GameState();
        state.gameId   = this.gameId;   // ✅ set gameId immediately
        state.status   = GameStatus.WAITING;
        state.whiteTurn = true;

        // Initialize board array to avoid NPE
        for (int r = 0; r < 8; r++)
            for (int c = 0; c < 8; c++)
                state.board[r][c] = ChessPiece.EMPTY;
    }

    public synchronized void addBlackPlayer(String blackPlayerId,
                                             ChessCallback blackCallback,
                                             String whiteName,
                                             String blackName)
            throws RemoteException {
        this.blackPlayerId = blackPlayerId;
        this.blackCallback = blackCallback;

        // Create proper initial state
        state = Board.createInitialState(gameId, whitePlayerId, blackPlayerId);
        state.status = GameStatus.IN_PROGRESS;

        System.out.println("[GameRoom] Game started: " + gameId);
        System.out.println("[GameRoom] White: " + whitePlayerId
                           + " Black: " + blackPlayerId);

        // Notify both players of opponent
        try { whiteCallback.onOpponentJoined(blackName); }
        catch (Exception e) {
            System.err.println("[GameRoom] Failed to notify white: " + e.getMessage());
        }

        try { blackCallback.onOpponentJoined(whiteName); }
        catch (Exception e) {
            System.err.println("[GameRoom] Failed to notify black: " + e.getMessage());
        }

        // Send initial board state to both
        notifyBoth(state);
    }

    public synchronized GameState makeMove(Move move) throws RemoteException {
        if (state == null)
            throw new RemoteException("Game state is null!");

        if (state.status == GameStatus.WAITING)
            throw new RemoteException("Game has not started yet.");

        System.out.println("[GameRoom] makeMove called: " + move);
        System.out.println("[GameRoom] Current turn: "
                           + (state.whiteTurn ? "WHITE" : "BLACK"));
        System.out.println("[GameRoom] Move by: " + move.playerId);
        System.out.println("[GameRoom] White ID: " + state.whitePlayerId);
        System.out.println("[GameRoom] Black ID: " + state.blackPlayerId);

        GameState newState = MoveValidator.applyMove(state, move);
        if (newState == null)
            throw new RemoteException("Illegal move: " + move);

        state = newState;
        notifyBoth(state);

        if (state.status == GameStatus.CHECKMATE ||
            state.status == GameStatus.STALEMATE) {
            String result = buildResultMessage();
            whiteCallback.onGameOver(result);
            blackCallback.onGameOver(result);
        }

        return state;
    }

    public synchronized void resign(String playerId) throws RemoteException {
        state.status = GameStatus.RESIGNED;
        String result = playerId.equals(whitePlayerId)
                ? "Black wins! White resigned."
                : "White wins! Black resigned.";
        whiteCallback.onGameOver(result);
        blackCallback.onGameOver(result);
    }

    private void notifyBoth(GameState s) throws RemoteException {
        try { whiteCallback.onMoveMade(s); }
        catch (Exception e) {
            System.err.println("[GameRoom] Failed to notify white: " + e.getMessage());
        }
        try { blackCallback.onMoveMade(s); }
        catch (Exception e) {
            System.err.println("[GameRoom] Failed to notify black: " + e.getMessage());
        }
    }

    private String buildResultMessage() {
        return switch (state.status) {
            case CHECKMATE -> state.whiteTurn
                    ? "Black wins by Checkmate!"
                    : "White wins by Checkmate!";
            case STALEMATE -> "Draw by Stalemate!";
            default        -> "Game Over.";
        };
    }

    public String    getGameId()  { return gameId; }
    public GameState getState()   { return state; }
    public boolean   isWaiting()  { return state.status == GameStatus.WAITING; }
    public String    getWhiteId() { return whitePlayerId; }
    public String    getBlackId() { return blackPlayerId; }
}