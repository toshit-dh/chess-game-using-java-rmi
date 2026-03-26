package tech.toshitworks.common;

import java.rmi.Remote;
import java.rmi.RemoteException;
import java.util.List;

public interface ChessService extends Remote {

    // Create a new room — returns roomCode
    String createRoom(String playerName, ChessCallback callback)
            throws RemoteException;

    // Join existing room by code — returns playerId
    String joinRoom(String roomCode, String playerName, ChessCallback callback)
            throws RemoteException;

    // Get list of waiting rooms
    List<String> getAvailableRooms() throws RemoteException;

    // Make a move
    GameState makeMove(String gameId, Move move) throws RemoteException;

    // Get current state
    GameState getGameState(String gameId) throws RemoteException;

    // Resign
    void resign(String gameId, String playerId) throws RemoteException;
}