package tech.toshitworks.common;

import java.rmi.Remote;
import java.rmi.RemoteException;

public interface ChessCallback extends Remote {

    // Called when opponent makes a move
    void onMoveMade(GameState newState) throws RemoteException;

    // Called when game ends
    void onGameOver(String result) throws RemoteException;

    // Called when second player joins
    void onOpponentJoined(String opponentName) throws RemoteException;
}