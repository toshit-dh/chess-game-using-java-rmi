package tech.toshitworks.server;

import tech.toshitworks.common.*;

import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public class ChessServiceImpl extends UnicastRemoteObject
                               implements ChessService {

    // gameId → GameRoom
    private final Map<String, GameRoom> rooms       = new ConcurrentHashMap<>();
    // playerId → playerName
    private final Map<String, String>   playerNames = new ConcurrentHashMap<>();
    // roomCode → GameRoom (only waiting rooms)
    private final Map<String, GameRoom> waitingRooms = new ConcurrentHashMap<>();

    protected ChessServiceImpl() throws RemoteException { super(); }

    // ─── Create Room ────────────────────────────────────────────────────────

    @Override
    public synchronized String createRoom(String playerName,
                                           ChessCallback callback)
            throws RemoteException {

        String playerId = UUID.randomUUID().toString().substring(0, 8);
        playerNames.put(playerId, playerName);

        GameRoom room = new GameRoom(playerId, callback);
        rooms.put(room.getGameId(), room);
        waitingRooms.put(room.getGameId(), room); // visible in lobby

        System.out.println("[Server] Room created: " + room.getGameId()
                           + " by " + playerName);
        return playerId + ":" + room.getGameId(); // return both ids
    }

    // ─── Join Room ───────────────────────────────────────────────────────────

    @Override
    public synchronized String joinRoom(String roomCode, String playerName,
                                         ChessCallback callback)
            throws RemoteException {

        GameRoom room = waitingRooms.get(roomCode);
        if (room == null)
            throw new RemoteException("Room not found: " + roomCode);
        if (!room.isWaiting())
            throw new RemoteException("Room already started: " + roomCode);

        String playerId = UUID.randomUUID().toString().substring(0, 8);
        playerNames.put(playerId, playerName);

        // Remove from waiting — room is now full
        waitingRooms.remove(roomCode);

        String whiteName = playerNames.get(room.getWhiteId());
        room.addBlackPlayer(playerId, callback,
                whiteName != null ? whiteName : "White",
                playerName);

        System.out.println("[Server] " + playerName
                           + " joined room: " + roomCode);

        return playerId + ":" + roomCode;
    }

    // ─── Get Available Rooms ─────────────────────────────────────────────────

    @Override
    public List<String> getAvailableRooms() throws RemoteException {
        return new ArrayList<>(waitingRooms.keySet());
    }

    // ─── Make Move ───────────────────────────────────────────────────────────

    @Override
    public GameState makeMove(String gameId, Move move)
            throws RemoteException {
        if (gameId == null)
            throw new RemoteException("gameId is null!");
        System.out.println("[Server] makeMove: " + gameId + " " + move);
        return getRoom(gameId).makeMove(move);
    }

    // ─── Get State ───────────────────────────────────────────────────────────

    @Override
    public GameState getGameState(String gameId) throws RemoteException {
        if (gameId == null)
            throw new RemoteException("gameId is null!");
        return getRoom(gameId).getState();
    }

    // ─── Resign ──────────────────────────────────────────────────────────────

    @Override
    public void resign(String gameId, String playerId)
            throws RemoteException {
        if (gameId == null)
            throw new RemoteException("gameId is null!");
        getRoom(gameId).resign(playerId);
    }

    private GameRoom getRoom(String gameId) throws RemoteException {
        if (gameId == null)
            throw new RemoteException("gameId is null!");
        GameRoom room = rooms.get(gameId);
        if (room == null)
            throw new RemoteException("Game not found: " + gameId);
        return room;
    }
}